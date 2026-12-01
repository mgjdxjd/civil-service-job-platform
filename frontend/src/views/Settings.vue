<template>
  <div class="settings-container">
    <el-row :gutter="20">
      <!-- 左侧菜单 -->
      <el-col :span="6">
        <el-card class="menu-card">
          <el-menu
              :default-active="activeTab"
              class="settings-menu"
              @select="handleMenuSelect"
          >
            <el-menu-item index="appearance">
              <el-icon><EditPen /></el-icon>
              <span>外观设置</span>
            </el-menu-item>
            <el-menu-item index="account">
              <el-icon><User /></el-icon>
              <span>账号安全</span>
            </el-menu-item>
            <el-menu-item index="notification">
              <el-icon><Bell /></el-icon>
              <span>通知设置</span>
            </el-menu-item>
            <el-menu-item index="data">
              <el-icon><FolderOpened /></el-icon>
              <span>数据管理</span>
            </el-menu-item>
          </el-menu>
        </el-card>
      </el-col>

      <!-- 右侧内容 -->
      <el-col :span="18">
        <!-- 外观设置 -->
        <el-card v-if="activeTab === 'appearance'" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>🎨 外观设置</span>
              <div class="header-actions">
                <el-button type="primary" size="small" @click="saveSettings">
                  保存设置
                </el-button>
                <el-button size="small" @click="resetSettings">
                  恢复默认
                </el-button>
              </div>
            </div>
          </template>

          <el-form :model="settingsForm" label-width="140px">
            <!-- 主题配色 -->
            <el-form-item label="主题配色">
              <div class="color-picker">
                <div
                    v-for="color in themeColors"
                    :key="color.value"
                    class="color-item"
                    :class="{ active: settingsForm.themeColor === color.value }"
                    :style="{ backgroundColor: color.value }"
                    @click="settingsForm.themeColor = color.value"
                >
                  <span v-if="settingsForm.themeColor === color.value" class="check-icon">✓</span>
                </div>
              </div>
              <div class="color-labels">
                <span v-for="color in themeColors" :key="color.value" :style="{ color: color.value }">
                  {{ color.name }}
                </span>
              </div>
            </el-form-item>

            <!-- 文字字体 -->
            <el-form-item label="文字字体">
              <el-select v-model="settingsForm.fontFamily" placeholder="请选择字体" style="width: 200px;">
                <el-option label="默认字体" value="default" />
                <el-option label="微软雅黑" value="microsoft" />
                <el-option label="思源黑体" value="source" />
                <el-option label="苹方字体" value="pingfang" />
                <el-option label="宋体" value="song" />
                <el-option label="楷体" value="kai" />
              </el-select>
            </el-form-item>

            <!-- 字体大小 -->
            <el-form-item label="字体大小">
              <el-select v-model="settingsForm.fontSize" placeholder="请选择字号" style="width: 200px;">
                <el-option label="小号 (12px)" value="small" />
                <el-option label="默认 (14px)" value="default" />
                <el-option label="大号 (16px)" value="large" />
                <el-option label="超大号 (18px)" value="extra-large" />
              </el-select>
            </el-form-item>

            <!-- 深色模式 -->
            <el-form-item label="深色模式">
              <el-switch v-model="settingsForm.darkMode" @change="toggleDarkMode" />
            </el-form-item>

            <!-- 侧边栏模式 -->
            <el-form-item label="侧边栏模式">
              <el-radio-group v-model="settingsForm.sidebarMode">
                <el-radio :value="'expand'">展开</el-radio>
                <el-radio :value="'collapse'">折叠</el-radio>
                <el-radio :value="'hidden'">隐藏</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-form>

          <!-- 预览区域 -->
          <div class="preview-section">
            <h4>效果预览</h4>
            <div 
              class="preview-box" 
              :class="{ 'dark': settingsForm.darkMode }"
              :key="settingsForm.fontFamily + '-' + settingsForm.fontSize"
              :style="previewStyle"
            >
              <div class="preview-header" :style="{ backgroundColor: settingsForm.themeColor }">
                <div class="preview-logo">🎯</div>
                <span>公职考试推荐系统</span>
                <div class="preview-menu">
                  <span>首页</span>
                  <span>岗位</span>
                  <span>推荐</span>
                </div>
              </div>
              <div class="preview-content">
                <h3>欢迎回来，用户！</h3>
                <p>这是一段预览文字，展示当前主题配色和字体效果。系统已为您智能推荐了多个优质岗位。</p>
                <div class="preview-buttons">
                  <el-button :style="{ backgroundColor: settingsForm.themeColor, borderColor: settingsForm.themeColor }">
                    立即查看
                  </el-button>
                  <el-button type="default" :style="previewStyle">了解更多</el-button>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <!-- 账号安全 -->
        <el-card v-if="activeTab === 'account'" shadow="hover">
          <template #header>
            <span>🔐 账号安全</span>
          </template>

          <el-form :model="accountForm" label-width="140px">
            <el-form-item label="当前密码">
              <el-input v-model="accountForm.currentPassword" type="password" placeholder="请输入当前密码" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="accountForm.newPassword" type="password" placeholder="请输入新密码（至少6位）" />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="accountForm.confirmPassword" type="password" placeholder="请再次输入新密码" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="changePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 通知设置 -->
        <el-card v-if="activeTab === 'notification'" shadow="hover">
          <template #header>
            <div class="card-header">
              <span>🔔 通知设置</span>
              <el-button type="primary" size="small" @click="saveNotificationSettings">
                保存设置
              </el-button>
            </div>
          </template>

          <el-form :model="notificationForm" label-width="140px">
            <el-form-item label="系统公告">
              <el-switch v-model="notificationForm.systemNotice" />
              <span class="switch-desc">接收系统重要公告和更新通知</span>
            </el-form-item>
            <el-form-item label="岗位更新">
              <el-switch v-model="notificationForm.postUpdate" />
              <span class="switch-desc">接收新发布的岗位信息</span>
            </el-form-item>
            <el-form-item label="考试提醒">
              <el-switch v-model="notificationForm.examReminder" />
              <span class="switch-desc">接收考试时间和报名提醒</span>
            </el-form-item>
            <el-form-item label="消息推送">
              <el-switch v-model="notificationForm.messagePush" />
              <span class="switch-desc">接收系统消息和互动通知</span>
            </el-form-item>
          </el-form>
        </el-card>

        <!-- 数据管理 -->
        <el-card v-if="activeTab === 'data'" shadow="hover">
          <template #header>
            <span>📊 数据管理</span>
          </template>

          <div class="data-actions">
            <div class="action-item">
              <div class="action-icon danger">
                <el-icon><Delete /></el-icon>
              </div>
              <div class="action-info">
                <h4>清除浏览记录</h4>
                <p>清除所有岗位浏览历史和搜索记录</p>
              </div>
              <el-button type="danger" size="small" @click="clearHistory">清除</el-button>
            </div>
            <div class="action-item">
              <div class="action-icon primary">
                <el-icon><Download /></el-icon>
              </div>
              <div class="action-info">
                <h4>导出个人数据</h4>
                <p>导出您的收藏、学习记录和个人设置</p>
              </div>
              <el-button type="primary" size="small" @click="exportData">导出</el-button>
            </div>
            <div class="action-item">
              <div class="action-icon warning">
                <el-icon><Refresh /></el-icon>
              </div>
              <div class="action-info">
                <h4>重置个性化推荐</h4>
                <p>清除推荐算法学习的用户偏好数据</p>
              </div>
              <el-button type="warning" size="small" @click="resetRecommend">重置</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { EditPen, User, Bell, FolderOpened, Delete, Download, Refresh } from '@element-plus/icons-vue'
