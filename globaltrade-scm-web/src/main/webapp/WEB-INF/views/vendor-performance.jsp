<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.VendorAuditDTO" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Vendor Performance & Ownership Audit — GlobalTrade SCM</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <header class="navbar">
        <a href="${pageContext.request.contextPath}/" class="brand">
            <div class="brand-icon">GT</div>
            <div class="brand-title">GlobalTrade <span>SCM</span></div>
        </a>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/dashboard" class="nav-link">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-link">Shipments</a></li>
            <li><a href="${pageContext.request.contextPath}/customs-clearance" class="nav-link">Customs</a></li>
            <li><a href="${pageContext.request.contextPath}/vendor-performance" class="nav-link active">Vendors</a></li>
        </ul>
    </header>

    <main class="container">

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Programmatic Authorization & Vendor Ownership Check</h2>
            </div>
            <p style="color: var(--text-secondary); margin-bottom: 1.25rem;">
                Demonstrates data-dependent security verification. VENDOR_REPRESENTATIVE callers may only access audit metrics for their own vendor identity.
            </p>

            <form action="${pageContext.request.contextPath}/vendor-performance" method="get" class="form-grid">
                <div class="form-group">
                    <label class="form-label">Vendor Name to Verify</label>
                    <input type="text" name="vendorName" class="form-control" placeholder="e.g. Acme_Freight or Global_Logistics" required value="<%= request.getParameter("vendorName") != null ? request.getParameter("vendorName") : "" %>">
                </div>
                <div class="form-group" style="justify-content: flex-end;">
                    <button type="submit" class="btn btn-primary">Run Ownership Audit Check &rarr;</button>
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
                        <div class="form-control" style="background: var(--bg-glass);"><%= audit.getId() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Vendor Identity</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= audit.getVendorName() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Executed Action</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= audit.getAction() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Execution Status</label>
                        <div class="form-control" style="background: var(--bg-glass); color: var(--accent-emerald); font-weight: 700;"><%= audit.getStatus() %></div>
                    </div>
                </div>
            </div>
        <% } %>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Vendor Performance Automated Evaluation Metrics</h2>
            </div>
            <p style="color: var(--text-secondary); margin-bottom: 1rem;">
                Evaluated periodically via <code>VendorPerformanceTimerBean</code> (EJB Persistent Timer Service).
            </p>
            <div class="table-responsive">
                <table class="data-table">
                    <thead>
                        <tr>
                            <th>Vendor Identity</th>
                            <th>On-Time Delivery Rate</th>
                            <th>Customs Clearance Compliance</th>
                            <th>Performance Score</th>
                            <th>Status</th>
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

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
