<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.ShipmentDTO" %>
<%@ page import="java.util.List" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Shipment Details & Tracking — GlobalTrade SCM</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
    <style>
        .timeline {
            display: flex;
            justify-content: space-between;
            position: relative;
            margin: 2rem 0;
        }
        .timeline::before {
            content: '';
            position: absolute;
            top: 20px;
            left: 5%;
            right: 5%;
            height: 4px;
            background: var(--border-color);
            z-index: 1;
        }
        .timeline-step {
            position: relative;
            z-index: 2;
            text-align: center;
            background: var(--bg-primary);
            padding: 0 0.5rem;
        }
        .timeline-node {
            width: 40px;
            height: 40px;
            border-radius: 50%;
            background: var(--bg-card);
            border: 2px solid var(--border-color);
            display: flex;
            align-items: center;
            justify-content: center;
            margin: 0 auto 0.5rem;
            font-weight: 700;
            color: var(--text-muted);
        }
        .timeline-step.active .timeline-node {
            border-color: var(--accent-cyan);
            background: var(--accent-blue);
            color: #fff;
            box-shadow: 0 0 15px rgba(6, 182, 212, 0.5);
        }
        .timeline-label {
            font-size: 0.8rem;
            font-weight: 600;
            color: var(--text-secondary);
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
            <li><a href="${pageContext.request.contextPath}/dashboard" class="nav-link">Dashboard</a></li>
            <li><a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-link active">Shipments</a></li>
            <li><a href="${pageContext.request.contextPath}/customs-clearance" class="nav-link">Customs</a></li>
            <li><a href="${pageContext.request.contextPath}/vendor-performance" class="nav-link">Vendors</a></li>
        </ul>
    </header>

    <main class="container">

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
                <h2 class="card-title">Shipment Lookup & Filter</h2>
            </div>
            <form action="${pageContext.request.contextPath}/shipment-tracking" method="get" class="form-grid">
                <div class="form-group">
                    <label class="form-label">Search Tracking Number</label>
                    <input type="text" name="trackingNumber" class="form-control" placeholder="e.g. GT-2026-1001" value="<%= request.getParameter("trackingNumber") != null ? request.getParameter("trackingNumber") : "" %>">
                </div>
                <div class="form-group">
                    <label class="form-label">Filter by Lifecycle Status</label>
                    <select name="status" class="form-control">
                        <option value="">-- All Statuses --</option>
                        <option value="CREATED">CREATED</option>
                        <option value="PENDING_CUSTOMS_CLEARANCE">PENDING_CUSTOMS_CLEARANCE</option>
                        <option value="CUSTOMS_CLEARED">CUSTOMS_CLEARED</option>
                        <option value="IN_TRANSIT">IN_TRANSIT</option>
                        <option value="AT_PORT_OF_ENTRY">AT_PORT_OF_ENTRY</option>
                        <option value="DELIVERED">DELIVERED</option>
                        <option value="DELAYED">DELAYED</option>
                        <option value="EXCEPTION">EXCEPTION</option>
                    </select>
                </div>
                <div class="form-group" style="justify-content: flex-end;">
                    <button type="submit" class="btn btn-primary">Search & Filter</button>
                </div>
            </form>
        </div>

        <% ShipmentDTO s = (ShipmentDTO) request.getAttribute("shipment");
           if (s != null) { %>
            <div class="card">
                <div class="card-header">
                    <div>
                        <h2 class="card-title">Shipment: <%= s.getTrackingNumber() %></h2>
                        <span class="badge badge-<%= s.getStatus() %>" style="margin-top: 0.4rem;"><%= s.getStatus() %></span>
                    </div>
                    <div>
                        <a href="${pageContext.request.contextPath}/customs-clearance?declarationNumber=<%= s.getTrackingNumber() %>-DEC" class="btn btn-secondary btn-sm">Inspect Customs Declaration</a>
                    </div>
                </div>

                <div class="timeline">
                    <div class="timeline-step <%= s.getStatus().ordinal() >= 0 ? "active" : "" %>">
                        <div class="timeline-node">1</div>
                        <div class="timeline-label">Created</div>
                    </div>
                    <div class="timeline-step <%= s.getStatus().ordinal() >= 2 ? "active" : "" %>">
                        <div class="timeline-node">2</div>
                        <div class="timeline-label">Customs Cleared</div>
                    </div>
                    <div class="timeline-step <%= s.getStatus().ordinal() >= 3 ? "active" : "" %>">
                        <div class="timeline-node">3</div>
                        <div class="timeline-label">In-Transit</div>
                    </div>
                    <div class="timeline-step <%= s.getStatus().ordinal() >= 4 ? "active" : "" %>">
                        <div class="timeline-node">4</div>
                        <div class="timeline-label">Port of Entry</div>
                    </div>
                    <div class="timeline-step <%= s.getStatus().ordinal() >= 6 ? "active" : "" %>">
                        <div class="timeline-node">5</div>
                        <div class="timeline-label">Delivered</div>
                    </div>
                </div>

                <div class="form-grid" style="margin-top: 2rem;">
                    <div class="form-group">
                        <label class="form-label">Origin Country</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= s.getOriginCountry() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Destination Country</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= s.getDestinationCountry() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Assigned Carrier/Vendor</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= s.getVendorName() != null ? s.getVendorName() : "Unassigned" %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Customs Status</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= s.isCustomsCleared() ? "Cleared ✅" : "Pending Customs Audit ⏳" %></div>
                    </div>
                </div>

                <div style="margin-top: 2rem; padding-top: 1rem; border-top: 1px solid var(--border-color);">
                    <h3 style="font-size: 1.1rem; color: #fff; margin-bottom: 1rem;">Update Lifecycle State</h3>
                    <form action="${pageContext.request.contextPath}/shipment-tracking" method="post" style="display: flex; gap: 1rem; align-items: flex-end;">
                        <input type="hidden" name="action" value="updateStatus">
                        <input type="hidden" name="trackingNumber" value="<%= s.getTrackingNumber() %>">
                        <div class="form-group" style="flex: 1;">
                            <label class="form-label">New Status Transition</label>
                            <select name="newStatus" class="form-control">
                                <option value="PENDING_CUSTOMS_CLEARANCE">PENDING_CUSTOMS_CLEARANCE</option>
                                <option value="CUSTOMS_CLEARED">CUSTOMS_CLEARED</option>
                                <option value="IN_TRANSIT">IN_TRANSIT</option>
                                <option value="AT_PORT_OF_ENTRY">AT_PORT_OF_ENTRY</option>
                                <option value="OUT_FOR_DELIVERY">OUT_FOR_DELIVERY</option>
                                <option value="DELIVERED">DELIVERED</option>
                                <option value="DELAYED">DELAYED</option>
                                <option value="EXCEPTION">EXCEPTION</option>
                            </select>
                        </div>
                        <button type="submit" class="btn btn-primary">Apply Status Change</button>
                    </form>
                </div>
            </div>
        <% } %>

        <% List<ShipmentDTO> list = (List<ShipmentDTO>) request.getAttribute("shipments");
           if (list != null && !list.isEmpty()) { %>
            <div class="card">
                <div class="card-header">
                    <h2 class="card-title"><%= request.getAttribute("activeFilter") != null ? request.getAttribute("activeFilter") : "Filtered Shipments" %></h2>
                </div>
                <div class="table-responsive">
                    <table class="data-table">
                        <thead>
                            <tr>
                                <th>Tracking Number</th>
                                <th>Origin</th>
                                <th>Destination</th>
                                <th>Vendor</th>
                                <th>Status</th>
                                <th>Action</th>
                            </tr>
                        </thead>
                        <tbody>
                            <% for (ShipmentDTO item : list) { %>
                                <tr>
                                    <td><strong><%= item.getTrackingNumber() %></strong></td>
                                    <td><%= item.getOriginCountry() %></td>
                                    <td><%= item.getDestinationCountry() %></td>
                                    <td><%= item.getVendorName() != null ? item.getVendorName() : "N/A" %></td>
                                    <td><span class="badge badge-<%= item.getStatus() %>"><%= item.getStatus() %></span></td>
                                    <td><a href="${pageContext.request.contextPath}/shipment-tracking?trackingNumber=<%= item.getTrackingNumber() %>" class="btn btn-secondary btn-sm">View Details</a></td>
                                </tr>
                            <% } %>
                        </tbody>
                    </table>
                </div>
            </div>
        <% } %>

    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
