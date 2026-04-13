import crypto from "node:crypto";
import Database from "better-sqlite3";
import { eq, sql } from "drizzle-orm";
import { drizzle } from "drizzle-orm/better-sqlite3";
import { type FastifyReply, type FastifyRequest, fastify } from "fastify";
import { questionProgress, studySession } from "./schema.js";

const DB_PATH = "server.db";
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
	lastAttemptTime: number;
	isMastered: boolean;
};

type SessionDTO = {
	startEpoch: number;
	endEpoch: number;
	groupId: string;
};

type SyncPayload = {
	progress: ProgressDTO[] | null;
	sessions: SessionDTO[] | null;
};

const withAuth =
	<TBody>(handler: (userId: string, payload: TBody) => Promise<unknown>) =>
	async (request: FastifyRequest, reply: FastifyReply) => {
		const { authorization: secret } = request.headers;
		if (!secret) {
			return reply.code(401).send();
		}

		const userId = hash(secret);
		const response = await handler(userId, request.body as TBody);
		reply.status(200).send(response);
	};

export function startServer() {
	const sqlite = new Database(DB_PATH);
	const db = drizzle(sqlite);
	const app = fastify();

	app.addHook("onClose", sqlite.close);

	app.get(
		PULL,
		withAuth(async (userId) => ({
			progress: db
				.select(
					// biome-ignore format: one line
					pick(questionProgress, ["questionId", "lastAttemptTime", "isMastered"]),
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
		withAuth<SyncPayload>(async (userId, { progress, sessions }) => {
			await db.transaction(async (tx) => {
				if (progress?.length) {
					await tx
						.insert(questionProgress)
						.values(progress.map((p) => ({ ...p, userId })))
						.onConflictDoUpdate({
							target: [questionProgress.userId, questionProgress.questionId],
							set: {
								lastAttemptTime: sql`excluded.${questionProgress.lastAttemptTime}`,
								isMastered: sql`excluded.${questionProgress.isMastered}`,
							},
						});
				}
				if (sessions?.length) {
					await tx
						.insert(studySession)
						.values(sessions.map((s) => ({ ...s, userId })))
						.onConflictDoUpdate({
							target: [studySession.userId, studySession.startEpoch],
							set: { endEpoch: sql`excluded.${studySession.endEpoch}` },
						});
				}
			});
		}),
	);

	app.put(
		FORCE_PUSH,
		withAuth<SyncPayload>(async (userId, { progress, sessions }) => {
			await db.transaction(async (tx) => {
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
			});
		}),
	);

	const { PORT } = process.env;
	return app.listen({
		port: PORT ? parseInt(PORT, 10) : 3000,
		host: "0.0.0.0",
	});
}
