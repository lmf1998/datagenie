import json
import os
import sys
import hashlib
import secrets
from datetime import datetime, timedelta

sys.path.insert(0, os.path.dirname(__file__))

from flask import Flask, request, jsonify, send_from_directory, session, make_response
from flask_cors import CORS

from modules.intent_parser import IntentParser
from modules.sql_generator import SQLGenerator
from modules.data_assembler import DataAssembler
from services.data_service import DataService

app = Flask(__name__, static_folder=None)
app.secret_key = secrets.token_hex(32)
app.config['SESSION_COOKIE_HTTPONLY'] = True
app.config['SESSION_COOKIE_SAMESITE'] = 'Lax'
app.config['PERMANENT_SESSION_LIFETIME'] = timedelta(hours=8)

CORS(app, supports_credentials=True)

DATA_DIR = os.path.join(os.path.dirname(__file__), 'data')
FRONTEND_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'frontend')

USERS_FILE = os.path.join(DATA_DIR, 'users.json')

data_service = DataService()
intent_parser = IntentParser()
sql_generator = SQLGenerator(data_service)
data_assembler = DataAssembler()


def _load_users():
    if os.path.exists(USERS_FILE):
        with open(USERS_FILE, 'r', encoding='utf-8') as f:
            return json.load(f)
    default_users = [
        {
            'username': 'admin',
            'password_hash': hashlib.sha256('admin123'.encode()).hexdigest(),
            'role': 'admin',
            'display_name': '管理员'
        }
    ]
    os.makedirs(os.path.dirname(USERS_FILE), exist_ok=True)
    with open(USERS_FILE, 'w', encoding='utf-8') as f:
        json.dump(default_users, f, ensure_ascii=False, indent=2)
    return default_users


def _check_auth():
    if 'user' in session:
        return True
    auth_header = request.headers.get('Authorization', '')
    if auth_header.startswith('Bearer '):
        token = auth_header[7:]
        users = _load_users()
        for u in users:
            if hashlib.sha256((u['username'] + u['password_hash']).encode()).hexdigest() == token:
                session['user'] = {'username': u['username'], 'role': u['role'], 'display_name': u['display_name']}
                return True
    return False


def _login_required(f):
    from functools import wraps
    @wraps(f)
    def decorated(*args, **kwargs):
        if not _check_auth():
            return jsonify({'success': False, 'error': '请先登录', 'code': 'UNAUTHORIZED'}), 401
        return f(*args, **kwargs)
    return decorated


@app.route('/')
def index():
    return send_from_directory(FRONTEND_DIR, 'index.html')


@app.route('/<path:path>')
def static_files(path):
    return send_from_directory(FRONTEND_DIR, path)


@app.route('/api/login', methods=['POST'])
def login():
    body = request.get_json(silent=True) or {}
    username = body.get('username', '').strip()
    password = body.get('password', '')

    if not username or not password:
        return jsonify({'success': False, 'error': '用户名和密码不能为空'})

    users = _load_users()
    password_hash = hashlib.sha256(password.encode()).hexdigest()

    for u in users:
        if u['username'] == username and u['password_hash'] == password_hash:
            session.permanent = True
            session['user'] = {
                'username': u['username'],
                'role': u['role'],
                'display_name': u['display_name']
            }
            token = hashlib.sha256((u['username'] + u['password_hash']).encode()).hexdigest()
            return jsonify({
                'success': True,
                'user': {'username': u['username'], 'role': u['role'], 'display_name': u['display_name']},
                'token': token
            })

    return jsonify({'success': False, 'error': '用户名或密码错误'})


@app.route('/api/logout', methods=['POST'])
def logout():
    session.clear()
    return jsonify({'success': True})


@app.route('/api/me', methods=['GET'])
def check_login():
    if _check_auth():
        return jsonify({'success': True, 'user': session.get('user')})
    return jsonify({'success': False, 'error': '未登录'}), 401


@app.route('/api/change_password', methods=['POST'])
@_login_required
def change_password():
    body = request.get_json(silent=True) or {}
    old_password = body.get('old_password', '')
    new_password = body.get('new_password', '')

    if not old_password or not new_password:
        return jsonify({'success': False, 'error': '密码不能为空'})
    if len(new_password) < 6:
        return jsonify({'success': False, 'error': '新密码至少6位'})

    users = _load_users()
    current_user = session.get('user', {}).get('username')
    old_hash = hashlib.sha256(old_password.encode()).hexdigest()
    new_hash = hashlib.sha256(new_password.encode()).hexdigest()

    for u in users:
        if u['username'] == current_user:
            if u['password_hash'] != old_hash:
                return jsonify({'success': False, 'error': '原密码错误'})
            u['password_hash'] = new_hash
            with open(USERS_FILE, 'w', encoding='utf-8') as f:
                json.dump(users, f, ensure_ascii=False, indent=2)
            return jsonify({'success': True})

    return jsonify({'success': False, 'error': '用户不存在'})


