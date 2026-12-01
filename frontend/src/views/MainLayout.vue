<template>
  <el-container class="main-layout">
    <!-- 侧边栏 -->
    <el-aside :width="isCollapse ? '60px' : '200px'" class="sidebar" :class="{ 'sidebar-hidden': isHidden }">
      <div class="sidebar-header">
        <div class="logo">
          <span v-if="!isCollapse">公职考试智能服务系统</span>
          <span v-else class="logo-short">智考</span>
        </div>
        <el-tooltip :content="sidebarTooltip" placement="right">
          <button class="sidebar-toggle-btn" @click="toggleSidebar">
            <el-icon :size="18"><Grid v-if="sidebarState === 'expanded'" /><Menu v-else-if="sidebarState === 'collapsed'" /><ArrowRight v-else /></el-icon>
          </button>
        </el-tooltip>
      </div>

      <el-menu
          :default-active="activeMenu"
          :collapse="isCollapse"
          router
          text-color="#cbd5e1"
          active-text-color="#fff"
      >
        <el-menu-item index="/home">
          <span>首页</span>
        </el-menu-item>

        <el-menu-item index="/dashboard">
          <span>数据大屏</span>
        </el-menu-item>

        <el-menu-item index="/posts">
          <span>岗位列表</span>
        </el-menu-item>

        <el-menu-item index="/recommend">
          <span>智能推荐</span>
        </el-menu-item>

        <el-menu-item index="/ai-center">
          <span>AI中心</span>
        </el-menu-item>

        <el-menu-item index="/study-plan">
          <span>备考计划</span>
        </el-menu-item>

        <el-menu-item index="/exam-calendar">
          <span>报考日历</span>
        </el-menu-item>

        <el-menu-item index="/post-compare">
          <span>岗位对比</span>
        </el-menu-item>

        <el-menu-item index="/resources">
          <span>学习资源</span>
        </el-menu-item>

        <el-menu-item index="/notices">
          <span>公告通知</span>
        </el-menu-item>

        <el-menu-item index="/notifications">
          <span>我的通知</span>
          <el-badge
              v-if="unreadCount > 0"
              :value="unreadCount"
              :max="99"
              style="margin-left: 10px"
          />
        </el-menu-item>

        <el-menu-item index="/feedback">
          <span>意见反馈</span>
        </el-menu-item>

        <el-menu-item index="/profile">
          <span>个人中心</span>
        </el-menu-item>
      </el-menu>

    </el-aside>

    <el-container>
      <!-- 侧边栏隐藏时的悬浮按钮 -->
      <div v-if="isHidden" class="sidebar-toggle-btn" @click="showSidebar">
        <el-icon :size="20"><Menu /></el-icon>
      </div>

      <!-- 顶部导航栏 -->
      <el-header class="header">
        <div class="header-left">
          <!-- 侧边栏隐藏时显示展开按钮 -->
          <div v-if="isHidden" class="sidebar-show-btn" @click="showSidebar">
            <el-icon :size="20"><Menu /></el-icon>
          </div>
        </div>

        <div class="header-right">
          <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="notification-badge">
            <el-icon class="header-icon" @click="$router.push('/notifications')">
              <Bell />
            </el-icon>
          </el-badge>

          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-avatar :size="32" :src="userAvatar">
                {{ userName?.charAt(0) }}
              </el-avatar>
              <span class="username">{{ userName }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>个人中心
                </el-dropdown-item>
                <el-dropdown-item command="settings">
                  <el-icon><Setting /></el-icon>设置
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>

      <!-- 主内容区 -->
      <el-main class="main-content">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { getUnreadCountApi } from '@/api/user'
import {
  ArrowDown,
  Setting,
  Menu,
  Grid,
  ArrowRight,
  Bell,
  User,
  SwitchButton
} from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const sidebarState = ref('expanded') // expanded, collapsed, hidden
const unreadCount = ref(0)

// 根据状态获取对应的折叠和隐藏值
const isCollapse = computed(() => sidebarState.value === 'collapsed')
const isHidden = computed(() => sidebarState.value === 'hidden')

// 切换状态：展开 -> 折叠 -> 隐藏 -> 展开
const toggleSidebar = () => {
  const states = ['expanded', 'collapsed', 'hidden']
  const currentIndex = states.indexOf(sidebarState.value)
  const nextIndex = (currentIndex + 1) % states.length
  sidebarState.value = states[nextIndex]
}

// 显示侧边栏（从隐藏状态恢复到展开）
const showSidebar = () => {
  sidebarState.value = 'expanded'
}

// 状态提示文字
const sidebarTooltip = computed(() => {
  const tips = {
    expanded: '点击折叠菜单',
    collapsed: '点击隐藏菜单',
    hidden: '点击显示菜单'
  }
  return tips[sidebarState.value]
})

// 当前激活的菜单
const activeMenu = computed(() => route.path)

// 用户信息
const userName = computed(() => userStore.username || '用户')
const userAvatar = computed(() => userStore.avatar || '')



// 加载未读通知数量
const loadUnreadCount = async () => {
  if (userStore.isLoggedIn && userStore.userId) {
    try {
      const res = await getUnreadCountApi(userStore.userId)
      if (res.code === 200) {
        unreadCount.value = res.data
      }
    } catch (error) {
      console.error('加载未读通知失败', error)
    }
  }
}

// 处理下拉菜单命令
const handleCommand = async (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/settings')
      break
    case 'logout':
      try {
        await ElMessageBox.confirm('确定要退出登录+吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        userStore.logout()
        router.push('/login')
        ElMessage.success('已退出登录')
      } catch (error) {
        // 用户取消
      }
      break
  }
}

// 监听路由变化，刷新未读数
watch(() => route.path, () => {
  loadUnreadCount()
})

// 监听侧边栏模式变化
const handleSidebarModeChange = (event) => {
  const mode = event.detail
  sidebarState.value = mode
}

onMounted(() => {
  loadUnreadCount()
  // 每60秒刷新一次未读数
  const timer = setInterval(loadUnreadCount, 60000)

  // 监听设置页面的侧边栏模式变化
  window.addEventListener('sidebarModeChange', handleSidebarModeChange)

  // 从localStorage读取侧边栏模式
  const savedMode = localStorage.getItem('sidebarMode')
  if (savedMode && ['expanded', 'collapsed', 'hidden'].includes(savedMode)) {
    sidebarState.value = savedMode
  }

  // 组件卸载时清除定时器和事件监听
  return () => {
    clearInterval(timer)
    window.removeEventListener('sidebarModeChange', handleSidebarModeChange)
  }
})
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

.sidebar {
  background: #ffffff;
  border-right: 1px solid #e8e8e8;
  transition: all 0.3s;
  overflow-x: hidden;
  flex-shrink: 0;
  position: relative;
}

.sidebar-hidden {
  width: 0 !important;
  padding: 0;
  margin: 0;
  overflow: hidden;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 12px;
  height: 56px;
  background: #ffffff;
  border-bottom: 1px solid #e8e8e8;
}

.logo {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #333333;
  font-size: 15px;
  font-weight: 600;
  text-align: center;
  flex: 1;
  line-height: 1.5;
}

.logo-short {
  font-size: 16px;
  font-weight: 600;
  color: #3b82f6;
}

.sidebar-toggle-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 6px;
  background: #f0f0f0;
  color: #666666;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.sidebar-toggle-btn:hover {
  background: #e0e0e0;
  color: #333333;
}



