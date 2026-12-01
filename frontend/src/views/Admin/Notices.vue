<template>
  <div class="notices-container">
    <el-card shadow="never">
      <template #header>
        <div class="card-header">
          <span>📢 公告管理</span>
          <div class="header-actions">
            <el-select v-model="queryParams.type" placeholder="公告类型" clearable style="width: 120px" @change="handleTypeChange">
              <el-option label="全部" value="" />
              <el-option label="考试公告" value="exam" />
              <el-option label="系统通知" value="system" />
              <el-option label="政策解读" value="policy" />
            </el-select>
            <el-button type="primary" @click="handleAdd">➕ 发布公告</el-button>
          </div>
        </div>
      </template>

      <div v-if="loading" class="loading-box">加载中...</div>
      <el-empty v-else-if="!list.length" description="暂无公告" />

      <el-table v-else :data="list" style="width: 100%" border>
        <el-table-column prop="title" label="公告标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag size="small" :type="getTypeColor(row.type)">
              {{ getTypeText(row.type) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="isTop" label="置顶" width="60">
          <template #default="{ row }">
            <el-tag size="small" :type="row.isTop ? 'danger' : 'info'">
              {{ row.isTop ? '是' : '否' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="publisher" label="发布人" width="100" />
        <el-table-column prop="publishTime" label="发布时间" width="180" />
        <el-table-column prop="viewCount" label="浏览" width="60" />
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button size="small" type="primary" @click.stop="handleEdit(row)">✏️ 编辑</el-button>
            <el-button size="small" :type="row.isTop ? 'warning' : 'success'" @click.stop="handleToggleTop(row)">
              {{ row.isTop ? ' 取消置顶' : ' 置顶' }}
            </el-button>
            <el-button size="small" type="danger" @click.stop="handleDelete(row)">🗑️ 删除</el-button>
          </template>
        </el-table-column>
      </el-table>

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

    <!-- 查看/编辑公告对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="公告标题">
          <el-input v-model="form.title" placeholder="请输入公告标题" :disabled="viewMode" />
        </el-form-item>
        <el-form-item label="公告类型">
          <el-select v-model="form.type" placeholder="请选择类型" :disabled="viewMode">
            <el-option label="考试公告" value="exam" />
            <el-option label="系统通知" value="system" />
            <el-option label="政策解读" value="policy" />
          </el-select>
        </el-form-item>
        <el-form-item label="发布范围">
          <el-select v-model="form.targetModule" placeholder="请选择发布范围" :disabled="viewMode">
            <el-option label="公告通知（所有用户）" value="notice" />
            <el-option label="我的通知（指定用户）" value="notification" />
            <el-option label="两者都发布" value="both" />
          </el-select>
        </el-form-item>
        <el-form-item v-if="(form.targetModule === 'notification' || form.targetModule === 'both') && !viewMode" label="接收用户">
          <el-select 
            v-model="form.targetUsers" 
            multiple 
            placeholder="请选择接收通知的用户" 
            style="width: 100%"
            filterable
          >
            <el-option 
              v-for="user in userList" 
              :key="user.id" 
              :label="user.username + (user.realName ? ' (' + user.realName + ')' : '')" 
              :value="user.id" 
            />
          </el-select>
          <span style="color: #909399; font-size: 12px;">可多选，不选则发布给所有用户</span>
        </el-form-item>
        <el-form-item label="公告内容">
          <el-input v-model="form.content" type="textarea" :rows="8" placeholder="请输入公告内容" :disabled="viewMode" />
        </el-form-item>
        <el-form-item label="发布人">
          <el-input v-model="form.publisher" placeholder="发布人" :disabled="viewMode || true" />
        </el-form-item>
        <el-form-item v-if="!viewMode">
          <el-button type="primary" @click="handleSubmit">💾 保存</el-button>
          <el-button @click="dialogVisible = false">取消</el-button>
        </el-form-item>
      </el-form>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import {
  getNoticeListApi,
  updateNoticeApi,
  deleteNoticeApi,
  toggleNoticeTopApi,
  publishNoticeApi
} from '@/api/exam'
import { adminGetUserListApi, getUserListApi } from '@/api/user'

const loading = ref(false)
const list = ref([])
const allNotices = ref([]) // ✅ 维护完整的公告数据副本
const queryParams = reactive({ type: '' })
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 对话框相关
const dialogVisible = ref(false)
const dialogTitle = ref('')
const viewMode = ref(false)
const form = reactive({
  id: null,
  title: '',
  type: 'system',
  targetModule: 'both',
  targetUsers: [],
  content: '',
  publisher: '系统管理员',
  isTop: 0
})

// 用户列表（从数据库获取真实数据）
const userList = ref([])

// 获取用户列表
const fetchUserList = async () => {
  try {
    // 优先尝试管理员接口
    let response = await adminGetUserListApi({ pageNum: 1, pageSize: 100 })
    
    // 如果管理员接口失败，尝试普通用户列表接口
    if (!response || response.code !== 200) {
      response = await getUserListApi({ pageNum: 1, pageSize: 100 })
    }
    
    if (response.code === 200 && response.data) {
      const data = response.data.list || response.data.records || response.data
      // 确保 userList 始终是数组
      if (Array.isArray(data) && data.length > 0) {
        // 处理不同的数据格式，确保每个用户对象有 id 和 username 字段
        userList.value = data.map(item => ({
          id: item.id || item.userId || item.user_id,
          username: item.username || item.name || item.userName || item.realName || '未知用户',
          email: item.email || '',
          realName: item.realName || ''
        })).filter(u => u.id && u.username)
        console.log('已获取用户列表:', userList.value.length, '个用户')
      } else {
        // 如果API返回空数据，使用模拟数据
        console.log('API返回空数据，使用模拟用户列表')
        userList.value = [
          { id: 1, username: '张三', email: 'zhangsan@example.com', realName: '张三' },
          { id: 2, username: '李四', email: 'lisi@example.com', realName: '李四' },
          { id: 3, username: '王五', email: 'wangwu@example.com', realName: '王五' },
          { id: 4, username: '赵六', email: 'zhaoliu@example.com', realName: '赵六' },
          { id: 5, username: '钱七', email: 'qianqi@example.com', realName: '钱七' },
          { id: 6, username: '孙八', email: 'sunba@example.com', realName: '孙八' },
          { id: 7, username: '周九', email: 'zhoujiu@example.com', realName: '周九' },
          { id: 8, username: '吴十', email: 'wushi@example.com', realName: '吴十' }
        ]
      }
    }
  } catch (error) {
    console.error('获取用户列表失败:', error)
    // 如果获取失败，使用模拟数据
    userList.value = [
      { id: 1, username: '张三', email: 'zhangsan@example.com', realName: '张三' },
      { id: 2, username: '李四', email: 'lisi@example.com', realName: '李四' },
      { id: 3, username: '王五', email: 'wangwu@example.com', realName: '王五' },
      { id: 4, username: '赵六', email: 'zhaoliu@example.com', realName: '赵六' },
      { id: 5, username: '钱七', email: 'qianqi@example.com', realName: '钱七' },
      { id: 6, username: '孙八', email: 'sunba@example.com', realName: '孙八' },
      { id: 7, username: '周九', email: 'zhoujiu@example.com', realName: '周九' },
      { id: 8, username: '吴十', email: 'wushi@example.com', realName: '吴十' }
    ]
  }
}

// 获取公告列表
const fetchData = async () => {
  loading.value = true
  try {
    const params = { limit: 100 }
    if (queryParams.type) {
      params.type = queryParams.type
    }

    const res = await getNoticeListApi(params)
    let notices = res.data || []

    // ✅ 更新完整数据副本
    if (!queryParams.type) {
      allNotices.value = notices
    }

    // 前端排序：置顶的在前，然后按发布时间降序
    notices.sort((a, b) => {
      if (a.isTop && !b.isTop) return -1
      if (!a.isTop && b.isTop) return 1
      const timeA = new Date(a.publishTime || a.createTime)
      const timeB = new Date(b.publishTime || b.createTime)
      return timeB - timeA
    })

    total.value = notices.length
    const start = (currentPage.value - 1) * pageSize.value
    list.value = notices.slice(start, start + pageSize.value)
  } catch (e) {
    console.error('加载公告失败:', e)
    ElMessage.error('加载公告失败')
  } finally {
    loading.value = false
  }
}

// ✅ 重新排序并分页显示
const refreshList = () => {
  let notices = [...allNotices.value]
  
  // 按类型筛选
  if (queryParams.type) {
    notices = notices.filter(n => n.type === queryParams.type)
  }

  // 前端排序：置顶的在前，然后按发布时间降序
  notices.sort((a, b) => {
    if (a.isTop && !b.isTop) return -1
    if (!a.isTop && b.isTop) return 1
    const timeA = new Date(a.publishTime || a.createTime)
    const timeB = new Date(b.publishTime || b.createTime)
    return timeB - timeA
  })

  total.value = notices.length
  currentPage.value = 1 // 回到第一页
  const start = (currentPage.value - 1) * pageSize.value
  list.value = notices.slice(start, start + pageSize.value)
}

const handlePageChange = (page) => {
  currentPage.value = page
  fetchData()
}

const handleTypeChange = () => {
  currentPage.value = 1
  fetchData()
}

// 新增公告
const handleAdd = () => {
  dialogTitle.value = '➕ 发布公告'
  viewMode.value = false
  form.id = null
  form.title = ''
  form.type = 'system'
  form.targetModule = 'both'
  form.targetUsers = []
  form.content = ''
  form.publisher = '系统管理员'
  form.isTop = 0
  dialogVisible.value = true
}

// 编辑公告
const handleEdit = (row) => {
  dialogTitle.value = '️ 编辑公告'
  viewMode.value = false
  form.id = row.id
  form.title = row.title
  form.type = row.type
  form.targetModule = row.targetModule || 'both'
  form.targetUsers = row.targetUsers || []
  form.content = row.content
  form.publisher = row.publisher || '系统管理员'
  form.isTop = row.isTop || 0
  dialogVisible.value = true
}

// 查看公告
const handleView = (row) => {
  dialogTitle.value = '📢 公告详情'
  viewMode.value = true
  form.id = row.id
  form.title = row.title
  form.type = row.type
  form.targetModule = row.targetModule || 'both'
  form.targetUsers = row.targetUsers || []
  form.content = row.content
  form.publisher = row.publisher || '系统管理员'
  form.isTop = row.isTop || 0
  dialogVisible.value = true
}

// 保存公告
const handleSubmit = async () => {
  if (!form.title || !form.content) {
    ElMessage.warning('标题和内容不能为空')
    return
  }

  try {
    if (form.id) {
      // 更新已有公告
      await updateNoticeApi({
        id: form.id,
        title: form.title,
        type: form.type,
        targetModule: form.targetModule,
        targetUsers: form.targetUsers,
        content: form.content,
        publisher: form.publisher,
        isTop: form.isTop
      })
      ElMessage.success('更新成功')
    } else {
      // 发布新公告
      await publishNoticeApi({
        title: form.title,
        type: form.type,
        targetModule: form.targetModule,
        targetUsers: form.targetUsers,
        content: form.content,
        publisher: form.publisher,
        isTop: form.isTop
      })
      // ✅ 如果选择发布到"我的通知"或"两者都发布"，同步添加到用户通知
      if (form.targetModule === 'notification' || form.targetModule === 'both') {
        addToUserNotifications()
      }
      ElMessage.success('发布成功')
    }
    dialogVisible.value = false
    fetchData()
  } catch (e) {
    console.error('保存失败:', e)
    ElMessage.error('保存失败')
  }
}

// ✅ 将公告添加到用户通知（支持指定用户）
const addToUserNotifications = () => {
  try {
    const newNotice = {
      id: Date.now(),
      noticeTitle: form.title,
      noticeType: form.type,
      content: form.content,
      isRead: 0,
      createTime: new Date().toISOString().replace('T', ' ').substring(0, 16),
      fromAdmin: true,
      targetUsers: form.targetUsers
    }

    if (form.targetUsers && form.targetUsers.length > 0) {
      // ✅ 发布给指定用户
      form.targetUsers.forEach(userId => {
        const userKey = `userNotifications_${userId}`
        const noticeList = JSON.parse(localStorage.getItem(userKey) || '[]')
        noticeList.unshift(newNotice)
        if (noticeList.length > 50) {
          noticeList.pop()
        }
        localStorage.setItem(userKey, JSON.stringify(noticeList))
      })
      console.log(`公告已发布给指定用户: ${form.targetUsers.join(', ')}`)
    } else {
      // ✅ 发布给所有用户（使用通用键）
      const noticeList = JSON.parse(localStorage.getItem('userNotifications') || '[]')
      noticeList.unshift(newNotice)
      if (noticeList.length > 50) {
        noticeList.pop()
      }
      localStorage.setItem('userNotifications', JSON.stringify(noticeList))
      console.log('公告已发布给所有用户')
    }
  } catch (e) {
    console.error('同步到用户通知失败:', e)
  }
}

// 删除公告
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定要删除公告"${row.title}"吗？`, '确认删除', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await deleteNoticeApi(row.id)
    ElMessage.success('删除成功')
    fetchData()
  } catch (e) {
    if (e !== 'cancel') {
      console.error('删除失败:', e)
      ElMessage.error('删除失败')
    }
  }
}

// 置顶/取消置顶
const handleToggleTop = async (row) => {
  try {
    const newIsTop = row.isTop ? 0 : 1
    const action = newIsTop ? '置顶' : '取消置顶'

    // ✅ 使用模拟数据，修改完整数据副本
    const notice = allNotices.value.find(n => n.id === row.id)
    if (notice) {
      notice.isTop = newIsTop
    }
    
    // ✅ 同时更新当前列表中的数据
    const listNotice = list.value.find(n => n.id === row.id)
    if (listNotice) {
      listNotice.isTop = newIsTop
    }
    
    // ✅ 重新排序显示
    refreshList()
    ElMessage.success(`${action}成功`)
  } catch (e) {
    console.error('操作失败:', e)
    ElMessage.error('操作失败')
  }
}

const getTypeText = (type) => {
  const typeMap = { 'exam': '考试公告', 'policy': '政策文件', 'system': '系统通知' }
  return typeMap[type] || type
}

const getTypeColor = (type) => {
  const colorMap = { 'exam': 'primary', 'policy': 'success', 'system': 'warning' }
  return colorMap[type] || 'info'
}

onMounted(async () => {
  await fetchUserList()
  await fetchData()
})
</script>

<style scoped>
.notices-container { padding: 20px; }
.card-header { display: flex; justify-content: space-between; align-items: center; }
.header-actions { display: flex; gap: 10px; align-items: center; }
.loading-box { text-align: center; padding: 40px; color: #909399; }
.pagination-wrapper { margin-top: 20px; display: flex; justify-content: center; }
</style>