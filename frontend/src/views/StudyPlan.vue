<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { MagicStick, Calendar, Download, List, Select, CircleClose, Clock, InfoFilled, Aim, Top, Reading, OfficeBuilding } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { generatePlanApi } from '@/api/exam'

const userStore = useUserStore()
const router = useRouter()

const form = reactive({
  examType: '国家公务员考试',
  preparationTime: 3,
  dailyHours: 4,
  studyStyle: 'systematic',
  weakPoints: []
})

const generatedPlan = ref(null)
const loading = ref(false)
const activeSection = ref('basic')
const activeTab = ref('strategy')

// 清理AI响应中的特殊符号
const cleanAiResponse = (content) => {
  if (!content) return content
  let result = content
  // 移除Markdown特殊符号
  result = result.replace(/[#*`~\^]/g, '')
  // 移除多余空行
  result = result.replace(/\n{3,}/g, '\n\n')
  return result
}

// 从 localStorage 恢复之前生成的计划
const restorePlan = () => {
  try {
    const saved = localStorage.getItem('studyPlan')
    if (saved) {
      const parsed = JSON.parse(saved)
      generatedPlan.value = parsed
      activeSection.value = 'plan'
      // 恢复表单数据
      Object.assign(form, JSON.parse(localStorage.getItem('studyPlanForm') || '{}'))
      ElMessage.info('已恢复上次的备考计划')
    }
  } catch (e) {
    console.error('恢复备考计划失败:', e)
  }
}

// 保存计划到 localStorage
const savePlan = () => {
  try {
    if (generatedPlan.value) {
      localStorage.setItem('studyPlan', JSON.stringify(generatedPlan.value))
      localStorage.setItem('studyPlanForm', JSON.stringify(form))
    }
  } catch (e) {
    console.error('保存备考计划失败:', e)
  }
}

const styleOptions = [
  { label: '系统学习', value: 'systematic', desc: '按章节循序渐进，基础扎实' },
  { label: '题海战术', value: 'practice', desc: '大量刷题，以练代学' },
  { label: '冲刺备考', value: 'sprint', desc: '重点突破，模拟实战' },
  { label: '灵活安排', value: 'flexible', desc: '时间碎片化，灵活调整' }
]

const weakPointOptions = [
  { label: '言语理解', value: 'language' },
  { label: '判断推理', value: 'reasoning' },
  { label: '资料分析', value: 'data' },
  { label: '数量关系', value: 'math' },
  { label: '常识判断', value: 'general' },
  { label: '申论写作', value: 'writing' },
  { label: '面试表达', value: 'interview' }
]

// 生成模拟AI建议
const generateMockAdvice = () => {
  const weakPointMap = {
    'language': '言语理解',
    'reasoning': '判断推理',
    'data': '资料分析',
    'math': '数量关系',
    'general': '常识判断',
    'writing': '申论写作',
    'interview': '面试表达'
  }

  const weakPointLabels = form.weakPoints.map(p => weakPointMap[p] || p)

  let strategyAdvice = ''
  if (form.studyStyle === 'systematic') {
    strategyAdvice = '建议按章节循序渐进学习，每天保持固定学习时间，注重基础知识的积累和理解。建议制定详细的学习计划，每天完成既定任务后再休息。'
  } else if (form.studyStyle === 'practice') {
    strategyAdvice = '题海战术适合有一定基础的考生，建议每天至少完成200道题目，建立错题本定期回顾。注意总结解题技巧和规律。'
  } else if (form.studyStyle === 'sprint') {
    strategyAdvice = '冲刺阶段建议以模拟考试为主，严格按照考试时间进行训练，适应考试节奏。重点突破高频考点和易错题型。'
  } else {
    strategyAdvice = '灵活安排适合时间不固定的考生，建议利用碎片时间进行专项练习，每天保证核心知识点的学习。'
  }

  const focusAdvice = weakPointLabels.length > 0 
    ? `您的薄弱模块为：${weakPointLabels.join('、')}。建议每天安排专门时间针对这些模块进行强化训练，优先攻克基础题型，再逐步提升难度。`
    : '建议全面复习各模块，不要偏科。可以通过模拟测试发现自己的薄弱环节，有针对性地进行提升。'

  return {
    strategy: strategyAdvice,
    focus: focusAdvice
  }
}

// 使用DeepSeek API生成备考建议
const generateAiAdvice = async () => {
  const weakPointMap = {
    'language': '言语理解',
    'reasoning': '判断推理',
    'data': '资料分析',
    'math': '数量关系',
    'general': '常识判断',
    'writing': '申论写作',
    'interview': '面试表达'
  }

  const weakPointLabels = form.weakPoints.map(p => weakPointMap[p] || p)

  const prompt = `请为准备${form.examType}的考生生成备考建议：

基本情况：
- 备考时间：${form.preparationTime}个月
- 每日学习时间：${form.dailyHours}小时
- 学习风格：${form.studyStyle === 'systematic' ? '系统学习' : form.studyStyle === 'practice' ? '题海战术' : form.studyStyle === 'sprint' ? '冲刺备考' : '灵活安排'}
- 薄弱模块：${weakPointLabels.length > 0 ? weakPointLabels.join('、') : '无'}

请给出详细的备考策略建议，包括学习计划安排、各阶段重点、以及针对薄弱模块的提升方法。

用中文输出，简洁明了。`

  // DeepSeek API 配置
  const deepseekApiKey = import.meta.env.VITE_DEEPSEEK_API_KEY || ''
  const deepseekUrl = 'https://api.deepseek.com/v1/chat/completions'

  try {
    const response = await fetch(deepseekUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${deepseekApiKey}`
      },
      body: JSON.stringify({
        model: 'deepseek-chat',
        messages: [
          {
            role: 'system',
            content: '你是一位专业的公务员考试备考专家，擅长制定备考计划和学习策略。'
          },
          {
            role: 'user',
            content: prompt
          }
        ],
        temperature: 0.7,
        max_tokens: 1000
      })
    })

    if (!response.ok) {
      const errorData = await response.json().catch(() => null)
      const errorMsg = errorData?.error?.message || `HTTP ${response.status}`
      console.error(`DeepSeek API请求失败: ${errorMsg}`)
      
      // 401错误提示用户检查API Key
      if (response.status === 401) {
        ElMessage.warning('AI分析服务暂不可用，已使用模拟数据。请检查API Key是否有效或是否需要充值。')
      }
      return null
    }

    const data = await response.json()
    if (data.error) {
      console.error('DeepSeek API错误:', data.error.message)
      return null
    }

    if (data.choices && data.choices[0] && data.choices[0].message && data.choices[0].message.content) {
      return data.choices[0].message.content
    }
    return null
  } catch (error) {
    console.error('DeepSeek API调用失败:', error)
    return null
  }
}

// 使用DeepSeek API生成重点突破建议
const generateFocusAdvice = async () => {
  const weakPointMap = {
    'language': '言语理解',
    'reasoning': '判断推理',
    'data': '资料分析',
    'math': '数量关系',
    'general': '常识判断',
    'writing': '申论写作',
    'interview': '面试表达'
  }

  const weakPointLabels = form.weakPoints.map(p => weakPointMap[p] || p)

  const prompt = `请针对以下薄弱模块给出提升建议：

薄弱模块：${weakPointLabels.length > 0 ? weakPointLabels.join('、') : '无'}
备考时间：${form.preparationTime}个月
每日学习时间：${form.dailyHours}小时

请给出详细的提升方法和学习计划。用中文输出。`

  try {
    const response = await fetch('https://api.deepseek.com/v1/chat/completions', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${import.meta.env.VITE_DEEPSEEK_API_KEY || ''}`
      },
      body: JSON.stringify({
        model: 'deepseek-chat',
        messages: [
          { role: 'system', content: '你是一位专业的公务员考试备考专家。' },
          { role: 'user', content: prompt }
        ],
        temperature: 0.7,
        max_tokens: 500
      })
    })

    if (!response.ok) return null
    const data = await response.json()
    if (data.error) return null
    return data.choices?.[0]?.message?.content || null
  } catch (error) {
    console.error('生成重点突破建议失败:', error)
    return null
  }
}

