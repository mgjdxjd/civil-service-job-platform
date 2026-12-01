import request from './index'

export function analyzePostApi(params) {
    return request.post('/api/ai/analyze/post', params)
}

export function generatePlanApi(params) {
    return request.post('/api/ai/plan', params)
}

export function chatApi(params) {
    return request.post('/api/ai/chat', params)
}

export function getAiHistoryApi(userId) {
    return request.get(`/api/ai/history/${userId}`)
}

export function generateStudyPlanApi(params) {
    return request.post('/api/ai/plan/study', params)
}