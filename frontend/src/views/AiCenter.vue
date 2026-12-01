<template>
  <div class="ai-center-container">
    <div class="page-header">
      <h2>🤖 AI 智能中心</h2>
      <p>基于生成式AI大模型，提供岗位解读、报考规划和智能问答服务</p>
    </div>

    <el-tabs type="border-card" class="ai-tabs" v-model="activeTab">
      <!-- 岗位解读 -->
      <el-tab-pane label="📊 AI岗位解读" name="analyze">
        <el-form :model="form1" label-width="90px">
          <el-row :gutter="16">
            <el-col :span="12">
              <el-form-item label="岗位名称"><el-input v-model="form1.postName" placeholder="例如：办公厅综合管理岗" /></el-form-item>
            </el-col>
            <el-col :span="12">
              <el-form-item label="专业要求"><el-input v-model="form1.major" placeholder="例如：计算机科学与技术" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="学历要求">
                <el-select v-model="form1.education">
                  <el-option label="不限" value="不限"/>
                  <el-option label="本科" value="本科"/>
                  <el-option label="研究生" value="研究生"/>
                  <el-option label="博士" value="博士"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="上岸率"><el-input v-model="form1.passRate" placeholder="例如：35（百分比）" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="报录比"><el-input v-model="form1.admissionRate" placeholder="例如：21:1" /></el-form-item>
            </el-col>
          </el-row>
          <el-button type="primary" @click="analyze" :loading="loading.analyze">
            <el-icon><MagicStick /></el-icon> 生成解读
          </el-button>
        </el-form>
        <div v-if="result.analyze" class="ai-response-wrapper">
          <div class="ai-response-header">
            <el-icon><Bell /></el-icon>
            <span>AI分析结果</span>
          </div>
          <div class="ai-response-content" v-html="formatResponse(result.analyze)"></div>
        </div>
      </el-tab-pane>

      <!-- 报考规划 -->
      <el-tab-pane label="📝 AI报考规划" name="plan">
        <el-form :model="form2" label-width="100px">
          <el-row :gutter="16">
            <el-col :span="8">
              <el-form-item label="专业"><el-input v-model="form2.major" placeholder="例如：会计学" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="学历">
                <el-select v-model="form2.education">
                  <el-option label="本科" value="本科"/>
                  <el-option label="研究生" value="研究生"/>
                  <el-option label="专科" value="专科"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="应届身份">
                <el-select v-model="form2.graduate">
                  <el-option label="应届" value="应届"/>
                  <el-option label="非应届" value="非应届"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="意向地区"><el-input v-model="form2.area" placeholder="例如：北京、上海" /></el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="考试类型">
                <el-select v-model="form2.examType">
                  <el-option label="公务员" value="公务员"/>
                  <el-option label="事业单位" value="事业单位"/>
                  <el-option label="三支一扶" value="三支一扶"/>
                  <el-option label="选调生" value="选调生"/>
                </el-select>
              </el-form-item>
            </el-col>
            <el-col :span="8">
              <el-form-item label="备考时间（月）">
                <el-input-number v-model="form2.months" :min="1" :max="24" />
              </el-form-item>
            </el-col>
          </el-row>
          <el-button type="success" @click="plan" :loading="loading.plan">
            <el-icon><Document /></el-icon> 生成规划
          </el-button>
        </el-form>
        <div v-if="result.plan" class="ai-response-wrapper">
          <div class="ai-response-header">
            <el-icon><Star /></el-icon>
            <span>AI规划结果</span>
          </div>
          <div class="ai-response-content" v-html="formatResponse(result.plan)"></div>
        </div>
      </el-tab-pane>

      <!-- 智能问答 -->
      <el-tab-pane label="💬 AI智能问答" name="chat">
        <div class="chat-container">
          <div class="chat-messages" ref="chatMessages">
            <div
                v-for="(msg, index) in chatHistory"
                :key="index"
                :class="['chat-message', msg.type]"
            >
              <div class="avatar">
                <el-icon v-if="msg.type === 'user'"><User /></el-icon>
                <el-icon v-else><ChatDotSquare /></el-icon>
              </div>
              <div class="message-content" v-html="formatResponse(msg.content)">
              </div>
            </div>
            <div v-if="loading.chat" class="loading-indicator">
              <el-icon class="is-loading"><Loading /></el-icon>
              <span>AI正在思考中...</span>
            </div>
          </div>

          <div class="chat-input-area">
            <div class="quick-questions">
              <span class="label">快捷提问：</span>
              <el-button
                  v-for="(question, index) in quickQuestions"
                  :key="index"
                  size="small"
                  @click="sendQuickQuestion(question)"
              >
                {{ question }}
              </el-button>
            </div>
            <el-input
                v-model="question"
                placeholder="输入公考相关问题，按回车发送..."
                @keyup.enter="chat"
                clearable
            />
            <el-button type="warning" @click="chat" :loading="loading.chat">
              <el-icon><ChatDotRound /></el-icon> 发送
            </el-button>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { reactive, ref, markRaw } from 'vue'
