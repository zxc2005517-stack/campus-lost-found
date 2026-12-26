<template>
  <AuthLayout>
    <div class="form-head">
      <span class="eyebrow">JOIN US</span>
      <h1>注册新账号</h1>
      <p>加入校园失物招领平台，发布信息、提交认领申请或捡到线索，帮助物品回家。</p>
    </div>

    <el-form ref="formRef" :model="form" :rules="rules" label-position="top" size="large" @submit.prevent>
      <div class="form-row">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" placeholder="3-30 位字母、数字或下划线" autocomplete="username">
            <template #prefix><el-icon><User /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="昵称" prop="nickname">
          <el-input v-model="form.nickname" placeholder="展示给其他同学的名字" maxlength="30">
            <template #prefix><el-icon><Avatar /></el-icon></template>
          </el-input>
        </el-form-item>
      </div>

      <el-form-item label="手机号 / 联系方式（选填）" prop="phone">
        <el-input v-model="form.phone" placeholder="用于认领联系，可在个人资料中修改" maxlength="20">
          <template #prefix><el-icon><Phone /></el-icon></template>
        </el-input>
      </el-form-item>

      <div class="form-row">
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password placeholder="6-50 位密码" autocomplete="new-password">
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            show-password
            placeholder="请再次输入密码"
            autocomplete="new-password"
            @keyup.enter="handleRegister"
          >
            <template #prefix><el-icon><Lock /></el-icon></template>
          </el-input>
        </el-form-item>
      </div>

      <el-button type="primary" size="large" class="submit-btn" :loading="loading" @click="handleRegister">
        注册并登录
      </el-button>
    </el-form>

    <div class="form-foot">
      已有账号？
      <router-link :to="{ path: '/login', query: route.query.redirect ? { redirect: route.query.redirect } : {} }">
        直接登录
      </router-link>
    </div>

    <p class="agreement-tip">
      注册后请遵守平台认领须知：如实填写物品特征，不冒领他人财物。与拾获者核对后领取，收到物品后请确认。
    </p>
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
const form = reactive({
  username: '',
  nickname: '',
  phone: '',
  password: '',
  confirmPassword: ''
})

const validateConfirm = (rule, value, callback) => {
  if (!value) {
    callback(new Error('请再次输入密码'))
  } else if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 30, message: '用户名长度需为 3-30 个字符', trigger: 'blur' },
    { pattern: /^[a-zA-Z0-9_]+$/, message: '用户名只能包含字母、数字和下划线', trigger: 'blur' }
  ],
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 30, message: '昵称不能超过 30 个字符', trigger: 'blur' }
  ],
  phone: [{ max: 20, message: '联系方式不能超过 20 个字符', trigger: 'blur' }],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 50, message: '密码长度需为 6-50 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

function resolveRedirect() {
  const redirect = route.query.redirect
  if (typeof redirect === 'string' && redirect.startsWith('/') && !redirect.startsWith('//')) {
    return redirect
  }
  return '/'
}

async function handleRegister() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  loading.value = true
  try {
    const user = await auth.register({
      username: form.username.trim(),
      nickname: form.nickname.trim(),
      phone: form.phone.trim(),
      password: form.password
    })
    ElMessage.success(`注册成功，欢迎你，${user.nickname || user.username}`)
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
  margin-bottom: 22px;
  color: var(--ink-600);
  font-size: 13.5px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0 14px;
}

.submit-btn {
  width: 100%;
  height: 46px;
  margin-top: 4px;
  border-radius: 13px;
  font-size: 15px;
  font-weight: 600;
  letter-spacing: 0.04em;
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

.agreement-tip {
  margin-top: 18px;
  padding: 11px 13px;
  border-radius: 11px;
  background: #f7fbf8;
  border: 1px dashed var(--line-strong);
  font-size: 11.5px;
  line-height: 1.7;
  color: var(--ink-500);
}

@media (max-width: 560px) {
  .form-row {
    grid-template-columns: 1fr;
  }
}
</style>
