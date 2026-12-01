<template>
  <div class="admin-ai-assistant">
    <!-- 悬浮按钮 -->
    <el-button
        v-if="!isOpen"
        :style="{ left: buttonPosition.x + 'px', top: buttonPosition.y + 'px' }"
        class="ai-float-btn"
        circle
        size="large"
        type="primary"
        @mousedown="startDragButton"
        @click="openAssistant"
    >
      <el-icon :size="24"><ChatDotSquare /></el-icon>
    </el-button>

    <!-- AI助手悬浮窗 -->
    <div
        v-if="isOpen"
        ref="windowRef"
        :style="{
        left: windowPosition.x + 'px',
        top: windowPosition.y + 'px',
        width: windowSize.width + 'px',
        height: windowSize.height + 'px'
      }"
        class="ai-floating-window"
    >
      <!-- 标题栏 -->
      <div class="window-header" @mousedown="startDragWindow">
        <div class="header-left">
          <el-icon><ChatDotRound /></el-icon>
          <span>AI管理助手</span>
        </div>
        <div class="header-right">
          <el-button-group>
            <el-button size="small" @click="toggleWindowSize">
              <el-icon><FullScreen /></el-icon>
            </el-button>
            <el-button size="small" @click="closeAssistant">
              <el-icon><Close /></el-icon>
            </el-button>
          </el-button-group>
        </div>
      </div>

      <!-- 内容区 -->
      <div class="window-body">
        <!-- 快捷功能标签 -->
        <div class="quick-actions">
          <el-tag
              v-for="(action, index) in quickActions"
              :key="index"
              size="small"
              effect="plain"
              @click="sendQuickAction(action)"
              style="cursor: pointer; margin-right: 6px; margin-bottom: 6px;"
          >
            {{ action.label }}
          </el-tag>
        </div>

        <!-- 聊天记录 -->
        <div class="chat-messages" ref="chatMessagesRef">
          <div
              v-for="(msg, index) in chatHistory"
              :key="index"
              :class="['message-item', msg.role]"
          >
            <div class="message-avatar">
              <el-icon v-if="msg.role === 'user'"><User /></el-icon>
              <el-icon v-else><ChatDotRound /></el-icon>
            </div>
            <div class="message-content" v-html="formatMessage(msg.content)"></div>
          </div>
          <div v-if="isLoading" class="loading-indicator">
            <el-icon class="is-loading"><Loading /></el-icon>
            <span>AI思考中...</span>
          </div>
        </div>

        <!-- 输入框 -->
        <div class="input-area">
          <el-input
              v-model="userInput"
              placeholder="输入您的问题或指令..."
              @keyup.enter="sendMessage"
              clearable
              size="small"
          />
          <el-button type="primary" @click="sendMessage" :loading="isLoading" size="small">
            <el-icon><Promotion /></el-icon>
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, nextTick, onMounted, onBeforeUnmount } from 'vue'
import { ElMessage } from 'element-plus'
import { ChatDotSquare, User, ChatDotRound, Loading, Promotion, Close, FullScreen } from '@element-plus/icons-vue'

// DeepSeek API配置
// 密钥从本地 .env.local 的 VITE_DEEPSEEK_API_KEY 注入，源码中不出现
const deepseekApiKey = import.meta.env.VITE_DEEPSEEK_API_KEY || ''
const deepseekUrl = 'https://api.deepseek.com/v1/chat/completions'

// 状态管理
const isOpen = ref(false)
const isLoading = ref(false)
const userInput = ref('')
const chatMessagesRef = ref(null)
const windowRef = ref(null)

// 按钮位置
const buttonPosition = reactive({ x: window.innerWidth - 100, y: window.innerHeight - 100 })

// 窗口位置和大小
const windowPosition = reactive({ x: 100, y: 100 })
const windowSize = reactive({ width: 450, height: 550 })
const isMaximized = ref(false)
const savedSize = reactive({ width: 450, height: 550 })