import { changePasswordApi, loginApi } from '@/api/user'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

const activeTab = ref('appearance')

// 主题配色选项
const themeColors = [
  { value: '#409EFF', name: '蓝色' },
  { value: '#67C23A', name: '绿色' },
  { value: '#E6A23C', name: '橙色' },
  { value: '#F56C6C', name: '红色' },
  { value: '#909399', name: '灰色' },
  { value: '#722ED1', name: '紫色' },
  { value: '#00CED1', name: '青色' },
  { value: '#FF69B4', name: '粉色' }
]

// 设置表单
const settingsForm = reactive({
  themeColor: '#409EFF',
  fontFamily: 'default',
  fontSize: 'default',
  darkMode: false,
  sidebarMode: 'expand'
})

// 计算当前字体（使用正确的中文字体名称）
const currentFontFamily = computed(() => {
  switch (settingsForm.fontFamily) {
    case 'microsoft': return 'Microsoft YaHei, Microsoft YaHei UI, sans-serif'
    case 'source': return 'Source Han Sans SC, Noto Sans SC, sans-serif'
    case 'pingfang': return 'PingFang SC, -apple-system, BlinkMacSystemFont, sans-serif'
    case 'song': return 'SimSun, STSong, serif'
    case 'kai': return 'KaiTi, STKaiti, serif'
    default: return '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif'
  }
})

