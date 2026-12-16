import { PGlite } from "@electric-sql/pglite";
import { readFileSync } from "node:fs";
const pg = new PGlite();
await pg.exec(readFileSync("tests/fixtures.sql", "utf8"));
const cases = JSON.parse(readFileSync("tests/queries.json", "utf8"));
if (cases.length !== 50) throw Error("Missing queries");
for (const [i, q] of cases.entries()) {
  const id = i + 1;
  if (id !== 50) await pg.exec("BEGIN");
  const result = await pg.exec(q, { rowMode: "array" });
  const read = {
    14: "accounts",
    40: "contacts",
    41: "stock",
    42: "archive",
    43: "stock",
    44: "staging",
    45: "daily",
    50: "wallet",
  }[id];
  const r = read
    ? await pg.query("select * from " + read, [], { rowMode: "array" })
    : result.at(-1);
  console.log(JSON.stringify([r.fields.map((f) => f.name), r.rows]));
  if (id !== 50) await pg.exec("ROLLBACK");
}
await pg.close();
