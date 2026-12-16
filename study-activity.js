(() => {
  function record() {
    try {
      const k = "lc-activity-v1",
        a = JSON.parse(window.InterviewStorage.getItem(k) || "{}"),
        d = new Date(),
        day = [
          d.getFullYear(),
          String(d.getMonth() + 1).padStart(2, "0"),
          String(d.getDate()).padStart(2, "0"),
        ].join("-");
      a[day] = (a[day] || 0) + 1;
      window.InterviewStorage.setItem(k, JSON.stringify(a));
    } catch {}
  }
  document.addEventListener("study-complete", record);
  document.addEventListener("change", (e) => {
    if (e.target.matches("#tasks input:checked")) record();
  });
  document.addEventListener("click", (e) => {
    if (e.target.closest("#revision button,#tasks button")) record();
  });
})();
