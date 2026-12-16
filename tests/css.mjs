import { readFileSync, readdirSync } from "node:fs";
import { format } from "prettier";
const paths = readdirSync(".", { recursive: true }).filter(
  (f) => f.endsWith(".css") && !f.includes("node_modules"),
);
for (const file of paths) {
  await format(readFileSync(file, "utf8"), { parser: "css" });
  console.log("Parsed", file);
}
