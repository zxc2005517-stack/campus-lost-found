<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">ADMIN CONSOLE</span>
          <h1>管理后台</h1>
          <p class="page-desc">
            处理交接纠纷、管理失物拾物信息、维护物品分类与公告，并管理平台用户。
          </p>
        </div>
        <el-button size="large" round :loading="summaryLoading" @click="loadSummary">
          <el-icon><Refresh /></el-icon>
          刷新统计
        </el-button>
      </div>

      <div class="summary-grid">
        <div class="summary-card highlight">
          <span class="summary-icon amber"><el-icon><Bell /></el-icon></span>
          <div>
            <strong>{{ summary?.disputes ?? '—' }}</strong>
            <span>待处理纠纷</span>
          </div>
        </div>
        <div class="summary-card">
          <span class="summary-icon green"><el-icon><Collection /></el-icon></span>
          <div>
            <strong>{{ summary?.totalItems ?? '—' }}</strong>
            <span>物品信息总数</span>
          </div>
        </div>
        <div class="summary-card">
          <span class="summary-icon blue"><el-icon><Clock /></el-icon></span>
          <div>
            <strong>{{ summary?.openCount ?? '—' }}</strong>
            <span>待认领 / 寻找中</span>
          </div>
        </div>
        <div class="summary-card">
          <span class="summary-icon purple"><el-icon><CircleCheck /></el-icon></span>
          <div>
            <strong>{{ summary?.claimedCount ?? '—' }}</strong>
            <span>已认领 / 已找回</span>
          </div>
        </div>
        <div class="summary-card">
          <span class="summary-icon teal"><el-icon><UserFilled /></el-icon></span>
          <div>
            <strong>{{ summary?.totalUsers ?? '—' }}</strong>
            <span>注册用户</span>
          </div>
        </div>
      </div>

      <div class="panel admin-panel">
        <el-tabs v-model="activeTab" class="admin-tabs" @tab-change="handleTabChange">
          <el-tab-pane name="claims">
            <template #label>
              <span class="tab-label">
                <el-icon><Tickets /></el-icon>
                交接纠纷与记录
                <em v-if="summary?.disputes">{{ summary.disputes }}</em>
              </span>
            </template>
            <AdminClaims @changed="loadSummary" />
          </el-tab-pane>

          <el-tab-pane name="items">
            <template #label>
              <span class="tab-label"><el-icon><Collection /></el-icon>物品管理</span>
            </template>
            <AdminItems @changed="loadSummary" />
          </el-tab-pane>

          <el-tab-pane name="categories">
            <template #label>
              <span class="tab-label"><el-icon><Menu /></el-icon>分类管理</span>
            </template>
            <AdminCategories @changed="loadSummary" />
          </el-tab-pane>

          <el-tab-pane name="announcements">
            <template #label>
              <span class="tab-label"><el-icon><Bell /></el-icon>公告管理</span>
            </template>
            <AdminAnnouncements @changed="loadSummary" />
          </el-tab-pane>

          <el-tab-pane name="users">
            <template #label>
              <span class="tab-label"><el-icon><UserFilled /></el-icon>用户管理</span>
            </template>
            <AdminUsers @changed="loadSummary" />
          </el-tab-pane>
        </el-tabs>
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { statsApi } from '../api'
import AdminClaims from './admin/AdminClaims.vue'
import AdminItems from './admin/AdminItems.vue'
import AdminCategories from './admin/AdminCategories.vue'
import AdminAnnouncements from './admin/AdminAnnouncements.vue'
import AdminUsers from './admin/AdminUsers.vue'

const route = useRoute()
const router = useRouter()

const tabs = ['claims', 'items', 'categories', 'announcements', 'users']
const activeTab = ref(tabs.includes(String(route.query.tab)) ? String(route.query.tab) : 'claims')

const summary = ref(null)
const summaryLoading = ref(false)

async function loadSummary() {
  summaryLoading.value = true
  try {
    summary.value = await statsApi.overview()
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    summaryLoading.value = false
  }
}

function handleTabChange(name) {
  router.replace({ path: '/admin', query: { tab: name } })
}

watch(
  () => route.query.tab,
  (tab) => {
    if (tabs.includes(String(tab)) && tab !== activeTab.value) {
      activeTab.value = String(tab)
    }
  }
)

onMounted(loadSummary)
</script>

<style scoped>
.summary-grid {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 14px;
  margin-bottom: 20px;
}

.summary-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 15px 16px;
  border-radius: 16px;
  background: #ffffff;
  border: 1px solid var(--line);
  box-shadow: 0 8px 22px rgba(21, 61, 43, 0.04);
}

.summary-card.highlight {
  border-color: #f3dcb6;
  background: linear-gradient(135deg, #fffdf8, #fff7ea);
}

.summary-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  font-size: 19px;
  flex-shrink: 0;
}

.summary-icon.amber {
  color: #c47a16;
  background: #fff1dd;
}

.summary-icon.green {
  color: #17845a;
  background: var(--brand-100);
}

.summary-icon.blue {
  color: #3b6fd4;
  background: #e9f0ff;
}

.summary-icon.purple {
  color: #7c4ddb;
  background: #f1eaff;
}

.summary-icon.teal {
  color: #0e8a8a;
  background: #e2f6f6;
}

.summary-card strong {
  display: block;
  font-size: 23px;
  line-height: 1.15;
  font-weight: 800;
  color: var(--ink-900);
}

.summary-card span:last-child {
  display: block;
  margin-top: 2px;
  font-size: 12.5px;
  color: var(--ink-600);
  white-space: nowrap;
}

.admin-panel {
  padding: 10px 22px 24px;
}

.admin-tabs :deep(.el-tabs__header) {
  margin-bottom: 18px;
}

.tab-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
}

.tab-label em {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  border-radius: 999px;
  background: #fff1dd;
  color: #b45309;
  font-size: 11px;
  font-style: normal;
  font-weight: 700;
}

@media (max-width: 1080px) {
  .summary-grid {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}

@media (max-width: 680px) {
  .summary-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }

  .admin-panel {
    padding: 8px 14px 18px;
  }
}
</style>