// 演示期前端直连 DeepSeek；密钥不入库，从本地 .env.local 的 VITE_DEEPSEEK_API_KEY 注入
// 正式项目应改为调用后端 /api/ai/* 代理接口（见 README Roadmap）
const deepseekApiKey = import.meta.env.VITE_DEEPSEEK_API_KEY || ''
const deepseekUrl = 'https://api.deepseek.com/v1/chat/completions'

// 调用DeepSeek API
const callDeepSeekApi = async (prompt, systemPrompt = '') => {
  try {
    const messages = []
    if (systemPrompt) {
      messages.push({ role: 'system', content: systemPrompt })
    }
    messages.push({ role: 'user', content: prompt })

    const response = await fetch(deepseekUrl, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${deepseekApiKey}`
      },
      body: JSON.stringify({
        model: 'deepseek-chat',
        messages: messages,
        temperature: 0.7,
        max_tokens: 1500
      })
    })

    if (!response.ok) {
      const errorData = await response.json().catch(() => null)
      const errorMsg = errorData?.error?.message || `HTTP ${response.status}`
      console.error(`DeepSeek API请求失败: ${errorMsg}`)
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

// 生成模拟回复
const generateMockResponse = (type, data) => {
  const responses = {
    analyze: `\n【岗位解读】\n\n岗位名称：${data.postName || '未填写'}\n专业要求：${data.major || '不限'}\n学历要求：${data.education || '不限'}\n上岸率：${data.passRate ? data.passRate + '%' : '未知'}\n报录比：${data.admissionRate || '未知'}\n\n【综合分析】\n该岗位属于公务员招录范畴，竞争程度${data.passRate && parseInt(data.passRate) > 50 ? '较低' : '较高'}。\n建议：\n1. 仔细阅读岗位要求，确认专业匹配度\n2. 了解往年分数线和录取情况\n3. 制定合理的备考计划\n4. 关注资格审查要求\n`,
    plan: `\n【报考规划】\n\n基本情况：\n- 专业：${data.major || '未填写'}\n- 学历：${data.education || '本科'}\n- 身份：${data.graduate || '应届'}\n- 意向地区：${data.area || '全国'}\n- 考试类型：${data.examType || '公务员'}\n- 备考时间：${data.months || 6}个月\n\n【备考建议】\n1. 基础阶段（第1-2个月）：系统学习行测和申论基础知识\n2. 强化阶段（第3-4个月）：专项突破薄弱模块\n3. 冲刺阶段（第5-6个月）：模拟考试和真题演练\n\n【岗位选择建议】\n- 优先选择专业匹配度高的岗位\n- 关注限制条件较多的岗位（竞争较小）\n- 考虑离家距离和发展前景\n`,
    chat: {
      '公务员考试考什么？': '公务员考试主要包括行测和申论两科。\n\n【行测】包括：\n- 言语理解与表达\n- 判断推理\n- 数量关系\n- 资料分析\n- 常识判断\n\n【申论】包括：\n- 归纳概括题\n- 综合分析题\n- 提出对策题\n- 应用文写作\n- 文章论述题\n\n部分岗位还需加试专业科目。',
      '如何选择适合自己的岗位？': '选择岗位建议：\n\n1. 【匹配专业】筛选符合自己专业的岗位\n2. 【考虑限制】优先选择有专业、学历、户籍等限制的岗位\n3. 【分析竞争】参考往年报录比和分数线\n4. 【结合兴趣】考虑岗位工作内容和发展前景\n5. 【地理位置】考虑工作地点和离家距离\n\n建议使用筛选工具多维度对比。',
      '备考需要多长时间？': '备考时间因人而异，一般建议：\n\n【短期冲刺】3个月（适合有基础或应届生）\n【常规备考】6个月（最常见的备考周期）\n【长期准备】12个月（适合在职备考或基础薄弱者）\n\n关键在于每天保持学习，建议每天至少3-4小时。',
      '申论怎么复习？': '申论复习建议：\n\n1. 【积累素材】关注人民日报、新华社等权威媒体\n2. 【练习写作】每周至少写2-3篇申论文章\n3. 【学习技巧】掌握归纳概括、对策提出等题型技巧\n4. 【真题演练】研究历年真题，总结出题规律\n5. 【规范表达】学习官方文件的语言风格\n',
      '行测各模块技巧': '行测各模块技巧：\n\n【言语理解】快速阅读，抓住关键词\n【判断推理】掌握逻辑规则和图形规律\n【数量关系】优先掌握高频题型\n【资料分析】熟练运用公式和估算技巧\n【常识判断】日常积累，关注时政热点\n\n建议分模块突破，定期进行模拟测试。',
      '面试注意事项': '面试注意事项：\n\n1. 【着装得体】穿着正式职业装\n2. 【礼仪规范】注意进门、答题、离场礼仪\n3. 【语言表达】清晰流畅，条理分明\n4. 【答题思路】结构化思考，分点回答\n5. 【心态调整】保持自信，适度紧张\n\n建议提前进行模拟面试练习。'
    }
  }

  if (type === 'chat') {
    return responses.chat[data] || '抱歉，我暂时无法回答这个问题。\n\n您可以尝试询问：\n- 公务员考试考什么？\n- 如何选择适合自己的岗位？\n- 备考需要多长时间？\n- 申论怎么复习？\n- 行测各模块技巧\n- 面试注意事项'
  }
  return responses[type] || '生成失败，请稍后重试。'
}
import { ElMessage } from 'element-plus'
import { MagicStick, Document, ChatDotRound, User, ChatDotSquare, Loading, Bell, Star } from '@element-plus/icons-vue'

const activeTab = ref('chat')

const form1 = reactive({
  postName:'',
  major:'',
  education:'不限',
  passRate:'',
  admissionRate:''
})

const form2 = reactive({
  major:'',
  education:'本科',
  graduate:'应届',
  area:'',
  examType:'公务员',
  months: 6
})

const question = ref('')
const loading = reactive({ analyze: false, plan: false, chat: false })
const result = reactive({ analyze: '', plan: '' })

// 从 localStorage 恢复历史记录
const restoreHistory = () => {
  try {
    // 恢复岗位解读结果
    const savedAnalyze = localStorage.getItem('aiAnalyzeResult')
    if (savedAnalyze) {
      result.analyze = savedAnalyze
      const savedForm1 = localStorage.getItem('aiAnalyzeForm')
      if (savedForm1) {
        Object.assign(form1, JSON.parse(savedForm1))
      }
    }
    
    // 恢复报考规划结果
    const savedPlan = localStorage.getItem('aiPlanResult')
    if (savedPlan) {
      result.plan = savedPlan
      const savedForm2 = localStorage.getItem('aiPlanForm')
      if (savedForm2) {
        Object.assign(form2, JSON.parse(savedForm2))
      }
    }
    
    // 恢复聊天记录
    const savedChat = localStorage.getItem('aiChatHistory')
    if (savedChat) {
      chatHistory.value = JSON.parse(savedChat)
    }
    
    // 恢复当前标签页
    const savedTab = localStorage.getItem('aiActiveTab')
    if (savedTab) {
      activeTab.value = savedTab
    }
  } catch (e) {
    console.error('恢复AI中心历史记录失败:', e)
  }
}

// 保存历史记录到 localStorage
const saveHistory = () => {
  try {
    if (result.analyze) {
      localStorage.setItem('aiAnalyzeResult', result.analyze)
      localStorage.setItem('aiAnalyzeForm', JSON.stringify(form1))
    }
    if (result.plan) {
      localStorage.setItem('aiPlanResult', result.plan)
      localStorage.setItem('aiPlanForm', JSON.stringify(form2))
    }
    if (chatHistory.value.length > 1) {
      localStorage.setItem('aiChatHistory', JSON.stringify(chatHistory.value))
    }
    localStorage.setItem('aiActiveTab', activeTab.value)
  } catch (e) {
    console.error('保存AI中心历史记录失败:', e)
  }
}

// 监听标签页切换，保存历史
import { watch, onMounted } from 'vue'
watch(activeTab, () => {
  saveHistory()
})

// 组件挂载时恢复历史
onMounted(() => {
  restoreHistory()
})

// 格式化响应，清理特殊符号并美化输出
const formatResponse = (content) => {
  if (!content) return ''
  
  let result = content
  
  // 移除常见的特殊符号和标记
  result = result.replace(/[#*`~]/g, '')
  result = result.replace(/\{\{.*?\}\}/g, '')
  result = result.replace(/\[\[.*?\]\]/g, '')
  
  // 将换行符转换为<br/>
  result = result.replace(/\n/g, '<br/>')
  
  // 将标题（如【标题】）转换为加粗样式
  result = result.replace(/【([^】]+)】/g, '<strong class="section-title">$1</strong>')
  
  // 将列表项（如1.、-、*）转换为有序/无序列表
  result = result.replace(/^(\d+)\.\s/gm, '<span class="list-num">$1.</span> ')
  result = result.replace(/^[-*]\s/gm, '<span class="list-bullet">•</span> ')
  
  // 将强调内容（如**内容**）转换为加粗
  result = result.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  
  return result
}

