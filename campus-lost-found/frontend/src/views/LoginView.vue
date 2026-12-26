<template>
  <AuthLayout>
    <div class="form-head">
      <span class="eyebrow">WELCOME BACK</span>
      <h1>欢迎回来</h1>
      <p>登录后即可发布信息、提交认领申请或捡到线索，并查看审核进度。</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @submit.prevent>
      <el-form-item label="用户名" prop="username">
        <el-input v-model="form.username" placeholder="请输入用户名" autocomplete="username" @keyup.enter="handleLogin">
          <template #prefix><el-icon><User /></el-icon></template>
        </el-input>
      </el-form-item>
      <el-form-item label="密码" prop="password">
        <el-input
          v-model="form.password"
          type="password"
          show-password
          placeholder="请输入密码"
          autocomplete="current-password"
          @keyup.enter="handleLogin"
        >
          <template #prefix><el-icon><Lock /></el-icon></template>
        </el-input>
      </el-form-item>

      <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleLogin">
        登 录
      </el-button>
    </el-form>

    <div class="form-foot">
      还没有账号？
      <router-link :to="{ path: '/register', query: route.query.redirect ? { redirect: route.query.redirect } : {} }">
        立即注册
      </router-link>
    </div>

    <div class="demo-box">
      <div class="demo-title">
        <el-icon><Star /></el-icon>
        演示账号（点击自动填入）
      </div>
      <div class="demo-list">
        <button type="button" class="demo-account" @click="fill('admin', 'admin123')">
          <span class="demo-role admin">管理员</span>
          <span class="demo-cred">admin / admin123</span>
        </button>
        <button type="button" class="demo-account" @click="fill('zhangxc', '123456')">
          <span class="demo-role user">普通用户</span>
          <span class="demo-cred">zhangxc / 123456</span>
        </button>
      </div>
      <p class="demo-tip">其他演示用户：wangtao、qianyucheng、yewuwen、shikeliang，密码均为 123456。</p>
    </div>
  </AuthLayout>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import AuthLayout from '../components/AuthLayout.vue'
import { useAuthStore } from '../stores/auth'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref(null)
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

function fill(username, password) {
  form.username = username
  form.password = password
}

function resolveRedirect() {
  const redirect = route.query.redirect
  if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')) {
    return redirect
  }
  return '/'
}

async function handleLogin() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const user = await auth.login({ username: form.username.trim(), password: form.password })
    ElMessage.success(`欢迎回来，${user.nickname || user.username}`)
    router.replace(resolveRedirect())
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.form-head h1 {
  margin-top: 8px;
  font-size: 28px;
  font-weight: 800;
  color: var(--ink-900);
  letter-spacing: -0.02em;
}

.form-head p {
  margin-top: 8px;
  margin-bottom: 24px;
  color: var(--ink-600);
  font-size: 13.5px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border-radius: 13px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.06em;
}

.form-foot {
  margin-top: 18px;
  text-align: center;
  font-size: 13px;
  color: var(--ink-600);
}

.form-foot a {
  color: var(--brand-700);
  font-weight: 600;
}

.form-foot a:hover {
  color: var(--brand-500);
}

.demo-box {
  margin-top: 24px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f7fbf8;
  border: 1px dashed var(--line-strong);
}

.demo-title {
  display: flex;
  align-items: center;
  gap: 5px;
  font-size: 12.5px;
  font-weight: 600;
  color: var(--ink-700);
}

.demo-title .el-icon {
  color: var(--amber);
}

.demo-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-top: 10px;
}

.demo-account {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  padding: 8px 11px;
  border-radius: 10px;
  border: 1px solid var(--line);
  background: #ffffff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.demo-account:hover {
  border-color: var(--brand-300);
  background: var(--brand-50);
}

.demo-role {
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11.5px;
  font-weight: 600;
}

.demo-role.admin {
  color: #b45309;
  background: #fff1dc;
}

.demo-role.user {
  color: var(--brand-700);
  background: var(--brand-100);
}

.demo-cred {
  font-size: 12px;
  color: var(--ink-600);
  font-family: 'Consolas', 'SFMono-Regular', monospace;
}

.demo-tip {
  margin-top: 9px;
  font-size: 11.5px;
  line-height: 1.65;
  color: var(--ink-500);
}
</style>
