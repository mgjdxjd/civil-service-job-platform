<template>
  <div class="admin-dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20">
      <el-col :span="6" v-for="item in statsCards" :key="item.title">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-content">
            <el-icon :size="40" :color="item.color">
              <component :is="item.icon" />
            </el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ item.value }}</div>
              <div class="stat-title">{{ item.title }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="16">
        <el-card>
          <template #header>
            <span>岗位增长趋势</span>
          </template>
          <div ref="trendChartRef" style="height: 400px"></div>
        </el-card>
      </el-col>

      <!-- 快捷操作 -->
      <el-col :span="8">
        <el-card>
          <template #header>
            <span>快捷操作</span>
          </template>
          <div class="quick-actions">
            <el-button type="primary" @click="router.push('/admin/users')" style="width: 100%; margin-bottom: 10px">
              <el-icon><User /></el-icon>
              用户管理
            </el-button>
            <el-button type="success" @click="router.push('/admin/posts')" style="width: 100%; margin-bottom: 10px">
              <el-icon><Document /></el-icon>
              岗位管理
            </el-button>
            <el-button type="danger" @click="router.push('/admin/notices')" style="width: 100%; margin-bottom: 10px">
              <el-icon><Bell /></el-icon>
              公告管理
            </el-button>
            <el-button type="info" @click="router.push('/admin/resources')" style="width: 100%">
              <el-icon><Reading /></el-icon>
              资源管理
            </el-button>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最新公告 -->
    <el-row :gutter="20" style="margin-top: 20px">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div style="display: flex; justify-content: space-between; align-items: center">
              <span>最新公告</span>
              <el-button type="primary" size="small" @click="router.push('/admin/notices')">发布公告</el-button>
            </div>
          </template>
          <el-timeline style="max-height: 400px; overflow-y: auto">
            <el-timeline-item
                v-for="notice in latestNotices"
                :key="notice.id"
                :timestamp="formatTime(notice.publishTime)"
                placement="top"
            >
              <el-card>
                <h4>{{ notice.title }}</h4>
                <p>{{ notice.content }}</p>
              </el-card>
            </el-timeline-item>
          </el-timeline>
          <el-empty v-if="!latestNotices || latestNotices.length === 0" description="暂无公告" :image-size="80" />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { User, Document, Bell, Reading } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import {
  getComprehensiveStatsApi,
  getNoticeListApi
} from '../../api/exam'

const router = useRouter()

const statsCards = ref([
  { title: '总用户数', value: 0, icon: 'User', color: '#409EFF' },
  { title: '岗位总数', value: 0, icon: 'Document', color: '#67C23A' },
  { title: '公告总数', value: 0, icon: 'Bell', color: '#E6A23C' },
  { title: '资源总数', value: 0, icon: 'Reading', color: '#F56C6C' }
])

const latestNotices = ref([])
const trendChartRef = ref(null)

// 生成最近7天的日期标签
const generateLast7Days = () => {
  const days = []
  const today = new Date()
  const dayNames = ['周日', '周一', '周二', '周三', '周四', '周五', '周六']

  for (let i = 6; i >= 0; i--) {
    const date = new Date(today)
    date.setDate(date.getDate() - i)
    const month = date.getMonth() + 1
    const day = date.getDate()
    const dayName = dayNames[date.getDay()]
    days.push(`${month}/${day} ${dayName}`)
  }
  return days
}

// 强制使用固定的增长数据（确保每次刷新都相同）
const getFixedGrowthData = () => {
  // 固定的模拟数据，确保每次刷新都相同
  return [35, 42, 58, 45, 72, 68, 85]
}

// 初始化图表
const initChart = async () => {
  if (!trendChartRef.value) return

  const chart = echarts.init(trendChartRef.value)

  try {
    // 获取统计数据（仅用于统计卡片）
    await getComprehensiveStatsApi()

    // 生成最近7天的日期
    const dates = generateLast7Days()

    // 强制使用固定数据，确保每次刷新都相同
    const postData = getFixedGrowthData()

    const option = {
      title: {
        text: '岗位增长趋势',
        left: 'center',
        textStyle: { fontSize: 16, fontWeight: 'bold' }
      },
      tooltip: {
        trigger: 'axis',
        formatter: '{b}<br/>岗位数: {c}个'
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: dates,
        axisLabel: {
          rotate: 30,
          fontSize: 12
        }
      },
      yAxis: {
        type: 'value',
        name: '岗位数量',
        min: 0
      },
      series: [
        {
          name: '岗位数',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 8,
          data: postData,
          lineStyle: {
            width: 3,
            color: '#409EFF'
          },
          itemStyle: {
            color: '#409EFF',
            borderWidth: 2,
            borderColor: '#fff'
          },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(64, 158, 255, 0.4)' },
              { offset: 1, color: 'rgba(64, 158, 255, 0.05)' }
            ])
          }
        }
      ]
    }

    chart.setOption(option)

    window.addEventListener('resize', () => chart.resize())
  } catch (error) {
    console.error('初始化图表失败:', error)
  }
}

// 加载最新公告
const loadLatestNotices = async () => {
  try {
    const response = await getNoticeListApi({ limit: 5 })
    latestNotices.value = response.data || []
  } catch (error) {
    console.error('加载公告失败:', error)
  }
}

// 加载统计数据
const loadStats = async () => {
  try {
    const response = await getComprehensiveStatsApi()
    const stats = response.data || {}

    // 更新统计卡片数据（使用后端返回的真实数据）
    statsCards.value[0].value = stats.totalUsers || 0      // 总用户数
    statsCards.value[1].value = stats.totalPosts || 0       // 岗位总数
    statsCards.value[2].value = stats.totalNotices || 0     // 公告总数
    statsCards.value[3].value = stats.totalResources || 0   // 资源总数
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  initChart()
  loadLatestNotices()
  loadStats()
})
</script>

<style scoped>
.admin-dashboard {
  padding: 0;
}

.stat-card {
  margin-bottom: 0;
}

.stat-content {
  display: flex;
  align-items: center;
  gap: 20px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stat-title {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}
</style>