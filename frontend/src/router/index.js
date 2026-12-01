import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '../store/user'

const routes = [
    {
        path: '/login',
        name: 'Login',
        component: () => import('../views/Login.vue'),
        meta: { title: '登录', requiresAuth: false }
    },
    {
        path: '/register',
        name: 'Register',
        component: () => import('../views/Register.vue'),
        meta: { title: '注册', requiresAuth: false }
    },
    {
        // ✅ 根路径强制跳转到登录页
        path: '/',
        redirect: '/login'
    },
    {
        // ✅ 主布局
        path: '/',
        component: () => import('../views/MainLayout.vue'),
        children: [
            {
                path: 'home',
                name: 'Home',
                component: () => import('../views/Home.vue'),
                meta: { title: '首页' }
            },
            {
                path: 'dashboard',
                name: 'Dashboard',
                component: () => import('../views/Dashboard.vue'),
                meta: { title: '数据大屏' }
            },
            {
                path: 'posts',
                name: 'PostList',
                component: () => import('../views/PostList.vue'),
                meta: { title: '岗位列表' }
            },
            {
                path: 'posts/:id',
                name: 'PostDetail',
                component: () => import('../views/PostDetail.vue'),
                meta: { title: '岗位详情' },
                props: true
            },
            {
                path: 'recommend',
                name: 'Recommend',
                component: () => import('../views/Recommend.vue'),
                meta: { title: '智能推荐', requiresAuth: true }
            },
            {
                path: 'ai-center',
                name: 'AiCenter',
                component: () => import('../views/AiCenter.vue'),
                meta: { title: 'AI中心', requiresAuth: true }
            },
            {
                path: 'profile',
                name: 'Profile',
                component: () => import('../views/Profile.vue'),
                meta: { title: '个人中心', requiresAuth: true }
            },
            {
                path: 'study-plan',
                name: 'StudyPlan',
                component: () => import('../views/StudyPlan.vue'),
                meta: { title: '备考计划', requiresAuth: true }
            },
            {
                path: 'exam-calendar',
                name: 'ExamCalendar',
                component: () => import('../views/ExamCalendar.vue'),
                meta: { title: '报考日历', requiresAuth: true }
            },
            {
                path: 'post-compare',
                name: 'PostCompare',
                component: () => import('../views/PostCompare.vue'),
                meta: { title: '岗位对比', requiresAuth: true }
            },
            {
                path: 'notices',
                name: 'Notices',
                component: () => import('../views/Notices.vue'),
                meta: { title: '公告通知' }
            },
            {
                path: 'notices/:id',
                name: 'NoticeDetail',
                component: () => import('../views/NoticeDetail.vue'),
                meta: { title: '公告详情' },
                props: true
            },
            {
                path: 'resources',
                name: 'Resources',
                component: () => import('../views/Resources.vue'),
                meta: { title: '学习资源' }
            },
            {
                path: 'notifications',
                name: 'Notifications',
                component: () => import('../views/Notifications.vue'),
                meta: { title: '我的通知', requiresAuth: true }
            },

            {
                path: 'feedback',
                name: 'Feedback',
                component: () => import('../views/Feedback.vue'),
                meta: { title: '意见反馈', requiresAuth: true }
            },
            {
                path: 'settings',
                name: 'Settings',
                component: () => import('../views/Settings.vue'),
                meta: { title: '系统设置', requiresAuth: true }
            }
        ]
    },
    {
        path: '/admin',
        component: () => import('../views/Admin/AdminLayout.vue'),
        redirect: '/admin/dashboard',
        children: [
            {
                path: 'dashboard',
                name: 'AdminDashboard',
                component: () => import('../views/Admin/Dashboard.vue'),
                meta: { title: '数据看板', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'users',
                name: 'AdminUsers',
                component: () => import('../views/Admin/Users.vue'),
                meta: { title: '用户管理', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'posts',
                name: 'AdminPosts',
                component: () => import('../views/Admin/Posts.vue'),
                meta: { title: '岗位管理', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'notices',
                name: 'AdminNotices',
                component: () => import('../views/Admin/Notices.vue'),
                meta: { title: '公告管理', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'resources',
                name: 'AdminResources',
                component: () => import('../views/Admin/Resources.vue'),
                meta: { title: '资源管理', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'system',
                name: 'AdminSystem',
                component: () => import('../views/Admin/System.vue'),
                meta: { title: '系统管理', requiresAuth: true, requiresAdmin: true }
            },
            {
                path: 'feedbacks',
                name: 'AdminFeedbacks',
                component: () => import('../views/Admin/Feedbacks.vue'),
                meta: { title: '反馈管理', requiresAuth: true, requiresAdmin: true }
            }
        ]
    }
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const userStore = useUserStore()
    document.title = to.meta.title ? `${to.meta.title} - 公职考试智能推荐系统` : '公职考试智能推荐系统'

    // 需要登录但未登录，跳转到登录页
    if (to.meta.requiresAuth && !userStore.isLoggedIn) {
        next({ name: 'Login', query: { redirect: to.fullPath } })
        return
    }

    // 需要管理员权限但非管理员，跳转到首页
    if (to.meta.requiresAdmin && !userStore.isAdmin) {
        next({ name: 'Home' })
        return
    }

    next()
})

export default router