const chatHistory = ref([
  { type: 'bot', content: '您好！我是您的考公智能助手。请问有什么可以帮助您的？' }
])

const quickQuestions = [
  '公务员考试考什么？',
  '如何选择适合自己的岗位？',
  '备考需要多长时间？',
  '申论怎么复习？',
  '行测各模块技巧',
  '面试注意事项'
]

async function analyze() {
  if (!form1.postName.trim()) {
    ElMessage.warning('请输入岗位名称')
    return
  }
  loading.analyze = true
  try {
    // 构建提示词
    const prompt = `请帮我分析以下公务员岗位：

岗位名称：${form1.postName}
专业要求：${form1.major || '不限'}
学历要求：${form1.education}
上岸率：${form1.passRate || '未知'}
报录比：${form1.admissionRate || '未知'}

请从以下方面进行解读：
1. 岗位概况和职责
2. 竞争程度分析
3. 报考建议
4. 备考重点

用中文输出，格式清晰。`

    // 尝试调用DeepSeek API
    const aiResult = await callDeepSeekApi(prompt, '你是一位专业的公务员考试岗位分析专家。')
    
    if (aiResult) {
      result.analyze = aiResult
      ElMessage.success('AI分析完成')
    } else {
      // 使用模拟数据
      result.analyze = generateMockResponse('analyze', form1)
      ElMessage.info('使用模拟数据')
    }
    // 保存分析结果
    saveHistory()
  } catch (error) {
    console.error('分析失败:', error)
    result.analyze = generateMockResponse('analyze', form1)
    ElMessage.info('使用模拟数据')
  } finally {
    loading.analyze = false
  }
}

