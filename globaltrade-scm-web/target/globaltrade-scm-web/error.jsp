<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>System Exception — GlobalTrade SCM</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <header class="navbar">
        <a href="${pageContext.request.contextPath}/" class="brand">
            <div class="brand-icon">GT</div>
            <div class="brand-title">GlobalTrade <span>SCM</span></div>
        </a>
    </header>

    <main class="container login-container" style="max-width: 600px;">
        <div class="card" style="border-color: rgba(244, 63, 94, 0.4);">
            <div class="card-header" style="border-bottom-color: rgba(244, 63, 94, 0.2);">
                <h2 class="card-title" style="color: var(--accent-rose);">⚠️ System Exception Encountered</h2>
            </div>
            
            <p style="color: var(--text-secondary); margin-bottom: 1.5rem;">
                An unexpected exception occurred while executing your request on the logistics platform.
            </p>

            <div class="alert alert-danger" style="flex-direction: column; align-items: flex-start;">
                <div><strong>Status Code:</strong> <%= pageContext.getErrorData().getStatusCode() %></div>
                <div><strong>Request URI:</strong> <%= pageContext.getErrorData().getRequestURI() %></div>
                <% if (exception != null) { %>
                    <div style="margin-top: 0.5rem; word-break: break-all;">
                        <strong>Exception Detail:</strong> <%= exception.getMessage() != null ? exception.getMessage() : exception.toString() %>
                    </div>
                <% } %>
            </div>

            <div style="display: flex; gap: 1rem; margin-top: 1.5rem;">
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">&larr; Return to Operational Dashboard</a>
                <a href="${pageContext.request.contextPath}/" class="btn btn-secondary">Home Page</a>
            </div>
        </div>
    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
