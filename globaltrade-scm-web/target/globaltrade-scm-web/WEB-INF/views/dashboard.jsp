<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%@ page import="com.globaltrade.scm.common.dto.ShipmentDTO" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Logistics Dashboard — GlobalTrade SCM</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <header class="navbar">
        <a href="${pageContext.request.contextPath}/" class="brand">
            <div class="brand-icon">GT</div>
            <div class="brand-title">GlobalTrade <span>SCM</span></div>
        </a>
        <ul class="nav-links">
            <li><a href="${pageContext.request.contextPath}/dashboard" class="nav-link active">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-link">Shipments</a></li>
            <li><a href="${pageContext.request.contextPath}/customs-clearance" class="nav-link">Customs</a></li>
            <li><a href="${pageContext.request.contextPath}/vendor-performance" class="nav-link">Vendors</a></li>
            <li>
                <div class="user-badge">
                    <span>👤 <%= session.getAttribute("user") != null ? session.getAttribute("user") : "Coordinator" %></span>
                    <span class="role-pill"><%= session.getAttribute("role") != null ? session.getAttribute("role") : "LOGISTICS_COORDINATOR" %></span>
                </div>
            </li>
            <li><a href="${pageContext.request.contextPath}/logout" class="nav-link" style="color: var(--accent-rose);">Logout</a></li>
        </ul>
    </header>

    <main class="container">

        <% Map<String, Integer> metrics = (Map<String, Integer>) request.getAttribute("metrics"); %>
        <div class="metrics-grid">
            <div class="metric-card">
                <div class="metric-label">Active In-Transit</div>
                <div id="metric-in-transit" class="metric-value"><%= metrics != null && metrics.get("inTransitCount") != null ? metrics.get("inTransitCount") : 0 %></div>
                <p style="font-size: 0.8rem; color: var(--text-muted); margin-top: 0.2rem;">Live tracked shipments</p>
            </div>
            <div class="metric-card warning">
                <div class="metric-label">Delayed Shipments</div>
                <div id="metric-delayed" class="metric-value"><%= metrics != null && metrics.get("delayedCount") != null ? metrics.get("delayedCount") : 0 %></div>
                <p style="font-size: 0.8rem; color: var(--text-muted); margin-top: 0.2rem;">ETA pushed back</p>
            </div>
            <div class="metric-card danger">
                <div class="metric-label">Exceptions Reported</div>
                <div id="metric-exception" class="metric-value"><%= metrics != null && metrics.get("exceptionCount") != null ? metrics.get("exceptionCount") : 0 %></div>
                <p style="font-size: 0.8rem; color: var(--text-muted); margin-top: 0.2rem;">Border or audit holds</p>
            </div>
            <div class="metric-card warning">
                <div class="metric-label">Overdue Clearance</div>
                <div id="metric-overdue" class="metric-value"><%= metrics != null && metrics.get("overdueCount") != null ? metrics.get("overdueCount") : 0 %></div>
                <p style="font-size: 0.8rem; color: var(--text-muted); margin-top: 0.2rem;">Deadline elapsed</p>
            </div>
        </div>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-danger">
                <span>⚠️ <%= request.getAttribute("errorMessage") %></span>
            </div>
        <% } %>

        <% if (request.getAttribute("successMessage") != null) { %>
            <div class="alert alert-success">
                <span>✅ <%= request.getAttribute("successMessage") %></span>
            </div>
        <% } %>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Quick Dispatch & Shipment Initiation</h2>
            </div>
            <form action="${pageContext.request.contextPath}/shipment-tracking" method="post">
                <input type="hidden" name="action" value="create">
                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label">Tracking Number</label>
                        <input type="text" name="trackingNumber" class="form-control" placeholder="GT-2026-XXXX" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Origin Country</label>
                        <input type="text" name="originCountry" class="form-control" placeholder="e.g. GERMANY" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Destination Country</label>
                        <input type="text" name="destinationCountry" class="form-control" placeholder="e.g. USA" required>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Carrier / Vendor</label>
                        <input type="text" name="vendorName" class="form-control" placeholder="e.g. Acme_Freight" required>
                    </div>
                </div>
                <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                    <button type="submit" class="btn btn-primary">Create & Dispatch Shipment &rarr;</button>
                </div>
            </form>
        </div>

        <div class="card">
            <div class="card-header">
                <h2 class="card-title">Active Logistics Fleet Monitoring</h2>
                <input type="text" id="tableSearchInput" class="form-control" style="max-width: 250px;" placeholder="🔍 Filter shipments...">
            </div>
            <div class="table-responsive">
                <table class="data-table" id="dataTable">
                    <thead>
                        <tr>
                            <th>Tracking #</th>
                            <th>Origin</th>
                            <th>Destination</th>
                            <th>Vendor</th>
                            <th>Status</th>
                            <th>Customs Cleared</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <% List<ShipmentDTO> list = (List<ShipmentDTO>) request.getAttribute("inTransitShipments");
                           if (list != null && !list.isEmpty()) {
                               for (ShipmentDTO s : list) { %>
                               <tr>
                                   <td><strong><%= s.getTrackingNumber() %></strong></td>
                                   <td><%= s.getOriginCountry() %></td>
                                   <td><%= s.getDestinationCountry() %></td>
                                   <td><%= s.getVendorName() != null ? s.getVendorName() : "N/A" %></td>
                                   <td><span class="badge badge-<%= s.getStatus() != null ? s.getStatus().name() : "CREATED" %>"><%= s.getStatus() %></span></td>
                                   <td><%= s.isCustomsCleared() ? "✅ Cleared" : "⏳ Pending" %></td>
                                   <td>
                                       <a href="${pageContext.request.contextPath}/shipment-tracking?trackingNumber=<%= s.getTrackingNumber() %>" class="btn btn-secondary btn-sm">Inspect</a>
                                   </td>
                               </tr>
                        <%     }
                           } else { %>
                               <tr>
                                   <td colspan="7" style="text-align: center; color: var(--text-muted); padding: 2rem;">
                                       No active in-transit shipments found in current session. Create a new shipment above.
                                   </td>
                               </tr>
                        <% } %>
                    </tbody>
                </table>
            </div>
        </div>

    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation. Logged in as <%= session.getAttribute("user") %>.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
