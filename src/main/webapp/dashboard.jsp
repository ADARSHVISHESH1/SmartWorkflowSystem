<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Kanban Board | Smart Workflow System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light">

<nav class="navbar navbar-dark bg-dark px-4">
    <span class="navbar-brand fw-bold">Smart Workflow &amp; Task Engine</span>
    <div class="d-flex align-items-center text-white gap-3">
        <span class="badge bg-info text-dark">${sessionScope.currentUser.role}</span>
        <span>${sessionScope.currentUser.name}</span>
        <a href="login?logout=true" class="btn btn-outline-light btn-sm">Logout</a>
    </div>
</nav>

<div class="container-fluid py-4 px-4">

    <c:if test="${not empty sessionScope.flashMsg}">
        <div class="alert alert-success alert-dismissible fade show">${sessionScope.flashMsg}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashMsg" scope="session"/>
    </c:if>

    <c:if test="${not empty sessionScope.flashError}">
        <div class="alert alert-danger alert-dismissible fade show">${sessionScope.flashError}
            <button type="button" class="btn-close" data-bs-dismiss="alert"></button>
        </div>
        <c:remove var="flashError" scope="session"/>
    </c:if>

    <!-- Top KPI & Action Bar -->
    <div class="d-flex justify-content-between align-items-center mb-4">
        <div class="d-flex gap-3">
            <span class="badge bg-secondary fs-6">Total Tasks: ${allTasks.size()}</span>
            <span class="badge bg-danger fs-6">SLA Overdue: ${overdueCount}</span>
        </div>
        <c:if test="${sessionScope.currentUser.role == 'MANAGER'}">
            <button class="btn btn-primary" data-bs-toggle="modal" data-bs-target="#newTaskModal">
                + Create Smart Task
            </button>
        </c:if>
    </div>

    <!-- 4-Column Kanban Board -->
    <div class="row g-3">
        <!-- TODO -->
        <div class="col-md-3">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-secondary text-white fw-bold">TODO (${todoTasks.size()})</div>
                <div class="card-body p-2">
                    <c:forEach var="t" items="${todoTasks}">
                        <div class="card mb-2 ${t.overdue ? 'border-danger border-2' : ''}">
                            <div class="card-body p-3">
                                <div class="d-flex justify-content-between mb-1">
                                    <span class="badge bg-warning text-dark">${t.priority}</span>
                                    <c:if test="${t.overdue}"><span class="badge bg-danger">OVERDUE</span></c:if>
                                </div>
                                <h6 class="fw-bold mb-1">${t.title}</h6>
                                <p class="small text-muted mb-2">${t.description}</p>
                                <div class="small mb-2"><strong>Assignee:</strong> ${t.assignee.name} | <strong>Due:</strong> ${t.dueDate}</div>
                                <c:if test="${not empty t.dependencyTask}">
                                    <div class="alert alert-warning py-1 px-2 small mb-2">
                                        Depends on: <strong>${t.dependencyTask.title}</strong> (${t.dependencyTask.status})
                                    </div>
                                </c:if>
                                <form action="task-action" method="post">
                                    <input type="hidden" name="action" value="move">
                                    <input type="hidden" name="taskId" value="${t.taskId}">
                                    <input type="hidden" name="targetStatus" value="IN_PROGRESS">
                                    <button class="btn btn-sm btn-outline-primary w-100">Start Work &rarr;</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- IN_PROGRESS -->
        <div class="col-md-3">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-primary text-white fw-bold">IN PROGRESS (${inProgressTasks.size()})</div>
                <div class="card-body p-2">
                    <c:forEach var="t" items="${inProgressTasks}">
                        <div class="card mb-2 ${t.overdue ? 'border-danger border-2' : ''}">
                            <div class="card-body p-3">
                                <div class="d-flex justify-content-between mb-1">
                                    <span class="badge bg-info text-dark">${t.priority}</span>
                                    <c:if test="${t.overdue}"><span class="badge bg-danger">OVERDUE</span></c:if>
                                </div>
                                <h6 class="fw-bold mb-1">${t.title}</h6>
                                <p class="small text-muted mb-2">${t.description}</p>
                                <div class="small mb-2"><strong>Assignee:</strong> ${t.assignee.name} | <strong>Due:</strong> ${t.dueDate}</div>
                                <form action="task-action" method="post">
                                    <input type="hidden" name="action" value="move">
                                    <input type="hidden" name="taskId" value="${t.taskId}">
                                    <input type="hidden" name="targetStatus" value="IN_REVIEW">
                                    <button class="btn btn-sm btn-outline-warning text-dark w-100">Submit for Review &rarr;</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- IN_REVIEW -->
        <div class="col-md-3">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-warning text-dark fw-bold">IN REVIEW (${inReviewTasks.size()})</div>
                <div class="card-body p-2">
                    <c:forEach var="t" items="${inReviewTasks}">
                        <div class="card mb-2 ${t.overdue ? 'border-danger border-2' : ''}">
                            <div class="card-body p-3">
                                <span class="badge bg-dark mb-1">${t.priority}</span>
                                <h6 class="fw-bold mb-1">${t.title}</h6>
                                <p class="small text-muted mb-2">${t.description}</p>
                                <div class="small mb-2"><strong>Assignee:</strong> ${t.assignee.name}</div>
                                <form action="task-action" method="post" class="d-flex gap-1">
                                    <input type="hidden" name="action" value="move">
                                    <input type="hidden" name="taskId" value="${t.taskId}">
                                    <button name="targetStatus" value="DONE" class="btn btn-sm btn-success w-50">Approve</button>
                                    <button name="targetStatus" value="IN_PROGRESS" class="btn btn-sm btn-outline-danger w-50">Reject</button>
                                </form>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>

        <!-- DONE -->
        <div class="col-md-3">
            <div class="card border-0 shadow-sm">
                <div class="card-header bg-success text-white fw-bold">DONE (${doneTasks.size()})</div>
                <div class="card-body p-2">
                    <c:forEach var="t" items="${doneTasks}">
                        <div class="card mb-2 bg-white">
                            <div class="card-body p-3">
                                <span class="badge bg-success mb-1">COMPLETED</span>
                                <h6 class="fw-bold mb-1">${t.title}</h6>
                                <div class="small text-muted">Completed by ${t.assignee.name}</div>
                            </div>
                        </div>
                    </c:forEach>
                </div>
            </div>
        </div>
    </div>

    <!-- Audit Timeline Table -->
    <div class="card border-0 shadow-sm mt-4">
        <div class="card-header bg-white fw-bold">Automated State Transition Audit Trail</div>
        <div class="card-body p-0">
            <table class="table table-sm table-striped mb-0">
                <thead>
                    <tr>
                        <th>Task</th>
                        <th>Transition</th>
                        <th>Changed By</th>
                        <th>Remarks</th>
                        <th>Timestamp</th>
                    </tr>
                </thead>
                <tbody>
                    <c:forEach var="h" items="${historyLogs}">
                        <tr>
                            <td>${h.task.title}</td>
                            <td><span class="badge bg-secondary">${h.oldStatus}</span> &rarr; <span class="badge bg-primary">${h.newStatus}</span></td>
                            <td>${h.changedBy.name}</td>
                            <td>${h.remarks}</td>
                            <td>${h.changedAt}</td>
                        </tr>
                    </c:forEach>
                </tbody>
            </table>
        </div>
    </div>
