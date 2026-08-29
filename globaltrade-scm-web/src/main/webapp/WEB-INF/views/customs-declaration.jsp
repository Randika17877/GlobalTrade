<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.CustomsDTO" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Customs Declaration & Border Clearance — GlobalTrade SCM</title>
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
            <li><a href="${pageContext.request.contextPath}/customs-clearance" class="nav-link active">Customs</a></li>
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
                <h2 class="card-title">Customs Declaration Search</h2>
            </div>
            <form action="${pageContext.request.contextPath}/customs-clearance" method="post" class="form-grid">
                <input type="hidden" name="action" value="search">
                <div class="form-group">
                    <label class="form-label">Declaration Number</label>
                    <input type="text" name="declarationNumber" class="form-control" placeholder="e.g. DEC-2026-8801 or GT-2026-1001-DEC" required value="<%= request.getParameter("declarationNumber") != null ? request.getParameter("declarationNumber") : "" %>">
                </div>
                <div class="form-group" style="justify-content: flex-end;">
                    <button type="submit" class="btn btn-primary">Search Declaration &rarr;</button>
                </div>
            </form>
        </div>

        <% CustomsDTO record = (CustomsDTO) request.getAttribute("customsRecord");
           if (record != null) { %>
            <div class="card">
                <div class="card-header">
                    <div>
                        <h2 class="card-title">Declaration # <%= record.getDeclarationNumber() %></h2>
                    </div>
                    <div>
                        <span class="badge <%= record.isCleared() ? "badge-CUSTOMS_CLEARED" : "badge-PENDING_CUSTOMS_CLEARANCE" %>">
                            <%= record.isCleared() ? "CLEARED" : "PENDING CLEARANCE" %>
                        </span>
                    </div>
                </div>

                <div class="form-grid">
                    <div class="form-group">
                        <label class="form-label">Associated Shipment Tracking #</label>
                        <div class="form-control" style="background: var(--bg-glass);">
                            <a href="${pageContext.request.contextPath}/shipment-tracking?trackingNumber=<%= record.getShipmentTrackingNumber() %>" style="color: var(--accent-cyan); font-weight: 700;">
                                <%= record.getShipmentTrackingNumber() %>
                            </a>
                        </div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Tariff Code (HS Code)</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= record.getTariffCode() %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Clearance Deadline</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= record.getClearanceDeadline() != null ? record.getClearanceDeadline().toString() : "N/A" %></div>
                    </div>
                    <div class="form-group">
                        <label class="form-label">Clearance Date</label>
                        <div class="form-control" style="background: var(--bg-glass);"><%= record.getClearanceDate() != null ? record.getClearanceDate().toString() : "Not Cleared Yet" %></div>
                    </div>
                </div>

                <% if (record.getNotes() != null && !record.getNotes().isBlank()) { %>
                    <div style="margin-top: 1.25rem;">
                        <label class="form-label">Customs Inspector Notes</label>
                        <div class="form-control" style="background: var(--bg-glass); min-height: 60px;"><%= record.getNotes() %></div>
                    </div>
                <% } %>

                <% if (!record.isCleared()) { %>
                    <div style="margin-top: 2rem; padding-top: 1.5rem; border-top: 1px solid var(--border-color);">
                        <h3 style="font-size: 1.1rem; color: #fff; margin-bottom: 1rem;">Authorize Customs Clearance</h3>
                        <form action="${pageContext.request.contextPath}/customs-clearance" method="post">
                            <input type="hidden" name="action" value="clear">
                            <input type="hidden" name="declarationNumber" value="<%= record.getDeclarationNumber() %>">
                            
                            <div class="form-group" style="margin-bottom: 1.25rem;">
                                <label class="form-label">Clearance Audit Notes</label>
                                <textarea name="notes" class="form-control" rows="3" placeholder="Enter customs clearance verification notes, tariff compliance confirmation..."></textarea>
                            </div>

                            <button type="submit" class="btn btn-success">Execute Border Clearance & Update Status &rarr;</button>
                        </form>
                    </div>
                <% } %>

            </div>
        <% } %>

    </main>

    <footer>
        <p>&copy; 2026 GlobalTrade Logistics Corporation.</p>
    </footer>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