async function plan() {
  if (!form2.major.trim()) {
    ElMessage.warning('请输入专业')
    return
  }
  loading.plan = true
  try {
    // 构建提示词
    const prompt = `请帮我制定公务员报考规划：

基本情况：
- 专业：${form2.major}
- 学历：${form2.education}
- 身份：${form2.graduate}
- 意向地区：${form2.area || '全国'}
- 考试类型：${form2.examType}
- 备考时间：${form2.months}个月

请制定详细的备考计划，包括：
1. 各阶段学习重点
2. 岗位选择建议
3. 学习资源推荐
4. 注意事项

用中文输出，格式清晰。`

    // 尝试调用DeepSeek API
    const aiResult = await callDeepSeekApi(prompt, '你是一位专业的公务员考试备考规划师。')
    
    if (aiResult) {
      result.plan = aiResult
      ElMessage.success('AI规划完成')
    } else {
      // 使用模拟数据
      result.plan = generateMockResponse('plan', form2)
      ElMessage.info('使用模拟数据')
    }
    // 保存规划结果
    saveHistory()
  } catch (error) {
    console.error('规划失败:', error)
    result.plan = generateMockResponse('plan', form2)
    ElMessage.info('使用模拟数据')
  } finally {
    loading.plan = false
  }
}

async function chat() {
  if (!question.value.trim()) return

  chatHistory.value.push({ type: 'user', content: question.value })
  const tempQuestion = question.value
  question.value = ''
  loading.chat = true

  try {
    // 构建提示词
    const prompt = `请回答以下公务员考试相关问题：

${tempQuestion}

请用中文详细解答，提供实用建议。`

    // 尝试调用DeepSeek API
    const aiResult = await callDeepSeekApi(prompt, '你是一位专业的公务员考试智能助手，擅长解答各类公考相关问题。')
    
    if (aiResult) {
      chatHistory.value.push({ type: 'bot', content: aiResult })
    } else {
      // 使用模拟数据
      chatHistory.value.push({ type: 'bot', content: generateMockResponse('chat', tempQuestion) })
    }
    // 保存聊天记录
    saveHistory()
  } catch (error) {
    console.error('聊天失败:', error)
    chatHistory.value.push({ type: 'bot', content: generateMockResponse('chat', tempQuestion) })
  } finally {
    loading.chat = false
    scrollToBottom()
  }
}

