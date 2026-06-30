import json
import os
import re
import math
from collections import defaultdict

DATA_DIR = os.path.join(os.path.dirname(os.path.dirname(__file__)), 'data')


def load_json(filename):
    filepath = os.path.join(DATA_DIR, filename)
    with open(filepath, 'r', encoding='utf-8') as f:
        return json.load(f)


class VectorStore:
    def __init__(self):
        self.vectors = {}
        self.idf = {}

    def _tokenize(self, text):
        tokens = re.findall(r'[\u4e00-\u9fff]|[a-zA-Z]+|\d+', text.lower())
        bigrams = [tokens[i] + tokens[i + 1] for i in range(len(tokens) - 1)]
        return tokens + bigrams

    def _tf(self, tokens):
        tf = defaultdict(float)
        for t in tokens:
            tf[t] += 1.0
        max_freq = max(tf.values()) if tf else 1
        return {t: 0.5 + 0.5 * freq / max_freq for t, freq in tf.items()}

    def build(self, documents):
        doc_freq = defaultdict(int)
        all_docs = {}
        for doc_id, text in documents.items():
            tokens = self._tokenize(text)
            tf = self._tf(tokens)
            all_docs[doc_id] = tf
            unique_tokens = set(tokens)
            for t in unique_tokens:
                doc_freq[t] += 1

        n = len(documents)
        self.idf = {t: math.log((n + 1) / (df + 1)) + 1 for t, df in doc_freq.items()}

        self.vectors = {}
        for doc_id, tf in all_docs.items():
            norm = 0
            vec = {}
            for t, tf_val in tf.items():
                weight = tf_val * self.idf.get(t, 1)
                vec[t] = weight
                norm += weight * weight
            norm = math.sqrt(norm) if norm > 0 else 1
            self.vectors[doc_id] = {t: w / norm for t, w in vec.items()}

    def search(self, query, top_k=10):
        query_tokens = self._tokenize(query)
        query_tf = self._tf(query_tokens)
        query_vec = {}
        norm = 0
        for t, tf_val in query_tf.items():
            weight = tf_val * self.idf.get(t, 1)
            query_vec[t] = weight
            norm += weight * weight
        norm = math.sqrt(norm) if norm > 0 else 1
        query_vec = {t: w / norm for t, w in query_vec.items()}

        scores = []
        for doc_id, doc_vec in self.vectors.items():
            score = 0
            for t, w in query_vec.items():
                if t in doc_vec:
                    score += w * doc_vec[t]
            scores.append((doc_id, score))

        scores.sort(key=lambda x: x[1], reverse=True)
        return scores[:top_k]


class IntentParser:
    def __init__(self):
        self.schema = load_json('schema.json')
        self.metrics_catalog = load_json('metrics_catalog.json')
        self.mock_data = load_json('mock_data.json')
        self.vector_store = VectorStore()
        self._build_vector_store()

    def _build_vector_store(self):
        documents = {}
        for table_name, table_info in self.schema['tables'].items():
            doc_text = table_info.get('business_desc', '') + ' ' + table_info.get('business_name', '')
            doc_text += ' ' + ' '.join(table_info.get('typical_queries', []))
            for field in table_info.get('fields', []):
                doc_text += ' ' + field.get('comment', '') + ' ' + field.get('name', '')
            documents[table_name] = doc_text
        self.vector_store.build(documents)

    def _resolve_entity(self, query):
        corporations = self.mock_data.get('corporations', [])
        branches = self.mock_data.get('branches', [])
        for corp in corporations:
            if corp['corp_name'] in query or corp['corp_short_name'] in query:
                return {'type': 'corporation', 'id': corp['corp_id'], 'name': corp['corp_name'], 'short_name': corp['corp_short_name']}
        for branch in branches:
            if branch['branch_name'] in query:
                return {'type': 'branch', 'id': branch['branch_id'], 'name': branch['branch_name']}
        return None

    def _match_metrics(self, query, entity=None):
        matched = []
        for metric in self.metrics_catalog['metrics']:
            score = 0
            for synonym in metric['synonyms']:
                if synonym in query:
                    score = max(score, len(synonym))
            if score > 0:
                if entity and entity['type'] == 'branch' and 'branch' in metric['id']:
                    score += 100
                elif entity and entity['type'] == 'corporation' and 'corp' in metric['id']:
                    score += 50
                matched.append((metric, score))
        matched.sort(key=lambda x: x[1], reverse=True)
        return [m[0] for m in matched]

    def _vector_search(self, query, top_k=10):
        results = self.vector_store.search(query, top_k)
        return [(doc_id, score) for doc_id, score in results if score > 0]

    def _rerank_with_llm(self, query, candidate_tables, entity):
        relevant_keywords = {
            '合作': ['t_corp_deposit', 't_corp_loan', 't_corp_payroll', 't_corp_settle', 't_corp_product'],
            '存款': ['t_corp_deposit'],
            '贷款': ['t_corp_loan'],
            '授信': ['t_corp_loan'],
            '代发': ['t_corp_payroll'],
            '工资': ['t_corp_payroll'],
            '结算': ['t_corp_settle'],
            '交易': ['t_corp_settle'],
            '产品': ['t_corp_product'],
            '经营': ['t_branch_kpi_detail'],
            '业绩': ['t_branch_kpi_detail'],
            'KPI': ['t_branch_kpi_detail'],
        }

        must_include = set()
        for keyword, tables in relevant_keywords.items():
            if keyword in query:
                for t in tables:
                    must_include.add(t)

        if entity and entity['type'] == 'corporation':
            exclude = {'t_branch_kpi_detail', 'dim_branch'}
        elif entity and entity['type'] == 'branch':
            exclude = {'t_corp_deposit', 't_corp_loan', 't_corp_payroll', 't_corp_settle', 't_corp_product', 'dim_company'}
        else:
            exclude = set()

        filtered = []
        for table_name, score in candidate_tables:
            if table_name.startswith('dim_'):
                continue
            if table_name in exclude and table_name not in must_include:
                continue
            filtered.append((table_name, score))

        for table in must_include:
            if not any(t[0] == table for t in filtered):
                filtered.append((table, 1.0))

        filtered.sort(key=lambda x: x[1], reverse=True)
        return filtered[:5]

    def parse(self, query):
        entity = self._resolve_entity(query)
        matched_metrics = self._match_metrics(query, entity)

        if matched_metrics:
            primary_metric = matched_metrics[0]
            tables_to_query = primary_metric['tables']
            fields_to_query = primary_metric['fields']
            output_format = primary_metric['id']
            component_mapping = primary_metric['component_mapping']
        else:
            vector_results = self._vector_search(query, top_k=10)
            reranked = self._rerank_with_llm(query, vector_results, entity)
            tables_to_query = [t[0] for t in reranked]
            fields_to_query = {}
            for table_name in tables_to_query:
                if table_name in self.schema['tables']:
                    fields_to_query[table_name] = [f['name'] for f in self.schema['tables'][table_name]['fields']
                                                   if f['name'] not in ('corp_id', 'report_date')]
            output_format = 'custom'
            component_mapping = None

        intent = {
            'query': query,
            'entity': entity,
            'matched_metrics': [m['id'] for m in matched_metrics] if matched_metrics else [],
            'tables': tables_to_query,
            'fields': fields_to_query,
            'output_format': output_format,
            'component_mapping': component_mapping,
            'time_range': 'latest'
        }

        return intent
