<template>
  <el-container class="app-layout">
    <!-- 顶部导航栏 -->
    <el-header class="app-header">
      <div class="header-left">
        <span class="logo">🎯 公职考试智能服务系统</span>
      </div>
      <div class="header-right">
        <el-menu
            mode="horizontal"
            router
            :default-active="currentRoute"
            class="header-menu"
        >
          <el-menu-item index="/">
            <el-icon><HomeFilled /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-menu-item index="/recommend">
            <el-icon><Aim /></el-icon>
            <span>岗位推荐</span>
          </el-menu-item>
          <el-menu-item index="/dashboard">
            <el-icon><DataAnalysis /></el-icon>
            <span>数据大屏</span>
          </el-menu-item>
          <el-menu-item index="/ai">
            <el-icon><MagicStick /></el-icon>
            <span>AI 中心</span>
          </el-menu-item>
          <el-sub-menu v-if="role === 'ADMIN' || role === 'REVIEWER'" index="admin">
            <template #title>
              <el-icon><Setting /></el-icon>
              <span>后台管理</span>
            </template>
            <el-menu-item v-if="role === 'ADMIN'" index="/admin/users">用户管理</el-menu-item>
            <el-menu-item index="/admin/data">数据管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
        <div class="user-area">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><User /></el-icon>
              {{ store.userInfo?.username || '用户' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </div>
    </el-header>

    <!-- 主体内容 -->
    <el-main class="app-main">
      <router-view />
    </el-main>

    <!-- 底部 -->
    <el-footer class="app-footer">
      <span>© 2026 基于SpringCloud微服务与AI大模型的公职考试智能推荐与上岸预测系统</span>
    </el-footer>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import {
  HomeFilled, Aim, DataAnalysis, MagicStick, Setting, User
} from '@element-plus/icons-vue'

const store = useUserStore()
const route = useRoute()
const router = useRouter()
const role = computed(() => store.role)

const currentRoute = computed(() => {
  const path = route.path
  if (path.startsWith('/admin')) return '/admin' // 高亮父级
  return path
})

function handleCommand(command) {
  if (command === 'logout') {
    store.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.app-layout {
  min-height: 100vh;
  background: linear-gradient(135deg, #f5f7fa 0%, #e4e7ed 100%);
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  background: #fff;
  z-index: 10;
}

.header-left {
  display: flex;
  align-items: center;
}

.logo {
  font-size: 18px;
  font-weight: bold;
  color: #2c3e50;
  margin-right: 40px;
}

.header-right {
  display: flex;
  align-items: center;
  flex: 1;
  justify-content: space-between;
}

.header-menu {
  border-bottom: none !important;
}

.user-area {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  color: #606266;
}

.app-main {
  padding: 24px;
  min-height: calc(100vh - 120px);
}

.app-footer {
  text-align: center;
  color: #999;
  font-size: 13px;
  padding: 16px;
  background: #fff;
  border-top: 1px solid #ebeef5;
}
</style>