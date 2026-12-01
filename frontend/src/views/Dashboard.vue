<template>
  <div class="dashboard-container">
    <el-card class="header-card">
      <template #header>
        <div class="card-header">
          <span>📊 数据可视化大屏</span>
          <div class="header-actions">
            <el-tag type="info" effect="plain">实时展示岗位分布、历年上岸率趋势与预测分析</el-tag>
          </div>
        </div>
      </template>
    </el-card>

    <!-- 统计卡片 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon :size="40" color="#409EFF"><DataAnalysis /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.totalPosts }}</div>
              <div class="stat-label">总岗位数</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon :size="40" color="#67C23A"><Grid /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.examTypes }}类</div>
              <div class="stat-label">考试类型</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="stat-card">
            <el-icon :size="40" color="#E6A23C"><Location /></el-icon>
            <div class="stat-info">
              <div class="stat-value">{{ statistics.regions }}</div>
              <div class="stat-label">覆盖地区</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 图表区域 -->
    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>📈 岗位类型分布</span>
          </template>
          <div ref="typeChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card>
          <template #header>
            <span>🗺️ 各地区岗位数量</span>
          </template>
          <div ref="regionChartRef" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span> 上岸率趋势预测 (岗位#1)</span>
          </template>
          <div ref="trendChartRef" class="chart-container-large"></div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import { ElMessage } from 'element-plus'
import { DataAnalysis, Grid, Location } from '@element-plus/icons-vue'
import * as echarts from 'echarts'
import { getStatisticsApi } from '@/api/exam'

const statistics = ref({
  totalPosts: 0,
  examTypes: 0,
  regions: 0
})

const typeChartRef = ref(null)
const regionChartRef = ref(null)
const trendChartRef = ref(null)

let typeChart = null
let regionChart = null
let trendChart = null

// 初始化图表
const initCharts = () => {
  if (typeChartRef.value) {
    typeChart = echarts.init(typeChartRef.value)
  }
  if (regionChartRef.value) {
    regionChart = echarts.init(regionChartRef.value)
  }
  if (trendChartRef.value) {
    trendChart = echarts.init(trendChartRef.value)
  }
}

// 加载统计数据
const loadStatistics = async () => {
  try {
    const res = await getStatisticsApi()
    if (res.code === 200 && res.data) {
      const data = res.data
      statistics.value = {
        totalPosts: data.totalPosts || 0,
        examTypes: data.postsByType ? Object.keys(data.postsByType).length : 0,
        regions: data.postsByArea ? Object.keys(data.postsByArea).length : 0
      }
      
      const chartData = {
        typeDistribution: data.postsByType || {
          '综合管理类': 356, '行政执法类': 289, '专业技术类': 245, '基层工作类': 198, '其他': 170
        },
        regionDistribution: data.postsByArea || {
          '北京': 156, '上海': 142, '广东': 198, '浙江': 134, '江苏': 145, '山东': 123, '四川': 98, '湖北': 87, '其他': 175
        },
        trendData: {
          years: ['2020', '2021', '2022', '2023', '2024', '2025', '2026预测'],
          rates: [12.5, 13.2, 11.8, 14.5, 15.2, 16.8, 18.3]
        }
      }
      renderCharts(chartData)
    }
  } catch (error) {
    console.error('加载统计数据失败，使用模拟数据', error)
    ElMessage.warning('后端接口不可用，显示模拟数据')
    useMockData()
  }
}

// 使用模拟数据
const useMockData = () => {
  // 模拟统计数据
  statistics.value = {
    totalPosts: 1258,
    examTypes: 5,
    regions: 32
  }

  // 模拟岗位类型分布
  renderCharts({
    typeDistribution: {
      '综合管理类': 356,
      '行政执法类': 289,
      '专业技术类': 245,
      '基层工作类': 198,
      '其他': 170
    },
    regionDistribution: {
      '北京': 156,
      '上海': 142,
      '广东': 198,
      '浙江': 134,
      '江苏': 145,
      '山东': 123,
      '四川': 98,
      '湖北': 87,
      '其他': 175
    },
    trendData: {
      years: ['2020', '2021', '2022', '2023', '2024', '2025', '2026预测'],
      rates: [12.5, 13.2, 11.8, 14.5, 15.2, 16.8, 18.3]
    }
  })
}

// 渲染图表
const renderCharts = (data) => {
  // 岗位类型分布饼图
  if (typeChart && data.typeDistribution) {
    const typeData = Object.entries(data.typeDistribution).map(([name, value]) => ({ name, value }))
    typeChart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      legend: { orient: 'vertical', left: 'left' },
      series: [{
        type: 'pie',
        radius: '60%',
        data: typeData,
        emphasis: {
          itemStyle: {
            shadowBlur: 10,
            shadowOffsetX: 0,
            shadowColor: 'rgba(0, 0, 0, 0.5)'
          }
        }
      }]
    })
  }

  // 地区分布柱状图
  if (regionChart && data.regionDistribution) {
    const regions = Object.keys(data.regionDistribution)
    const values = Object.values(data.regionDistribution)
    regionChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: regions,
        axisLabel: { rotate: 45 }
      },
      yAxis: { type: 'value', name: '岗位数' },
      series: [{
        data: values,
        type: 'bar',
        itemStyle: { color: '#409EFF' }
      }]
    })
  }

  // 趋势折线图
  if (trendChart && data.trendData) {
    trendChart.setOption({
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: data.trendData.years
      },
      yAxis: {
        type: 'value',
        name: '上岸率 (%)',
        min: 0,
        max: 25
      },
      series: [{
        data: data.trendData.rates,
        type: 'line',
        smooth: true,
        itemStyle: { color: '#67C23A' },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0.05)' }
          ])
        },
        markPoint: {
          data: [
            { type: 'max', name: '最大值' },
            { type: 'min', name: '最小值' }
          ]
        }
      }]
    })
  }
}

// 窗口大小改变时重新渲染图表
const handleResize = () => {
  typeChart?.resize()
  regionChart?.resize()
  trendChart?.resize()
}

onMounted(() => {
  initCharts()
  loadStatistics()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  typeChart?.dispose()
  regionChart?.dispose()
  trendChart?.dispose()
})
</script>

<style scoped>
.dashboard-container {
  padding: 20px;
}

.header-card {
  margin-bottom: 20px;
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

.stat-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 10px;
}

.stat-info {
  flex: 1;
}

.stat-value {
  font-size: 32px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 5px;
}

.stat-label {
  font-size: 14px;
  color: #909399;
}

.chart-container {
  height: 350px;
  width: 100%;
}

.chart-container-large {
  height: 400px;
  width: 100%;
}
</style>