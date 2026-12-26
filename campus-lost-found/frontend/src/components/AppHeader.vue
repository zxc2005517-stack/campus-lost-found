<template>
  <header class="site-header">
    <div class="container header-inner">
      <router-link to="/" class="brand">
        <span class="brand-mark">
          <svg viewBox="0 0 24 24" aria-hidden="true">
            <circle cx="10.2" cy="10.2" r="6.2" fill="none" stroke="currentColor" stroke-width="2" />
            <path d="M15 15l5 5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
            <path d="M7.6 10.4c.8-2.6 3.4-3.8 5.6-2.3" fill="none" stroke="#c8f3dd" stroke-width="1.6" stroke-linecap="round" />
          </svg>
        </span>
        <span class="brand-text">
          <strong>校园失物招领</strong>
          <small>CAMPUS LOST &amp; FOUND</small>
        </span>
      </router-link>

      <nav class="nav" aria-label="主导航">
        <router-link to="/" class="nav-link" :class="{ active: route.path === '/' }">首页</router-link>
        <router-link
          to="/items"
          class="nav-link"
          :class="{ active: route.path.startsWith('/items') }"
        >
          失物招领
        </router-link>
        <router-link
          to="/publish"
          class="nav-link nav-publish"
          :class="{ active: route.path === '/publish' }"
        >
          <el-icon><Plus /></el-icon>
          发布信息
        </router-link>
      </nav>

      <div class="actions">
        <template v-if="auth.state.token">
          <NoticeInbox :key="auth.state.user?.id" />
          <el-dropdown trigger="click" @command="handleCommand">
            <button class="user-chip" type="button">
              <span class="avatar">{{ avatarText }}</span>
              <span class="user-name">{{ auth.state.user?.nickname || auth.state.user?.username || '同学' }}</span>
              <el-icon class="chevron"><ArrowDown /></el-icon>
            </button>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon> 个人资料
                </el-dropdown-item>
                <el-dropdown-item command="my-items">
                  <el-icon><Collection /></el-icon> 我的发布
                </el-dropdown-item>
                <el-dropdown-item command="my-claims">
                  <el-icon><Tickets /></el-icon> 我的申请
                </el-dropdown-item>
                <el-dropdown-item v-if="auth.isAdmin.value" command="admin" divided>
                  <el-icon><Setting /></el-icon> 管理后台
                </el-dropdown-item>
                <el-dropdown-item command="logout" divided>
                  <el-icon><SwitchButton /></el-icon> 退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </template>
        <template v-else>
          <router-link :to="{ path: '/login', query: { redirect: route.fullPath } }" class="login-link">
            登录
          </router-link>
          <el-button type="primary" round @click="router.push('/register')">注册账号</el-button>
        </template>
      </div>
    </div>
  </header>
</template>

<script setup>
import NoticeInbox from './NoticeInbox.vue'
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const avatarText = computed(() => {
  const name = auth.state.user?.nickname || auth.state.user?.username || '同'
  return name.slice(0, 1)
})

function handleCommand(command) {
  if (command === 'profile') router.push('/profile')
  else if (command === 'my-items') router.push('/my/items')
  else if (command === 'my-claims') router.push('/my/claims')
  else if (command === 'admin') router.push('/admin')
  else if (command === 'logout') {
    auth.logout()
    ElMessage.success('已退出登录')
    router.push('/')
  }
}
</script>

<style scoped>
.site-header {
  position: sticky;
  top: 0;
  z-index: 100;
  background: rgba(255, 255, 255, 0.86);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
  border-bottom: 1px solid rgba(210, 223, 215, 0.75);
}

.header-inner {
  display: flex;
  align-items: center;
  gap: 28px;
  height: 70px;
}

.brand {
  display: inline-flex;
  align-items: center;
  gap: 11px;
  flex-shrink: 0;
}

.brand-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 13px;
  color: #ffffff;
  background: linear-gradient(135deg, #2bb673 0%, #0f6b4a 100%);
  box-shadow: 0 8px 18px rgba(23, 132, 90, 0.28);
}

.brand-mark svg {
  width: 23px;
  height: 23px;
}

.brand-text {
  display: flex;
  flex-direction: column;
  line-height: 1.2;
}

.brand-text strong {
  font-size: 17px;
  font-weight: 800;
  letter-spacing: 0.01em;
  color: var(--ink-900);
}

.brand-text small {
  margin-top: 3px;
  font-size: 9px;
  letter-spacing: 0.16em;
  color: var(--ink-500);
  font-weight: 600;
}

.nav {
  display: flex;
  align-items: center;
  gap: 4px;
  flex: 1;
}

.nav-link {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 8px 14px;
  border-radius: 999px;
  font-size: 14.5px;
  font-weight: 500;
  color: var(--ink-700);
  transition: all 0.2s ease;
}

.nav-link:hover {
  color: var(--brand-700);
  background: var(--brand-50);
}

.nav-link.active {
  color: var(--brand-700);
  background: var(--brand-100);
  font-weight: 600;
}

.nav-publish .el-icon {
  font-size: 15px;
}

.actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.login-link {
  padding: 6px 8px;
  font-size: 14px;
  font-weight: 500;
  color: var(--ink-700);
  transition: color 0.2s ease;
}

.login-link:hover {
  color: var(--brand-700);
}

.user-chip {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  padding: 5px 12px 5px 6px;
  border: 1px solid var(--line-strong);
  border-radius: 999px;
  background: #ffffff;
  cursor: pointer;
  color: var(--ink-700);
  transition: all 0.2s ease;
}

.user-chip:hover {
  border-color: var(--brand-300);
  box-shadow: 0 6px 16px rgba(23, 132, 90, 0.1);
}

.avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 50%;
  color: #ffffff;
  font-size: 13px;
  font-weight: 700;
  background: linear-gradient(135deg, #34b77c, #157a52);
}

.user-name {
  max-width: 110px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  font-size: 14px;
  font-weight: 500;
}

.chevron {
  font-size: 12px;
  color: var(--ink-500);
}

@media (max-width: 860px) {
  .header-inner {
    gap: 14px;
    height: auto;
    min-height: 64px;
    padding: 10px 0;
    flex-wrap: wrap;
  }

  .nav {
    order: 3;
    flex-basis: 100%;
    overflow-x: auto;
    padding-bottom: 2px;
  }

  .brand-text small {
    display: none;
  }

  .actions {
    margin-left: auto;
  }

  .nav-publish {
    display: none;
  }
}

@media (max-width: 480px) {
  .brand-text strong {
    font-size: 15px;
  }

  .user-name {
    display: none;
  }

  .user-chip {
    padding: 4px;
  }
}
</style>
