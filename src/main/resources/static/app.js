const API = '/api';
let projects = [];
let tasks = [];
let expenses = [];
let toastTimer;

const $ = (id) => document.getElementById(id);
const money = (value) => new Intl.NumberFormat('en-IN', { style: 'currency', currency: 'INR', maximumFractionDigits: 0 }).format(Number(value || 0));
const dateText = (value) => value ? new Date(value + 'T00:00:00').toLocaleDateString('en-IN', { day: '2-digit', month: 'short', year: 'numeric' }) : '—';
const safe = (value) => String(value ?? '').replace(/[&<>"']/g, (char) => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[char]));

async function request(url, options = {}) {
    const response = await fetch(API + url, options);
    if (!response.ok) {
        let message = 'Something went wrong. Please try again.';
        try {
            const data = await response.json();
            message = data.message || Object.values(data).join(', ') || message;
        } catch (_) { }
        throw new Error(message);
    }
    if (response.status === 204) return null;
    return response.json();
}

function showToast(message) {
    const toast = $('toast');
    toast.textContent = message;
    toast.classList.add('show');
    clearTimeout(toastTimer);
    toastTimer = setTimeout(() => toast.classList.remove('show'), 2800);
}

function statusClass(status) {
    return 'status-' + String(status || '').toLowerCase().replaceAll(' ', '-');
}

function showPage(page) {
    document.querySelectorAll('.page').forEach((item) => item.classList.remove('active-page'));
    $(page + 'Page').classList.add('active-page');
    document.querySelectorAll('.nav-link').forEach((item) => item.classList.toggle('active', item.dataset.page === page));
    $('pageName').textContent = page.charAt(0).toUpperCase() + page.slice(1);
    $('sidebar').classList.remove('open');
    if (page === 'overview') loadOverview();
    if (page === 'projects') loadProjects();
    if (page === 'tasks') loadTasks();
    if (page === 'expenses') loadExpenses();
    if (page === 'documents') loadDocuments();
}

async function loadBaseData() {
    try {
        [projects, tasks, expenses] = await Promise.all([
            request('/projects'), request('/tasks'), request('/expenses')
        ]);
        updateProjectOptions();
    } catch (error) {
        showToast(error.message);
    }
}

function updateProjectOptions() {
    const options = projects.map((project) => `<option value="${project.id}">${safe(project.projectName)}</option>`).join('');
    ['taskProject', 'expenseProject', 'documentProject'].forEach((id) => {
        const select = $(id);
        if (select) select.innerHTML = '<option value="">Select project</option>' + options;
    });
}

async function loadOverview() {
    try {
        const [summary, projectList, taskList] = await Promise.all([
            request('/dashboard/summary'), request('/projects'), request('/tasks')
        ]);
        projects = projectList;
        tasks = taskList;
        $('totalProjects').textContent = summary.totalProjects;
        $('activeProjects').textContent = summary.activeProjects;
        $('completedTasks').textContent = summary.completedTasks;
        $('pendingTasks').textContent = summary.pendingTasks;
        $('totalBudget').textContent = money(summary.totalBudget);
        $('totalSpent').textContent = money(summary.totalSpent);
        $('remainingBudget').textContent = money(summary.remainingBudget);
        const percentage = Number(summary.totalBudget) > 0 ? Math.min(100, Number(summary.totalSpent) / Number(summary.totalBudget) * 100) : 0;
        $('budgetFill').style.width = percentage + '%';
        $('recentProjects').innerHTML = projectList.slice(0, 5).map((project) => `
            <tr><td><div class="project-name">${safe(project.projectName)}</div><div class="sub-cell">${safe(project.location)}</div></td>
            <td>${safe(project.clientName)}</td><td class="progress-cell"><div class="progress-label"><span>Progress</span><strong>${project.progress}%</strong></div><div class="progress-track"><div class="progress-fill" style="width:${project.progress}%"></div></div></td>
            <td><span class="status-pill ${statusClass(project.status)}">${safe(project.status)}</span></td></tr>`).join('') || '<tr><td colspan="4" class="empty-cell">No projects yet. Add your first project to get started.</td></tr>';
        const upcoming = taskList.filter((task) => task.status !== 'Completed').sort((a, b) => (a.dueDate || '').localeCompare(b.dueDate || '')).slice(0, 4);
        $('upcomingTasks').innerHTML = upcoming.map((task) => `
            <div class="task-row"><div><div class="task-title">${safe(task.title)}</div><div class="task-meta">${safe(task.project?.projectName || 'Project')}</div></div>
            <div class="task-date">${dateText(task.dueDate)}</div><div><span class="priority-pill status-${safe(task.priority).toLowerCase()}">${safe(task.priority)}</span></div>
            <div><span class="status-pill ${statusClass(task.status)}">${safe(task.status)}</span></div></div>`).join('') || '<div class="empty-cell">No pending tasks. Nice work!</div>';
        updateProjectOptions();
    } catch (error) { showToast(error.message); }
}

async function loadProjects() {
    try {
        projects = await request('/projects');
        updateProjectOptions();
        renderProjects();
    } catch (error) { showToast(error.message); }
}

function renderProjects() {
    const search = $('projectSearch').value.toLowerCase();
    const filtered = projects.filter((project) => `${project.projectName} ${project.location} ${project.clientName}`.toLowerCase().includes(search));
    $('projectCount').textContent = `${filtered.length} project${filtered.length === 1 ? '' : 's'} found`;
    $('projectsTable').innerHTML = filtered.map((project) => `
        <tr><td><div class="project-name">${safe(project.projectName)}</div><div class="sub-cell">#PRJ-${project.id}</div></td><td>${safe(project.location)}</td><td>${safe(project.clientName)}</td>
        <td>${money(project.estimatedBudget)}</td><td class="progress-cell"><div class="progress-label"><strong>${project.progress}%</strong></div><div class="progress-track"><div class="progress-fill" style="width:${project.progress}%"></div></div></td>
        <td><span class="status-pill ${statusClass(project.status)}">${safe(project.status)}</span></td><td><button class="action-button" onclick="editProject(${project.id})">Edit</button><button class="action-button danger" onclick="deleteProject(${project.id})">Delete</button></td></tr>`).join('') || '<tr><td colspan="7" class="empty-cell">No matching projects found.</td></tr>';
}

function openProjectDialog(project) {
    $('projectForm').reset();
    $('projectId').value = project?.id || '';
    $('projectDialogTitle').textContent = project ? 'Edit project' : 'Add a project';
    $('projectName').value = project?.projectName || '';
    $('clientName').value = project?.clientName || '';
    $('projectLocation').value = project?.location || '';
    $('projectBudget').value = project?.estimatedBudget ?? '';
    $('projectProgress').value = project?.progress ?? 0;
    $('startDate').value = project?.startDate || new Date().toISOString().slice(0, 10);
    $('endDate').value = project?.expectedEndDate || '';
    $('projectStatus').value = project?.status || 'Planning';
    $('projectDescription').value = project?.description || '';
    $('projectDialog').showModal();
}

window.editProject = (id) => openProjectDialog(projects.find((item) => item.id === id));
window.deleteProject = async (id) => {
    if (!confirm('Delete this project? Tasks and expenses linked to it may prevent deletion.')) return;
    try { await request('/projects/' + id, { method: 'DELETE' }); showToast('Project deleted.'); await loadProjects(); await loadOverview(); }
    catch (error) { showToast(error.message); }
};

async function saveProject(event) {
    event.preventDefault();
    const id = $('projectId').value;
    const data = {
        projectName: $('projectName').value.trim(), clientName: $('clientName').value.trim(),
        location: $('projectLocation').value.trim(), estimatedBudget: Number($('projectBudget').value),
        progress: Number($('projectProgress').value), startDate: $('startDate').value,
        expectedEndDate: $('endDate').value || null, status: $('projectStatus').value,
        description: $('projectDescription').value.trim()
    };
    try {
        await request('/projects' + (id ? '/' + id : ''), { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) });
        $('projectDialog').close(); showToast(id ? 'Project updated.' : 'Project created.');
        await loadBaseData(); await loadProjects(); await loadOverview();
    } catch (error) { showToast(error.message); }
}

async function loadTasks() {
    try {
        [tasks, projects] = await Promise.all([request('/tasks'), request('/projects')]);
        updateProjectOptions(); renderTasks();
    } catch (error) { showToast(error.message); }
}

function renderTasks() {
    const filter = $('taskFilter').value;
    const filtered = tasks.filter((task) => filter === 'all' || task.status === filter);
    $('tasksTable').innerHTML = filtered.map((task) => `
        <tr><td><div class="project-name">${safe(task.title)}</div><div class="sub-cell">${safe(task.details || '')}</div></td><td>${safe(task.project?.projectName || '—')}</td><td>${safe(task.assignedTo)}</td>
        <td><span class="priority-pill status-${safe(task.priority).toLowerCase()}">${safe(task.priority)}</span></td><td>${dateText(task.dueDate)}</td><td><span class="status-pill ${statusClass(task.status)}">${safe(task.status)}</span></td>
        <td><button class="action-button" onclick="editTask(${task.id})">Edit</button><button class="action-button danger" onclick="deleteTask(${task.id})">Delete</button></td></tr>`).join('') || '<tr><td colspan="7" class="empty-cell">No tasks found.</td></tr>';
}

function openTaskDialog(task) {
    $('taskForm').reset(); $('taskId').value = task?.id || '';
    $('taskDialogTitle').textContent = task ? 'Edit task' : 'Add a task';
    updateProjectOptions(); $('taskProject').value = task?.project?.id || projects[0]?.id || '';
    $('taskTitle').value = task?.title || ''; $('assignedTo').value = task?.assignedTo || '';
    $('taskDueDate').value = task?.dueDate || ''; $('taskPriority').value = task?.priority || 'Medium';
    $('taskStatus').value = task?.status || 'Pending'; $('taskDetails').value = task?.details || '';
    $('taskDialog').showModal();
}
window.editTask = (id) => openTaskDialog(tasks.find((item) => item.id === id));
window.deleteTask = async (id) => { if (!confirm('Delete this task?')) return; try { await request('/tasks/' + id, { method: 'DELETE' }); showToast('Task deleted.'); await loadTasks(); await loadOverview(); } catch (error) { showToast(error.message); } };
async function saveTask(event) {
    event.preventDefault(); const id = $('taskId').value; const projectId = $('taskProject').value;
    const data = { title: $('taskTitle').value.trim(), details: $('taskDetails').value.trim(), assignedTo: $('assignedTo').value.trim(), dueDate: $('taskDueDate').value || null, priority: $('taskPriority').value, status: $('taskStatus').value };
    try { await request('/tasks' + (id ? '/' + id : '') + '?projectId=' + projectId, { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) }); $('taskDialog').close(); showToast(id ? 'Task updated.' : 'Task created.'); await loadTasks(); await loadOverview(); }
    catch (error) { showToast(error.message); }
}

