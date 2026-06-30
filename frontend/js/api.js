const API_BASE = '';
let authToken = localStorage.getItem('datagenie_token') || '';

function getAuthHeaders() {
    const headers = { 'Content-Type': 'application/json' };
    if (authToken) {
        headers['Authorization'] = 'Bearer ' + authToken;
    }
    return headers;
}

async function apiLogin(username, password) {
    const response = await fetch(`${API_BASE}/api/login`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
        credentials: 'same-origin'
    });
    return response.json();
}

async function apiLogout() {
    const response = await fetch(`${API_BASE}/api/logout`, {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'same-origin'
    });
    return response.json();
}

async function apiCheckLogin() {
    const response = await fetch(`${API_BASE}/api/me`, {
        headers: getAuthHeaders(),
        credentials: 'same-origin'
    });
    return response.json();
}

async function apiChangePassword(oldPassword, newPassword) {
    const response = await fetch(`${API_BASE}/api/change_password`, {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'same-origin',
        body: JSON.stringify({ old_password: oldPassword, new_password: newPassword })
    });
    return response.json();
}

async function apiQuery(query) {
    const response = await fetch(`${API_BASE}/api/query`, {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'same-origin',
        body: JSON.stringify({ query: query })
    });
    if (response.status === 401) { handleUnauthorized(); return { success: false, error: '请先登录' }; }
    return response.json();
}

async function apiCorrection(query, aiSelected, correction) {
    const response = await fetch(`${API_BASE}/api/correction`, {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'same-origin',
        body: JSON.stringify({ query: query, ai_selected: aiSelected, correction: correction })
    });
    if (response.status === 401) { handleUnauthorized(); return { success: false, error: '请先登录' }; }
    return response.json();
}

async function apiGetSchema() {
    const response = await fetch(`${API_BASE}/api/schema`, { headers: getAuthHeaders(), credentials: 'same-origin' });
    if (response.status === 401) { handleUnauthorized(); return {}; }
    return response.json();
}

async function apiGetMetrics() {
    const response = await fetch(`${API_BASE}/api/metrics`, { headers: getAuthHeaders(), credentials: 'same-origin' });
    if (response.status === 401) { handleUnauthorized(); return {}; }
    return response.json();
}

async function apiGetTestCases() {
    const response = await fetch(`${API_BASE}/api/test_cases`, { headers: getAuthHeaders(), credentials: 'same-origin' });
    if (response.status === 401) { handleUnauthorized(); return {}; }
    return response.json();
}

function handleUnauthorized() {
    authToken = '';
    localStorage.removeItem('datagenie_token');
    showLoginPage();
}