// 计算当前字体大小
const currentFontSize = computed(() => {
  switch (settingsForm.fontSize) {
    case 'small': return '12px'
    case 'large': return '16px'
    case 'extra-large': return '18px'
    default: return '14px'
  }
})

// 组合预览样式
const previewStyle = computed(() => {
  return {
    fontFamily: currentFontFamily.value + ' !important',
    fontSize: currentFontSize.value + ' !important'
  }
})

// 监听字体变化，强制更新预览
watch(() => settingsForm.fontFamily, () => {
  console.log('字体变化:', settingsForm.fontFamily, currentFontFamily.value)
})

watch(() => settingsForm.fontSize, () => {
  console.log('字号变化:', settingsForm.fontSize, currentFontSize.value)
})

// 账号表单
const accountForm = reactive({
  currentPassword: '',
  newPassword: '',
  confirmPassword: ''
})

// 通知表单
const notificationForm = reactive({
  systemNotice: true,
  postUpdate: true,
  examReminder: true,
  messagePush: true
})

// 加载设置
const loadSettings = () => {
  // 加载外观设置
  const savedSettings = localStorage.getItem('userSettings')
  if (savedSettings) {
    try {
      const settings = JSON.parse(savedSettings)
      Object.assign(settingsForm, settings)
    } catch (e) {
      console.error('加载设置失败', e)
    }
  }

  // 加载通知设置
  const savedNotification = localStorage.getItem('notificationSettings')
  if (savedNotification) {
    try {
      const notification = JSON.parse(savedNotification)
      Object.assign(notificationForm, notification)
    } catch (e) {
      console.error('加载通知设置失败', e)
    }
  }

  applySettings()
}

// 应用设置
const applySettings = () => {
  // 应用主题色
  const themeColor = settingsForm.themeColor
  document.documentElement.style.setProperty('--primary-color', themeColor)
  document.documentElement.style.setProperty('--el-color-primary', themeColor)
  
  // 应用主题色的不同深浅（用于Element Plus）
  document.documentElement.style.setProperty('--el-color-primary-light-3', lightenColor(themeColor, 30))
  document.documentElement.style.setProperty('--el-color-primary-light-5', lightenColor(themeColor, 50))
  document.documentElement.style.setProperty('--el-color-primary-light-7', lightenColor(themeColor, 70))
  document.documentElement.style.setProperty('--el-color-primary-dark-2', darkenColor(themeColor, 20))

  // 应用字体
  let fontFamily = ''
  switch (settingsForm.fontFamily) {
    case 'microsoft': fontFamily = 'Microsoft YaHei, sans-serif'; break
    case 'source': fontFamily = 'Source Han Sans SC, sans-serif'; break
    case 'pingfang': fontFamily = 'PingFang SC, sans-serif'; break
    case 'song': fontFamily = 'SimSun, serif'; break
    case 'kai': fontFamily = 'KaiTi, serif'; break
    default: fontFamily = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, sans-serif'
  }
  
  // 应用字体到多个层级
  document.documentElement.style.fontFamily = fontFamily
  document.body.style.fontFamily = fontFamily
  // 应用到所有元素
  const allElements = document.querySelectorAll('*')
  allElements.forEach(el => {
    if (el.style && !el.style.fontFamily) {
      el.style.fontFamily = fontFamily
    }
  })

  // 应用字体大小
  let fontSize = '14px'
  switch (settingsForm.fontSize) {
    case 'small': fontSize = '12px'; break
    case 'large': fontSize = '16px'; break
    case 'extra-large': fontSize = '18px'; break
    default: fontSize = '14px'
  }
  
  // 应用字体大小到多个层级
  document.documentElement.style.fontSize = fontSize
  document.body.style.fontSize = fontSize
  
  // 应用到Element Plus组件
  document.documentElement.style.setProperty('--el-font-size-base', fontSize)

  // 应用深色模式
  toggleDarkMode()

  // 应用侧边栏模式
  localStorage.setItem('sidebarMode', settingsForm.sidebarMode)
  const event = new CustomEvent('sidebarModeChange', { detail: settingsForm.sidebarMode })
  window.dispatchEvent(event)
  
  console.log('字体设置已应用:', fontFamily, fontSize)
}

// 颜色变亮函数
const lightenColor = (hex, percent) => {
  const num = parseInt(hex.replace('#', ''), 16)
  const amt = Math.round(2.55 * percent)
  const R = Math.min(255, (num >> 16) + amt)
  const G = Math.min(255, ((num >> 8) & 0x00FF) + amt)
  const B = Math.min(255, (num & 0x0000FF) + amt)
  return '#' + (0x1000000 + R * 0x10000 + G * 0x100 + B).toString(16).slice(1)
}

