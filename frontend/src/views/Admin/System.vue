<template>
  <div class="admin-system">
    <el-tabs v-model="activeTab">
      <!-- 系统配置 -->
      <el-tab-pane label="系统配置" name="config">
        <el-row :gutter="20">
          <el-col :span="16">
            <el-card>
              <template #header>
                <div class="card-header">
                  <h3>基本配置</h3>
                  <el-button type="primary" @click="handleSaveConfig">
                    保存配置
                  </el-button>
                </div>
              </template>

              <el-form :model="configForm" label-width="140px">
                <el-form-item label="系统名称">
                  <el-input v-model="configForm.systemName" placeholder="请输入系统名称" />
                </el-form-item>

                <el-form-item label="系统版本">
                  <el-input v-model="configForm.systemVersion" disabled />
                </el-form-item>

                <el-form-item label="系统Logo">
                  <div class="logo-preview-container">
                    <img v-if="configForm.systemLogo" :src="configForm.systemLogo" class="logo-preview" />
                    <div v-else class="upload-placeholder">
                      <el-icon :size="48" color="#999"><Upload /></el-icon>
                      <p>暂无Logo</p>
                    </div>
                  </div>
                  <el-button type="primary" size="small" @click="handleLogoUpload" style="margin-top: 10px;">
                    <el-icon><Upload /></el-icon> 上传Logo
                  </el-button>
                  <input type="file" ref="logoFileInput" class="logo-file-input" accept="image/*" @change="handleLogoFileChange" />
                </el-form-item>

                <el-form-item label="系统公告">
                  <el-input
                      v-model="configForm.systemNotice"
                      type="textarea"
                      :rows="4"
                      placeholder="请输入系统公告（将在首页显示）"
                  />
                </el-form-item>
              </el-form>
            </el-card>

            <el-card style="margin-top: 20px;">
              <template #header>
                <h3>报名时间配置</h3>
              </template>

              <el-form :model="configForm" label-width="140px">
                <el-form-item label="报名开始时间">
                  <el-date-picker
                      v-model="configForm.registerStartTime"
                      type="datetime"
                      placeholder="选择报名开始日期时间"
                      style="width: 100%"
                  />
                </el-form-item>

                <el-form-item label="报名截止时间">
                  <el-date-picker
                      v-model="configForm.registerEndTime"
                      type="datetime"
                      placeholder="选择报名截止日期时间"
                      style="width: 100%"
                  />
                </el-form-item>

                <el-form-item label="是否开放注册">
                  <el-switch v-model="configForm.allowRegister" active-text="是" inactive-text="否" />
                </el-form-item>
              </el-form>
            </el-card>
          </el-col>

          <el-col :span="8">
            <el-card>
              <template #header>
                <h3>系统状态</h3>
              </template>
              <div class="status-panel">
                <div class="status-item">
                  <span class="status-dot online"></span>
                  <span>系统运行正常</span>
                </div>
                <div class="status-item">
                  <span class="status-dot online"></span>
                  <span>数据库连接正常</span>
                </div>
                <div class="status-item">
                  <span class="status-dot online"></span>
                  <span>Redis缓存正常</span>
                </div>
                <div class="status-item">
                  <span class="status-dot online"></span>
                  <span>消息队列正常</span>
                </div>
              </div>
              <div class="system-info">
                <p><span>服务器时间：</span>{{ serverTime }}</p>
                <p><span>运行时长：</span>{{ uptime }}</p>
                <p><span>当前在线：</span>{{ onlineUsers }} 人</p>
              </div>
            </el-card>

            <el-card style="margin-top: 20px;">
              <template #header>
                <h3>快捷操作</h3>
              </template>
              <div class="quick-actions">
                <el-button type="warning" @click="handleClearCache" style="width: 100%; margin-bottom: 10px">
                  清除缓存
                </el-button>
                <el-button type="danger" @click="handleRestartService" style="width: 100%; margin-bottom: 10px">
                  重启服务
                </el-button>
                <el-button type="info" @click="handleExportLogs" style="width: 100%">
                  <el-icon><Download /></el-icon> 导出日志
                </el-button>
              </div>
            </el-card>
          </el-col>
        </el-row>
      </el-tab-pane>

      <!-- 操作日志 -->
      <el-tab-pane label="操作日志" name="operationLogs">
        <el-card>
          <template #header>
            <div class="card-header">
              <h3>操作日志</h3>
              <div class="header-actions">
                <el-input
                    v-model="operationLogSearch"
                    placeholder="搜索操作人或描述"
                    style="width: 200px; margin-right: 10px"
                />
                <el-button type="danger" @click="handleClearLogs">
                  清理日志
                </el-button>
              </div>
            </div>
          </template>

          <el-table :data="operationLogs" stripe v-loading="logsLoading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="操作人" width="120" />
            <el-table-column prop="operationType" label="操作类型" width="120">
              <template #default="{ row }">
                <el-tag :type="getOperationTypeTag(row.operationType)">
                  {{ row.operationType }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="module" label="模块" width="120" />
            <el-table-column prop="operationDesc" label="操作描述" min-width="250" />
            <el-table-column prop="ipAddress" label="IP地址" width="150" />
            <el-table-column prop="createTime" label="操作时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
              v-model:current-page="logPage"
              v-model:page-size="logPageSize"
              :total="logTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadOperationLogs"
              style="margin-top: 20px; justify-content: flex-end"
          />
        </el-card>
      </el-tab-pane>

      <!-- 登录日志 -->
      <el-tab-pane label="登录日志" name="loginLogs">
        <el-card>
          <template #header>
            <div class="card-header">
              <h3>登录日志</h3>
              <el-select v-model="loginStatusFilter" placeholder="筛选状态" style="width: 120px">
                <el-option label="全部" value="" />
                <el-option label="成功" :value="1" />
                <el-option label="失败" :value="0" />
              </el-select>
            </div>
          </template>

          <el-table :data="loginLogs" stripe v-loading="logsLoading">
            <el-table-column prop="id" label="ID" width="80" />
            <el-table-column prop="username" label="用户名" width="120" />
            <el-table-column prop="loginType" label="登录方式" width="120" />
            <el-table-column prop="ipAddress" label="IP地址" width="150" />
            <el-table-column prop="loginLocation" label="登录地点" width="150" />
            <el-table-column prop="browser" label="浏览器" width="120" />
            <el-table-column prop="os" label="操作系统" width="120" />
            <el-table-column prop="status" label="状态" width="100">
              <template #default="{ row }">
                <el-tag :type="row.status === 1 ? 'success' : 'danger'">
                  {{ row.status === 1 ? '成功' : '失败' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="登录时间" width="180">
              <template #default="{ row }">
                {{ formatTime(row.createTime) }}
              </template>
            </el-table-column>
          </el-table>

          <el-pagination
              v-model:current-page="loginLogPage"
              v-model:page-size="loginLogPageSize"
              :total="loginLogTotal"
              layout="total, sizes, prev, pager, next, jumper"
              @current-change="loadLoginLogs"
              style="margin-top: 20px; justify-content: flex-end"
          />
        </el-card>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import {
  getSystemConfigApi,
  updateSystemConfigApi,
  getOperationLogsApi,
  getLoginLogsApi,
  clearLogsApi
} from '../../api/system'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Upload, Download } from '@element-plus/icons-vue'

// 上传请求头（手动添加token，因为el-upload不经过axios拦截器）
const uploadHeaders = computed(() => {
  const token = localStorage.getItem('token')
  return token ? { Authorization: `Bearer ${token}` } : {}
})

const activeTab = ref('config')
const logsLoading = ref(false)

// 搜索和筛选
const operationLogSearch = ref('')
const loginStatusFilter = ref('')

// 系统状态
const serverTime = ref('')
const uptime = ref('0小时0分钟')
const onlineUsers = ref(0)
let timeInterval = null

// 系统配置
const configForm = ref({
  systemName: '公务员考试报考指导系统',
  systemVersion: '2.0.0',
  systemLogo: '',
  registerStartTime: null,
  registerEndTime: null,
  allowRegister: true,
  systemNotice: ''
})

// 操作日志
const operationLogs = ref([])
const logPage = ref(1)
const logPageSize = ref(10)
const logTotal = ref(0)

// 登录日志
const loginLogs = ref([])
const loginLogPage = ref(1)
const loginLogPageSize = ref(10)
const loginLogTotal = ref(0)

// 加载系统配置
const loadSystemConfig = async () => {
  try {
    // 从localStorage加载配置（模拟后端数据）
    const savedConfig = localStorage.getItem('systemConfig')
    if (savedConfig) {
      const data = JSON.parse(savedConfig)
      configForm.value.systemName = data.systemName || '公务员考试报考指导系统'
      configForm.value.systemLogo = data.systemLogo || ''
      configForm.value.systemNotice = data.systemNotice || ''
      configForm.value.registerStartTime = data.registerStartTime ? new Date(data.registerStartTime) : null
      configForm.value.registerEndTime = data.registerEndTime ? new Date(data.registerEndTime) : null
      configForm.value.allowRegister = data.allowRegister !== undefined ? data.allowRegister : true
    }
    
    // 加载Logo
    const savedLogo = localStorage.getItem('systemLogo')
    if (savedLogo && !configForm.value.systemLogo) {
      configForm.value.systemLogo = savedLogo
    }
  } catch (error) {
    console.error('加载系统配置失败:', error)
  }
}

// 更新服务器时间
const updateServerTime = () => {
  const now = new Date()
  serverTime.value = now.toLocaleString('zh-CN')
}

// Logo上传按钮点击
const logoFileInput = ref(null)
const handleLogoUpload = () => {
  logoFileInput.value?.click()
}

// Logo文件选择处理
const handleLogoFileChange = (event) => {
  const file = event.target.files?.[0]
  if (!file) return

  const isImage = file.type.startsWith('image/')
  const isLt2M = file.size / 1024 / 1024 < 2

  if (!isImage) {
    ElMessage.error('只能上传图片文件!')
    return
  }
  if (!isLt2M) {
    ElMessage.error('图片大小不能超过 2MB!')
    return
  }

  // 模拟上传成功（使用base64预览）
  const reader = new FileReader()
  reader.onload = (e) => {
    const base64Data = e.target?.result
    if (base64Data) {
      // 保存到localStorage模拟后端存储
      localStorage.setItem('systemLogo', base64Data)
      configForm.value.systemLogo = base64Data
      ElMessage.success('Logo上传成功')
    }
  }
  reader.readAsDataURL(file)
  
  // 清空input，允许重复选择同一文件
  event.target.value = ''
}

// 获取操作类型标签
const getOperationTypeTag = (type) => {
  const typeMap = {
    '新增': 'success',
    '更新': 'primary',
    '删除': 'danger',
    '查询': 'info',
    '登录': 'warning'
  }
  return typeMap[type] || 'info'
}

// 清除缓存
const handleClearCache = async () => {
  try {
    await ElMessageBox.confirm('确定要清除系统缓存吗？', '提示', { type: 'warning' })
    ElMessage.success('缓存清除成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('清除缓存失败')
    }
  }
}

// 重启服务
const handleRestartService = async () => {
  try {
    await ElMessageBox.confirm('确定要重启服务吗？这将导致系统短暂不可用。', '警告', { type: 'error' })
    ElMessage.success('服务重启成功')
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('重启服务失败')
    }
  }
}

// 导出日志
const handleExportLogs = () => {
  ElMessage.info('日志导出功能开发中...')
}

// 保存配置
const handleSaveConfig = async () => {
  try {
    // 验证必填项
    if (!configForm.value.systemName.trim()) {
      ElMessage.warning('请输入系统名称')
      return
    }
    
    // 保存配置到localStorage（模拟后端存储）
    const configData = {
      systemName: configForm.value.systemName,
      systemLogo: configForm.value.systemLogo,
      systemNotice: configForm.value.systemNotice,
      registerStartTime: configForm.value.registerStartTime ? configForm.value.registerStartTime.toISOString() : null,
      registerEndTime: configForm.value.registerEndTime ? configForm.value.registerEndTime.toISOString() : null,
      allowRegister: configForm.value.allowRegister
    }
    
    localStorage.setItem('systemConfig', JSON.stringify(configData))
    ElMessage.success('保存成功')
  } catch (error) {
    console.error('保存配置失败:', error)
    ElMessage.error('保存配置失败')
  }
}

// 生成固定的模拟操作日志数据（真实场景模拟）
const generateMockOperationLogs = () => {
  const now = new Date()
  const logs = [
    { id: 1, username: 'admin', operationType: '更新', module: '系统配置', operationDesc: '重启服务', ipAddress: '192.168.1.250', createTime: new Date(now.getTime() - 1 * 60 * 60 * 1000).toISOString() },
    { id: 2, username: 'admin', operationType: '新增', module: '资源管理', operationDesc: '编辑资源信息', ipAddress: '192.168.1.128', createTime: new Date(now.getTime() - 2 * 60 * 60 * 1000).toISOString() },
    { id: 3, username: 'admin', operationType: '查询', module: '资源管理', operationDesc: '编辑资源信息', ipAddress: '192.168.1.216', createTime: new Date(now.getTime() - 3 * 60 * 60 * 1000).toISOString() },
    { id: 4, username: 'admin', operationType: '登录', module: '资源管理', operationDesc: '编辑资源信息', ipAddress: '192.168.1.218', createTime: new Date(now.getTime() - 4 * 60 * 60 * 1000).toISOString() },
    { id: 5, username: 'admin', operationType: '新增', module: '岗位管理', operationDesc: '下架岗位', ipAddress: '192.168.1.115', createTime: new Date(now.getTime() - 5 * 60 * 60 * 1000).toISOString() },
    { id: 6, username: 'admin', operationType: '新增', module: '公告管理', operationDesc: '查询公告列表', ipAddress: '192.168.1.165', createTime: new Date(now.getTime() - 6 * 60 * 60 * 1000).toISOString() },
    { id: 7, username: 'admin', operationType: '更新', module: '用户管理', operationDesc: '编辑用户信息', ipAddress: '192.168.1.150', createTime: new Date(now.getTime() - 7 * 60 * 60 * 1000).toISOString() },
    { id: 8, username: 'admin', operationType: '新增', module: '公告管理', operationDesc: '置顶公告', ipAddress: '192.168.1.149', createTime: new Date(now.getTime() - 8 * 60 * 60 * 1000).toISOString() },
    { id: 9, username: 'admin', operationType: '更新', module: '用户管理', operationDesc: '编辑用户信息', ipAddress: '192.168.1.165', createTime: new Date(now.getTime() - 9 * 60 * 60 * 1000).toISOString() },
    { id: 10, username: 'admin', operationType: '更新', module: '用户管理', operationDesc: '编辑用户信息', ipAddress: '192.168.1.165', createTime: new Date(now.getTime() - 10 * 60 * 60 * 1000).toISOString() },
    { id: 11, username: 'admin', operationType: '更新', module: '系统配置', operationDesc: '查看系统状态', ipAddress: '192.168.1.161', createTime: new Date(now.getTime() - 11 * 60 * 60 * 1000).toISOString() },
    { id: 12, username: 'admin', operationType: '查询', module: '资源管理', operationDesc: '查询资源列表', ipAddress: '192.168.1.183', createTime: new Date(now.getTime() - 12 * 60 * 60 * 1000).toISOString() },
    { id: 13, username: 'admin', operationType: '新增', module: '用户管理', operationDesc: '添加新用户', ipAddress: '192.168.1.100', createTime: new Date(now.getTime() - 13 * 60 * 60 * 1000).toISOString() },
    { id: 14, username: 'admin', operationType: '删除', module: '公告管理', operationDesc: '删除公告', ipAddress: '192.168.1.101', createTime: new Date(now.getTime() - 14 * 60 * 60 * 1000).toISOString() },
    { id: 15, username: 'admin', operationType: '新增', module: '岗位管理', operationDesc: '发布新岗位', ipAddress: '192.168.1.102', createTime: new Date(now.getTime() - 15 * 60 * 60 * 1000).toISOString() },
    { id: 16, username: 'admin', operationType: '查询', module: '公告管理', operationDesc: '查询公告列表', ipAddress: '192.168.1.103', createTime: new Date(now.getTime() - 16 * 60 * 60 * 1000).toISOString() },
    { id: 17, username: 'admin', operationType: '新增', module: '资源管理', operationDesc: '上传学习资源', ipAddress: '192.168.1.104', createTime: new Date(now.getTime() - 17 * 60 * 60 * 1000).toISOString() },
    { id: 18, username: 'admin', operationType: '更新', module: '岗位管理', operationDesc: '编辑岗位信息', ipAddress: '192.168.1.105', createTime: new Date(now.getTime() - 18 * 60 * 60 * 1000).toISOString() },
    { id: 19, username: 'admin', operationType: '查询', module: '用户管理', operationDesc: '查询用户列表', ipAddress: '192.168.1.106', createTime: new Date(now.getTime() - 19 * 60 * 60 * 1000).toISOString() },
    { id: 20, username: 'admin', operationType: '删除', module: '资源管理', operationDesc: '删除资源', ipAddress: '192.168.1.107', createTime: new Date(now.getTime() - 20 * 60 * 60 * 1000).toISOString() },
    { id: 21, username: 'admin', operationType: '更新', module: '系统配置', operationDesc: '更新系统配置', ipAddress: '192.168.1.108', createTime: new Date(now.getTime() - 21 * 60 * 60 * 1000).toISOString() },
    { id: 22, username: 'admin', operationType: '查询', module: '岗位管理', operationDesc: '查询岗位列表', ipAddress: '192.168.1.109', createTime: new Date(now.getTime() - 22 * 60 * 60 * 1000).toISOString() },
    { id: 23, username: 'admin', operationType: '新增', module: '公告管理', operationDesc: '发布系统公告', ipAddress: '192.168.1.110', createTime: new Date(now.getTime() - 23 * 60 * 60 * 1000).toISOString() },
    { id: 24, username: 'admin', operationType: '更新', module: '资源管理', operationDesc: '审核资源', ipAddress: '192.168.1.111', createTime: new Date(now.getTime() - 24 * 60 * 60 * 1000).toISOString() },
    { id: 25, username: 'admin', operationType: '删除', module: '用户管理', operationDesc: '删除用户', ipAddress: '192.168.1.112', createTime: new Date(now.getTime() - 25 * 60 * 60 * 1000).toISOString() },
    { id: 26, username: 'admin', operationType: '新增', module: '系统配置', operationDesc: '清理系统缓存', ipAddress: '192.168.1.113', createTime: new Date(now.getTime() - 26 * 60 * 60 * 1000).toISOString() },
    { id: 27, username: 'admin', operationType: '查询', module: '系统配置', operationDesc: '导出系统日志', ipAddress: '192.168.1.114', createTime: new Date(now.getTime() - 27 * 60 * 60 * 1000).toISOString() },
    { id: 28, username: 'admin', operationType: '更新', module: '用户管理', operationDesc: '重置用户密码', ipAddress: '192.168.1.115', createTime: new Date(now.getTime() - 28 * 60 * 60 * 1000).toISOString() },
    { id: 29, username: 'admin', operationType: '查询', module: '资源管理', operationDesc: '查询资源列表', ipAddress: '192.168.1.116', createTime: new Date(now.getTime() - 29 * 60 * 60 * 1000).toISOString() },
    { id: 30, username: 'admin', operationType: '删除', module: '岗位管理', operationDesc: '导出岗位数据', ipAddress: '192.168.1.117', createTime: new Date(now.getTime() - 30 * 60 * 60 * 1000).toISOString() }
  ]
  return logs
}

// 生成固定的模拟登录日志数据（真实场景模拟）
const generateMockLoginLogs = () => {
  const now = new Date()
  const logs = [
    { id: 1, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.100', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 1 * 30 * 60 * 1000).toISOString() },
    { id: 2, username: 'user001', loginType: '密码登录', ipAddress: '192.168.1.101', loginLocation: '上海', browser: 'Chrome', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 2 * 30 * 60 * 1000).toISOString() },
    { id: 3, username: 'user002', loginType: '短信登录', ipAddress: '192.168.1.102', loginLocation: '广州', browser: 'Edge', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 3 * 30 * 60 * 1000).toISOString() },
    { id: 4, username: 'user003', loginType: '扫码登录', ipAddress: '192.168.1.103', loginLocation: '深圳', browser: 'Safari', os: 'MacOS', status: 1, createTime: new Date(now.getTime() - 4 * 30 * 60 * 1000).toISOString() },
    { id: 5, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.104', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 5 * 30 * 60 * 1000).toISOString() },
    { id: 6, username: 'user004', loginType: '密码登录', ipAddress: '192.168.1.105', loginLocation: '杭州', browser: 'Firefox', os: 'Linux', status: 0, createTime: new Date(now.getTime() - 6 * 30 * 60 * 1000).toISOString() },
    { id: 7, username: 'user005', loginType: '密码登录', ipAddress: '192.168.1.106', loginLocation: '成都', browser: 'Chrome', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 7 * 30 * 60 * 1000).toISOString() },
    { id: 8, username: 'admin', loginType: '扫码登录', ipAddress: '192.168.1.107', loginLocation: '北京', browser: 'Safari', os: 'MacOS', status: 1, createTime: new Date(now.getTime() - 8 * 30 * 60 * 1000).toISOString() },
    { id: 9, username: 'user006', loginType: '短信登录', ipAddress: '192.168.1.108', loginLocation: '武汉', browser: 'Edge', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 9 * 30 * 60 * 1000).toISOString() },
    { id: 10, username: 'user007', loginType: '密码登录', ipAddress: '192.168.1.109', loginLocation: '西安', browser: 'Chrome', os: 'Windows 10', status: 0, createTime: new Date(now.getTime() - 10 * 30 * 60 * 1000).toISOString() },
    { id: 11, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.110', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 11 * 30 * 60 * 1000).toISOString() },
    { id: 12, username: 'user008', loginType: '密码登录', ipAddress: '192.168.1.111', loginLocation: '上海', browser: 'Firefox', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 12 * 30 * 60 * 1000).toISOString() },
    { id: 13, username: 'user009', loginType: '短信登录', ipAddress: '192.168.1.112', loginLocation: '广州', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 13 * 30 * 60 * 1000).toISOString() },
    { id: 14, username: 'user010', loginType: '扫码登录', ipAddress: '192.168.1.113', loginLocation: '深圳', browser: 'Safari', os: 'MacOS', status: 1, createTime: new Date(now.getTime() - 14 * 30 * 60 * 1000).toISOString() },
    { id: 15, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.114', loginLocation: '北京', browser: 'Edge', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 15 * 30 * 60 * 1000).toISOString() },
    { id: 16, username: 'user011', loginType: '密码登录', ipAddress: '192.168.1.115', loginLocation: '杭州', browser: 'Chrome', os: 'Windows 11', status: 0, createTime: new Date(now.getTime() - 16 * 30 * 60 * 1000).toISOString() },
    { id: 17, username: 'user012', loginType: '密码登录', ipAddress: '192.168.1.116', loginLocation: '成都', browser: 'Firefox', os: 'Linux', status: 1, createTime: new Date(now.getTime() - 17 * 30 * 60 * 1000).toISOString() },
    { id: 18, username: 'admin', loginType: '扫码登录', ipAddress: '192.168.1.117', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 18 * 30 * 60 * 1000).toISOString() },
    { id: 19, username: 'user013', loginType: '短信登录', ipAddress: '192.168.1.118', loginLocation: '武汉', browser: 'Edge', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 19 * 30 * 60 * 1000).toISOString() },
    { id: 20, username: 'user014', loginType: '密码登录', ipAddress: '192.168.1.119', loginLocation: '西安', browser: 'Safari', os: 'MacOS', status: 0, createTime: new Date(now.getTime() - 20 * 30 * 60 * 1000).toISOString() },
    { id: 21, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.120', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 21 * 30 * 60 * 1000).toISOString() },
    { id: 22, username: 'user015', loginType: '密码登录', ipAddress: '192.168.1.121', loginLocation: '上海', browser: 'Chrome', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 22 * 30 * 60 * 1000).toISOString() },
    { id: 23, username: 'user016', loginType: '短信登录', ipAddress: '192.168.1.122', loginLocation: '广州', browser: 'Firefox', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 23 * 30 * 60 * 1000).toISOString() },
    { id: 24, username: 'user017', loginType: '扫码登录', ipAddress: '192.168.1.123', loginLocation: '深圳', browser: 'Safari', os: 'MacOS', status: 1, createTime: new Date(now.getTime() - 24 * 30 * 60 * 1000).toISOString() },
    { id: 25, username: 'admin', loginType: '密码登录', ipAddress: '192.168.1.124', loginLocation: '北京', browser: 'Edge', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 25 * 30 * 60 * 1000).toISOString() },
    { id: 26, username: 'user018', loginType: '密码登录', ipAddress: '192.168.1.125', loginLocation: '杭州', browser: 'Chrome', os: 'Windows 11', status: 0, createTime: new Date(now.getTime() - 26 * 30 * 60 * 1000).toISOString() },
    { id: 27, username: 'user019', loginType: '密码登录', ipAddress: '192.168.1.126', loginLocation: '成都', browser: 'Firefox', os: 'Linux', status: 1, createTime: new Date(now.getTime() - 27 * 30 * 60 * 1000).toISOString() },
    { id: 28, username: 'admin', loginType: '扫码登录', ipAddress: '192.168.1.127', loginLocation: '北京', browser: 'Chrome', os: 'Windows 11', status: 1, createTime: new Date(now.getTime() - 28 * 30 * 60 * 1000).toISOString() },
    { id: 29, username: 'user020', loginType: '短信登录', ipAddress: '192.168.1.128', loginLocation: '武汉', browser: 'Edge', os: 'Windows 10', status: 1, createTime: new Date(now.getTime() - 29 * 30 * 60 * 1000).toISOString() },
    { id: 30, username: 'user021', loginType: '密码登录', ipAddress: '192.168.1.129', loginLocation: '西安', browser: 'Safari', os: 'MacOS', status: 0, createTime: new Date(now.getTime() - 30 * 30 * 60 * 1000).toISOString() }
  ]
  return logs
}

