<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="user-card">
            <div class="avatar-section">
              <div class="avatar-wrapper">
                <img
                    v-if="userInfo.avatar"
                    :src="getAvatarUrl()"
                    class="custom-avatar"
                    :alt="userInfo.realName"
                    @error="handleAvatarError"
                />
                <el-avatar v-else :size="100">
                  {{ userInfo.realName?.charAt(0) || '用' }}
                </el-avatar>
              </div>
              <!-- ✅ 修复：使用手动上传方式 -->
              <el-upload
                  class="avatar-uploader"
                  :auto-upload="false"
                  :on-change="handleAvatarChange"
                  :show-file-list="false"
                  accept="image/*"
              >
                <el-button size="small" type="primary" style="margin-top: 10px">
                  更换头像
                </el-button>
              </el-upload>
            </div>

            <div class="user-info-section">
              <h3>{{ userInfo.realName || '未设置姓名' }}</h3>
              <p class="user-id">ID: {{ userInfo.id }}</p>
              <el-tag :type="userInfo.role === 'ADMIN' ? 'danger' : 'success'" size="small">
                {{ userInfo.role === 'ADMIN' ? '管理员' : '普通用户' }}
              </el-tag>
            </div>
          </div>
        </el-card>

        <el-card shadow="hover" style="margin-top: 20px;">
          <template #header>
            <span> 快捷入口</span>
          </template>
          <div class="quick-entries">
            <div class="entry-item" @click="$router.push('/notifications')">
              <el-badge :value="unreadCount" :hidden="unreadCount === 0">
                <el-icon :size="30" color="#409EFF"><Bell /></el-icon>
              </el-badge>
              <span>我的通知</span>
            </div>

            <div class="entry-item" @click="$router.push('/feedback')">
              <el-icon :size="30" color="#E6A23C"><ChatDotRound /></el-icon>
              <span>意见反馈</span>
            </div>
            <div class="entry-item" @click="$router.push('/exam-calendar')">
              <el-icon :size="30" color="#F56C6C"><Calendar /></el-icon>
              <span>报考日历</span>
            </div>
            <div class="entry-item" @click="$router.push('/settings')">
              <el-icon :size="30" color="#909399"><Setting /></el-icon>
              <span>系统设置</span>
            </div>
          </div>
        </el-card>
      </el-col>

      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="card-header">
              <span> 个人资料</span>
              <el-button type="primary" size="small" @click="saveProfile" :loading="saving">
                保存修改
              </el-button>
            </div>
          </template>

          <el-form :model="profileForm" label-width="120px">
            <el-form-item label="用户名">
              <el-input v-model="profileForm.username" disabled />
            </el-form-item>

            <el-form-item label="真实姓名">
              <el-input v-model="profileForm.realName" placeholder="请输入真实姓名" />
            </el-form-item>

            <el-form-item label="手机号">
              <el-input v-model="profileForm.phone" placeholder="请输入手机号" />
            </el-form-item>

            <el-form-item label="邮箱">
              <el-input v-model="profileForm.email" placeholder="请输入邮箱" />
            </el-form-item>

            <el-divider content-position="left"> 教育背景</el-divider>

            <el-form-item label="学历">
              <el-select v-model="profileForm.education" placeholder="请选择学历" style="width: 100%">
                <el-option label="高中及以下" value="high_school" />
                <el-option label="大专" value="college" />
                <el-option label="本科" value="bachelor" />
                <el-option label="硕士" value="master" />
                <el-option label="博士" value="doctor" />
              </el-select>
            </el-form-item>

            <el-form-item label="专业">
              <el-input v-model="profileForm.major" placeholder="请输入专业名称" />
            </el-form-item>

            <el-form-item label="毕业院校">
              <el-input v-model="profileForm.school" placeholder="请输入毕业院校" />
            </el-form-item>

            <el-form-item label="是否应届">
              <el-radio-group v-model="profileForm.isFresh">
                <el-radio :value="1">是</el-radio>
                <el-radio :value="0">否</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-divider content-position="left">💼 求职意向</el-divider>

            <el-form-item label="期望地区">
              <el-input v-model="profileForm.targetArea" placeholder="例如：北京、上海" />
            </el-form-item>

            <el-form-item label="期望考试类型">
              <el-select v-model="profileForm.examType" placeholder="请选择考试类型" style="width: 100%">
                <el-option label="国考" value="国考" />
                <el-option label="省考" value="省考" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="三支一扶" value="三支一扶" />
              </el-select>
            </el-form-item>

            <el-form-item label="备注">
              <el-input
                  v-model="profileForm.remark"
                  type="textarea"
                  :rows="3"
                  placeholder="其他补充信息..."
              />
            </el-form-item>
          </el-form>
        </el-card>

        <el-card style="margin-top: 20px;">
          <template #header>
            <div class="card-header">
              <span>⭐ 我的收藏</span>
              <el-radio-group v-model="favoriteType" size="small" @change="loadFavorites">
                <el-radio-button :value="''">全部</el-radio-button>
                <el-radio-button :value="'post'">岗位</el-radio-button>
                <el-radio-button :value="'resource'">资源</el-radio-button>
              </el-radio-group>
            </div>
          </template>

          <el-empty v-if="favorites.length === 0" description="暂无收藏" />

          <el-table v-else :data="favorites" style="width: 100%">
            <el-table-column label="名称" min-width="200">
              <template #default="{ row }">
                {{ row.postTitle || row.resourceTitle || row.name }}
              </template>
            </el-table-column>
            <el-table-column label="类型" width="100">
              <template #default="{ row }">
                <el-tag :type="row.favoriteType === 'post' ? 'primary' : 'success'" size="small">
                  {{ row.favoriteType === 'post' ? '岗位' : row.favoriteType === 'resource' ? '资源' : row.favoriteType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="地区" width="120">
              <template #default="{ row }">
                {{ row.area || row.postArea || '未知' }}
              </template>
            </el-table-column>
            <el-table-column label="收藏时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="{ row }">
                <el-button
                    size="small"
                    type="danger"
                    link
                    @click="removeFavorite(row)"
                >
                  取消收藏
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  Bell,
  TrendCharts,
  ChatDotRound,
  Calendar,
  Menu,
  Refresh,
  Setting
} from '@element-plus/icons-vue'
import {
  getUserProfileApi,
  saveUserProfileApi,
  getFavoritesApi,
  removeFavoriteApi,
  getUnreadCountApi
} from '@/api/user'
import { uploadImageApi } from '@/api/exam'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const saving = ref(false)
const favorites = ref([])
const favoriteType = ref('')
const unreadCount = ref(0)
const defaultAvatar = 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png'

// 主题色选项
const themeColors = [
  { value: '#409EFF', name: '蓝色' },
  { value: '#67C23A', name: '绿色' },
  { value: '#E6A23C', name: '橙色' },
  { value: '#F56C6C', name: '红色' },
  { value: '#909399', name: '灰色' },
  { value: '#722ED1', name: '紫色' }
]

// 设置表单
const settingsForm = reactive({
  themeColor: '#409EFF',
  fontSize: 'default',
  sidebarMode: 'expand',
  darkMode: false,
  notifications: true
})

// 加载设置
const loadSettings = () => {
  const savedSettings = localStorage.getItem('userSettings')
  if (savedSettings) {
    try {
      const settings = JSON.parse(savedSettings)
      Object.assign(settingsForm, settings)
    } catch (e) {
      console.error('加载设置失败', e)
    }
  }
  applySettings()
}

// 应用设置
const applySettings = () => {
  // 应用主题色
  document.documentElement.style.setProperty('--primary-color', settingsForm.themeColor)
  document.documentElement.style.setProperty('--el-color-primary', settingsForm.themeColor)

  // 应用字体大小
  let fontSize = '14px'
  switch (settingsForm.fontSize) {
    case 'small': fontSize = '12px'; break
    case 'large': fontSize = '16px'; break
    case 'extra-large': fontSize = '18px'; break
    default: fontSize = '14px'
  }
  document.documentElement.style.fontSize = fontSize

  // 应用侧边栏模式
  const sidebarMode = settingsForm.sidebarMode
  localStorage.setItem('sidebarMode', sidebarMode)

  // 通知父组件更新侧边栏状态
  const event = new CustomEvent('sidebarModeChange', { detail: sidebarMode })
  window.dispatchEvent(event)

  // 应用深色模式
  if (settingsForm.darkMode) {
    document.documentElement.classList.add('dark')
  } else {
    document.documentElement.classList.remove('dark')
  }

  // 应用通知设置
  localStorage.setItem('notifications', settingsForm.notifications)
}

// 设置侧边栏模式
const setSidebarMode = (mode) => {
  settingsForm.sidebarMode = mode
  applySettings()
  ElMessage.success(`侧边栏已${mode === 'expand' ? '展开' : mode === 'collapse' ? '折叠' : '隐藏'}`)
}

// 保存设置
const saveSettings = () => {
  localStorage.setItem('userSettings', JSON.stringify(settingsForm))
  applySettings()
  ElMessage.success('设置已保存')
}

// 重置设置
const resetSettings = () => {
  settingsForm.themeColor = '#409EFF'
  settingsForm.fontSize = 'default'
  settingsForm.sidebarMode = 'expand'
  settingsForm.darkMode = false
  settingsForm.notifications = true
  saveSettings()
}

const userId = computed(() => userStore.userInfo?.id)

const userInfo = ref({
  id: userId.value,
  username: userStore.userInfo?.username || '',
  realName: '',
  phone: '',
  email: '',
  avatar: '',
  role: userStore.userInfo?.role || 'USER'
})

const profileForm = reactive({
  userId: userId.value,
  username: userStore.userInfo?.username || '',
  realName: '',
  phone: '',
  email: '',
  education: '',
  major: '',
  school: '',
  isFresh: 0,
  targetArea: '',
  examType: '',
  remark: ''
})

const loadProfile = async () => {
  if (!userId.value) {
    console.warn('用户未登录，无法加载个人资料')
    ElMessage.warning('请先登录')
    return
  }

  try {
    const res = await getUserProfileApi(userId.value)
    if (res.code === 200 && res.data) {
      Object.assign(profileForm, res.data)
      userInfo.value.realName = res.data.realName || ''
      userInfo.value.phone = res.data.phone || ''
      userInfo.value.email = res.data.email || ''
      userInfo.value.avatar = res.data.avatar || ''
    }
  } catch (error) {
    console.error('加载个人资料失败:', error)
    ElMessage.error('加载个人资料失败')
  }
}

const saveProfile = async () => {
  if (!userId.value) {
    ElMessage.warning('请先登录')
    return
  }

  saving.value = true
  try {
    profileForm.userId = userId.value
    const res = await saveUserProfileApi(profileForm)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      loadProfile()
    }
  } catch (error) {
    console.error('保存失败:', error)
    ElMessage.error('保存失败')
  } finally {
    saving.value = false
  }
}

