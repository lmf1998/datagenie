let currentQuery = '';
let currentTables = [];

function showLoginPage() {
    document.getElementById('loginPage').classList.remove('hidden');
    document.getElementById('mainApp').classList.add('hidden');
}

function showMainApp() {
    document.getElementById('loginPage').classList.add('hidden');
    document.getElementById('mainApp').classList.remove('hidden');
}

async function handleLogin() {
    const username = document.getElementById('loginUsername').value.trim();
    const password = document.getElementById('loginPassword').value;
    const errorEl = document.getElementById('loginError');
    const btn = document.getElementById('loginBtn');

    if (!username || !password) {
        errorEl.textContent = '请输入用户名和密码';
        return;
    }

    btn.disabled = true;
    btn.textContent = '登录中...';
    errorEl.textContent = '';

    try {
        const result = await apiLogin(username, password);
        if (result.success) {
            authToken = result.token;
            localStorage.setItem('datagenie_token', authToken);
            document.getElementById('userDisplayName').textContent = result.user.display_name;
            showMainApp();
        } else {
            errorEl.textContent = result.error || '登录失败';
        }
    } catch (e) {
        errorEl.textContent = '网络错误：' + e.message;
    } finally {
        btn.disabled = false;
        btn.textContent = '登 录';
    }
}

async function handleLogout() {
    try { await apiLogout(); } catch (e) {}
    authToken = '';
    localStorage.removeItem('datagenie_token');
    showLoginPage();
    document.getElementById('loginUsername').value = '';
    document.getElementById('loginPassword').value = '';
}

function togglePasswordModal() {
    const modal = document.getElementById('passwordModal');
    modal.classList.toggle('hidden');
    if (!modal.classList.contains('hidden')) {
        document.getElementById('oldPassword').value = '';
        document.getElementById('newPassword').value = '';
        document.getElementById('confirmPassword').value = '';
        document.getElementById('passwordError').textContent = '';
    }
}

async function handleChangePassword() {
    const oldPwd = document.getElementById('oldPassword').value;
    const newPwd = document.getElementById('newPassword').value;
    const confirmPwd = document.getElementById('confirmPassword').value;
    const errorEl = document.getElementById('passwordError');

    if (!oldPwd || !newPwd || !confirmPwd) {
        errorEl.textContent = '请填写所有字段';
        return;
    }
    if (newPwd !== confirmPwd) {
        errorEl.textContent = '两次输入的新密码不一致';
        return;
    }
    if (newPwd.length < 6) {
        errorEl.textContent = '新密码至少6位';
        return;
    }

    try {
        const result = await apiChangePassword(oldPwd, newPwd);
        if (result.success) {
            alert('密码修改成功，请重新登录');
            togglePasswordModal();
            handleLogout();
        } else {
            errorEl.textContent = result.error || '修改失败';
        }
    } catch (e) {
        errorEl.textContent = '网络错误：' + e.message;
    }
}

function fillQuery(text) {
    document.getElementById('queryInput').value = text;
    document.getElementById('queryInput').focus();
}

function toggleCorrection(btn) {
    btn.classList.toggle('selected');
}

async function submitQuery() {
    const input = document.getElementById('queryInput');
    const query = input.value.trim();
    if (!query) return;

    const btn = document.getElementById('queryBtn');
    const btnText = document.getElementById('btnText');
    const btnLoading = document.getElementById('btnLoading');

    btn.disabled = true;
    btnText.classList.add('hidden');
    btnLoading.classList.remove('hidden');

    document.getElementById('intentSection').classList.add('hidden');
    document.getElementById('sqlSection').classList.add('hidden');
    document.getElementById('resultSection').classList.add('hidden');
    document.getElementById('correctionSection').classList.add('hidden');

    try {
        const result = await apiQuery(query);
        currentQuery = query;
        currentTables = result.intent ? result.intent.tables || [] : [];

        if (result.success) {
            document.getElementById('resultSection').classList.remove('hidden');
            renderComponents(result.components);

            if (result.intent) {
                renderIntent(result.intent);
            }

            if (result.sqls && result.sqls.length > 0) {
                renderSQLs(result.sqls);
            }

            if (result.intent && result.intent.entity && result.intent.entity.type === 'corporation') {
                renderCorrection(currentTables);
            }
        } else {
            document.getElementById('resultSection').classList.remove('hidden');
            renderComponents([{
                type: 'alert',
                alert_type: 'error',
                message: result.error || '查询失败，请重试'
            }]);
        }
    } catch (e) {
        document.getElementById('resultSection').classList.remove('hidden');
        renderComponents([{
            type: 'alert',
            alert_type: 'error',
            message: '网络错误：' + e.message
        }]);
    } finally {
        btn.disabled = false;
        btnText.classList.remove('hidden');
        btnLoading.classList.add('hidden');
    }
}

async function submitCorrection() {
    const selected = document.querySelectorAll('.correction-opt.selected');
    const addTables = [];
    const removeTables = [];

    const allTableKeys = ['t_corp_deposit', 't_corp_loan', 't_corp_payroll', 't_corp_settle', 't_corp_product'];

    selected.forEach(btn => {
        const table = btn.getAttribute('data-table');
        if (!currentTables.includes(table)) {
            addTables.push(table);
        }
    });

    allTableKeys.forEach(t => {
        const btn = document.querySelector(`.correction-opt[data-table="${t}"]`);
        if (currentTables.includes(t) && btn && !btn.classList.contains('selected')) {
            removeTables.push(t);
        }
    });

    if (addTables.length === 0 && removeTables.length === 0) {
        alert('请选择需要增加或移除的数据维度');
        return;
    }

    try {
        await apiCorrection(currentQuery, currentTables, { add: addTables, remove: removeTables });
        alert('修正已提交，系统会越来越准！');

        if (addTables.length > 0) {
            currentQuery = '';
            document.getElementById('queryInput').value = '';
            document.getElementById('correctionSection').classList.add('hidden');
        }
    } catch (e) {
        alert('提交失败：' + e.message);
    }
}

async function checkAuthOnLoad() {
    if (authToken) {
        try {
            const result = await apiCheckLogin();
            if (result.success) {
                document.getElementById('userDisplayName').textContent = result.user.display_name;
                showMainApp();
                return;
            }
        } catch (e) {}
    }
    showLoginPage();
}

document.getElementById('queryInput').addEventListener('keydown', function(e) {
    if (e.key === 'Enter') { submitQuery(); }
});

document.getElementById('loginPassword').addEventListener('keydown', function(e) {
    if (e.key === 'Enter') { handleLogin(); }
});

document.getElementById('loginUsername').addEventListener('keydown', function(e) {
    if (e.key === 'Enter') { document.getElementById('loginPassword').focus(); }
});

checkAuthOnLoad();