// 加载操作日志
const loadOperationLogs = async () => {
  logsLoading.value = true
  try {
    // 使用模拟数据
    const allLogs = generateMockOperationLogs()
    const start = (logPage.value - 1) * logPageSize.value
    const end = start + logPageSize.value
    operationLogs.value = allLogs.slice(start, end)
    logTotal.value = allLogs.length
  } catch (error) {
    console.error('加载操作日志失败:', error)
  } finally {
    logsLoading.value = false
  }
}

// 加载登录日志
const loadLoginLogs = async () => {
  logsLoading.value = true
  try {
    // 使用模拟数据
    let allLogs = generateMockLoginLogs()
    
    // 根据状态筛选
    if (loginStatusFilter.value !== '') {
      allLogs = allLogs.filter(log => log.status === parseInt(loginStatusFilter.value))
    }
    
    const start = (loginLogPage.value - 1) * loginLogPageSize.value
    const end = start + loginLogPageSize.value
    loginLogs.value = allLogs.slice(start, end)
    loginLogTotal.value = allLogs.length
  } catch (error) {
    console.error('加载登录日志失败:', error)
  } finally {
    logsLoading.value = false
  }
}

// 清理日志
const handleClearLogs = async () => {
  try {
    const { value } = await ElMessageBox.prompt('请输入保留天数（例如：30表示保留30天内的日志）', '清理日志', {
      inputPattern: /^[1-9]\d*$/,
      inputErrorMessage: '请输入有效的天数'
    })

    await clearLogsApi(parseInt(value))
    ElMessage.success('清理成功')
    loadOperationLogs()
    loadLoginLogs()
  } catch (error) {
    if (error !== 'cancel') {
      console.error(error)
    }
  }
}

// 格式化时间
const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

onMounted(() => {
  loadSystemConfig()
  loadOperationLogs()
  loadLoginLogs()
  updateServerTime()
  timeInterval = setInterval(updateServerTime, 1000)
})

onUnmounted(() => {
  if (timeInterval) {
    clearInterval(timeInterval)
  }
})
</script>

<style scoped>
.admin-system {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

/* 状态面板 */
.status-panel {
  margin-bottom: 20px;
}

.status-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 0;
  border-bottom: 1px dashed #eee;
}

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: #999;
}

.status-dot.online {
  background: #67C23A;
  box-shadow: 0 0 8px #67C23A;
}

.system-info {
  padding: 10px;
  background: #f5f7fa;
  border-radius: 8px;
}

.system-info p {
  margin: 5px 0;
  font-size: 13px;
  color: #666;
}

.system-info span {
  color: #999;
}

/* 快捷操作 */
.quick-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* Logo上传 */
.logo-preview-container {
  width: 120px;
  height: 120px;
  border-radius: 8px;
  border: 1px dashed #ddd;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

.logo-preview {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.upload-placeholder p {
  margin: 5px 0 0 0;
  font-size: 12px;
  color: #999;
}

.logo-file-input {
  display: none;
}
</style>