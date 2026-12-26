<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">MY APPLICATIONS</span>
          <h1>我的申请</h1>
          <p class="page-desc">查看你提交的认领申请或捡到线索、审核进度和审核意见，待审核的申请可以随时取消。</p>
        </div>
        <el-button size="large" round @click="router.push('/items')">
          <el-icon><Search /></el-icon>
          去大厅找找看
        </el-button>
      </div>

      <div v-if="claims.length" class="summary-row">
        <template v-for="(meta,key) in claimStatusMeta" :key="key">
          <div v-if="counts[key]" class="summary-chip">{{ meta.label }} <strong>{{ counts[key] }}</strong></div>
        </template>
      </div>

      <div v-loading="loading" class="claims-wrap">
        <div v-if="claims.length" class="claims-list">
          <article v-for="claim in claims" :key="claim.id" class="panel claim-card">
            <div class="claim-body">
              <div class="thumb">
                <img v-if="claim.itemImageUrl" :src="resolveImageUrl(claim.itemImageUrl)" :alt="claim.itemTitle" />
                <span
                  v-else
                  :style="{ background: categoryVisual(claim.itemType === 'LOST' ? '失物' : '拾物', claim.itemId).background }"
                >
                  {{ claim.itemType === 'LOST' ? '🔍' : '🎁' }}
                </span>
              </div>

              <div class="info">
                <div class="title-row">
                  <router-link :to="`/items/${claim.itemId}`" class="claim-title">{{ claim.itemTitle }}</router-link>
                  <div class="pills">
                    <span class="kind-tag">{{ applicationKindLabel(claim.itemType) }}</span>
                    <span class="pill" :class="claim.itemType === 'LOST' ? 'pill-lost' : 'pill-found'">
                      {{ itemTypeMeta[claim.itemType]?.label || claim.itemType }}
                    </span>
                    <span class="pill" :class="`pill-${claim.itemStatus?.toLowerCase()}`">
                      物品{{ itemStatusLabel(claim.itemStatus, claim.itemType) }}
                    </span>
                  </div>
                </div>

                <div class="desc-block">
                  <span class="desc-label">{{ applicationDescLabel(claim.itemType) }}</span>
                  <p class="claim-desc">{{ claim.description }}</p>
                  <div v-if="claim.imageUrl" class="claim-media">
                    <el-image
                      :src="resolveImageUrl(claim.imageUrl)"
                      :preview-src-list="[resolveImageUrl(claim.imageUrl)]"
                      fit="cover"
                      class="claim-photo"
                      preview-teleported
                    />
                    <span class="claim-media-tip">
                      {{ claim.itemType === 'LOST' ? '捡到物品照片' : '认领凭证图片' }}
                    </span>
                  </div>
                </div>

                <div class="claim-meta">
                  <span><el-icon><Phone /></el-icon>{{ claim.contact }}</span>
                  <span><el-icon><Clock /></el-icon>提交于 {{ formatDateTime(claim.createdAt) }}</span>
                </div>

                <div v-if="claim.reviewRemark" class="review-box">
                  <div class="review-head">
                    <strong>审核意见</strong>
                    <small v-if="claim.reviewerName">
                      {{ claim.reviewerName }} · {{ formatDateTime(claim.reviewedAt) }}
                    </small>
                  </div>
                  <p>{{ claim.reviewRemark }}</p>
                </div>
              </div>

              <div class="claim-side">
                <span class="pill" :class="`pill-${claim.status.toLowerCase()}`">
                  {{ claimStatusMeta[claim.status]?.label || claim.status }}
                </span>
                <small v-if="claim.ownerContact">联系发布者 · {{ claim.ownerContact }}</small>
                <ClaimActions :claim="claim" role="applicant" @changed="loadClaims" />
                <small>{{ fromNow(claim.createdAt) }}</small>
                <div class="side-actions">
                  <el-button size="small" round @click="router.push(`/items/${claim.itemId}`)">查看物品</el-button>
                  <el-button
                    v-if="['PENDING','WAITING','ACCEPTED'].includes(claim.status)"
                    size="small"
                    round
                    type="warning"
                    plain
                    @click="handleCancel(claim)"
                  >
                    取消申请
                  </el-button>
                </div>
              </div>
            </div>
          </article>
        </div>

        <div v-else-if="!loading" class="panel empty-panel">
          <el-empty description="你还没有提交过认领申请或捡到线索">
            <el-button type="primary" round @click="router.push('/items')">去失物招领大厅看看</el-button>
          </el-empty>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import ClaimActions from '../components/ClaimActions.vue'
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { claimApi } from '../api'
import {
  applicationDescLabel,
  applicationKindLabel,
  categoryVisual,
  claimStatusMeta,
  formatDateTime,
  fromNow,
  itemStatusLabel,
  itemTypeMeta,
  resolveImageUrl
} from '../utils/format'

