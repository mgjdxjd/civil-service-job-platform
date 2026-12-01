<template>
  <div class="notice-detail-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <el-button @click="goBack" link>← 返回列表</el-button>
          <span>📢 公告详情</span>
        </div>
      </template>

      <div v-if="loading" class="loading-box">加载中...</div>
      <div v-else-if="!notice" class="empty-box">公告不存在或已删除</div>

      <div v-else class="notice-detail">
        <div class="detail-header">
          <h2>{{ notice.title }}</h2>
          <div class="header-tags">
            <el-tag :type="getTypeColor(notice.type)">{{ getTypeText(notice.type) }}</el-tag>
            <el-tag v-if="notice.isTop" type="danger">置顶</el-tag>
          </div>
          <span class="publish-time">{{ notice.publishTime || notice.createTime }}</span>
        </div>

        <div class="detail-content">{{ notice.content || '暂无详细内容' }}</div>

        <div class="detail-footer">
          <span>发布人：{{ notice.publisher || '系统管理员' }}</span>
          <span>浏览：{{ notice.viewCount || 0 }}次</span>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useRouter, useRoute } from 'vue-router'
import { getExamNoticesApi } from '@/api/exam'

const router = useRouter()
const route = useRoute()
const loading = ref(false)
const notice = ref(null)

const goBack = () => {
  router.push('/notices')
}

const getTypeText = (type) => {
  const typeMap = { 'exam': '考试公告', 'policy': '政策文件', 'system': '系统通知' }
  return typeMap[type] || type
}

const getTypeColor = (type) => {
  const colorMap = { 'exam': 'primary', 'policy': 'success', 'system': 'warning' }
  return colorMap[type] || 'info'
}

const fetchNotice = async () => {
  const id = route.params.id
  if (!id) {
    ElMessage.error('公告ID不存在')
    return
  }

  loading.value = true
  try {
    const res = await getExamNoticesApi({ limit: 100 })
    if (res.code === 200 && res.data) {
      notice.value = res.data.find(n => n.id === parseInt(id))
      if (!notice.value) {
        ElMessage.warning('公告不存在')
      }
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('加载公告详情失败')
  } finally {
    loading.value = false
  }
}

onMounted(fetchNotice)
</script>

<style scoped>
.notice-detail-container { padding: 20px; }
.card-header { display: flex; align-items: center; gap: 15px; }
.loading-box, .empty-box { text-align: center; padding: 40px; color: #909399; }
.notice-detail { line-height: 1.8; }
.detail-header { margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #eee; }
.detail-header h2 { margin-bottom: 10px; font-size: 18px; }
.header-tags { display: flex; gap: 8px; margin-bottom: 10px; }
.publish-time { color: #909399; font-size: 14px; }
.detail-content { margin-bottom: 20px; text-indent: 2em; font-size: 15px; }
.detail-footer { display: flex; justify-content: space-between; color: #909399; font-size: 14px; padding-top: 15px; border-top: 1px solid #eee; }
</style>