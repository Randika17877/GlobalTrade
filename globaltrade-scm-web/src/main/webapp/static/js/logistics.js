/**
 * GlobalTrade SCM - Client-Side Interactive Script & Theme Engine
 */
document.addEventListener('DOMContentLoaded', () => {
    console.log('GlobalTrade SCM Enterprise Interface Initialized.');

    initThemeEngine();
    initSidebarToggle();
    initLiveMetricsPolling();
    initDemoLoginSelector();
    initTableSearch();
    initRefreshButton();
    initSettingsView();
});

/**
 * Initializes Theme Switcher (Dark Mode / Light Slate Mode matching screenshots).
 */
function initThemeEngine() {
    const savedTheme = localStorage.getItem('gt_theme') || 'dark';
    document.documentElement.setAttribute('data-theme', savedTheme);

    const themeToggleBtn = document.getElementById('themeToggleBtn');
    if (!themeToggleBtn) return;

    updateThemeButtonText(themeToggleBtn, savedTheme);

    themeToggleBtn.addEventListener('click', () => {
        const currentTheme = document.documentElement.getAttribute('data-theme');
        const nextTheme = currentTheme === 'light' ? 'dark' : 'light';

        document.documentElement.setAttribute('data-theme', nextTheme);
        localStorage.setItem('gt_theme', nextTheme);
        updateThemeButtonText(themeToggleBtn, nextTheme);
    });
}

function updateThemeButtonText(btn, theme) {
    if (theme === 'light') {
        btn.innerHTML = '🌙 Dark Mode';
    } else {
        btn.innerHTML = '☀️ Light Mode';
    }
}

/**
 * Mobile sidebar drawer toggle.
 */
function initSidebarToggle() {
    const toggleBtn = document.getElementById('sidebarToggleBtn');
    const sidebar = document.querySelector('.sidebar');

    if (toggleBtn && sidebar) {
        toggleBtn.addEventListener('click', () => {
            sidebar.classList.toggle('open');
        });
    }
}

/**
 * Refresh button listener for instant manual data fetch.
 */
function initRefreshButton() {
    const refreshBtn = document.getElementById('btnRefreshMetrics');
    if (refreshBtn) {
        refreshBtn.addEventListener('click', (e) => {
            e.preventDefault();
            refreshBtn.classList.add('loading');
            refreshBtn.textContent = 'Refreshing...';

            fetchLiveMetrics().finally(() => {
                setTimeout(() => {
                    refreshBtn.classList.remove('loading');
                    refreshBtn.textContent = 'Refresh';
                }, 500);
            });
        });
    }
}

/**
 * Polls REST API metrics endpoint periodically to update dashboard numbers dynamically.
 */
function fetchLiveMetrics() {
    const inTransitEl = document.getElementById('metric-in-transit');
    const delayedEl = document.getElementById('metric-delayed');
    const exceptionEl = document.getElementById('metric-exception');
    const overdueEl = document.getElementById('metric-overdue');
    const totalShipmentsEl = document.getElementById('metric-total-shipments');
    const activeVendorsEl = document.getElementById('metric-active-vendors');

    return fetch('/globaltrade-scm/api/metrics')
        .then(res => {
            if (res.ok) return res.json();
            throw new Error('API metrics endpoint unavailable');
        })
        .then(data => {
            if (inTransitEl && data.inTransitCount !== undefined) inTransitEl.textContent = data.inTransitCount;
            if (delayedEl && data.delayedCount !== undefined) delayedEl.textContent = data.delayedCount;
            if (exceptionEl && data.exceptionCount !== undefined) exceptionEl.textContent = data.exceptionCount;
            if (overdueEl && data.overdueCount !== undefined) overdueEl.textContent = data.overdueCount;

            // Derive totals if elements exist
            if (totalShipmentsEl && data.inTransitCount !== undefined) {
                totalShipmentsEl.textContent = (data.inTransitCount + (data.delayedCount || 0) + 6);
            }
            if (activeVendorsEl) {
                activeVendorsEl.textContent = '5';
            }
        })
        .catch(err => console.log('Metrics update:', err.message));
}

let liveMetricsInterval = null;

function setupPolling(enabled) {
    if (liveMetricsInterval) {
        clearInterval(liveMetricsInterval);
        liveMetricsInterval = null;
    }
    if (enabled) {
        liveMetricsInterval = setInterval(fetchLiveMetrics, 30000);
    }
}

function initLiveMetricsPolling() {
    fetchLiveMetrics();
    const autoRefresh = localStorage.getItem('gt_auto_refresh') !== 'false';
    setupPolling(autoRefresh);
}

/**
 * Demo login role buttons picker in login.jsp.
 */
function initDemoLoginSelector() {
    const demoBtns = document.querySelectorAll('.demo-role-btn');
    const userField = document.getElementById('username');
    const roleField = document.getElementById('role');
    const passField = document.getElementById('password');

    if (!userField || !passField) return;

    const roleUserMap = {
        'SYSTEM_ADMIN': 'admin1',
        'LOGISTICS_COORDINATOR': 'coordinator',
        'CUSTOMS_AGENT': 'customs_officer',
        'WAREHOUSE_MANAGER': 'warehouse_mgr',
        'VENDOR_REPRESENTATIVE': 'Acme_Freight'
    };

    function applyRoleSelection(role, user) {
        const targetUser = user || roleUserMap[role] || 'admin1';
        if (userField) userField.value = targetUser;
        if (passField) passField.value = 'password123';
        if (roleField) roleField.value = role;

        if (demoBtns.length) {
            demoBtns.forEach(b => {
                if (b.getAttribute('data-role') === role) {
                    b.classList.add('active');
                } else {
                    b.classList.remove('active');
                }
            });
        }
    }

    if (demoBtns.length) {
        demoBtns.forEach(btn => {
            btn.addEventListener('click', (e) => {
                e.preventDefault();
                const role = btn.getAttribute('data-role');
                const user = btn.getAttribute('data-user');
                applyRoleSelection(role, user);
            });
        });
    }

    if (roleField) {
        roleField.addEventListener('change', () => {
            const selectedRole = roleField.value;
            applyRoleSelection(selectedRole, roleUserMap[selectedRole]);
        });
    }
}

/**
 * Table Search / Filter.
 */
function initTableSearch() {
    const searchInput = document.getElementById('tableSearchInput');
    const table = document.getElementById('dataTable');

    if (!searchInput || !table) return;

    searchInput.addEventListener('keyup', () => {
        const term = searchInput.value.toLowerCase();
        const rows = table.querySelectorAll('tbody tr');

        rows.forEach(row => {
            const text = row.textContent.toLowerCase();
            row.style.display = text.includes(term) ? '' : 'none';
        });
    });
}

function initSettingsView() {
    const chkAutoRefresh = document.getElementById('chkAutoRefresh');
    if (chkAutoRefresh) {
        const autoRefresh = localStorage.getItem('gt_auto_refresh') !== 'false';
        chkAutoRefresh.checked = autoRefresh;
        chkAutoRefresh.addEventListener('change', () => {
            const enabled = chkAutoRefresh.checked;
            localStorage.setItem('gt_auto_refresh', enabled);
            setupPolling(enabled);
        });
    }
}

function setThemePreference(theme) {
    document.documentElement.setAttribute('data-theme', theme);
    localStorage.setItem('gt_theme', theme);
    const themeToggleBtn = document.getElementById('themeToggleBtn');
    if (themeToggleBtn) {
        updateThemeButtonText(themeToggleBtn, theme);
    }
}
