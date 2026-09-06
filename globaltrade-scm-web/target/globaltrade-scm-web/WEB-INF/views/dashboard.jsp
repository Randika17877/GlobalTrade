<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.Map" %>
<%@ page import="java.util.List" %>
<%@ page import="com.globaltrade.scm.common.dto.ShipmentDTO" %>
<%@ page import="com.globaltrade.scm.ejb.entity.InventoryItem" %>
<%@ page import="com.globaltrade.scm.ejb.entity.Warehouse" %>
<%@ page import="com.globaltrade.scm.ejb.entity.DispatchRetryRecord" %>
<%
    String currentUser = session.getAttribute("user") != null ? (String) session.getAttribute("user") : "admin1";
    String currentRole = session.getAttribute("role") != null ? (String) session.getAttribute("role") : "SYSTEM_ADMIN";
    String displayName = currentUser.equalsIgnoreCase("admin1") || currentUser.equalsIgnoreCase("admin") ? "Ravi Perera" : currentUser;
    String activeView = request.getAttribute("activeView") != null ? (String) request.getAttribute("activeView") : "overview";
%>
<!DOCTYPE html>
<html lang="en" data-theme="dark">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard — GlobalTrade Logistics Corp</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/main.css">
</head>
<body>

    <div class="app-wrapper">

        <jsp:include page="sidebar.jsp" />

        <div class="main-wrapper">

            <header class="top-header">
                <div class="header-title-group">
                    <h1>Dashboard</h1>
                    <p class="header-subtitle">Welcome back, <%= displayName %>. Here's your logistics overview.</p>
                </div>
                <div class="header-actions">
                    <button id="themeToggleBtn" class="btn btn-outline btn-sm">☀️ Light Mode</button>
                    <button id="btnRefreshMetrics" class="btn btn-secondary btn-sm">Refresh</button>
                </div>
            </header>

            <main class="content-area">

                <% Map<String, Integer> metrics = (Map<String, Integer>) request.getAttribute("metrics");
                   int inTransit = metrics != null && metrics.get("inTransitCount") != null ? metrics.get("inTransitCount") : 2;
                   int delayed = metrics != null && metrics.get("delayedCount") != null ? metrics.get("delayedCount") : 0;
                   int exceptions = metrics != null && metrics.get("exceptionCount") != null ? metrics.get("exceptionCount") : 0;
                   int overdue = metrics != null && metrics.get("overdueCount") != null ? metrics.get("overdueCount") : 2;
                %>

                <div class="metrics-grid">
                    <div class="metric-card">
                        <div class="metric-header">
                            <span class="metric-title">TOTAL SHIPMENTS</span>
                        </div>
                        <div class="metric-value-row">
                            <span id="metric-total-shipments" class="metric-number"><%= inTransit + 8 %></span>
                        </div>
                        <div class="metric-subtext"><span id="metric-in-transit"><%= inTransit %></span> in transit</div>
                    </div>

                    <div class="metric-card">
                        <div class="metric-header">
                            <span class="metric-title">ACTIVE VENDORS</span>
                        </div>
                        <div class="metric-value-row">
                            <span id="metric-active-vendors" class="metric-number">5</span>
                        </div>
                        <div class="metric-subtext">6 total registered</div>
                    </div>

                    <div class="metric-card">
                        <div class="metric-header">
                            <span class="metric-title">BELOW REORDER / LOW STOCK</span>
                        </div>
                        <div class="metric-value-row">
                            <span class="metric-number">3</span>
                        </div>
                        <div class="metric-subtext">Items needing replenishment</div>
                    </div>

                    <div class="metric-card">
                        <div class="metric-header">
                            <span class="metric-title">CUSTOMS PENDING / COMPLIANCE</span>
                        </div>
                        <div class="metric-value-row">
                            <span id="metric-overdue" class="metric-number"><%= overdue %></span>
                        </div>
                        <div class="metric-subtext">1 customs hold</div>
                    </div>

                    <div class="metric-card">
                        <div class="metric-header">
                            <span class="metric-title">SYSTEM ALERTS</span>
                        </div>
                        <div class="metric-value-row">
                            <span id="metric-exception" class="metric-number"><%= exceptions %></span>
                        </div>
                        <div class="metric-subtext">Raised by the system</div>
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

                       <% if ("overview".equalsIgnoreCase(activeView)) { %>

                    <div class="dashboard-grid">

                        <div class="card">
                            <div class="card-header">
                                <h2 class="card-title">Recent Shipments</h2>
                                <input type="text" id="tableSearchInput" class="form-control" style="max-width: 180px; font-size: 0.8rem; padding: 0.35rem 0.6rem;" placeholder="🔍 Search...">
                            </div>
                            <div class="table-responsive">
                                <table class="data-table" id="dataTable">
                                    <thead>
                                        <tr>
                                            <th>TRACKING</th>
                                            <th>ROUTE</th>
                                            <th>STATUS</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td><strong>TRK-2026-0001</strong></td>
                                            <td>Shanghai, China → Los Angeles, USA</td>
                                            <td><span class="badge badge-CREATED">CREATED</span></td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0002</strong></td>
                                            <td>Rotterdam, Netherlands → New York, USA</td>
                                            <td><span class="badge badge-IN_TRANSIT">IN TRANSIT</span></td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0003</strong></td>
                                            <td>Singapore → Sydney, Australia</td>
                                            <td><span class="badge badge-CUSTOMS_HOLD">CUSTOMS HOLD</span></td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0004</strong></td>
                                            <td>Dubai, UAE → London, UK</td>
                                            <td><span class="badge badge-DELIVERED">DELIVERED</span></td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0005</strong></td>
                                            <td>Tokyo, Japan → Hamburg, Germany</td>
                                            <td><span class="badge badge-IN_TRANSIT">IN TRANSIT</span></td>
                                        </tr>
                                        <% List<ShipmentDTO> list = (List<ShipmentDTO>) request.getAttribute("inTransitShipments");
                                           if (list != null && !list.isEmpty()) {
                                               for (ShipmentDTO s : list) { %>
                                               <tr>
                                                   <td><strong><%= s.getTrackingNumber() %></strong></td>
                                                   <td><%= s.getOriginCountry() %> → <%= s.getDestinationCountry() %></td>
                                                   <td><span class="badge badge-<%= s.getStatus() != null ? s.getStatus().name() : "CREATED" %>"><%= s.getStatus() %></span></td>
                                               </tr>
                                        <%     }
                                           } %>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                        <div class="card">
                            <div class="card-header">
                                <h2 class="card-title">Compliance Overview</h2>
                            </div>
                            <div class="table-responsive">
                                <table class="data-table">
                                    <thead>
                                        <tr>
                                            <th>SHIPMENT</th>
                                            <th>STATUS</th>
                                            <th>VERIFIED BY</th>
                                        </tr>
                                    </thead>
                                    <tbody>
                                        <tr>
                                            <td><strong>TRK-2026-0001</strong></td>
                                            <td><span class="badge badge-PENDING">PENDING</span></td>
                                            <td><span style="color: var(--text-muted);">—</span></td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0002</strong></td>
                                            <td><span class="badge badge-APPROVED">APPROVED</span></td>
                                            <td>auditor</td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0003</strong></td>
                                            <td><span class="badge badge-FLAGGED">FLAGGED</span></td>
                                            <td>auditor</td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0004</strong></td>
                                            <td><span class="badge badge-APPROVED">APPROVED</span></td>
                                            <td>auditor</td>
                                        </tr>
                                        <tr>
                                            <td><strong>TRK-2026-0005</strong></td>
                                            <td><span class="badge badge-APPROVED">APPROVED</span></td>
                                            <td>Sera</td>
                                        </tr>
                                    </tbody>
                                </table>
                            </div>
                        </div>

                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Quick Dispatch & Shipment Creation</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/shipment-tracking" method="post">
                            <input type="hidden" name="action" value="create">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Tracking Number</label>
                                    <input type="text" name="trackingNumber" class="form-control" placeholder="TRK-2026-0006" required>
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
                <% } else if ("inventory".equalsIgnoreCase(activeView)) { %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Warehouse Inventory Stock Levels</h2>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>SKU CODE</th>
                                        <th>PRODUCT NAME</th>
                                        <th>LOCATION / WAREHOUSE</th>
                                        <th>AVAILABLE QTY</th>
                                        <th>RESERVED QTY</th>
                                        <th>REORDER THRESHOLD</th>
                                        <th>STATUS</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% List<InventoryItem> invList = (List<InventoryItem>) request.getAttribute("inventoryList");
                                       if (invList != null && !invList.isEmpty()) {
                                           for (InventoryItem item : invList) {
                                               boolean lowStock = item.getAvailableQty() <= item.getReorderThreshold();
                                    %>
                                           <tr>
                                               <td><strong><%= item.getSkuCode() %></strong></td>
                                               <td><%= item.getProductName() %></td>
                                               <td><%= item.getWarehouse() != null ? item.getWarehouse().getLocationName() + " (" + item.getWarehouse().getLocationCode() + ")" : "N/A" %></td>
                                               <td><strong><%= item.getAvailableQty() %></strong></td>
                                               <td><%= item.getReservedQty() %></td>
                                               <td><%= item.getReorderThreshold() %></td>
                                               <td>
                                                   <% if (lowStock) { %>
                                                       <span class="badge badge-FLAGGED">LOW STOCK</span>
                                                   <% } else { %>
                                                       <span class="badge badge-APPROVED">NORMAL</span>
                                                   <% } %>
                                               </td>
                                           </tr>
                                    <%     }
                                       } else { %>
                                           <tr>
                                               <td colspan="7" style="text-align: center; color: var(--text-muted);">No inventory records found in database.</td>
                                           </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Replenish Warehouse Stock</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="restock">
                            <input type="hidden" name="view" value="inventory">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Select SKU Code</label>
                                    <select name="skuCode" class="form-control" required style="background: var(--bg-card); color: var(--text-normal);">
                                        <% if (invList != null) {
                                               for (InventoryItem item : invList) { %>
                                                   <option value="<%= item.getSkuCode() %>"><%= item.getSkuCode() %> - <%= item.getProductName() %></option>
                                        <%     }
                                           } %>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Warehouse (Location Code)</label>
                                    <select name="locationCode" class="form-control" required style="background: var(--bg-card); color: var(--text-normal);">
                                        <% List<Warehouse> warehouses = (List<Warehouse>) request.getAttribute("warehouses");
                                           if (warehouses != null) {
                                               for (Warehouse wh : warehouses) { %>
                                                   <option value="<%= wh.getLocationCode() %>"><%= wh.getLocationName() %> (<%= wh.getLocationCode() %>)</option>
                                        <%     }
                                           } %>
                                    </select>
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Quantity to Add</label>
                                    <input type="number" name="quantity" class="form-control" value="50" min="1" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Submit Restock Request &rarr;</button>
                            </div>
                        </form>
                    </div>

                    <div class="card" style="margin-top: 1.5rem;">
                        <div class="card-header">
                            <h2 class="card-title">Create Replenishment Purchase Order (replenishment_order Table)</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="addReplenishmentOrder">
                            <input type="hidden" name="view" value="inventory">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">SKU Code</label>
                                    <input type="text" name="skuCode" class="form-control" placeholder="SKU-ELEC-9923" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Warehouse (Location Code)</label>
                                    <input type="text" name="locationCode" class="form-control" placeholder="WH-US-001" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Requested Quantity</label>
                                    <input type="number" name="quantity" class="form-control" value="200" min="1" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Create Replenishment Order &rarr;</button>
                            </div>
                        </form>
                    </div>

                    <div class="card" style="margin-top: 1.5rem;">
                        <div class="card-header">
                            <h2 class="card-title">Add Brand New Item to Inventory Table</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="addInventoryItem">
                            <input type="hidden" name="view" value="inventory">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">SKU Code</label>
                                    <input type="text" name="skuCode" class="form-control" placeholder="SKU-NEW-1001" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Product Name</label>
                                    <input type="text" name="productName" class="form-control" placeholder="Solar Inverter Unit" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Warehouse (Location Code)</label>
                                    <input type="text" name="locationCode" class="form-control" placeholder="WH-US-001" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Available Qty</label>
                                    <input type="number" name="availableQty" class="form-control" value="100" min="1" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Reorder Threshold</label>
                                    <input type="number" name="reorderThreshold" class="form-control" value="15" min="1" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Add Item to Database Table &rarr;</button>
                            </div>
                        </form>
                    </div>

                    <div class="card" style="margin-top: 1.5rem;">
                        <div class="card-header">
                            <h2 class="card-title">Add Brand New Vendor to Vendor Table</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="addVendor">
                            <input type="hidden" name="view" value="inventory">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Vendor / Carrier Name</label>
                                    <input type="text" name="vendorName" class="form-control" placeholder="DHL Express" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Contact Email</label>
                                    <input type="email" name="contactEmail" class="form-control" placeholder="contact@dhl.com" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Country</label>
                                    <input type="text" name="country" class="form-control" placeholder="GERMANY" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Add Vendor to Database Table &rarr;</button>
                            </div>
                        </form>
                    </div>

                <% } else if ("orders".equalsIgnoreCase(activeView)) { %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Atomic Order Processing &amp; Customs Bond Creation</h2>
                        </div>
                        <div class="card-body" style="padding: 1.25rem 0.6rem 0 0.6rem;">
                            <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 1.25rem; line-height: 1.4;">
                                Demonstrates <strong>Bean-Managed Transactions (BMT)</strong> with exact rollback control.
                                Submitting this form persists both the Shipment record and the Customs Declaration Record as an atomic unit.
                                If the validation checks fail (e.g., blank parameters, empty declaration number), the entire unit rolls back cleanly.
                            </p>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="processOrder">
                            <input type="hidden" name="view" value="orders">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Tracking Number</label>
                                    <input type="text" name="trackingNumber" class="form-control" placeholder="BMT-TRK-9000" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Origin Country</label>
                                    <input type="text" name="originCountry" class="form-control" placeholder="e.g. SOUTH_KOREA" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Destination Country</label>
                                    <input type="text" name="destinationCountry" class="form-control" placeholder="e.g. USA" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Carrier / Vendor</label>
                                    <input type="text" name="vendorName" class="form-control" placeholder="e.g. FedEx" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Declaration Number</label>
                                    <input type="text" name="declarationNumber" class="form-control" placeholder="DEC-99442" style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Tariff Code / HS Code</label>
                                    <input type="text" name="tariffCode" class="form-control" placeholder="HS-8517.12.00" style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Process Atomic Order &rarr;</button>
                            </div>
                        </form>
                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">In-Transit Shipments</h2>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>TRACKING NUMBER</th>
                                        <th>ORIGIN</th>
                                        <th>DESTINATION</th>
                                        <th>STATUS</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% List<ShipmentDTO> inTransitList = (List<ShipmentDTO>) request.getAttribute("inTransitShipments");
                                       if (inTransitList != null && !inTransitList.isEmpty()) {
                                           for (ShipmentDTO s : inTransitList) { %>
                                           <tr>
                                               <td><strong><%= s.getTrackingNumber() %></strong></td>
                                               <td><%= s.getOriginCountry() %></td>
                                               <td><%= s.getDestinationCountry() %></td>
                                               <td><span class="badge badge-<%= s.getStatus().name() %>"><%= s.getStatus() %></span></td>
                                           </tr>
                                    <%     }
                                       } else { %>
                                           <tr>
                                               <td colspan="4" style="text-align: center; color: var(--text-muted);">No in-transit shipments found.</td>
                                           </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                <% } else if ("alerts".equalsIgnoreCase(activeView)) { %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Active Low Stock Alerts</h2>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>SKU CODE</th>
                                        <th>PRODUCT NAME</th>
                                        <th>AVAILABLE</th>
                                        <th>THRESHOLD</th>
                                        <th>URGENCY</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% List<InventoryItem> lowStockList = (List<InventoryItem>) request.getAttribute("lowStockItems");
                                       if (lowStockList != null && !lowStockList.isEmpty()) {
                                           for (InventoryItem item : lowStockList) { %>
                                           <tr>
                                               <td><strong><%= item.getSkuCode() %></strong></td>
                                               <td><%= item.getProductName() %></td>
                                               <td><strong style="color: var(--status-critical);"><%= item.getAvailableQty() %></strong></td>
                                               <td><%= item.getReorderThreshold() %></td>
                                               <td><span class="badge badge-FLAGGED">HIGH</span></td>
                                           </tr>
                                    <%     }
                                       } else { %>
                                           <tr>
                                               <td colspan="5" style="text-align: center; color: var(--text-muted); padding: 1rem;">No low-stock items detected. All levels are above reorder threshold.</td>
                                           </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Carrier Dispatch Retry Queue (Outage Resiliency)</h2>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>TRACKING</th>
                                        <th>CARRIER</th>
                                        <th>STATUS</th>
                                        <th>ATTEMPTS</th>
                                        <th>NEXT RETRY</th>
                                        <th>LAST ERROR</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <% List<DispatchRetryRecord> retryList = (List<DispatchRetryRecord>) request.getAttribute("retryQueue");
                                       if (retryList != null && !retryList.isEmpty()) {
                                           for (DispatchRetryRecord r : retryList) { %>
                                           <tr>
                                               <td><strong><%= r.getTrackingNumber() %></strong></td>
                                               <td><%= r.getCarrierCode() %></td>
                                               <td>
                                                   <% if ("SUCCEEDED".equalsIgnoreCase(r.getRetryStatus())) { %>
                                                       <span class="badge badge-APPROVED">SUCCEEDED</span>
                                                   <% } else if ("FAILED_PERMANENTLY".equalsIgnoreCase(r.getRetryStatus())) { %>
                                                       <span class="badge badge-FLAGGED">FAILED PERM</span>
                                                   <% } else { %>
                                                       <span class="badge badge-PENDING">PENDING</span>
                                                   <% } %>
                                               </td>
                                               <td><%= r.getAttemptCount() %> / <%= r.getMaxAttempts() %></td>
                                               <td><%= r.getNextRetryAt() != null ? r.getNextRetryAt().toString().replace("T", " ").substring(0, 19) : "N/A" %></td>
                                               <td style="font-size: 0.8rem; color: var(--text-muted); max-width: 250px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap;"><%= r.getLastError() %></td>
                                           </tr>
                                    <%     }
                                       } else { %>
                                           <tr>
                                               <td colspan="6" style="text-align: center; color: var(--text-muted); padding: 1rem;">Carrier gateway is healthy. No pending retries.</td>
                                           </tr>
                                    <% } %>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="card" style="margin-top: 1.5rem;">
                        <div class="card-header">
                            <h2 class="card-title">Add Dispatch Retry Record to Table (dispatch_retry_record)</h2>
                        </div>
                        <form action="${pageContext.request.contextPath}/dashboard" method="post">
                            <input type="hidden" name="action" value="addRetryRecord">
                            <input type="hidden" name="view" value="alerts">
                            <div class="form-grid">
                                <div class="form-group">
                                    <label class="form-label">Tracking Number</label>
                                    <input type="text" name="trackingNumber" class="form-control" placeholder="RETRY-TRK-8801" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Carrier Code</label>
                                    <input type="text" name="carrierCode" class="form-control" placeholder="FEDEX_EXPRESS" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Origin Country</label>
                                    <input type="text" name="originCountry" class="form-control" placeholder="JAPAN" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group">
                                    <label class="form-label">Destination Country</label>
                                    <input type="text" name="destinationCountry" class="form-control" placeholder="USA" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                                <div class="form-group" style="grid-column: 1 / -1;">
                                    <label class="form-label">Last Error Message</label>
                                    <input type="text" name="lastError" class="form-control" placeholder="503 Service Unavailable: Carrier Gateway Timeout" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>
                            </div>
                            <div style="margin-top: 1.25rem; display: flex; justify-content: flex-end;">
                                <button type="submit" class="btn btn-primary">Add Retry Record to Database Table &rarr;</button>
                            </div>
                        </form>
                    </div>

                <% } else if ("timers".equalsIgnoreCase(activeView)) { %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">EJB Timers Audit &amp; Controls</h2>
                        </div>
                        <div class="table-responsive">
                            <table class="data-table">
                                <thead>
                                    <tr>
                                        <th>TIMER BEAN NAME</th>
                                        <th>TYPE</th>
                                        <th>PERSISTENT</th>
                                        <th>SCHEDULE / INTERVAL</th>
                                        <th>PURPOSE</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    <tr>
                                        <td><strong>InventoryReplenishTimerBean</strong></td>
                                        <td>Interval Programmatic</td>
                                        <td><span class="badge badge-APPROVED">YES</span></td>
                                        <td>Every 15 minutes (900000 ms)</td>
                                        <td>Tracks and updates all active carrier performance rating indices and flags critical stock levels.</td>
                                    </tr>
                                    <tr>
                                        <td><strong>ShipmentTrackingTimerBean</strong></td>
                                        <td>Calendar Declarative</td>
                                        <td><span class="badge badge-PENDING">NO</span></td>
                                        <td>Every 30 seconds (second="*/30")</td>
                                        <td>Sweeps active shipment logs and automatically transitions overdue deliveries to DELAYED.</td>
                                    </tr>
                                    <tr>
                                        <td><strong>CustomsDeadlineTimer</strong></td>
                                        <td>Data-driven Programmatic</td>
                                        <td><span class="badge badge-APPROVED">YES</span></td>
                                        <td>Dynamic (Per-Shipment SLA Deadline)</td>
                                        <td>Monitors active customs processing milestones and alerts compliance officers if deadline lapses.</td>
                                    </tr>
                                </tbody>
                            </table>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Trigger Manual Auditing Evaluators</h2>
                        </div>
                        <div class="card-body" style="padding: 1.25rem 0.6rem 0.6rem 0.6rem;">
                            <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 1.25rem; line-height: 1.4;">
                                Forces an instant execution of the background persistent timers logic. This runs both vendor performance re-calculations and scans the database stores for low-stock inventory alerts in a single CMT unit of work without waiting for the scheduled execution slot.
                            </p>
                            <form action="${pageContext.request.contextPath}/dashboard" method="post">
                                <input type="hidden" name="action" value="triggerVendorSweep">
                                <input type="hidden" name="view" value="timers">
                                <button type="submit" class="btn btn-secondary">Force Sweep Evaluations Now &rarr;</button>
                            </form>
                        </div>
                    </div>
                <% } else if ("settings".equalsIgnoreCase(activeView)) {
                   com.globaltrade.scm.ejb.entity.User userProfile = (com.globaltrade.scm.ejb.entity.User) request.getAttribute("userProfile");
                   String currentEmail = (userProfile != null && userProfile.getEmail() != null) ? userProfile.getEmail() : "admin@globaltrade.local";
                %>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">User Account & Profile Settings</h2>
                        </div>
                        <div class="card-body" style="padding: 1.25rem 0.6rem 0 0.6rem;">
                            <p style="font-size: 0.9rem; color: var(--text-muted); margin-bottom: 2rem; line-height: 1.4;">
                                Update your email/contact address or change your SCM console access credentials. Password updates will take effect on your next session login.
                            </p>

                            <form action="${pageContext.request.contextPath}/dashboard" method="post" class="form-grid" style="grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));">
                                <input type="hidden" name="action" value="updateSettings">
                                <input type="hidden" name="view" value="settings">

                                <div class="form-group">
                                    <label class="form-label">Username</label>
                                    <input type="text" class="form-control" value="<%= currentUser %>" readonly disabled style="background: rgba(255,255,255,0.03); color: var(--text-muted); cursor: not-allowed; font-weight: 600;">
                                </div>

                                <div class="form-group">
                                    <label class="form-label">Role Classification</label>
                                    <div class="form-control" style="background: rgba(255,255,255,0.03); color: var(--accent-cyan); font-weight: 700; border-color: rgba(6,182,212,0.2);">
                                        <%= currentRole %>
                                    </div>
                                </div>

                                <div class="form-group" style="grid-column: 1 / -1;">
                                    <label class="form-label">Email Address</label>
                                    <input type="email" name="email" class="form-control" value="<%= currentEmail %>" required style="background: var(--bg-card); color: var(--text-normal);">
                                </div>

                                <div class="form-group">
                                    <label class="form-label">New Password</label>
                                    <input type="password" name="password" class="form-control" placeholder="Leave empty to keep unchanged" style="background: var(--bg-card); color: var(--text-normal);">
                                </div>

                                <div class="form-group">
                                    <label class="form-label">Confirm New Password</label>
                                    <input type="password" name="confirmPassword" class="form-control" placeholder="Verification check" style="background: var(--bg-card); color: var(--text-normal);">
                                </div>

                                <div style="grid-column: 1 / -1; margin-top: 1.5rem; display: flex; justify-content: flex-end;">
                                    <button type="submit" class="btn btn-primary">Save Settings &amp; Profile &rarr;</button>
                                </div>
                            </form>
                        </div>
                    </div>

                    <div class="card">
                        <div class="card-header">
                            <h2 class="card-title">Console & System Preferences</h2>
                        </div>
                        <div class="card-body" style="padding: 1.25rem 0.6rem 0.6rem 0.6rem;">
                            <div class="form-grid" style="grid-template-columns: repeat(auto-fit, minmax(280px, 1fr)); gap: 2rem;">
                                <div>
                                    <h3 style="font-size: 0.95rem; color: var(--text-heading); margin-bottom: 0.5rem;">Visual Theme Selection</h3>
                                    <p style="font-size: 0.8rem; color: var(--text-muted); margin-bottom: 1rem;">Toggle SCM Console color schemes. Your choices are immediately saved for this browser container.</p>
                                    <div style="display: flex; gap: 0.75rem;">
                                        <button id="btnThemeDark" class="btn btn-secondary btn-sm" onclick="setThemePreference('dark')">🌌 Deep Space Dark</button>
                                        <button id="btnThemeLight" class="btn btn-secondary btn-sm" onclick="setThemePreference('light')">☀️ Slate light</button>
                                    </div>
                                </div>

                                <div>
                                    <h3 style="font-size: 0.95rem; color: var(--text-heading); margin-bottom: 0.5rem;">Auto-Refresh Metrology</h3>
                                    <p style="font-size: 0.8rem; color: var(--text-muted); margin-bottom: 1rem;">Automatically sweeps operational metrics every 30 seconds for live telemetry tracking.</p>
                                    <div style="display: flex; align-items: center; gap: 0.50rem;">
                                        <input type="checkbox" id="chkAutoRefresh" style="width: 18px; height: 18px; cursor: pointer;">
                                        <label for="chkAutoRefresh" style="font-size: 0.85rem; color: var(--text-secondary); cursor: pointer; font-weight: 500;">Enable Automatic Telemetry Sweeping</label>
                                    </div>
                                </div>
                            </div>
                        </div>
                    </div>
                <% } %>

            </main>
        </div>
    </div>

    <script src="${pageContext.request.contextPath}/static/js/logistics.js"></script>
</body>
</html>
