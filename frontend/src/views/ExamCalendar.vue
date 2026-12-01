<template>
  <div class="exam-calendar-container">
    <div class="page-header">
      <h2>📅 报考日历</h2>
      <p>掌握各类公职考试时间节点，不错过任何报名机会</p>
    </div>

    <el-row :gutter="20">
      <el-col :span="16">
        <el-card>
          <template #header>
            <div class="calendar-header">
              <h3><el-icon><Calendar /></el-icon> 考试日历</h3>
              <el-button-group>
                <el-button @click="prevMonth">
                  <el-icon><ArrowLeft /></el-icon>
                </el-button>
                <el-button>{{ currentYear }}年{{ currentMonth }}月</el-button>
                <el-button @click="nextMonth">
                  <el-icon><ArrowRight /></el-icon>
                </el-button>
                <el-button @click="goToday">今天</el-button>
              </el-button-group>
            </div>
          </template>

          <div class="calendar-grid">
            <div class="weekday-header">
              <div v-for="day in weekdays" :key="day">{{ day }}</div>
            </div>
            <div class="days-grid">
              <div
                  v-for="(day, index) in calendarDays"
                  :key="index"
                  :class="['day-cell', getDayClass(day)]"
                  @click="selectDay(day)"
              >
                <span v-if="day.date" class="day-number">{{ day.date }}</span>
                <div v-if="day.events.length > 0" class="day-events">
                  <span
                      v-for="(event, eIndex) in day.events.slice(0, 2)"
                      :key="eIndex"
                      class="event-dot"
                      :style="{ backgroundColor: event.color }"
                      :title="event.name"
                  ></span>
                  <span v-if="day.events.length > 2" class="event-more">+{{ day.events.length - 2 }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>

        <el-card style="margin-top: 20px">
          <template #header><h3><el-icon><List /></el-icon> {{ currentYear }}年{{ currentMonth }}月考试安排</h3></template>
          <el-empty v-if="currentMonthEvents.length === 0" description="本月暂无考试安排" />
          <el-timeline v-else>
            <el-timeline-item
                v-for="event in currentMonthEvents"
                :key="event.id"
                :timestamp="event.date"
                placement="top"
            >
              <el-card :class="['event-card', event.type, { 'past-event': event.isPast }]">
                <div class="event-header">
                  <h4>{{ event.name }}</h4>
                  <el-tag :type="getEventTagType(event.type)">{{ getEventTypeName(event.type) }}</el-tag>
                </div>
                <div class="event-info">
                  <div class="info-item">
                    <el-icon><Location /></el-icon>
                    <span>{{ event.area }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon><Clock /></el-icon>
                    <span>{{ event.time }}</span>
                  </div>
                  <div class="info-item">
                    <el-icon><Document /></el-icon>
                    <span>{{ event.status }}</span>
                  </div>
                </div>
                <p class="event-desc">{{ event.description }}</p>
                <div class="event-actions">
                  <el-button size="small" type="primary" @click="addReminder(event)">
                    <el-icon><Bell /></el-icon> 设置提醒
                  </el-button>
                  <el-button size="small" @click="viewDetail(event)">
                    <el-icon><View /></el-icon> 查看详情
                  </el-button>
                </div>
              </el-card>
            </el-timeline-item>
          </el-timeline>
        </el-card>
      </el-col>

      <el-col :span="8">
        <el-card class="filter-card">
          <template #header><h3><el-icon><Filter /></el-icon> 考试类型</h3></template>
          <el-checkbox-group v-model="selectedTypes">
            <el-checkbox v-for="type in examTypes" :key="type.value" :label="type.label" :value="type.value">
              {{ type.label }}
            </el-checkbox>
          </el-checkbox-group>
        </el-card>

        <el-card class="upcoming-card" style="margin-top: 20px">
          <template #header><h3><el-icon><Clock /></el-icon> 即将开始</h3></template>
          <el-empty v-if="upcomingEvents.length === 0" description="暂无即将开始的考试" />
          <div v-else class="upcoming-list">
            <div
                v-for="event in upcomingEvents"
                :key="event.id"
                class="upcoming-item"
                @click="viewDetail(event)"
            >
              <div class="countdown">
                <div class="countdown-num">{{ event.daysLeft }}</div>
                <div class="countdown-unit">天</div>
              </div>
              <div class="upcoming-info">
                <h5>{{ event.name }}</h5>
                <p>{{ event.date }} | {{ event.area }}</p>
              </div>
              <el-icon class="arrow"><ArrowRight /></el-icon>
            </div>
          </div>
        </el-card>

        <el-card class="stats-card" style="margin-top: 20px">
          <template #header><h3><el-icon><TrendCharts /></el-icon> 年度统计</h3></template>
          <div class="stats-grid">
            <div class="stat-item">
              <div class="stat-num">{{ stats.total }}</div>
              <div class="stat-label">全年考试</div>
            </div>
            <div class="stat-item">
              <div class="stat-num">{{ stats.completed }}</div>
              <div class="stat-label">已结束</div>
            </div>
            <div class="stat-item">
              <div class="stat-num">{{ stats.upcoming }}</div>
              <div class="stat-label">进行中</div>
            </div>
            <div class="stat-item">
              <div class="stat-num">{{ stats.notStarted }}</div>
              <div class="stat-label">未开始</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 当日考试安排弹窗 -->
    <el-dialog 
        v-model="dayEventsVisible" 
        :title="selectedDay ? `${currentYear}年${currentMonth}月${selectedDay.date}日考试安排` : '考试安排'" 
        width="600px"
    >
      <div v-if="selectedDayEvents.length === 0" class="empty-state">
        <el-empty description="当日暂无考试安排" />
      </div>
      <div v-else class="day-events-list">
        <div 
            v-for="event in selectedDayEvents" 
            :key="event.id" 
            class="day-event-item"
            @click="viewDetail(event)"
        >
          <div class="event-color" :style="{ backgroundColor: event.color }"></div>
          <div class="event-content">
            <h4>{{ event.name }}</h4>
            <div class="event-meta">
              <span><el-icon><Clock /></el-icon> {{ event.time }}</span>
              <span><el-icon><Location /></el-icon> {{ event.area }}</span>
            </div>
            <p class="event-summary">{{ event.description }}</p>
          </div>
          <el-icon class="event-arrow"><ArrowRight /></el-icon>
        </div>
      </div>
    </el-dialog>

    <!-- 报名详情对话框 -->
    <el-dialog v-model="detailVisible" title="报名详情" width="800px">
      <div class="exam-detail" v-if="currentEvent">
        <div class="detail-header">
          <h3>{{ currentEvent.name }}</h3>
          <el-tag :type="getEventTagType(currentEvent.type)" size="large">
            {{ getEventTypeName(currentEvent.type) }}
          </el-tag>
        </div>

        <el-divider />

        <div class="detail-content">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="报名时间">
              <el-icon><Clock /></el-icon> {{ currentEvent.time }}
            </el-descriptions-item>
            <el-descriptions-item label="报名日期">
              <el-icon><Calendar /></el-icon> {{ currentEvent.date }}
            </el-descriptions-item>
            <el-descriptions-item label="考试地区">
              <el-icon><Location /></el-icon> {{ currentEvent.area }}
            </el-descriptions-item>
            <el-descriptions-item label="当前状态">
              <el-tag :type="currentEvent.status === '报名中' ? 'success' : 'info'">
                {{ currentEvent.status }}
              </el-tag>
            </el-descriptions-item>
          </el-descriptions>

          <el-divider content-position="left">详细信息</el-divider>

          <div class="description-box">
            <p>{{ currentEvent.description }}</p>
          </div>

          <el-divider content-position="left">报名须知</el-divider>

          <div class="requirements-box">
            <h4>报考条件：</h4>
            <ul>
              <li>具有中华人民共和国国籍</li>
              <li>年龄一般为18周岁以上、35周岁以下</li>
              <li>拥护中华人民共和国宪法，拥护中国共产党领导和社会主义制度</li>
              <li>具有良好的政治素质和道德品行</li>
              <li>具有正常履行职责的身体条件和心理素质</li>
              <li>具有符合职位要求的工作能力</li>
              <li>具有大学专科及以上文化程度</li>
            </ul>

            <h4 style="margin-top: 20px;">报名材料：</h4>
            <ul>
              <li>本人有效居民身份证</li>
              <li>学历学位证书</li>
              <li>近期免冠照片（电子版）</li>
              <li>报名登记表（网上填写）</li>
            </ul>
          </div>
        </div>

        <div class="detail-footer">
          <el-button type="primary" size="large" @click="goToApply(currentEvent)">
            <el-icon><Right /></el-icon> 前往报名
          </el-button>
          <el-button size="large" @click="addReminder(currentEvent)">
            <el-icon><Bell /></el-icon> 设置提醒
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import {
  Calendar, ArrowLeft, ArrowRight, List, Location,
  Clock, Document, Bell, View, Filter, TrendCharts, Right
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const weekdays = ['日', '一', '二', '三', '四', '五', '六']
const examTypes = [
  { label: '国考', value: '国考', color: '#409EFF' },
  { label: '省考', value: '省考', color: '#67C23A' },
  { label: '事业单位', value: '事业单位', color: '#E6A23C' },
  { label: '选调生', value: '选调生', color: '#F56C6C' },
  { label: '三支一扶', value: '三支一扶', color: '#909399' }
]

const now = new Date()
const currentYear = ref(now.getFullYear())
const currentMonth = ref(now.getMonth() + 1)
const selectedTypes = ref(['国考', '省考', '事业单位'])
const detailVisible = ref(false)
const currentEvent = ref(null)

// ✅ 修复：将考试日期更新到2026年，确保日历能显示数据
const mockEvents = [
  { id: 1, name: '2026年国家公务员考试报名', date: `${currentYear.value}-08-15`, time: '09:00-18:00', area: '全国', type: '国考', status: '报名中', description: '中央机关及其直属机构2026年度考试录用公务员报名', color: '#409EFF' },
  { id: 2, name: '2026年国家公务员考试笔试', date: `${currentYear.value}-11-24`, time: '09:00-17:00', area: '全国', type: '国考', status: '未开始', description: '公共科目笔试，包括行政职业能力测验和申论', color: '#409EFF' },
  { id: 3, name: '北京市公务员考试报名', date: `${currentYear.value}-11-01`, time: '09:00-18:00', area: '北京', type: '省考', status: '即将开始', description: '北京市各级机关2026年度考试录用公务员', color: '#67C23A' },
  { id: 4, name: '上海市公务员考试报名', date: `${currentYear.value}-11-05`, time: '09:00-18:00', area: '上海', type: '省考', status: '即将开始', description: '上海市2026年度考试录用公务员', color: '#67C23A' },
  { id: 5, name: '中央事业单位招聘', date: `${currentYear.value}-10-20`, time: '09:00-18:00', area: '全国', type: '事业单位', status: '未开始', description: '中央事业单位公开招聘工作人员', color: '#E6A23C' },
  { id: 6, name: '选调生报名', date: `${currentYear.value}-11-10`, time: '09:00-18:00', area: '全国', type: '选调生', status: '未开始', description: '2026年度中央选调生选拔', color: '#F56C6C' },
  { id: 7, name: '三支一扶招募', date: `${currentYear.value}-10-25`, time: '09:00-18:00', area: '全国', type: '三支一扶', status: '即将开始', description: '2026年高校毕业生三支一扶计划招募', color: '#909399' },
  // ✅ 添加5月份的考试，确保当前月份有数据显示
  { id: 8, name: '2026年事业单位联考报名', date: `${currentYear.value}-05-20`, time: '09:00-18:00', area: '全国', type: '事业单位', status: '即将开始', description: '2026年上半年事业单位公开招聘分类考试', color: '#E6A23C' },
  { id: 9, name: '三支一扶报名', date: `${currentYear.value}-05-25`, time: '09:00-18:00', area: '全国', type: '三支一扶', status: '即将开始', description: '2026年三支一扶招募报名开始', color: '#909399' }
]

const calendarDays = computed(() => {
  const days = []
  const firstDay = new Date(currentYear.value, currentMonth.value - 1, 1)
  const lastDay = new Date(currentYear.value, currentMonth.value, 0)
  const startPadding = firstDay.getDay()

  for (let i = 0; i < startPadding; i++) {
    days.push({ date: null, events: [] })
  }

  for (let i = 1; i <= lastDay.getDate(); i++) {
    const dateStr = `${currentYear.value}-${String(currentMonth.value).padStart(2, '0')}-${String(i).padStart(2, '0')}`
    const dayEvents = mockEvents.filter(e => e.date === dateStr && selectedTypes.value.includes(e.type))
    days.push({ date: i, dateStr, events: dayEvents })
  }

  const remaining = 42 - days.length
  for (let i = 0; i < remaining; i++) {
    days.push({ date: null, events: [] })
  }

  return days
})

const currentMonthEvents = computed(() => {
  const today = new Date()
  today.setHours(0, 0, 0, 0)
  
  return mockEvents.filter(e => {
    const eventMonth = new Date(e.date).getMonth() + 1
    const eventYear = new Date(e.date).getFullYear()
    return eventMonth === currentMonth.value && eventYear === currentYear.value && selectedTypes.value.includes(e.type)
  }).sort((a, b) => {
    const aDate = new Date(a.date)
    const bDate = new Date(b.date)
    aDate.setHours(0, 0, 0, 0)
    bDate.setHours(0, 0, 0, 0)
    
    const aPast = aDate < today
    const bPast = bDate < today
    
    if (aPast && !bPast) return 1
    if (!aPast && bPast) return -1
    return aDate - bDate
  }).map(e => {
    const eventDate = new Date(e.date)
    eventDate.setHours(0, 0, 0, 0)
    return {
      ...e,
      isPast: eventDate < today
    }
  })
})

const upcomingEvents = computed(() => {
  return mockEvents
      .filter(e => {
        const eventDate = new Date(e.date)
        const today = new Date()
        return eventDate >= today && selectedTypes.value.includes(e.type)
      })
      .sort((a, b) => new Date(a.date) - new Date(b.date))
      .slice(0, 5)
      .map(e => ({
        ...e,
        daysLeft: Math.ceil((new Date(e.date) - new Date()) / (1000 * 60 * 60 * 24))
      }))
})

const stats = computed(() => {
  const total = mockEvents.length
  const completed = mockEvents.filter(e => new Date(e.date) < new Date()).length
  const upcoming = mockEvents.filter(e => e.status === '报名中').length
  const notStarted = mockEvents.filter(e => e.status === '未开始' || e.status === '即将开始').length
  return { total, completed, upcoming, notStarted }
})

const prevMonth = () => {
  if (currentMonth.value === 1) {
    currentMonth.value = 12
    currentYear.value--
  } else {
    currentMonth.value--
  }
}

const nextMonth = () => {
  if (currentMonth.value === 12) {
    currentMonth.value = 1
    currentYear.value++
  } else {
    currentMonth.value++
  }
}

const goToday = () => {
  currentYear.value = now.getFullYear()
  currentMonth.value = now.getMonth() + 1
}

const getDayClass = (day) => {
  if (!day.date) return 'empty'
  const today = new Date()
  const dayDate = new Date(currentYear.value, currentMonth.value - 1, day.date)
  today.setHours(0, 0, 0, 0)
  dayDate.setHours(0, 0, 0, 0)
  
  const isPast = dayDate < today
  const isToday = day.date === today.getDate() &&
      currentMonth.value === today.getMonth() + 1 &&
      currentYear.value === today.getFullYear()
  
  if (isToday) return 'today'
  if (isPast && day.events.length > 0) return 'has-events past-events'
  if (day.events.length > 0) return 'has-events'
  if (isPast) return 'past'
  return ''
}

const getEventTagType = (type) => {
  const types = { '国考': 'primary', '省考': 'success', '事业单位': 'warning', '选调生': 'danger', '三支一扶': 'info' }
  return types[type] || 'info'
}

const getEventTypeName = (type) => {
  const names = { '国考': '国家公务员', '省考': '省级公务员', '事业单位': '事业单位', '选调生': '选调生', '三支一扶': '三支一扶' }
  return names[type] || type
}

const selectedDay = ref(null)
const dayEventsVisible = ref(false)
const selectedDayEvents = ref([])

const selectDay = (day) => {
  if (!day.date || day.events.length === 0) return
  
  selectedDay.value = day
  selectedDayEvents.value = day.events
  dayEventsVisible.value = true
}

const addReminder = (event) => {
  ElMessage.success(`已为「${event.name}」设置提醒`)
}

// 查看报名详情
const viewDetail = (event) => {
  currentEvent.value = event
  detailVisible.value = true
}

// 前往报名
const goToApply = (event) => {
  ElMessage.success(`正在跳转到「${event.name}」报名页面...`)
  // 这里可以添加实际的跳转逻辑
  // window.open('报名网址', '_blank')
}

</script>

<style scoped>
.exam-calendar-container {
  padding: 0;
}

.page-header {
  margin-bottom: 20px;
}

.page-header h2 {
  font-size: 24px;
  margin-bottom: 8px;
}

.page-header p {
  color: #666;
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.calendar-grid {
  margin-top: 20px;
}

.weekday-header {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  text-align: center;
  padding: 10px 0;
  background: #f8f9fa;
  border-radius: 8px;
  font-weight: bold;
}

.days-grid {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 5px;
  margin-top: 5px;
}

.day-cell {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
}

.day-cell.empty {
  background: transparent;
}

.day-cell:hover:not(.empty) {
  background: #e8f4fd;
}

.day-cell.today {
  background: #409EFF;
  color: white;
}

.day-cell.has-events {
  background: #fff3e6;
}

.day-cell.past {
  color: #ccc;
}

.day-cell.past-events {
  background: #f0f0f0;
}

.day-cell.past-events .day-number {
  color: #999;
}

.day-cell.past-events .event-dot {
  opacity: 0.4;
}

.day-number {
  font-size: 16px;
}

.day-events {
  position: absolute;
  bottom: 4px;
  display: flex;
  gap: 3px;
}

.event-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
}

.event-more {
  font-size: 10px;
  color: #666;
}

.event-card {
  margin-bottom: 10px;
  transition: opacity 0.3s;
}

.event-card.past-event {
  opacity: 0.6;
  background: #fafafa;
}

.event-card.past-event .event-header h4 {
  color: #999;
}

.event-card.past-event .event-info {
  color: #aaa;
}

.event-card.past-event .event-desc {
  color: #bbb;
}

.event-card.past-event .el-button {
  opacity: 0.5;
  pointer-events: none;
}

.event-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 10px;
}

.event-header h4 {
  margin: 0;
}

.event-info {
  display: flex;
  gap: 20px;
  margin-bottom: 10px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #666;
  font-size: 14px;
}

.event-desc {
  color: #666;
  font-size: 14px;
  margin-bottom: 15px;
}

.event-actions {
  display: flex;
  gap: 10px;
}

.filter-card {
  height: fit-content;
}

.upcoming-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.upcoming-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.upcoming-item:hover {
  background: #e8f4fd;
}

.countdown {
  text-align: center;
}

.countdown-num {
  font-size: 28px;
  font-weight: bold;
  color: #409EFF;
}

.countdown-unit {
  font-size: 12px;
  color: #666;
}

.upcoming-info h5 {
  margin: 0 0 5px 0;
}

.upcoming-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.stat-item {
  text-align: center;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
}

.stat-num {
  font-size: 24px;
  font-weight: bold;
  color: #409EFF;
}

.stat-label {
  color: #666;
}

.day-events-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.day-event-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.day-event-item:hover {
  background: #e8f4fd;
  transform: translateX(5px);
}

.event-color {
  width: 8px;
  height: 100%;
  min-height: 60px;
  border-radius: 4px;
}

.event-content {
  flex: 1;
}

.event-content h4 {
  margin: 0 0 8px 0;
  font-size: 15px;
}

.event-meta {
  display: flex;
  gap: 15px;
  margin-bottom: 8px;
  color: #666;
  font-size: 13px;
}

.event-summary {
  margin: 0;
  color: #999;
  font-size: 13px;
  line-height: 1.5;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.event-arrow {
  color: #ccc;
  font-size: 18px;
}

/* 报名详情样式 */
.exam-detail {
  line-height: 1.8;
}

.detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.detail-header h3 {
  margin: 0;
  font-size: 24px;
  color: #303133;
}

.detail-content {
  margin: 20px 0;
}

.description-box {
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin: 15px 0;
}

.description-box p {
  margin: 0;
  color: #606266;
  line-height: 1.8;
}

.requirements-box {
  padding: 15px;
  background: #fff9e6;
  border-left: 4px solid #E6A23C;
  border-radius: 4px;
  margin: 15px 0;
}

.requirements-box h4 {
  margin: 0 0 10px 0;
  color: #303133;
  font-size: 16px;
}

.requirements-box ul {
  margin: 0;
  padding-left: 20px;
  color: #606266;
}

.requirements-box li {
  margin-bottom: 5px;
  line-height: 1.6;
}

.detail-footer {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}
</style>