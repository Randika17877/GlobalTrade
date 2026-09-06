<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="com.globaltrade.scm.common.dto.CustomsDTO" %>
<%
    String currentUser = session.getAttribute("user") != null ? (String) session.getAttribute("user") : "admin1";
    String currentRole = session.getAttribute("role") != null ? (String) session.getAttribute("role") : "SYSTEM_ADMIN";
    String displayName = currentUser.equalsIgnoreCase("admin1") || currentUser.equalsIgnoreCase("admin") ? "Ravi Perera" : currentUser;
%>
<%
    String activeViewAttr = request.getAttribute("activeView") != null ? (String) request.getAttribute("activeView") : request.getParameter("view");
    boolean isComplianceView = "compliance".equalsIgnoreCase(activeViewAttr);
%>
<!DOCTYPE html>
<html lang="en" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><%= isComplianceView ? "Trade Compliance" : "Customs Clearance" %> — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <div class="app-wrapper">

        <jsp:include page="sidebar.jsp" />

        <div class="main-wrapper">
            <header class="top-header">
                <div class="header-title-group">
                    <h1><%= isComplianceView ? "Trade Compliance Audit" : "Customs Clearance" %></h1>
                    <p class="header-subtitle"><%= isComplianceView ? "Regulatory compliance checks, interceptor audit logs, and international trade rules." : "International trade customs declarations audit and clearance pipeline." %></p>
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

                <% if (isComplianceView) { %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Compliance Rules & Interceptor Evaluation Matrix</h2>
                        </div>
                        <p style="color: var(--text-secondary); font-size: 0.85rem; margin-bottom: 1.25rem;">
                            Automated validation enforced via <code>ComplianceCheckInterceptor</code> before any international dispatch operation.
                        </p>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>RULE ID</th>
                                        <th>CHECK ITEM</th>
                                        <th>POLICY REQUIREMENT</th>
                                        <th>ENFORCEMENT BEHAVIOR</th>
                                        <th>STATUS</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td><strong>RULE-COMP-01</strong></td>
                                        <td>Route Validation</td>
                                        <td>Origin &amp; destination countries must be explicitly defined</td>
                                        <td>Throws <code>INVALID_ROUTE</code> error on missing route</td>
                                        <td><span class="badge badge-APPROVED">ACTIVE</span></td>
                                    </tr>
                                    <tr>
                                        <td><strong>RULE-COMP-02</strong></td>
                                        <td>Customs Record Linkage</td>
                                        <td>International shipments require active declaration entry</td>
                                        <td>Throws <code>CUSTOMS_DECLARATION_MISSING</code> exception</td>
                                        <td><span class="badge badge-APPROVED">ACTIVE</span></td>
                                    </tr>
                                    <tr>
                                        <td><strong>RULE-COMP-03</strong></td>
                                        <td>HS Tariff Verification</td>
                                        <td>Valid Harmonized Tariff Code must be provided for clearance</td>
                                        <td>Throws <code>HS_TARIFF_CODE_MISSING</code> exception</td>
                                        <td><span class="badge badge-APPROVED">ACTIVE</span></td>
                                    </tr>
                                    <tr>
                                        <td><strong>RULE-COMP-04</strong></td>
                                        <td>Deadline Expiration Check</td>
                                        <td>Clearance must complete before declared SLA deadline</td>
                                        <td>Throws <code>CUSTOMS_DEADLINE_EXPIRED</code> exception</td>
                                        <td><span class="badge badge-PENDING_CUSTOMS_CLEARANCE">MONITORED</span></td>
                                    </tr>
                                    <tr>
                                        <td><strong>RULE-COMP-05</strong></td>
                                        <td>Vendor Status Audit</td>
                                        <td>Carrier/Vendor status must be ACTIVE &amp; certified</td>
                                        <td>Throws <code>VENDOR_INACTIVE</code> exception</td>
                                        <td><span class="badge badge-APPROVED">ACTIVE</span></td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>
                <% } %>

                <div class="card">
                    <div class="card-header">
                        <h2 class="card-title">Customs Declaration Search</h2>
                    </div>
                    <form action="${pageContext.request.contextPath}/customs-clearance<%= isComplianceView ? "?view=compliance" : "" %>" method="post" class="form-grid">
                        <input type="hidden" name="action" value="search">
                        <% if (isComplianceView) { %>
                            <input type="hidden" name="view" value="compliance">
                        <% } %>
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
                                <form action="${pageContext.request.contextPath}/customs-clearance<%= isComplianceView ? "?view=compliance" : "" %>" method="post">
                                    <input type="hidden" name="action" value="clear">
                                    <% if (isComplianceView) { %>
                                        <input type="hidden" name="view" value="compliance">
                                    <% } %>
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
