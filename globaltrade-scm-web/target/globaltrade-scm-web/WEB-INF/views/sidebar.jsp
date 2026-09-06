<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    String currentUser = session.getAttribute("user") != null ? (String) session.getAttribute("user") : "admin1";
    String currentRole = session.getAttribute("role") != null ? (String) session.getAttribute("role") : "SYSTEM_ADMIN";
    String displayName = currentUser.equalsIgnoreCase("admin1") || currentUser.equalsIgnoreCase("admin") ? "Ravi Perera" : currentUser;

    String uri = request.getRequestURI();
    String query = request.getQueryString();
    if (query == null) query = "";

    boolean isDashboard = uri.contains("/dashboard");
    boolean isShipment = uri.contains("/shipment-tracking");
    boolean isCustoms = uri.contains("/customs-clearance");
    boolean isVendor = uri.contains("/vendor-performance");

    String activeView = request.getAttribute("activeView") != null ? (String) request.getAttribute("activeView") : "overview";
%>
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
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-item <%= (isDashboard && activeView.equals("overview") && !query.contains("view=overview")) ? "active" : "" %>">
                <span class="icon">📊</span>
                <span>Dashboard</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=overview" class="nav-item <%= (isDashboard && query.contains("view=overview")) ? "active" : "" %>">
                <span class="icon">📈</span>
                <span>Overview</span>
            </a>
        </div>

        <div class="nav-section">
            <div class="nav-section-title">OPERATIONS</div>
            <a href="${pageContext.request.contextPath}/shipment-tracking" class="nav-item <%= (isShipment && !query.contains("view=track") && !activeView.equals("track")) ? "active" : "" %>">
                <span class="icon">🚚</span>
                <span>Shipments</span>
            </a>
            <a href="${pageContext.request.contextPath}/shipment-tracking?view=track" class="nav-item <%= (isShipment && (query.contains("view=track") || activeView.equals("track"))) ? "active" : "" %>">
                <span class="icon">📍</span>
                <span>Track</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=inventory" class="nav-item <%= (isDashboard && activeView.equals("inventory")) ? "active" : "" %>">
                <span class="icon">📦</span>
                <span>Inventory</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=orders" class="nav-item <%= (isDashboard && activeView.equals("orders")) ? "active" : "" %>">
                <span class="icon">📑</span>
                <span>Orders</span>
            </a>
        </div>

        <div class="nav-section">
            <div class="nav-section-title">COMPLIANCE</div>
            <a href="${pageContext.request.contextPath}/customs-clearance" class="nav-item <%= (isCustoms && !query.contains("view=compliance") && !activeView.equals("compliance")) ? "active" : "" %>">
                <span class="icon">🛃</span>
                <span>Customs</span>
            </a>
            <a href="${pageContext.request.contextPath}/customs-clearance?view=compliance" class="nav-item <%= (isCustoms && (query.contains("view=compliance") || activeView.equals("compliance"))) ? "active" : "" %>">
                <span class="icon">✅</span>
                <span>Compliance</span>
            </a>
        </div>

        <div class="nav-section">
            <div class="nav-section-title">VENDORS</div>
            <a href="${pageContext.request.contextPath}/vendor-performance" class="nav-item <%= (isVendor && !query.contains("view=carriers") && !query.contains("view=audit") && !activeView.equals("carriers") && !activeView.equals("audit")) ? "active" : "" %>">
                <span class="icon">🏬</span>
                <span>Vendors</span>
            </a>
            <a href="${pageContext.request.contextPath}/vendor-performance?view=carriers" class="nav-item <%= (isVendor && (query.contains("view=carriers") || activeView.equals("carriers"))) ? "active" : "" %>">
                <span class="icon">🚢</span>
                <span>Carriers</span>
            </a>
        </div>

        <div class="nav-section">
            <div class="nav-section-title">SYSTEM</div>
            <a href="${pageContext.request.contextPath}/vendor-performance?view=audit" class="nav-item <%= (isVendor && (query.contains("view=audit") || activeView.equals("audit"))) ? "active" : "" %>">
                <span class="icon">📋</span>
                <span>Audit Log</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=alerts" class="nav-item <%= (isDashboard && activeView.equals("alerts")) ? "active" : "" %>">
                <span class="icon">🔔</span>
                <span>Alerts</span>
            </a>
            <a href="${pageContext.request.contextPath}/api/metrics" class="nav-item" target="_blank">
                <span class="icon">⚡</span>
                <span>Metrics</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=timers" class="nav-item <%= (isDashboard && activeView.equals("timers")) ? "active" : "" %>">
                <span class="icon">⏱️</span>
                <span>Timers</span>
            </a>
            <a href="${pageContext.request.contextPath}/dashboard?view=settings" class="nav-item <%= (isDashboard && activeView.equals("settings")) ? "active" : "" %>">
                <span class="icon">⚙️</span>
                <span>Settings</span>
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
