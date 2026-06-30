<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { getQueryHistory } from '@/axios/api/query'
import type { IQueryHistory } from '@/axios/api/query'
import { useUserStore } from '@/store/modules/user'

const userStore = useUserStore()

const histories = ref<IQueryHistory[]>([])
const loading = ref(false)

/** 加载查询历史 */
const loadHistory = async () => {
  loading.value = true
  try {
    const res = await getQueryHistory({
      userId: userStore.userInfo?.id,
      limit: 50
    })
    histories.value = res.data.data || []
  } catch (error) {
    console.error('加载历史失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadHistory()
})

/** 表格列定义 */
const columns = [
  { title: '查询内容', dataIndex: 'queryText', key: 'queryText', width: '40%' },
  { title: '状态', dataIndex: 'status', key: 'status', width: '10%' },
  { title: '查询时间', dataIndex: 'createTime', key: 'createTime', width: '25%' },
  { title: '错误信息', dataIndex: 'errorMsg', key: 'errorMsg', width: '25%' }
]
</script>

<template>
  <div class="query-history">
    <div class="flex items-center justify-between mb-4">
      <h2 class="text-xl font-bold">查询历史</h2>
      <a-button @click="loadHistory" :loading="loading">刷新</a-button>
    </div>

    <a-table
      :columns="columns"
      :data-source="histories"
      :loading="loading"
      :pagination="{ pageSize: 20 }"
      row-key="id"
      size="middle"
    >
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'status'">
          <a-tag :color="record.status === 1 ? 'green' : 'red'">
            {{ record.status === 1 ? '成功' : '失败' }}
          </a-tag>
        </template>
        <template v-if="column.key === 'errorMsg'">
          <span class="text-red-500 text-sm">{{ record.errorMsg || '-' }}</span>
        </template>
      </template>
    </a-table>
  </div>
</template>
