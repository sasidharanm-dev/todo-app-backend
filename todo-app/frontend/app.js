// Base URL of the Spring Boot backend. Change this if you deploy the
// backend somewhere other than localhost.
const API_BASE = "http://localhost:8080/api/tasks";

const taskForm = document.getElementById("task-form");
const titleInput = document.getElementById("title");
const descInput = document.getElementById("description");
const taskList = document.getElementById("task-list");
const statusMessage = document.getElementById("status-message");
const filterButtons = document.querySelectorAll(".filter-btn");

let currentFilter = "ALL";

// ---------- API calls ----------

async function fetchTasks(status = "ALL") {
    const url = status === "ALL" ? API_BASE : `${API_BASE}/status/${status}`;
    const res = await fetch(url);
    if (!res.ok) throw new Error("Failed to fetch tasks");
    return res.json();
}

async function createTask(task) {
    const res = await fetch(API_BASE, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(task),
    });
    if (!res.ok) throw new Error("Failed to create task");
    return res.json();
}

async function updateTaskStatus(id, task) {
    const res = await fetch(`${API_BASE}/${id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(task),
    });
    if (!res.ok) throw new Error("Failed to update task");
    return res.json();
}

async function deleteTask(id) {
    const res = await fetch(`${API_BASE}/${id}`, { method: "DELETE" });
    if (!res.ok) throw new Error("Failed to delete task");
}

// ---------- Rendering ----------

function renderTasks(tasks) {
    taskList.innerHTML = "";

    if (tasks.length === 0) {
        taskList.innerHTML = `<div class="empty-state">No tasks here yet.</div>`;
        return;
    }

    tasks.forEach((task) => {
        const li = document.createElement("li");
        li.className = "task-item";

        li.innerHTML = `
            <div class="task-info">
                <div class="task-title ${task.status === "COMPLETED" ? "completed" : ""}">
                    ${escapeHtml(task.title)}
                </div>
                ${task.description ? `<div class="task-desc">${escapeHtml(task.description)}</div>` : ""}
                <div class="task-actions">
                    <select data-id="${task.id}" class="status-select">
                        <option value="PENDING" ${task.status === "PENDING" ? "selected" : ""}>Pending</option>
                        <option value="IN_PROGRESS" ${task.status === "IN_PROGRESS" ? "selected" : ""}>In Progress</option>
                        <option value="COMPLETED" ${task.status === "COMPLETED" ? "selected" : ""}>Completed</option>
                    </select>
                    <button class="delete-btn" data-id="${task.id}">Delete</button>
                </div>
            </div>
        `;

        taskList.appendChild(li);
    });
}

function escapeHtml(str) {
    const div = document.createElement("div");
    div.textContent = str;
    return div.innerHTML;
}

function showMessage(msg) {
    statusMessage.textContent = msg;
    setTimeout(() => (statusMessage.textContent = ""), 2500);
}

// ---------- Event handling ----------

async function loadAndRenderTasks() {
    try {
        const tasks = await fetchTasks(currentFilter);
        renderTasks(tasks);
    } catch (err) {
        showMessage("Could not load tasks. Is the backend running?");
        console.error(err);
    }
}

taskForm.addEventListener("submit", async (e) => {
    e.preventDefault();
    const title = titleInput.value.trim();
    if (!title) return;

    try {
        await createTask({ title, description: descInput.value.trim(), status: "PENDING" });
        titleInput.value = "";
        descInput.value = "";
        showMessage("Task added.");
        loadAndRenderTasks();
    } catch (err) {
        showMessage("Could not add task.");
        console.error(err);
    }
});

taskList.addEventListener("change", async (e) => {
    if (!e.target.classList.contains("status-select")) return;
    const id = e.target.dataset.id;
    const newStatus = e.target.value;

    try {
        // Fetch current task data so we don't overwrite title/description
        const res = await fetch(`${API_BASE}/${id}`);
        const task = await res.json();
        await updateTaskStatus(id, { ...task, status: newStatus });
        showMessage("Task updated.");
        loadAndRenderTasks();
    } catch (err) {
        showMessage("Could not update task.");
        console.error(err);
    }
});

taskList.addEventListener("click", async (e) => {
    if (!e.target.classList.contains("delete-btn")) return;
    const id = e.target.dataset.id;

    try {
        await deleteTask(id);
        showMessage("Task deleted.");
        loadAndRenderTasks();
    } catch (err) {
        showMessage("Could not delete task.");
        console.error(err);
    }
});

filterButtons.forEach((btn) => {
    btn.addEventListener("click", () => {
        filterButtons.forEach((b) => b.classList.remove("active"));
        btn.classList.add("active");
        currentFilter = btn.dataset.status;
        loadAndRenderTasks();
    });
});

// Initial load
loadAndRenderTasks();
