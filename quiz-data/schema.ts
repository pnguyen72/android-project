import { index, integer, sqliteTable, text } from "drizzle-orm/sqlite-core";

export const questionTable = sqliteTable(
	"questions",
	{
		id: text("id").notNull().primaryKey(),
		groupId: text("group_id").notNull(),
		prompt: text("prompt").notNull(),
		answerTrue: integer("answer_true", { mode: "boolean" }).notNull(),
	},
	(t) => [index("index_question_groupid").on(t.groupId)],
);

export const quizGroupTable = sqliteTable("quiz_groups", {
	id: text("id").notNull().primaryKey(),
	name: text("name").notNull(),
	description: text("description").notNull(),
});
