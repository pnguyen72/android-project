import crypto from "node:crypto";
import Database from "better-sqlite3";
import { eq, sql } from "drizzle-orm";
import { drizzle } from "drizzle-orm/better-sqlite3";
import { type FastifyReply, type FastifyRequest, fastify } from "fastify";
import { questionProgress, studySession, user } from "./schema.js";

const DB_PATH = "server.db";
const STATUS = "/api/status";
const PULL = "/api/pull";
const PUSH = "/api/push";
const FORCE_PUSH = "/api/force-push";

const hash = (data: string) => crypto.hash("sha256", data);

const pick = <T extends object, const K extends keyof T>(obj: T, keys: K[]) =>
	Object.fromEntries(
		Object.entries(obj).filter(([k]) => keys.includes(k as K)),
	) as Pick<T, K>;

type ProgressDTO = {
	questionId: string;
	lastAttemptEpoch: number;
	isMastered: boolean;
};

type SessionDTO = {
	startEpoch: number;
	endEpoch: number;
	groupId: string;
};

type SyncPayload<T extends "in" | "out"> = {
	progress: ProgressDTO[] | (T extends "in" ? null : never);
	sessions: SessionDTO[] | (T extends "in" ? null : never);
};

const withAuth =
	<Body, Reply>(handler: (userId: string, payload: Body) => Promise<Reply>) =>
	async (request: FastifyRequest, reply: FastifyReply) => {
		const { authorization: secret } = request.headers;
		if (!secret) {
			return reply.code(401).send();
		}

		const userId = hash(secret);
		const response = await handler(userId, request.body as Body);
		reply.status(200).send(response);
	};

type Transaction = Parameters<
	Parameters<ReturnType<typeof drizzle>["transaction"]>[0]
>[0];
const updateSyncEpoch = (tx: Transaction, userId: string) =>
	tx
		.insert(user)
		.values({ id: userId, lastSyncEpoch: Math.round(Date.now() / 1000) })
		.onConflictDoUpdate({
			target: user.id,
			set: { lastSyncEpoch: sql`excluded.last_sync_epoch` },
		});

export function startServer() {
	const sqlite = new Database(DB_PATH);
	const db = drizzle(sqlite);
	const app = fastify();

	app.addHook("onClose", sqlite.close);

	app.get(
		STATUS,
		withAuth<void, number | null>(
			async (userId) =>
				db
					.select(pick(user, ["lastSyncEpoch"]))
					.from(user)
					.where(eq(user.id, userId))
					.get()?.lastSyncEpoch ?? null,
		),
	);

	app.get(
		PULL,
		withAuth<void, SyncPayload<"out">>(async (userId) => ({
			progress: db
				.select(
					// biome-ignore format: one line
					pick(questionProgress, ["questionId", "lastAttemptEpoch", "isMastered"]),
				)
				.from(questionProgress)
				.where(eq(questionProgress.userId, userId))
				.all(),
			sessions: db
				.select(pick(studySession, ["startEpoch", "endEpoch", "groupId"]))
				.from(studySession)
				.where(eq(studySession.userId, userId))
				.all(),
		})),
	);

	app.put(
		PUSH,
		withAuth<SyncPayload<"in">, void>((userId, { progress, sessions }) =>
			db.transaction(async (tx) => {
				await updateSyncEpoch(tx, userId);
				if (progress?.length) {
					await tx
						.insert(questionProgress)
						.values(progress.map((p) => ({ ...p, userId })))
						.onConflictDoUpdate({
							target: [questionProgress.userId, questionProgress.questionId],
							set: {
								lastAttemptEpoch: sql`excluded.last_attempt_epoch`,
								isMastered: sql`excluded.is_mastered`,
							},
						});
				}
				if (sessions?.length) {
					await tx
						.insert(studySession)
						.values(sessions.map((s) => ({ ...s, userId })))
						.onConflictDoUpdate({
							target: [studySession.userId, studySession.startEpoch],
							set: { endEpoch: sql`excluded.end_epoch` },
						});
				}
			}),
		),
	);

	app.put(
		FORCE_PUSH,
		withAuth<SyncPayload<"in">, void>((userId, { progress, sessions }) =>
			db.transaction(async (tx) => {
				await updateSyncEpoch(tx, userId);
				if (progress) {
					await tx
						.delete(questionProgress)
						.where(eq(questionProgress.userId, userId));
					if (progress.length) {
						await tx
							.insert(questionProgress)
							.values(progress.map((p) => ({ ...p, userId })));
					}
				}
				if (sessions) {
					await tx.delete(studySession).where(eq(studySession.userId, userId));
					if (sessions.length) {
						await tx
							.insert(studySession)
							.values(sessions.map((s) => ({ ...s, userId })));
					}
				}
			}),
		),
	);

	const { PORT } = process.env;
	return app.listen({
		port: PORT ? parseInt(PORT, 10) : 3000,
		host: "0.0.0.0",
	});
}
