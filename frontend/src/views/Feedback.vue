<template>
  <div class="feedback-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>💬 意见反馈</span>
          <el-button type="primary" @click="showFeedbackDialog">
            <el-icon><EditPen /></el-icon>
            提交反馈
          </el-button>
        </div>
      </template>

      <el-empty v-if="feedbacks.length === 0" description="暂无反馈记录" />

      <el-table v-else :data="feedbacks" style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
        <el-table-column prop="feedbackType" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small">{{ getTypeText(row.feedbackType) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="viewDetail(row)">
              查看
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-wrapper" v-if="feedbacks.length > 0">
        <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :page-sizes="[10, 20, 50]"
            :total="total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadFeedbacks"
            @current-change="loadFeedbacks"
        />
      </div>
    </el-card>

    <!-- 提交反馈对话框 -->
    <el-dialog v-model="dialogVisible" title="提交反馈" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="反馈类型" prop="feedbackType">
          <el-select v-model="form.feedbackType" placeholder="请选择反馈类型" style="width: 100%">
            <el-option label="问题反馈" value="bug" />
            <el-option label="功能建议" value="suggestion" />
            <el-option label="投诉" value="complaint" />
            <el-option label="其他" value="other" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入反馈标题" />
        </el-form-item>
        <el-form-item label="反馈内容" prop="content">
          <el-input
              v-model="form.content"
              type="textarea"
              :rows="5"
              placeholder="请详细描述您的问题或建议..."
          />
        </el-form-item>
        <el-form-item label="联系方式">
          <el-input v-model="form.contact" placeholder="手机号或邮箱（可选）" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submitFeedback" :loading="submitting">提交</el-button>
      </template>
    </el-dialog>

    <!-- 查看详情对话框 -->
    <el-dialog v-model="detailVisible" title="反馈详情" width="600px">
      <div v-if="currentFeedback">
        <el-descriptions :column="1" border>
          <el-descriptions-item label="反馈标题">{{ currentFeedback.title }}</el-descriptions-item>
          <el-descriptions-item label="反馈类型">
            <el-tag size="small">{{ getTypeText(currentFeedback.feedbackType) }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="反馈状态">
            <el-tag :type="getStatusType(currentFeedback.status)" size="small">
              {{ getStatusText(currentFeedback.status) }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="反馈内容">{{ currentFeedback.content }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ currentFeedback.contact || '未填写' }}</el-descriptions-item>
          <el-descriptions-item label="提交时间">{{ formatTime(currentFeedback.createTime) }}</el-descriptions-item>
        </el-descriptions>

        <div v-if="currentFeedback.reply" class="reply-section">
          <h4>管理员回复</h4>
          <div class="reply-content">{{ currentFeedback.reply }}</div>
          <div class="reply-time">回复时间：{{ formatTime(currentFeedback.replyTime) }}</div>
        </div>
        <el-empty v-else description="暂无回复" :image-size="80" />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { EditPen } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { submitFeedbackApi, getMyFeedbacksApi } from '@/api/system'

const userStore = useUserStore()
const loading = ref(false)
const submitting = ref(false)
const feedbacks = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const dialogVisible = ref(false)
const detailVisible = ref(false)
const currentFeedback = ref(null)
const formRef = ref(null)

const form = ref({
  feedbackType: 'bug',
  title: '',
  content: '',
  contact: ''
})

const rules = {
  feedbackType: [{ required: true, message: '请选择反馈类型', trigger: 'change' }],
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入反馈内容', trigger: 'blur' }]
}

function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 加载反馈列表
const loadFeedbacks = async () => {
  loading.value = true
  try {
    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.warning('请先登录')
      return
    }

    // ✅ 使用后端 API 获取用户反馈
    const response = await getMyFeedbacksApi(userId)
    if (response.code === 200) {
      feedbacks.value = response.data || []
      total.value = feedbacks.value.length
    } else {
      ElMessage.error(response.message || '加载失败')
    }
  } catch (error) {
    console.error('加载反馈列表失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 显示提交对话框
const showFeedbackDialog = () => {
  form.value = {
    feedbackType: 'bug',
    title: '',
    content: '',
    contact: ''
  }
  dialogVisible.value = true
}

// 提交反馈
const submitFeedback = async () => {
  try {
    await formRef.value.validate()
    submitting.value = true

    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.warning('请先登录')
      return
    }

    // ✅ 使用后端 API 提交反馈
    const response = await submitFeedbackApi({
      userId: userId,
      feedbackType: form.value.feedbackType,
      title: form.value.title,
      content: form.value.content,
      contact: form.value.contact
    })

    if (response.code === 200) {
      ElMessage.success('提交成功')
      dialogVisible.value = false
      loadFeedbacks()
    } else {
      ElMessage.error(response.message || '提交失败')
    }
  } catch (error) {
    if (error !== false) {
      console.error('提交失败', error)
      ElMessage.error('提交失败')
    }
  } finally {
    submitting.value = false
  }
}

// 查看详情
const viewDetail = (row) => {
  currentFeedback.value = row
  detailVisible.value = true
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已解决',
    'closed': '已关闭'
  }
  return statusMap[status] || status
}

// 获取状态类型
const getStatusType = (status) => {
  const typeMap = {
    'pending': 'warning',
    'processing': 'primary',
    'resolved': 'success',
    'closed': 'info'
  }
  return typeMap[status] || ''
}

// 获取类型文本
const getTypeText = (type) => {
  const typeMap = {
    'bug': '问题反馈',
    'suggestion': '功能建议',
    'complaint': '投诉',
    'other': '其他'
  }
  return typeMap[type] || type
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return ''
  return time
}

onMounted(() => {
  loadFeedbacks()
})
</script>

<style scoped>
.feedback-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.reply-section {
  margin-top: 20px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.reply-section h4 {
  margin-bottom: 10px;
  color: #303133;
}

.reply-content {
  line-height: 1.8;
  color: #606266;
  margin-bottom: 10px;
}

.reply-time {
  font-size: 12px;
  color: #909399;
}
</style>