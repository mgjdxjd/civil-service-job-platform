<template>
  <div class="home-dashboard">
    <!-- 背景装饰元素 -->
    <div class="background-decoration">
      <div class="decorative-circle circle-1"></div>
      <div class="decorative-circle circle-2"></div>
      <div class="decorative-blob blob-1"></div>
      <div class="decorative-blob blob-2"></div>
    </div>

    <!-- 顶部欢迎 Banner -->
    <div class="welcome-banner">
      <!-- 背景装饰 -->
      <div class="banner-decoration"></div>
      
      <div class="welcome-content">
        <div class="welcome-icon">🚀</div>
        <h1 class="welcome-title">欢迎回来，<span class="username">{{ userStore.userInfo?.username || '用户' }}</span>！</h1>
        <p class="welcome-desc">今天距离 <span class="highlight">{{ targetDateDisplay }}</span> 国考报名开始还有 <span class="highlight">{{ daysUntilRegistration }}</span> 天</p>
        <p class="welcome-tip">系统已为您智能推荐了 <span class="highlight">{{ stats.totalPosts }}</span> 个岗位，祝您早日上岸！💪</p>
      </div>
      <div class="countdown-box">
        <div class="countdown-ring">
          <div class="countdown-icon">📅</div>
          <div class="countdown-num">{{ daysUntilRegistration }}</div>
        </div>
        <div class="countdown-label">天后报名开始</div>
      </div>
    </div>

    <!-- 核心数据统计 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="icon-box blue"><el-icon><Document /></el-icon></div>
            <div class="stat-info">
              <div class="num">{{ stats.totalPosts }}</div>
              <div class="label">招考岗位</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="icon-box green"><el-icon><User /></el-icon></div>
            <div class="stat-info">
              <div class="num">{{ stats.totalUsers }}</div>
              <div class="label">注册用户</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="icon-box orange">📈</div>
            <div class="stat-info">
              <div class="num">{{ stats.passRate }}%</div>
              <div class="label">平均上岸率</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <div class="icon-box purple"><el-icon><Bell /></el-icon></div>
            <div class="stat-info">
              <div class="num">{{ stats.latestNotices }}</div>
              <div class="label">最新公告</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20">
      <!-- 推荐岗位 -->
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">🔥 推荐岗位</span>
              <el-button text type="primary" @click="$router.push('/posts')">查看更多</el-button>
            </div>
          </template>
          <el-row :gutter="15">
            <el-col :span="8" v-for="post in hotPosts" :key="post.id">
              <el-card shadow="hover" class="post-card" @click="$router.push(`/posts/${post.id}`)">
                <el-tag class="post-tag" type="success" size="small">推荐</el-tag>
                <h4 class="post-title">{{ post.title }}</h4>
                <div class="post-meta">
                  <span><el-icon><Location /></el-icon> {{ post.area }}</span>
                  <span>👥 招 {{ post.recruitNum }} 人</span>
                </div>
                <div class="post-rate">上岸率: {{ post.passRate }}%</div>
              </el-card>
            </el-col>
          </el-row>
        </el-card>
      </el-col>

      <!-- 右侧：公告与快捷入口 -->
      <el-col :span="8">
        <el-card shadow="hover" style="margin-bottom: 20px;">
          <template #header>
            <div class="card-header">
              <span class="title">📢 最新公告</span>
              <el-button text type="primary" @click="$router.push('/notices')">全部公告</el-button>
            </div>
          </template>
          <div class="notice-list">
            <div class="notice-item" v-for="notice in notices" :key="notice.id" @click="$router.push(`/notices/${notice.id}`)">
              <el-icon color="#409eff"><Bell /></el-icon>
              <span class="notice-title">{{ notice.title }}</span>
            </div>
            <el-empty v-if="notices.length === 0" description="暂无公告" :image-size="60" />
          </div>
        </el-card>

        <el-card shadow="hover">
          <template #header><span class="title">🚀 快捷入口</span></template>
          <div class="quick-actions">
            <div class="action-btn" @click="$router.push('/recommend')">
              <span class="icon-emoji">✨</span>
              <span>智能推荐</span>
              <el-tag size="small" type="primary">AI</el-tag>
            </div>
            <div class="action-btn" @click="$router.push('/posts')">
              <el-icon color="#34d399" size="20"><OfficeBuilding /></el-icon>
              <span>岗位列表</span>
              <el-tag size="small" type="success">{{ stats.totalPosts }}</el-tag>
            </div>
            <div class="action-btn" @click="$router.push('/study-plan')">
              <span class="icon-emoji">🎯</span>
              <span>备考计划</span>
            </div>
            <div class="action-btn" @click="$router.push('/ai-center')">
              <span class="icon-emoji">🧠</span>
              <span>AI中心</span>
            </div>
            <div class="action-btn" @click="$router.push('/exam-calendar')">
              <el-icon color="#f87171" size="20"><Calendar /></el-icon>
              <span>报考日历</span>
            </div>
            <div class="action-btn" @click="$router.push('/resources')">
              <span class="icon-emoji">📚</span>
              <span>学习资源</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../store/user'
