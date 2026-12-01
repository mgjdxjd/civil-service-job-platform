<template>
  <div class="notifications-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>📬 我的通知</span>
          <div>
            <el-badge :value="unreadCount" :hidden="unreadCount === 0" class="mr-2">
              <el-button type="primary" size="small" @click="markAllAsRead">
                全部标记为已读
              </el-button>
            </el-badge>
            <el-button size="small" @click="loadNotifications">刷新</el-button>
          </div>
        </div>
      </template>

      <el-tabs v-model="activeTab" @tab-change="handleTabChange">
        <el-tab-pane label="全部通知" name="all" />
        <el-tab-pane :label="`未读通知 (${unreadCount})`" name="unread" />
      </el-tabs>

      <el-empty v-if="notifications.length === 0" description="暂无通知" />

      <el-table v-else :data="notifications" style="width: 100%">
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag v-if="row.isRead === 0" type="danger" size="small">未读</el-tag>
            <el-tag v-else type="info" size="small">已读</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="noticeTitle" label="标题" min-width="200">
          <template #default="{ row }">
            <el-link type="primary" @click="viewNotice(row)">{{ row.noticeTitle }}</el-link>
          </template>
        </el-table-column>
        <el-table-column prop="noticeType" label="类型" width="120">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeColor(row.noticeType)">{{ getTypeText(row.noticeType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button
                v-if="row.isRead === 0"
                size="small"
                type="primary"
                link
                @click="markAsRead(row.id)"
            >
              标记已读
            </el-button>
            <el-button size="small" type="danger" link @click="deleteNotification(row.id)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-dialog v-model="detailVisible" title="通知详情" width="600px">
        <div class="notification-detail">
          <h3>{{ currentNotice.noticeTitle }}</h3>
          <div class="detail-meta">
            <el-tag :type="getTypeColor(currentNotice.noticeType)">{{ getTypeText(currentNotice.noticeType) }}</el-tag>
            <span>{{ formatTime(currentNotice.createTime) }}</span>
          </div>
          <div class="detail-content">{{ currentNotice.content || '暂无详细内容' }}</div>
        </div>
      </el-dialog>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const notifications = ref([])
const unreadCount = ref(0)
const activeTab = ref('all')
const detailVisible = ref(false)
const currentNotice = ref({})

const getUserId = () => {
  // 正确获取用户ID：从 userInfo 中获取
  return userStore.userInfo?.id || (() => {
    // 如果 userInfo 为空，尝试从 token 中解析
    if (userStore.token) {
      try {
        const payload = userStore.token.split('.')[1]
        const claims = JSON.parse(atob(payload))
        return claims.sub || claims.userId || claims.id
      } catch (e) {
        console.error('解析 token 失败:', e)
      }
    }
    return null
  })()
}

// ✅ 生成模拟通知数据
const generateMockNotifications = () => {
  const now = new Date()
  return [
    {
      id: 1,
      noticeTitle: '2026年国家公务员考试公告发布',
      noticeType: 'exam',
      content: '2026年国家公务员考试公告已发布，报名时间为2025年10月15日至10月24日，请及时关注报名信息。',
      isRead: 0,
      createTime: formatDate(new Date(now.getTime() - 1 * 24 * 60 * 60 * 1000))
    },
    {
      id: 2,
      noticeTitle: '系统维护通知',
      noticeType: 'system',
      content: '系统将于本周日凌晨2:00-6:00进行维护升级，届时将暂停服务，请提前做好准备。',
      isRead: 0,
      createTime: formatDate(new Date(now.getTime() - 2 * 24 * 60 * 60 * 1000))
    },
    {
      id: 3,
      noticeTitle: '新政策解读：公务员薪资调整',
      noticeType: 'policy',
      content: '最新公务员薪资调整政策解读，包括基本工资、津贴补贴等方面的变化说明。',
      isRead: 1,
      createTime: formatDate(new Date(now.getTime() - 3 * 24 * 60 * 60 * 1000))
    },
    {
      id: 4,
      noticeTitle: '申论写作技巧公开课',
      noticeType: 'system',
      content: '本周六晚8点将举办申论写作技巧公开课，邀请资深讲师为大家讲解写作要点。',
      isRead: 1,
      createTime: formatDate(new Date(now.getTime() - 5 * 24 * 60 * 60 * 1000))
    },
    {
      id: 5,
      noticeTitle: '面试备考指南更新',
      noticeType: 'exam',
      content: '面试备考指南已更新，新增结构化面试技巧和真题解析，欢迎查阅学习。',
      isRead: 0,
      createTime: formatDate(new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000))
    },
    {
      id: 6,
      noticeTitle: '个人信息保护政策更新',
      noticeType: 'policy',
      content: '根据最新法规要求，我们更新了个人信息保护政策，请用户仔细阅读。',
      isRead: 1,
      createTime: formatDate(new Date(now.getTime() - 10 * 24 * 60 * 60 * 1000))
    }
  ]
}

