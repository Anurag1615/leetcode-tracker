(function (g) {
  const day = (d) =>
    `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, "0")}-${String(d.getDate()).padStart(2, "0")}`;
  const read = (k) => {
    try {
      return JSON.parse(localStorage.getItem(k) || "{}");
    } catch {
      return {};
    }
  };
  function record(state, key, done, date = new Date()) {
    if (!state || !key || !done) return;
    state._profileDates ??= {};
    if (!state._profileDates[key]) state._profileDates[key] = day(date);
  }
  function catalog() {
    const raw = g.LC_DATA.getRawCategories(),
      index = g.LC_DATA.getIndexData(),
      aliases = new Map(),
      items = new Map();
    function add(p, keys) {
      const id = p.num
        ? "lc:" + p.num
        : p.lc
          ? "slug:" + p.lc
          : "gfg:" + (p.gfg || p.slug || p.title);
      items.set(id, {
        id,
        title: p.title,
        diff: p.diff || "Unknown",
        slug: p.lc || p.slug,
      });
      for (const k of keys.filter(Boolean)) aliases.set(k, id);
    }
    raw.forEach((c) =>
      c.patterns.forEach((p) =>
        p.problems.forEach((q) =>
          add(q, [q.num, q.slug, q.lc, !q.lc && q.gfg]),
        ),
      ),
    );
    index.forEach((c, i) =>
      c.patterns.forEach((p, j) =>
        p.problems.forEach((q, k) => {
          const id = aliases.get(q.num) || aliases.get(q.slug);
          if (id) aliases.set(`${i}-${j}-${k}`, id);
        }),
      ),
    );
    (g.DP_DATA_INLINE || []).forEach((p) =>
      p.problems.forEach((q) => add(q, [q.num, q.lc, !q.lc && q.gfg, q.slug])),
    );
    return { items, aliases };
  }
  function summarize(state, bt = {}, btCatalog = {}, today = new Date()) {
    const { items, aliases } = catalog(),
      solved = new Map(),
      dates = new Map();
    function take(key, dateKey) {
      const id = aliases.get(key);
      if (!id) return;
      solved.set(id, items.get(id));
      const d = state._profileDates?.[dateKey];
      if (
        /^\d{4}-\d{2}-\d{2}$/.test(d || "") &&
        (!dates.has(id) || d < dates.get(id))
      )
        dates.set(id, d);
    }
    for (const [k, v] of Object.entries(state)) {
      if (k === "_profileDates" || k === "backtracking") continue;
      if (v?.solved === true) take(k, k);
      else if (v && typeof v === "object")
        for (const [id, done] of Object.entries(v))
          if (done === true) take(id, k + ":" + id);
    }
    for (const [key, v] of Object.entries(bt))
      if (v === true && btCatalog[key]) {
        const p = btCatalog[key],
          id =
            aliases.get(p.slug) ||
            aliases.get(p.title.match(/^LC (\d+)/)?.[1]) ||
            "bt:" + key;
        solved.set(
          id,
          items.get(id) || {
            ...p,
            id,
            diff: p.diff === "Med" ? "Medium" : p.diff,
          },
        );
        const d = state._profileDates?.["bt:" + key];
        if (d && (!dates.has(id) || d < dates.get(id))) dates.set(id, d);
      }
    const activity = {};
    for (const [id, d] of dates) {
      if (d > day(today)) continue;
      (activity[d] ??= []).push(solved.get(id));
    }
    const days = Object.keys(activity).sort();
    let longest = 0,
      run = 0,
      prev = "";
    for (const d of days) {
      const t = new Date(d + "T12:00:00");
      t.setDate(t.getDate() - 1);
      run = day(t) === prev ? run + 1 : 1;
      longest = Math.max(longest, run);
      prev = d;
    }
    let current = 0,
      t = new Date(today);
    if (!activity[day(t)]) t.setDate(t.getDate() - 1);
    while (activity[day(t)]) {
      current++;
      t.setDate(t.getDate() - 1);
    }
    return {
      solved: [...solved.values()],
      activity,
      current,
      longest,
      undated: solved.size - dates.size,
    };
  }
  g.ProfileModel = { day, read, record, summarize };
})(typeof window === "undefined" ? globalThis : window);