// 颜色变暗函数
const darkenColor = (hex, percent) => {
  const num = parseInt(hex.replace('#', ''), 16)
  const amt = Math.round(2.55 * percent)
  const R = Math.max(0, (num >> 16) - amt)
  const G = Math.max(0, ((num >> 8) & 0x00FF) - amt)
  const B = Math.max(0, (num & 0x0000FF) - amt)
  return '#' + (0x1000000 + R * 0x10000 + G * 0x100 + B).toString(16).slice(1)
}

// 切换深色模式（简化版，全局深色模式由App.vue处理）
const toggleDarkMode = () => {
  if (settingsForm.darkMode) {
    document.documentElement.classList.add('dark')
    
    // 应用深色模式样式（与App.vue保持一致）
    document.documentElement.style.setProperty('--el-text-primary-color', '#ffffff')
    document.documentElement.style.setProperty('--el-text-regular-color', '#e5e6eb')
    document.documentElement.style.setProperty('--el-text-secondary-color', '#a7a9b3')
    document.documentElement.style.setProperty('--el-bg-color', '#2a2a2a')
    document.documentElement.style.setProperty('--el-bg-color-page', '#1a1a1a')
    document.documentElement.style.setProperty('--el-bg-color-overlay', '#2a2a2a')
    document.documentElement.style.setProperty('--el-border-color', '#3d3d3d')
    document.documentElement.style.setProperty('--el-card-bg-color', '#2a2a2a')
    document.body.style.backgroundColor = '#1a1a1a'
    document.body.style.color = '#ffffff'
    
  } else {
    document.documentElement.classList.remove('dark')
    
    // 恢复浅色模式样式
    const properties = [
      '--el-text-primary-color', '--el-text-regular-color', '--el-text-secondary-color',
      '--el-bg-color', '--el-bg-color-page', '--el-bg-color-overlay',
      '--el-border-color', '--el-card-bg-color'
    ]
    properties.forEach(prop => {
      document.documentElement.style.removeProperty(prop)
    })
    document.body.style.backgroundColor = ''
    document.body.style.color = ''
  }
}

// 保存设置
const saveSettings = () => {
  localStorage.setItem('userSettings', JSON.stringify(settingsForm))
  applySettings()
  
  // ✅ 触发自定义事件，通知 App.vue 字体设置已更新
  const event = new CustomEvent('fontSettingsChanged', {
    detail: {
      fontFamily: settingsForm.fontFamily,
      fontSize: settingsForm.fontSize
    }
  })
  window.dispatchEvent(event)
  
  ElMessage.success('外观设置已保存')
}

// 重置设置
const resetSettings = () => {
  settingsForm.themeColor = '#409EFF'
  settingsForm.fontFamily = 'default'
  settingsForm.fontSize = 'default'
  settingsForm.darkMode = false
  settingsForm.sidebarMode = 'expand'
  saveSettings()
}

// 保存通知设置
const saveNotificationSettings = () => {
  localStorage.setItem('notificationSettings', JSON.stringify(notificationForm))
  ElMessage.success('通知设置已保存')
}

