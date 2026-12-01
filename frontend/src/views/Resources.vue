<template>
  <div class="resources-container">
    <!-- 搜索栏 -->
    <el-card class="search-card">
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="关键词">
          <el-input v-model="searchForm.keyword" placeholder="搜索资源名称、描述" clearable />
        </el-form-item>
        <el-form-item label="资源类型">
          <el-select v-model="searchForm.type" placeholder="全部类型" clearable style="width: 150px">
            <el-option label="文档" value="document" />
            <el-option label="视频" value="video" />
            <el-option label="试题" value="question" />
            <el-option label="课程" value="course" />
            <el-option label="网页" value="webpage" />
          </el-select>
        </el-form-item>
        <el-form-item label="考试类型">
          <el-select v-model="searchForm.examType" placeholder="全部考试" clearable style="width: 150px">
            <el-option label="国考" value="国考" />
            <el-option label="省考" value="省考" />
            <el-option label="事业单位" value="事业单位" />
            <el-option label="三支一扶" value="三支一扶" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- Tab切换 -->
    <el-card style="margin-top: 20px;">
      <el-tabs v-model="activeTab" @tab-change="loadResources">
        <el-tab-pane label="热门资源" name="hot" />
        <el-tab-pane label="最新资源" name="latest" />
        <el-tab-pane label="全部资源" name="all" />
      </el-tabs>

      <el-empty v-if="!loading && resources.length === 0" description="暂无资源" />

      <el-row :gutter="20" v-else>
        <el-col :span="6" v-for="resource in resources" :key="resource.id">
          <el-card shadow="hover" class="resource-card" @click="viewDetail(resource)">
            <div class="resource-header">
              <el-tag :type="getTypeTag(resource.type)" size="small">{{ getTypeText(resource.type) }}</el-tag>
              <el-tag v-if="resource.status === 'published'" type="success" size="small">已发布</el-tag>
            </div>
            <h3 class="resource-title">{{ resource.title }}</h3>
            <p class="resource-desc">{{ resource.description || '暂无描述' }}</p>
            <div class="resource-meta">
              <span><el-icon><Document /></el-icon> {{ resource.subject || '综合' }}</span>
              <span><el-icon><Link v-if="resource.type === 'webpage'" /><Download v-else /></el-icon> {{ resource.downloadCount || 0 }}次{{ resource.type === 'webpage' ? '访问' : '下载' }}</span>
            </div>
            <div class="resource-footer">
              <span class="file-size">{{ resource.type === 'webpage' ? ' 网页链接' : formatFileSize(resource.fileSize) }}</span>
              <div class="action-buttons">
                <!-- ✅ 收藏按钮 -->
                <el-button
                    size="small"
                    :type="isFavorited(resource.id) ? 'warning' : 'default'"
                    :icon="StarFilled"
                    circle
                    @click.stop="toggleFavorite(resource)"
                    :title="isFavorited(resource.id) ? '取消收藏' : '收藏'"
                />
                <el-button size="small" type="primary" @click.stop="openResource(resource)">
                  <el-icon><View /></el-icon>
                  {{ resource.type === 'webpage' ? '打开网页' : '下载/打开' }}
                </el-button>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-pagination
          v-if="activeTab === 'all'"
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[8, 16, 24]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadResources"
          @current-change="loadResources"
          style="margin-top: 20px; justify-content: center"
      />
    </el-card>

    <!-- 资源详情对话框 -->
    <el-dialog title="资源详情" v-model="detailVisible" width="600px">
      <div v-if="currentResource" class="resource-detail">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="资源标题">{{ currentResource.title }}</el-descriptions-item>
          <el-descriptions-item label="资源类型">
            <el-tag :type="getTypeTag(currentResource.type)">{{ getTypeText(currentResource.type) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="考试类型">{{ currentResource.examType }}</el-descriptions-item>
          <el-descriptions-item label="科目">{{ currentResource.subject || '综合' }}</el-descriptions-item>
          <el-descriptions-item label="文件大小">
            {{ currentResource.type === 'webpage' ? '-' : formatFileSize(currentResource.fileSize) }}
          </el-descriptions-item>
          <el-descriptions-item label="访问次数">{{ currentResource.downloadCount || 0 }}</el-descriptions-item>
          <el-descriptions-item label="上传时间">{{ formatTime(currentResource.createTime) }}</el-descriptions-item>
          <el-descriptions-item label="资源描述">{{ currentResource.description || '暂无描述' }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="currentResource.filePath" class="file-info">
          <el-divider />
          <h4>{{ currentResource.type === 'webpage' ? ' 网页链接' : ' 文件信息' }}</h4>
          <p>{{ currentResource.type === 'webpage' ? '链接地址:' : '文件路径:' }} {{ currentResource.filePath }}</p>
          <div class="dialog-actions">
            <el-button type="primary" @click="openResource(currentResource)">
              <el-icon><View /></el-icon>
              {{ currentResource.type === 'webpage' ? '打开网页' : '打开/查看文件' }}
            </el-button>
            <el-button
                :type="isFavorited(currentResource.id) ? 'warning' : 'default'"
                @click="toggleFavorite(currentResource)"
            >
              <el-icon><StarFilled /></el-icon>
              {{ isFavorited(currentResource.id) ? '取消收藏' : '收藏' }}
            </el-button>
          </div>
        </div>
      </div>
      <template #footer>
        <el-button @click="detailVisible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { Search, Document, Download, View, Link, StarFilled } from '@element-plus/icons-vue'
import {
  getResourceListApi,
  getHotResourcesApi,
  getLatestResourcesApi
} from '@/api/exam'
import { addFavoriteApi, removeFavoriteApi, getFavoritesApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const loading = ref(false)
const activeTab = ref('hot')
const resources = ref([])
const detailVisible = ref(false)
const currentResource = ref(null)
const favorites = ref([])

const searchForm = reactive({
  keyword: '',
  type: '',
  examType: ''
})

const currentPage = ref(1)
const pageSize = ref(8)
const total = ref(0)

// 获取当前用户ID
const getUserId = () => {
  return userStore.userInfo?.id || userStore.userId
}

// ✅ 加载真实资源数据
const loadResources = async () => {
  loading.value = true
  try {
    let res

    if (activeTab.value === 'hot') {
      // 获取热门资源
      res = await getHotResourcesApi({ limit: 20 })
      resources.value = res.data || []
    } else if (activeTab.value === 'latest') {
      // 获取最新资源
      res = await getLatestResourcesApi({ limit: 20 })
      resources.value = res.data || []
    } else {
      // 分页查询所有资源
      const params = {
        pageNum: currentPage.value,
        pageSize: pageSize.value
      }

      if (searchForm.keyword) {
        params.keyword = searchForm.keyword
      }
      if (searchForm.type) {
        params.type = searchForm.type
      }
      if (searchForm.examType) {
        params.examType = searchForm.examType
      }

      res = await getResourceListApi(params)

      if (res.data && res.data.records) {
        resources.value = res.data.records || []
        total.value = res.data.total || 0
      } else if (Array.isArray(res.data)) {
        resources.value = res.data
        total.value = res.data.length
      }
    }

    // 加载收藏列表
    await loadFavorites()
  } catch (error) {
    console.error('加载资源失败:', error)
    ElMessage.error('加载资源失败')
  } finally {
    loading.value = false
  }
}

// ✅ 加载收藏列表
const loadFavorites = async () => {
  const userId = getUserId()
  if (!userId) return

  try {
    const res = await getFavoritesApi(userId, 'resource')
    if (res.code === 200) {
      favorites.value = res.data || []
    }
  } catch (error) {
    console.error('加载收藏列表失败:', error)
  }
}

// ✅ 检查资源是否已收藏
const isFavorited = (resourceId) => {
  return favorites.value.some(fav => fav.resourceId === resourceId)
}

// ✅ 切换收藏状态
const toggleFavorite = async (resource) => {
  const userId = getUserId()
  if (!userId) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    if (isFavorited(resource.id)) {
      // 取消收藏
      await removeFavoriteApi(userId, null, resource.id)
      ElMessage.success('取消收藏成功')
    } else {
      // 添加收藏
      await addFavoriteApi({
        userId: userId,
        resourceId: resource.id,
        resourceTitle: resource.title,
        favoriteType: 'resource'
      })
      ElMessage.success('收藏成功')
    }

    // 重新加载收藏列表
    await loadFavorites()
  } catch (error) {
    console.error('收藏操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// 搜索
const handleSearch = () => {
  activeTab.value = 'all'
  currentPage.value = 1
  loadResources()
}

// 重置搜索
const resetSearch = () => {
  searchForm.keyword = ''
  searchForm.type = ''
  searchForm.examType = ''
  activeTab.value = 'hot'
  loadResources()
}

// 查看详情
const viewDetail = (resource) => {
  currentResource.value = resource
  detailVisible.value = true
}

// ✅ 打开资源（支持文件和网页）
const openResource = async (resource) => {
  if (!resource) return

  try {
    // 调用后端API增加访问/下载次数
    await fetch(`/api/exam/resource/download/${resource.id}`, {
      method: 'PUT',
      headers: {
        'Authorization': `Bearer ${localStorage.getItem('token')}`
      }
    })

    // 打开资源
    if (resource.type === 'webpage') {
      // 网页类型：直接在新标签页打开
      window.open(resource.filePath, '_blank')
      ElMessage.success('正在打开网页: ' + resource.title)
    } else {
      // 文件类型：根据扩展名判断预览或下载
      openFile(resource)
      ElMessage.success(`开始下载: ${resource.title}`)
    }
  } catch (error) {
    console.error('操作失败:', error)
    ElMessage.error('操作失败')
  }
}

// ✅ 打开/预览文件
const openFile = (resource) => {
  if (!resource.filePath) {
    ElMessage.warning('该资源没有文件链接')
    return
  }

  // 获取文件扩展名
  const ext = resource.filePath.split('.').pop().toLowerCase()

  // 可预览的文件类型
  const previewableExts = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'pdf']

  if (previewableExts.includes(ext)) {
    // 图片、PDF直接在新窗口打开
    window.open(resource.filePath, '_blank')
    ElMessage.success('正在打开: ' + resource.title)
  } else {
    // 其他文件触发下载
    const link = document.createElement('a')
    link.href = resource.filePath
    link.download = resource.title + '.' + ext
    link.target = '_blank'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    ElMessage.success('开始下载: ' + resource.title)
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 格式化文件大小
const formatFileSize = (bytes) => {
  if (!bytes) return '-'
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(2) + ' KB'
  if (bytes < 1024 * 1024 * 1024) return (bytes / 1024 / 1024).toFixed(2) + ' MB'
  return (bytes / 1024 / 1024 / 1024).toFixed(2) + ' GB'
}

// 获取类型标签
const getTypeTag = (type) => {
  const map = {
    'document': 'primary',
    'video': 'success',
    'question': 'warning',
    'course': 'danger',
    'webpage': 'info'
  }
  return map[type] || 'info'
}

// 获取类型文本
const getTypeText = (type) => {
  const map = {
    'document': '文档',
    'video': '视频',
    'question': '试题',
    'course': '课程',
    'webpage': '网页'
  }
  return map[type] || type
}

onMounted(() => {
  loadResources()
})
</script>

<style scoped>
.resources-container {
  padding: 20px;
}

.search-card {
  margin-bottom: 20px;
}

.search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.resource-card {
  margin-bottom: 20px;
  cursor: pointer;
  transition: all 0.3s;
  height: 280px;
  display: flex;
  flex-direction: column;
}

.resource-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.resource-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.resource-title {
  font-size: 16px;
  font-weight: bold;
  color: #303133;
  margin: 10px 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.resource-desc {
  font-size: 14px;
  color: #909399;
  margin: 10px 0;
  height: 40px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.resource-meta {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: #606266;
  margin: 10px 0;
}

.resource-meta span {
  display: flex;
  align-items: center;
  gap: 5px;
}

.resource-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  padding-top: 10px;
  border-top: 1px solid #ebeef5;
}

.file-size {
  font-size: 12px;
  color: #909399;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.resource-detail {
  padding: 10px;
}

.file-info {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.file-info h4 {
  margin: 0 0 10px 0;
  color: #303133;
}

.file-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #606266;
  word-break: break-all;
}

.dialog-actions {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}
</style>
