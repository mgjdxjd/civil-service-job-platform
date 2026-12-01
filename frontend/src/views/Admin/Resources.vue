<template>
  <div class="admin-resources">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>资源管理</h3>
          <div class="header-actions">
            <el-select v-model="typeFilter" placeholder="资源类型" clearable style="width: 150px" @change="loadResources">
              <el-option label="全部" value="" />
              <el-option label="文档" value="document" />
              <el-option label="视频" value="video" />
              <el-option label="试题" value="question" />
              <el-option label="课程" value="course" />
              <el-option label="网页" value="webpage" />
            </el-select>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              上传资源
            </el-button>
          </div>
        </div>
      </template>

      <el-table :data="resources" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="type" label="类型" width="100">
          <template #default="{ row }">
            <el-tag :type="getTypeTag(row.type)">{{ getTypeText(row.type) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="examType" label="考试类型" width="120" />
        <el-table-column prop="subject" label="科目" width="100" />
        <el-table-column prop="fileSize" label="文件大小" width="120">
          <template #default="{ row }">
            {{ row.type === 'webpage' ? '-' : formatFileSize(row.fileSize) }}
          </template>
        </el-table-column>
        <el-table-column prop="downloadCount" label="访问次数" width="100" />
        <el-table-column prop="status" label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 'published' ? 'success' : 'info'">
              {{ row.status === 'published' ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="上传时间" width="180">
          <template #default="{ row }">
            {{ formatTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="loadResources"
          @current-change="loadResources"
          style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 上传/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="600px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入资源标题" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="类型" prop="type">
              <el-select v-model="form.type" style="width: 100%" @change="handleTypeChange">
                <el-option label="文档" value="document" />
                <el-option label="视频" value="video" />
                <el-option label="试题" value="question" />
                <el-option label="课程" value="course" />
                <el-option label="网页" value="webpage" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考试类型" prop="examType">
              <el-select v-model="form.examType" style="width: 100%">
                <el-option label="国考" value="国考" />
                <el-option label="省考" value="省考" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="三支一扶" value="三支一扶" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="科目">
          <el-select v-model="form.subject" style="width: 100%">
            <el-option label="行测" value="行测" />
            <el-option label="申论" value="申论" />
            <el-option label="面试" value="面试" />
            <el-option label="综合" value="综合" />
          </el-select>
        </el-form-item>

        <el-form-item label="描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
        </el-form-item>

        <!-- ✅ 网页类型：URL输入框 -->
        <el-form-item v-if="form.type === 'webpage'" label="网页链接" prop="filePath">
          <el-input
              v-model="form.filePath"
              placeholder="请输入完整的网页URL，例如：https://www.example.com/article"
          >
            <template #prepend>https://</template>
          </el-input>
          <div style="color: #909399; font-size: 12px; margin-top: 5px;">
            💡 提示：用户点击后将直接打开此网页链接进行学习
          </div>
        </el-form-item>

        <!-- ✅ 文件类型：文件上传 -->
        <el-form-item v-else label="上传文件" prop="file">
          <el-upload
              ref="uploadRef"
              :auto-upload="false"
              :on-change="handleFileChange"
              :limit="1"
              accept=".pdf,.doc,.docx,.mp4,.zip,.rar,.jpg,.jpeg,.png,.xls,.xlsx,.ppt,.pptx,.txt"
          >
            <el-button type="primary">选择文件</el-button>
            <template #tip>
              <div class="el-upload__tip">支持 PDF、Word、视频、压缩包、图片等格式，最大10MB</div>
            </template>
          </el-upload>
          <div v-if="selectedFile" style="margin-top: 10px; color: #67C23A;">
            ✓ 已选择文件：{{ selectedFile.name }} ({{ formatFileSize(selectedFile.size) }})
          </div>
          <div v-if="uploadProgress > 0 && uploadProgress < 100" style="margin-top: 10px;">
            <el-progress :percentage="uploadProgress" :stroke-width="10" />
          </div>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="submitLoading">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Plus } from '@element-plus/icons-vue'
import {
  getResourceListApi,
  uploadResourceApi,
  deleteResourceApi,
  uploadFileApi,
  uploadDocumentApi,
  uploadImageApi
} from '../../api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const resources = ref([])
const typeFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const formRef = ref(null)
const uploadRef = ref(null)
const selectedFile = ref(null)
const uploadProgress = ref(0)

const form = ref({
  id: null,
  title: '',
  description: '',
  type: 'document',
  examType: '国考',
  subject: '',
  filePath: '',
  fileSize: 0,
  status: 'published'
})

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  type: [{ required: true, message: '请选择类型', trigger: 'change' }],
  examType: [{ required: true, message: '请选择考试类型', trigger: 'change' }],
  filePath: [
    {
      validator: (rule, value, callback) => {
        if (form.value.type === 'webpage') {
          if (!value) {
            callback(new Error('请输入网页链接'))
          } else if (!value.startsWith('http://') && !value.startsWith('https://')) {
            callback(new Error('请输入完整的URL地址（包含http://或https://）'))
          } else {
            callback()
          }
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ]
}

// ✅ 加载真实资源数据
const loadResources = async () => {
  loading.value = true
  try {
    const params = {}

    if (typeFilter.value) {
      params.type = typeFilter.value
    }

    // 调用真实API
    const res = await getResourceListApi({
      pageNum: currentPage.value,
      pageSize: pageSize.value,
      ...params
    })

    if (res.data && res.data.records) {
      resources.value = res.data.records || []
      total.value = res.data.total || 0
    } else if (Array.isArray(res.data)) {
      resources.value = res.data
      total.value = res.data.length
    }
  } catch (error) {
    console.error('加载资源列表失败:', error)
    ElMessage.error('加载资源列表失败')
  } finally {
    loading.value = false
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

// 类型切换处理
const handleTypeChange = () => {
  if (form.value.type === 'webpage') {
    // 切换到网页类型，清空文件
    selectedFile.value = null
    if (uploadRef.value) {
      uploadRef.value.clearFiles()
    }
    // 自动添加https://前缀
    if (form.value.filePath && !form.value.filePath.startsWith('http')) {
      form.value.filePath = 'https://' + form.value.filePath
    }
  } else {
    // 切换到文件类型，确保URL格式正确
    if (form.value.filePath && form.value.filePath.startsWith('https://')) {
      form.value.filePath = ''
    }
  }
}

// 文件选择
const handleFileChange = (file) => {
  selectedFile.value = file.raw

  // 验证文件大小（10MB）
  if (file.raw.size > 10 * 1024 * 1024) {
    ElMessage.error('文件大小不能超过10MB')
    selectedFile.value = null
    uploadRef.value.clearFiles()
    return
  }
}

// 新增资源
const handleAdd = () => {
  dialogTitle.value = '上传资源'
  form.value = {
    id: null,
    title: '',
    description: '',
    type: 'document',
    examType: '国考',
    subject: '',
    filePath: '',
    fileSize: 0,
    status: 'published'
  }
  selectedFile.value = null
  uploadProgress.value = 0
  dialogVisible.value = true
}

// 编辑资源
const handleEdit = (row) => {
  dialogTitle.value = '编辑资源'
  form.value = { ...row }
  selectedFile.value = null
  uploadProgress.value = 0
  dialogVisible.value = true
}

// ✅ 提交表单（支持文件上传和URL两种模式）
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    let filePath = form.value.filePath

    // 如果是文件类型且有新选择的文件，先上传文件
    if (form.value.type !== 'webpage' && selectedFile.value) {
      uploadProgress.value = 30

      try {
        // 根据文件类型选择上传接口
        let uploadResult
        const fileName = selectedFile.value.name.toLowerCase()

        if (fileName.endsWith('.jpg') || fileName.endsWith('.jpeg') ||
            fileName.endsWith('.png') || fileName.endsWith('.gif')) {
          uploadResult = await uploadImageApi(selectedFile.value)
        } else if (fileName.endsWith('.pdf') || fileName.endsWith('.doc') ||
            fileName.endsWith('.docx') || fileName.endsWith('.xls') ||
            fileName.endsWith('.xlsx') || fileName.endsWith('.ppt') ||
            fileName.endsWith('.pptx') || fileName.endsWith('.txt')) {
          uploadResult = await uploadDocumentApi(selectedFile.value)
        } else {
          uploadResult = await uploadFileApi(selectedFile.value)
        }

        uploadProgress.value = 70

        if (uploadResult.code === 200) {
          // 获取上传后的文件路径
          const uploadedFilePath = uploadResult.data.filePath

          // 转换为可访问的URL
          const baseUrl = window.location.origin
          filePath = `${baseUrl}${uploadedFilePath.replace('./', '/')}`

          form.value.fileSize = selectedFile.value.size
          uploadProgress.value = 100

          ElMessage.success('文件上传成功')
        } else {
          throw new Error(uploadResult.msg || '文件上传失败')
        }
      } catch (uploadError) {
        console.error('文件上传失败:', uploadError)
        ElMessage.error('文件上传失败: ' + uploadError.message)
        submitLoading.value = false
        return
      }
    }

    // 如果是网页类型，确保URL完整
    if (form.value.type === 'webpage') {
      if (!filePath.startsWith('http://') && !filePath.startsWith('https://')) {
        filePath = 'https://' + filePath
      }
    }

    // 准备资源数据
    const resourceData = {
      title: form.value.title,
      description: form.value.description,
      type: form.value.type,
      examType: form.value.examType,
      subject: form.value.subject,
      filePath: filePath,
      fileSize: form.value.fileSize,
      status: form.value.status
    }

    if (form.value.id) {
      // 编辑模式 - 调用更新API
      resourceData.id = form.value.id
      await fetch(`/api/exam/resource/admin/update`, {
        method: 'PUT',
        headers: {
          'Content-Type': 'application/json',
          'Authorization': `Bearer ${localStorage.getItem('token')}`
        },
        body: JSON.stringify(resourceData)
      })
      ElMessage.success('更新成功')
    } else {
      // 上传模式 - 调用上传API
      await uploadResourceApi(resourceData)
      ElMessage.success('上传成功')
    }

    dialogVisible.value = false
    loadResources()
  } catch (error) {
    console.error('提交失败:', error)
    ElMessage.error('操作失败: ' + error.message)
  } finally {
    submitLoading.value = false
    uploadProgress.value = 0
  }
}

// ✅ 删除资源（使用真实API）
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该资源？此操作不可恢复！', '警告', { type: 'error' })

    await deleteResourceApi(row.id)
    ElMessage.success('删除成功')
    loadResources()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
      ElMessage.error('删除失败')
    }
  }
}

onMounted(() => {
  loadResources()
})
</script>

<style scoped>
.admin-resources {
  padding: 0;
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

.el-upload__tip {
  color: #909399;
  font-size: 12px;
  margin-top: 5px;
}
</style>
