"use strict";
(() => {
  const $ = (id) => document.getElementById(id),
    allowed = (k) =>
      ["lc_interview_v1", "lc-activity-v1", "lc-readiness-v1"].includes(k) ||
      (STUDY_KEYS.includes(k.replace(/^design-study:/, "")) &&
        k.startsWith("design-study:")) ||
      /^lc-star:[\w-]+$/.test(k);
  function read(k, f) {
    try {
      return JSON.parse(window.InterviewStorage.getItem(k)) ?? f;
    } catch {
      return f;
    }
  }
  function snapshot() {
    const data = {};
    for (let i = 0; i < window.InterviewStorage.length; i++) {
      const k = window.InterviewStorage.key(i);
      if (allowed(k)) data[k] = window.InterviewStorage.getItem(k);
    }
    return { version: 1, data };
  }
  function restore(b) {
    if (
      b?.version !== 1 ||
      !b.data ||
      typeof b.data !== "object" ||
      Array.isArray(b.data)
    )
      throw Error("Invalid backup");
    const entries = Object.entries(b.data);
    if (
      entries.some(([k, v]) => !allowed(k) || typeof v !== "string") ||
      JSON.stringify(b).length > 500000
    )
      throw Error("Unsupported backup");
    for (const [k, v] of entries) {
      if (k.startsWith("design-study:") && !["0", "1"].includes(v))
        throw Error("Invalid study status");
      if (k === "lc-readiness-v1") {
        const logs = JSON.parse(v);
        if (
          !Array.isArray(logs) ||
          logs.some(
            (m) =>
              !m ||
              !Number.isFinite(m.score) ||
              m.score < 0 ||
              m.score > 100 ||
              !Number.isFinite(m.minutes) ||
              m.minutes < 1 ||
              m.minutes > 240 ||
              typeof m.date !== "string",
          )
        )
          throw Error("Invalid mock history");
      }
      if (k === "lc_interview_v1") {
        const x = JSON.parse(v);
        if (
          x?.plan &&
          (![30, 60, 90, 180].includes(Number(x.plan.days)) ||
            ![1, 2, 3, 4].includes(Number(x.plan.hours)))
        )
          throw Error("Invalid schedule");
        if (
          Array.isArray(x?.done) ||
          Array.isArray(x?.reviews) ||
          Object.values(x?.reviews || {}).some(
            (r) => !r || !Number.isFinite(r.due),
          )
        )
          throw Error("Invalid reviews");
        if (
          !x ||
          typeof x.done !== "object" ||
          !x.done ||
          typeof x.reviews !== "object" ||
          !x.reviews
        )
          throw Error("Invalid roadmap");
      }
      if (k === "lc-activity-v1") {
        const x = JSON.parse(v);
        if (
          !x ||
          Object.entries(x).some(
            ([d, n]) =>
              !/^\d{4}-\d{2}-\d{2}$/.test(d) ||
              !Number.isSafeInteger(n) ||
              n < 0,
          )
        )
          throw Error("Invalid activity");
      }
    }
    const old = snapshot();
    try {
      for (const k of Object.keys(old.data))
        window.InterviewStorage.removeItem(k);
      for (const [k, v] of entries) window.InterviewStorage.setItem(k, v);
    } catch (e) {
      for (const [k] of entries) window.InterviewStorage.removeItem(k);
      for (const [k, v] of Object.entries(old.data))
        window.InterviewStorage.setItem(k, v);
      throw e;
    }
    render();
  }
  function node(tag, text, parent) {
    const e = document.createElement(tag);
    e.textContent = text;
    parent.append(e);
    return e;
  }
  function day(offset) {
    const d = new Date();
    d.setDate(d.getDate() + offset);
    return [
      d.getFullYear(),
      String(d.getMonth() + 1).padStart(2, "0"),
      String(d.getDate()).padStart(2, "0"),
    ].join("-");
  }
  function render() {
    const state = read("lc_interview_v1", {}),
      a = read("lc-activity-v1", {}),
      groups = {};
    for (const k of STUDY_KEYS) {
      const g = k.startsWith("behavioral-") ? "behavioral" : k.split("/")[0];
      groups[g] ??= [0, 0];
      groups[g][1]++;
      if (window.InterviewStorage.getItem("design-study:" + k) === "1")
        groups[g][0]++;
    }
    let streak = 0;
    for (let i = a[day(0)] ? 0 : -1; a[day(i)] > 0 && streak < 3660; i--)
      streak++;
    const due = Object.values(state.reviews || {}).filter(
      (r) => r.due <= Date.now(),
    ).length;
    const done = Object.entries(state.done || {}).filter(
      ([k, v]) => k.startsWith("q") && v,
    ).length;
    const m = $("metrics");
    m.replaceChildren();
    for (const [label, val] of [
      ["Roadmap DSA completed", done],
      ["Reviews due", due],
      ["Study streak (days)", streak],
      [
        "Study items completed",
        Object.values(groups).reduce((s, g) => s + g[0], 0),
      ],
    ]) {
      const c = node("section", "", m);
      c.className = "panel";
      node("p", label, c);
      node("h2", String(val), c);
    }
    const c = $("coverage");
    c.replaceChildren();
    for (const [g, [n, t]] of Object.entries(groups)) {
      node("p", `${g}: ${n}/${t}`, c);
      const p = node("progress", "", c);
      p.max = t;
      p.value = n;
      p.setAttribute("aria-label", g);
    }
    const weak = Object.entries(groups).sort(
      (a, b) => a[1][0] / a[1][1] - b[1][0] / b[1][1],
    )[0];
    $("recommend").textContent = due
      ? `Recommendation: complete ${due} due reviews first.`
      : weak
        ? `Suggested next topic (lowest coverage): ${weak[0]}. Coverage does not measure skill.`
        : "";
    const chart = $("activity");
    chart.replaceChildren();
    const max = Math.max(
      1,
      ...Array.from({ length: 7 }, (_, i) => a[day(i - 6)] || 0),
    );
    for (let i = -6; i <= 0; i++) {
      const d = day(i),
        n = a[d] || 0;
      node("p", `${d}: ${n} study actions`, chart);
      const p = node("progress", "", chart);
      p.max = max;
      p.value = n;
      p.setAttribute("aria-label", d);
    }
  }
  $("export").onclick = () => {
    const url = URL.createObjectURL(
      new Blob([JSON.stringify(snapshot(), null, 2)], {
        type: "application/json",
      }),
    );
    const a = document.createElement("a");
    a.href = url;
    a.download = "interview-progress.json";
    a.click();
    setTimeout(() => URL.revokeObjectURL(url), 1000);
  };
  $("import").onchange = async (e) => {
    try {
      const f = e.target.files[0];
      if (!f) return;
      if (f.size > 1000000) throw Error("Backup too large");
      if (
        confirm(
          "Replace interview progress in this profile? Signed-in changes will also sync to the cloud.",
        )
      ) {
        restore(JSON.parse(await f.text()));
        $("backup-status").textContent = "Backup restored.";
      }
    } catch (err) {
      $("backup-status").textContent = err.message;
    } finally {
      e.target.value = "";
    }
  };
  window.InterviewBackup = { snapshot, restore };
  render();
  window.addEventListener("storage", render);
})();