function sendQuickQuestion(q) {
  question.value = q
  chat()
}

function scrollToBottom() {
  setTimeout(() => {
    const chatMessages = document.querySelector('.chat-messages')
    if (chatMessages) {
      chatMessages.scrollTop = chatMessages.scrollHeight
    }
  }, 100)
}
</script>

<style scoped>
.ai-center-container {
  min-height: 100%;
}

.page-header {
  margin-bottom: 24px;
}

.page-header h2 {
  margin-bottom: 8px;
  font-size: 24px;
}

.page-header p {
  color: #666;
}

.ai-tabs {
  border-radius: 12px;
  overflow: hidden;
  min-height: 500px;
}

.ai-response-wrapper {
  margin-top: 20px;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  animation: fadeIn 0.3s ease;
}

.ai-response-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 14px 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  font-weight: 600;
  font-size: 15px;
}

.ai-response-content {
  padding: 24px;
  background: #ffffff;
  line-height: 1.9;
  max-height: 450px;
  overflow-y: auto;
  color: #333;
  font-size: 15px;
}

.ai-response-content .section-title {
  display: block;
  margin: 20px 0 12px;
  padding-left: 12px;
  border-left: 4px solid #667eea;
  color: #1f2937;
  font-size: 16px;
  font-weight: 700;
}

.ai-response-content .list-num {
  display: inline-block;
  width: 24px;
  height: 24px;
  background: #e0e7ff;
  color: #6366f1;
  border-radius: 50%;
  text-align: center;
  line-height: 24px;
  font-size: 13px;
  font-weight: 600;
  margin-right: 8px;
}

.ai-response-content .list-bullet {
  display: inline-block;
  color: #667eea;
  font-weight: bold;
  margin-right: 8px;
}

.ai-response-content strong {
  color: #1f2937;
  font-weight: 600;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.chat-container {
  display: flex;
  flex-direction: column;
  height: 500px;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;
  margin-bottom: 15px;
}

.chat-message {
  display: flex;
  margin-bottom: 20px;
  animation: fadeIn 0.3s ease;
}

.chat-message.user {
  flex-direction: row-reverse;
}

.chat-message.user .message-content {
  background: #409EFF;
  color: white;
  border-radius: 12px 12px 0 12px;
}

.chat-message.bot .message-content {
  background: white;
  border: 1px solid #e6e6e6;
  border-radius: 12px 12px 12px 0;
  color: #333;
}

.avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 10px;
  flex-shrink: 0;
}

.chat-message.user .avatar {
  background: #409EFF;
  color: white;
}

.chat-message.bot .avatar {
  background: #E6A23C;
  color: white;
}

.message-content {
  max-width: 70%;
  padding: 12px 16px;
  line-height: 1.8;
  font-size: 14px;
  white-space: pre-wrap;
}

.message-content :deep(.section-title) {
  display: block;
  margin: 12px 0 8px;
  padding-left: 8px;
  border-left: 3px solid #667eea;
  color: #1f2937;
  font-size: 14px;
  font-weight: 600;
}

.message-content :deep(.list-num) {
  display: inline-block;
  width: 20px;
  height: 20px;
  background: #e0e7ff;
  color: #6366f1;
  border-radius: 50%;
  text-align: center;
  line-height: 20px;
  font-size: 12px;
  font-weight: 600;
  margin-right: 6px;
}

.message-content :deep(.list-bullet) {
  display: inline-block;
  color: #667eea;
  font-weight: bold;
  margin-right: 6px;
}

.loading-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  color: #666;
}

.loading-indicator span {
  margin-left: 10px;
}

.chat-input-area {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.quick-questions {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.quick-questions .label {
  color: #666;
  font-size: 14px;
}

.quick-questions .el-button {
  background: #f0f2f5;
  border: none;
}

.chat-input-area .el-input {
  width: 100%;
}
</style>