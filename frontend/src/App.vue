<template>
  <router-view />
</template>

<script setup>
import { onMounted, onUnmounted } from 'vue'
import { useUserStore } from './store/user'

const userStore = useUserStore()

// 应用深色模式
const applyDarkMode = (enabled) => {
  if (enabled) {
    document.documentElement.classList.add('dark')
    
    // 深色模式下的文字颜色
    document.documentElement.style.setProperty('--el-text-primary-color', '#ffffff')
    document.documentElement.style.setProperty('--el-text-regular-color', '#e5e6eb')
    document.documentElement.style.setProperty('--el-text-secondary-color', '#a7a9b3')
    document.documentElement.style.setProperty('--el-text-placeholder-color', '#666')
    
    // 深色模式下的背景颜色
    document.documentElement.style.setProperty('--el-bg-color', '#2a2a2a')
    document.documentElement.style.setProperty('--el-bg-color-page', '#1a1a1a')
    document.documentElement.style.setProperty('--el-bg-color-overlay', '#2a2a2a')
    document.documentElement.style.setProperty('--el-bg-color-secondary', '#252525')
    
    // 深色模式下的边框颜色
    document.documentElement.style.setProperty('--el-border-color', '#3d3d3d')
    document.documentElement.style.setProperty('--el-border-color-light', '#333')
    
    // 深色模式下的卡片颜色
    document.documentElement.style.setProperty('--el-card-bg-color', '#2a2a2a')
    
    // 深色模式下的按钮颜色
    document.documentElement.style.setProperty('--el-btn-bg-color', '#3d3d3d')
    document.documentElement.style.setProperty('--el-btn-hover-bg-color', '#4a4a4a')
    
    // 深色模式下的输入框颜色
    document.documentElement.style.setProperty('--el-input-bg-color', '#2a2a2a')
    document.documentElement.style.setProperty('--el-input-hover-bg-color', '#333')
    
    // 深色模式下的选择框颜色
    document.documentElement.style.setProperty('--el-select-dropdown-bg-color', '#2a2a2a')
    
    // 应用到body
    document.body.style.backgroundColor = '#1a1a1a'
    document.body.style.color = '#ffffff'
  } else {
    document.documentElement.classList.remove('dark')
    
    // 恢复浅色模式样式
    const properties = [
      '--el-text-primary-color', '--el-text-regular-color', '--el-text-secondary-color',
      '--el-text-placeholder-color', '--el-bg-color', '--el-bg-color-page',
      '--el-bg-color-overlay', '--el-bg-color-secondary', '--el-border-color',
      '--el-border-color-light', '--el-card-bg-color', '--el-btn-bg-color',
      '--el-btn-hover-bg-color', '--el-input-bg-color', '--el-input-hover-bg-color',
      '--el-select-dropdown-bg-color'
    ]
    properties.forEach(prop => {
      document.documentElement.style.removeProperty(prop)
    })
    
    // 恢复body样式
    document.body.style.backgroundColor = ''
    document.body.style.color = ''
  }
}

// 应用字体设置
const applyFontSettings = () => {
  const savedSettings = localStorage.getItem('userSettings')
  if (savedSettings) {
    try {
      const settings = JSON.parse(savedSettings)
      
      // 应用字体
      let fontFamily = ''
      switch (settings.fontFamily) {
        case 'microsoft': fontFamily = 'Microsoft YaHei, Microsoft YaHei UI, sans-serif'; break
        case 'source': fontFamily = 'Source Han Sans SC, Noto Sans SC, sans-serif'; break
        case 'pingfang': fontFamily = 'PingFang SC, -apple-system, BlinkMacSystemFont, sans-serif'; break
        case 'song': fontFamily = 'SimSun, STSong, serif'; break
        case 'kai': fontFamily = 'KaiTi, STKaiti, serif'; break
        default: fontFamily = '-apple-system, BlinkMacSystemFont, "Segoe UI", Roboto, "Helvetica Neue", Arial, sans-serif'
      }
      
      // 设置 CSS 变量（不使用!important）
      document.documentElement.style.setProperty('--custom-font-family', fontFamily)
      
      // 应用到 document 和 body
      document.documentElement.style.fontFamily = fontFamily
      document.body.style.fontFamily = fontFamily
      
      // 应用字体大小
      let fontSize = '14px'
      switch (settings.fontSize) {
        case 'small': fontSize = '12px'; break
        case 'large': fontSize = '16px'; break
        case 'extra-large': fontSize = '18px'; break
        default: fontSize = '14px'
      }
      
      document.documentElement.style.fontSize = fontSize
      document.body.style.fontSize = fontSize
      document.documentElement.style.setProperty('--el-font-size-base', fontSize)
      
      console.log('字体设置已应用:', fontFamily, fontSize)
    } catch (e) {
      console.error('加载字体设置失败', e)
    }
  }
}