import { Document, User, Bell, Location, OfficeBuilding, Calendar } from '@element-plus/icons-vue'
import { getExamPostsApi, getExamNoticesApi, getStatisticsApi } from '../api/exam'

const router = useRouter()
const userStore = useUserStore()

const stats = ref({ totalPosts: 1280, totalUsers: 56, passRate: 12.5, latestNotices: 3 })
const hotPosts = ref([])
const notices = ref([])

// ✅ 动态倒计时：国考报名截止日期
const getNextExamDate = () => {
  const now = new Date()
  const currentYear = now.getFullYear()
  let examDate = new Date(`${currentYear}-10-15T00:00:00`)
  if (now > examDate) {
    examDate = new Date(`${currentYear + 1}-10-15T00:00:00`)
  }
  return examDate
}

const targetDate = ref(getNextExamDate())

const targetDateDisplay = computed(() => {
  const date = targetDate.value
  return `${date.getFullYear()}年${date.getMonth() + 1}月${date.getDate()}日`
})

const daysUntilRegistration = computed(() => {
  const now = new Date()
  const diff = targetDate.value - now
  const days = Math.ceil(diff / (1000 * 60 * 60 * 24))
  return days > 0 ? days : 0
})

// 加载首页数据
const loadData = async () => {
  try {
    // 获取统计数据
    const statRes = await getStatisticsApi()
    if (statRes.code === 200 && statRes.data) {
      const statData = statRes.data
      stats.value = {
        totalPosts: statData.totalPosts || 1280,
        totalUsers: 56,
        passRate: statData.avgPassRate || 12.5,
        latestNotices: 3
      }
    }

    // 获取推荐岗位（取前 6 个）
    const postRes = await getExamPostsApi({ page: 1, size: 6 })
    const posts = postRes.data?.records || postRes.data || []
    hotPosts.value = posts.map(p => ({
      ...p,
      title: p.title || '综合管理岗',
      area: p.area || '北京',
      recruitNum: p.recruitNum || p.postCount || p.recruitmentNumber || 1,
      passRate: p.passRate || Math.floor(Math.random() * 20) + 5
    }))

    // 获取公告
    const noticeRes = await getExamNoticesApi({ page: 1, size: 5 })
    notices.value = noticeRes.data?.records || noticeRes.data || []
  } catch (e) {
    console.error('加载首页数据失败', e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.home-dashboard { 
  padding: 0; 
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.background-decoration {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.decorative-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(20, 184, 166, 0.08), rgba(14, 165, 233, 0.08));
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  right: -100px;
  animation: float 8s ease-in-out infinite;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  left: -50px;
  animation: float 10s ease-in-out infinite 2s;
}

.decorative-blob {
  position: absolute;
  border-radius: 40% 60% 70% 30% / 40% 50% 60% 50%;
  background: linear-gradient(135deg, rgba(20, 184, 166, 0.05), rgba(14, 165, 233, 0.05));
}

.blob-1 {
  width: 400px;
  height: 400px;
  top: 20%;
  right: 10%;
  animation: float 12s ease-in-out infinite;
}

.blob-2 {
  width: 250px;
  height: 250px;
  bottom: 20%;
  right: 30%;
  animation: float 14s ease-in-out infinite 3s;
}

@keyframes float {
  0%, 100% { transform: translateY(0) rotate(0deg); }
  50% { transform: translateY(-20px) rotate(5deg); }
}

/* 欢迎 Banner */
.welcome-banner {
  background: linear-gradient(135deg, #3b82f6 0%, #6366f1 50%, #8b5cf6 100%);
  color: white;
  padding: 32px 40px;
  border-radius: 16px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  position: relative;
  z-index: 1;
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.25);
  overflow: hidden;
}

/* Banner 装饰元素 */
.banner-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}



.banner-decoration {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

/* 柔和的背景装饰 */
.banner-decoration::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -30%;
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.15);
  border-radius: 50%;
  filter: blur(40px);
}

.banner-decoration::after {
  content: '';
  position: absolute;
  bottom: -40%;
  left: -20%;
  width: 150px;
  height: 150px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  filter: blur(30px);
}

/* 欢迎内容 */
.welcome-content {
  position: relative;
  z-index: 1;
  max-width: 50%;
}

.welcome-icon {
  font-size: 36px;
  margin-bottom: 12px;
  animation: bounce 1s ease infinite;
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.welcome-title {
  margin: 0 0 15px 0; 
  font-size: 30px; 
  font-weight: 800;
  letter-spacing: -0.5px;
}

.username {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  text-shadow: none;
}

.welcome-desc {
  font-size: 16px;
  opacity: 0.95;
  margin-bottom: 8px;
  line-height: 1.6;
}

.welcome-tip {
  font-size: 14px;
  opacity: 0.85;
  margin-top: 0;
}

.highlight { 
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  font-weight: 700; 
  font-size: 1.35em;
  text-shadow: none;
  padding: 0 4px;
}

/* 倒计时盒子 */
.countdown-box {
  position: relative;
  z-index: 1;
  text-align: center;
  background: rgba(255, 255, 255, 0.12);
  backdrop-filter: blur(12px);
  padding: 25px 35px;
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.2);
}

.countdown-ring {
  position: relative;
  width: 100px;
  height: 100px;
  margin: 0 auto 12px;
  background: linear-gradient(135deg, rgba(251, 191, 36, 0.2), rgba(250, 146, 61, 0.2));
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border: 3px solid rgba(251, 191, 36, 0.5);
}

.countdown-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.countdown-num {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  line-height: 1;
}

/* 统计卡片 */
.stat-card { 
  cursor: pointer; 
  transition: all 0.3s ease;
  border-radius: 12px;
}

.stat-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 24px rgba(96, 165, 250, 0.15);
}

