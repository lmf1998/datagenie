<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'

const loading = ref(false)

onMounted(() => {
  // 用户管理页面
})
</script>

<template>
  <div class="user-management">
    <h2 class="text-xl font-bold mb-4">用户管理</h2>
    <a-card>
      <p class="text-gray-500">用户管理功能开发中...</p>
    </a-card>
  </div>
</template>
