<script setup lang="ts">
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import { message } from 'ant-design-vue'

const router = useRouter()
const userStore = useUserStore()

const loading = ref(false)
const formState = ref({
  username: '',
  password: ''
})

/** 处理登录 */
const handleLogin = async () => {
  if (!formState.value.username || !formState.value.password) {
    message.warning('请输入用户名和密码')
    return
  }

  loading.value = true
  try {
    const success = await userStore.login(formState.value)
    if (success) {
      message.success('登录成功')
      router.push('/smart-query')
    } else {
      message.error('登录失败，请检查用户名和密码')
    }
  } catch (error) {
    message.error('登录异常，请稍后重试')
  } finally {
    loading.value = false
  }
}
</script>

<template>
  <div class="login-card w-[400px] p-8 bg-white rounded-xl shadow-lg">
    <div class="text-center mb-8">
      <h1 class="text-2xl font-bold text-blue-600">问数精灵</h1>
      <p class="text-gray-500 mt-2">智能数据查询助手</p>
    </div>

    <a-form layout="vertical" @finish="handleLogin">
      <a-form-item label="用户名">
        <a-input
          v-model:value="formState.username"
          placeholder="请输入用户名"
          size="large"
          @press-enter="handleLogin"
        />
      </a-form-item>

      <a-form-item label="密码">
        <a-input-password
          v-model:value="formState.password"
          placeholder="请输入密码"
          size="large"
          @press-enter="handleLogin"
        />
      </a-form-item>

      <a-form-item>
        <a-button
          type="primary"
          html-type="submit"
          :loading="loading"
          block
          size="large"
          class="mt-2"
        >
          登录
        </a-button>
      </a-form-item>
    </a-form>

    <div class="text-center text-gray-400 text-sm">
      默认账号: admin / admin123
    </div>
  </div>
</template>

<style scoped lang="scss">
.login-card {
  border-top: 3px solid #1677ff;
}
</style>
