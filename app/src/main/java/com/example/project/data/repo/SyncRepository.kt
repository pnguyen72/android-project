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
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.encodedPath
import io.ktor.serialization.gson.gson
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private data class SyncPayload(
    val progress: List<QuestionProgressEntity>? = null,
    val sessions: List<StudySessionEntity>? = null,
)

private data class RegisterResponse(val secret: String)

private const val SERVER = "https://PLACEHOLDER/api"
private const val REGISTER = "$SERVER/register"
private const val PUSH = "$SERVER/push"
private const val FORCE_PUSH = "$SERVER/force-push"
private const val PULL = "$SERVER/pull"


class SyncRepository(private val db: AppDatabase, private val externalScope: CoroutineScope) {
    private val client = HttpClient {
        install(ContentNegotiation) { gson() }
        install(createClientPlugin("SecretHeaderPlugin") {
            onRequest { it, _ ->
                if (it.url.encodedPath.endsWith("/register")) {
                    // register doesn't take a secret
                    return@onRequest
                }
                if (secret == null) {
                    throw IllegalStateException("Missing secret for sync request")
                }
                it.headers.append("Authorization", "Bearer $secret")
            }
        })
    }

    private var secret: String? = null

    init {
        externalScope.launch {
            secret = getSecret()
        }
    }

    private suspend fun getSecret() = db.syncPrefDao().secret()
    private suspend fun setSecret(it: String) {
        secret = it
        db.syncPrefDao().upsert(SyncPrefEntity(it))
    }

    fun secretFlow() = db.syncPrefDao().secretFlow()

    suspend fun enableSync(customSecret: String?) {
        if (secret != null) return

        if (customSecret != null) {
            setSecret(customSecret)
        } else try {
            val response = client.post(REGISTER).body<RegisterResponse>()
            setSecret(response.secret)
            forcePush()
        } catch (e: Exception) {
            e.printStackTrace()

        }
    }

    suspend fun disableSync() {
        db.syncPrefDao().delete()
    }

    suspend fun forcePush(withProgress: Boolean = true, withSessions: Boolean = true) {
        val progress = if (!withProgress) null else db.questionProgressDao().get()
        val sessions = if (!withSessions) null else db.studySessionDao().get()

        try {
            client.put(FORCE_PUSH) {
                contentType(ContentType.Application.Json)
                setBody(SyncPayload(progress, sessions))
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun pull() {
        try {
            val response = client.get(PULL).body<SyncPayload>()
            db.questionProgressDao().upsertAll(response.progress ?: emptyList())
            db.studySessionDao().upsertAll(response.sessions ?: emptyList())
        } catch (e: Exception) {
            e.printStackTrace()
        }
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
