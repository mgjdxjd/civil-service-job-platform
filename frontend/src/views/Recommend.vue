<template>
  <div>
    <div class="page-header">
      <h2>📋 智能岗位推荐</h2>
      <p>基于你的专业、学历、身份与地区偏好，系统自动计算匹配度并分级推荐</p>
    </div>

    <el-button type="primary" size="large" class="load-btn" @click="loadRecommend" :loading="loading">
      <el-icon><Refresh /></el-icon> 获取个性化推荐
    </el-button>

    <div v-if="hasData" class="recommend-sections">
      <!-- 精准推荐 -->
      <div v-if="data.exactRecommend?.length" class="section">
        <h3 class="section-title exact"> 精准推荐（匹配度 ≥ 70%）</h3>
        <el-row :gutter="20">
          <el-col :span="8" v-for="item in data.exactRecommend" :key="item.id">
            <el-card class="post-card clickable" shadow="hover" @click="goToDetail(item.id)">
              <template #header>
                <div class="post-header">
                  <strong>{{ item.title }}</strong>
                  <el-tag :type="typeColor(item.examType)" size="small">{{ item.examType }}</el-tag>
                </div>
              </template>
              <p><el-icon><OfficeBuilding /></el-icon> {{ item.unitName }}</p>
              <p><el-icon><Reading /></el-icon> {{ item.majorRequire }}</p>
              <p><el-icon><School /></el-icon> {{ item.educationRequire }}</p>
              <p><el-icon><Location /></el-icon> {{ item.area }}</p>
              <p class="salary" v-if="item.salaryRange"> {{ item.salaryRange }}</p>
              <div class="card-footer">点击查看详情 →</div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 近似推荐 -->
      <div v-if="data.approxRecommend?.length" class="section">
        <h3 class="section-title approx">📌 近似推荐（匹配度 50%-69%）</h3>
        <el-row :gutter="20">
          <el-col :span="8" v-for="item in data.approxRecommend" :key="item.id">
            <el-card class="post-card clickable" shadow="hover" @click="goToDetail(item.id)">
              <template #header>
                <div class="post-header">
                  <strong>{{ item.title }}</strong>
                  <el-tag :type="typeColor(item.examType)" size="small">{{ item.examType }}</el-tag>
                </div>
              </template>
              <p><el-icon><OfficeBuilding /></el-icon> {{ item.unitName }}</p>
              <p><el-icon><Reading /></el-icon> {{ item.majorRequire }}</p>
              <p><el-icon><School /></el-icon> {{ item.educationRequire }}</p>
              <p><el-icon><Location /></el-icon> {{ item.area }}</p>
              <div class="card-footer">点击查看详情 →</div>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 兜底推荐 -->
      <div v-if="data.backupRecommend?.length" class="section">
        <h3 class="section-title backup">📋 兜底推荐（匹配度 < 50%）</h3>
        <el-row :gutter="20">
          <el-col :span="8" v-for="item in data.backupRecommend" :key="item.id">
            <el-card class="post-card clickable" shadow="hover" @click="goToDetail(item.id)">
              <template #header>
                <div class="post-header">
                  <strong>{{ item.title }}</strong>
                  <el-tag :type="typeColor(item.examType)" size="small">{{ item.examType }}</el-tag>
                </div>
              </template>
              <p><el-icon><OfficeBuilding /></el-icon> {{ item.unitName }}</p>
              <p><el-icon><Reading /></el-icon> {{ item.majorRequire }}</p>
              <p><el-icon><School /></el-icon> {{ item.educationRequire }}</p>
              <p><el-icon><Location /></el-icon> {{ item.area }}</p>
              <div class="card-footer">点击查看详情 →</div>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>

    <el-empty v-if="!loading && !hasData" description="点击上方按钮，获取专属岗位推荐" />
  </div>
</template>

<script setup>
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { getRecommendApi } from '@/api/exam'
import { ElMessage } from 'element-plus'
import { Refresh, OfficeBuilding, Reading, School, Location } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()
const router = useRouter()
const loading = ref(false)
const data = reactive({ exactRecommend: [], approxRecommend: [], backupRecommend: [] })
const hasData = computed(() => data.exactRecommend.length || data.approxRecommend.length || data.backupRecommend.length)

function typeColor(type) {
  if (type === '公务员') return 'danger'
  if (type === '事业单位') return 'warning'
  return 'success'
}

function goToDetail(postId) {
  router.push(`/posts/${postId}`)
}

async function loadRecommend() {
  loading.value = true
  try {
    // ✅ 修改：使用当前登录用户的真实 ID
    const userId = userStore.userInfo?.id
    if (!userId) {
      ElMessage.error('请先登录')
      return
    }
    const res = await getRecommendApi(userId)
    Object.assign(data, res.data)
    ElMessage.success('推荐生成成功')
  } catch (e) {
    console.error('推荐加载失败:', e)
    ElMessage.error('加载失败，请检查个人资料是否完善')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.page-header {
  margin-bottom: 24px;
}
.page-header h2 {
  margin-bottom: 8px;
}
.load-btn {
  margin-bottom: 30px;
}
.section {
  margin-bottom: 30px;
}
.section-title {
  font-size: 18px;
  margin-bottom: 16px;
  padding-left: 12px;
  border-left: 4px solid;
}
.exact { border-color: #67C23A; }
.approx { border-color: #E6A23C; }
.backup { border-color: #909399; }
.post-card {
  margin-bottom: 16px;
  border-radius: 12px;
  transition: all 0.3s;
}
.post-card.clickable {
  cursor: pointer;
}
.post-card.clickable:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(96, 165, 250, 0.2);
  border-color: rgba(96, 165, 250, 0.3);
}
.card-footer {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid #f0f0f0;
  text-align: right;
  font-size: 13px;
  color: #60a5fa;
  font-weight: 500;
}
.post-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.post-card p {
  display: flex;
  align-items: center;
  gap: 6px;
  margin: 6px 0;
  color: #555;
}
.salary {
  color: #E6A23C;
  font-weight: bold;
}
</style>