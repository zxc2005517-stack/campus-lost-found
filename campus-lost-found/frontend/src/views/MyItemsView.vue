<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">MY PUBLICATIONS</span>
          <h1>我的发布</h1>
          <p class="page-desc">管理你发布的失物与拾物信息，查看认领申请或捡到线索进度，及时更新物品状态。</p>
        </div>
        <el-button type="primary" size="large" round @click="router.push('/publish')">
          <el-icon><Plus /></el-icon>
          发布新信息
        </el-button>
      </div>

      <div class="panel table-panel">
        <div v-loading="loading">
          <el-table v-if="items.length" :data="items" style="width: 100%">
            <el-table-column label="物品信息" min-width="250">
              <template #default="{ row }">
                <div class="item-cell">
                  <div class="mini-thumb">
                    <img v-if="row.imageUrl" :src="resolveImageUrl(row.imageUrl)" :alt="row.title" />
                    <span v-else :style="{ background: categoryVisual(row.categoryName, row.categoryId).background }">
                      {{ categoryVisual(row.categoryName, row.categoryId).emoji }}
                    </span>
                  </div>
                  <div class="item-text">
                    <router-link :to="`/items/${row.id}`" class="item-title">{{ row.title }}</router-link>
                    <small>{{ row.categoryName }} · {{ row.location }}</small>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column label="类型" width="82" align="center">
              <template #default="{ row }">
                <span class="pill" :class="row.type === 'LOST' ? 'pill-lost' : 'pill-found'">
                  {{ itemTypeMeta[row.type]?.label || row.type }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="96" align="center">
              <template #default="{ row }">
                <span class="pill" :class="`pill-${row.status.toLowerCase()}`">
                  {{ itemStatusLabel(row.status, row.type) }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="丢失 / 拾取时间" width="150">
              <template #default="{ row }">{{ formatDateTime(row.eventTime) }}</template>
            </el-table-column>
            <el-table-column label="浏览" width="74" align="center">
              <template #default="{ row }">{{ row.viewCount }}</template>
            </el-table-column>
            <el-table-column label="操作" width="310" fixed="right">
              <template #default="{ row }">
                <div class="row-actions">
                  <el-button text type="primary" size="small" @click="router.push(`/items/${row.id}`)">
                    查看与处理
                  </el-button>
                  <el-button
                    v-if="['OPEN','CLOSED'].includes(row.status)"
                    text
                    type="primary"
                    size="small"
                    @click="router.push(`/items/${row.id}/edit`)"
                  >
                    编辑
                  </el-button>
                  <el-button text type="primary" size="small" @click="openClaims(row)">
                    {{ row.type === 'LOST' ? '线索记录' : '认领记录' }}
                  </el-button>
                  <el-button
                    v-if="row.status === 'OPEN'"
                    text
                    type="warning"
                    size="small"
                    @click="changeStatus(row, 'CLOSED')"
                  >
                    关闭
                  </el-button>
                  <el-button
                    v-else-if="row.status === 'CLOSED'"
                    text
                    type="success"
                    size="small"
                    @click="changeStatus(row, 'OPEN')"
                  >
                    重新开启
                  </el-button>
                  <el-button v-if="['OPEN','CLOSED'].includes(row.status)" text type="danger" size="small" @click="handleDelete(row)">
                    删除
                  </el-button>
                </div>
              </template>
            </el-table-column>
          </el-table>

          <el-empty v-else-if="!loading" description="你还没有发布过失物或拾物信息">
            <el-button type="primary" round @click="router.push('/publish')">去发布第一条信息</el-button>
          </el-empty>
        </div>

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
    </div>

    <el-dialog
      v-model="claimDialogVisible"
      :title="claimTarget?.type === 'LOST' ? '捡到线索记录' : '认领申请记录'"
      width="620px"
    >
      <div v-if="claimTarget" class="dialog-target">
        <span class="target-emoji" :style="{ background: categoryVisual(claimTarget.categoryName, claimTarget.categoryId).background }">
          {{ categoryVisual(claimTarget.categoryName, claimTarget.categoryId).emoji }}
        </span>
        <div>
          <strong>{{ claimTarget.title }}</strong>
          <small>{{ claimTarget.categoryName }} · {{ claimTarget.location }}</small>
        </div>
        <el-button type="primary" round @click="router.push('/items/' + claimTarget.id)">前往处理</el-button>
      </div>

      <div v-loading="claimLoading" class="dialog-body">
        <div v-if="itemClaims.length" class="dialog-claims">
          <div v-for="claim in itemClaims" :key="claim.id" class="dialog-claim">
            <div class="claim-top">
              <div class="claim-user">
                <span class="claim-avatar">{{ (claim.applicantName || '同').slice(0, 1) }}</span>
                <div>
                  <strong>{{ claim.applicantName }}</strong>
                  <small>@{{ claim.applicantUsername }} · {{ formatDateTime(claim.createdAt) }}</small>
                </div>
              </div>
              <span class="pill" :class="`pill-${claim.status.toLowerCase()}`">
                {{ claimStatusMeta[claim.status]?.label || claim.status }}
              </span>
            </div>
            <p class="claim-text">{{ applicationDescLabel(claimTarget?.type) }}：{{ claim.description }}</p>
            <div v-if="claim.imageUrl" class="dialog-claim-media">
              <el-image
                :src="resolveImageUrl(claim.imageUrl)"
                :preview-src-list="[resolveImageUrl(claim.imageUrl)]"
                fit="cover"
                class="dialog-claim-photo"
                preview-teleported
              />
              <span>{{ claimTarget?.type === 'LOST' ? '捡到物品照片' : '认领凭证图片' }}</span>
            </div>
            <div class="claim-contact">
              <span><el-icon><Phone /></el-icon> {{ claim.contact }}</span>
              <span v-if="claim.reviewerName">审核人：{{ claim.reviewerName }}</span>
            </div>
            <div v-if="claim.reviewRemark" class="claim-review">审核意见：{{ claim.reviewRemark }}</div>
          </div>
        </div>
        <el-empty
          v-else-if="!claimLoading"
          :image-size="80"
          :description="claimTarget?.type === 'LOST' ? '暂时还没有人提供捡到线索' : '暂时还没有人申请认领这件物品'"
        />
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { claimApi, itemApi } from '../api'
import { useAuthStore } from '../stores/auth'
import {
  applicationDescLabel,
  categoryVisual,
  claimStatusMeta,
  formatDateTime,
  itemStatusLabel,
  itemTypeMeta,
  resolveImageUrl
} from '../utils/format'

const router = useRouter()
const auth = useAuthStore()

const items = ref([])
const total = ref(0)
const page = ref(1)
const size = 8
const loading = ref(false)

const claimDialogVisible = ref(false)
const claimTarget = ref(null)
const itemClaims = ref([])
const claimLoading = ref(false)

const isAdmin = computed(() => auth.state.user?.role === 'ADMIN')

async function loadItems() {
  loading.value = true
  try {
    const data = await itemApi.my({ page: page.value, size })
    items.value = data.content || []
    total.value = data.total || 0
  } catch (e) {
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handlePageChange(currentPage) {
  page.value = currentPage
  loadItems()
}

async function changeStatus(item, status) {
  try {
    if (status === 'CLOSED') {
      await ElMessageBox.confirm('关闭后未完成的申请和线索将结束，重新开启不会恢复。', '确认关闭')
    }
    await itemApi.updateStatus(item.id, status)
    ElMessage.success(status === 'CLOSED' ? '信息已关闭' : '信息已重新开启')
    await loadItems()
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

async function handleDelete(item) {
  try {
    await ElMessageBox.confirm(
      `确定删除“${item.title}”吗？仅可删除没有申请记录的未完成信息。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    await itemApi.remove(item.id)
    ElMessage.success('信息已删除')
    if (items.value.length === 1 && page.value > 1) page.value -= 1
    await loadItems()
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

async function openClaims(item) {
  claimTarget.value = item
  itemClaims.value = []
  claimDialogVisible.value = true
  claimLoading.value = true
  try {
    const data = await claimApi.forItem(item.id)
    itemClaims.value = Array.isArray(data) ? data : []
  } catch (e) {
    itemClaims.value = []
  } finally {
    claimLoading.value = false
  }
}

onMounted(loadItems)
</script>

<style scoped>
.item-cell {
  display: flex;
  align-items: center;
  gap: 11px;
  min-width: 0;
}

.mini-thumb {
  width: 52px;
  height: 46px;
  border-radius: 11px;
  overflow: hidden;
  flex-shrink: 0;
  background: var(--brand-50);
  display: flex;
  align-items: center;
  justify-content: center;
}

.mini-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.mini-thumb span {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 21px;
}

.item-text {
  min-width: 0;
}

.item-title {
  display: block;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 230px;
}

.item-title:hover {
  color: var(--brand-700);
}

.item-text small {
  display: block;
  margin-top: 3px;
  font-size: 11.5px;
  color: var(--ink-500);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 230px;
}

.row-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 0 2px;
}

.row-actions .el-button {
  margin-left: 0;
  padding: 4px 6px;
}

.dialog-target {
  display: flex;
  align-items: center;
  gap: 11px;
  padding: 12px 14px;
  border-radius: 14px;
  background: #f7fbf8;
  border: 1px solid var(--line);
  margin-bottom: 16px;
}

.target-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  font-size: 22px;
  flex-shrink: 0;
}

.dialog-target > div {
  flex: 1;
  min-width: 0;
}

.dialog-target strong {
  display: block;
  font-size: 14px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dialog-target small {
  display: block;
  color: var(--ink-600);
  font-size: 12px;
  margin-top: 2px;
}

.dialog-body {
  min-height: 120px;
}

.dialog-claims {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-height: 460px;
  overflow-y: auto;
  padding-right: 4px;
}

.dialog-claim {
  padding: 14px 16px;
  border-radius: 14px;
  border: 1px solid var(--line);
  background: #fcfefd;
}

.claim-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.claim-user {
  display: flex;
  align-items: center;
  gap: 9px;
  min-width: 0;
}

.claim-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  color: #fff;
  font-size: 12px;
  font-weight: 700;
  background: linear-gradient(135deg, #34b77c, #157a52);
  flex-shrink: 0;
}

.claim-user strong {
  display: block;
  font-size: 13px;
}

.claim-user small {
  display: block;
  font-size: 11.5px;
  color: var(--ink-500);
  margin-top: 1px;
}

.claim-text {
  margin-top: 9px;
  font-size: 13px;
  line-height: 1.7;
  color: var(--ink-700);
  white-space: pre-wrap;
}

.claim-contact {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 16px;
  margin-top: 8px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.claim-contact span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.claim-review {
  margin-top: 9px;
  padding: 7px 10px;
  border-radius: 9px;
  background: #f5f8f6;
  font-size: 12.5px;
  color: var(--ink-600);
}

.dialog-claim-media {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 9px;
  font-size: 12px;
  color: var(--ink-500);
}

.dialog-claim-photo {
  width: 104px;
  height: 78px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}
</style>
