function renderComponents(components) {
    const container = document.getElementById('resultContainer');
    container.innerHTML = '';

    if (!components || components.length === 0) {
        container.innerHTML = '<div class="component-alert info">暂无数据</div>';
        return;
    }

    let html = '';

    const headers = components.filter(c => c.type === 'header');
    const alerts = components.filter(c => c.type === 'alert');
    const statCards = components.filter(c => c.type === 'stat_card');
    const progressBars = components.filter(c => c.type === 'progress_bar');
    const tables = components.filter(c => c.type === 'table');
    const tags = components.filter(c => c.type === 'tag');

    headers.forEach(h => {
        html += `<div class="component-header fade-in">
            <h2>${escapeHtml(h.title)}</h2>
            <p>${escapeHtml(h.subtitle || '')}</p>
        </div>`;
    });

    alerts.forEach(a => {
        html += `<div class="component-alert ${a.alert_type || 'info'} fade-in">${escapeHtml(a.message)}</div>`;
    });

    if (statCards.length > 0) {
        html += '<div class="stat-cards-grid">';
        statCards.forEach(card => {
            html += `<div class="stat-card fade-in">
                <div class="sc-label">${escapeHtml(card.label)}</div>
                <div class="sc-value">${escapeHtml(String(card.value))}</div>
                ${card.unit ? `<div class="sc-unit">${escapeHtml(card.unit)}</div>` : ''}
            </div>`;
        });
        html += '</div>';
    }

    if (progressBars.length > 0) {
        html += '<div class="progress-section">';
        progressBars.forEach(bar => {
            const pct = Math.min(Math.max(bar.percent || 0, 0), 100);
            html += `<div class="progress-item fade-in">
                <div class="pi-header">
                    <span class="pi-label">${escapeHtml(bar.label)}</span>
                    <span class="pi-value">${escapeHtml(bar.display || pct + '%')}</span>
                </div>
                <div class="progress-track">
                    <div class="progress-fill" style="width: ${pct}%"></div>
                </div>
            </div>`;
        });
        html += '</div>';
    }

    tables.forEach(tbl => {
        const cols = tbl.columns || {};
        const colKeys = Object.keys(cols);
        const data = tbl.data || [];
        html += `<div class="component-table fade-in">
            <h3>${escapeHtml(tbl.title || '明细数据')}</h3>
            <table>
                <thead><tr>${colKeys.map(k => `<th>${escapeHtml(cols[k])}</th>`).join('')}</tr></thead>
                <tbody>${data.map(row =>
                    `<tr>${colKeys.map(k => `<td>${escapeHtml(String(row[k] != null ? row[k] : ''))}</td>`).join('')}</tr>`
                ).join('')}</tbody>
            </table>
        </div>`;
    });

    tags.forEach(tag => {
        html += `<div class="component-tag fade-in">${escapeHtml(tag.label)}：${escapeHtml(tag.value)}</div>`;
    });

    container.innerHTML = html;

    setTimeout(() => {
        container.querySelectorAll('.progress-fill').forEach(el => {
            const w = el.style.width;
            el.style.width = '0%';
            requestAnimationFrame(() => { el.style.width = w; });
        });
    }, 50);
}

function renderIntent(intent) {
    const section = document.getElementById('intentSection');
    const info = document.getElementById('intentInfo');
    section.classList.remove('hidden');

    let html = '';
    const entity = intent.entity;
    if (entity) {
        html += `<div class="intent-card fade-in">
            <div class="ic-label">识别主体</div>
            <div class="ic-value entity">${escapeHtml(entity.name || '')}</div>
        </div>`;
        html += `<div class="intent-card fade-in">
            <div class="ic-label">主体类型</div>
            <div class="ic-value">${entity.type === 'corporation' ? '企业' : '支行'}</div>
        </div>`;
    }

    if (intent.matched_metrics && intent.matched_metrics.length > 0) {
        html += `<div class="intent-card fade-in">
            <div class="ic-label">匹配指标</div>
            <div class="ic-value metric">${escapeHtml(intent.matched_metrics[0])}</div>
        </div>`;
    }

    if (intent.tables && intent.tables.length > 0) {
        html += `<div class="intent-card fade-in">
            <div class="ic-label">查询表</div>
            <div class="ic-value tables">${intent.tables.map(t => escapeHtml(t)).join(', ')}</div>
        </div>`;
    }

    info.innerHTML = html;
}

function renderSQLs(sqls) {
    const section = document.getElementById('sqlSection');
    const info = document.getElementById('sqlInfo');
    section.classList.remove('hidden');

    let html = '';
    sqls.forEach(s => {
        html += `<div class="sql-card fade-in">
            <div class="sc-header">
                <span class="sc-table">${escapeHtml(s.table)}</span>
                <span class="sc-status ${s.valid ? 'valid' : 'invalid'}">${s.valid ? '校验通过' : '校验失败'}</span>
            </div>
            <div class="sc-sql">${escapeHtml(s.sql)}</div>
        </div>`;
    });

    info.innerHTML = html;
}

function renderCorrection(tables) {
    const section = document.getElementById('correctionSection');
    const options = document.getElementById('correctionOptions');
    section.classList.remove('hidden');

    const allTables = [
        { key: 't_corp_deposit', label: '存款数据' },
        { key: 't_corp_loan', label: '贷款数据' },
        { key: 't_corp_payroll', label: '代发数据' },
        { key: 't_corp_settle', label: '结算数据' },
        { key: 't_corp_product', label: '产品持有' }
    ];

    let html = '';
    allTables.forEach(t => {
        const included = tables.includes(t.key);
        html += `<button class="correction-opt ${included ? 'selected' : ''}" data-table="${t.key}" onclick="toggleCorrection(this)">${t.label}</button>`;
    });

    options.innerHTML = html;
}

function escapeHtml(str) {
    const div = document.createElement('div');
    div.textContent = str;
    return div.innerHTML;
}