// 修改密码
const changePassword = async () => {
  if (!accountForm.currentPassword) {
    ElMessage.warning('请输入当前密码')
    return
  }
  if (!accountForm.newPassword || accountForm.newPassword.length < 6) {
    ElMessage.warning('新密码至少需要6位')
    return
  }
  if (accountForm.newPassword !== accountForm.confirmPassword) {
    ElMessage.warning('两次输入的密码不一致')
    return
  }

  try {
    await ElMessageBox.confirm('确定要修改密码吗？', '确认修改', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    
    // 先验证当前密码（通过登录接口验证）
    const loginResponse = await loginApi({
      username: userStore.userInfo?.username,
      password: accountForm.currentPassword
    })
    
    if (loginResponse.code !== 200) {
      ElMessage.error('当前密码不正确')
      return
    }
    
    // 验证成功，更新密码
    const response = await changePasswordApi({
      id: userStore.userInfo?.id,
      password: accountForm.newPassword
    })
    
    if (response.code === 200) {
      ElMessage.success('密码修改成功，请重新登录')
      accountForm.currentPassword = ''
      accountForm.newPassword = ''
      accountForm.confirmPassword = ''
      // 退出登录
      localStorage.removeItem('token')
      localStorage.removeItem('role')
      window.location.href = '/login'
    } else {
      ElMessage.error(response.message || '密码修改失败')
    }
  } catch (e) {
    if (e !== 'cancel') {
      console.error('修改密码失败:', e)
      ElMessage.error('密码修改失败，请检查当前密码是否正确')
    }
  }
}

// 清除浏览记录
const clearHistory = async () => {
  try {
    await ElMessageBox.confirm('确定要清除浏览记录吗？此操作不可恢复。', '确认清除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    localStorage.removeItem('searchHistory')
    localStorage.removeItem('viewHistory')
    ElMessage.success('浏览记录已清除')
  } catch (e) {
    // 用户取消
  }
}

// 导出数据
const exportData = () => {
  const data = {
    settings: settingsForm,
    notifications: notificationForm,
    exportTime: new Date().toISOString()
  }
  const blob = new Blob([JSON.stringify(data, null, 2)], { type: 'application/json' })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `user-data-${Date.now()}.json`
  a.click()
  URL.revokeObjectURL(url)
  ElMessage.success('数据导出成功')
}

// 重置推荐
const resetRecommend = async () => {
  try {
    await ElMessageBox.confirm('确定要重置个性化推荐吗？系统将重新学习您的偏好。', '确认重置', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    localStorage.removeItem('recommendHistory')
    ElMessage.success('个性化推荐已重置')
  } catch (e) {
    // 用户取消
  }
}

// 菜单选择
const handleMenuSelect = (key) => {
  activeTab.value = key
}

onMounted(() => {
  loadSettings()
})
</script>

<style scoped>
.settings-container {
  padding: 20px;
}

.menu-card {
  height: fit-content;
}

.settings-menu {
  border-right: none;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

/* 颜色选择器 */
.color-picker {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  margin-bottom: 10px;
}

.color-item {
  width: 44px;
  height: 44px;
  border-radius: 50%;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 3px solid transparent;
  box-shadow: 0 2px 8px rgba(0,0,0,0.15);
}

.color-item:hover {
  transform: scale(1.15);
}

.color-item.active {
  border-color: #fff;
  box-shadow: 0 0 0 3px rgba(0,0,0,0.2);
  transform: scale(1.1);
}

.check-icon {
  color: white;
  font-weight: bold;
  font-size: 16px;
  text-shadow: 0 1px 2px rgba(0,0,0,0.3);
}

.color-labels {
  font-size: 12px;
  color: #909399;
}

.color-labels span {
  margin-right: 16px;
}

/* 预览区域 */
.preview-section {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

.preview-section h4 {
  margin-bottom: 15px;
  font-size: 16px;
  color: #303133;
}

.preview-box {
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0,0,0,0.1);
  transition: all 0.3s;
}

.preview-box.dark {
  background-color: #1f2937;
}

.preview-header {
  padding: 15px 20px;
  color: white;
  display: flex;
  align-items: center;
  gap: 15px;
}

.preview-logo {
  font-size: 24px;
}

.preview-menu {
  margin-left: auto;
  display: flex;
  gap: 20px;
  font-size: 14px;
}

.preview-content {
  padding: 20px;
}

.preview-box.dark .preview-content {
  background-color: #1f2937;
}

.preview-content h3 {
  margin: 0 0 10px 0;
  font-size: 18px;
}

.preview-box.dark .preview-content h3,
.preview-box.dark .preview-content p {
  color: #e5e7eb;
}

.preview-buttons {
  margin-top: 15px;
  display: flex;
  gap: 10px;
}

.preview-box.dark .preview-buttons .el-button--default {
  background-color: #374151;
  border-color: #4b5563;
  color: #e5e7eb;
}

/* 通知设置 */
.switch-desc {
  margin-left: 10px;
  font-size: 13px;
  color: #909399;
}

/* 数据管理 */
.data-actions {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.action-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background-color: #F5F7FA;
  border-radius: 8px;
  transition: all 0.3s;
}

.action-item:hover {
  background-color: #ECF5FF;
}

.action-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
}

.action-icon.danger {
  background-color: #FEF2F2;
  color: #F56C6C;
}

.action-icon.primary {
  background-color: #ECF5FF;
  color: #409EFF;
}

.action-icon.warning {
  background-color: #FFFBEB;
  color: #E6A23C;
}

.action-info h4 {
  margin: 0 0 5px 0;
  font-size: 15px;
  color: #303133;
}

.action-info p {
  margin: 0;
  font-size: 13px;
  color: #909399;
}

.action-item .el-button {
  margin-left: auto;
}
</style>