/**
 * GlobalTrade SCM - Client-side interactive script
 */
document.addEventListener('DOMContentLoaded', () => {
    console.log('GlobalTrade SCM Portal Initialized.');

    initLiveMetricsPolling();
    initDemoLoginSelector();
    initTableSearch();
});

/**
 * Polls the REST API metrics endpoint periodically to update dashboard metrics dynamically.
 */
function initLiveMetricsPolling() {
    const inTransitEl = document.getElementById('metric-in-transit');
    const delayedEl = document.getElementById('metric-delayed');
    const exceptionEl = document.getElementById('metric-exception');
    const overdueEl = document.getElementById('metric-overdue');

    if (!inTransitEl && !delayedEl) return;

    function fetchMetrics() {
        fetch('/globaltrade-scm/api/metrics')
            .then(res => {
                if (res.ok) return res.json();
                throw new Error('API metrics unavailable');
            })
            .then(data => {
                if (inTransitEl && data.inTransitCount !== undefined) inTransitEl.textContent = data.inTransitCount;
                if (delayedEl && data.delayedCount !== undefined) delayedEl.textContent = data.delayedCount;
                if (exceptionEl && data.exceptionCount !== undefined) exceptionEl.textContent = data.exceptionCount;
                if (overdueEl && data.overdueCount !== undefined) overdueEl.textContent = data.overdueCount;
            })
            .catch(err => console.log('Metrics polling update:', err.message));
    }

    // Refresh metrics every 30 seconds
    setInterval(fetchMetrics, 30000);
}

/**
 * Provides quick-click demo credentials filling for testing roles in login.jsp.
 */
function initDemoLoginSelector() {
    const demoBtns = document.querySelectorAll('.demo-role-btn');
    const userField = document.getElementById('username');
    const roleField = document.getElementById('role');
    const passField = document.getElementById('password');

    if (!demoBtns.length || !userField) return;

    demoBtns.forEach(btn => {
        btn.addEventListener('click', (e) => {
            e.preventDefault();
            const role = btn.getAttribute('data-role');
            const user = btn.getAttribute('data-user');

            userField.value = user || role.toLowerCase() + '_user';
            passField.value = 'password123';
            if (roleField) roleField.value = role;

            demoBtns.forEach(b => b.classList.remove('active'));
            btn.classList.add('active');
        });
    });
}

/**
 * Enables instantaneous table filtering for tables with data-search-input attribute.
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
