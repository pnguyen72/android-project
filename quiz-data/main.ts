import { readdirSync, readFileSync } from "node:fs";
import { join } from "node:path";
import Database from "better-sqlite3";
import { drizzle } from "drizzle-orm/better-sqlite3";
import { questionTable, quizGroupTable } from "./schema";

type Question = {
	question: string;
	choices: Record<
		"A" | "B" | "C" | "D" | "E",
		{ choice: string; correct?: true }
	>;
	hasImage?: true;
};
type Module = Record<string, Question>;
type Metadata = {
	names: string[];
	descriptions: string[];
};

const DB_FILE = "data.db";
const DATA_DIR = "./data";
const METADATA_FILE = "metadata.json";

async function main() {
	const sqlite = new Database(DB_FILE);
	const db = drizzle(sqlite);

	const metadata: Metadata = JSON.parse(
		readFileSync(join(DATA_DIR, METADATA_FILE), "utf-8"),
	);

	const questionsToInsert: (typeof questionTable._.inferInsert)[] = [];
	const quizGroupsToInsert: (typeof quizGroupTable._.inferInsert)[] = [];

	readdirSync(DATA_DIR)
		.filter((f) => f !== METADATA_FILE)
		.forEach((file, i) => {
			const groupId = file.replace(/\.json$/, "");
			const groupName = metadata.names[i] || "";
			const description = metadata.descriptions[i] || "";

			quizGroupsToInsert.push({
				id: groupId,
				name: groupName,
				description: description,
			});

			const quizModule: Module = JSON.parse(
				readFileSync(join(DATA_DIR, file), "utf-8"),
			);
			for (const [id, q] of Object.entries(quizModule)) {
				if (q.hasImage || Object.keys(q.choices).length !== 2) {
					continue;
				}
				questionsToInsert.push({
					id,
					groupId: groupId,
					prompt: q.question,
					answerTrue: q.choices.A?.correct === true,
				});
			}
		});

	db.transaction((tx) => {
		if (quizGroupsToInsert.length > 0) {
			tx.insert(quizGroupTable).values(quizGroupsToInsert).run();
		}
		if (questionsToInsert.length > 0) {
			tx.insert(questionTable).values(questionsToInsert).run();
		}
	});
}

main().catch(console.error);