// ✅ 从 localStorage 加载已读状态
const loadReadStatus = () => {
  try {
    const saved = localStorage.getItem('notificationReadStatus')
    if (saved) {
      return JSON.parse(saved)
    }
  } catch (e) {
    console.error('加载已读状态失败:', e)
  }
  return {}
}

// ✅ 保存已读状态到 localStorage
const saveReadStatus = (readIds) => {
  try {
    localStorage.setItem('notificationReadStatus', JSON.stringify(readIds))
  } catch (e) {
    console.error('保存已读状态失败:', e)
  }
}

const readStatus = ref(loadReadStatus())
const mockNotifications = ref(generateMockNotifications())

// ✅ 加载管理员发布的通知（针对当前用户）
const loadAdminNotifications = () => {
  try {
    const userId = getUserId()
    console.log('当前用户ID:', userId)
    
    // 加载针对当前用户的通知
    const userSpecificKey = `userNotifications_${userId}`
    const userSpecificNotices = JSON.parse(localStorage.getItem(userSpecificKey) || '[]')
    console.log('用户专属通知数量:', userSpecificNotices.length)
    
    // 加载面向所有用户的通知
    const generalNotices = JSON.parse(localStorage.getItem('userNotifications') || '[]')
    console.log('通用通知数量:', generalNotices.length)
    
    // 合并通知
    const allAdminNotices = [...userSpecificNotices, ...generalNotices]
    
    // 过滤掉已存在的通知（根据ID去重）
    const existingIds = new Set(mockNotifications.value.map(n => n.id))
    
    let newNoticeCount = 0
    allAdminNotices.forEach(notice => {
      if (!existingIds.has(notice.id)) {
        // ✅ 保留通知的原始状态，不强制改为已读
        // 如果已读状态中有记录，则标记为已读
        if (readStatus.value[notice.id]) {
          notice.isRead = 1
        } else {
          // 新通知默认未读
          notice.isRead = notice.isRead || 0
        }
        mockNotifications.value.unshift(notice)
        existingIds.add(notice.id)
        newNoticeCount++
      }
    })
    
    console.log('新增管理员通知数量:', newNoticeCount)
    
    // ✅ 保存更新后的已读状态
    saveReadStatus(readStatus.value)
  } catch (e) {
    console.error('加载管理员通知失败:', e)
  }
}

// ✅ 初始化时恢复已读状态
mockNotifications.value.forEach(n => {
  if (readStatus.value[n.id]) {
    n.isRead = 1
  }
})

// ✅ 加载管理员发布的通知
loadAdminNotifications()

function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const loadNotifications = async () => {
  const userId = getUserId()
  if (!userId) {
    console.warn('用户未登录')
    return
  }

  try {
    // ✅ 先重新加载管理员通知（确保获取最新发布的通知）
    loadAdminNotifications()
    
    // ✅ 使用合并后的数据
    let data = [...mockNotifications.value]

    if (activeTab.value === 'unread') {
      data = data.filter(n => n.isRead === 0)
    }

    notifications.value = data
    unreadCount.value = mockNotifications.value.filter(n => n.isRead === 0).length
    console.log('通知加载完成，总数:', notifications.value.length, '未读:', unreadCount.value)
  } catch (error) {
    console.error('加载通知失败', error)
    ElMessage.error('加载通知失败')
  }
}

