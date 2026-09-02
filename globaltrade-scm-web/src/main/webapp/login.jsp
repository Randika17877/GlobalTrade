<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en" data-theme="dark">

<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>

<body>

    <div style="min-height: 100vh; display: flex; flex-direction: column; background: var(--bg-app);">

        <!-- Top bar for login page -->
        <header class="top-header" style="background: var(--bg-sidebar);">
            <div style="display: flex; align-items: center; gap: 0.75rem;">
                <div class="sidebar-brand-icon">GT</div>
                <div class="sidebar-brand-text">
                    <span class="brand-main">GlobalTrade</span>
                    <span class="brand-sub">LOGISTICS CORP</span>
                </div>
            </div>
            <div class="header-actions">
                <button id="themeToggleBtn" class="btn btn-outline btn-sm">☀️ Light Mode</button>
            </div>
        </header>

        <main class="login-container"
            style="flex: 1; display: flex; align-items: center; justify-content: center; width: 100%; padding: 2rem 1rem;">
            <div class="login-card" style="width: 100%;">
                <div style="text-align: center; margin-bottom: 1.75rem;">
                    <div class="sidebar-brand-icon"
                        style="width: 48px; height: 48px; font-size: 1.4rem; margin: 0 auto 0.75rem; border-radius: 12px;">
                        GT</div>
                    <h2 class="card-title" style="font-size: 1.4rem; margin-bottom: 0.3rem;">Logistics Portal Login</h2>
                    <p style="color: var(--text-secondary); font-size: 0.85rem;">Sign in to access your operational role workspace</p>
                </div>

                <% if (request.getAttribute("errorMessage") != null) { %>
                    <div class="alert alert-danger">
                        <span>⚠️ <%= request.getAttribute("errorMessage") %></span>
                    </div>
                <% } %>

                <% if (request.getParameter("error") != null) { %>
                    <div class="alert alert-danger">
                        <span>🔒 <%= request.getParameter("error") %></span>
                    </div>
                <% } %>

                <% if (request.getParameter("msg") != null) { %>
                    <div class="alert alert-success">
                        <span>✅ <%= request.getParameter("msg") %></span>
                    </div>
                <% } %>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <div class="form-group" style="margin-bottom: 1rem;">
                        <label for="username" class="form-label">Username / Identity</label>
                        <input type="text" id="username" name="username" class="form-control" placeholder="Enter username (e.g. admin1)" required>
                    </div>

                    <div class="form-group" style="margin-bottom: 1.5rem;">
                        <label for="password" class="form-label">Password</label>
                        <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required>
                    </div>

                    <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In & Access Dashboard &rarr;</button>
                </form>
            </div>
        </main>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>

</html>