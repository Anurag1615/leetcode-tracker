(() => {
  const root = document.documentElement,
    button = document.getElementById("lp-theme"),
    toggle = document.querySelector(".lp-toggle"),
    nav = document.getElementById("lp-nav");
  let theme = "system";
  try {
    theme = localStorage.getItem("lp-theme") || "system";
  } catch {}
  function apply() {
    if (theme === "system") delete root.dataset.lpTheme;
    else root.dataset.lpTheme = theme;
    if (button) button.textContent = "Theme: " + theme;
  }
  apply();
  button?.addEventListener("click", () => {
    theme =
      { system: "light", light: "dark", dark: "system" }[theme] || "system";
    try {
      localStorage.setItem("lp-theme", theme);
    } catch {}
    apply();
  });
  toggle?.addEventListener("click", () => {
    const open = nav.classList.toggle("is-open");
    toggle.setAttribute("aria-expanded", String(open));
  });
  document.addEventListener("click", (e) => {
    document.querySelectorAll(".lp-menu[open]").forEach((d) => {
      if (!d.contains(e.target)) d.open = false;
    });
  });
  document.addEventListener("keydown", (e) => {
    if (e.key === "Escape") {
      document.querySelectorAll(".lp-menu[open]").forEach((d) => {
        d.open = false;
        d.querySelector("summary").focus();
      });
      nav?.classList.remove("is-open");
      toggle?.setAttribute("aria-expanded", "false");
    }
  });
})();
