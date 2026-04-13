import {
	index,
	integer,
	primaryKey,
	sqliteTable,
	text,
} from "drizzle-orm/sqlite-core";

export const questionProgress = sqliteTable(
	"questionProgress",
	{
		userId: text("user_id").notNull(),
		questionId: text("question_id").notNull(),
		isMastered: integer("is_mastered", { mode: "boolean" }).notNull(),
		lastAttemptTime: integer("last_attempt_time").notNull(),
	},
	(t) => [
		primaryKey({ columns: [t.userId, t.questionId] }),
		index("progress_user_id_idx").on(t.userId),
	],
);

export const studySession = sqliteTable(
	"studySession",
	{
		userId: text("user_id").notNull(),
		startEpoch: integer("start_epoch").notNull(),
		endEpoch: integer("end_epoch").notNull(),
		groupId: text("group_id"),
	},
	(t) => [
		primaryKey({ columns: [t.userId, t.startEpoch] }),
		index("session_user_id_idx").on(t.userId),
	],
);