.stat-content { display: flex; align-items: center; gap: 16px; }
.icon-box { 
  width: 52px; 
  height: 52px; 
  border-radius: 14px; 
  display: flex; 
  align-items: center; 
  justify-content: center; 
  font-size: 24px; 
  color: white; 
  transition: transform 0.3s ease;
}

.stat-card:hover .icon-box {
  transform: scale(1.1);
}

.blue { 
  background: linear-gradient(135deg, #60a5fa, #3b82f6); 
  box-shadow: 0 4px 12px rgba(96, 165, 250, 0.3);
} 
.green { 
  background: linear-gradient(135deg, #34d399, #10b981); 
  box-shadow: 0 4px 12px rgba(52, 211, 153, 0.3);
} 
.orange { 
  background: linear-gradient(135deg, #fbbf24, #f59e0b); 
  box-shadow: 0 4px 12px rgba(251, 191, 36, 0.3);
} 
.purple { 
  background: linear-gradient(135deg, #a78bfa, #8b5cf6); 
  box-shadow: 0 4px 12px rgba(167, 139, 250, 0.3);
}

.stat-info .num { 
  font-size: 28px; 
  font-weight: 700; 
  color: #0f172a;
}

.stat-info .label { color: #64748b; font-size: 14px; }

/* 卡片头部 */
.card-header { display: flex; justify-content: space-between; align-items: center; }
.title { 
  font-size: 17px; 
  font-weight: 700; 
  color: #0f172a;
  position: relative;
}

.title::before {
  content: '';
  position: absolute;
  left: -10px;
  top: 50%;
  transform: translateY(-50%);
  width: 3px;
  height: 18px;
  background: linear-gradient(135deg, #60a5fa, #a78bfa);
  border-radius: 2px;
}

/* 推荐岗位卡片 */
.post-card { 
  cursor: pointer; 
  transition: all 0.3s ease; 
  height: 170px; 
  position: relative; 
  overflow: hidden;
  border-radius: 12px;
  border: 1px solid #e2e8f0;
}

.post-card:hover { 
  transform: translateY(-6px); 
  border-color: rgba(96, 165, 250, 0.3);
  box-shadow: 0 12px 32px rgba(96, 165, 250, 0.15);
}

.post-tag { 
  position: absolute; 
  top: 12px; 
  right: 12px; 
  font-size: 11px; 
  background: linear-gradient(135deg, rgba(96, 165, 250, 0.15), rgba(167, 139, 250, 0.15));
  color: #3b82f6; 
  padding: 4px 10px; 
  border-radius: 20px; 
  font-weight: 500;
}

.post-title { 
  margin: 15px 0 10px 0; 
  font-size: 15px; 
  font-weight: 600;
  color: #1e293b;
  overflow: hidden; 
  text-overflow: ellipsis; 
  white-space: nowrap; 
}

.post-meta { 
  color: #64748b; 
  font-size: 12px; 
  display: flex; 
  flex-direction: column; 
  gap: 6px; 
}

.post-meta span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.post-rate { 
  margin-top: auto; 
  color: #10b981; 
  font-weight: 700; 
  font-size: 15px; 
}

/* 公告列表 */
.notice-item { 
  display: flex; 
  align-items: center; 
  gap: 10px; 
  padding: 12px 0; 
  border-bottom: 1px dashed #e2e8f0; 
  cursor: pointer; 
  transition: all 0.2s ease;
}

.notice-item:hover { 
  color: #14b8a6; 
  padding-left: 8px;
}

.notice-title { 
  overflow: hidden; 
  text-overflow: ellipsis; 
  white-space: nowrap; 
  flex: 1; 
  font-size: 14px;
  color: #334155;
}

/* 快捷入口 */
.quick-actions { display: flex; flex-direction: column; gap: 12px; }
.action-btn { 
  display: flex; 
  align-items: center; 
  gap: 12px; 
  padding: 14px 16px; 
  border-radius: 10px; 
  background: linear-gradient(135deg, #f0f9ff, #faf5ff);
  border: 1px solid rgba(96, 165, 250, 0.1);
  cursor: pointer; 
  transition: all 0.3s ease;
}

.action-btn:hover { 
  background: linear-gradient(135deg, rgba(96, 165, 250, 0.1), rgba(167, 139, 250, 0.1));
  transform: translateX(5px);
  border-color: rgba(96, 165, 250, 0.3);
}

.action-btn span {
  font-size: 14px;
  font-weight: 500;
  color: #334155;
}
</style>