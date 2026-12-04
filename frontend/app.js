const API_URL = "/api";

// category id -> category name, filled in by loadCategories()
let categoryNames = {};

//  Small helpers 

// Shortcut: getElementById
function el(id) {
  return document.getElementById(id);
}

// Format a number as South African Rand, e.g. 1500 -> "R 1,500.00"
function formatMoney(amount) {
  return "R " + Number(amount).toLocaleString("en-ZA", { minimumFractionDigits: 2 });
}

// Show a red error message for 5 seconds
function showError(text) {
  const box = el("message");
  box.textContent = text;
  box.hidden = false;
  setTimeout(function () {
    box.hidden = true;
  }, 5000);
}

// Send a request to the API and return the JSON reply.
// method: "GET", "POST" or "DELETE". body: an object (optional).
async function callApi(path, method, body) {
  const options = {
    method: method,
    headers: { "Content-Type": "application/json" },
  };
  if (body) {
    options.body = JSON.stringify(body);
  }

  const response = await fetch(API_URL + path, options);

  // If the server says something went wrong, stop and show its message
  if (!response.ok) {
    let message = "Request failed (" + response.status + ")";
    try {
      const data = await response.json();
      if (data.message) message = data.message;
      else if (data.error) message = data.error + " (" + response.status + ")";
    } catch (e) {
      // reply wasn't JSON, keep the default message
    }
    throw new Error(message);
  }

  // 204 means "success, nothing to send back" (used by DELETE)
  if (response.status === 204) return null;
  return response.json();
}

//  Categories 

async function loadCategories() {
  const categories = await callApi("/categories", "GET");

  // Remember names so the transaction table can show them
  categoryNames = {};
  for (const category of categories) {
    categoryNames[category.id] = category.name;
  }

  // 1) Fill the category list
  // 1) Fill the category list
  const list = el("categoryList");
  list.innerHTML = "";
  for (const category of categories) {
    const item = document.createElement("li");

    const nameText = document.createElement("span");
    nameText.textContent = category.name;

    const deleteButton = document.createElement("button");
    deleteButton.textContent = "Delete";
    deleteButton.className = "danger";
    deleteButton.onclick = function () {
      deleteCategory(category.id);
    };

    item.append(nameText, deleteButton);
    list.appendChild(item);
  }

  // 2) Fill the dropdown used in the transaction form
  const dropdown = el("tCategory");
  dropdown.innerHTML = "";
  for (const category of categories) {
    dropdown.add(new Option(category.name, category.id));
  }
}

async function addCategory(event) {
  event.preventDefault(); // stop the page from reloading
  try {
    await callApi("/categories", "POST", { name: el("categoryName").value });
    el("categoryName").value = "";
    await loadCategories();
  } catch (error) {
    showError(error.message);
  }
}

async function deleteCategory(id) {
  try {
    await callApi("/categories/" + id, "DELETE");
    await loadCategories();
  } catch (error) {
    showError(error.message);
  }
}

//  Transactions 

async function loadTransactions() {
  const transactions = await callApi("/transactions", "GET");

  const tableBody = el("transactionBody");
  tableBody.innerHTML = "";

  for (const t of transactions) {
    const row = document.createElement("tr");

    // Plain text columns: date, description, category, type
    const columns = [t.transactionDate, t.description, categoryNames[t.categoryId], t.type];
    for (const value of columns) {
      const cell = document.createElement("td");
      cell.textContent = value;
      row.appendChild(cell);
    }

    // Amount column (green for income, red for expense)
    const amountCell = document.createElement("td");
    amountCell.textContent = formatMoney(t.amount);
    amountCell.className = t.type === "INCOME" ? "income" : "expense";
    row.appendChild(amountCell);

    // Delete button column
    const actionCell = document.createElement("td");
    const deleteButton = document.createElement("button");
    deleteButton.textContent = "Delete";
    deleteButton.className = "danger";
    deleteButton.onclick = function () {
      deleteTransaction(t.id);
    };
    actionCell.appendChild(deleteButton);
    row.appendChild(actionCell);

    tableBody.appendChild(row);
  }
}

async function addTransaction(event) {
  event.preventDefault();
  try {
    const newTransaction = {
      description: el("tDescription").value,
      amount: Number(el("tAmount").value),
      type: el("tType").value,
      transactionDate: el("tDate").value,
      categoryId: Number(el("tCategory").value),
    };
    await callApi("/transactions", "POST", newTransaction);
    el("transactionForm").reset();
    await refreshTransactionsAndSummary();
  } catch (error) {
    showError(error.message);
  }
}

async function deleteTransaction(id) {
  try {
    await callApi("/transactions/" + id, "DELETE");
    await refreshTransactionsAndSummary();
  } catch (error) {
    showError(error.message);
  }
}

//  Monthly summary 

async function loadSummary() {
  const monthValue = el("summaryMonth").value; // looks like "2026-12"
  if (!monthValue) return;

    // The backend has no summary endpoint, so we add the numbers up here.
  const transactions = await callApi("/transactions", "GET");

  let income = 0;
  let expenses = 0;
  for (const t of transactions) {
    // transactionDate looks like "2026-12-04", monthValue like "2026-12"
    if (!t.transactionDate || !t.transactionDate.startsWith(monthValue)) continue;
    if (t.type === "INCOME") income += t.amount;
    else expenses += t.amount;
  }

  el("sumIncome").textContent = formatMoney(income);
  el("sumExpenses").textContent = formatMoney(expenses);
  el("sumBalance").textContent = formatMoney(income - expenses);
}

async function onSummaryClick() {
  try {
    await loadSummary();
  } catch (error) {
    showError(error.message);
  }
}

//  Start-up 

// Reload the transaction table and the summary together
async function refreshTransactionsAndSummary() {
  await loadTransactions();
  await loadSummary();
}

async function startApp() {
  // Default the month picker to the current month, e.g. "2026-12"
  el("summaryMonth").value = new Date().toISOString().slice(0, 7);

  try {
    await loadCategories();
    await refreshTransactionsAndSummary();
  } catch (error) {
    showError(error.message);
  }
}

// Connect the forms and button to their functions
el("categoryForm").addEventListener("submit", addCategory);
el("transactionForm").addEventListener("submit", addTransaction);
el("summaryBtn").addEventListener("click", onSummaryClick);

startApp();