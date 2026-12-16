(() => {
  const items = [...document.querySelectorAll("[data-study-id]")];
  const status = document.getElementById("study-count");
  const key = (item) => "design-study:" + item.dataset.studyId;
  const book = document.querySelector(".book-grid");
  let active = null;
  const button = document.createElement("button");
  button.id = "study-current";
  button.type = "button";
  function paint(item) {
    if (!item) return;
    const yes = item.dataset.studied === "true";
    button.setAttribute("aria-pressed", yes);
    button.textContent =
      (yes ? "Studied ✓" : "Mark studied") +
      (item.dataset.number ? " · Q" + item.dataset.number : "");
  }
  function count() {
    if (status)
      status.textContent =
        items.filter((x) => x.dataset.studied === "true").length +
        " of " +
        items.length +
        " studied";
  }
  function read() {
    for (const item of items) {
      let done = false;
      try {
        done = InterviewStorage.getItem(key(item)) === "1";
      } catch {}
      item.dataset.studied = String(done);
      const link = document.querySelector(
        '[data-index="' + item.dataset.number + '"]',
      );
      if (link) link.classList.toggle("studied", done);
    }
    count();
    paint(active);
  }
  if (items.length === 1 || book) {
    if (book) {
      const box = document.createElement("div");
      box.className = "reading-bar";
      box.append(button);
      const top = document.createElement("a");
      top.href = "#book-search";
      top.textContent = "Search & index";
      box.append(top);
      book.before(box);
    } else document.querySelector("main h1")?.after(button);
    let scheduled = false;
    function update() {
      scheduled = false;
      const visible = items.filter((x) => !x.hidden);
      let lo = 0,
        hi = visible.length;
      while (lo < hi) {
        const mid = (lo + hi) >> 1;
        if (visible[mid].getBoundingClientRect().top <= 175) lo = mid + 1;
        else hi = mid;
      }
      active = visible[Math.max(0, lo - 1)];
      button.disabled = !active;
      paint(active);
    }
    function schedule() {
      if (!scheduled) {
        scheduled = true;
        requestAnimationFrame(update);
      }
    }
    if (book) {
      addEventListener("scroll", schedule, { passive: true });
      addEventListener("resize", schedule);
      document.addEventListener("book-filter", update);
    }
    update();
    button.onclick = () => {
      update();
      if (!active) return;
      const done = active.dataset.studied !== "true";
      try {
        InterviewStorage.setItem(key(active), done ? "1" : "0");
        read();
        if (done) document.dispatchEvent(new Event("study-complete"));
      } catch {
        button.textContent = "Unable to save on this device";
      }
    };
  }
  read();
  window.addEventListener("storage", read);
  for (const b of document.querySelectorAll("[data-copy]")) {
    b.addEventListener("click", async () => {
      const pre = b.parentElement.querySelector("pre");
      try {
        await navigator.clipboard.writeText(pre.textContent);
        b.textContent = "Copied";
      } catch {
        const selection = getSelection();
        selection.removeAllRanges();
        selection.selectAllChildren(pre);
        b.textContent = "Selected · copy manually";
      }
    });
  }
})();
