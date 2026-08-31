<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.ShipmentDTO" %>
<%@ page import="java.util.List" %>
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
    <title>Shipments & Tracking — GlobalTrade Logistics Corp</title>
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
                    <a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-item active">
                        <span class="icon">🚚</span>
                        <span>Shipments</span>
                    </a>
                    <a href="${pageContext.request.contextPath}/shipment-tracking?view=track" class="nav-item">
                        <span class="icon">📍</span>
                        <span>Track</span>
                    </a>
                    <a href="${pageContext.request.contextPath}/dashboard?view=inventory" class="nav-item">
                        <span class="icon">📦</span>
                        <span>Inventory</span>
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
                    <a href="${pageContext.request.contextPath}/vendor-performance" class="nav-item">
                        <span class="icon">🏬</span>
                        <span>Vendors</span>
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
                    <h1>Shipment Management</h1>
                    <p class="header-subtitle">Real-time status updates, route tracking, and lifecycle control.</p>
                </div>
                <div class="header-actions">
                    <button id="themeToggleBtn" class="btn btn-outline btn-sm">☀️ Light Mode</button>
                    <button id="btnRefreshMetrics" class="btn btn-secondary btn-sm">Refresh</button>
                </div>
            </header>

            <main class="content-area">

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
                            <input type="text" name="trackingNumber" class="form-control" placeholder="e.g. TRK-2026-0002" value="<%= request.getParameter("trackingNumber") != null ? request.getParameter("trackingNumber") : "" %>">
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
                                <div class="form-control" style="background: var(--bg-input);"><%= s.getOriginCountry() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Destination Country</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= s.getDestinationCountry() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Assigned Carrier/Vendor</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= s.getVendorName() != null ? s.getVendorName() : "Unassigned" %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Customs Status</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= s.isCustomsCleared() ? "Cleared ✅" : "Pending Customs Audit ⏳" %></div>
                            </div>
                        </div>

                        <div style="margin-top: 2rem; padding-top: 1rem; border-top: 1px solid var(--border-color);">
                            <h3 style="font-size: 1rem; color: var(--text-heading); margin-bottom: 1rem;">Update Lifecycle State</h3>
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
                                        <th>TRACKING NUMBER</th>
                                        <th>ORIGIN</th>
                                        <th>DESTINATION</th>
                                        <th>VENDOR</th>
                                        <th>STATUS</th>
                                        <th>ACTION</th>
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
                                            <td><a href="${pageContext.request.contextPath}/shipment-tracking?trackingNumber=<%= item.getTrackingNumber() %>" class="btn btn-secondary btn-sm">Inspect</a></td>
                                        </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>
                <% } %>

            </main>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
