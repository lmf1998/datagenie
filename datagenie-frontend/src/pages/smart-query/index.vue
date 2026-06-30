<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { executeQuery, getAvailableIndicators } from '@/axios/api/query'
import type { IQueryResult, IIndicatorInfo, IComponentInfo } from '@/axios/api/query'
import { useUserStore } from '@/store/modules/user'
import { formatAmount } from '@/utils/format'
import { message } from 'ant-design-vue'
import { SendOutlined, BulbOutlined } from '@ant-design/icons-vue'

const userStore = useUserStore()

const queryText = ref('')
const loading = ref(false)
const result = ref<IQueryResult | null>(null)
const indicators = ref<IIndicatorInfo[]>([])

/** 加载可用指标 */
onMounted(async () => {
  try {
    const res = await getAvailableIndicators()
    indicators.value = res.data.data || []
  } catch (error) {
    console.error('加载指标失败', error)
  }
})

/** 执行查询 */
const handleQuery = async () => {
  if (!queryText.value.trim()) {
    message.warning('请输入查询内容')
    return
  }

  loading.value = true
  try {
    const res = await executeQuery({
      query: queryText.value,
      userId: userStore.userInfo?.id
    })
    result.value = res.data.data
  } catch (error) {
    message.error('查询失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

/** 快捷查询 */
const handleQuickQuery = (text: string) => {
  queryText.value = text
  handleQuery()
}

/** 渲染表格数据 */
const getTableColumns = (data: Record<string, unknown>[]): string[] => {
  if (!data || data.length === 0) return []
  return Object.keys(data[0])
}

/** 格式化单元格值 */
const formatCellValue = (value: unknown): string => {
  if (value === null || value === undefined) return '-'
  if (typeof value === 'number') {
    // 金额类字段格式化
    if (value > 100) return formatAmount(value)
    return value.toString()
  }
  return String(value)
}
</script>

<template>
  <div class="smart-query">
    <!-- 查询输入区 -->
    <div class="query-input-section mb-6">
      <h2 class="text-xl font-bold mb-4">智能问数</h2>
      <div class="flex gap-2">
        <a-input
          v-model:value="queryText"
          placeholder="请输入您想查询的数据，例如：企业存款余额、支行经营情况..."
          size="large"
          @press-enter="handleQuery"
        />
        <a-button type="primary" size="large" :loading="loading" @click="handleQuery">
          <template #icon><SendOutlined /></template>
          查询
        </a-button>
      </div>

      <!-- 快捷查询 -->
      <div class="mt-3 flex flex-wrap gap-2">
        <span class="text-gray-500 text-sm leading-8">试试问：</span>
        <a-tag
          v-for="indicator in indicators.slice(0, 6)"
          :key="indicator.indicatorCode"
          class="cursor-pointer"
          color="blue"
          @click="handleQuickQuery(indicator.indicatorName)"
        >
          {{ indicator.indicatorName }}
        </a-tag>
      </div>
    </div>

    <!-- 查询结果区 -->
    <div v-if="result" class="query-result-section">
      <!-- 意图信息 -->
      <a-alert class="mb-4" type="info" show-icon>
        <template #message>
          <span>识别意图：{{ result.intent?.entity?.name || '未知' }}</span>
          <span v-if="result.intent?.matchedMetrics?.length" class="ml-4">
            匹配指标：{{ result.intent.matchedMetrics.join('、') }}
          </span>
        </template>
      </a-alert>

      <!-- 组件渲染 -->
      <div v-for="(component, index) in result.components" :key="index" class="mb-6">
        <h3 class="text-lg font-semibold mb-3">{{ component.title }}</h3>

        <!-- 表格组件 -->
        <a-table
          v-if="component.type === 'table' && Array.isArray(component.data)"
          :columns="getTableColumns(component.data as Record<string, unknown>[]).map(key => ({ title: key, dataIndex: key, key }))"
          :data-source="component.data"
          :pagination="{ pageSize: 10 }"
          size="middle"
          bordered
          :scroll="{ x: 'max-content' }"
        >
          <template #bodyCell="{ column, record }">
            <span>{{ formatCellValue(record[column.dataIndex]) }}</span>
          </template>
        </a-table>

        <!-- 卡片组组件 -->
        <div v-else-if="component.type === 'card_group'" class="grid grid-cols-1 md:grid-cols-2 gap-4">
          <a-card
            v-for="(item, idx) in Object.entries(component.data as Record<string, unknown>)"
            :key="idx"
            :title="item[0] === 'deposit' ? '存款数据' : item[0] === 'loan' ? '贷款数据' : item[0]"
            size="small"
          >
            <a-table
              v-if="Array.isArray(item[1])"
              :columns="getTableColumns(item[1] as Record<string, unknown>[]).map(key => ({ title: key, dataIndex: key, key }))"
              :data-source="item[1]"
              :pagination="{ pageSize: 5 }"
              size="small"
              bordered
            />
          </a-card>
        </div>

        <!-- 文本组件 -->
        <a-alert v-else-if="component.type === 'text'" :message="String(component.data)" type="warning" show-icon />

        <!-- 默认 -->
        <a-card v-else size="small">
          <pre class="text-sm text-gray-600 whitespace-pre-wrap">{{ JSON.stringify(component.data, null, 2) }}</pre>
        </a-card>
      </div>
    </div>

    <!-- 空状态 -->
    <div v-else class="empty-state text-center py-16">
      <BulbOutlined class="text-6xl text-blue-200 mb-4" />
      <p class="text-gray-400 text-lg">输入您的问题，开始智能问数</p>
      <p class="text-gray-300 text-sm mt-2">支持自然语言查询，如"企业存款排名"、"支行KPI"等</p>
    </div>
  </div>
</template>
