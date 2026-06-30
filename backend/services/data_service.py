import json
import os
import re

DATA_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'data')


class DataService:
    def __init__(self):
        self._load_data()

    def _load_data(self):
        self.mock_data = self._load_json('mock_data.json')
        self.schema = self._load_json('schema.json')

    def _load_json(self, filename):
        filepath = os.path.join(DATA_DIR, filename)
        with open(filepath, 'r', encoding='utf-8') as f:
            return json.load(f)

    def _parse_sql_conditions(self, sql):
        conditions = {}
        where_match = re.search(r'WHERE\s+(.+?)(?:\s+ORDER|\s+LIMIT|$)', sql, re.IGNORECASE)
        if where_match:
            where_clause = where_match.group(1).strip()
            parts = re.split(r'\s+AND\s+', where_clause, flags=re.IGNORECASE)
            for part in parts:
                eq_match = re.match(r'(\w+)\s*=\s*(\d+|\'[^\']*\')', part.strip())
                if eq_match:
                    field = eq_match.group(1)
                    value = eq_match.group(2)
                    if value.isdigit():
                        value = int(value)
                    elif value.startswith("'") and value.endswith("'"):
                        value = value[1:-1]
                    conditions[field] = value
        return conditions

    def _parse_sql_fields(self, sql):
        select_match = re.match(r'SELECT\s+(.+?)\s+FROM', sql, re.IGNORECASE)
        if select_match:
            fields_str = select_match.group(1).strip()
            return [f.strip() for f in fields_str.split(',')]
        return []

    def _parse_limit(self, sql):
        limit_match = re.search(r'LIMIT\s+(\d+)', sql, re.IGNORECASE)
        if limit_match:
            return int(limit_match.group(1))
        return None

    def query_mock(self, table_name, sql):
        if table_name not in self.mock_data:
            return []

        rows = self.mock_data[table_name]
        conditions = self._parse_sql_conditions(sql)
        fields = self._parse_sql_fields(sql)
        limit = self._parse_limit(sql)

        for field, value in conditions.items():
            rows = [r for r in rows if str(r.get(field, '')) == str(value)]

        if fields and fields[0] != '*':
            result = []
            for row in rows:
                filtered = {}
                for f in fields:
                    if f in row:
                        filtered[f] = row[f]
                result.append(filtered)
            rows = result

        if limit:
            rows = rows[:limit]

        return rows

    def get_corporation(self, corp_id=None, corp_name=None):
        corps = self.mock_data.get('corporations', [])
        if corp_id:
            for c in corps:
                if c['corp_id'] == corp_id:
                    return c
        if corp_name:
            for c in corps:
                if corp_name in c['corp_name'] or corp_name in c.get('corp_short_name', ''):
                    return c
        return None

    def get_branch(self, branch_id=None, branch_name=None):
        branches = self.mock_data.get('branches', [])
        if branch_id:
            for b in branches:
                if b['branch_id'] == branch_id:
                    return b
        if branch_name:
            for b in branches:
                if branch_name in b['branch_name']:
                    return b
        return None
