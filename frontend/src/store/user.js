import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { loginApi, registerApi, getUserInfoApi } from '@/api/user'

export const useUserStore = defineStore('user', () => {
    // 状态
    const token = ref(localStorage.getItem('token') || '')
    const role = ref(localStorage.getItem('role') || '')
    const userInfo = ref(null)

    // 计算属性
    const isLoggedIn = computed(() => !!token.value)
    const isAdmin = computed(() => role.value === 'ADMIN')

    // 从 JWT 中解析角色和用户信息
    function parseJwt(tokenStr) {
        try {
            const payload = tokenStr.split('.')[1]
            return JSON.parse(atob(payload))
        } catch (e) {
            return {}
        }
    }

    // 登录
    async function login(username, password) {
        const res = await loginApi({ username, password })
        const t = res.data

        // 保存 token 和 role
        token.value = t
        const claims = parseJwt(t)
        role.value = claims.role || 'USER'

        // ✅ 关键修复：初始化 userInfo，确保 userId 始终存在
        userInfo.value = {
            id: claims.sub || claims.userId || claims.id,
            username: username,
            role: role.value
        }

        // 持久化到 localStorage
        localStorage.setItem('token', t)
        localStorage.setItem('role', role.value)

        // ✅ 新增：登录成功后立即获取完整用户信息
        if (userInfo.value.id) {
            await fetchUserInfo()
        }

        return res
    }

    // 注册
    async function register(data) {
        return await registerApi(data)
    }

    // 获取用户详细信息（登录后调用以获取完整信息）
    async function fetchUserInfo() {
        try {
            if (!userInfo.value?.id) {
                console.warn('用户 ID 为空，无法获取详细信息')
                return
            }

            const res = await getUserInfoApi(userInfo.value.id)
            if (res.data) {
                // 合并后端返回的用户信息
                userInfo.value = { ...userInfo.value, ...res.data }
            }
        } catch (error) {
            console.error('获取用户信息失败:', error)
        }
    }

    // ✅ 新增：页面刷新时从 token 恢复 userInfo
    function initUserInfo() {
        if (token.value && !userInfo.value) {
            const claims = parseJwt(token.value)
            userInfo.value = {
                id: claims.sub || claims.userId || claims.id,
                username: claims.username || '',
                role: role.value || 'USER'
            }
            // 异步获取完整信息
            fetchUserInfo()
        }
    }

    // 退出登录
    function logout() {
        token.value = ''
        role.value = ''
        userInfo.value = null
        localStorage.removeItem('token')
        localStorage.removeItem('role')
    }

    return {
        token,
        role,
        userInfo,
        isLoggedIn,
        isAdmin,
        login,
        register,
        fetchUserInfo,
        initUserInfo,  // ✅ 新增导出
        logout
    }
})