async function loadExpenses() {
    try { [expenses, projects] = await Promise.all([request('/expenses'), request('/projects')]); updateProjectOptions(); renderExpenses(); }
    catch (error) { showToast(error.message); }
}
function renderExpenses() {
    const total = expenses.reduce((sum, expense) => sum + Number(expense.amount || 0), 0);
    $('expenseTotal').textContent = money(total); $('expenseCount').textContent = expenses.length;
    $('expensesTable').innerHTML = expenses.slice().sort((a, b) => (b.expenseDate || '').localeCompare(a.expenseDate || '')).map((expense) => `
        <tr><td><div class="project-name">${safe(expense.expenseTitle)}</div></td><td>${safe(expense.project?.projectName || '—')}</td><td>${safe(expense.category)}</td><td>${safe(expense.paidTo || '—')}</td><td>${dateText(expense.expenseDate)}</td><td><strong>${money(expense.amount)}</strong></td>
        <td><button class="action-button" onclick="editExpense(${expense.id})">Edit</button><button class="action-button danger" onclick="deleteExpense(${expense.id})">Delete</button></td></tr>`).join('') || '<tr><td colspan="7" class="empty-cell">No expenses recorded yet.</td></tr>';
}
function openExpenseDialog(expense) {
    $('expenseForm').reset(); $('expenseId').value = expense?.id || ''; $('expenseDialogTitle').textContent = expense ? 'Edit expense' : 'Add an expense';
    updateProjectOptions(); $('expenseProject').value = expense?.project?.id || projects[0]?.id || '';
    $('expenseTitle').value = expense?.expenseTitle || ''; $('expenseCategory').value = expense?.category || 'Materials';
    $('expenseAmount').value = expense?.amount || ''; $('expenseDate').value = expense?.expenseDate || new Date().toISOString().slice(0, 10); $('paidTo').value = expense?.paidTo || '';
    $('expenseDialog').showModal();
}
window.editExpense = (id) => openExpenseDialog(expenses.find((item) => item.id === id));
window.deleteExpense = async (id) => { if (!confirm('Delete this expense entry?')) return; try { await request('/expenses/' + id, { method: 'DELETE' }); showToast('Expense deleted.'); await loadExpenses(); await loadOverview(); } catch (error) { showToast(error.message); } };
async function saveExpense(event) {
    event.preventDefault(); const id = $('expenseId').value; const projectId = $('expenseProject').value;
    const data = { expenseTitle: $('expenseTitle').value.trim(), category: $('expenseCategory').value, amount: Number($('expenseAmount').value), expenseDate: $('expenseDate').value, paidTo: $('paidTo').value.trim() };
    try { await request('/expenses' + (id ? '/' + id : '') + '?projectId=' + projectId, { method: id ? 'PUT' : 'POST', headers: { 'Content-Type': 'application/json' }, body: JSON.stringify(data) }); $('expenseDialog').close(); showToast(id ? 'Expense updated.' : 'Expense recorded.'); await loadExpenses(); await loadOverview(); }
    catch (error) { showToast(error.message); }
}

