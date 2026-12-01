<template>
  <div class="post-list-container">
    <el-card>
      <template #header>
        <div class="card-header">
          <h3>岗位列表</h3>
          <div class="header-actions">
            <el-input
                v-model="searchKeyword"
                placeholder="搜索岗位名称"
                style="width: 200px; margin-right: 10px"
                clearable
            >
              <template #append>
                <el-button @click="handleSearch">搜索</el-button>
              </template>
            </el-input>
            <el-select v-model="examTypeFilter" placeholder="考试类型" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="国考" value="国考" />
              <el-option label="省考" value="省考" />
              <el-option label="事业单位" value="事业单位" />
            </el-select>
            <el-select v-model="areaFilter" placeholder="地区" clearable style="width: 150px">
              <el-option label="全部" value="" />
              <el-option label="北京" value="北京" />
              <el-option label="上海" value="上海" />
              <el-option label="广东" value="广东" />
              <el-option label="浙江" value="浙江" />
            </el-select>
          </div>
        </div>
      </template>

      <el-table :data="postList" stripe v-loading="loading" style="cursor: pointer" @row-click="(row) => viewDetail(row.id)">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="岗位名称" min-width="250" show-overflow-tooltip />
        <el-table-column prop="examType" label="考试类型" width="120">
          <template #default="{ row }">
            <el-tag :type="getExamTypeTag(row.examType)">{{ row.examType }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="area" label="地区" width="120" />
        <el-table-column prop="department" label="部门" width="150" show-overflow-tooltip />
        <el-table-column prop="recruitNum" label="招录" width="80" />
        <el-table-column prop="applyNum" label="报名" width="80" />
        <el-table-column prop="passRate" label="上岸率" width="100">
          <template #default="{ row }">
            <span :class="row.passRate > 50 ? 'rate-high' : 'rate-low'">
              {{ row.passRate ? row.passRate + '%' : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" link size="small" @click.stop="viewDetail(row.id)">详情</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[10, 20, 50]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          style="margin-top: 20px; justify-content: flex-end"
      />
    </el-card>
  </div>
</template>

<script setup>
import {ref, onMounted} from 'vue'
import {useRouter} from 'vue-router'
import {getPostListApi} from '../api/exam'
import {ElMessage} from 'element-plus'

const router = useRouter()
const loading = ref(false)
const postList = ref([])
const searchKeyword = ref('')
const examTypeFilter = ref('')
const areaFilter = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const handleSearch = () => {
  currentPage.value = 1
  loadPosts()
}

const handleSizeChange = (val) => {
  pageSize.value = val
  currentPage.value = 1
  loadPosts()
}

const handleCurrentChange = (val) => {
  currentPage.value = val
  loadPosts()
}

// 存储全量数据用于前端分页
const allPosts = ref([])

const loadPosts = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (searchKeyword.value) params.keyword = searchKeyword.value
    if (examTypeFilter.value) params.examType = examTypeFilter.value
    if (areaFilter.value) params.area = areaFilter.value

    const res = await getPostListApi(params)

    const data = res.data || res
    let records = []

    // 提取数据
    if (data.records) {
      // MyBatis Plus 标准分页格式
      records = data.records || []
      total.value = data.total || 0
    } else if (data.list) {
      records = data.list || []
      total.value = data.total || records.length
    } else if (Array.isArray(data)) {
      records = data
      total.value = data.length
    }

    // 1. 按ID升序排序
    records.sort((a, b) => (a.id || 0) - (b.id || 0))

    // 2. 如果后端没有正确分页（返回了所有数据），前端进行分页处理
    if (records.length > pageSize.value || total.value === records.length) {
      allPosts.value = records
      total.value = records.length
      const start = (currentPage.value - 1) * pageSize.value
      postList.value = records.slice(start, start + pageSize.value)
    } else {
      postList.value = records
    }

    console.log('✅ 分页参数:', { page: currentPage.value, size: pageSize.value, total: total.value })
    console.log('✅ 当前页数据条数:', postList.value.length)
  } catch (error) {
    console.error('❌ 加载岗位列表失败:', error)
    ElMessage.error('加载岗位列表失败')
    postList.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

const viewDetail = (id) => {
  router.push(`/posts/${id}`)
}

const getExamTypeTag = (type) => {
  const map = {'国考': 'primary', '省考': 'success', '事业单位': 'warning'}
  return map[type] || 'info'
}

onMounted(() => {
  pageSize.value = 10
  loadPosts()
})
</script>

<style scoped>
.post-list-container {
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

.rate-high {
  color: #67C23A;
  font-weight: bold;
}

.rate-low {
  color: #F56C6C;
  font-weight: bold;
}
</style>