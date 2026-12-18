"use strict";

/* MoneyTracker frontend: plain JavaScript, talks to the REST API under /api (proxied by nginx).
   JSON shape used by the API (must match the backend DTOs):
     Category:    { id, name }
     Transaction: { id, description, amount, type: "INCOME"|"EXPENSE", transactionDate: "yyyy-MM-dd", categoryId }
     Summary:     { totalIncome, totalExpenses, netBalance }                                            */

const API_URL = "/api";
const STARTER_CATEGORIES = ["Food", "Transport", "Salary", "Rent", "Utilities", "Entertainment"];
const MONTH_NAMES = ["January", "February", "March", "April", "May", "June", "July",
  "August", "September", "October", "November", "December"];

const state = {
  categories: [],
  month: currentMonth(),   // { year, month } with month 1-12
  editingId: null,         // id of the transaction being edited, or null when adding
};

/* ====================== Small helpers ====================== */

const $ = (id) => document.getElementById(id);

// Tiny DOM builder: h("button", { class: "btn", onclick: fn }, "Text", childNode)
function h(tag, attrs = {}, ...children) {
  const node = document.createElement(tag);
  for (const [key, value] of Object.entries(attrs)) {
    if (value === false || value == null) continue;
    if (key.startsWith("on")) node.addEventListener(key.slice(2), value);
    else if (key === "class") node.className = value;
    else node.setAttribute(key, value === true ? "" : value);
  }
  for (const child of children) {
    if (child == null) continue;
    node.append(child instanceof Node ? child : document.createTextNode(String(child)));
  }
  return node;
}

function currentMonth() {
  const now = new Date();
  return { year: now.getFullYear(), month: now.getMonth() + 1 };
}

const pad = (n) => String(n).padStart(2, "0");

