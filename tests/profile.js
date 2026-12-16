const assert = require("node:assert/strict");
global.window = global;
require("../data.js");
require("../dp-data.js");
require("../profile-model.js");
const state = {},
  positions = new Map();
LC_DATA.getIndexData().forEach((c, i) =>
  c.patterns.forEach((p, j) =>
    p.problems.forEach((q, k) => {
      const key = [i, j, k].join("-");
      if (!positions.has(q.num)) positions.set(q.num, []);
      positions.get(q.num).push(key);
      state[key] = { solved: true };
    }),
  ),
);
const all = ProfileModel.summarize(state);
assert.equal(all.solved.length, 421);
assert.equal(all.undated, 421);
assert.deepEqual(all.activity, {});
assert(all.solved.every((q) => ["Easy", "Medium", "Hard"].includes(q.diff)));
const keys = [...positions.values()].find((x) => x.length > 1);
const subset = {};
for (const key of keys) subset[key] = { solved: true };
const now = new Date(2026, 2, 10, 12);
ProfileModel.record(subset, keys[0], true, new Date(2026, 2, 9, 12));
ProfileModel.record(subset, keys[1], true, now);
ProfileModel.record(subset, keys[0], true, now);
const one = ProfileModel.summarize(subset, {}, {}, now);
assert.equal(one.solved.length, 1);
assert.equal(one.activity["2026-03-09"].length, 1);
assert.equal(one.current, 1);
const entries = [...positions.values()].filter((v) => v.length === 1);
for (const [i, d] of [1, 2, 3, 4, 10].entries()) {
  const key = entries[i][0];
  subset[key] = { solved: true };
  ProfileModel.record(subset, key, true, new Date(2026, 2, d, 12));
}
const result = ProfileModel.summarize(subset, {}, {}, now);
assert.equal(result.current, 2);
assert.equal(result.longest, 4);
console.log(
  "PASS 447 tracker positions, 421 distinct LeetCode numbers, difficulty, deduplication, undated solves, date preservation and streaks",
);
