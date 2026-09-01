<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.CustomsDTO" %>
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
    <title>Customs Clearance — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <div class="app-wrapper">

        <jsp:include page="sidebar.jsp" />

        <!-- Main Workspace Area -->
        <div class="main-wrapper">
            <header class="top-header">
                <div class="header-title-group">
                    <h1>Customs Clearance</h1>
                    <p class="header-subtitle">International trade customs declarations audit and clearance pipeline.</p>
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
                        <h2 class="card-title">Customs Declaration Search</h2>
                    </div>
                    <form action="${pageContext.request.contextPath}/customs-clearance" method="post" class="form-grid">
                        <input type="hidden" name="action" value="search">
                        <div class="form-group">
                            <label class="form-label">Declaration Number</label>
                            <input type="text" name="declarationNumber" class="form-control" placeholder="e.g. DEC-2026-8801 or TRK-2026-0003-DEC" required value="<%= request.getParameter("declarationNumber") != null ? request.getParameter("declarationNumber") : "" %>">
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
                                <div class="form-control" style="background: var(--bg-input);">
                                    <a href="${pageContext.request.contextPath}/shipment-tracking?trackingNumber=<%= record.getTrackingNumber() %>" style="color: var(--accent-cyan); font-weight: 700;">
                                        <%= record.getTrackingNumber() %>
                                    </a>
                                </div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Tariff Code (HS Code)</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= record.getTariffCode() %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Clearance Deadline</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= record.getClearanceDeadline() != null ? record.getClearanceDeadline().toString() : "N/A" %></div>
                            </div>
                            <div class="form-group">
                                <label class="form-label">Clearance Date</label>
                                <div class="form-control" style="background: var(--bg-input);"><%= record.getClearanceDate() != null ? record.getClearanceDate().toString() : "Not Cleared Yet" %></div>
                            </div>
                        </div>

                        <% if (record.getNotes() != null && !record.getNotes().isBlank()) { %>
                            <div style="margin-top: 1.25rem;">
                                <label class="form-label">Customs Inspector Notes</label>
                                <div class="form-control" style="background: var(--bg-input); min-height: 60px;"><%= record.getNotes() %></div>
                            </div>
                        <% } %>

                        <% if (!record.isCleared()) { %>
                            <div style="margin-top: 2rem; padding-top: 1.5rem; border-top: 1px solid var(--border-color);">
                                <h3 style="font-size: 1rem; color: var(--text-heading); margin-bottom: 1rem;">Authorize Customs Clearance</h3>
                                <form action="${pageContext.request.contextPath}/customs-clearance" method="post">
                                    <input type="hidden" name="action" value="clear">
                                    <input type="hidden" name="declarationNumber" value="<%= record.getDeclarationNumber() %>">
                                    
                                    <div class="form-group" style="margin-bottom: 1.25rem;">
                                        <label class="form-label">Clearance Audit Notes</label>
                                        <textarea name="notes" class="form-control" rows="3" placeholder="Enter customs clearance verification notes, tariff compliance confirmation..."></textarea>
                                    </div>

                                    <button type="submit" class="btn btn-primary">Execute Border Clearance & Update Status &rarr;</button>
                                </form>
                            </div>
                        <% } %>

                    </div>
                <% } %>

            </main>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