// Today as yyyy-MM-dd in the user's own time zone (toISOString would use UTC and can be a day off)
function todayString() {
  const d = new Date();
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())}`;
}

function monthRange({ year, month }) {
  const lastDay = new Date(year, month, 0).getDate();
  return { from: `${year}-${pad(month)}-01`, to: `${year}-${pad(month)}-${pad(lastDay)}` };
}

// "R 1 500,00" (South African formatting)
function formatMoney(amount) {
  const n = Number(amount) || 0;
  const text = Math.abs(n).toLocaleString("en-ZA", { minimumFractionDigits: 2, maximumFractionDigits: 2 });
  return (n < 0 ? "-R " : "R ") + text;
}

// "2026-11-28" -> "28 Nov 2026" (parsed by hand so time zones can never shift the day)
function formatDate(iso) {
  if (!iso) return "";
  const [y, m, d] = iso.split("-").map(Number);
  return `${d} ${MONTH_NAMES[m - 1].slice(0, 3)} ${y}`;
}

const round2 = (n) => Math.round(n * 100) / 100;

function categoryName(id) {
  const category = state.categories.find((c) => c.id === id);
  return category ? category.name : "Unknown";
}

/* ====================== API ====================== */

async function api(path, method = "GET", body) {
  const options = { method, headers: { Accept: "application/json" } };
  if (body !== undefined) {
    options.headers["Content-Type"] = "application/json";
    options.body = JSON.stringify(body);
  }

  let response;
  try {
    response = await fetch(API_URL + path, options);
  } catch (networkError) {
    const err = new Error("Can't reach the server. Check that the backend is running.");
    err.network = true;
    throw err;
  }

  if (!response.ok) {
    let message = `Something went wrong (${response.status})`;
    try {
      const data = await response.json();
      if (data.message) message = data.message;
    } catch (ignored) { /* reply wasn't JSON (for example nginx "502 Bad Gateway") */ }
    if (response.status === 502 || response.status === 503 || response.status === 504) {
      message = "The server is starting up or unavailable. Please try again in a moment.";
    }
    const err = new Error(message);
    err.status = response.status;
    throw err;
  }

  if (response.status === 204) return null;
  return response.json();
}

/* ====================== Toasts, banner, confirm ====================== */

function toast(text, kind = "success") {
  const box = h("div", { class: "toast " + kind, role: kind === "error" ? "alert" : "status" }, text);
  const stack = $("toasts");
  stack.append(box);
  while (stack.children.length > 3) stack.firstElementChild.remove(); // keep at most 3 on screen
  setTimeout(() => box.remove(), kind === "error" ? 6000 : 3000);
}

function showBanner(text) {
  $("bannerText").textContent = text;
  $("banner").hidden = false;
}

function hideBanner() {
  $("banner").hidden = true;
}

// Run an action and show any error as a toast. Returns true if it worked.
async function attempt(action) {
  try {
    await action();
    return true;
  } catch (error) {
    toast(error.message, "error");
    return false;
  }
}

function confirmDialog(title, text, okLabel = "Delete") {
  const dialog = $("confirmDialog");
  $("confirmTitle").textContent = title;
  $("confirmText").textContent = text;
  $("confirmOk").textContent = okLabel;
  return new Promise((resolve) => {
    dialog.addEventListener("close", () => resolve(dialog.returnValue === "ok"), { once: true });
    dialog.returnValue = "cancel";
    dialog.showModal();
  });
}

/* ====================== Navigation ====================== */

const VIEWS = ["dashboard", "transactions", "categories"];

function currentView() {
  const name = location.hash.replace("#/", "");
  return VIEWS.includes(name) ? name : "dashboard";
}

async function showView() {
  const view = currentView();
  for (const name of VIEWS) {
    $("view-" + name).hidden = name !== view;
  }
  document.querySelectorAll("[data-nav]").forEach((link) => {
    const active = link.dataset.nav === view;
    link.classList.toggle("active", active);
    if (active) link.setAttribute("aria-current", "page");
    else link.removeAttribute("aria-current");
  });
  await refresh();
}

// Reload whatever the current page shows
async function refresh() {
  try {
    await loadCategories();
    const view = currentView();
    if (view === "dashboard") await loadDashboard();
    else if (view === "transactions") await loadTransactions();
    else await loadCategoryPage();
    hideBanner();
  } catch (error) {
    if (error.network || [502, 503, 504].includes(error.status)) showBanner(error.message);
    else toast(error.message, "error");
  }
}

/* ====================== Categories ====================== */

async function loadCategories() {
  state.categories = await api("/categories");

  // Filter dropdown (keeps the current selection if it still exists)
  const filter = $("fCategory");
  const previous = filter.value;
  filter.replaceChildren(new Option("All categories", ""));
  for (const c of state.categories) filter.add(new Option(c.name, c.id));
  filter.value = state.categories.some((c) => String(c.id) === previous) ? previous : "";

  // Add/edit dialog dropdown
  fillCategorySelect($("tCategory"));
}

function fillCategorySelect(select, selectedId) {
  select.replaceChildren();
  for (const c of state.categories) select.add(new Option(c.name, c.id));
  if (selectedId != null) select.value = String(selectedId);
}

async function loadCategoryPage() {
  const transactions = await api("/transactions");
  const counts = {};
  for (const t of transactions) counts[t.categoryId] = (counts[t.categoryId] || 0) + 1;

  const list = $("categoryList");
  list.replaceChildren();
  $("catEmpty").hidden = state.categories.length > 0;

  for (const c of state.categories) {
    const used = counts[c.id] || 0;
    const item = h("li", {},
      h("div", { class: "cat-name" },
        h("strong", {}, c.name),
        h("span", { class: "badge count" }, used === 1 ? "1 transaction" : `${used} transactions`)),
      h("div", { class: "cat-actions" },
        h("button", { class: "link-btn", type: "button", onclick: () => startRename(item, c) }, "Rename"),
        h("button", { class: "link-btn danger-text", type: "button", onclick: () => deleteCategory(c, used) }, "Delete")));
    list.append(item);
  }
}

// Turn the name into an input so it can be edited in place
function startRename(item, category) {
  const input = h("input", { value: category.name, maxlength: "100", "aria-label": "Category name" });
  const save = async () => {
    const name = input.value.trim();
    if (!name) { toast("Category name can't be empty", "error"); return; }
    if (name === category.name) { await refresh(); return; }
    const ok = await attempt(() => api("/categories/" + category.id, "PUT", { name }));
    if (ok) { toast("Category renamed"); await refresh(); }
  };
  const cancel = () => refresh();

  input.addEventListener("keydown", (e) => {
    if (e.key === "Enter") { e.preventDefault(); save(); }
    if (e.key === "Escape") cancel();
  });

  item.replaceChildren(
    h("div", { class: "cat-name" }, input),
    h("div", { class: "cat-actions" },
      h("button", { class: "link-btn", type: "button", onclick: save }, "Save"),
      h("button", { class: "link-btn", type: "button", onclick: cancel }, "Cancel")));
  input.focus();
  input.select();
}

async function addCategory(event) {
  event.preventDefault();
  const input = $("categoryName");
  const name = input.value.trim();
  if (!name) return;
  const ok = await attempt(() => api("/categories", "POST", { name }));
  if (ok) {
    input.value = "";
    toast(`Category "${name}" added`);
    await refresh();
  }
}

async function deleteCategory(category, used) {
  const text = used > 0
    ? `"${category.name}" is used by ${used} transaction${used === 1 ? "" : "s"}, so it can't be deleted until those are removed or moved.`
    : `Delete the category "${category.name}"?`;
  if (used > 0) { toast(text, "error"); return; }
  if (!(await confirmDialog("Delete category", text))) return;
  const ok = await attempt(() => api("/categories/" + category.id, "DELETE"));
  if (ok) { toast("Category deleted"); await refresh(); }
}

