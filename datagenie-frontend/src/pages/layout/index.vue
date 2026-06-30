<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/store/modules/user'
import {
  MenuFoldOutlined,
  MenuUnfoldOutlined,
  SearchOutlined,
  HistoryOutlined,
  SettingOutlined,
  LogoutOutlined,
  UserOutlined
} from '@ant-design/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const collapsed = ref(false)

/** 菜单项 */
const menuItems = computed(() => [
  { key: '/smart-query', icon: SearchOutlined, label: '智能问数' },
  { key: '/query-history', icon: HistoryOutlined, label: '查询历史' },
  { key: '/system-management/user-management', icon: SettingOutlined, label: '系统管理' }
])

/** 当前选中的菜单 */
const selectedKeys = computed(() => [route.path])

/** 菜单点击 */
const handleMenuClick = ({ key }: { key: string }) => {
  router.push(key)
}

/** 退出登录 */
const handleLogout = async () => {
  await userStore.logout()
  router.push('/auth/login')
}
</script>

<template>
  <a-layout class="min-h-screen">
    <!-- 侧边栏 -->
    <a-layout-sider v-model:collapsed="collapsed" collapsible :trigger="null" theme="light" width="220">
      <div class="logo h-16 flex items-center justify-center border-b border-gray-100">
        <h1 class="text-lg font-bold text-blue-600">
          {{ collapsed ? '问数' : '问数精灵' }}
        </h1>
      </div>
      <a-menu
        mode="inline"
        :selected-keys="selectedKeys"
        @click="handleMenuClick"
      >
        <a-menu-item v-for="item in menuItems" :key="item.key">
          <component :is="item.icon" />
          <span>{{ item.label }}</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>

    <a-layout>
      <!-- 顶部栏 -->
      <a-layout-header class="bg-white px-4 flex items-center justify-between shadow-sm" style="height: 64px; line-height: 64px;">
        <div class="flex items-center">
          <component
            :is="collapsed ? MenuUnfoldOutlined : MenuFoldOutlined"
            class="text-xl cursor-pointer"
            @click="collapsed = !collapsed"
          />
        </div>
        <div class="flex items-center gap-4">
          <a-dropdown>
            <div class="cursor-pointer flex items-center gap-2">
              <a-avatar size="small" :icon="h(UserOutlined)" />
              <span>{{ userStore.userName }}</span>
            </div>
            <template #overlay>
              <a-menu>
                <a-menu-item @click="handleLogout">
                  <LogoutOutlined />
                  <span class="ml-2">退出登录</span>
                </a-menu-item>
              </a-menu>
            </template>
          </a-dropdown>
        </div>
      </a-layout-header>

      <!-- 内容区 -->
      <a-layout-content class="m-4 p-6 bg-white rounded-lg min-h-[calc(100vh-120px)]">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script lang="ts">
import { h } from 'vue'
export default { methods: { h } } 
</script>
