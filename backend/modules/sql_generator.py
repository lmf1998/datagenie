import re
import sys
import os
sys.path.insert(0, os.path.dirname(os.path.dirname(__file__)))
from services.data_service import DataService


class SQLGenerator:
    ALLOWED_KEYWORDS = ['SELECT', 'FROM', 'WHERE', 'AND', 'OR', 'LIKE', 'IN', 'ORDER', 'BY',
                        'DESC', 'ASC', 'LIMIT', 'AS', 'IS', 'NOT', 'NULL', 'BETWEEN', 'TOP']
    DANGEROUS_KEYWORDS = ['INSERT', 'UPDATE', 'DELETE', 'DROP', 'CREATE', 'ALTER', 'TRUNCATE',
                          'EXEC', 'EXECUTE', 'UNION', 'INTO', 'LOAD', 'GRANT', 'REVOKE']

    def __init__(self, data_service=None):
        self.data_service = data_service or DataService()

    def validate_sql(self, sql):
        sql_upper = sql.upper().strip()
        for kw in self.DANGEROUS_KEYWORDS:
            if re.search(r'\b' + kw + r'\b', sql_upper):
                return False, f"危险SQL关键字: {kw}"
        if not sql_upper.startswith('SELECT'):
            return False, "只允许SELECT查询"
        return True, "SQL校验通过"

    def generate_sql(self, intent):
        entity = intent.get('entity')
        tables = intent.get('tables', [])
        fields = intent.get('fields', {})
        time_range = intent.get('time_range', 'latest')

        sqls = []
        for table_name in tables:
            table_fields = fields.get(table_name, [])
            if not table_fields:
                continue

            select_fields = ', '.join(table_fields)
            sql = f"SELECT {select_fields} FROM {table_name}"
            conditions = []

            if entity and entity.get('type') == 'corporation':
                conditions.append(f"corp_id = {entity['id']}")
            elif entity and entity.get('type') == 'branch':
                conditions.append(f"branch_id = {entity['id']}")

            if conditions:
                sql += " WHERE " + " AND ".join(conditions)

            multi_row_tables = {'t_corp_product'}
            if time_range == 'latest' and table_name not in multi_row_tables:
                sql += " ORDER BY report_date DESC LIMIT 1"

            is_valid, msg = self.validate_sql(sql)
            if is_valid:
                sqls.append({'table': table_name, 'sql': sql, 'valid': True})
            else:
                sqls.append({'table': table_name, 'sql': sql, 'valid': False, 'error': msg})

        return sqls

    def execute_sql(self, sql_info):
        if not sql_info.get('valid', False):
            return {'success': False, 'error': sql_info.get('error', 'SQL校验未通过'), 'data': None}

        table_name = sql_info['table']
        sql = sql_info['sql']

        is_valid, msg = self.validate_sql(sql)
        if not is_valid:
            return {'success': False, 'error': msg, 'data': None}

        data = self.data_service.query_mock(table_name, sql)
        return {'success': True, 'data': data, 'table': table_name}