async function addStarterCategories() {
  const existing = new Set(state.categories.map((c) => c.name.toLowerCase()));
  const ok = await attempt(async () => {
    for (const name of STARTER_CATEGORIES) {
      if (!existing.has(name.toLowerCase())) await api("/categories", "POST", { name });
    }
  });
  if (ok) toast("Starter categories added");
  await refresh();
}

/* ====================== Dashboard ====================== */

function updateMonthLabel() {
  $("monthLabel").textContent = `${MONTH_NAMES[state.month.month - 1]} ${state.month.year}`;
  const now = currentMonth();
  $("thisMonth").hidden = now.year === state.month.year && now.month === state.month.month;
}

function shiftMonth(delta) {
  let { year, month } = state.month;
  month += delta;
  if (month < 1) { month = 12; year--; }
  if (month > 12) { month = 1; year++; }
  state.month = { year, month };
  refresh();
}

async function loadDashboard() {
  updateMonthLabel();
  const { from, to } = monthRange(state.month);

  const [summary, transactions] = await Promise.all([
    api(`/summary?year=${state.month.year}&month=${state.month.month}`),
    api(`/transactions?from=${from}&to=${to}`),
  ]);

  $("sumIncome").textContent = formatMoney(summary.totalIncome);
  $("sumExpenses").textContent = formatMoney(summary.totalExpenses);
  $("sumBalance").textContent = formatMoney(summary.netBalance);
  document.querySelector(".stat.balance").classList.toggle("negative", summary.netBalance < 0);

  $("welcome").hidden = state.categories.length > 0;
  renderBreakdown(transactions);
  renderRecent(transactions);
}

function renderBreakdown(transactions) {
  const totals = {};
  let all = 0;
  for (const t of transactions) {
    if (t.type !== "EXPENSE") continue;
    totals[t.categoryId] = (totals[t.categoryId] || 0) + t.amount;
    all += t.amount;
  }

  const box = $("breakdown");
  box.replaceChildren();
  const rows = Object.entries(totals).sort((a, b) => b[1] - a[1]);
  if (rows.length === 0) {
    box.append(h("p", { class: "muted" }, "No expenses this month."));
    return;
  }
  for (const [id, total] of rows) {
    const percent = Math.round((total / all) * 100);
    box.append(h("div", { class: "bar-row" },
      h("div", { class: "bar-label" },
        h("span", {}, categoryName(Number(id))),
        h("strong", {}, `${formatMoney(total)} · ${percent}%`)),
      h("div", { class: "bar-track" },
        h("div", { class: "bar-fill", style: `width:${percent}%` }))));
  }
}