// 快捷操作
const quickActions = [
  { label: '💬 回复反馈建议', value: 'feedback_reply' },
  { label: '📝 添加岗位建议', value: 'add_post' },
  { label: ' 数据分析', value: 'data_analysis' },
  { label: '⚙️ 系统配置建议', value: 'system_config' },
  { label: '👥 用户管理建议', value: 'user_manage' },
  { label: '📢 公告撰写建议', value: 'notice_write' }
]

// 聊天历史
const chatHistory = ref([
  {
    role: 'assistant',
    content: '您好！我是您的AI管理助手。我可以帮您：\n\n• 生成意见反馈的回复建议\n• 辅助添加和管理岗位信息\n• 提供数据分析见解\n• 协助系统配置优化\n• 其他管理相关问题\n\n请问有什么可以帮助您的？'
  }
])

// 拖拽相关变量
let isDraggingButton = false
let isDraggingWindow = false
let dragStartX = 0
let dragStartY = 0
let initialX = 0
let initialY = 0

// 打开助手
const openAssistant = () => {
  isOpen.value = true
  // 加载保存的窗口位置
  const savedWindowPos = localStorage.getItem('adminAiWindowPosition')
  if (savedWindowPos) {
    try {
      const pos = JSON.parse(savedWindowPos)
      windowPosition.x = pos.x || 100
      windowPosition.y = pos.y || 100
    } catch (e) {
      console.error('解析窗口位置失败', e)
    }
  }
}

// 关闭助手
const closeAssistant = () => {
  isOpen.value = false
  saveWindowPosition()
}

// 切换窗口大小
const toggleWindowSize = () => {
  if (isMaximized.value) {
    // 恢复原大小
    windowSize.width = savedSize.width
    windowSize.height = savedSize.height
    isMaximized.value = false
  } else {
    // 保存当前大小
    savedSize.width = windowSize.width
    savedSize.height = windowSize.height
    // 最大化
    windowSize.width = Math.min(800, window.innerWidth - 100)
    windowSize.height = Math.min(700, window.innerHeight - 100)
    isMaximized.value = true
  }
}

// 开始拖拽按钮
const startDragButton = (e) => {
  if (e.button !== 0) return

  isDraggingButton = true
  dragStartX = e.clientX
  dragStartY = e.clientY
  initialX = buttonPosition.x
  initialY = buttonPosition.y

  document.addEventListener('mousemove', onDragButton)
  document.addEventListener('mouseup', stopDragButton)
  e.preventDefault()
}

// 拖拽按钮中
const onDragButton = (e) => {
  if (!isDraggingButton) return

  const deltaX = e.clientX - dragStartX
  const deltaY = e.clientY - dragStartY

  buttonPosition.x = Math.max(0, Math.min(window.innerWidth - 60, initialX + deltaX))
  buttonPosition.y = Math.max(0, Math.min(window.innerHeight - 60, initialY + deltaY))
}

// 停止拖拽按钮
const stopDragButton = () => {
  isDraggingButton = false
  document.removeEventListener('mousemove', onDragButton)
  document.removeEventListener('mouseup', stopDragButton)

  localStorage.setItem('adminAiButtonPosition', JSON.stringify(buttonPosition))
}

// 开始拖拽窗口
const startDragWindow = (e) => {
  if (e.button !== 0) return
  if (isMaximized.value) return // 最大化时不允许拖动

  isDraggingWindow = true
  dragStartX = e.clientX
  dragStartY = e.clientY
  initialX = windowPosition.x
  initialY = windowPosition.y

  document.addEventListener('mousemove', onDragWindow)
  document.addEventListener('mouseup', stopDragWindow)
  e.preventDefault()
}

// 拖拽窗口中
const onDragWindow = (e) => {
  if (!isDraggingWindow) return

  const deltaX = e.clientX - dragStartX
  const deltaY = e.clientY - dragStartY

  windowPosition.x = Math.max(0, Math.min(window.innerWidth - windowSize.width, initialX + deltaX))
  windowPosition.y = Math.max(0, Math.min(window.innerHeight - 50, initialY + deltaY))
}

