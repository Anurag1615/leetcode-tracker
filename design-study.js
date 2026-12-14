(() => {
  const boxes = [...document.querySelectorAll("[data-study]")];
  const status = document.getElementById("study-count");
  function count() {
    if (status)
      status.textContent =
        boxes.filter((b) => b.checked).length +
        " of " +
        boxes.length +
        " studied";
  }
  for (const box of boxes) {
    const key = "design-study:" + box.dataset.study;
    try {
      box.checked = InterviewStorage.getItem(key) === "1";
      box.addEventListener("change", () => {
        try {
          InterviewStorage.setItem(key, box.checked ? "1" : "0");
        } catch {
          box.checked = !box.checked;
          box
            .closest("label")
            ?.append(" Unable to save. Check browser storage.");
        }
        count();
      });
    } catch {
      box.disabled = true;
    }
  }
  count();
  for (const b of document.querySelectorAll("[data-copy]")) {
    b.addEventListener("click", async () => {
      const code = b.parentElement.querySelector("pre");
      try {
        await navigator.clipboard.writeText(code.innerText);
        b.textContent = "Copied";
      } catch {
        b.textContent = "Select code to copy";
      }
    });
  }
})();