function renderRecent(transactions) {
  const list = $("recent");
  list.replaceChildren();
  if (transactions.length === 0) {
    list.append(h("li", {}, h("span", { class: "muted" }, "Nothing recorded this month yet.")));
    return;
  }
  for (const t of transactions.slice(0, 6)) {
    list.append(h("li", {},
      h("div", { class: "recent-main" },
        h("strong", {}, t.description),
        h("small", {}, `${formatDate(t.transactionDate)} · ${categoryName(t.categoryId)}`)),
      amountNode(t)));
  }
}

function amountNode(t) {
  const sign = t.type === "INCOME" ? "+" : "−";
  return h("span", { class: "amount " + t.type.toLowerCase() }, `${sign} ${formatMoney(t.amount)}`);
}

/* ====================== Transactions list ====================== */

function filtersAreActive() {
  return ["fType", "fCategory", "fFrom", "fTo", "fSearch"].some((id) => $(id).value.trim() !== "");
}

async function loadTransactions() {
  const params = new URLSearchParams();
  if ($("fType").value) params.set("type", $("fType").value);
  if ($("fCategory").value) params.set("categoryId", $("fCategory").value);
  if ($("fFrom").value) params.set("from", $("fFrom").value);
  if ($("fTo").value) params.set("to", $("fTo").value);

  let transactions = await api("/transactions" + (params.toString() ? "?" + params : ""));

  const search = $("fSearch").value.trim().toLowerCase();
  if (search) transactions = transactions.filter((t) => t.description.toLowerCase().includes(search));

  renderTransactionTable(transactions);
}

function renderTransactionTable(transactions) {
  const body = $("txBody");
  body.replaceChildren();

  $("txEmpty").hidden = transactions.length > 0;
  $("txTable").hidden = transactions.length === 0;
  $("txEmptyHint").textContent = filtersAreActive()
    ? "Try changing or clearing the filters."
    : "Use the “Add transaction” button to record your first one.";

  let income = 0, expenses = 0;
  for (const t of transactions) {
    if (t.type === "INCOME") income += t.amount; else expenses += t.amount;

    body.append(h("tr", {},
      h("td", { "data-label": "Date" }, formatDate(t.transactionDate)),
      h("td", { "data-label": "Description" }, t.description),
      h("td", { "data-label": "Category" }, categoryName(t.categoryId)),
      h("td", { "data-label": "Type" },
        h("span", { class: "badge " + t.type.toLowerCase() }, t.type === "INCOME" ? "Income" : "Expense")),
      h("td", { class: "num", "data-label": "Amount" }, amountNode(t)),
      h("td", { class: "actions" },
        h("button", { class: "link-btn", type: "button", onclick: () => openTransactionDialog(t) }, "Edit"),
        h("button", { class: "link-btn danger-text", type: "button", onclick: () => deleteTransaction(t) }, "Delete"))));
  }

  $("listSummary").textContent = transactions.length === 0 ? "" :
    `${transactions.length} transaction${transactions.length === 1 ? "" : "s"} · ` +
    `income ${formatMoney(round2(income))} · expenses ${formatMoney(round2(expenses))}`;
}

async function deleteTransaction(t) {
  const text = `Delete “${t.description}” (${formatMoney(t.amount)} on ${formatDate(t.transactionDate)})?`;
  if (!(await confirmDialog("Delete transaction", text))) return;
  const ok = await attempt(() => api("/transactions/" + t.id, "DELETE"));
  if (ok) { toast("Transaction deleted"); await refresh(); }
}

/* ====================== Add / edit transaction dialog ====================== */