// 停止拖拽窗口
const stopDragWindow = () => {
  isDraggingWindow = false
  document.removeEventListener('mousemove', onDragWindow)
  document.removeEventListener('mouseup', stopDragWindow)

  saveWindowPosition()
}

// 保存窗口位置
const saveWindowPosition = () => {
  localStorage.setItem('adminAiWindowPosition', JSON.stringify(windowPosition))
}

// 发送消息
const sendMessage = async () => {
  const message = userInput.value.trim()
  if (!message || isLoading.value) return

  chatHistory.value.push({ role: 'user', content: message })
  userInput.value = ''
  scrollToBottom()

  await callAI(message)
}

// 发送快捷操作
const sendQuickAction = async (action) => {
  let prompt = ''
  switch (action.value) {
    case 'feedback_reply':
      prompt = '请帮我生成一个专业、友好的意见反馈回复模板，要求：\n1. 表达感谢\n2. 说明处理情况\n3. 提供解决方案或后续计划\n4. 语气亲切专业'
      break
    case 'add_post':
      prompt = '请帮我制定一个公务员岗位信息的填写规范和建议，包括：\n1. 岗位名称格式\n2. 职责描述要点\n3. 要求条件分类\n4. 注意事项'
      break
    case 'data_analysis':
      prompt = '作为管理员，我需要了解哪些关键数据指标来评估平台运营情况？请给出数据分析维度和建议。'
      break
    case 'system_config':
      prompt = '请提供系统配置优化的建议，包括性能、安全、用户体验等方面。'
      break
    case 'user_manage':
      prompt = '请提供用户管理的最佳实践建议，包括权限分配、行为监控、异常处理等。'
      break
    case 'notice_write':
      prompt = '请帮我生成一个系统公告的写作模板，包括标题、正文结构、注意事项等。'
      break
  }

  userInput.value = prompt
  await sendMessage()
}

// 调用DeepSeek API
const callAI = async (prompt) => {
  isLoading.value = true

  try {
    const systemPrompt = `你是一位专业的公务员考试平台管理助手。你的职责是：
1. 帮助管理员生成专业、规范的回复内容
2. 辅助岗位信息管理和发布
3. 提供数据分析和运营建议
4. 解答系统使用和管理相关问题

请用中文回答，保持专业、简洁、实用的风格。`

    const messages = [
      { role: 'system', content: systemPrompt }
    ]

    const recentHistory = chatHistory.value.slice(-10)
    recentHistory.forEach(msg => {
      messages.push({
        role: msg.role === 'user' ? 'user' : 'assistant',
        content: msg.content
      })
    })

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
      throw new Error(`API请求失败: ${response.status}`)
    }

    const data = await response.json()

    if (data.error) {
      throw new Error(data.error.message)
    }

    if (data.choices && data.choices[0] && data.choices[0].message) {
      const aiResponse = data.choices[0].message.content
      chatHistory.value.push({ role: 'assistant', content: aiResponse })
      scrollToBottom()
    } else {
      throw new Error('返回数据格式错误')
    }
  } catch (error) {
    console.error('AI调用失败:', error)
    ElMessage.error('AI服务暂时不可用，请稍后重试')

    chatHistory.value.push({
      role: 'assistant',
      content: '抱歉，AI服务暂时无法响应。可能是网络问题或API限制。\n\n您可以稍后重试，或直接联系我获取帮助。'
    })
  } finally {
    isLoading.value = false
  }
}

// 格式化消息
const formatMessage = (content) => {
  if (!content) return ''

  let result = content
  result = result.replace(/\n/g, '<br/>')
  result = result.replace(/\*\*(.+?)\*\*/g, '<strong>$1</strong>')
  result = result.replace(/^[-*]\s/gm, '<span style="color: #409EFF;">•</span> ')
  result = result.replace(/^(\d+)\.\s/gm, '<span style="display: inline-block; width: 20px; height: 20px; background: #e0e7ff; color: #6366f1; border-radius: 50%; text-align: center; line-height: 20px; font-size: 12px; font-weight: 600; margin-right: 6px;">$1</span> ')

  return result
}

