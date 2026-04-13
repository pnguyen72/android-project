package com.example.project.data.repo

import com.example.project.data.AppDatabase
import com.example.project.data.entity.QuestionProgressEntity
import com.example.project.data.entity.StudySessionEntity
import com.example.project.data.entity.SyncPrefEntity
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.api.createClientPlugin
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.gson.gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

private data class SyncPayload(
    val progress: List<QuestionProgressEntity>? = null,
    val sessions: List<StudySessionEntity>? = null,
)

private const val SERVER = "http://10.83.66.181:3000/api"
private const val STATUS = "$SERVER/status"
private const val PUSH = "$SERVER/push"
private const val FORCE_PUSH = "$SERVER/force-push"
private const val PULL = "$SERVER/pull"


class SyncRepository(private val db: AppDatabase, private val externalScope: CoroutineScope) {
    private val client = HttpClient {
        install(ContentNegotiation) { gson() }
        install(createClientPlugin("SecretHeaderPlugin") {
            onRequest { it, _ ->
                if (secret == null) {
                    throw IllegalStateException("Missing secret for sync request")
                }
                it.headers.append("Authorization", "Bearer $secret")
            }
        })
    }

    private var secret: String? = null

    init {
        externalScope.launch { secret = getSecret() }
    }

    private suspend fun getSecret() = db.syncPrefDao().secret()
    private suspend fun setSecret(value: String) {
        db.syncPrefDao().upsert(SyncPrefEntity(value))
    }

    fun secretFlow() = db.syncPrefDao().secretFlow()

    @OptIn(ExperimentalUuidApi::class)
    suspend fun enable(secret: String) = if (this.secret != null) {
        Result.failure(IllegalStateException("Sync already enabled"))
    } else try {
        val isNewAccount = secret.isBlank()
        val secret = if (isNewAccount) Uuid.random().toHexString() else secret
        this.secret = secret
        if (isNewAccount) {
            forcePush().getOrThrow()
        } else {
            pull().getOrThrow()
        }
        setSecret(secret)
        Result.success(secret)
    } catch (e: Exception) {
        e.printStackTrace()
        this.secret = null
        Result.failure(e)
    }

    suspend fun disable() {
        secret = null
        db.syncPrefDao().delete()
    }

    suspend fun forcePush(withSessions: Boolean = true): Result<Unit> {
        val progress = db.questionProgressDao().get()
        val sessions = if (!withSessions) null else db.studySessionDao().get()
        return try {
            client.put(FORCE_PUSH) {
                contentType(ContentType.Application.Json)
                setBody(SyncPayload(progress, sessions))
            }
            Result.success(Unit)
        } catch (e: Exception) {
            e.printStackTrace()
            Result.failure(e)
        }
    }

    suspend fun pull() = try {
        val response = client.get(PULL).body<SyncPayload>()
        db.questionProgressDao().upsertAll(response.progress ?: emptyList())
        db.studySessionDao().upsertAll(response.sessions ?: emptyList())
        Result.success(Unit)
    } catch (e: Exception) {
        e.printStackTrace()
        Result.failure(e)
    }

    suspend fun syncStatus() = try {
        val response = client.get(STATUS).body<Long?>()
        Result.success(response)
    } catch (e: Exception) {
        e.printStackTrace()
        Result.failure(e)
    }

    fun pushProgress(progress: QuestionProgressEntity) = externalScope.launch {
        try {
            client.put(PUSH) {
                contentType(ContentType.Application.Json)
                setBody(SyncPayload(progress = listOf(progress)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    fun pushSession(session: StudySessionEntity) = externalScope.launch {
        try {
            client.put(PUSH) {
                contentType(ContentType.Application.Json)
                setBody(SyncPayload(sessions = listOf(session)))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}
