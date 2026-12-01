import request from './index'

// ================= 用户认证 =================

// 用户注册
export function registerApi(data) {
    return request.post('/api/user/register', data)
}

// 用户登录
export function loginApi(data) {
    return request.post('/api/user/login', data)
}

// 获取当前登录用户信息
export function getUserInfoApi(userId) {
    return request.get(`/api/user/info/${userId}`)
}

// ================= 用户管理 =================

// 获取用户列表（后台管理用）
export function getUserListApi(params) {
    return request.get('/api/user/list', { params })
}

// 修改用户信息
export function updateUserApi(data) {
    return request.put('/api/user/update', data)
}

// 删除用户
export function deleteUserApi(id) {
    return request.delete(`/api/user/delete/${id}`)
}

// 修改用户角色（后台管理用）
export function updateUserRoleApi(data) {
    return request.put('/api/user/role', data)
}

// 禁用/启用用户
export function updateUserStatusApi(id, status) {
    return request.put(`/api/user/status/${id}`, { status })
}

// 重置用户密码
export function resetPasswordApi(id) {
    return request.put(`/api/user/password/reset/${id}`)
}

// ================= 管理员用户管理 =================

// 获取用户列表（管理员）
export function adminGetUserListApi(params) {
    return request.get('/api/admin/user/list', { params })
}

// 添加用户（管理员）
export function adminAddUserApi(data) {
    return request.post('/api/admin/user', data)
}

// 更新用户（管理员）
export function adminUpdateUserApi(data) {
    return request.put('/api/admin/user', data)
}

// 删除用户（管理员）
export function adminDeleteUserApi(id) {
    return request.delete(`/api/admin/user/${id}`)
}

// 管理员发送通知给用户
export function adminSendNotificationApi(data) {
    return request.post('/api/admin/user/notification', data)
}

// 批量删除用户（管理员）
export function adminBatchDeleteUserApi(ids) {
    return request.delete('/api/admin/user/batch', { data: ids })
}

// 重置密码（管理员）
export function adminResetPasswordApi(id) {
    return request.put(`/api/admin/user/reset-password/${id}`)
}

// ================= 个人中心 =================

// 获取用户个人资料
export function getUserProfileApi(userId) {
    return request.get(`/api/user/profile/${userId}`)
}

// 保存用户个人资料
export function saveUserProfileApi(data) {
    return request.post('/api/user/profile/save', data)
}

// 修改密码（使用 update 接口）
export function changePasswordApi(data) {
    return request.put('/api/user/update', data)
}

// 收藏岗位/学习资源
export function addFavoriteApi(data) {
    return request.post('/api/user/profile/favorite', data)
}

// 取消收藏（支持岗位或资源）
export function removeFavoriteApi(userId, postId = null, resourceId = null) {
    const params = {}
    if (postId) params.postId = postId
    if (resourceId) params.resourceId = resourceId
    return request.delete(`/api/user/profile/favorite/${userId}`, { params })
}

// 获取收藏列表（可按类型筛选）
export function getFavoritesApi(userId, favoriteType) {
    const params = favoriteType ? { favoriteType } : {}
    return request.get(`/api/user/profile/favorites/${userId}`, { params })
}

// ================= 公告订阅 =================

// 订阅公告
export function subscribeNoticeApi(data) {
    return request.post('/api/user/subscription/subscribe', data)
}

// 取消订阅
export function unsubscribeNoticeApi(id) {
    return request.delete(`/api/user/subscription/${id}`)
}

// 获取订阅列表
export function getSubscriptionsApi(userId) {
    return request.get(`/api/user/subscription/list/${userId}`)
}

// 检查订阅状态
export function checkSubscriptionApi(userId, type) {
    return request.get(`/api/user/subscription/check/${userId}/${type}`)
}

// ================= 用户通知 =================

// 获取通知列表
export function getNotificationsApi(userId) {
    return request.get(`/api/user/notification/list/${userId}`)
}

// 获取未读通知数量
export function getUnreadCountApi(userId) {
    return request.get(`/api/user/notification/unread-count/${userId}`)
}

// 标记通知为已读
export function markAsReadApi(id) {
    return request.put(`/api/user/notification/read/${id}`)
}

// 全部标记为已读
export function markAllAsReadApi(userId) {
    return request.put(`/api/user/notification/read-all/${userId}`)
}

// 删除通知
export function deleteNotificationApi(id) {
    return request.delete(`/api/user/notification/${id}`)
}

// ================= 学习记录 =================

// 保存学习记录
export function saveStudyRecordApi(data) {
    return request.post('/api/user/study-record/save', data)
}

// 获取学习记录列表
export function getStudyRecordsApi(userId) {
    return request.get(`/api/user/study-record/list/${userId}`)
}

// 获取学习统计
export function getStudyStatisticsApi(userId) {
    return request.get(`/api/user/study-record/statistics/${userId}`)
}

// 删除学习记录
export function deleteStudyRecordApi(id) {
    return request.delete(`/api/user/study-record/${id}`)
}

// ================= 搜索历史 =================

// 保存搜索历史
export function saveSearchHistoryApi(data) {
    return request.post('/api/user/search-history/save', data)
}

// 获取搜索历史
export function getSearchHistoryApi(userId, limit = 20) {
    return request.get(`/api/user/search-history/list/${userId}`, { params: { limit } })
}

// 清空搜索历史
export function clearSearchHistoryApi(userId) {
    return request.delete(`/api/user/search-history/clear/${userId}`)
}

// 删除单条搜索历史
export function deleteSearchHistoryApi(id) {
    return request.delete(`/api/user/search-history/${id}`)
}

// ================= 用户反馈 =================

// 提交反馈
export function submitFeedbackApi(data) {
    return request.post('/api/user/feedback/submit', data)
}

// 获取用户反馈列表
export function getUserFeedbacksApi(userId) {
    return request.get(`/api/user/feedback/list/${userId}`)
}

// ================= 系统配置 =================

// 获取系统配置列表
export function getConfigListApi() {
    return request.get('/api/user/system-config/list')
}

// 分页查询系统配置
export function getConfigPageApi(pageNum = 1, pageSize = 10, configType) {
    const params = { pageNum, pageSize }
    if (configType) params.configType = configType
    return request.get('/api/user/system-config/page', { params })
}

// 根据配置键获取配置值
export function getConfigValueApi(configKey) {
    return request.get(`/api/user/system-config/value/${configKey}`)
}

// 批量获取配置
export function batchGetConfigsApi(configKeys) {
    return request.post('/api/user/system-config/batch-get', configKeys)
}

// 添加或更新系统配置
export function saveConfigApi(data) {
    return request.post('/api/user/system-config/save', data)
}

// 删除系统配置
export function deleteConfigApi(id) {
    return request.delete(`/api/user/system-config/${id}`)
}