const router = useRouter()

const claims = ref([])
const loading = ref(false)

const counts = reactive({ PENDING: 0, APPROVED: 0, REJECTED: 0, CANCELLED: 0 })

async function loadClaims() {
  loading.value = true
  try {
    const data = await claimApi.my()
    claims.value = Array.isArray(data) ? data : []
    Object.keys(claimStatusMeta).forEach((key) => {
      counts[key] = claims.value.filter((claim) => claim.status === key).length
    })
  } catch (e) {
    claims.value = []
  } finally {
    loading.value = false
  }
}

async function handleCancel(claim) {
  const kind = applicationKindLabel(claim.itemType)
  try {
    await ElMessageBox.confirm(`确定取消这条${kind}吗？取消后可以重新提交。`, '取消申请', {
      type: 'warning',
      confirmButtonText: '确定取消',
      cancelButtonText: '再想想'
    })
  } catch (e) {
    return
  }
  try {
    await claimApi.cancel(claim.id)
    ElMessage.success(`${kind}已取消`)
    await loadClaims()
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

onMounted(loadClaims)
</script>

<style scoped>
.summary-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-bottom: 18px;
}

.summary-chip {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 14px;
  border-radius: 999px;
  background: #ffffff;
  border: 1px solid var(--line);
  font-size: 13px;
  color: var(--ink-600);
}

.summary-chip strong {
  color: var(--ink-900);
  font-size: 14px;
}

.dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
}

.dot.pending {
  background: var(--amber);
}

.dot.approved {
  background: var(--brand-500);
}

.dot.rejected {
  background: var(--red);
}

.dot.cancelled {
  background: #98a4af;
}

.claims-wrap {
  min-height: 180px;
}

.claims-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.claim-card {
  padding: 18px 20px;
}

.claim-body {
  display: flex;
  gap: 16px;
  align-items: flex-start;
}

.thumb {
  width: 74px;
  height: 74px;
  border-radius: 16px;
  overflow: hidden;
  flex-shrink: 0;
  background: var(--brand-50);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb span {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  font-size: 32px;
}

.info {
  flex: 1;
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
}

.claim-title {
  font-size: 16px;
  font-weight: 700;
  color: var(--ink-900);
  transition: color 0.2s ease;
}

.claim-title:hover {
  color: var(--brand-700);
}

.pills {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.kind-tag {
  display: inline-flex;
  align-items: center;
  padding: 3px 10px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 600;
  color: var(--brand-700);
  background: var(--brand-50);
  border: 1px solid var(--brand-200);
  white-space: nowrap;
}

.desc-block {
  margin-top: 9px;
}

.desc-label {
  display: inline-block;
  font-size: 11.5px;
  font-weight: 600;
  color: var(--ink-500);
  letter-spacing: 0.02em;
}

.claim-desc {
  margin-top: 4px;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--ink-700);
  white-space: pre-wrap;
}

.claim-media {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
}

.claim-photo {
  width: 104px;
  height: 78px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.claim-media-tip {
  font-size: 12px;
  color: var(--ink-500);
}

.claim-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 6px 18px;
  margin-top: 10px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.claim-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.review-box {
  margin-top: 12px;
  padding: 10px 12px;
  border-radius: 11px;
  background: #f7faf8;
  border: 1px solid var(--line);
}

.review-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
}

.review-head strong {
  font-size: 12.5px;
  color: var(--ink-700);
}

.review-head small {
  font-size: 11.5px;
  color: var(--ink-500);
}

.review-box p {
  margin-top: 4px;
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--ink-600);
}

.claim-side {
  display: flex;
  flex-direction: column;
  align-items: flex-end;
  gap: 7px;
  flex-shrink: 0;
  padding-left: 16px;
  border-left: 1px dashed var(--line);
}

.claim-side small {
  font-size: 11.5px;
  color: var(--ink-500);
}

.side-actions {
  display: flex;
  flex-direction: column;
  gap: 6px;
  margin-top: 4px;
}

.side-actions .el-button {
  margin-left: 0;
}

.empty-panel {
  padding: 30px;
}

@media (max-width: 760px) {
  .claim-body {
    flex-wrap: wrap;
  }

  .claim-side {
    width: 100%;
    flex-direction: row;
    flex-wrap: wrap;
    align-items: center;
    justify-content: flex-start;
    padding-left: 0;
    padding-top: 12px;
    border-left: none;
    border-top: 1px dashed var(--line);
  }

  .side-actions {
    flex-direction: row;
  }
}
</style>
