<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <title>Login | Smart Workflow & Task System</title>
    <link href="https://cdn.jsdelivr.net/npm/bootstrap@5.3.3/dist/css/bootstrap.min.css" rel="stylesheet">
</head>
<body class="bg-light d-flex align-items-center vh-100">
<div class="container">
    <div class="row justify-content-center">
        <div class="col-md-5">
            <div class="card shadow-sm border-0">
                <div class="card-body p-4">
                    <h4 class="fw-bold mb-1">Smart Workflow Engine</h4>
                    <p class="text-muted small mb-4">SLA Tracking, Dependency Locks &amp; Workload Balancing</p>

                    <c:if test="${not empty error}">
                        <div class="alert alert-danger py-2">${error}</div>
                    </c:if>

                    <form action="login" method="post" id="loginForm">
                        <div class="mb-3">
                            <label class="form-label">Email</label>
                            <input type="email" name="email" id="emailInput" class="form-control" required>
                        </div>
                        <div class="mb-3">
                            <label class="form-label">Password</label>
                            <input type="password" name="password" id="passInput" class="form-control" required>
                        </div>
                        <button type="submit" class="btn btn-primary w-100">Sign In</button>
                    </form>

                    <hr class="my-4">
                    <p class="small text-muted mb-2">Quick Demo Accounts (Seeds DB automatically on first login):</p>
                    <div class="d-grid gap-2">
                        <button type="button" class="btn btn-outline-dark btn-sm"
                                onclick="fillLogin('manager@workflow.com', 'admin123')">
                            Login as Manager (Adarsh Vishesh)
                        </button>
                        <button type="button" class="btn btn-outline-secondary btn-sm"
                                onclick="fillLogin('rohan@workflow.com', 'dev123')">
                            Login as Member (Rohan Sharma)
                        </button>
                        <button type="button" class="btn btn-outline-secondary btn-sm"
                                onclick="fillLogin('priya@workflow.com', 'dev123')">
                            Login as Member (Priya Nair)
                        </button>
                    </div>
                </div>
            </div>
        </div>
    </div>
</div>
<script>
    function fillLogin(email, pass) {
        document.getElementById('emailInput').value = email;
        document.getElementById('passInput').value = pass;
        document.getElementById('loginForm').submit();
    }
</script>
</body>
</html>