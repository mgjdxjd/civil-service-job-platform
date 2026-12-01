import request from './index'

export function getExamListApi(data) {
    return request.post('/api/exam/list', data)
}

export function getExamDetailApi(examId) {
    return request.get(`/api/exam/detail/${examId}`)
}

export function getQuestionListApi(examId) {
    return request.get(`/api/exam/question/list/${examId}`)
}

export function submitAnswerApi(data) {
    return request.post('/api/exam/submit', data)
}

export function getExamResultApi(examId) {
    return request.get(`/api/exam/result/${examId}`)
}

export function getExamHistoryApi(data) {
    return request.post('/api/exam/history', data)
}

export function aiAnalyzeComparisonApi(userId, postsJson) {
    return request.post('/api/ai/post/compare', { userId, posts: postsJson })
}

export function getPassRateApi(postId) {
    return request.get(`/api/exam/post/pass-rate/${postId}`)
}

export function getStatisticsApi(data) {
    return request.get('/api/exam/statistics/dashboard', { params: data })
}

export function predictPassRateApi(data) {
    return request.post('/api/ai/predict/passrate', data)
}

export function getExamPostsApi(data) {
    return request.get('/api/exam/post/list', { params: data })
}

export function getExamNoticesApi(data) {
    return request.get('/api/exam/notice/list', { params: data })
}

export function getPostListApi(data) {
    return request.get('/api/exam/post/list', { params: data })
}

export function getPostDetailApi(postId) {
    return request.get(`/api/exam/post/${postId}`)
}

export function getRecommendApi(userId) {
    return request.get(`/api/exam/post/recommend/${userId}`)
}

export function addPostApi(data) {
    return request.post('/api/admin/exam/post', data)
}

export function updatePostApi(data) {
    return request.put('/api/admin/exam/post', data)
}

export function deletePostApi(postId) {
    return request.delete(`/api/admin/exam/post/${postId}`)
}

export function comparePostsApi(postIds) {
    return request.post('/api/exam/post/compare', postIds)
}

export function getHotPostsApi(data) {
    return request.get('/api/exam/post/hot-posts', { params: data })
}

export function getResourceListApi(data) {
    return request.get('/api/exam/resource/list', { params: data })
}

export function getHotResourcesApi(data) {
    return request.get('/api/exam/resource/hot', { params: data })
}

export function getLatestResourcesApi(data) {
    return request.get('/api/exam/resource/latest', { params: data })
}

export function getComprehensiveStatsApi() {
    return request.get('/api/exam/statistics/comprehensive')
}

export function getNoticeListApi(data) {
    return request.get('/api/exam/notice/list', { params: data })
}

export function updateNoticeApi(data) {
    return request.put('/api/exam/notice/admin/update', data)
}

export function deleteNoticeApi(noticeId) {
    return request.delete(`/api/exam/notice/admin/delete/${noticeId}`)
}

export function toggleNoticeTopApi(noticeId, isTop) {
    return request.put(`/api/exam/notice/admin/top/${noticeId}?top=${isTop}`)
}

export function publishNoticeApi(data) {
    return request.post('/api/exam/notice/admin/publish', data)
}

// ================= 文件上传 API =================

// 上传文件（通用）
export function uploadFileApi(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/exam/file/upload', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 上传图片
export function uploadImageApi(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/exam/file/upload/image', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 上传文档
export function uploadDocumentApi(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/api/exam/file/upload/document', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 批量上传文件
export function uploadBatchApi(files) {
    const formData = new FormData()
    files.forEach(file => {
        formData.append('files', file)
    })
    return request.post('/api/exam/file/upload/batch', formData, {
        headers: {
            'Content-Type': 'multipart/form-data'
        }
    })
}

// 删除文件
export function deleteFileApi(fileName) {
    return request.delete(`/api/exam/file/delete/${fileName}`)
}

// 获取上传配置
export function getFileConfigApi() {
    return request.get('/api/exam/file/config')
}

// ================= 资源管理 API =================

export function uploadResourceApi(data) {
    return request.post('/api/exam/resource/admin/upload', data)
}

export function deleteResourceApi(resourceId) {
    return request.delete(`/api/exam/resource/admin/delete/${resourceId}`)
}

export function generatePlanApi(data) {
    return request.post('/api/ai/plan', data)
}