</div>

<!-- Create Task Modal (Manager Only) -->
<div class="modal fade" id="newTaskModal" tabindex="-1">
    <div class="modal-dialog">
        <form action="task-action" method="post" class="modal-content">
            <input type="hidden" name="action" value="create">
            <div class="modal-header">
                <h5 class="modal-title">Create Smart Task</h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
            </div>
            <div class="modal-body">
                <div class="mb-2">
                    <label class="form-label">Workflow</label>
                    <select name="workflowId" class="form-select" required>
                        <c:forEach var="w" items="${workflows}">
                            <option value="${w.workflowId}">${w.title}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-2">
                    <label class="form-label">Task Title</label>
                    <input type="text" name="title" class="form-control" required>
                </div>
                <div class="mb-2">
                    <label class="form-label">Description</label>
                    <textarea name="description" class="form-control" rows="2"></textarea>
                </div>
                <div class="row">
                    <div class="col-md-6 mb-2">
                        <label class="form-label">Priority</label>
                        <select name="priority" class="form-select">
                            <option value="LOW">LOW</option>
                            <option value="MEDIUM" selected>MEDIUM</option>
                            <option value="HIGH">HIGH</option>
                            <option value="CRITICAL">CRITICAL</option>
                        </select>
                    </div>
                    <div class="col-md-6 mb-2">
                        <label class="form-label">Due Date</label>
                        <input type="date" name="dueDate" class="form-control" required>
                    </div>
                </div>
                <div class="mb-2">
                    <label class="form-label">Assign To</label>
                    <select name="assigneeId" class="form-select">
                        <option value="0" selected>⚡ Auto-Assign (Least Busy Member)</option>
                        <c:forEach var="m" items="${members}">
                            <option value="${m.userId}">${m.name}</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="mb-2">
                    <label class="form-label">Prerequisite Dependency Task (Optional)</label>
                    <select name="dependencyId" class="form-select">
                        <option value="0">None</option>
                        <c:forEach var="t" items="${allTasks}">
                            <option value="${t.taskId}">${t.title} (${t.status})</option>
                        </c:forEach>
                    </select>
                </div>
            </div>
            <div class="modal-footer">
                <button type="submit" class="btn btn-primary">Create Task</button>
            </div>
        </form>
    </div>
</div>

<script src="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/js/bootstrap.bundle.min.js"></script>
</body>
</html>