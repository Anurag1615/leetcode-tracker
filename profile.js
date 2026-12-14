(() => {
  const M = window.ProfileModel,
    $ = (id) => document.getElementById(id);
  let user = null;
  window.state = M.read("lc_tracker_v2");
  function render() {
    const state = user ? window.state : { ...M.read("lc_tracker_v2") };
    const bt = user
      ? state.backtracking || {}
      : { ...M.read("bt_v2_done"), ...state.backtracking };
    if (!user)
      state._profileDates = {
        ...state._profileDates,
        ...M.read("bt_profile_dates"),
      };
    const s = M.summarize(state, bt, window.BT_PROFILE);
    $("total").textContent = s.solved.length;
    $("current").textContent = s.current + " days";
    $("longest").textContent = s.longest + " days";
    $("undated").textContent = s.undated
      ? `${s.undated} solved questions have no recorded date.`
      : "";
    $("difficulty").replaceChildren();
    for (const d of ["Easy", "Medium", "Hard", "Unknown"]) {
      const n = s.solved.filter((p) => p.diff === d).length;
      if (d === "Unknown" && !n) continue;
      const el = document.createElement("span");
      el.textContent = d + " " + n;
      $("difficulty").append(el);
    }
    const today = new Date(),
      start = new Date(today);
    start.setDate(start.getDate() - 364);
    const offset = start.getDay();
    $("heatmap").replaceChildren();
    $("months").replaceChildren();
    for (let i = 0; i < offset; i++)
      $("heatmap").append(document.createElement("span"));
    let active = 0,
      lastMonth = -1;
    function select(d) {
      $("selected-day").textContent = d;
      $("day-list").replaceChildren();
      for (const p of s.activity[d] || []) {
        const li = document.createElement("li");
        li.textContent = p.title;
        $("day-list").append(li);
      }
      if (!s.activity[d]) $("day-list").textContent = "No recorded solves.";
    }
    for (let i = 0; i < 365; i++) {
      const d = new Date(start);
      d.setDate(d.getDate() + i);
      const k = M.day(d),
        n = s.activity[k]?.length || 0;
      if (n) active++;
      if (d.getMonth() !== lastMonth) {
        lastMonth = d.getMonth();
        const label = document.createElement("span");
        label.style.gridColumn = String(Math.floor((i + offset) / 7) + 1);
        label.textContent = d.toLocaleString("en", { month: "short" });
        $("months").append(label);
      }
      const b = document.createElement("button");
      b.className = "heat-cell";
      b.dataset.level = Math.min(n, 4);
      b.title = `${k}: ${n} solved`;
      b.setAttribute("aria-label", b.title);
      b.onclick = () => select(k);
      $("heatmap").append(b);
    }
    $("active-days").textContent = `${active} active days in the last year`;
    select(M.day(today));
    $("recent").replaceChildren();
    for (const d of Object.keys(s.activity).sort().reverse().slice(0, 10)) {
      const li = document.createElement("li");
      li.textContent = d + " — " + s.activity[d].map((p) => p.title).join(", ");
      $("recent").append(li);
    }
    if (!$("recent").children.length)
      $("recent").textContent = "No dated activity yet.";
  }
  window.addEventListener("lp-auth", (e) => {
    user = e.detail;
    window.state = {};
    $("profile-name").textContent = user?.displayName || "Guest";
    $("scope").textContent = user
      ? "Account progress · cloud tracker"
      : "Local device progress · not account-specific";
    $("avatar").textContent = (user?.displayName || "Guest")[0];
    if (user?.photoURL) {
      const img = document.createElement("img");
      img.src = user.photoURL;
      img.alt = "Profile photo";
      $("avatar").replaceChildren(img);
    }
    render();
  });
  window.addEventListener("lp-progress", render);
  window.addEventListener("storage", render);
  render();
})();
