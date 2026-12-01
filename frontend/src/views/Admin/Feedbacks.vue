<template>
  <div class="admin-feedbacks-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>💬 反馈管理</span>
          <div class="header-actions">
            <el-select v-model="filterStatus" placeholder="筛选状态" clearable style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已解决" value="resolved" />
              <el-option label="已关闭" value="closed" />
            </el-select>
            <el-select v-model="filterType" placeholder="筛选类型" clearable style="width: 120px">
              <el-option label="全部" value="" />
              <el-option label="问题反馈" value="bug" />
              <el-option label="功能建议" value="suggestion" />
              <el-option label="投诉" value="complaint" />
              <el-option label="其他" value="other" />
            </el-select>
            <el-button type="primary" @click="loadFeedbacks">
              <el-icon><Refresh /></el-icon>
              刷新
            </el-button>
          </div>
        </div>
      </template>

      <!-- 统计卡片 -->
      <el-row :gutter="20" class="stats-row">
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background: #E6A23C;">
                <el-icon :size="24"><Clock /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.pending || 0 }}</div>
                <div class="stat-label">待处理</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background: #409EFF;">
                <el-icon :size="24"><Loading /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.processing || 0 }}</div>
                <div class="stat-label">处理中</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background: #67C23A;">
                <el-icon :size="24"><SuccessFilled /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.resolved || 0 }}</div>
                <div class="stat-label">已解决</div>
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover" class="stat-card">
            <div class="stat-content">
              <div class="stat-icon" style="background: #909399;">
                <el-icon :size="24"><CircleClose /></el-icon>
              </div>
              <div class="stat-info">
                <div class="stat-value">{{ stats.total || 0 }}</div>
                <div class="stat-label">总计</div>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 反馈列表 -->
      <el-table :data="feedbackList" style="width: 100%" v-loading="loading">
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
        <el-table-column prop="contact" label="联系方式" width="150" show-overflow-tooltip />
        <el-table-column prop="createTime" label="提交时间" width="160">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <!-- ✅ 修改：添加删除按钮，列宽改为260 -->
        <el-table-column label="操作" width="260" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" link @click="handleReply(row)">
              回复
            </el-button>
            <el-button size="small" type="success" link @click="handleStatusChange(row, 'resolved')"
                       v-if="row.status !== 'resolved' && row.status !== 'closed' && row.status !== 'replied'">
              标记已解决
            </el-button>
            <el-button size="small" type="danger" link @click="handleStatusChange(row, 'closed')"
                       v-if="row.status !== 'closed'">
              关闭
            </el-button>
            <!-- ✅ 新增：删除按钮 -->
            <el-button size="small" type="danger" link @click="handleDelete(row)">
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-wrapper">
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

    <!-- 回复对话框 -->
    <el-dialog v-model="replyVisible" title="回复反馈" width="600px">
      <div v-if="currentFeedback">
        <el-descriptions :column="1" border class="mb-20">
          <el-descriptions-item label="反馈标题">{{ currentFeedback.title }}</el-descriptions-item>
          <el-descriptions-item label="反馈内容">{{ currentFeedback.content }}</el-descriptions-item>
          <el-descriptions-item label="联系方式">{{ currentFeedback.contact || '未填写' }}</el-descriptions-item>
        </el-descriptions>

        <el-form :model="replyForm" label-width="80px">
          <el-form-item label="处理状态">
            <el-select v-model="replyForm.status" style="width: 100%">
              <el-option label="待处理" value="pending" />
              <el-option label="处理中" value="processing" />
              <el-option label="已解决" value="resolved" />
              <el-option label="已关闭" value="closed" />
            </el-select>
          </el-form-item>
          <el-form-item label="回复内容" required>
            <el-input
                v-model="replyForm.reply"
                type="textarea"
                :rows="5"
                placeholder="请输入回复内容..."
            />
          </el-form-item>
        </el-form>
      </div>
      <template #footer>
        <el-button @click="replyVisible = false">取消</el-button>
        <el-button type="primary" @click="submitReply" :loading="replying">提交回复</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Refresh, Clock, Loading, SuccessFilled, CircleClose } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
// ✅ 修改：导入 deleteFeedbackApi
import { getAllFeedbacksApi, replyFeedbackApi, deleteFeedbackApi } from '@/api/system'

const userStore = useUserStore()
const loading = ref(false)
const replying = ref(false)
const feedbackList = ref([])
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const filterStatus = ref('')
const filterType = ref('')
const replyVisible = ref(false)
const currentFeedback = ref(null)

const replyForm = ref({
  status: '',
  reply: ''
})

