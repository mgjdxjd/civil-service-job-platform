<template>
  <div class="users-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <span>用户管理</span>
          <div>
            <el-input
                v-model="searchKeyword"
                placeholder="搜索用户名"
                style="width: 200px; margin-right: 10px"
                @keyup.enter="handleSearch"
            />
            <el-button @click="handleSearch">搜索</el-button>
            <el-button type="primary" @click="handleAdd">+ 新增用户</el-button>
          </div>
        </div>
      </template>

      <el-table :data="userList" v-loading="loading" stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column prop="email" label="邮箱" width="180" />
        <el-table-column label="角色" width="100">
          <template #default="{ row }">
            <el-tag v-if="row.role === '管理员'" type="danger">管理员</el-tag>
            <el-tag v-else type="info">普通用户</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'danger'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" fixed="right">
          <template #default="{ row }">
            <el-button size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button size="small" type="warning" @click="handleToggleStatus(row)">
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="small" type="primary" @click="handleSendNotification(row)">
              发送通知
            </el-button>
            <el-button size="small" type="danger" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 新增/编辑对话框 -->
    <el-dialog
        v-model="dialogVisible"
        :title="dialogTitle"
        width="600px"
    >
      <el-form :model="formData" label-width="100px">
        <el-form-item label="用户名">
          <el-input v-model="formData.username" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="formData.phone" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="formData.email" />
        </el-form-item>
        <el-form-item label="密码" v-if="isAdd">
          <el-input v-model="formData.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="角色">
          <el-select v-model="formData.roleId">
            <el-option label="普通用户" :value="1" />
            <el-option label="管理员" :value="2" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="formData.status" :active-value="1" :inactive-value="0" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发送通知对话框 -->
    <el-dialog
        v-model="notificationDialogVisible"
        title="发送通知"
        width="500px"
    >
      <el-form :model="notificationForm" label-width="80px">
        <el-form-item label="用户">
          <el-input v-model="notificationForm.username" disabled />
        </el-form-item>
        <el-form-item label="通知标题">
          <el-input v-model="notificationForm.title" placeholder="请输入通知标题" />
        </el-form-item>
        <el-form-item label="通知内容">
          <el-input v-model="notificationForm.content" type="textarea" :rows="4" placeholder="请输入通知内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="notificationDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSendNotificationSubmit">发送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getUserListApi, updateUserApi, deleteUserApi, adminAddUserApi, adminSendNotificationApi } from '@/api/user'

const loading = ref(false)
const userList = ref([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(10)
const searchKeyword = ref('')

const dialogVisible = ref(false)
const dialogTitle = ref('新增用户')
const isAdd = ref(true)
const formData = ref({
  id: null,
  username: '',
  phone: '',
  email: '',
  password: '',
  roleId: 1,
  status: 1
})

// 发送通知相关
const notificationDialogVisible = ref(false)
const notificationForm = ref({
  userId: null,
  username: '',
  title: '',
  content: ''
})

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    const response = await getUserListApi({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    })

    // 正确处理后端返回的分页数据
    const pageData = response.data || response
    userList.value = pageData.records || []
    total.value = pageData.total || userList.value.length
  } catch (error) {
    console.error('加载用户列表失败:', error)
    userList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 1
  loadUsers()
}

// 新增
const handleAdd = () => {
  isAdd.value = true
  dialogTitle.value = '新增用户'
  formData.value = {
    id: null,
    username: '',
    phone: '',
    email: '',
    password: '',
    roleId: 1,
    status: 1
  }
  dialogVisible.value = true
}

// 编辑
const handleEdit = (row) => {
  isAdd.value = false
  dialogTitle.value = '编辑用户'
  formData.value = { ...row }
  dialogVisible.value = true
}

// 切换状态
const handleToggleStatus = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要${row.status === 1 ? '禁用' : '启用'}用户 ${row.username} 吗？`,
        '提示',
        { type: 'warning' }
    )

    row.status = row.status === 1 ? 0 : 1
    await updateUserApi({
      id: row.id,
      status: row.status
    })

    ElMessage.success('操作成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('切换状态失败:', error)
    }
  }
}

// 删除
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
        `确定要删除用户 ${row.username} 吗？`,
        '提示',
        { type: 'warning' }
    )

    await deleteUserApi(row.id)
    ElMessage.success('删除成功')
    loadUsers()
  } catch (error) {
    if (error !== 'cancel') {
      console.error('删除失败:', error)
    }
  }
}

// 提交
const handleSubmit = async () => {
  try {
    if (isAdd.value) {
      // 新增用户 - 调用管理员API
      await adminAddUserApi(formData.value)
      ElMessage.success('新增用户成功')
    } else {
      // 编辑用户
      await updateUserApi(formData.value)
      ElMessage.success('更新成功')
    }

    dialogVisible.value = false
    loadUsers()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败，请稍后重试')
  }
}

// 发送通知
const handleSendNotification = (row) => {
  notificationForm.value = {
    userId: row.id,
    username: row.username,
    title: '',
    content: ''
  }
  notificationDialogVisible.value = true
}

// 发送通知提交
const handleSendNotificationSubmit = async () => {
  if (!notificationForm.value.title || !notificationForm.value.content) {
    ElMessage.warning('请填写通知标题和内容')
    return
  }

  try {
    await adminSendNotificationApi({
      userId: notificationForm.value.userId,
      title: notificationForm.value.title,
      content: notificationForm.value.content
    })
    ElMessage.success('通知发送成功')
    notificationDialogVisible.value = false
  } catch (error) {
    console.error('发送通知失败:', error)
    ElMessage.error('发送通知失败')
  }
}

// 分页
const handleSizeChange = (size) => {
  pageSize.value = size
  loadUsers()
}

const handleCurrentChange = (page) => {
  currentPage.value = page
  loadUsers()
}

onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.users-container {
  padding: 20px;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>