// 滚动到底部
const scrollToBottom = () => {
  nextTick(() => {
    if (chatMessagesRef.value) {
      chatMessagesRef.value.scrollTop = chatMessagesRef.value.scrollHeight
    }
  })
}

// 清理事件监听
onBeforeUnmount(() => {
  document.removeEventListener('mousemove', onDragButton)
  document.removeEventListener('mouseup', stopDragButton)
  document.removeEventListener('mousemove', onDragWindow)
  document.removeEventListener('mouseup', stopDragWindow)
})

// 加载保存的位置
onMounted(() => {
  const savedButtonPos = localStorage.getItem('adminAiButtonPosition')
  if (savedButtonPos) {
    try {
      const pos = JSON.parse(savedButtonPos)
      buttonPosition.x = pos.x
      buttonPosition.y = pos.y
    } catch (e) {
      console.error('解析按钮位置失败', e)
    }
  }

  const savedWindowPos = localStorage.getItem('adminAiWindowPosition')
  if (savedWindowPos) {
    try {
      const pos = JSON.parse(savedWindowPos)
      windowPosition.x = pos.x || 100
      windowPosition.y = pos.y || 100
    } catch (e) {
      console.error('解析窗口位置失败', e)
    }
  }
})
</script>

<style scoped>
.admin-ai-assistant {
  position: fixed;
  z-index: 9999;
  pointer-events: none;
}

.ai-float-btn {
  position: fixed !important;
  box-shadow: 0 4px 12px rgba(64, 158, 255, 0.4);
  transition: transform 0.3s ease, box-shadow 0.3s ease;
  cursor: move;
  pointer-events: auto;
}

.ai-float-btn:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 16px rgba(64, 158, 255, 0.6);
}

.ai-floating-window {
  position: fixed;
  background: white;
  border-radius: 8px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  pointer-events: auto;
  border: 1px solid #e4e7ed;
}

.window-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 12px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  cursor: move;
  user-select: none;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 8px;
  font-weight: 600;
  font-size: 14px;
}

.header-right .el-button-group {
  display: flex;
  gap: 4px;
}

.header-right .el-button {
  background: rgba(255, 255, 255, 0.2);
  border: none;
  color: white;
  padding: 4px 8px;
}

.header-right .el-button:hover {
  background: rgba(255, 255, 255, 0.3);
}

.window-body {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.quick-actions {
  padding: 10px 12px;
  background: #f5f7fa;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  flex-wrap: wrap;
}

.chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
  background: #fafafa;
}

.message-item {
  display: flex;
  margin-bottom: 12px;
  animation: fadeIn 0.3s ease;
}

.message-item.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 8px;
  flex-shrink: 0;
}

.message-item.user .message-avatar {
  background: #409EFF;
  color: white;
}

.message-item.assistant .message-avatar {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
}

.message-content {
  max-width: 70%;
  padding: 10px 14px;
  border-radius: 10px;
  line-height: 1.7;
  font-size: 13px;
  word-break: break-word;
}

.message-item.user .message-content {
  background: #409EFF;
  color: white;
  border-radius: 10px 10px 0 10px;
}

.message-item.assistant .message-content {
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 10px 10px 10px 0;
  color: #333;
}

.loading-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 12px;
  color: #909399;
  font-size: 13px;
}

.loading-indicator span {
  margin-left: 6px;
}

.input-area {
  display: flex;
  gap: 8px;
  padding: 10px 12px;
  background: white;
  border-top: 1px solid #e4e7ed;
}

.input-area .el-input {
  flex: 1;
}

@keyframes fadeIn {
  from {
    opacity: 0;
    transform: translateY(8px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 自定义滚动条 */
.chat-messages::-webkit-scrollbar {
  width: 6px;
}

.chat-messages::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 3px;
}

.chat-messages::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>