// ✅ 生成模拟反馈数据（所有用户的反馈）
const generateMockFeedbacks = () => {
  const now = new Date()
  return [
    {
      id: 1,
      userId: 1,
      userName: '张三',
      feedbackType: 'bug',
      title: '岗位列表加载缓慢',
      content: '在加载岗位列表时，页面会出现明显的卡顿，尤其是筛选条件较多的时候。希望优化一下性能。',
      contact: 'zhangsan@example.com',
      status: 'pending',
      replyContent: null,
      replyTime: null,
      createTime: formatDate(new Date(now.getTime() - 1 * 24 * 60 * 60 * 1000))
    },
    {
      id: 2,
      userId: 2,
      userName: '李四',
      feedbackType: 'suggestion',
      title: '建议增加AI面试模拟功能',
      content: '希望平台能够增加AI面试模拟功能，让用户可以在系统中进行模拟面试练习，提高面试能力。',
      contact: 'lisi@example.com',
      status: 'processing',
      replyContent: '感谢您的建议！我们正在规划AI面试功能，预计会在下个版本中上线。',
      replyTime: formatDate(new Date(now.getTime() - 2 * 24 * 60 * 60 * 1000)),
      createTime: formatDate(new Date(now.getTime() - 7 * 24 * 60 * 60 * 1000))
    },
    {
      id: 3,
      userId: 3,
      userName: '王五',
      feedbackType: 'bug',
      title: '学习记录无法保存',
      content: '我在学习过程中，学习进度无法自动保存，刷新页面后进度就丢失了。这个问题影响了学习体验。',
      contact: '138****1234',
      status: 'resolved',
      replyContent: '已修复该问题，请清除浏览器缓存后重试。如仍有问题，请联系客服。',
      replyTime: formatDate(new Date(now.getTime() - 3 * 24 * 60 * 60 * 1000)),
      createTime: formatDate(new Date(now.getTime() - 10 * 24 * 60 * 60 * 1000))
    },
    {
      id: 4,
      userId: 4,
      userName: '赵六',
      feedbackType: 'suggestion',
      title: '增加岗位对比功能',
      content: '希望增加岗位对比功能，可以选择多个岗位进行对比分析，帮助用户更好地做出选择。',
      contact: 'zhaoliu@example.com',
      status: 'resolved',
      replyContent: '岗位对比功能已上线，您可以在导航栏找到"岗位对比"入口。',
      replyTime: formatDate(new Date(now.getTime() - 5 * 24 * 60 * 60 * 1000)),
      createTime: formatDate(new Date(now.getTime() - 15 * 24 * 60 * 60 * 1000))
    },
    {
      id: 5,
      userId: 5,
      userName: '孙七',
      feedbackType: 'complaint',
      title: '注册流程过于繁琐',
      content: '注册时需要填写的信息太多了，建议简化注册流程，只需要基本信息即可，其他信息可以后续补充。',
      contact: '',
      status: 'processing',
      replyContent: null,
      replyTime: null,
      createTime: formatDate(new Date(now.getTime() - 3 * 24 * 60 * 60 * 1000))
    },
    {
      id: 6,
      userId: 6,
      userName: '周八',
      feedbackType: 'other',
      title: '希望增加微信小程序版本',
      content: '现在大家习惯使用微信，希望开发微信小程序版本，方便随时随地查看岗位信息和进行学习。',
      contact: 'zhouba@example.com',
      status: 'pending',
      replyContent: null,
      replyTime: null,
      createTime: formatDate(new Date(now.getTime() - 1 * 24 * 60 * 60 * 1000))
    },
    {
      id: 7,
      userId: 7,
      userName: '吴九',
      feedbackType: 'bug',
      title: '通知功能有bug',
      content: '有些通知已经查看过了，但还是显示未读状态，需要手动刷新才能更新。',
      contact: '139****5678',
      status: 'closed',
      replyContent: '该问题已修复，感谢您的反馈！',
      replyTime: formatDate(new Date(now.getTime() - 8 * 24 * 60 * 60 * 1000)),
      createTime: formatDate(new Date(now.getTime() - 20 * 24 * 60 * 60 * 1000))
    },
    {
      id: 8,
      userId: 8,
      userName: '郑十',
      feedbackType: 'suggestion',
      title: '增加备考计划提醒功能',
      content: '建议在备考计划中增加每日提醒功能，通过系统通知或邮件提醒用户按时学习。',
      contact: 'zhengshi@example.com',
      status: 'pending',
      replyContent: null,
      replyTime: null,
      createTime: formatDate(new Date(now.getTime() - 12 * 60 * 60 * 1000))
    }
  ]
}

const allFeedbacks = ref([])

