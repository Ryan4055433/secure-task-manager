const authStatus = document.getElementById("authStatus");
const logoutBtn = document.getElementById("logoutBtn");
const tabRegister = document.getElementById("tabRegister");
const tabLogin = document.getElementById("tabLogin");
const registerForm = document.getElementById("registerForm");
const loginForm = document.getElementById("loginForm");
const authMessage = document.getElementById("authMessage");
const taskForm = document.getElementById("taskForm");
const taskMessage = document.getElementById("taskMessage");
const taskList = document.getElementById("taskList");
const refreshBtn = document.getElementById("refreshBtn");

const API_BASE = "";
const TOKEN_KEY = "taskmanager_token";

const state = {
  token: localStorage.getItem(TOKEN_KEY),
};

function setMessage(el, text, isError = false) {
  el.textContent = text;
  el.classList.toggle("error", isError);
}

function setAuthStatus() {
  if (state.token) {
    authStatus.textContent = "Signed in";
    authStatus.classList.remove("offline");
  } else {
    authStatus.textContent = "Not signed in";
    authStatus.classList.add("offline");
  }
}

function setToken(token) {
  state.token = token;
  if (token) {
    localStorage.setItem(TOKEN_KEY, token);
  } else {
    localStorage.removeItem(TOKEN_KEY);
  }
  setAuthStatus();
}

async function api(path, options = {}) {
  const headers = {
    "Content-Type": "application/json",
    ...(options.headers || {}),
  };
  if (state.token) {
    headers.Authorization = `Bearer ${state.token}`;
  }

  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers,
  });

  if (!response.ok) {
    const payload = await response.json().catch(() => ({}));
    const message = payload.message || payload.error || response.statusText;
    throw new Error(message);
  }
  return response.json().catch(() => ({}));
}

function switchTab(tab) {
  if (tab === "register") {
    tabRegister.classList.add("active");
    tabLogin.classList.remove("active");
    registerForm.classList.remove("hidden");
    loginForm.classList.add("hidden");
  } else {
    tabLogin.classList.add("active");
    tabRegister.classList.remove("active");
    loginForm.classList.remove("hidden");
    registerForm.classList.add("hidden");
  }
  setMessage(authMessage, "");
}

async function handleRegister(event) {
  event.preventDefault();
  setMessage(authMessage, "Creating account...");
  const formData = new FormData(registerForm);
  const payload = Object.fromEntries(formData.entries());
  try {
    await api("/api/auth/register", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    setMessage(authMessage, "Account created. You can log in now.");
    switchTab("login");
  } catch (error) {
    setMessage(authMessage, error.message, true);
  }
}

async function handleLogin(event) {
  event.preventDefault();
  setMessage(authMessage, "Signing in...");
  const formData = new FormData(loginForm);
  const payload = Object.fromEntries(formData.entries());
  try {
    const data = await api("/api/auth/login", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    setToken(data.token);
    setMessage(authMessage, "Signed in successfully.");
    await loadTasks();
  } catch (error) {
    setMessage(authMessage, error.message, true);
  }
}

async function handleTaskCreate(event) {
  event.preventDefault();
  if (!state.token) {
    setMessage(taskMessage, "Please sign in first.", true);
    return;
  }
  setMessage(taskMessage, "Creating task...");
  const formData = new FormData(taskForm);
  const payload = Object.fromEntries(formData.entries());
  if (!payload.status) {
    payload.status = "PENDING";
  }
  try {
    await api("/api/tasks", {
      method: "POST",
      body: JSON.stringify(payload),
    });
    taskForm.reset();
    setMessage(taskMessage, "Task created.");
    await loadTasks();
  } catch (error) {
    setMessage(taskMessage, error.message, true);
  }
}

async function updateTask(id, data) {
  await api(`/api/tasks/${id}`, {
    method: "PUT",
    body: JSON.stringify(data),
  });
}

async function deleteTask(id) {
  await api(`/api/tasks/${id}`, {
    method: "DELETE",
  });
}

function renderTasks(tasks) {
  if (!tasks.length) {
    taskList.innerHTML = "<p class=\"muted\">No tasks yet. Add one above.</p>";
    return;
  }

  const escapeHtml = (value) =>
    String(value)
      .replace(/&/g, "&amp;")
      .replace(/</g, "&lt;")
      .replace(/>/g, "&gt;")
      .replace(/\"/g, "&quot;")
      .replace(/'/g, "&#39;");

  taskList.innerHTML = tasks
    .map((task) => {
      const created = new Date(task.createdAt).toLocaleString();
      const updated = new Date(task.updatedAt).toLocaleString();
      const safeTitle = escapeHtml(task.title);
      const safeDescription = escapeHtml(task.description || "");
      return `
        <div class="task" data-id="${task.id}" data-title="${safeTitle}" data-description="${safeDescription}">
          <div>
            <h3>${safeTitle}</h3>
            <p class="muted">${safeDescription || "No description"}</p>
          </div>
          <div class="task-meta">
            <span>Created: ${created}</span>
            <span>Updated: ${updated}</span>
          </div>
          <div class="task-controls">
            <select data-role="status">
              <option value="PENDING" ${task.status === "PENDING" ? "selected" : ""}>Pending</option>
              <option value="IN_PROGRESS" ${task.status === "IN_PROGRESS" ? "selected" : ""}>In progress</option>
              <option value="COMPLETED" ${task.status === "COMPLETED" ? "selected" : ""}>Completed</option>
            </select>
            <button class="ghost" data-action="update">Update</button>
            <button class="danger" data-action="delete">Delete</button>
          </div>
        </div>
      `;
    })
    .join("");
}

async function loadTasks() {
  if (!state.token) {
    taskList.innerHTML = "<p class=\"muted\">Sign in to view tasks.</p>";
    return;
  }
  setMessage(taskMessage, "Loading tasks...");
  try {
    const page = await api("/api/tasks?page=0&size=20&sort=createdAt,desc");
    renderTasks(page.content || []);
    setMessage(taskMessage, "");
  } catch (error) {
    setMessage(taskMessage, error.message, true);
  }
}

function handleTaskListClick(event) {
  const action = event.target.dataset.action;
  if (!action) return;
  const taskEl = event.target.closest(".task");
  const id = taskEl.dataset.id;
  const statusSelect = taskEl.querySelector("[data-role='status']");

  if (action === "update") {
    const title = taskEl.dataset.title || "";
    const description = taskEl.dataset.description || "";
    const payload = {
      title,
      description,
      status: statusSelect.value,
    };
    updateTask(id, payload)
      .then(() => loadTasks())
      .catch((error) => setMessage(taskMessage, error.message, true));
  }

  if (action === "delete") {
    deleteTask(id)
      .then(() => loadTasks())
      .catch((error) => setMessage(taskMessage, error.message, true));
  }
}

logoutBtn.addEventListener("click", () => {
  setToken(null);
  setMessage(authMessage, "Signed out.");
  loadTasks();
});

tabRegister.addEventListener("click", () => switchTab("register"));
tabLogin.addEventListener("click", () => switchTab("login"));
registerForm.addEventListener("submit", handleRegister);
loginForm.addEventListener("submit", handleLogin);
taskForm.addEventListener("submit", handleTaskCreate);
refreshBtn.addEventListener("click", loadTasks);
taskList.addEventListener("click", handleTaskListClick);

setAuthStatus();
loadTasks();
