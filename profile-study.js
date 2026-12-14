(() => {
  function update() {
    const store = window.InterviewStorage;
    const count = STUDY_KEYS.filter(
      (k) => store.getItem("design-study:" + k) === "1",
    ).length;
    const bar = document.getElementById("study-total");
    bar.max = STUDY_KEYS.length;
    bar.value = count;
    document.getElementById("study-summary").textContent =
      count + " of " + bar.max + " questions and guides studied";
    const {
      plan,
      done = {},
      reviews = {},
    } = JSON.parse(store.getItem("lc_interview_v1") || "{}");
    const due = Object.values(reviews).filter(
      (r) => r.due <= Date.now(),
    ).length;
    document.getElementById("study-plan").textContent = plan
      ? [
          plan.role,
          "Day " + (plan.day || 1) + " of " + plan.days,
          Object.values(done).filter(Boolean).length + " tasks complete",
          due + " reviews due",
        ].join(" · ")
      : "Choose a study plan to track daily tasks.";
  }
  update();
  window.addEventListener("storage", update);
})();
