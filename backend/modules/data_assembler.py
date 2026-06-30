import os
import json
from datetime import datetime

FEWSHOT_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'data', 'fewshot_samples')


class DataAssembler:
    COMPONENT_TYPES = [
        'header', 'stat_card', 'table', 'progress_bar', 'tag',
        'chart_bar', 'chart_line', 'chart_pie', 'alert', 'list',
        'card', 'divider', 'text'
    ]

    FORMAT_MAP = {
        'currency': lambda v: f"{v:,.2f}" if isinstance(v, (int, float)) else str(v),
        'number': lambda v: f"{v:,}" if isinstance(v, (int, float)) else str(v),
        'percent': lambda v: f"{v:.2f}%" if isinstance(v, (int, float)) else str(v),
        'rate': lambda v: f"{v * 100:.2f}%" if isinstance(v, (int, float)) and v < 1 else f"{v:.2f}%",
        'date': lambda v: str(v),
        'text': lambda v: str(v),
    }

    TREND_MAP = {'up': '↑ 上升', 'down': '↓ 下降', 'flat': '→ 持平'}
    STATUS_MAP = {'active': '使用中', 'inactive': '未使用', 'pending': '申请中'}

    def __init__(self):
        self.fewshot_dir = FEWSHOT_DIR
        os.makedirs(self.fewshot_dir, exist_ok=True)

    def _format_value(self, value, fmt):
        formatter = self.FORMAT_MAP.get(fmt, self.FORMAT_MAP['text'])
        return formatter(value)

    def _build_header(self, mapping, entity, intent):
        title = mapping.get('title', '查询结果')
        subtitle = mapping.get('subtitle', '')
        if entity:
            subtitle = subtitle.replace('{corp_name}', entity.get('name', ''))
            subtitle = subtitle.replace('{branch_name}', entity.get('name', ''))
        return {'type': 'header', 'title': title, 'subtitle': subtitle}

    def _build_stat_cards(self, card_configs, query_results):
        cards = []
        for config in card_configs:
            label = config.get('label', '')
            field = config.get('field', '')
            value_field = config.get('value_field', field)
            total_field = config.get('total_field')
            fmt = config.get('format', 'text')
            unit = config.get('unit', '')

            value = None
            for table_data in query_results:
                for row in table_data.get('data', []):
                    if value_field in row:
                        value = row[value_field]
                        break
                if value is not None:
                    break

            if value is not None:
                formatted = self._format_value(value, fmt)
                cards.append({
                    'type': 'stat_card',
                    'label': label,
                    'value': formatted,
                    'unit': unit,
                    'raw_value': value
                })
        return cards

    def _build_progress_bars(self, bar_configs, query_results):
        bars = []
        for config in bar_configs:
            label = config.get('label', '')
            value_field = config.get('value_field', config.get('field'))
            total_field = config.get('total_field')
            fmt = config.get('format', 'percent')
            field = config.get('field')

            if field and not value_field:
                value = None
                for table_data in query_results:
                    for row in table_data.get('data', []):
                        if field in row:
                            value = row[field]
                            break
                    if value is not None:
                        break
                if value is not None:
                    bars.append({
                        'type': 'progress_bar',
                        'label': label,
                        'percent': value,
                        'display': self._format_value(value, fmt)
                    })
            elif value_field and total_field:
                part = None
                total = None
                for table_data in query_results:
                    for row in table_data.get('data', []):
                        if value_field in row and part is None:
                            part = row[value_field]
                        if total_field in row and total is None:
                            total = row[total_field]
                if part is not None and total and total > 0:
                    pct = (part / total) * 100
                    bars.append({
                        'type': 'progress_bar',
                        'label': label,
                        'percent': round(pct, 2),
                        'display': f"{pct:.2f}%"
                    })
        return bars

    def _build_table(self, table_config, query_results):
        title = table_config.get('title', '明细数据')
        columns = table_config.get('columns', [])

        table_data = []
        for result in query_results:
            for row in result.get('data', []):
                filtered_row = {}
                for col in columns:
                    if col in row:
                        val = row[col]
                        if col == 'product_status' and val in self.STATUS_MAP:
                            val = self.STATUS_MAP[val]
                        filtered_row[col] = val
                if filtered_row:
                    table_data.append(filtered_row)

        column_labels = {}
        for result in query_results:
            table_name = result.get('table', '')
            if table_name:
                schema_tables = self._get_schema_tables()
                if table_name in schema_tables:
                    for field_info in schema_tables[table_name].get('fields', []):
                        if field_info['name'] in columns:
                            comment = field_info['comment']
                            if '：' in comment:
                                comment = comment.split('：')[0]
                            column_labels[field_info['name']] = comment

        return {
            'type': 'table',
            'title': title,
            'columns': column_labels if column_labels else {c: c for c in columns},
            'data': table_data
        }

    def _build_tags(self, tag_config, query_results):
        label = tag_config.get('label', '')
        field = tag_config.get('field', '')
        mapping = tag_config.get('mapping', {})

        value = None
        for table_data in query_results:
            for row in table_data.get('data', []):
                if field in row:
                    value = row[field]
                    break
            if value is not None:
                break

        if value is not None:
            display = mapping.get(value, str(value)) if mapping else str(value)
            return {'type': 'tag', 'label': label, 'value': display}

        return None

    def _build_alert(self, alert_type, message):
        return {'type': 'alert', 'alert_type': alert_type, 'message': message}

    def _get_schema_tables(self):
        schema_path = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'data', 'schema.json')
        with open(schema_path, 'r', encoding='utf-8') as f:
            schema = json.load(f)
        return schema.get('tables', {})

    def assemble(self, intent, query_results):
        component_mapping = intent.get('component_mapping')
        entity = intent.get('entity')
        components = []

        if not query_results or all(not r.get('data') for r in query_results):
            components.append(self._build_alert('warning', '未查询到相关数据，请调整查询条件'))
            return {'components': components, 'query': intent.get('query', ''), 'timestamp': datetime.now().isoformat()}

        if component_mapping:
            if 'header' in component_mapping:
                components.append(self._build_header(component_mapping['header'], entity, intent))

            if 'stat_cards' in component_mapping:
                cards = self._build_stat_cards(component_mapping['stat_cards'], query_results)
                components.extend(cards)

            if 'progress_bars' in component_mapping:
                bars = self._build_progress_bars(component_mapping['progress_bars'], query_results)
                components.extend(bars)

            if 'table' in component_mapping:
                tbl = self._build_table(component_mapping['table'], query_results)
                if tbl.get('data'):
                    components.append(tbl)

            if 'tag' in component_mapping:
                tag = self._build_tags(component_mapping['tag'], query_results)
                if tag:
                    components.append(tag)
        else:
            components.append(self._build_header({'title': '查询结果', 'subtitle': intent.get('query', '')}, entity, intent))
            for result in query_results:
                table_name = result.get('table', '')
                data = result.get('data', [])
                if data:
                    schema_tables = self._get_schema_tables()
                    if table_name in schema_tables:
                        table_info = schema_tables[table_name]
                        cards = []
                        for field_info in table_info.get('fields', []):
                            fname = field_info['name']
                            if fname in ('corp_id', 'branch_id', 'report_date'):
                                continue
                            for row in data:
                                if fname in row:
                                    val = row[fname]
                                    if fname in self.STATUS_MAP and val in self.STATUS_MAP:
                                        val = self.STATUS_MAP[val]
                                    elif fname in self.TREND_MAP and val in self.TREND_MAP:
                                        val = self.TREND_MAP[val]
                                    cards.append({
                                        'type': 'stat_card',
                                        'label': field_info['comment'],
                                        'value': str(val),
                                        'unit': '',
                                        'raw_value': val
                                    })
                                    break
                        components.extend(cards)

        return {
            'components': components,
            'query': intent.get('query', ''),
            'timestamp': datetime.now().isoformat()
        }

    def record_correction(self, user_query, ai_selected, user_correction):
        sample = {
            'user_query': user_query,
            'ai_selected': ai_selected,
            'user_correction': user_correction,
            'timestamp': datetime.now().isoformat(),
            'used_as_fewshot': False
        }
        filename = f"correction_{datetime.now().strftime('%Y%m%d%H%M%S')}.json"
        filepath = os.path.join(self.fewshot_dir, filename)
        with open(filepath, 'w', encoding='utf-8') as f:
            json.dump(sample, f, ensure_ascii=False, indent=2)
        return sample
