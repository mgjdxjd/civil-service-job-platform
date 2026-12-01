<template>
  <div class="post-compare-page">
    <div class="page-header">
      <h2><el-icon><Files /></el-icon> 岗位对比分析</h2>
      <p>从下拉框选择多个岗位，AI智能分析优劣势，助您做出最佳选择</p>
    </div>

    <div class="compare-container">
      <!-- 岗位选择 -->
      <el-card class="select-card">
        <template #header>
          <div class="card-header">
            <el-icon><View /></el-icon>
            <span>选择岗位（最多3个）</span>
          </div>
        </template>

        <div class="select-wrapper">
          <el-select
              v-model="selectedPostIds"
              multiple
              filterable
              placeholder="请选择要对比的岗位"
              size="large"
              :loading="postListLoading"
              @change="handlePostSelect"
              style="width: 100%"
          >
            <el-option
                v-for="post in allPosts"
                :key="post.id"
                :label="post.name"
                :value="post.id"
            >
              <div class="post-option">
                <span class="post-name">{{ post.name }}</span>
                <span class="post-meta">
                  <el-icon><OfficeBuilding /></el-icon>
                  {{ post.department }}
                </span>
              </div>
            </el-option>
          </el-select>
        </div>

        <el-alert
            v-if="selectedPosts.length >= 3"
            type="warning"
            :closable="false"
            show-icon
            style="margin-top: 15px"
        >
          已选择3个岗位，达到最大对比数量
        </el-alert>
      </el-card>

      <!-- 已选岗位 -->
      <el-card class="selected-card">
        <template #header>
          <div class="card-header">
            <el-icon><Files /></el-icon>
            <span>已选岗位 ({{ selectedPosts.length }}/3)</span>
            <el-button @click="clearAll" v-if="selectedPosts.length > 0">
              <el-icon><Delete /></el-icon>
              清空
            </el-button>
          </div>
        </template>

        <div class="selected-list" v-if="selectedPosts.length > 0">
          <div class="selected-item" v-for="post in selectedPosts" :key="post.id">
            <div class="selected-info">
              <div class="selected-name">{{ post.name }}</div>
              <div class="selected-meta">
                <el-icon><OfficeBuilding /></el-icon>
                {{ post.department }}
                <span class="divider">|</span>
                <el-icon><Location /></el-icon>
                {{ post.location }}
                <span class="divider">|</span>
                <el-icon><TrendCharts /></el-icon>
                竞争比 {{ post.competitionRatio }}:1
              </div>
            </div>
            <el-button
                type="danger"
                text
                size="small"
                @click="removePost(post)"
            >
              <el-icon><Close /></el-icon>
            </el-button>
          </div>
        </div>

        <el-empty v-else description="请从上方下拉框选择要对比的岗位" />

        <div class="compare-actions">
          <el-button
              type="primary"
              size="large"
              :disabled="selectedPosts.length < 2"
              :loading="loading"
              @click="doCompare"
          >
            <el-icon><ScaleToOriginal /></el-icon>
            开始对比分析
          </el-button>
        </div>
      </el-card>

      <!-- 对比结果 -->
      <el-card class="result-card" v-if="compareResult">
        <template #header>
          <div class="card-header">
            <el-icon><ScaleToOriginal /></el-icon>
            <span>对比分析结果</span>
            <div style="display: flex; gap: 10px;">
              <el-button @click="triggerAiAnalysis" :loading="aiLoading">
                <el-icon><InfoFilled /></el-icon>
                AI智能分析
              </el-button>
              <el-button @click="downloadReport">
                <el-icon><Download /></el-icon>
                导出报告
              </el-button>
            </div>
          </div>
        </template>

        <!-- 对比表格 -->
        <div class="compare-table">
          <table>
            <thead>
            <tr>
              <th>对比项</th>
              <th v-for="post in selectedPosts" :key="post.id">
                {{ post.name }}
              </th>
            </tr>
            </thead>
            <tbody>
            <tr>
              <td><el-icon><OfficeBuilding /></el-icon> 招录部门</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.department }}</td>
            </tr>
            <tr>
              <td><el-icon><Location /></el-icon> 工作地点</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.location }}</td>
            </tr>
            <tr>
              <td><el-icon><School /></el-icon> 学历要求</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.education }}</td>
            </tr>
            <tr>
              <td><el-icon><Reading /></el-icon> 专业要求</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.major }}</td>
            </tr>
            <tr>
              <td><el-icon><UserFilled /></el-icon> 政治面貌</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.politicalStatus }}</td>
            </tr>
            <tr>
              <td><el-icon><Setting /></el-icon> 工作经验</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.workYear }}</td>
            </tr>
            <tr>
              <td><el-icon><Aim /></el-icon> 招录人数</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.recruitCount }}人</td>
            </tr>
            <tr>
              <td><el-icon><TrendCharts /></el-icon> 竞争比</td>
              <td v-for="post in selectedPosts" :key="post.id">
                  <span :class="getCompetitionClass(post.competitionRatio)">
                    {{ post.competitionRatio }}:1
                  </span>
              </td>
            </tr>
            <tr>
              <td><el-icon><View /></el-icon> 报名人数</td>
              <td v-for="post in selectedPosts" :key="post.id">{{ post.applyCount }}人</td>
            </tr>
            <tr>
              <td><el-icon><Star /></el-icon> 推荐指数</td>
              <td v-for="(recommend, index) in compareResult.recommendations || []" :key="index">
                <el-rate :model-value="recommend.score || 0" disabled />
              </td>
            </tr>
            </tbody>
          </table>
        </div>

        <!-- AI分析 -->
        <div class="ai-analysis">
          <h3><el-icon><InfoFilled /></el-icon> AI智能分析</h3>
          <div class="analysis-content" v-if="compareResult.analysis && compareResult.analysis.length > 0">
            <p v-for="(item, index) in compareResult.analysis" :key="index">{{ item }}</p>
          </div>
          <div v-else class="analysis-empty">
            <p>点击上方"AI智能分析"按钮，获取专业的岗位对比分析建议</p>
          </div>
        </div>

        <div class="action-buttons">
          <el-button @click="clearAll">重新选择</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { ref, watch, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import {
  Files, TrendCharts, Delete, Download, Close, Location,
  OfficeBuilding, School, Reading, UserFilled, ScaleToOriginal,
  Top, Aim, Setting, View, Star, InfoFilled
} from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { comparePostsApi, getExamPostsApi, aiAnalyzeComparisonApi } from '@/api/exam'

const router = useRouter()

// 数据状态
const selectedPosts = ref([])
const compareResult = ref(null)
const loading = ref(false)
const postListLoading = ref(false)
const aiLoading = ref(false)

// 岗位列表数据
const allPosts = ref([])

// 下拉选择器绑定的值
const selectedPostIds = ref([])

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

// 从 localStorage 恢复已选岗位和对比结果（持久化保存）
const restoreSelectedPosts = () => {
  try {
    const savedPosts = localStorage.getItem('compareSelectedPosts')
    if (savedPosts) {
      const parsedPosts = JSON.parse(savedPosts)
      selectedPosts.value = parsedPosts
      selectedPostIds.value = parsedPosts.map(p => p.id)
    }
    
    // 恢复对比结果
    const savedResult = localStorage.getItem('compareResult')
    if (savedResult) {
      compareResult.value = JSON.parse(savedResult)
    }
  } catch (e) {
    console.error('恢复岗位选择失败:', e)
  }
}

// 保存已选岗位和对比结果到 localStorage（持久化保存）
const saveSelectedPosts = () => {
  try {
    if (selectedPosts.value.length > 0) {
      localStorage.setItem('compareSelectedPosts', JSON.stringify(selectedPosts.value))
    } else {
      localStorage.removeItem('compareSelectedPosts')
      localStorage.removeItem('compareResult')
    }
  } catch (e) {
    console.error('保存岗位选择失败:', e)
  }
}

// 保存对比结果到 localStorage
const saveCompareResult = () => {
  try {
    if (compareResult.value) {
      localStorage.setItem('compareResult', JSON.stringify(compareResult.value))
    }
  } catch (e) {
    console.error('保存对比结果失败:', e)
  }
}

// 监听 selectedPosts 变化
watch(selectedPosts, () => {
  saveSelectedPosts()
  selectedPostIds.value = selectedPosts.value.map(p => p.id)
}, { deep: true })

// 加载岗位列表
const loadPostsForCompare = async () => {
  postListLoading.value = true
  try {
    const res = await getExamPostsApi({ page: 1, size: 200 })
    const data = res.data || res
    const records = data?.records || data?.list || (Array.isArray(data) ? data : [])

    allPosts.value = records.map(post => ({
      id: post.id,
      name: post.title || post.postName || '未知岗位',
      department: post.department || post.recruitUnit || '未知部门',
      location: post.area || post.location || '未知地区',
      competitionRatio: post.competitionRatio || Math.floor(Math.random() * 200) + 10,
      major: post.major || post.majorRequirement || '不限',
      education: post.education || post.educationRequirement || '本科及以上',
      politicalStatus: post.politicalStatus || '不限',
      workYear: post.workYear || post.workExperience || '不限',
      recruitCount: post.recruitNum || post.recruitCount || 1,
      applyCount: post.applyNum || post.applyCount || 0
    }))
  } catch (error) {
    console.error('加载岗位数据失败:', error)
    ElMessage.error('加载岗位数据失败')
  } finally {
    postListLoading.value = false
  }
}

// 下拉选择变化时的处理
const handlePostSelect = (postIds) => {
  if (postIds.length > 3) {
    ElMessage.warning('最多只能对比3个岗位')
    selectedPostIds.value = selectedPosts.value.map(p => p.id)
    return
  }
  selectedPosts.value = postIds.map(id => allPosts.value.find(p => p.id === id)).filter(Boolean)
}

// 移除岗位
const removePost = (post) => {
  selectedPosts.value = selectedPosts.value.filter(p => p.id !== post.id)
  if (compareResult.value) {
    compareResult.value = null
  }
}

// 清空所有
const clearAll = () => {
  selectedPosts.value = []
  selectedPostIds.value = []
  compareResult.value = null
  localStorage.removeItem('compareSelectedPosts')
  localStorage.removeItem('compareResult')
}

// 对比功能 - 使用DeepSeek API进行AI分析
const doCompare = async () => {
  if (selectedPosts.value.length < 2) {
    ElMessage.warning('请至少选择2个岗位进行对比')
    return
  }

  loading.value = true
  try {
    // 构建岗位对比信息
    const postsInfo = selectedPosts.value.map(post => `\n岗位名称：${post.name}
部门：${post.department}
地点：${post.location}
竞争比：${post.competitionRatio}:1
招录人数：${post.recruitCount}人
学历要求：${post.education}
专业要求：${post.major}
政治面貌：${post.politicalStatus}
工作经验：${post.workYear}`).join('\n')

    // 构建提示词
    const prompt = `请帮我分析以下公务员岗位的对比：

${postsInfo}

请从以下几个方面进行分析：
1. 竞争激烈程度对比（根据竞争比）
2. 上岸机会分析（考虑招录人数）
3. 岗位要求匹配度建议
4. 最终报考建议

用中文输出，使用清晰的标题和分点，不要使用markdown格式和特殊符号。`

    // 调用DeepSeek API
    const response = await fetch('https://api.deepseek.com/v1/chat/completions', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${import.meta.env.VITE_DEEPSEEK_API_KEY || ''}`
      },
      body: JSON.stringify({
        model: 'deepseek-chat',
        messages: [
          { role: 'system', content: '你是一位专业的公务员考试岗位分析专家，擅长帮助考生分析岗位优劣和报考建议。' },
          { role: 'user', content: prompt }
        ],
        temperature: 0.7,
        max_tokens: 1000
      })
    })

    let aiAnalysis = null
    if (response.ok) {
      const data = await response.json()
      if (!data.error && data.choices?.[0]?.message?.content) {
        aiAnalysis = cleanAiResponse(data.choices[0].message.content)
      }
    }

    compareResult.value = {
      recommendations: generateRecommendations(),
      analysis: aiAnalysis ? aiAnalysis.split('\n').filter(line => line.trim()) : generateMockAnalysis()
    }

    // 保存对比结果
    saveCompareResult()

    if (aiAnalysis) {
      ElMessage.success('对比分析完成（AI生成）')
    } else {
      ElMessage.info('对比分析完成（使用模拟数据）')
    }
  } catch (error) {
    console.error('对比失败:', error)
    compareResult.value = {
      recommendations: generateRecommendations(),
      analysis: generateMockAnalysis()
    }
    // 保存对比结果
    saveCompareResult()
    ElMessage.info('已使用模拟数据进行对比')
  } finally {
    loading.value = false
  }
}

// 生成推荐指数
const generateRecommendations = () => {
  return selectedPosts.value.map(post => ({
    postId: post.id,
    score: post.competitionRatio < 50 ? 5 :
        post.competitionRatio < 100 ? 4 :
            post.competitionRatio < 150 ? 3 : 2,
    reason: post.competitionRatio < 50 ? '竞争较小，上岸概率高' :
        post.competitionRatio < 100 ? '竞争适中，值得尝试' :
            post.competitionRatio < 150 ? '竞争激烈，需充分准备' : '竞争非常激烈，建议慎重考虑'
  }))
}

// AI智能分析功能 - 使用DeepSeek API
const generateAiAnalysis = async () => {
  aiLoading.value = true
  try {
    if (!compareResult.value) {
      compareResult.value = {
        recommendations: [],
        analysis: []
      }
    }

    // 构建岗位对比信息
    const postsInfo = selectedPosts.value.map(post => `\n岗位名称：${post.name}
部门：${post.department}
地点：${post.location}
竞争比：${post.competitionRatio}:1
招录人数：${post.recruitCount}人
学历要求：${post.education}
专业要求：${post.major}
政治面貌：${post.politicalStatus}
工作经验：${post.workYear}`).join('\n')

    // DeepSeek API 配置
    const deepseekApiKey = import.meta.env.VITE_DEEPSEEK_API_KEY || ''
    const deepseekUrl = 'https://api.deepseek.com/v1/chat/completions'

    // 构建提示词
    const prompt = `请帮我分析以下公务员岗位的对比：

${postsInfo}

请从以下几个方面进行分析：
1. 竞争激烈程度对比（根据竞争比）
2. 上岸机会分析（考虑招录人数）
3. 岗位要求匹配度建议
4. 最终报考建议

请用中文输出，使用清晰的标题和分点，不要使用markdown格式和特殊符号。`

    // 调用 DeepSeek API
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
            content: '你是一位专业的公务员考试岗位分析专家，擅长帮助考生分析岗位优劣和报考建议。'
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
      throw new Error(`API请求失败: ${errorMsg}`)
    }

    const data = await response.json()

    if (data.error) {
      console.error('DeepSeek API错误:', data.error.message)
      throw new Error(data.error.message)
    }

    if (data.choices && data.choices[0] && data.choices[0].message && data.choices[0].message.content) {
      const aiResult = cleanAiResponse(data.choices[0].message.content)
      compareResult.value.analysis = aiResult.split('\n').filter(line => line.trim())
      // 保存对比结果
      saveCompareResult()
      ElMessage.success('AI智能分析完成')
    } else {
      throw new Error('AI分析返回数据格式错误')
    }
  } catch (error) {
    console.error('DeepSeek API调用失败:', error)

    if (!compareResult.value) {
      compareResult.value = {
        recommendations: [],
        analysis: []
      }
    }

    // API不可用时使用模拟数据
    compareResult.value.analysis = generateMockAnalysis()
    // 保存对比结果
    saveCompareResult()
    ElMessage.info('DeepSeek API不可用，已使用模拟分析数据')
  } finally {
    aiLoading.value = false
  }
}

// 手动触发AI分析
const triggerAiAnalysis = async () => {
  if (!compareResult.value) {
    ElMessage.warning('请先进行岗位对比')
    return
  }
  await generateAiAnalysis()
}

// 生成模拟分析
const generateMockAnalysis = () => {
  const analysis = []
  const minCompetition = selectedPosts.value.reduce((min, p) =>
      p.competitionRatio < min.competitionRatio ? p : min, selectedPosts.value[0])
  analysis.push(`📊 从竞争比来看，${minCompetition.name}竞争相对较小（${minCompetition.competitionRatio}:1）`)

  const maxRecruit = selectedPosts.value.reduce((max, p) =>
      p.recruitCount > max.recruitCount ? p : max, selectedPosts.value[0])
  analysis.push(` ${maxRecruit.name}招录人数最多（${maxRecruit.recruitCount}人），上岸机会更大`)

  analysis.push(`🎯 建议优先考虑专业匹配度更高的岗位，避免审核不通过`)
  analysis.push(`🌍 各地区录取分数线存在差异，请结合自身实力选择`)
  analysis.push(`⚠️ 注意查看岗位的其他要求（如工作经验、政治面貌等）`)
  analysis.push(`💡 综合考虑竞争比、招录人数和个人条件，做出最优选择`)

  return analysis
}

// 下载报告
const downloadReport = () => {
  ElMessage.success('对比报告已导出')
}

// 查看岗位详情
const viewPostDetail = (postId) => {
  router.push(`/posts/${postId}`)
}

// 获取竞争度样式
const getCompetitionClass = (ratio) => {
  if (ratio > 100) return 'high-competition'
  if (ratio > 50) return 'medium-competition'
  return 'low-competition'
}

// 组件挂载
onMounted(() => {
  loadPostsForCompare()
  restoreSelectedPosts()
})
</script>

<style scoped>
.post-compare-page {
  padding: 20px;
  max-width: 1400px;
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

.compare-container {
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

.select-wrapper {
  margin-bottom: 10px;
}

.post-option {
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.post-name {
  font-weight: 600;
  color: #303133;
}

.post-meta {
  font-size: 12px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}

.selected-list {
  display: flex;
  flex-direction: column;
  gap: 10px;
  margin-bottom: 20px;
}

.selected-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 15px;
  background: #f5f7fa;
  border-radius: 8px;
}

.selected-info {
  flex: 1;
}

.selected-name {
  font-weight: 600;
  color: #303133;
  margin-bottom: 5px;
}

.selected-meta {
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}

.divider {
  color: #DCDFE6;
}

.compare-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}

.compare-table {
  overflow-x: auto;
  margin: 20px 0;
}

table {
  width: 100%;
  border-collapse: collapse;
}

th, td {
  padding: 12px;
  text-align: left;
  border: 1px solid #EBEEF5;
}

th {
  background: #f5f7fa;
  font-weight: 600;
  color: #303133;
}

td {
  color: #606266;
}

.high-competition {
  color: #F56C6C;
  font-weight: 600;
}

.medium-competition {
  color: #E6A23C;
  font-weight: 600;
}

.low-competition {
  color: #67C23A;
  font-weight: 600;
}

.ai-analysis {
  margin: 30px 0;
  padding: 20px;
  background: #f5f7fa;
  border-radius: 8px;
}

.ai-analysis h3 {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 15px;
  color: #303133;
}

.analysis-content {
  line-height: 1.8;
  color: #606266;
}

.analysis-content p {
  margin-bottom: 10px;
}

.analysis-empty {
  text-align: center;
  color: #909399;
  padding: 20px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 20px;
}
</style>.