.sidebar-show-btn {
  width: 36px;
  height: 36px;
  border-radius: 8px;
  background: #f5f5f5;
  border: 1px solid #e8e8e8;
  color: #666666;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.sidebar-show-btn:hover {
  background: #e8e8e8;
  color: #333333;
}

.el-menu {
  border-right: none;
  height: calc(100% - 56px);
  overflow-y: auto;
  padding: 6px 4px;
  display: flex;
  flex-direction: column;
}

.el-menu-item {
  margin: 1px 6px;
  color: #333333;
  font-size: 14px;
  border-radius: 6px;
  height: 44px;
  line-height: 44px;
  flex-shrink: 0;
}



.header {
  background: #ffffff;
  border-bottom: 1px solid #e8e8e8;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}

.collapse-btn {
  font-size: 24px;
  cursor: pointer;
  color: #409EFF;
  transition: all 0.3s;
  padding: 8px 12px;
  border-radius: 6px;
  user-select: none;
}

.collapse-btn:hover {
  color: #3b82f6;
  background-color: #f0f5ff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 20px;
}

.notification-badge {
  cursor: pointer;
}

.header-icon {
  font-size: 20px;
  color: #666666;
  cursor: pointer;
  transition: color 0.3s;
}

.header-icon:hover {
  color: #409EFF;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: #333333;
}

.username {
  font-size: 14px;
}

.main-content {
  background: #f5f5f5;
  padding: 20px;
  overflow-y: auto;
}

/* 页面切换动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 侧边栏隐藏时的悬浮按钮 - 移到上方 */
.sidebar-toggle-btn.float-btn {
  position: fixed;
  left: 0;
  top: 60px;
  background: #ffffff;
  border: 1px solid #e8e8e8;
  color: #666666;
  width: 40px;
  height: 40px;
  border-radius: 0 10px 10px 0;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 2px 2px 15px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  z-index: 1000;
}

.sidebar-toggle-btn.float-btn:hover {
  background: #f0f0f0;
  color: #333333;
  width: 50px;
}
</style>