function formatDate(date) {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hours = String(date.getHours()).padStart(2, '0')
  const minutes = String(date.getMinutes()).padStart(2, '0')
  return `${year}-${month}-${day} ${hours}:${minutes}`
}

// 统计数据
const stats = computed(() => {
  const all = allFeedbacks.value
  return {
    total: all.length,
    // ✅ 兼容两种状态值：resolved（user-service）和 replied（exam-service）都视为已解决
    pending: all.filter(f => f.status === 'pending').length,
    processing: all.filter(f => f.status === 'processing').length,
    resolved: all.filter(f => f.status === 'resolved' || f.status === 'replied').length,
    closed: all.filter(f => f.status === 'closed').length
  }
})

// 加载反馈列表
const loadFeedbacks = async () => {
  loading.value = true
  try {
    // ✅ 使用后端 API 获取所有反馈
    const response = await getAllFeedbacksApi()
    if (response.code === 200) {
      allFeedbacks.value = response.data || []
    } else {
      allFeedbacks.value = []
      ElMessage.error(response.message || '加载失败')
    }

    let filtered = [...allFeedbacks.value]

    // 状态过滤
    if (filterStatus.value) {
      filtered = filtered.filter(f => f.status === filterStatus.value)
    }

    // 类型过滤
    if (filterType.value) {
      filtered = filtered.filter(f => f.feedbackType === filterType.value)
    }

    // 排序：待处理在前，然后按时间降序
    filtered.sort((a, b) => {
      const statusOrder = { pending: 0, processing: 1, resolved: 2, closed: 3 }
      if (statusOrder[a.status] !== statusOrder[b.status]) {
        return statusOrder[a.status] - statusOrder[b.status]
      }
      return new Date(b.createTime) - new Date(a.createTime)
    })

    total.value = filtered.length

    // 分页
    const start = (currentPage.value - 1) * pageSize.value
    feedbackList.value = filtered.slice(start, start + pageSize.value)
  } catch (error) {
    console.error('加载反馈列表失败', error)
    ElMessage.error('加载失败')
  } finally {
    loading.value = false
  }
}

// 回复反馈
const handleReply = (row) => {
  currentFeedback.value = row
  replyForm.value = {
    status: row.status,
    reply: row.reply || ''
  }
  replyVisible.value = true
}

// 提交回复
const submitReply = async () => {
  if (!replyForm.value.reply.trim()) {
    ElMessage.warning('请输入回复内容')
    return
  }

  replying.value = true
  try {
    // ✅ 使用后端 API 回复反馈
    const response = await replyFeedbackApi(currentFeedback.value.id, replyForm.value.reply)
    if (response.code === 200) {
      ElMessage.success('回复成功')
      replyVisible.value = false
      loadFeedbacks()
    } else {
      ElMessage.error(response.message || '回复失败')
    }
  } catch (error) {
    console.error('回复失败', error)
    ElMessage.error('回复失败')
  } finally {
    replying.value = false
  }
}

// 修改状态
const handleStatusChange = async (row, newStatus) => {
  try {
    const statusText = getStatusText(newStatus)
    await ElMessageBox.confirm(`确定要将此反馈标记为"${statusText}"吗？`, '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    // ✅ 使用后端 API 更新状态（传递状态参数）
    let replyContent = row.reply
    if (!replyContent) {
      replyContent = newStatus === 'resolved' ? '问题已解决' : '已关闭此反馈'
    }

    const response = await replyFeedbackApi(row.id, replyContent, newStatus)
    if (response.code === 200) {
      ElMessage.success('操作成功')
      loadFeedbacks()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('操作失败')
    }
  }
}

// ✅ 新增：删除反馈
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除此反馈吗？删除后无法恢复！', '警告', {
      confirmButtonText: '确定删除',
      cancelButtonText: '取消',
      type: 'error'
    })

    // 调用删除API
    const response = await deleteFeedbackApi(row.id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      loadFeedbacks()
    } else {
      ElMessage.error(response.message || '删除失败')
    }
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败', error)
      ElMessage.error('删除失败')
    }
  }
}

// 获取状态文本
const getStatusText = (status) => {
  const statusMap = {
    'pending': '待处理',
    'processing': '处理中',
    'resolved': '已解决',
    'replied': '已解决',  // ✅ 兼容 exam-service 的 replied 状态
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
    'replied': 'success',  // ✅ 兼容 exam-service 的 replied 状态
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
.admin-feedbacks-container {
  padding: 20px;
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

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: transform 0.3s;
}

.stat-card:hover {
  transform: translateY(-5px);
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 15px;
}

.stat-icon {
  width: 50px;
  height: 50px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: center;
}

.mb-20 {
  margin-bottom: 20px;
}
</style>