@app.route('/api/query', methods=['POST'])
@_login_required
def handle_query():
    body = request.get_json(silent=True) or {}
    query = body.get('query', '').strip()

    if not query:
        return jsonify({'success': False, 'error': '查询内容不能为空', 'components': []})

    try:
        intent = intent_parser.parse(query)

        sqls = sql_generator.generate_sql(intent)

        query_results = []
        for sql_info in sqls:
            result = sql_generator.execute_sql(sql_info)
            if result['success']:
                query_results.append(result)

        page_data = data_assembler.assemble(intent, query_results)

        return jsonify({
            'success': True,
            'intent': {
                'entity': intent.get('entity'),
                'matched_metrics': intent.get('matched_metrics', []),
                'tables': intent.get('tables', []),
                'output_format': intent.get('output_format')
            },
            'sqls': [{'table': s['table'], 'sql': s['sql'], 'valid': s['valid']} for s in sqls],
            'components': page_data.get('components', []),
            'query': query,
            'timestamp': page_data.get('timestamp')
        })

    except Exception as e:
        return jsonify({
            'success': False,
            'error': str(e),
            'components': [{'type': 'alert', 'alert_type': 'error', 'message': f'查询处理异常: {str(e)}'}]
        })


@app.route('/api/correction', methods=['POST'])
@_login_required
def handle_correction():
    body = request.get_json(silent=True) or {}
    user_query = body.get('query', '')
    ai_selected = body.get('ai_selected', [])
    user_correction = body.get('correction', {})

    if not user_query:
        return jsonify({'success': False, 'error': '查询内容不能为空'})

    sample = data_assembler.record_correction(user_query, ai_selected, user_correction)
    return jsonify({'success': True, 'sample': sample})


@app.route('/api/schema', methods=['GET'])
@_login_required
def get_schema():
    schema_path = os.path.join(DATA_DIR, 'schema.json')
    with open(schema_path, 'r', encoding='utf-8') as f:
        return jsonify(json.load(f))


@app.route('/api/metrics', methods=['GET'])
@_login_required
def get_metrics():
    metrics_path = os.path.join(DATA_DIR, 'metrics_catalog.json')
    with open(metrics_path, 'r', encoding='utf-8') as f:
        return jsonify(json.load(f))


@app.route('/api/test_cases', methods=['GET'])
@_login_required
def get_test_cases():
    cases = [
        {"query": "小天鹅这个企业在行内合作情况怎么样？", "expected_entity": "小天鹅", "expected_metric": "corp_cooperation_overview"},
        {"query": "小天鹅的存款情况", "expected_entity": "小天鹅", "expected_metric": "corp_deposit_detail"},
        {"query": "海尔的贷款余额是多少", "expected_entity": "海尔", "expected_metric": "corp_loan_detail"},
        {"query": "苏宁的代发情况", "expected_entity": "苏宁", "expected_metric": "corp_payroll_detail"},
        {"query": "中车浦镇的结算数据", "expected_entity": "中车浦镇", "expected_metric": "corp_settle_detail"},
        {"query": "南京新街口支行的经营情况", "expected_entity": "南京新街口支行", "expected_metric": "branch_kpi_overview"},
        {"query": "小天鹅的授信使用率", "expected_entity": "小天鹅", "expected_metric": "corp_loan_detail"},
        {"query": "海尔在我们行的合作全貌", "expected_entity": "海尔", "expected_metric": "corp_cooperation_overview"},
        {"query": "苏宁的产品持有情况", "expected_entity": "苏宁", "expected_metric": "corp_cooperation_overview"},
        {"query": "南京鼓楼支行业绩", "expected_entity": "南京鼓楼支行", "expected_metric": "branch_kpi_overview"},
    ]
    return jsonify({'test_cases': cases, 'total': len(cases)})


@app.route('/api/health', methods=['GET'])
def health_check():
    return jsonify({'status': 'ok', 'service': '问数精灵', 'version': '1.0.0'})


if __name__ == '__main__':
    _load_users()
    print("=" * 60)
    print("  问数精灵 - 智能问数Agent")
    print("  启动中...")
    print("  默认账号: admin / admin123")
    print("=" * 60)
    app.run(host='0.0.0.0', port=5000, debug=True)
