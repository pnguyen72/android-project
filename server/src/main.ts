import { startServer } from "./server.js";

const url = await startServer();
console.log(`Server started at ${url}`);
