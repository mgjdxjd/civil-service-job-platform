import request from './index'

// ================= 反馈管理 =================

// 用户提交反馈
export function submitFeedbackApi(data) {
    return request.post('/api/exam/feedback', data)
}

// 用户查看自己的反馈
export function getMyFeedbacksApi(userId) {
    return request.get(`/api/exam/feedback/my/${userId}`)
}

// 管理员查看所有反馈
export function getAllFeedbacksApi() {
    return request.get('/api/exam/feedback/all')
}

// 管理员回复反馈
export function replyFeedbackApi(id, reply, status) {
    return request.put(`/api/exam/feedback/reply/${id}`, null, {
        params: {
            reply,
            status
        }
    })
}

// ✅ 新增：管理员删除反馈
export function deleteFeedbackApi(id) {
    return request.delete(`/api/exam/feedback/${id}`)
}

// ================= 系统日志 =================

// 获取登录日志列表
export function getLoginLogsApi(params) {
    return request.get('/api/admin/system/login-log/list', {
        params: {
            pageNum: params.page || 1,
            pageSize: params.size || 10
        }
    })
}

// 获取操作日志列表
export function getOperationLogsApi(params) {
    return request.get('/api/admin/system/operation-log/list', {
        params: {
            pageNum: params.page || 1,
            pageSize: params.size || 10
        }
    })
}

// 清空日志
export function clearLogsApi(logType) {
    if (logType === 'login') {
        return request.delete('/api/admin/system/login-log/clear')
    } else {
        return request.delete('/api/admin/system/operation-log/clear')
    }
}

// ================= 系统配置 =================

// 获取系统配置
export function getSystemConfigApi() {
    return request.get('/api/admin/system/config/list')
}

// 更新系统配置
export function updateSystemConfigApi(data) {
    return request.put('/api/admin/system/config', data)
}

// 获取配置列表
export function getSystemConfigsApi(params) {
    return request.get('/api/admin/system/config/list', { params })
}

// 保存配置
export function saveSystemConfigApi(data) {
    return request.put('/api/admin/system/config', data)
}

// 删除配置
export function deleteSystemConfigApi(id) {
    return request.delete(`/api/admin/system/config/${id}`)
}