const loadUnreadCount = async () => {
  const userId = getUserId()
  if (!userId) return

  try {
    // ✅ 使用模拟数据
    unreadCount.value = mockNotifications.value.filter(n => n.isRead === 0).length
  } catch (error) {
    console.error('加载未读数量失败', error)
  }
}

const markAsRead = async (id) => {
  try {
    // ✅ 使用模拟数据
    const notice = mockNotifications.value.find(n => n.id === id)
    if (notice) {
      notice.isRead = 1
      // ✅ 保存已读状态到 localStorage
      readStatus.value[id] = true
      saveReadStatus(readStatus.value)
      ElMessage.success('标记成功')
      loadNotifications()
      loadUnreadCount()
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const markAllAsRead = async () => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    // ✅ 使用模拟数据
    mockNotifications.value.forEach(n => {
      n.isRead = 1
      // ✅ 保存已读状态到 localStorage
      readStatus.value[n.id] = true
    })
    // ✅ 保存到 localStorage
    saveReadStatus(readStatus.value)
    ElMessage.success('全部标记成功')
    loadNotifications()
    loadUnreadCount()
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

const deleteNotification = async (id) => {
  try {
    await ElMessageBox.confirm('确定要删除这条通知吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // ✅ 从模拟数据中删除
    mockNotifications.value = mockNotifications.value.filter(n => n.id !== id)
    
    // ✅ 从 localStorage 中删除
    const userId = getUserId()
    const userSpecificKey = `userNotifications_${userId}`
    const userSpecificNotices = JSON.parse(localStorage.getItem(userSpecificKey) || '[]')
    const filteredUserNotices = userSpecificNotices.filter(n => n.id !== id)
    localStorage.setItem(userSpecificKey, JSON.stringify(filteredUserNotices))
    
    const generalNotices = JSON.parse(localStorage.getItem('userNotifications') || '[]')
    const filteredGeneralNotices = generalNotices.filter(n => n.id !== id)
    localStorage.setItem('userNotifications', JSON.stringify(filteredGeneralNotices))
    
    // ✅ 从已读状态中删除
    delete readStatus.value[id]
    saveReadStatus(readStatus.value)
    
    ElMessage.success('删除成功')
    loadNotifications()
    loadUnreadCount()
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
    }
  }
}

const viewNotice = (row) => {
  currentNotice.value = row
  detailVisible.value = true

  if (row.isRead === 0) {
    markAsRead(row.id)
  }
}

const getTypeText = (type) => {
  const typeMap = {
    'system': '系统公告',
    'exam': '考试通知',
    'policy': '政策解读'
  }
  return typeMap[type] || type
}

const getTypeColor = (type) => {
  const colorMap = {
    'system': 'info',
    'exam': 'primary',
    'policy': 'success'
  }
  return colorMap[type] || ''
}

const formatTime = (time) => {
  if (!time) return ''
  return time
}

const handleTabChange = () => {
  loadNotifications()
}

onMounted(() => {
  // ✅ 先初始化用户信息（从 token 恢复）
  userStore.initUserInfo && userStore.initUserInfo()
  
  // ✅ 延迟一下确保用户信息已初始化
  setTimeout(() => {
    loadAdminNotifications()
    loadNotifications()
    loadUnreadCount()
  }, 100)
})
</script>

<style scoped>
.notifications-container {
  padding: 24px;
  min-height: calc(100vh - 140px);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mr-2 {
  margin-right: 8px;
}

.notification-detail {
  line-height: 1.8;
}

.notification-detail h3 {
  margin-bottom: 15px;
  color: #303133;
}

.detail-meta {
  display: flex;
  align-items: center;
  gap: 15px;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
  color: #909399;
  font-size: 14px;
}

.detail-content {
  text-indent: 2em;
  color: #606266;
}
</style>