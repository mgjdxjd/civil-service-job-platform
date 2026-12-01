<template>
  <div>
    <div class="page-header">
      <h2>📋 岗位数据管理</h2>
      <div>
        <el-button type="primary" @click="showDialog(null)"><el-icon><Plus /></el-icon> 新增岗位</el-button>
        <el-button @click="loadPosts"><el-icon><Refresh /></el-icon> 刷新</el-button>
      </div>
    </div>

    <el-table :data="posts" border stripe v-loading="loading" class="data-table">
      <el-table-column prop="id" label="ID" width="60" />
      <el-table-column prop="title" label="岗位名称" />
      <el-table-column prop="examType" label="类型" width="90">
        <template #default="{ row }">
          <el-tag :type="row.examType === '公务员' ? 'danger' : row.examType === '事业单位' ? 'warning' : 'success'" size="small">{{ row.examType }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="unitName" label="招录单位" />
      <el-table-column prop="majorRequire" label="专业要求" />
      <el-table-column prop="area" label="地区" width="90" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button type="primary" size="small" @click="showDialog(row)">编辑</el-button>
          <el-button type="danger" size="small" @click="del(row.id)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 弹窗 -->
    <el-dialog
        :title="isEdit ? '编辑岗位' : '新增岗位'"
        v-model="dialogVisible"
        width="650px"
        @closed="resetForm"
    >
      <el-form :model="form" label-width="90px">
        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="岗位名称"><el-input v-model="form.title" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="考试类型">
              <el-select v-model="form.examType"><el-option label="公务员" value="公务员"/><el-option label="事业单位" value="事业单位"/><el-option label="三支一扶" value="三支一扶"/></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="招录单位"><el-input v-model="form.unitName" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业要求"><el-input v-model="form.majorRequire" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="专业大类"><el-input v-model="form.majorCategory" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="学历"><el-input v-model="form.educationRequire" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="限应届">
              <el-select v-model="form.freshRequire"><el-option label="不限" :value="0"/><el-option label="应届" :value="1"/></el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="地区"><el-input v-model="form.area" /></el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="人数"><el-input-number v-model="form.postCount" :min="1" /></el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="薪资"><el-input v-model="form.salaryRange" /></el-form-item>
          </el-col>
          <el-col :span="24">
            <el-form-item label="描述"><el-input type="textarea" v-model="form.description" rows="3" /></el-form-item>
          </el-col>
        </el-row>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPostListApi, addPostApi, updatePostApi, deletePostApi } from '@/api/exam'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Refresh } from '@element-plus/icons-vue'

const posts = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const emptyForm = {
  id: null, title: '', examType: '公务员', unitName: '', majorRequire: '', majorCategory: '',
  educationRequire: '本科', freshRequire: 0, area: '', postCount: 1, salaryRange: '', description: ''
}
const form = reactive({ ...emptyForm })

function resetForm() {
  Object.assign(form, emptyForm)
}

function showDialog(row) {
  if (row) {
    isEdit.value = true
    Object.assign(form, row)
  } else {
    isEdit.value = false
    resetForm()
  }
  dialogVisible.value = true
}

async function loadPosts() {
  loading.value = true
  try { const res = await getPostListApi(); posts.value = res.data }
  catch { ElMessage.error('加载失败') } finally { loading.value = false }
}

async function submit() {
  try {
    if (isEdit.value) { await updatePostApi(form) }
    else { await addPostApi(form) }
    ElMessage.success(isEdit.value ? '修改成功' : '新增成功')
    dialogVisible.value = false
    loadPosts()
  } catch { ElMessage.error('操作失败') }
}

async function del(id) {
  try {
    await ElMessageBox.confirm('确定删除该岗位吗？', '提示', { type: 'warning' })
    await deletePostApi(id)
    ElMessage.success('已删除')
    loadPosts()
  } catch {}
}

onMounted(loadPosts)
</script>

<style scoped>
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
.data-table { border-radius: 12px; overflow: hidden; }
</style>