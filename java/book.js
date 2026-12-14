const search = document.querySelector("#book-search"),
  topic = document.querySelector("#book-topic"),
  cards = [...document.querySelectorAll(".book-content article")];
function filter() {
  let n = 0;
  for (const c of cards) {
    c.hidden = !!(
      (topic.value && c.dataset.topic !== topic.value) ||
      !c.textContent.toLowerCase().includes(search.value.trim().toLowerCase())
    );
    document.querySelector(`[data-index="${c.dataset.number}"]`).hidden =
      c.hidden;
    if (!c.hidden) n++;
  }
  document.querySelector("#book-count").textContent = n + " questions";
}
search.addEventListener("input", filter);
topic.addEventListener("change", filter);
filter();
