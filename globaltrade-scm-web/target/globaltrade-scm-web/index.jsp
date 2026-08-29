<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GlobalTrade SCM — Next-Gen Supply Chain Logistics Platform</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <header class="navbar">
        <a href="${pageContext.request.contextPath}/" class="brand">
            <div class="brand-icon">GT</div>
            <div class="brand-title">GlobalTrade <span>SCM</span></div>
        </a>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/" class="nav-link active">Home</a></li>
            <li><a href="${pageContext.request.contextPath}/login" class="nav-link">Portal Login</a></li>
            <li><a href="${pageContext.request.contextPath}/dashboard" class="nav-link">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/api/metrics" class="nav-link" target="_blank">REST API</a></li>
        </ul>
    </header>

    <main class="container">
        <section class="hero">
            <h1 class="hero-title">Next-Gen Supply Chain & Trade Logistics</h1>
            <p class="hero-subtitle">
                Enterprise Jakarta EE 10 multi-module platform orchestrating real-time shipment tracking,
                automated vendor performance evaluation, international customs clearance, and multi-layered RBAC security.
            </p>
            <div style="display: flex; gap: 1rem; justify-content: center;">
                <a href="${pageContext.request.contextPath}/login" class="btn btn-primary">Access Management Portal &rarr;</a>
                <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-secondary">Explore Live Operational Dashboard</a>
            </div>
        </section>

        <section class="metrics-grid">
            <div class="metric-card">
                <div class="metric-label">System Architecture</div>
                <div style="font-size: 1.1rem; font-weight: 700; color: var(--accent-cyan); margin-top: 0.5rem;">Jakarta EE 10 Multi-Module</div>
                <p style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.4rem;">
                    EAR packaging combining EJB 4.0, Jakarta REST JAX-RS, JPA 3.0, and Servlets 6.0.
                </p>
            </div>
            <div class="metric-card">
                <div class="metric-label">Timer Services</div>
                <div style="font-size: 1.1rem; font-weight: 700; color: var(--accent-emerald); margin-top: 0.5rem;">Persistent EJB Timers</div>
                <p style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.4rem;">
                    Automated background evaluation for shipment tracking & vendor performance scoring.
                </p>
            </div>
            <div class="metric-card warning">
                <div class="metric-label">Transaction Control</div>
                <div style="font-size: 1.1rem; font-weight: 700; color: var(--accent-amber); margin-top: 0.5rem;">CMT + BMT Coexistence</div>
                <p style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.4rem;">
                    Container-managed declarative transactions paired with atomic Bean-Managed transactions.
                </p>
            </div>
            <div class="metric-card danger">
                <div class="metric-label">Security Model</div>
                <div style="font-size: 1.1rem; font-weight: 700; color: var(--accent-rose); margin-top: 0.5rem;">Declarative & Programmatic</div>
                <p style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.4rem;">
                    @RolesAllowed web-tier security coupled with vendor-scoped ownership verification.
                </p>
            </div>
        </section>

        <section class="card">
            <div class="card-header">
                <h2 class="card-title">Quick Action Routes</h2>
            </div>
            <div style="display: grid; grid-template-columns: repeat(auto-fit, minmax(250px, 1fr)); gap: 1rem;">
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
                    ⭐ Vendor Audit & Performance
                </a>
            </div>
        </section>
    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation. Business Component Development II (JIAT/EX/01).</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