async function loadDocuments() {
    try {
        projects = await request('/projects'); updateProjectOptions();
        const lists = await Promise.all(projects.map((project) => request('/documents/project/' + project.id)));
        const documents = lists.flat();
        $('documentsTable').innerHTML = documents.map((doc) => `
            <tr><td><div class="project-name">${safe(doc.originalFileName)}</div></td><td>${safe(doc.project?.projectName || '—')}</td><td>${new Date(doc.uploadedAt).toLocaleDateString('en-IN')}</td>
            <td><a class="action-button" href="/api/documents/${doc.id}/download">Download</a><button class="action-button danger" onclick="deleteDocument(${doc.id})">Delete</button></td></tr>`).join('') || '<tr><td colspan="4" class="empty-cell">No documents uploaded yet.</td></tr>';
    } catch (error) { showToast(error.message); }
}
window.deleteDocument = async (id) => { if (!confirm('Delete this document?')) return; try { await request('/documents/' + id, { method: 'DELETE' }); showToast('Document deleted.'); await loadDocuments(); } catch (error) { showToast(error.message); } };
async function uploadDocument() {
    const projectId = $('documentProject').value; const file = $('documentFile').files[0];
    if (!projectId || !file) { showToast('Select a project and a file first.'); return; }
    const formData = new FormData(); formData.append('projectId', projectId); formData.append('file', file);
    try { await request('/documents/upload', { method: 'POST', body: formData }); $('documentFile').value = ''; showToast('Document uploaded.'); await loadDocuments(); }
    catch (error) { showToast(error.message); }
}