// 使用DeepSeek API生成学习资源建议
const generateResourceAdvice = async () => {
  const prompt = `请推荐公务员考试的学习资源：

考试类型：${form.examType}
备考时间：${form.preparationTime}个月
每日学习时间：${form.dailyHours}小时

请推荐以下类型的学习资源：
1. 教材和书籍
2. 在线课程平台
3. 刷题工具
4. 学习方法和技巧

用中文输出，简洁明了。`

  try {
    const response = await fetch('https://api.deepseek.com/v1/chat/completions', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${import.meta.env.VITE_DEEPSEEK_API_KEY || ''}`
      },
      body: JSON.stringify({
        model: 'deepseek-chat',
        messages: [
          { role: 'system', content: '你是一位专业的公务员考试备考资源推荐专家。' },
          { role: 'user', content: prompt }
        ],
        temperature: 0.7,
        max_tokens: 500
      })
    })

    if (!response.ok) return null
    const data = await response.json()
    if (data.error) return null
    return data.choices?.[0]?.message?.content || null
  } catch (error) {
    console.error('生成学习资源建议失败:', error)
    return null
  }
}

const generatePlan = async () => {
  loading.value = true
  try {
    const totalHours = form.preparationTime * 30 * form.dailyHours
    const weeks = form.preparationTime * 4

    // 并行调用DeepSeek API生成三个建议
    const [aiStrategy, aiFocus, aiResource] = await Promise.all([
      generateAiAdvice(),
      generateFocusAdvice(),
      generateResourceAdvice()
    ])

    const mockAdvice = generateMockAdvice()

    generatedPlan.value = {
      examType: form.examType,
      preparationTime: form.preparationTime,
      dailyHours: form.dailyHours,
      totalHours: totalHours,
      phases: [
        {
          name: '基础学习阶段',
          startWeek: 1,
          endWeek: Math.floor(weeks * 0.4),
          goal: '掌握各模块基础知识点，建立知识框架',
          tasks: [
            { name: '言语理解基础', description: '学习词汇积累、阅读理解技巧', estimatedHours: totalHours * 0.15, completed: false },
            { name: '判断推理基础', description: '学习逻辑判断、图形推理方法', estimatedHours: totalHours * 0.15, completed: false },
            { name: '资料分析基础', description: '学习数据处理、图表分析方法', estimatedHours: totalHours * 0.1, completed: false }
          ]
        },
        {
          name: '强化提升阶段',
          startWeek: Math.floor(weeks * 0.4) + 1,
          endWeek: Math.floor(weeks * 0.75),
          goal: '强化薄弱模块，提高解题速度和准确率',
          tasks: [
            { name: '模块专项训练', description: '针对薄弱模块进行强化练习', estimatedHours: totalHours * 0.2, completed: false },
            { name: '真题演练', description: '历年真题分类练习，总结出题规律', estimatedHours: totalHours * 0.15, completed: false }
          ]
        },
        {
          name: '冲刺模考阶段',
          startWeek: Math.floor(weeks * 0.75) + 1,
          endWeek: weeks,
          goal: '全真模拟考试，调整应试状态',
          tasks: [
            { name: '全真模拟考试', description: '按照考试时间进行模拟测试', estimatedHours: totalHours * 0.15, completed: false },
            { name: '错题回顾', description: '整理错题本，重点复习易错知识点', estimatedHours: totalHours * 0.1, completed: false }
          ]
        }
      ],
      recommendations: [
        { type: 'strategy', title: '学习策略建议', content: cleanAiResponse(aiStrategy || mockAdvice.strategy) },
        { type: 'focus', title: '重点突破方向', content: cleanAiResponse(aiFocus || mockAdvice.focus) },
        { type: 'resource', title: '推荐学习资源', content: cleanAiResponse(aiResource || '推荐使用历年真题、模拟试卷进行练习，配合在线课程系统学习。建议关注官方考试大纲变化，及时调整复习重点。') }
      ]
    }

    // 保存到本地存储
    savePlan()
    
    activeSection.value = 'plan'
    ElMessage.success('备考计划生成成功！')
  } catch (error) {
    console.error('生成备考计划失败:', error)
    ElMessage.error('生成失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

// 组件挂载时恢复计划
onMounted(() => {
  restorePlan()
})

const downloadPlan = () => {
  ElMessage.success('备考计划已导出')
}
</script>

<template>
  <div class="study-plan-page">
    <div class="page-header">
      <h2><el-icon><MagicStick /></el-icon> AI备考计划</h2>
      <p>根据您的个人情况和学习习惯，智能生成专属备考方案</p>
    </div>

    <div class="plan-container">
      <el-card class="form-card" v-show="activeSection === 'basic'">
        <template #header>
          <div class="card-header">
            <el-icon><List /></el-icon>
            <span>基本信息</span>
          </div>
        </template>

        <el-form :model="form" label-width="120px">
          <el-form-item label="考试类型">
            <el-select v-model="form.examType" style="width: 100%">
              <el-option label="国家公务员考试" value="国家公务员考试" />
              <el-option label="省级公务员考试" value="省级公务员考试" />
              <el-option label="事业单位招聘" value="事业单位招聘" />
              <el-option label="教师资格考试" value="教师资格考试" />
            </el-select>
          </el-form-item>

          <el-form-item label="备考时间">
            <el-input-number v-model="form.preparationTime" :min="1" :max="12" />
            <span class="unit">个月</span>
          </el-form-item>

          <el-form-item label="每日学习">
            <el-input-number v-model="form.dailyHours" :min="1" :max="12" />
            <span class="unit">小时</span>
          </el-form-item>

          <el-form-item label="学习风格">
            <el-radio-group v-model="form.studyStyle" class="style-group">
              <el-radio
                  v-for="item in styleOptions"
                  :key="item.value"
                  :value="item.value"
                  class="style-radio"
              >
                <div class="style-content">
                  <div class="style-label">{{ item.label }}</div>
                  <div class="style-desc">{{ item.desc }}</div>
                </div>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="薄弱模块">
            <el-checkbox-group v-model="form.weakPoints">
              <el-checkbox
                  v-for="item in weakPointOptions"
                  :key="item.value"
                  :label="item.label"
                  :value="item.value"
              >
                {{ item.label }}
              </el-checkbox>
            </el-checkbox-group>
          </el-form-item>

          <el-form-item>
            <el-button
                type="primary"
                size="large"
                :loading="loading"
                @click="generatePlan"
            >
              <el-icon><MagicStick /></el-icon>
              生成备考计划
            </el-button>
          </el-form-item>
        </el-form>
      </el-card>

      <el-card class="plan-card" v-if="activeSection === 'plan' && generatedPlan">
        <template #header>
          <div class="card-header">
            <el-icon><Calendar /></el-icon>
            <span>您的专属备考计划</span>
            <el-button @click="downloadPlan">
              <el-icon><Download /></el-icon>
              导出计划
            </el-button>
          </div>
        </template>

        <div class="plan-summary">
          <el-row :gutter="20">
            <el-col :span="6">
              <div class="summary-item">
                <div class="label">考试类型</div>
                <div class="value">{{ generatedPlan?.examType || '未设置' }}</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="label">备考周期</div>
                <div class="value">{{ generatedPlan?.preparationTime || 0 }}个月</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="label">每日学习</div>
                <div class="value">{{ generatedPlan?.dailyHours || 0 }}小时</div>
              </div>
            </el-col>
            <el-col :span="6">
              <div class="summary-item">
                <div class="label">总学习时长</div>
                <div class="value">{{ generatedPlan?.totalHours || 0 }}小时</div>
              </div>
            </el-col>
          </el-row>
        </div>

        <el-divider />

        <div class="phase-plan" v-for="(phase, index) in (generatedPlan?.phases || [])" :key="index">
          <h3>
            <span class="phase-badge">阶段 {{ index + 1 }}</span>
            {{ phase.name }}
          </h3>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="时间">第 {{ phase.startWeek }} - {{ phase.endWeek }} 周</el-descriptions-item>
            <el-descriptions-item label="目标">{{ phase.goal }}</el-descriptions-item>
          </el-descriptions>

          <div class="tasks-list">
            <h4>学习任务</h4>
            <div class="task-item" v-for="(task, taskIndex) in (phase.tasks || [])" :key="taskIndex">
              <el-icon class="task-icon" :class="{ completed: task.completed }">
                <Select v-if="task.completed" />
                <CircleClose v-else />
              </el-icon>
              <div class="task-content">
                <div class="task-name">{{ task.name }}</div>
                <div class="task-desc">{{ task.description }}</div>
              </div>
              <div class="task-time">
                <el-icon><Clock /></el-icon>
                {{ task.estimatedHours.toFixed(0) }}小时
              </div>
            </div>
          </div>
        </div>

        <el-divider />

        <div class="recommendations">
          <h3><el-icon><InfoFilled /></el-icon> AI建议</h3>
          
          <!-- 标签页切换 -->
          <el-tabs v-model="activeTab" type="card" class="advice-tabs">
            <el-tab-pane label="学习策略" name="strategy">
              <div class="tab-content">
                <div class="tab-icon">
                  <el-icon><Aim /></el-icon>
                </div>
                <div class="tab-text">
                  <div class="tab-title">学习策略建议</div>
                  <div class="tab-desc">{{ generatedPlan?.recommendations?.find(r => r.type === 'strategy')?.content || '暂无建议' }}</div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="推荐资源" name="resource">
              <div class="tab-content">
                <div class="tab-icon resource">
                  <el-icon><Reading /></el-icon>
                </div>
                <div class="tab-text">
                  <div class="tab-title">推荐学习资源</div>
                  <div class="tab-desc">{{ generatedPlan?.recommendations?.find(r => r.type === 'resource')?.content || '暂无资源推荐' }}</div>
                </div>
              </div>
            </el-tab-pane>
            <el-tab-pane label="突破方向" name="focus">
              <div class="tab-content">
                <div class="tab-icon focus">
                  <el-icon><Top /></el-icon>
                </div>
                <div class="tab-text">
                  <div class="tab-title">重点突破方向</div>
                  <div class="tab-desc">{{ generatedPlan?.recommendations?.find(r => r.type === 'focus')?.content || '暂无突破建议' }}</div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </div>

        <div class="plan-actions">
          <el-button @click="activeSection = 'basic'">重新生成</el-button>
          <el-button type="primary" @click="downloadPlan">
            <el-icon><Download /></el-icon>
            下载完整计划
          </el-button>
        </div>
      </el-card>

      <el-empty
          v-if="activeSection === 'plan' && !generatedPlan"
          description="填写基本信息后，AI将为您生成专属备考计划"
      >
        <el-button type="primary" @click="activeSection = 'basic'">去填写</el-button>
      </el-empty>
    </div>

    <!-- 模块关联区域 -->
    <div class="module-connection">
      <el-card class="connection-card">
        <template #header>
          <h3><el-icon><Aim /></el-icon> 相关功能推荐</h3>
        </template>
        <div class="connection-grid">
          <div class="connection-item" @click="router.push('/resources')">
            <div class="connection-icon blue">
              <span style="font-size: 22px;">📚</span>
            </div>
            <div class="connection-info">
              <div class="connection-title">学习资源</div>
              <div class="connection-desc">海量备考资料，助您高效学习</div>
            </div>
          </div>
          <div class="connection-item" @click="router.push('/recommend')">
            <div class="connection-icon purple">
              <el-icon><OfficeBuilding /></el-icon>
            </div>
            <div class="connection-info">
              <div class="connection-title">智能推荐</div>
              <div class="connection-desc">AI为您匹配最合适的岗位</div>
            </div>
          </div>
          <div class="connection-item" @click="router.push('/exam-calendar')">
            <div class="connection-icon orange">
              <el-icon><Calendar /></el-icon>
            </div>
            <div class="connection-info">
              <div class="connection-title">报考日历</div>
              <div class="connection-desc">重要时间节点提醒</div>
            </div>
          </div>

        </div>
      </el-card>
    </div>
  </div>
</template>

<style scoped>
.study-plan-page {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.page-header {
  text-align: center;
  margin-bottom: 30px;
}

.page-header h2 {
  font-size: 28px;
  color: #303133;
  margin-bottom: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
}

.page-header p {
  color: #909399;
  font-size: 14px;
}

.plan-container {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
}

.unit {
  margin-left: 10px;
  color: #909399;
}

.style-group {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.style-radio {
  width: 100%;
  margin-right: 0;
  height: auto;
  padding: 15px;
  border: 1px solid #DCDFE6;
  border-radius: 8px;
  transition: all 0.3s;
}

.style-radio:hover {
  border-color: #409EFF;
  background: #f5f7fa;
}

.style-radio.is-checked {
  border-color: #409EFF;
  background: #ecf5ff;
}

.style-content {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.style-label {
  font-weight: 600;
  color: #303133;
}

.style-desc {
  font-size: 12px;
  color: #909399;
}

.plan-summary {
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.summary-item {
  text-align: center;
}

.summary-item .label {
  font-size: 12px;
  color: #909399;
  margin-bottom: 5px;
}

.summary-item .value {
  font-size: 20px;
  font-weight: 600;
  color: #409EFF;
}

.phase-plan {
  margin-top: 30px;
}

.phase-plan h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 15px;
  color: #303133;
}

.phase-badge {
  display: inline-block;
  padding: 4px 12px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  color: white;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.tasks-list {
  margin-top: 15px;
}

.tasks-list h4 {
  color: #606266;
  margin-bottom: 10px;
}

.task-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
  margin-bottom: 10px;
}

.task-icon {
  font-size: 24px;
  color: #C0C4CC;
}

.task-icon.completed {
  color: #67C23A;
}

.task-content {
  flex: 1;
}

.task-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.task-desc {
  font-size: 12px;
  color: #909399;
}

.task-time {
  display: flex;
  align-items: center;
  gap: 5px;
  color: #909399;
  font-size: 14px;
}

.recommendations {
  margin-top: 30px;
}

.recommendations h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  color: #303133;
}

.advice-tabs {
  margin-top: 15px;
}

.tab-content {
  display: flex;
  gap: 15px;
  padding: 20px;
  background: #f8fafc;
  border-radius: 8px;
  min-height: 200px;
}

.tab-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: linear-gradient(135deg, #409EFF 0%, #67C23A 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
  color: white;
  flex-shrink: 0;
}

.tab-icon.resource {
  background: linear-gradient(135deg, #a78bfa 0%, #8b5cf6 100%);
}

.tab-icon.focus {
  background: linear-gradient(135deg, #fbbf24 0%, #f59e0b 100%);
}

.tab-text {
  flex: 1;
}

.tab-title {
  font-weight: 600;
  color: #303133;
  font-size: 16px;
  margin-bottom: 10px;
}

.tab-desc {
  font-size: 14px;
  color: #606266;
  line-height: 1.8;
  white-space: pre-wrap;
}

.plan-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
  padding-top: 20px;
  border-top: 1px solid #EBEEF5;
}

/* 模块关联区域 */
.module-connection {
  margin-top: 30px;
}

.connection-card {
  border-radius: 12px;
}

.connection-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.connection-item {
  display: flex;
  align-items: center;
  gap: 15px;
  padding: 15px;
  background: linear-gradient(135deg, #f8fafc, #f1f5f9);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid transparent;
}

.connection-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(96, 165, 250, 0.15);
  border-color: rgba(96, 165, 250, 0.2);
}

.connection-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  color: white;
  flex-shrink: 0;
}

.connection-icon.blue {
  background: linear-gradient(135deg, #60a5fa, #3b82f6);
}

.connection-icon.purple {
  background: linear-gradient(135deg, #a78bfa, #8b5cf6);
}

.connection-icon.orange {
  background: linear-gradient(135deg, #fbbf24, #f59e0b);
}



.connection-info {
  flex: 1;
}

.connection-title {
  font-weight: 600;
  color: #1e293b;
  margin-bottom: 4px;
}

.connection-desc {
  font-size: 13px;
  color: #64748b;
}
</style>