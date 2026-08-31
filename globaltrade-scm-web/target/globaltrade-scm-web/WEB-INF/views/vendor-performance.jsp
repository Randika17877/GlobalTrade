<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.VendorAuditDTO" %>
<%
    String currentUser = session.getAttribute("user") != null ? (String) session.getAttribute("user") : "admin1";
    String currentRole = session.getAttribute("role") != null ? (String) session.getAttribute("role") : "SYSTEM_ADMIN";
    String displayName = currentUser.equalsIgnoreCase("admin1") || currentUser.equalsIgnoreCase("admin") ? "Ravi Perera" : currentUser;
%>
<!DOCTYPE html>
<html lang="en" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Vendors & Audit — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <div class="app-wrapper">

        <!-- Sidebar Navigation -->
        <aside class="sidebar">
            <div class="sidebar-header">
                <div class="sidebar-brand-icon">GT</div>
                <div class="sidebar-brand-text">
                    <span class="brand-main">GlobalTrade</span>
                    <span class="brand-sub">LOGISTICS CORP</span>
                </div>
            </div>

            <nav class="sidebar-menu">
                <div class="nav-section">
                    <div class="nav-section-title">OVERVIEW</div>
                    <a href="${pageContext.request.contextPath}/dashboard" class="nav-item">
                        <span class="icon">📊</span>
                        <span>Dashboard</span>
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">OPERATIONS</div>
                    <a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-item">
                        <span class="icon">🚚</span>
                        <span>Shipments</span>
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">COMPLIANCE</div>
                    <a href="${pageContext.request.contextPath}/customs-clearance" class="nav-item">
                        <span class="icon">🛃</span>
                        <span>Customs</span>
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">VENDORS</div>
                    <a href="${pageContext.request.contextPath}/vendor-performance" class="nav-item active">
                        <span class="icon">🏬</span>
                        <span>Vendors</span>
                    </a>
                    <a href="${pageContext.request.contextPath}/vendor-performance?view=carriers" class="nav-item">
                        <span class="icon">🚢</span>
                        <span>Carriers</span>
                    </a>
                </div>

                <div class="nav-section">
                    <div class="nav-section-title">SYSTEM</div>
                    <a href="${pageContext.request.contextPath}/vendor-performance?view=audit" class="nav-item">
                        <span class="icon">📋</span>
                        <span>Audit Log</span>
                    </a>
                </div>
            </nav>

            <div class="sidebar-footer">
                <div class="user-profile-card">
                    <div class="avatar-circle"><%= displayName.substring(0, 1).toUpperCase() %></div>
                    <div class="user-details">
                        <span class="user-name"><%= displayName %></span>
                        <span class="user-role"><%= currentRole %></span>
                    </div>
                </div>
                <a href="${pageContext.request.contextPath}/logout" class="btn-signout">
                    <span>⏻</span> Sign out
                </a>
            </div>
        </aside>

        <!-- Main Workspace Area -->
        <div class="main-wrapper">
            <header class="top-header">
                <div class="header-title-group">
                    <h1>Vendor Audit & Performance</h1>
                    <p class="header-subtitle">Automated evaluation matrix and data-dependent ownership security verification.</p>
                </div>
                <div class="header-actions">
                    <button id="themeToggleBtn" class="btn btn-outline btn-sm">☀️ Light Mode</button>
                    <button id="btnRefreshMetrics" class="btn btn-secondary btn-sm">Refresh</button>
                </div>
            </header>

            <main class="content-area">

                <div class="card">
                    <div class="card-header">
                        <h2 class="card-title">Programmatic Authorization & Ownership Audit</h2>
                    </div>
                    <p style="color: var(--text-secondary); font-size: 0.85rem; margin-bottom: 1.25rem;">
                        Demonstrates vendor identity authorization. <code>VENDOR_REPRESENTATIVE</code> users can only inspect audit records bound to their vendor account.
                    </p>

                    <form action="${pageContext.request.contextPath}/vendor-performance" method="get" class="form-grid">
                        <div class="form-group">
                            <label class="form-label">Vendor Identity to Audit</label>
                            <input type="text" name="vendorName" class="form-control" placeholder="e.g. Acme_Freight or Global_Logistics" required value="<%= request.getParameter("vendorName") != null ? request.getParameter("vendorName") : "" %>">
                        </div>
                        <div class="form-group" style="justify-content: flex-end;">
                            <button type="submit" class="btn btn-primary">Execute Ownership Audit Check &rarr;</button>
                        </div>
                    </form>

                    <% if ("ACCESS_GRANTED".equals(request.getAttribute("accessCheckResult"))) { %>
                        <div class="alert alert-success" style="margin-top: 1.5rem;">
                            <div>
                                <strong>✅ Access Granted:</strong> Authorization confirmed for vendor identity '<strong><%= request.getAttribute("checkedVendor") %></strong>'.
                            </div>
                        </div>
                    <% } else if ("ACCESS_DENIED".equals(request.getAttribute("accessCheckResult"))) { %>
                        <div class="alert alert-danger" style="margin-top: 1.5rem;">
                            <div>
                                <strong>🚫 Access Forbidden (403):</strong> <%= request.getAttribute("errorMessage") %>
                                <br><small>Error Code: <%= request.getAttribute("errorCode") %></small>
                            </div>
                        </div>
                    <% } %>
                </div>

                <% VendorAuditDTO audit = (VendorAuditDTO) request.getAttribute("vendorAudit");
                   if (audit != null) { %>
                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Vendor Ownership Audit Record</h2>
                        </div>
                        <div class="form-grid">
                            <div class="form-group">
                                <label class="form-label">Audit ID</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= audit.getAuditId() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Vendor Identity</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= audit.getVendorName() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Executed Action</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= audit.getInvokedMethod() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Execution Status</label>
                                <div class="form-control" style="background: var(--bg-input); color: var(--accent-emerald); font-weight: 700;"><%= audit.getOutcome() %></div>
                            </div>
                        </div>
                    </div>
                <% } %>

                <div class="card">
                    <div class="card-header">
                        <h2 class="card-title">Vendor Performance Evaluation Matrix</h2>
                    </div>
                    <p style="color: var(--text-secondary); font-size: 0.85rem; margin-bottom: 1rem;">
                        Evaluated automatically every 15 minutes by persistent EJB timer (<code>InventoryReplenishTimerBean</code>).
                    </p>
                    <div class="table-responsive">
                        <table class="data-table">
                            <thead>
                                <tr>
                                    <th>VENDOR IDENTITY</th>
                                    <th>ON-TIME DELIVERY RATE</th>
                                    <th>CUSTOMS COMPLIANCE</th>
                                    <th>PERFORMANCE SCORE</th>
                                    <th>STATUS</th>
                                </tr>
                            </thead>
                            <tbody>
                                <tr>
                                    <td><strong>Acme_Freight</strong></td>
                                    <td>98.4%</td>
                                    <td>100.0%</td>
                                    <td><strong style="color: var(--accent-emerald);">98 / 100</strong></td>
                                    <td><span class="badge badge-CUSTOMS_CLEARED">EXCELLENT</span></td>
                                </tr>
                                <tr>
                                    <td><strong>Global_Logistics</strong></td>
                                    <td>94.2%</td>
                                    <td>96.5%</td>
                                    <td><strong style="color: var(--accent-cyan);">94 / 100</strong></td>
                                    <td><span class="badge badge-IN_TRANSIT">GOOD</span></td>
                                </tr>
                                <tr>
                                    <td><strong>TransWorld_Express</strong></td>
                                    <td>82.1%</td>
                                    <td>88.0%</td>
                                    <td><strong style="color: var(--accent-amber);">84 / 100</strong></td>
                                    <td><span class="badge badge-PENDING_CUSTOMS_CLEARANCE">WARNING</span></td>
                                </tr>
                            </tbody>
                        </table>
                    </div>
                </div>

            </main>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
