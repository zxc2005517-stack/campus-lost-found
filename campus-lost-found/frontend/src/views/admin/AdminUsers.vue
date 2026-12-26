<template>
  <div>
    <div class="toolbar">
      <el-input
        v-model="keyword"
        placeholder="搜索用户名 / 昵称 / 手机号"
        clearable
        style="width: 250px"
        @keyup.enter="handleSearch"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetFilters">重置</el-button>
      <div class="grow"></div>
      <span class="hint">管理员账号不可在此禁用或重置密码</span>
      <el-button circle :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <el-table v-loading="loading" :data="users" style="width: 100%" empty-text="暂无用户">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="用户名" min-width="130">
        <template #default="{ row }">
          <div class="user-cell">
            <span class="user-avatar">{{ (row.nickname || row.username || '同').slice(0, 1) }}</span>
            <div>
              <strong>{{ row.username }}</strong>
              <small>昵称：{{ row.nickname }}</small>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="手机号" min-width="130">
        <template #default="{ row }">{{ row.phone || '—' }}</template>
      </el-table-column>
      <el-table-column label="角色" width="100" align="center">
        <template #default="{ row }">
          <span class="pill" :class="row.role === 'ADMIN' ? 'pill-rejected' : 'pill-claimed'">
            {{ systemRoleMeta[row.role]?.label || row.role }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="账号状态" width="110" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.enabled"
            :disabled="row.role === 'ADMIN' || row.id === currentUserId"
            :loading="togglingId === row.id"
            @change="(value) => toggleStatus(row, value)"
          />
          <div class="status-text">{{ row.enabled ? '正常' : '已禁用' }}</div>
        </template>
      </el-table-column>
      <el-table-column label="注册时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="操作" width="140" fixed="right">
        <template #default="{ row }">
          <el-button
            text
            type="primary"
            size="small"
            :disabled="row.role === 'ADMIN'"
            @click="resetPassword(row)"
          >
            <el-icon><Key /></el-icon>
            重置密码
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <div v-if="total > size" class="pagination-wrap">
      <el-pagination
        background
        layout="total, prev, pager, next"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="handlePageChange"
      />
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { userApi } from '../../api'
import { useAuthStore } from '../../stores/auth'
import { formatDateTime, systemRoleMeta } from '../../utils/format'

const emit = defineEmits(['changed'])
const auth = useAuthStore()

const keyword = ref('')
const page = ref(1)
const size = 10
const users = ref([])
const total = ref(0)
const loading = ref(false)
const togglingId = ref(null)

const currentUserId = computed(() => auth.state.user?.id)

async function load() {
  loading.value = true
  try {
    const data = await userApi.list({
      keyword: keyword.value.trim() || undefined,
      page: page.value,
      size
    })
    users.value = data.content || []
    total.value = data.total || 0
  } catch (e) {
    users.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  load()
}

function resetFilters() {
  keyword.value = ''
  page.value = 1
  load()
}

function handlePageChange(currentPage) {
  page.value = currentPage
  load()
}

async function toggleStatus(row, enabled) {
  togglingId.value = row.id
  try {
    await userApi.updateStatus(row.id, enabled)
    ElMessage.success(enabled ? `已启用用户 ${row.username}` : `已禁用用户 ${row.username}`)
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    togglingId.value = null
  }
}

async function resetPassword(row) {
  try {
    await ElMessageBox.confirm(
      `确定将用户“${row.username}”的密码重置为 123456 吗？`,
      '重置密码',
      { type: 'warning', confirmButtonText: '确定重置', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    await userApi.resetPassword(row.id)
    ElMessage.success('密码已重置为 123456')
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar .hint {
  font-size: 12px;
  color: var(--ink-500);
}

.user-cell {
  display: flex;
  align-items: center;
  gap: 9px;
}

.user-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: linear-gradient(135deg, #34b77c, #157a52);
  color: #ffffff;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.user-cell strong {
  display: block;
  font-size: 13px;
  color: var(--ink-900);
}

.user-cell small {
  display: block;
  margin-top: 1px;
  font-size: 11.5px;
  color: var(--ink-500);
}

.status-text {
  margin-top: 2px;
  font-size: 11px;
  color: var(--ink-500);
}
</style>
