<template>
  <div class="admin-posts">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>岗位管理</h3>
          <div class="header-actions">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索岗位名称"
                style="width: 200px; margin-right: 10px"
                clearable
                @clear="loadPosts"
            >
              <template #append>
                <el-button @click="loadPosts">搜索</el-button>
              </template>
            </el-input>
            <el-button type="primary" @click="handleAdd">
              <el-icon><Plus /></el-icon>
              新增岗位
            </el-button>
            <el-upload
                action="/api/exam/file/upload"
                :headers="{ Authorization: `Bearer ${token}` }"
                :on-success="handleImportSuccess"
                accept=".xlsx,.xls"
                style="display: inline-block; margin-left: 10px"
            >
              <el-button type="success">
                <el-icon><Upload /></el-icon>
                批量导入
              </el-button>
            </el-upload>
          </div>
        </div>
      </template>

      <el-table :data="postList" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="岗位名称" min-width="200" />
        <el-table-column prop="examType" label="考试类型" width="120" />
        <el-table-column prop="area" label="地区" width="120" />
        <el-table-column prop="department" label="部门" width="150" />
        <el-table-column prop="applyNum" label="报名人数" width="100" />
        <el-table-column prop="passRate" label="上岸率" width="100">
          <template #default="{ row }">
            {{ row.passRate ? row.passRate + '%' : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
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
          @size-change="loadPosts"
          @current-change="loadPosts"
          style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>

    <!-- 编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="800px">
      <el-form :model="form" :rules="rules" ref="formRef" label-width="120px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="岗位名称" prop="title">
              <el-input v-model="form.title" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考试类型" prop="examType">
              <el-select v-model="form.examType" style="width: 100%">
                <el-option label="公务员" value="公务员" />
                <el-option label="事业单位" value="事业单位" />
                <el-option label="教师" value="教师" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="地区" prop="area">
              <el-input v-model="form.area" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="部门" prop="department">
              <el-input v-model="form.department" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="招聘人数">
              <el-input-number v-model="form.recruitNum" :min="0" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历要求">
              <el-input v-model="form.education" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="专业要求">
          <el-input v-model="form.major" />
        </el-form-item>
        <el-form-item label="岗位描述">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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
import { ref, onMounted, computed } from 'vue'
import { Plus, Upload } from '@element-plus/icons-vue'
import { getPostListApi, addPostApi, updatePostApi, deletePostApi } from '../../api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const token = computed(() => userStore.token || '')

const loading = ref(false)
const postList = ref([])
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const dialogVisible = ref(false)
const dialogTitle = ref('')
const submitLoading = ref(false)
const formRef = ref(null)

const form = ref({
  id: null,
  title: '',
  examType: '',
  area: '',
  department: '',
  recruitNum: 1,
  education: '',
  major: '',
  description: ''
})

const rules = {
  title: [{ required: true, message: '请输入岗位名称', trigger: 'blur' }],
  examType: [{ required: true, message: '请选择考试类型', trigger: 'change' }],
  area: [{ required: true, message: '请输入地区', trigger: 'blur' }]
}

// 加载岗位列表
const loadPosts = async () => {
  loading.value = true
  try {
    const response = await getPostListApi({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value
    })

    // ✅ 修复：正确处理后端返回的分页数据
    // 后端返回格式: Result<Page<ExamPost>>
    // response.data 是 Page 对象，包含 records、total、current、size 等字段
    const pageData = response.data || response
    postList.value = pageData.records || []
    total.value = pageData.total || postList.value.length
  } catch (error) {
    console.error('加载岗位列表失败:', error)
    postList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

// 新增岗位
const handleAdd = () => {
  dialogTitle.value = '新增岗位'
  form.value = {
    id: null,
    title: '',
    examType: '',
    area: '',
    department: '',
    recruitNum: 1,
    education: '',
    major: '',
    description: ''
  }
  dialogVisible.value = true
}

// 编辑岗位
const handleEdit = (row) => {
  dialogTitle.value = '编辑岗位'
  form.value = { ...row }
  dialogVisible.value = true
}

// 提交表单
const handleSubmit = async () => {
  try {
    await formRef.value.validate()
    submitLoading.value = true

    if (form.value.id) {
      await updatePostApi(form.value)
      ElMessage.success('更新成功')
    } else {
      await addPostApi(form.value)
      ElMessage.success('创建成功')
    }

    dialogVisible.value = false
    loadPosts()
  } catch (error) {
    if (error !== false) {
      console.error('提交失败:', error)
    }
  } finally {
    submitLoading.value = false
  }
}

// 删除岗位
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认删除该岗位？此操作不可恢复！', '警告', { type: 'error' })

    await deletePostApi(row.id)

    ElMessage.success('删除成功')
    loadPosts()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 导入成功
const handleImportSuccess = (response) => {
  if (response.code === 200) {
    ElMessage.success('导入成功')
    loadPosts()
  } else {
    ElMessage.error(response.message || '导入失败')
  }
}

onMounted(() => {
  loadPosts()
})
</script>

<style scoped>
.admin-posts {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
}
</style>
