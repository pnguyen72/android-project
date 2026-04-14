import crypto from "node:crypto";
import Sqlite3 from "better-sqlite3";
import { eq, sql } from "drizzle-orm";
import { drizzle } from "drizzle-orm/better-sqlite3";
import { type FastifyReply, type FastifyRequest, fastify } from "fastify";
import { questionProgress, studySessions, users } from "./schema.js";

const DB_FILE = "server.db";

const REGISTER = "/api/register";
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

type Database = ReturnType<typeof drizzle>;
const withAuth =
	<In, Out>(
		db: Database,
		handler: (user: typeof users._.inferSelect, payload: In) => Promise<Out>,
	) =>
	(request: FastifyRequest, reply: FastifyReply) => {
		const { authorization: secret } = request.headers;
		if (!secret) {
			return reply.code(401).send();
		}

		const user = db
			.select()
			.from(users)
			.where(eq(users.id, hash(secret)))
			.get();
		if (!user) {
			return reply.code(401).send();
		}

		return handler(user, request.body as In)
			.then((res) => reply.status(200).send(res))
			.catch(() => reply.status(500).send());
	};

type Transaction = Parameters<Parameters<Database["transaction"]>[0]>[0];
const updateSyncEpoch = (tx: Transaction, userId: string) =>
	tx
		.insert(users)
		.values({ id: userId, lastSyncEpoch: Math.round(Date.now() / 1000) })
		.onConflictDoUpdate({
			target: users.id,
			set: { lastSyncEpoch: sql`excluded.last_sync_epoch` },
		});

export function startServer() {
	const sqlite = new Sqlite3(DB_FILE);
	const db = drizzle(sqlite);
	const app = fastify();

	app.addHook("onClose", sqlite.close);

	app.post(REGISTER, async (_, reply) => {
		const secret = crypto.randomBytes(32).toString("hex");
		await db.insert(users).values({
			id: hash(secret),
			lastSyncEpoch: Math.round(Date.now() / 1000),
		});
		reply.status(200).send(secret);
	});

	app.get(
		STATUS,
		withAuth<void, number>(db, async (user) => user.lastSyncEpoch),
	);

	app.get(
		PULL,
		withAuth<void, SyncPayload<"out">>(db, async (user) => ({
			progress: db
				.select(
					// biome-ignore format: one line
					pick(questionProgress, ["questionId", "lastAttemptEpoch", "isMastered"]),
				)
				.from(questionProgress)
				.where(eq(questionProgress.userId, user.id))
				.all(),
			sessions: db
				.select(pick(studySessions, ["startEpoch", "endEpoch", "groupId"]))
				.from(studySessions)
				.where(eq(studySessions.userId, user.id))
				.all(),
		})),
	);

	app.put(
		PUSH,
		withAuth<SyncPayload<"in">, void>(db, (user, { progress, sessions }) =>
			db.transaction(async (tx) => {
				await updateSyncEpoch(tx, user.id);
				if (progress?.length) {
					await tx
						.insert(questionProgress)
						.values(progress.map((p) => ({ ...p, userId: user.id })))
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
						.insert(studySessions)
						.values(sessions.map((s) => ({ ...s, userId: user.id })))
						.onConflictDoUpdate({
							target: [studySessions.userId, studySessions.startEpoch],
							set: { endEpoch: sql`excluded.end_epoch` },
						});
				}
			}),
		),
	);

	app.put(
		FORCE_PUSH,
		withAuth<SyncPayload<"in">, void>(db, (user, { progress, sessions }) =>
			db.transaction(async (tx) => {
				await updateSyncEpoch(tx, user.id);
				if (progress) {
					await tx
						.delete(questionProgress)
						.where(eq(questionProgress.userId, user.id));
					if (progress.length) {
						await tx
							.insert(questionProgress)
							.values(progress.map((p) => ({ ...p, userId: user.id })));
					}
				}
				if (sessions) {
					await tx
						.delete(studySessions)
						.where(eq(studySessions.userId, user.id));
					if (sessions.length) {
						await tx
							.insert(studySessions)
							.values(sessions.map((s) => ({ ...s, userId: user.id })));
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
