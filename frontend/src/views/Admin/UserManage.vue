<template>
  <div>
    <div class="page-header">
      <h2>�� 用户管理</h2>
      <el-button type="primary" @click="loadUsers"><el-icon><Refresh /></el-icon> 刷新列表</el-button>
    </div>

    <el-table :data="users" border stripe v-loading="loading" class="user-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="major" label="专业" />
      <el-table-column prop="education" label="学历" />
      <el-table-column prop="graduateStatus" label="身份" />
      <el-table-column label="角色" width="150">
        <template #default="{ row }">
          <el-tag :type="roleTagType(row.roleId)">
            {{ row.roleId === 3 ? '管理员' : row.roleId === 2 ? '审核员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="{ row }">
          <el-select v-model="selectedRoles[row.id]" size="small" style="width:110px">
            <el-option label="普通用户" :value="1" />
            <el-option label="审核员" :value="2" />
            <el-option label="管理员" :value="3" />
          </el-select>
          <el-button type="warning" size="small" @click="changeRole(row.id)" style="margin-left:8px">修改</el-button>
          <el-button type="success" size="small" @click="openSendNotification(row)" style="margin-left:8px">发送通知</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 发送通知弹窗 -->
    <el-dialog title="发送通知" :visible.sync="showNotificationDialog" width="500px">
      <el-form :model="notificationForm" label-width="80px">
        <el-form-item label="接收用户">
          <el-tag type="primary">{{ notificationForm.username }}</el-tag>
        </el-form-item>
        <el-form-item label="通知标题" required>
          <el-input v-model="notificationForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input
            v-model="notificationForm.content"
            type="textarea"
            :rows="4"
            placeholder="请输入通知内容"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showNotificationDialog = false">取消</el-button>
        <el-button type="primary" @click="sendNotification" :loading="sending">发送通知</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getUserListApi, updateUserRoleApi } from '@/api/user'
import { ElMessage } from 'element-plus'
import { Refresh } from '@element-plus/icons-vue'

const users = ref([])
const loading = ref(false)
const selectedRoles = reactive({})
const showNotificationDialog = ref(false)
const sending = ref(false)
const notificationForm = reactive({
  userId: null,
  username: '',
  title: '',
  content: ''
})

function roleTagType(roleId) {
  if (roleId === 3) return 'danger'
  if (roleId === 2) return 'warning'
  return 'info'
}

async function loadUsers() {
  loading.value = true
  try {
    const res = await getUserListApi()
    users.value = res.data
    users.value.forEach(u => { selectedRoles[u.id] = u.roleId })
  } catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

async function changeRole(userId) {
  try {
    await updateUserRoleApi(userId, selectedRoles[userId])
    ElMessage.success('角色修改成功')
    loadUsers()
  } catch { ElMessage.error('修改失败') }
}

function openSendNotification(row) {
  notificationForm.userId = row.id
  notificationForm.username = row.username
  notificationForm.title = ''
  notificationForm.content = ''
  showNotificationDialog.value = true
}

async function sendNotification() {
  if (!notificationForm.title.trim()) {
    ElMessage.warning('请输入通知标题')
    return
  }
  
  sending.value = true
  try {
    const res = await fetch('/api/user/notification/admin/send', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': 'Bearer ' + localStorage.getItem('token')
      },
      body: JSON.stringify({
        userId: notificationForm.userId,
        title: notificationForm.title,
        content: notificationForm.content
      })
    })
    const data = await res.json()
    if (data.code === 200) {
      ElMessage.success('通知发送成功')
      showNotificationDialog.value = false
    } else {
      ElMessage.error(data.message || '发送失败')
    }
  } catch (error) {
    ElMessage.error('发送失败')
    console.error(error)
  } finally {
    sending.value = false
  }
}

onMounted(loadUsers)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.user-table { border-radius: 12px; overflow: hidden; }
</style>