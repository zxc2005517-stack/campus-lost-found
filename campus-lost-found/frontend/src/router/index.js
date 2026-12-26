import { createRouter, createWebHistory } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const routes = [
  {
    path: '/',
    name: 'home',
    component: () => import('../views/HomeView.vue'),
    meta: { title: '首页' }
  },
  {
    path: '/items',
    name: 'items',
    component: () => import('../views/ItemListView.vue'),
    meta: { title: '失物招领' }
  },
  {
    path: '/items/:id',
    name: 'item-detail',
    component: () => import('../views/ItemDetailView.vue'),
    meta: { title: '物品详情' }
  },
  {
    path: '/publish',
    name: 'item-create',
    component: () => import('../views/ItemFormView.vue'),
    meta: { title: '发布信息', requiresAuth: true }
  },
  {
    path: '/items/:id/edit',
    name: 'item-edit',
    component: () => import('../views/ItemFormView.vue'),
    meta: { title: '编辑信息', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'profile',
    component: () => import('../views/ProfileView.vue'),
    meta: { title: '个人资料', requiresAuth: true }
  },
  {
    path: '/my/items',
    name: 'my-items',
    component: () => import('../views/MyItemsView.vue'),
    meta: { title: '我的发布', requiresAuth: true }
  },
  {
    path: '/my/claims',
    name: 'my-claims',
    component: () => import('../views/MyClaimsView.vue'),
    meta: { title: '我的认领', requiresAuth: true }
  },
  {
    path: '/login',
    name: 'login',
    component: () => import('../views/LoginView.vue'),
    meta: { title: '登录', guestOnly: true }
  },
  {
    path: '/register',
    name: 'register',
    component: () => import('../views/RegisterView.vue'),
    meta: { title: '注册', guestOnly: true }
  },
  {
    path: '/admin',
    name: 'admin',
    component: () => import('../views/AdminView.vue'),
    meta: { title: '管理后台', requiresAuth: true, admin: true }
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'not-found',
    component: () => import('../views/NotFoundView.vue'),
    meta: { title: '页面不存在' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.meta.requiresAuth) {
    if (!auth.state.token) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (!auth.state.user) {
      await auth.fetchMe()
      if (!auth.state.token) {
        return { path: '/login', query: { redirect: to.fullPath } }
      }
    }
  }
  if (to.meta.admin) {
    if (auth.state.user?.role !== 'ADMIN') {
      ElMessage.warning('仅管理员可以访问管理后台')
      return { path: '/' }
    }
  }
  if (to.meta.guestOnly && auth.state.token) {
    return { path: '/' }
  }
  return true
})

router.afterEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 校园失物招领平台` : '校园失物招领平台'
})

export default router
