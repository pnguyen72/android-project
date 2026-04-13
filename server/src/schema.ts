import {
	index,
	integer,
	primaryKey,
	sqliteTable,
	text,
} from "drizzle-orm/sqlite-core";

export const user = sqliteTable("user", {
	id: text("id").notNull().primaryKey(),
	lastSyncEpoch: integer("last_sync_epoch").notNull(),
});

export const questionProgress = sqliteTable(
	"questionProgress",
	{
		userId: text("user_id")
			.notNull()
			.references(() => user.id),
		questionId: text("question_id").notNull(),
		isMastered: integer("is_mastered", { mode: "boolean" }).notNull(),
		lastAttemptEpoch: integer("last_attempt_epoch").notNull(),
	},
	(t) => [
		primaryKey({ columns: [t.userId, t.questionId] }),
		index("progress_user_id_idx").on(t.userId),
	],
);

export const studySession = sqliteTable(
	"studySession",
	{
		userId: text("user_id")
			.notNull()
			.references(() => user.id),
		startEpoch: integer("start_epoch").notNull(),
		endEpoch: integer("end_epoch").notNull(),
		groupId: text("group_id").notNull(),
	},
	(t) => [
		primaryKey({ columns: [t.userId, t.startEpoch] }),
		index("session_user_id_idx").on(t.userId),
	],
);