function connectEvents() {
    document.querySelectorAll('.nav-link').forEach((button) => button.addEventListener('click', () => showPage(button.dataset.page)));
    document.querySelectorAll('[data-goto]').forEach((button) => button.addEventListener('click', () => showPage(button.dataset.goto)));
    $('mobileMenu').addEventListener('click', () => $('sidebar').classList.toggle('open'));
    $('newProject').addEventListener('click', () => openProjectDialog()); $('newProjectTop').addEventListener('click', () => openProjectDialog());
    $('newTask').addEventListener('click', () => openTaskDialog()); $('newExpense').addEventListener('click', () => openExpenseDialog());
    $('projectForm').addEventListener('submit', saveProject); $('taskForm').addEventListener('submit', saveTask); $('expenseForm').addEventListener('submit', saveExpense);
    $('projectSearch').addEventListener('input', renderProjects); $('taskFilter').addEventListener('change', renderTasks);
    $('uploadDocument').addEventListener('click', uploadDocument);
    document.querySelectorAll('[data-close]').forEach((button) => button.addEventListener('click', () => $(button.dataset.close).close()));
}

connectEvents();
$('todayLabel').textContent = new Date().toLocaleDateString('en-IN', { weekday: 'short', day: 'numeric', month: 'short', year: 'numeric' });
loadBaseData().then(loadOverview);
