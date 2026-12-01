<template>
  <div class="notices-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>📢 公告通知</span>
          <el-select v-model="queryParams.type" placeholder="公告类型" clearable style="width: 120px">
            <el-option label="全部" value="" />
            <el-option label="考试公告" value="exam" />
            <el-option label="系统通知" value="system" />
            <el-option label="政策解读" value="policy" />
          </el-select>
        </div>
      </template>

      <div v-if="loading" class="loading-box">加载中...</div>
      <el-empty v-else-if="!list.length" description="暂无公告" />

      <div v-else class="notice-list">
        <div v-for="item in list" :key="item.id" class="notice-item" @click="handleView(item)">
          <div class="title">
            <el-tag size="small" :type="getTypeColor(item.type)">
              {{ getTypeText(item.type) }}
            </el-tag>
            <el-tag size="small" :type="item.isTop ? 'danger' : 'info'" v-if="item.isTop">
              置顶
            </el-tag>
            {{ item.title }}
          </div>
          <div class="content">{{ item.content || item.summary || '暂无内容' }}</div>
          <div class="meta">
            <span>📅 {{ item.publishTime || item.createTime }}</span>
            <span> 发布人：{{ item.publisher || '系统管理员' }}</span>
            <span> 浏览：{{ item.viewCount || 0 }}</span>
          </div>
        </div>
      </div>

      <div class="pagination-wrapper" v-if="list.length > 0">
        <el-pagination
            v-model:current-page="currentPage"
            :page-size="pageSize"
            :total="total"
            layout="total, prev, pager, next"
            @current-change="handlePageChange"
        />
      </div>
    </el-card>

    <el-dialog v-model="detailVisible" :title="currentNotice.title" width="700px">
      <div class="notice-detail">
        <div class="detail-header">
          <el-tag :type="getTypeColor(currentNotice.type)">{{ getTypeText(currentNotice.type) }}</el-tag>
          <span class="publish-time">{{ currentNotice.publishTime || currentNotice.createTime }}</span>
        </div>
        <div class="detail-content">{{ currentNotice.content || '暂无详细内容' }}</div>
        <div class="detail-footer">
          <span>发布人：{{ currentNotice.publisher || '系统管理员' }}</span>
          <span>浏览：{{ currentNotice.viewCount || 0 }}次</span>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { getExamNoticesApi } from '@/api/exam'

const loading = ref(false)
const list = ref([])
const queryParams = reactive({ type: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const detailVisible = ref(false)
const currentNotice = ref({})

function formatDate(dateStr) {
  if (!dateStr) return ''
  const date = new Date(dateStr)
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

const fetchData = async () => {
  loading.value = true
  try {
    const res = await getExamNoticesApi({ type: queryParams.type, limit: 100 })
    if (res.code === 200 && res.data) {
      let filtered = [...res.data]

      if (queryParams.type) {
        filtered = filtered.filter(n => n.type === queryParams.type)
      }

      filtered.sort((a, b) => {
        if (a.isTop && !b.isTop) return -1
        if (!a.isTop && b.isTop) return 1
        return new Date(b.publishTime || b.createTime || 0) - new Date(a.publishTime || a.createTime || 0)
      })

      total.value = filtered.length
      const start = (currentPage.value - 1) * pageSize.value
      list.value = filtered.slice(start, start + pageSize.value)
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('加载公告失败')
  } finally {
    loading.value = false
  }
}

watch(() => queryParams.type, () => {
  currentPage.value = 1
  fetchData()
})

const handlePageChange = (page) => {
  currentPage.value = page
  fetchData()
}

const getTypeText = (type) => {
  const typeMap = { 'exam': '考试公告', 'policy': '政策文件', 'system': '系统通知' }
  return typeMap[type] || type
}

const getTypeColor = (type) => {
  const colorMap = { 'exam': 'primary', 'policy': 'success', 'system': 'warning' }
  return colorMap[type] || 'info'
}

const handleView = (item) => {
  currentNotice.value = item
  detailVisible.value = true
}

onMounted(fetchData)
</script>

<style scoped>
.notices-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.loading-box { text-align: center; padding: 40px; color: #909399; }
.notice-list { max-height: 600px; overflow-y: auto; }
.notice-item { padding: 20px; border-bottom: 1px solid #eee; cursor: pointer; transition: 0.3s; }
.notice-item:hover { background: #f5f7fa; }
.title { font-weight: bold; margin-bottom: 10px; display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.content { color: #606266; font-size: 14px; margin-bottom: 10px; line-height: 1.6; display: -webkit-box; -webkit-line-clamp: 2; -webkit-box-orient: vertical; overflow: hidden; }
.meta { color: #999; font-size: 12px; display: flex; gap: 20px; flex-wrap: wrap; }
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: center; }
.notice-detail { line-height: 1.8; }
.detail-header { display: flex; align-items: center; gap: 15px; margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #eee; }
.publish-time { color: #909399; font-size: 14px; }
.detail-content { margin-bottom: 20px; text-indent: 2em; }
.detail-footer { display: flex; justify-content: space-between; color: #909399; font-size: 14px; padding-top: 15px; border-top: 1px solid #eee; }
</style>