<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">MY PROFILE</span>
          <h1>个人资料</h1>
          <p class="page-desc">维护你的昵称与联系方式，方便认领或提供线索时与其他同学取得联系；也可以在这里修改登录密码。</p>
        </div>
      </div>

      <div class="profile-grid">
        <div class="panel profile-card">
          <div class="profile-head">
            <span class="big-avatar">{{ (user.nickname || user.username || '同').slice(0, 1) }}</span>
            <div class="profile-info">
              <h2>{{ user.nickname || user.username || '同学' }}</h2>
              <p>
                @{{ user.username }}
                <span class="pill" :class="user.role === 'ADMIN' ? 'pill-rejected' : 'pill-claimed'">
                  {{ systemRoleMeta[user.role]?.label || user.role }}
                </span>
              </p>
              <small>注册于 {{ formatDateTime(user.createdAt) }}</small>
            </div>
          </div>

          <el-form ref="profileFormRef" :model="profileForm" :rules="profileRules" label-position="top">
            <el-form-item label="用户名">
              <el-input :model-value="user.username" disabled />
            </el-form-item>
            <el-form-item label="昵称" prop="nickname">
              <el-input v-model="profileForm.nickname" maxlength="30" show-word-limit placeholder="展示给其他同学的名字" />
            </el-form-item>
            <el-form-item label="手机号 / 联系方式" prop="phone">
              <el-input v-model="profileForm.phone" maxlength="20" placeholder="选填，用于认领或提供线索时联系" />
            </el-form-item>
            <el-button type="primary" :loading="savingProfile" @click="saveProfile">
              <el-icon><Finished /></el-icon>
              保存资料
            </el-button>
          </el-form>
        </div>

        <div class="panel password-card">
          <div class="card-head">
            <span class="card-icon"><el-icon><Lock /></el-icon></span>
            <div>
              <h2>修改密码</h2>
              <p>为了账号安全，建议定期修改密码。</p>
            </div>
          </div>

          <el-form ref="pwdFormRef" :model="pwdForm" :rules="pwdRules" label-position="top">
            <el-form-item label="当前密码" prop="oldPassword">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password autocomplete="current-password" />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input v-model="pwdForm.newPassword" type="password" show-password autocomplete="new-password" placeholder="6-50 位密码" />
            </el-form-item>
            <el-form-item label="确认新密码" prop="confirmPassword">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password autocomplete="new-password" />
            </el-form-item>
            <el-button type="primary" :loading="savingPwd" @click="savePassword">
              <el-icon><Key /></el-icon>
              修改密码
            </el-button>
          </el-form>

          <div class="security-tip">
            <el-icon><InfoFilled /></el-icon>
            <span>修改密码后当前登录状态仍然有效；如发现账号异常，请及时联系管理员。</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { authApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { formatDateTime, systemRoleMeta } from '../utils/format'

const auth = useAuthStore()
const user = computed(() => auth.state.user || {})

const profileFormRef = ref(null)
const pwdFormRef = ref(null)
const savingProfile = ref(false)
const savingPwd = ref(false)

const profileForm = reactive({ nickname: '', phone: '' })
const profileRules = {
  nickname: [
    { required: true, message: '请输入昵称', trigger: 'blur' },
    { max: 30, message: '昵称不能超过 30 个字符', trigger: 'blur' }
  ],
  phone: [{ max: 20, message: '联系方式不能超过 20 个字符', trigger: 'blur' }]
}

const pwdForm = reactive({ oldPassword: '', newPassword: '', confirmPassword: '' })
const validateConfirm = (rule, value, callback) => {
  if (!value) callback(new Error('请再次输入新密码'))
  else if (value !== pwdForm.newPassword) callback(new Error('两次输入的新密码不一致'))
  else callback()
}
const pwdRules = {
  oldPassword: [{ required: true, message: '请输入当前密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, max: 50, message: '新密码长度需为 6-50 个字符', trigger: 'blur' }
  ],
  confirmPassword: [{ required: true, validator: validateConfirm, trigger: 'blur' }]
}

async function saveProfile() {
  if (!profileFormRef.value) return
  try {
    await profileFormRef.value.validate()
  } catch (e) {
    return
  }
  savingProfile.value = true
  try {
    await auth.updateProfile({
      nickname: profileForm.nickname.trim(),
      phone: profileForm.phone.trim()
    })
    ElMessage.success('个人资料已更新')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    savingProfile.value = false
  }
}

async function savePassword() {
  if (!pwdFormRef.value) return
  try {
    await pwdFormRef.value.validate()
  } catch (e) {
    return
  }
  savingPwd.value = true
  try {
    await authApi.changePassword({
      oldPassword: pwdForm.oldPassword,
      newPassword: pwdForm.newPassword
    })
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''
    pwdForm.newPassword = ''
    pwdForm.confirmPassword = ''
    pwdFormRef.value.clearValidate()
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    savingPwd.value = false
  }
}

onMounted(async () => {
  if (!auth.state.user && auth.state.token) {
    await auth.fetchMe()
  }
  profileForm.nickname = auth.state.user?.nickname || ''
  profileForm.phone = auth.state.user?.phone || ''
})
</script>

<style scoped>
.profile-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(0, 0.92fr);
  gap: 20px;
  align-items: start;
}

.profile-card,
.password-card {
  padding: 26px 28px;
}

.profile-head {
  display: flex;
  align-items: center;
  gap: 15px;
  padding-bottom: 20px;
  margin-bottom: 20px;
  border-bottom: 1px dashed var(--line);
}

.big-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 62px;
  height: 62px;
  border-radius: 20px;
  color: #ffffff;
  font-size: 24px;
  font-weight: 700;
  background: linear-gradient(135deg, #34b77c, #157a52);
  box-shadow: 0 12px 24px rgba(23, 132, 90, 0.22);
  flex-shrink: 0;
}

.profile-info h2 {
  font-size: 20px;
  font-weight: 800;
  color: var(--ink-900);
}

.profile-info p {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-top: 3px;
  font-size: 13px;
  color: var(--ink-600);
}

.profile-info small {
  display: block;
  margin-top: 4px;
  font-size: 12px;
  color: var(--ink-500);
}

.card-head {
  display: flex;
  align-items: center;
  gap: 12px;
  padding-bottom: 18px;
  margin-bottom: 20px;
  border-bottom: 1px dashed var(--line);
}

.card-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  font-size: 20px;
  color: #b45309;
  background: #fff1dc;
  flex-shrink: 0;
}

.card-head h2 {
  font-size: 18px;
  font-weight: 700;
  color: var(--ink-900);
}

.card-head p {
  margin-top: 2px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.security-tip {
  display: flex;
  align-items: flex-start;
  gap: 7px;
  margin-top: 20px;
  padding: 11px 13px;
  border-radius: 12px;
  background: #f7fbf8;
  border: 1px dashed var(--line-strong);
  font-size: 12px;
  line-height: 1.7;
  color: var(--ink-500);
}

.security-tip .el-icon {
  margin-top: 3px;
  color: var(--brand-500);
  flex-shrink: 0;
}

@media (max-width: 860px) {
  .profile-grid {
    grid-template-columns: 1fr;
  }

  .profile-card,
  .password-card {
    padding: 20px;
  }
}
</style>