function openTransactionDialog(transaction) {
  state.editingId = transaction ? transaction.id : null;
  $("txDialogTitle").textContent = transaction ? "Edit transaction" : "Add transaction";
  $("formError").hidden = true;

  fillCategorySelect($("tCategory"), transaction ? transaction.categoryId : null);
  const noCategories = state.categories.length === 0;
  $("noCategoryHint").hidden = !noCategories;
  $("saveTx").disabled = noCategories;

  const type = transaction ? transaction.type : "EXPENSE";
  $(type === "INCOME" ? "typeIncome" : "typeExpense").checked = true;
  $("tAmount").value = transaction ? transaction.amount : "";
  $("tDescription").value = transaction ? transaction.description : "";
  $("tDate").value = transaction ? transaction.transactionDate : todayString();

  $("txDialog").showModal();
  $("tAmount").focus();
}

function showFormError(text) {
  $("formError").textContent = text;
  $("formError").hidden = false;
}

async function saveTransaction(event) {
  event.preventDefault();

  const transaction = {
    description: $("tDescription").value.trim(),
    amount: Number($("tAmount").value),
    type: document.querySelector('input[name="tType"]:checked').value,
    transactionDate: $("tDate").value,
    categoryId: Number($("tCategory").value),
  };

  // Friendly checks first (the backend checks everything again)
  if (!transaction.amount || transaction.amount <= 0) return showFormError("Enter an amount greater than zero.");
  if (!transaction.description) return showFormError("Enter a description.");
  if (!transaction.transactionDate) return showFormError("Choose a date.");
  if (!transaction.categoryId) return showFormError("Choose a category.");

  const button = $("saveTx");
  button.disabled = true;
  try {
    if (state.editingId == null) await api("/transactions", "POST", transaction);
    else await api("/transactions/" + state.editingId, "PUT", transaction);
    $("txDialog").close();
    toast(state.editingId == null ? "Transaction added" : "Transaction updated");
    await refresh();
  } catch (error) {
    showFormError(error.message);
  } finally {
    button.disabled = false;
  }
}

/* ====================== Wiring ====================== */

$("addBtn").addEventListener("click", () => openTransactionDialog(null));
$("transactionForm").addEventListener("submit", saveTransaction);
$("categoryForm").addEventListener("submit", addCategory);
$("starterBtn").addEventListener("click", addStarterCategories);
$("starterBtn2").addEventListener("click", addStarterCategories);
$("retryBtn").addEventListener("click", refresh);
$("prevMonth").addEventListener("click", () => shiftMonth(-1));
$("nextMonth").addEventListener("click", () => shiftMonth(1));
$("thisMonth").addEventListener("click", () => { state.month = currentMonth(); refresh(); });

// Close buttons inside the transaction dialog, and the "Create one" link
document.querySelectorAll("#txDialog [data-close]").forEach((b) =>
  b.addEventListener("click", () => $("txDialog").close()));
document.querySelector("[data-close-link]").addEventListener("click", () => $("txDialog").close());

// Click on the dark backdrop closes the dialogs
for (const id of ["txDialog", "confirmDialog"]) {
  $(id).addEventListener("click", (e) => {
    const box = $(id).getBoundingClientRect();
    const outside = e.clientX < box.left || e.clientX > box.right || e.clientY < box.top || e.clientY > box.bottom;
    if (outside) $(id).close("cancel");
  });
}

// Filters apply as soon as they change (search waits a moment while typing)
let searchTimer;
for (const id of ["fType", "fCategory", "fFrom", "fTo"]) $(id).addEventListener("change", loadTransactionsSafely);
$("fSearch").addEventListener("input", () => { clearTimeout(searchTimer); searchTimer = setTimeout(loadTransactionsSafely, 250); });
$("filters").addEventListener("submit", (e) => e.preventDefault());
$("clearFilters").addEventListener("click", () => {
  $("filters").reset();
  loadTransactionsSafely();
});

async function loadTransactionsSafely() {
  await attempt(loadTransactions);
}

window.addEventListener("hashchange", showView);
showView();
