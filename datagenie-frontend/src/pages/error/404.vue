<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<template>
  <div class="min-h-screen flex items-center justify-center bg-gray-50">
    <div class="text-center">
      <h1 class="text-8xl font-bold text-gray-200">404</h1>
      <p class="text-xl text-gray-500 mt-4">页面不存在</p>
      <a-button type="primary" class="mt-6" @click="router.push('/')">返回首页</a-button>
    </div>
  </div>
</template>