// 监听存储变化
const handleStorageChange = (e) => {
  if (e.key === 'userSettings') {
    try {
      const settings = JSON.parse(e.newValue || '{}')
      applyDarkMode(settings.darkMode || false)
      applyFontSettings()
    } catch (e) {
      console.error('解析用户设置失败', e)
    }
  }
}

// 监听字体设置变化事件（来自 Settings.vue）
const handleFontSettingsChanged = (e) => {
  console.log('字体设置已更改:', e.detail)
  applyFontSettings()
}

onMounted(() => {
  // 初始化用户信息
  userStore.initUserInfo()
  
  // 加载并应用用户设置
  const savedSettings = localStorage.getItem('userSettings')
  if (savedSettings) {
    try {
      const settings = JSON.parse(savedSettings)
      applyDarkMode(settings.darkMode || false)
    } catch (e) {
      console.error('加载用户设置失败', e)
    }
  }
  
  // 应用字体设置
  applyFontSettings()
  
  // 监听localStorage变化
  window.addEventListener('storage', handleStorageChange)
  
  // 监听字体设置变化事件
  window.addEventListener('fontSettingsChanged', handleFontSettingsChanged)
})

onUnmounted(() => {
  // 移除监听器
  window.removeEventListener('storage', handleStorageChange)
  
  // 移除字体设置变化事件监听
  window.removeEventListener('fontSettingsChanged', handleFontSettingsChanged)
})
</script>

<style>
/* 全局深色模式样式 */
.dark {
  --el-color-white: #1a1a1a;
  --el-color-black: #ffffff;
}

/* 深色模式下的表格样式 */
.dark .el-table {
  background-color: #2a2a2a;
  color: #ffffff;
}

.dark .el-table th {
  background-color: #333;
  color: #ffffff;
}

.dark .el-table td {
  background-color: #2a2a2a;
  color: #e5e6eb;
  border-color: #3d3d3d;
}

.dark .el-table tr:hover td {
  background-color: #333;
}

/* 深色模式下的表单标签 */
.dark .el-form-item__label {
  color: #e5e6eb;
}

/* 深色模式下的分页组件 */
.dark .el-pagination button:not(.is-disabled):hover {
  color: #ffffff;
}

.dark .el-pagination .el-pager li:not(.disabled):hover {
  color: #ffffff;
}

.dark .el-pagination .el-pager li.active {
  background-color: var(--el-color-primary);
  color: #ffffff;
}

/* 深色模式下的标签 */
.dark .el-tag {
  background-color: #3d3d3d;
  color: #e5e6eb;
}

/* 深色模式下的按钮（非主题色） */
.dark .el-button:not(.el-button--primary):not(.el-button--success):not(.el-button--warning):not(.el-button--danger) {
  background-color: #3d3d3d;
  color: #e5e6eb;
  border-color: #4a4a4a;
}

.dark .el-button:not(.el-button--primary):not(.el-button--success):not(.el-button--warning):not(.el-button--danger):hover {
  background-color: #4a4a4a;
}

/* 深色模式下的输入框 */
.dark .el-input__inner,
.dark .el-textarea__inner {
  background-color: #2a2a2a;
  color: #ffffff;
  border-color: #3d3d3d;
}

/* 深色模式下的选择框 */
.dark .el-select .el-input__inner {
  background-color: #2a2a2a;
  color: #ffffff;
}

/* 深色模式下的下拉菜单 */
.dark .el-select-dropdown {
  background-color: #2a2a2a;
  border-color: #3d3d3d;
}

.dark .el-select-dropdown__item {
  color: #e5e6eb;
}

.dark .el-select-dropdown__item:hover {
  background-color: #333;
}

/* 深色模式下的对话框 */
.dark .el-dialog {
  background-color: #2a2a2a;
  border-color: #3d3d3d;
}

.dark .el-dialog__header {
  border-color: #3d3d3d;
}

.dark .el-dialog__title {
  color: #ffffff;
}

/* 深色模式下的卡片 */
.dark .el-card {
  background-color: #2a2a2a;
  border-color: #3d3d3d;
}

/* 深色模式下的消息提示 */
.dark .el-message {
  background-color: #2a2a2a;
  border-color: #3d3d3d;
  color: #e5e6eb;
}

</style>