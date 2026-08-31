<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GlobalTrade Logistics Corp — Modern Supply Chain Platform</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <div style="min-height: 100vh; display: flex; flex-direction: column; background: var(--bg-app);">
        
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
                <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary btn-sm">Portal Login</a>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary btn-sm">Dashboard &rarr;</a>
            </div>
        </header>

        <main style="flex: 1; max-width: 1200px; width: 100%; margin: 0 auto; padding: 3rem 1.5rem;">
            
            <div style="text-align: center; margin-bottom: 3rem;">
                <h1 style="font-family: var(--font-heading); font-size: 2.5rem; font-weight: 800; color: var(--text-heading); margin-bottom: 1rem;">
                    Enterprise Supply Chain & International Logistics Modernization
                </h1>
                <p style="color: var(--text-secondary); font-size: 1.1rem; max-width: 750px; margin: 0 auto 2rem;">
                    Jakarta EE 10 multi-module architecture powering real-time shipment monitoring, EJB persistent timers, customs compliance declarations, and fine-grained security.
                </p>
                <div style="display: flex; gap: 1rem; justify-content: center;">
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-primary">Open Logistics Dashboard &rarr;</a>
                    <a href="${pageContext.request.contextPath}/login" class="btn btn-secondary">Sign In as Admin / Coordinator</a>
                </div>
            </div>

            <div class="metrics-grid">
                <div class="metric-card">
                    <div class="metric-header">
                        <span class="metric-title">ARCHITECTURE</span>
                    </div>
                    <div style="font-family: var(--font-heading); font-size: 1.2rem; font-weight: 700; color: var(--accent-cyan); margin: 0.4rem 0;">Jakarta EE 10 Multi-Module</div>
                    <p style="font-size: 0.8rem; color: var(--text-secondary);">
                        EAR packaging combining EJB 4.0, JAX-RS REST, JPA 3.0, and Servlets 6.0.
                    </p>
                </div>

                <div class="metric-card">
                    <div class="metric-header">
                        <span class="metric-title">TIMER SERVICES</span>
                    </div>
                    <div style="font-family: var(--font-heading); font-size: 1.2rem; font-weight: 700; color: var(--accent-emerald); margin: 0.4rem 0;">Persistent EJB Timers</div>
                    <p style="font-size: 0.8rem; color: var(--text-secondary);">
                        Automated sweeps for delayed shipments and vendor performance scoring.
                    </p>
                </div>

                <div class="metric-card">
                    <div class="metric-header">
                        <span class="metric-title">TRANSACTIONS</span>
                    </div>
                    <div style="font-family: var(--font-heading); font-size: 1.2rem; font-weight: 700; color: var(--accent-amber); margin: 0.4rem 0;">CMT + BMT Coexistence</div>
                    <p style="font-size: 0.8rem; color: var(--text-secondary);">
                        Container-Managed Transactions paired with atomic Bean-Managed Transactions.
                    </p>
                </div>

                <div class="metric-card">
                    <div class="metric-header">
                        <span class="metric-title">SECURITY</span>
                    </div>
                    <div style="font-family: var(--font-heading); font-size: 1.2rem; font-weight: 700; color: var(--accent-rose); margin: 0.4rem 0;">RBAC & Ownership Security</div>
                    <p style="font-size: 0.8rem; color: var(--text-secondary);">
                        @RolesAllowed RBAC coupled with vendor-scoped ownership authorization.
                    </p>
                </div>
            </div>

            <div class="card">
                <div class="card-header">
                    <h2 class="card-title">Quick Action Modules</h2>
                </div>
                <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(240px, 1fr)); gap: 1rem;">
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary" style="justify-content: flex-start;">
                        📊 Operations Dashboard
                    </a>
                    <a href="${pageContext.request.contextPath}/shipment-tracking" class="btn btn-secondary" style="justify-content: flex-start;">
                        🚚 Shipment Tracking & Dispatch
                    </a>
                    <a href="${pageContext.request.contextPath}/customs-clearance" class="btn btn-secondary" style="justify-content: flex-start;">
                        🛃 Customs Declaration Portal
                    </a>
                    <a href="${pageContext.request.contextPath}/vendor-performance" class="btn btn-secondary" style="justify-content: flex-start;">
                        ⭐ Vendor Audit & Performance Matrix
                    </a>
                </div>
            </div>

        </main>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
