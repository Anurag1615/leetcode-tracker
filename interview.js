"use strict";
const $ = (id) => document.getElementById(id),
  key = "lc_interview_v1";
const unique = new Map();
for (const c of LC_DATA.getRawCategories())
  for (const p of c.patterns)
    for (const q of p.problems) {
      const num =
        q.num || (q.gfg === "0-1-knapsack-problem" ? "null" : "gfg:" + q.gfg);
      if (!unique.has(num))
        unique.set(num, {
          ...q,
          num,
          slug: q.lc || q.slug,
          category: c.category,
        });
    }
const problems = [...unique.values()];
const legacy = problems.filter((q) => !q.num.startsWith("gfg:"));
const poolFor = (p) => (p?.catalog === 2 ? problems : legacy);
let state = { plan: null, done: {}, reviews: {} };
try {
  const saved = JSON.parse(window.InterviewStorage.getItem(key));
  if (saved && saved.done && saved.reviews) state = saved;
} catch (e) {}
function save() {
  try {
    window.InterviewStorage.setItem(key, JSON.stringify(state));
  } catch (e) {
    $("summary").textContent = "Storage unavailable; progress may not persist.";
  }
}
function el(tag, text) {
  const x = document.createElement(tag);
  x.textContent = text;
  return x;
}
function link(q) {
  const a = el("a", q.title + " · " + q.diff);
  a.href = q.slug
    ? "https://leetcode.com/problems/" + encodeURIComponent(q.slug) + "/"
    : "https://www.geeksforgeeks.org/problems/" +
      encodeURIComponent(q.gfg) +
      "/1";
  a.target = "_blank";
  a.rel = "noopener";
  return a;
}
const syllabus = [
  [
    "Foundations",
    "Java values and object contracts",
    "java",
    "Trace a mutation through two references and explain the caller\u2019s result.",
  ],
  [
    "Foundations",
    "Arrays and two pointers",
    "two-pointers.html",
    "Write the loop invariant and test an empty array and repeated values.",
  ],
  [
    "Foundations",
    "Sliding windows",
    "sliding-window.html",
    "Explain when shrinking is safe and give a counterexample with negative numbers.",
  ],
  [
    "Foundations",
    "Processes and memory",
    "fundamentals/os",
    "Draw the path from a page fault to a resumed instruction.",
  ],
  [
    "Data and APIs",
    "Relational queries",
    "fundamentals/sql",
    "Return the latest purchase per user with a deterministic tie-breaker.",
  ],
  [
    "Data and APIs",
    "Indexes and isolation",
    "fundamentals/dbms",
    "Trace two concurrent debit attempts and prevent a lost update.",
  ],
  [
    "Data and APIs",
    "HTTP and transport",
    "fundamentals/networking",
    "Trace DNS, connection setup and the first response on a cold request.",
  ],
  [
    "Data and APIs",
    "Service contracts",
    "backend",
    "Specify the responses for a retry, an invalid request and a stale version.",
  ],
  [
    "Problem solving",
    "Recursive search",
    "backtracking.html",
    "Draw the decision tree and mark where a branch can be pruned.",
  ],
  [
    "Problem solving",
    "Dynamic programming",
    "dp-index.html",
    "Derive a recurrence from a repeated subproblem and prove the base case.",
  ],
  [
    "Problem solving",
    "Thread safety",
    "java/concurrency",
    "Reproduce a race and identify the smallest atomic operation.",
  ],
  [
    "Problem solving",
    "Object collaboration",
    "java/design-patterns/strategy",
    "Replace a pricing branch with a strategy and test rounding.",
  ],
  [
    "Object design",
    "State transitions",
    "low-level-design/vending-machine",
    "Prove failed purchases preserve credit and inventory.",
  ],
  [
    "Object design",
    "Eviction",
    "low-level-design/lru-cache",
    "Trace every access at capacity two and justify eviction order.",
  ],
  [
    "Object design",
    "Reservation races",
    "low-level-design/movie-ticket-booking",
    "Write a test for an expired token racing with a new hold.",
  ],
  [
    "Object design",
    "Task ordering",
    "low-level-design/task-scheduler",
    "Test equal deadlines and define what happens after a failing task.",
  ],
  [
    "Distributed systems",
    "Caching",
    "fundamentals/redis",
    "Estimate origin load after a hot key expires and limit duplicate work.",
  ],
  [
    "Distributed systems",
    "Event streams",
    "fundamentals/kafka",
    "Replay a crash between a side effect and an offset commit.",
  ],
  [
    "Distributed systems",
    "Global quotas",
    "system-design/rate-limiter",
    "Divide a global limit across regions and explain unused capacity.",
  ],
  [
    "Distributed systems",
    "Payments",
    "system-design/payment-gateway",
    "Reconcile duplicate and out-of-order payment notifications.",
  ],
  [
    "Interview loops",
    "Design mock",
    "system-design/news-feed",
    "Use 45 minutes to scope, estimate, diagram and defend feed ranking.",
  ],
  [
    "Interview loops",
    "Behavioral mock",
    "behavioral",
    "Record two truthful stories and remove claims you cannot substantiate.",
  ],
  [
    "Interview loops",
    "Coding mock",
    "interview.html#mock",
    "Solve an unseen medium in 35 minutes and review the first wrong turn.",
  ],
  [
    "Interview loops",
    "Final review",
    "dashboard.html",
    "Repeat the weakest design and coding exercise without notes and compare outcomes.",
  ],
];
const drills = [
  "Define the core terms from memory.",
  "Trace a small example on paper.",
  "Implement the critical step or sketch its sequence.",
  "Test a boundary case.",
  "Compare an alternative and its cost.",
  "Explain the solution aloud in five minutes.",
  "Repeat the exercise without notes.",
  "Review mistakes and schedule a retry.",
];
function study(day, p, label) {
  const index = Math.floor(((day - 1) * 24) / p.days);
  const [month, title, url, goal] = syllabus[index];
  const offset = day - 1 - Math.ceil((index * p.days) / 24);
  const heading = el(
    "a",
    "Month " + (1 + Math.floor(index / 4)) + " · " + month + " / " + title,
  );
  heading.href = "/" + url + (url.includes(".html") ? "" : "/");
  if (![168, 180].includes(p.days)) heading.textContent = title;
  label.append(" ", heading);
  const challenge =
    p.role === "SDE-3"
      ? "Defend a rollout plan, failure budget and rollback decision."
      : p.role === "SDE-2"
        ? "Discuss a failure mode and how to detect it."
        : "Check the happy path and one invalid input.";
  const minutes =
    p.days === 168 ? (offset < 5 ? 75 : 150) : Number(p.hours) * 60;
  if (p.days === 168) {
    const dayNames = [
      "Monday",
      "Tuesday",
      "Wednesday",
      "Thursday",
      "Friday",
      "Saturday",
      "Sunday",
    ];
    const checkpoints = [
      "Explain two pointer invariants and trace a page fault from memory.",
      "Write a top-per-group query and defend an index using the plan.",
      "Trace a failed checkout from HTTP to transaction rollback.",
      "Recover a lagging partition and diagnose a cache outage.",
      "Draw one distributed design and implement one object model under time pressure.",
      "Run a full coding, design and behavioral loop for " + p.company + ".",
    ];
    const drill = [
      "Read the linked lesson and state its key constraint without notes.",
      "Work a small input by hand. Mark the first wrong assumption.",
      "Reattempt a missed problem from last week and compare complexity.",
      "Change one constraint and justify the revised design or algorithm.",
      "Explain the weekly goal in five minutes. Record one unresolved question.",
      "Run a 45-minute timed mock and review it against the linked lesson.",
      "Revisit mistakes from 1, 7 and 28 days ago. Record the weakest topic.",
    ][offset];
    $("tasks").append(
      el("h3", "Week " + (index + 1) + " · " + dayNames[offset]),
      label,
      el("p", "Weekly milestone · " + goal),
      el("p", drill + " " + challenge),
      el(
        "small",
        offset < 5
          ? "45 min coding · 20 min study · 10 min recall"
          : "75 min practice · 45 min deep study · 30 min review",
      ),
    );
    if (offset >= 5) {
      const link = el(
        "a",
        offset === 5
          ? "Practice a mock interview"
          : "Log your assessment and review weak topics",
      );
      link.href = offset === 5 ? "#mock" : "/dashboard.html#mock-log";
      $("tasks").append(el("br", ""), link);
    }
    if (index % 4 === 3 && offset === 6)
      $("tasks").append(
        el(
          "p",
          "Monthly assessment · " +
            checkpoints[Math.floor(index / 4)] +
            " Score correctness, explanation and edge cases out of ten each. Repeat anything below seven.",
        ),
      );
    return;
  }
  $("tasks").append(
    label,
    el("p", goal),
    el("p", drills[offset] + " " + challenge),
    el(
      "small",
      Math.round(minutes * 0.6) +
        " min coding · " +
        Math.round(minutes * 0.3) +
        " min study · " +
        Math.round(minutes * 0.1) +
        " min recall",
    ),
  );
}
const priorities = {
  Google: [2, 3, 4, 8, 6],
  Uber: [3, 5, 1, 7, 8],
  Microsoft: [2, 12, 9, 3, 11],
  Amazon: [5, 3, 0, 7, 4],
  Meta: [0, 1, 2, 3, 12],
  Flipkart: [4, 3, 5, 7, 8],
  Atlassian: [3, 9, 2, 8, 13],
  Adobe: [12, 13, 4, 8, 2],
  Netflix: [3, 5, 1, 4, 8],
  Apple: [12, 13, 2, 8, 4],
  Salesforce: [3, 2, 9, 8, 12],
  LinkedIn: [3, 5, 2, 1, 12],
  PayPal: [3, 5, 8, 12, 7],
  Walmart: [5, 3, 7, 8, 12],
  "Goldman Sachs": [5, 8, 12, 3, 4],
};
function ordered(p) {
  if (!p.curated || !priorities[p.company]) return poolFor(p);
  const ranks = priorities[p.company];
  const categories = LC_DATA.getRawCategories().map((c) => c.category);
  const rank = (q) => {
    const i = ranks.indexOf(categories.indexOf(q.category));
    return i < 0 ? 99 : i;
  };
  return [...poolFor(p)].sort((a, b) => rank(a) - rank(b));
}
function daily(day) {
  const p = state.plan;
  const count = p.days === 168 ? 1 : Math.max(1, Math.min(4, Number(p.hours)));
  const total = Math.min(poolFor(p).length, p.days * count);
  const start = Math.floor(((day - 1) * total) / p.days),
    end = Math.floor((day * total) / p.days);
  return ordered(p).slice(start, end);
}
function rate(q, quality) {
  const old = state.reviews[q.num];
  const step =
    quality === "independent" ? Math.min((old?.step ?? -1) + 1, 5) : 0;
  const intervals = [1, 3, 7, 15, 30, 60];
  state.reviews[q.num] = {
    step,
    due: Date.now() + intervals[step] * 86400000,
    quality,
  };
  save();
  render();
}
function rating(q, parent) {
  for (const [v, t] of [
    ["hint", "Needs help"],
    ["independent", "Independent"],
  ]) {
    const b = el("button", t);
    b.type = "button";
    b.onclick = () => rate(q, v);
    parent.append(" ", b);
  }
}
function render() {
  const p = state.plan;
  $("tasks").replaceChildren();
  $("revision").replaceChildren();
  if (p) {
    $("day").max = p.days;
    const day = Math.max(
      1,
      Math.min(p.days, Math.floor(Number($("day").value)) || 1),
    );
    $("day").value = day;
    const total =
      Math.min(
        poolFor(p).length,
        p.days * (p.days === 168 ? 1 : Math.min(4, Number(p.hours))),
      ) + p.days;
    const done = Object.values(state.done).filter(Boolean).length;
    $("summary").textContent =
      `${p.company} · ${p.role} · ${p.days} days · ${done}/${total} tasks completed`;
    $("progress").max = total;
    $("progress").value = done;
    for (const q of daily(day)) {
      const row = el("div", "");
      const cb = document.createElement("input");
      cb.type = "checkbox";
      cb.checked = !!state.done["q" + q.num];
      cb.setAttribute("aria-label", "Complete " + q.title);
      cb.onchange = () => {
        state.done["q" + q.num] = cb.checked;
        save();
        render();
      };
      row.append(cb, " ", link(q));
      rating(q, row);
      $("tasks").append(row);
    }
    const label = el("label", "");
    const cb = document.createElement("input");
    cb.type = "checkbox";
    cb.checked = !!state.done["s" + day];
    cb.onchange = () => {
      state.done["s" + day] = cb.checked;
      save();
      render();
    };
    label.append(cb);
    study(day, p, label);
  } else $("tasks").append(el("p", "Create a roadmap to begin."));
  const due = Object.entries(state.reviews).filter(
    ([id, r]) => r.due <= Date.now() && unique.has(id),
  );
  if (!due.length) $("revision").append(el("p", "No reviews due right now."));
  for (const [id] of due) {
    const q = unique.get(id),
      row = el("div", "");
    row.append(link(q));
    rating(q, row);
    $("revision").append(row);
  }
}
$("plan").onsubmit = (e) => {
  e.preventDefault();
  if (
    state.plan &&
    !confirm(
      "Replace the current roadmap? Existing revision history will be kept.",
    )
  )
    return;
  const f = new FormData(e.target);
  state.plan = Object.fromEntries(f);
  state.plan.days = Number(state.plan.days);
  state.plan.curated = true;
  state.plan.catalog = 2;
  state.done = {};
  $("day").value = 1;
  save();
  render();
};
$("day").onchange = () => {
  render();
  if (state.plan) {
    state.plan.day = Number($("day").value);
    save();
  }
};
if (state.plan) {
  for (const k of ["role", "company", "days", "hours"])
    $("plan").elements[k].value = state.plan[k];
  $("day").value = state.plan.day || 1;
}
document.querySelectorAll("[data-jump]").forEach(
  (b) =>
    (b.onclick = () => {
      if (!state.plan) {
        $("plan").scrollIntoView();
        $("plan").elements[0].focus();
        return;
      }
      $("day").value =
        1 + Math.ceil((Number(b.dataset.jump) * state.plan.days) / 24);
      $("day").onchange();
      $("day").focus();
    }),
);
let timer;
function stop() {
  clearInterval(timer);
  timer = null;
}
$("stop").onclick = () => {
  stop();
  $("clock").textContent = "Practice stopped.";
};
$("mock").onclick = () => {
  stop();
  const pool = ordered(state.plan || {})
    .filter((q) => q.diff === "Medium")
    .slice(
      0,
      state.plan?.curated && priorities[state.plan.company]
        ? 80
        : problems.length,
    );
  const q = pool[Math.floor(Math.random() * pool.length)];
  $("mockproblem").replaceChildren(link(q));
  const end = Date.now() + 35 * 60000;
  function tick() {
    const s = Math.max(0, Math.ceil((end - Date.now()) / 1000));
    $("clock").textContent =
      `${Math.floor(s / 60)}:${String(s % 60).padStart(2, "0")}`;
    if (!s) stop();
  }
  tick();
  timer = setInterval(tick, 1000);
};
render();

const requested = new URLSearchParams(location.search).get("company");
if (requested && priorities[requested])
  $("plan").elements.company.value = requested;

const duration = $("plan").elements.days;
function planFields() {
  $("plan").elements.hours.closest("label").hidden = duration.value === "168";
}
duration.addEventListener("change", planFields);
planFields();
