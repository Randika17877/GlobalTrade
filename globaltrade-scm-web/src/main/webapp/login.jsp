<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Login — GlobalTrade SCM Logistics Portal</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
    <style>
        .demo-btn-group {
            display: flex;
            flex-wrap: wrap;
            gap: 0.5rem;
            margin-bottom: 1.5rem;
        }
        .demo-role-btn {
            background: rgba(255, 255, 255, 0.05);
            border: 1px solid var(--border-color);
            color: var(--text-secondary);
            font-size: 0.75rem;
            padding: 0.3rem 0.6rem;
            border-radius: 6px;
            cursor: pointer;
            transition: var(--transition);
        }
        .demo-role-btn:hover, .demo-role-btn.active {
            background: var(--accent-blue);
            color: #fff;
            border-color: var(--accent-cyan);
        }
    </style>
</head>
<body>

    <header class="navbar">
        <a href="${pageContext.request.contextPath}/" class="brand">
            <div class="brand-icon">GT</div>
            <div class="brand-title">GlobalTrade <span>SCM</span></div>
        </a>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/" class="nav-link">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/login" class="nav-link active">Portal Login</a></li>
        </ul>
    </header>

    <main class="container login-container">
        <div class="login-card">
            <div style="text-align: center; margin-bottom: 2rem;">
                <h2 class="card-title" style="font-size: 1.6rem; margin-bottom: 0.5rem;">Logistics Portal Login</h2>
                <p style="color: var(--text-secondary); font-size: 0.9rem;">Sign in to access your operational role workspace</p>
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
                <label class="form-label" style="margin-bottom: 0.4rem; display: block;">Select Role Presets (Quick Test):</label>
                <div class="demo-btn-group">
                    <button type="button" class="demo-role-btn" data-role="LOGISTICS_COORDINATOR" data-user="coordinator1">Logistics Coordinator</button>
                    <button type="button" class="demo-role-btn" data-role="CUSTOMS_AGENT" data-user="customs_officer">Customs Agent</button>
                    <button type="button" class="demo-role-btn" data-role="WAREHOUSE_MANAGER" data-user="warehouse_mgr">Warehouse Manager</button>
                    <button type="button" class="demo-role-btn" data-role="VENDOR_REPRESENTATIVE" data-user="Acme_Freight">Vendor Rep</button>
                    <button type="button" class="demo-role-btn" data-role="SYSTEM_ADMIN" data-user="admin">System Admin</button>
                </div>
            </div>

            <form action="${pageContext.request.contextPath}/login" method="post">
                <div class="form-group" style="margin-bottom: 1.25rem;">
                    <label for="username" class="form-label">Username / Vendor Identity</label>
                    <input type="text" id="username" name="username" class="form-control" placeholder="e.g. coordinator1 or Acme_Freight" required value="coordinator1">
                </div>

                <div class="form-group" style="margin-bottom: 1.25rem;">
                    <label for="password" class="form-label">Password</label>
                    <input type="password" id="password" name="password" class="form-control" placeholder="••••••••" required value="password123">
                </div>

                <div class="form-group" style="margin-bottom: 1.75rem;">
                    <label for="role" class="form-label">Assigned Role</label>
                    <select id="role" name="role" class="form-control">
                        <option value="LOGISTICS_COORDINATOR">LOGISTICS_COORDINATOR</option>
                        <option value="CUSTOMS_AGENT">CUSTOMS_AGENT</option>
                        <option value="WAREHOUSE_MANAGER">WAREHOUSE_MANAGER</option>
                        <option value="VENDOR_REPRESENTATIVE">VENDOR_REPRESENTATIVE</option>
                        <option value="SYSTEM_ADMIN">SYSTEM_ADMIN</option>
                    </select>
                </div>

                <button type="submit" class="btn btn-primary" style="width: 100%;">Sign In & Access Dashboard &rarr;</button>
            </form>
        </div>
    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation. All Rights Reserved.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