const loadFavorites = async () => {
  if (!userId.value) {
    console.warn('用户未登录，无法加载收藏列表')
    return
  }

  try {
    const res = await getFavoritesApi(userId.value, favoriteType.value || undefined)
    if (res.code === 200) {
      favorites.value = res.data || []
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
    ElMessage.error('加载收藏列表失败')
  }
}

const removeFavorite = async (row) => {
  try {
    await ElMessageBox.confirm('确定要取消收藏吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const postId = row.postId || null
    const resourceId = row.resourceId || null

    const res = await removeFavoriteApi(userId.value, postId, resourceId)
    if (res.code === 200) {
      ElMessage.success('取消收藏成功')
      loadFavorites()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// 获取头像URL（添加时间戳防止缓存）
const getAvatarUrl = () => {
  const url = userInfo.value.avatar || defaultAvatar
  if (!url || url === defaultAvatar) return url
  // 添加时间戳防止缓存
  const timestamp = new Date().getTime()
  const separator = url.includes('?') ? '&' : '?'
  return url + separator + 't=' + timestamp
}

// 头像加载失败处理
const handleAvatarError = () => {
  console.error('头像加载失败，使用默认头像')
  userInfo.value.avatar = ''
}

// ✅ 修复：手动上传头像
const handleAvatarChange = async (file) => {
  // 验证文件
  const isImage = file.raw.type.startsWith('image/')
  const isLt2M = file.raw.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return
  }

  try {
    // 先尝试调用上传API
    try {
      const res = await uploadImageApi(file.raw)

      if (res.code === 200) {
        // 获取上传后的图片路径
        let avatarUrl = ''

        if (res.data && typeof res.data === 'object') {
          avatarUrl = res.data.url || res.data.path || res.data.filePath
        } else if (typeof res.data === 'string') {
          avatarUrl = res.data
        }

        // 如果是相对路径，添加完整的服务器地址
        if (avatarUrl && !avatarUrl.startsWith('http')) {
          if (!avatarUrl.startsWith('/')) {
            avatarUrl = '/' + avatarUrl
          }
          avatarUrl = 'http://127.0.0.1:8080' + avatarUrl
        }

        if (!avatarUrl) {
          throw new Error('返回路径无效')
        }

        // 更新头像
        updateAvatar(avatarUrl)
        return
      } else {
        throw new Error(res.msg || '上传失败')
      }
    } catch (apiError) {
      console.warn('后端上传失败，尝试本地存储:', apiError)
      // 备用方案：将图片转换为Base64本地存储
      const base64Url = await convertToBase64(file.raw)
      if (base64Url) {
        updateAvatar(base64Url)
        ElMessage.success('头像更新成功（本地存储）')
      } else {
        throw new Error('图片处理失败')
      }
    }
  } catch (error) {
    console.error('头像上传失败:', error)
    ElMessage.error('头像上传失败: ' + error.message)
  }
}

// 将图片转换为Base64
const convertToBase64 = (file) => {
  return new Promise((resolve) => {
    const reader = new FileReader()
    reader.onload = (e) => {
      resolve(e.target.result)
    }
    reader.onerror = () => {
      resolve(null)
    }
    reader.readAsDataURL(file)
  })
}

// 更新头像
const updateAvatar = (avatarUrl) => {
  userInfo.value.avatar = avatarUrl
  profileForm.avatar = avatarUrl

  // 尝试保存到后端
  if (userId.value) {
    saveUserProfileApi({ userId: userId.value, avatar: avatarUrl }).catch(() => {
      console.warn('保存头像到后端失败，已保存到本地')
    })
  }

  // 更新全局用户状态
  if (userStore.userInfo) {
    userStore.userInfo.avatar = avatarUrl
  }

  // 保存到localStorage作为备用
  const userSettings = JSON.parse(localStorage.getItem('userSettings') || '{}')
  userSettings.avatar = avatarUrl
  localStorage.setItem('userSettings', JSON.stringify(userSettings))
}

const loadUnreadCount = async () => {
  if (!userId.value) return

  try {
    const res = await getUnreadCountApi(userId.value)
    if (res.code === 200) {
      unreadCount.value = res.data || 0
    }
  } catch (error) {
    console.error('加载未读通知失败', error)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN')
}

onMounted(() => {
  loadProfile()
  loadFavorites()
  loadUnreadCount()
  loadSettings()
})
</script>

<style scoped>
.profile-container {
  padding: 20px;
}

.user-card {
  text-align: center;
}

.avatar-section {
  margin-bottom: 20px;
}

.user-info-section h3 {
  margin: 10px 0 5px;
  font-size: 20px;
  color: #303133;
}

.user-id {
  color: #909399;
  font-size: 14px;
  margin-bottom: 10px;
}

.quick-entries {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.entry-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 15px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s;
  background-color: #F5F7FA;
}

.entry-item:hover {
  background-color: #ECF5FF;
  transform: translateY(-2px);
}

.entry-item span {
  font-size: 14px;
  color: #606266;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>