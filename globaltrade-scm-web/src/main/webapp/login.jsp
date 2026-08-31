<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
    <style>
        .demo-btn-group {
            display: flex;
            flex-wrap: wrap;
            gap: 0.4rem;
            margin-bottom: 1.25rem;
        }
        .demo-role-btn {
            background: rgba(255, 255, 255, 0.05);
            border: 1px solid var(--border-color);
            color: var(--text-secondary);
            font-size: 0.72rem;
            padding: 0.3rem 0.55rem;
            border-radius: 6px;
            cursor: pointer;
            transition: var(--transition);
        }
        .demo-role-btn:hover, .demo-role-btn.active {
            background: var(--accent-blue);
            color: #ffffff;
            border-color: var(--accent-cyan);
        }
    </style>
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

        <main class="login-container" style="flex: 1; display: flex; align-items: center; justify-content: center; width: 100%; padding: 2rem 1rem;">
            <div class="login-card" style="width: 100%;">
                <div style="text-align: center; margin-bottom: 1.75rem;">
                    <div class="sidebar-brand-icon" style="width: 48px; height: 48px; font-size: 1.4rem; margin: 0 auto 0.75rem; border-radius: 12px;">GT</div>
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

                <div style="margin-bottom: 1rem;">
                    <label class="form-label" style="margin-bottom: 0.4rem; display: block; font-size: 0.78rem;">Quick Role Presets:</label>
                    <div class="demo-btn-group">
                        <button type="button" class="demo-role-btn" data-role="SYSTEM_ADMIN" data-user="admin1">System Admin</button>
                        <button type="button" class="demo-role-btn" data-role="LOGISTICS_COORDINATOR" data-user="coordinator">Coordinator</button>
                        <button type="button" class="demo-role-btn" data-role="CUSTOMS_AGENT" data-user="customs_officer">Customs Agent</button>
                        <button type="button" class="demo-role-btn" data-role="VENDOR_REPRESENTATIVE" data-user="Acme_Freight">Vendor Rep</button>
                    </div>
                </div>

                <form action="${pageContext.request.contextPath}/login" method="post">
                    <div class="form-group" style="margin-bottom: 1rem;">
                        <label for="username" class="form-label">Username / Identity</label>
                        <input type="text" id="username" name="username" class="form-control" placeholder="admin1" required value="admin1">
                    </div>

                    <div class="form-group" style="margin-bottom: 1rem;">
                        <label for="password" class="form-label">Password</label>
                        <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required value="password123">
                    </div>

                    <div class="form-group" style="margin-bottom: 1.5rem;">
                        <label for="role" class="form-label">Assigned Role</label>
                        <select id="role" name="role" class="form-control">
                            <option value="SYSTEM_ADMIN">SYSTEM_ADMIN</option>
                            <option value="LOGISTICS_COORDINATOR">LOGISTICS_COORDINATOR</option>
                            <option value="CUSTOMS_AGENT">CUSTOMS_AGENT</option>
                            <option value="WAREHOUSE_MANAGER">WAREHOUSE_MANAGER</option>
                            <option value="VENDOR_REPRESENTATIVE">VENDOR_REPRESENTATIVE</option>
                        </select>
                    </div>

                    <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In & Access Dashboard &rarr;</button>
                </form>
            </div>
        </main>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
