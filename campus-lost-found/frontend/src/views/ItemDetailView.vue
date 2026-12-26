<template>
  <div class="page detail-page">
    <div class="container">
      <div class="crumb">
        <router-link to="/">首页</router-link>
        <span>/</span>
        <router-link to="/items">失物招领</router-link>
        <span>/</span>
        <span class="current">{{ item?.title || '物品详情' }}</span>
      </div>

      <div v-loading="loading" class="panel detail-panel">
        <template v-if="item">
          <div class="detail-main">
            <div class="media">
              <img v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" :alt="item.title" />
              <div v-else class="media-placeholder" :style="{ background: visual.background }">
                <span class="media-emoji">{{ visual.emoji }}</span>
                <small>{{ item.categoryName || '校园物品' }}</small>
              </div>
            </div>

            <div class="content">
              <div class="pills">
                <span class="pill" :class="item.type === 'LOST' ? 'pill-lost' : 'pill-found'">
                  {{ typeMeta.label }}
                </span>
                <span class="pill" :class="`pill-${item.status.toLowerCase()}`">
                  {{ statusMeta.label }}
                </span>
                <span
                  v-if="myClaim"
                  class="pill"
                  :class="`pill-${myClaim.status.toLowerCase()}`"
                >
                  {{ item.type === 'LOST' ? '我的线索' : '我的认领' }}：{{ claimStatusMeta[myClaim.status]?.label || myClaim.status }}
                </span>
              </div>

              <h1 class="detail-title">{{ item.title }}</h1>

              <div class="meta-grid">
                <div class="meta-item">
                  <span class="meta-label"><el-icon><Collection /></el-icon>物品分类</span>
                  <span class="meta-value">{{ item.categoryName || '未分类' }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label"><el-icon><Location /></el-icon>{{ item.type === 'LOST' ? '丢失地点' : '拾取地点' }}</span>
                  <span class="meta-value">{{ item.location }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label"><el-icon><Clock /></el-icon>{{ item.type === 'LOST' ? '丢失时间' : '拾取时间' }}</span>
                  <span class="meta-value">{{ formatDateTime(item.eventTime) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label"><el-icon><Calendar /></el-icon>发布时间</span>
                  <span class="meta-value">{{ formatDateTime(item.createdAt) }}</span>
                </div>
                <div class="meta-item">
                  <span class="meta-label"><el-icon><User /></el-icon>发布人</span>
                  <span class="meta-value">{{ item.ownerName }} <em>@{{ item.ownerUsername }}</em></span>
                </div>
                <div class="meta-item">
                  <span class="meta-label"><el-icon><View /></el-icon>浏览次数</span>
                  <span class="meta-value">{{ item.viewCount }} 次</span>
                </div>
              </div>

              <div class="desc-block">
                <h3>物品描述</h3>
                <p>{{ item.description }}</p>
              </div>

              <div class="contact-block">
                <div>
                  <span class="contact-label"><el-icon><Phone /></el-icon>联系方式</span>
                  <strong>{{ item.contact || myClaim?.ownerContact || '采纳或同意后可见' }}</strong>
                </div>
                <small>请文明联系、核对物品特征，谨防冒领</small>
              </div>

              <p v-if="item.verification">私密核验信息 · {{ item.verification }}</p>
              <div class="action-row">
                <el-button v-if="isOwner && item.status === 'OPEN'" type="success" round size="large" @click="complete">
                  {{ item.type === 'LOST' ? '确认已找回' : '已线下归还' }}
                </el-button>
                <template v-if="!auth.state.token && item.status === 'OPEN'">
                  <el-button type="primary" size="large" round @click="goLogin">
                    <el-icon><User /></el-icon>
                    {{ item.type === 'LOST' ? '登录后提供线索' : '登录后申请认领' }}
                  </el-button>
                </template>
                <template v-else-if="auth.state.token && !isOwner && !isAdmin">
                  <el-button
                    type="primary"
                    size="large"
                    round
                    :disabled="claimDisabled"
                    @click="openClaimDialog"
                  >
                    <el-icon><Finished /></el-icon>
                    {{ claimButtonText }}
                  </el-button>
                </template>

                <template v-if="isOwner || isAdmin">
                  <el-button
                    v-if="editable"
                    size="large"
                    round
                    @click="router.push(`/items/${item.id}/edit`)"
                  >
                    <el-icon><Edit /></el-icon>
                    编辑信息
                  </el-button>
                  <el-button
                    v-if="isOwner && !isAdmin && item.status === 'OPEN'"
                    size="large"
                    round
                    @click="changeStatus('CLOSED')"
                  >
                    <el-icon><CircleClose /></el-icon>
                    关闭信息
                  </el-button>
                  <el-button
                    v-if="isOwner && !isAdmin && item.status === 'CLOSED'"
                    size="large"
                    round
                    @click="changeStatus('OPEN')"
                  >
                    <el-icon><Refresh /></el-icon>
                    重新开启
                  </el-button>
                  <el-dropdown v-if="isAdmin && ['OPEN','CLOSED'].includes(item.status)" trigger="click" @command="changeStatus">
                    <el-button size="large" round>
                      <el-icon><Setting /></el-icon>
                      修改状态
                      <el-icon class="el-icon--right"><ArrowDown /></el-icon>
                    </el-button>
                    <template #dropdown>
                      <el-dropdown-menu>
                        <el-dropdown-item command="OPEN">{{ item.type === 'LOST' ? '设为寻找中' : '设为待认领' }}</el-dropdown-item>
                        <el-dropdown-item command="CLOSED">设为已关闭</el-dropdown-item>
                      </el-dropdown-menu>
                    </template>
                  </el-dropdown>
                  <el-button v-if="editable" type="danger" plain size="large" round @click="handleDelete">
                    <el-icon><Delete /></el-icon>
                    删除
                  </el-button>
                </template>
              </div>

              <div v-if="myClaim && !isOwner && !isAdmin" class="my-claim-box">
                <ClaimActions :claim="myClaim" role="applicant" @changed="loadItem" />
                <div class="my-claim-head">
                  <strong>{{ item.type === 'LOST' ? '我的捡到线索' : '我的认领申请' }}</strong>
                  <span class="pill" :class="`pill-${myClaim.status.toLowerCase()}`">
                    {{ claimStatusMeta[myClaim.status]?.label || myClaim.status }}
                  </span>
                </div>
                <p>提交时间：{{ formatDateTime(myClaim.createdAt) }}</p>
                <p v-if="myClaim.reviewedAt">审核时间：{{ formatDateTime(myClaim.reviewedAt) }}</p>
                <p v-if="myClaim.reviewRemark">审核意见：{{ myClaim.reviewRemark }}</p>
                <div v-if="myClaim.imageUrl" class="my-claim-media">
                  <el-image
                    :src="resolveImageUrl(myClaim.imageUrl)"
                    :preview-src-list="[resolveImageUrl(myClaim.imageUrl)]"
                    fit="cover"
                    class="my-claim-photo"
                    preview-teleported
                  />
                  <span>我提交的{{ item.type === 'LOST' ? '捡到物品照片' : '凭证图片' }}</span>
                </div>
              </div>
            </div>
          </div>

          <div v-if="canManage" class="claims-section">
            <div class="section-head">
              <div>
                <h2>{{ item.type === 'LOST' ? '捡到线索记录' : '认领申请记录' }}</h2>
                <p class="section-sub">
                  {{ item.type === 'LOST' ? '可采纳多条线索，实际拿回物品后再确认找回。' : '发布者核对证明后选择一人交接，失主确认收到后完成。' }}
                </p>
              </div>
              <span class="count-badge">{{ itemClaims.length }} 条{{ item.type === 'LOST' ? '线索' : '申请' }}</span>
            </div>

            <div v-if="itemClaims.length" class="claim-list">
              <div v-for="claim in itemClaims" :key="claim.id" class="claim-row">
                <div class="claim-head">
                  <div class="claim-applicant">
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
                <p class="claim-desc">{{ applicationDescLabel(item.type) }}：{{ claim.description }}</p>
                <div v-if="claim.imageUrl" class="claim-media">
                  <el-image
                    :src="resolveImageUrl(claim.imageUrl)"
                    :preview-src-list="[resolveImageUrl(claim.imageUrl)]"
                    fit="cover"
                    class="claim-photo"
                    preview-teleported
                  />
                  <span class="claim-media-tip">{{ item.type === 'LOST' ? '捡到物品照片' : '认领凭证图片' }}</span>
                </div>
                <div class="claim-meta">
                  <span><el-icon><Phone /></el-icon> {{ claim.contact }}</span>
                  <span v-if="claim.reviewerName"><el-icon><User /></el-icon> 审核人：{{ claim.reviewerName }}</span>
                </div>
                <div v-if="claim.reviewRemark" class="claim-remark">
                  审核意见：{{ claim.reviewRemark }}
                </div>
                <ClaimActions :claim="claim" :role="isOwner ? 'owner' : 'admin'" @changed="loadItem" />
                <div v-if="isOwner && claim.status === 'PENDING'" class="claim-actions">
                  <el-button type="primary" size="small" round @click="openReview(claim, true)">
                    <el-icon><Check /></el-icon>
                    {{ item.type === 'LOST' ? '采纳线索' : '同意交接' }}
                  </el-button>
                  <el-button type="danger" plain size="small" round @click="openReview(claim, false)">
                    <el-icon><Close /></el-icon>
                    驳回
                  </el-button>
                </div>
              </div>
            </div>
            <el-empty
              v-else
              :image-size="80"
              :description="item.type === 'LOST' ? '暂时还没有人提供捡到线索' : '暂时还没有人提交认领申请'"
            />
          </div>
        </template>

        <div v-else-if="!loading" class="empty-panel">
          <el-empty description="物品信息不存在或已被删除">
            <el-button type="primary" round @click="router.push('/items')">返回失物招领大厅</el-button>
          </el-empty>
        </div>
      </div>
    </div>

    <el-dialog
      v-model="claimDialogVisible"
      :title="item?.type === 'LOST' ? '提供捡到线索' : '申请认领'"
      width="540px"
      :close-on-click-modal="false"
    >
      <div v-if="item" class="dialog-item">
        <span class="dialog-emoji" :style="{ background: visual.background }">{{ visual.emoji }}</span>
        <div>
          <strong>{{ item.title }}</strong>
          <small>{{ item.categoryName }} · {{ item.location }}</small>
        </div>
      </div>
      <el-alert
        type="info"
        :closable="false"
        show-icon
        :title="item?.type === 'LOST'
          ? '你捡到了失主丢失的物品？请描述捡到物品的特征，上传照片并留下联系方式，失主可查看并采纳线索。'
          : '请如实填写物品特征与归属证明，拾获者核对后可约定交接，拿到物品后请确认收到。'"
        class="dialog-alert"
      />
      <el-form ref="claimFormRef" :model="claimForm" :rules="claimRules" label-position="top">
        <el-form-item :label="item?.type === 'LOST' ? '捡到物品描述' : '认领说明 / 物品特征'" prop="description">
          <el-input
            v-model="claimForm.description"
            type="textarea"
            :rows="4"
            maxlength="1000"
            show-word-limit
            :placeholder="item?.type === 'LOST'
              ? '请描述你捡到物品的颜色、品牌、特征，以及捡到的地点和时间、目前物品的保管方式...'
              : '请描述物品的颜色、品牌、特征、遗失地点，或提供能证明归属的信息...'"
          />
        </el-form-item>
        <el-form-item :label="item?.type === 'LOST' ? '捡到物品照片（建议上传）' : '凭证图片（选填）'">
          <div class="claim-upload">
            <div v-if="claimForm.imageUrl" class="claim-upload-preview">
              <el-image
                :src="claimForm.imageUrl"
                :preview-src-list="[claimForm.imageUrl]"
                fit="cover"
                class="claim-upload-img"
                preview-teleported
              />
              <el-button size="small" round type="danger" plain @click="claimForm.imageUrl = ''">
                移除图片
              </el-button>
            </div>
            <el-upload v-else :show-file-list="false" :http-request="handleClaimUpload" accept="image/*">
              <el-button round :loading="uploading">
                <el-icon><UploadFilled /></el-icon>
                {{ uploading ? '上传中...' : (item?.type === 'LOST' ? '上传捡到物品照片' : '上传凭证图片') }}
              </el-button>
            </el-upload>
            <span class="upload-hint">
              {{
                item?.type === 'LOST'
                  ? '上传你捡到物品的照片，方便失主辨认（选填，支持 jpg/png 等格式，5MB 以内）'
                  : '选填，支持 jpg/png 等格式，5MB 以内'
              }}
            </span>
          </div>
        </el-form-item>
        <el-form-item label="联系方式" prop="contact">
          <el-input v-model="claimForm.contact" maxlength="100" placeholder="手机号 / 微信号 / QQ 号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="claimDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitClaim">
          {{ item?.type === 'LOST' ? '提交捡到线索' : '提交认领申请' }}
        </el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="reviewDialogVisible"
      :title="item?.type === 'LOST' ? '审核捡到线索' : '审核认领申请'"
      width="520px"
      :close-on-click-modal="false"
    >
      <div v-if="reviewTarget" class="review-summary">
        <p><span>物品：</span>{{ reviewTarget.itemTitle }}</p>
        <p><span>申请人：</span>{{ reviewTarget.applicantName }}（@{{ reviewTarget.applicantUsername }}）</p>
        <p><span>联系方式：</span>{{ reviewTarget.contact }}</p>
        <p><span>{{ applicationDescLabel(reviewTarget.itemType) }}：</span>{{ reviewTarget.description }}</p>
        <div v-if="reviewTarget.imageUrl" class="review-image">
          <el-image
            :src="resolveImageUrl(reviewTarget.imageUrl)"
            :preview-src-list="[resolveImageUrl(reviewTarget.imageUrl)]"
            fit="cover"
            class="review-photo"
            preview-teleported
          />
          <span>{{ reviewTarget.itemType === 'LOST' ? '捡到物品照片' : '认领凭证图片' }}</span>
        </div>
      </div>
      <el-form label-position="top">
        <el-form-item label="审核结果">
          <el-radio-group v-model="reviewForm.approved">
            <el-radio :value="true">{{ item?.type === 'LOST' ? '采纳线索' : '同意交接' }}</el-radio>
            <el-radio :value="false">驳回申请</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item :label="reviewForm.approved ? '审核意见（选填）' : '驳回原因（必填）'">
          <el-input
            v-model="reviewForm.remark"
            type="textarea"
            :rows="3"
            maxlength="500"
            show-word-limit
            :placeholder="reviewForm.approved ? '例如：特征核对无误，请到学生活动中心领取' : '请说明驳回原因，方便申请人补充信息'"
          />
        </el-form-item>
      </el-form>
      <el-alert
        v-if="reviewForm.approved"
        type="warning"
        :closable="false"
        show-icon
        :title="item?.type === 'LOST'
          ? '采纳后仍可接收其他线索。拿回物品后，请点击确认已找回。'
          : '同意后其他申请暂时等待，交接失败可恢复。'"
      />
      <template #footer>
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button
          :type="reviewForm.approved ? 'primary' : 'danger'"
          :loading="reviewSubmitting"
          @click="submitReview"
        >
          {{ reviewForm.approved ? '确认通过' : '确认驳回' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import ClaimActions from '../components/ClaimActions.vue'
import { computed, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { claimApi, itemApi, uploadApi } from '../api'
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

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const item = ref(null)
const loading = ref(false)
const itemClaims = ref([])
const myClaims = ref([])

const claimDialogVisible = ref(false)
const claimFormRef = ref(null)
const claimForm = reactive({ description: '', contact: '', imageUrl: '' })
const claimRules = {
  description: [
    { required: true, message: '请填写认领说明或捡到物品描述', trigger: 'blur' },
    { min: 5, message: '说明内容至少填写 5 个字', trigger: 'blur' }
  ],
  contact: [{ required: true, message: '请填写联系方式', trigger: 'blur' }]
}
const submitting = ref(false)
const uploading = ref(false)

const reviewDialogVisible = ref(false)
const reviewTarget = ref(null)
const reviewForm = reactive({ approved: true, remark: '' })
const reviewSubmitting = ref(false)

const itemId = computed(() => Number(route.params.id))

const visual = computed(() =>
  categoryVisual(item.value?.categoryName || '', item.value?.categoryId || itemId.value)
)
const typeMeta = computed(() => itemTypeMeta[item.value?.type] || { label: '物品' })
const statusMeta = computed(() => ({
  label: itemStatusLabel(item.value?.status, item.value?.type) || '未知'
}))

const isOwner = computed(
  () => !!auth.state.user && !!item.value && auth.state.user.id === item.value.ownerId
)
const isAdmin = computed(() => auth.state.user?.role === 'ADMIN')
const canManage = computed(() => isOwner.value || isAdmin.value)

const myClaim = computed(() => myClaims.value.find((claim) => claim.itemId === itemId.value) || null)

const claimDisabled = computed(() => {
  if (!item.value || item.value.status !== 'OPEN') return true
  if (!auth.state.token || isOwner.value || isAdmin.value) return true
  return ['PENDING', 'APPROVED', 'ACCEPTED'].includes(myClaim.value?.status)
})

const claimButtonText = computed(() => {
  if (!item.value) return '提交申请'
  const isLost = item.value.type === 'LOST'
  if (item.value.status === 'HANDOVER') return '正在交接'
  if (myClaim.value?.status === 'ACCEPTED') return '线索已采纳'
  if (item.value.status === 'CLAIMED') return isLost ? '物品已找回' : '物品已被认领'
  if (item.value.status === 'CLOSED') return '信息已关闭'
  if (!auth.state.token) return isLost ? '登录后提供线索' : '登录后申请认领'
  if (myClaim.value?.status === 'PENDING') return isLost ? '线索审核中' : '认领审核中'
  if (myClaim.value?.status === 'APPROVED') return isLost ? '线索已确认' : '认领已通过'
  if (['REJECTED', 'CANCELLED'].includes(myClaim.value?.status)) {
    return isLost ? '重新提供线索' : '重新申请认领'
  }
  return isLost ? '我捡到了，提供线索' : '申请认领'
})

async function loadItem() {
  loading.value = true
  try {
    item.value = await itemApi.detail(itemId.value)
    await refreshClaims()
  } catch (e) {
    item.value = null
  } finally {
    loading.value = false
  }
}

async function refreshClaims() {
  if (!auth.state.token || !item.value) {
    itemClaims.value = []
    myClaims.value = []
    return
  }
  try {
    const mine = await claimApi.my()
    myClaims.value = Array.isArray(mine) ? mine : []
  } catch (e) {
    myClaims.value = []
  }
  if (isOwner.value || isAdmin.value) {
    try {
      const list = await claimApi.forItem(itemId.value)
      itemClaims.value = Array.isArray(list) ? list : []
    } catch (e) {
      itemClaims.value = []
    }
  } else {
    itemClaims.value = []
  }
}

function goLogin() {
  router.push({ path: '/login', query: { redirect: route.fullPath } })
}

async function handleClaimUpload(options) {
  const file = options.file
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('仅支持上传图片文件')
    return
  }
  if (file.size > 5 * 1024 * 1024) {
    ElMessage.warning('图片大小不能超过 5MB')
    return
  }
  uploading.value = true
  try {
    claimForm.imageUrl = await uploadApi.upload(file)
    ElMessage.success('图片上传成功')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    uploading.value = false
  }
}

function openClaimDialog() {
  if (!auth.state.token) {
    goLogin()
    return
  }
  if (claimDisabled.value) return
  claimForm.description = ''
  claimForm.contact = auth.state.user?.phone || ''
  claimForm.imageUrl = ''
  claimDialogVisible.value = true
}

async function submitClaim() {
  if (!claimFormRef.value) return
  try {
    await claimFormRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const kind = item.value?.type === 'LOST' ? '捡到线索' : '认领申请'
    await claimApi.create({
      itemId: itemId.value,
      description: claimForm.description.trim(),
      contact: claimForm.contact.trim(),
      imageUrl: claimForm.imageUrl || null
    })
    ElMessage.success(`${kind}已提交，请耐心等待发布者处理`)
    claimDialogVisible.value = false
    await refreshClaims()
  } catch (e) {
    // 错误提示已由拦截器处理
  } finally {
    submitting.value = false
  }
}

const editable = computed(() => ['OPEN', 'CLOSED'].includes(item.value?.status) && !itemClaims.value.length)
async function complete() {
  const lost = item.value.type === 'LOST'
  try {
    const { value } = await ElMessageBox.prompt(
      lost ? '请说明找回方式（自行找回或线索协助）。确认后将结束所有线索。' : '仅限平台外已完成归还，请说明原因。所有未处理申请将结束。',
      lost ? '确认已找回' : '确认线下归还',
      { inputValidator: v => (!!v?.trim() && v.length <= 400) || '请填写 1 至 400 字' }
    )
    await itemApi.updateStatus(itemId.value, 'CLAIMED', value.trim())
    await loadItem()
  } catch { /* 取消或接口已提示 */ }
}

async function changeStatus(status) {
  if (status === item.value?.status) return
  try {
    if (status === 'CLOSED') {
      await ElMessageBox.confirm('关闭后未完成的申请和线索将结束，重新开启不会恢复。', '确认关闭')
    }
    await itemApi.updateStatus(itemId.value, status)
    ElMessage.success('物品状态已更新')
    await loadItem()
  } catch (e) {
    // 错误提示已处理
  }
}

async function handleDelete() {
  try {
    await ElMessageBox.confirm('删除后不可恢复，确定继续吗？', '删除确认', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await itemApi.remove(itemId.value)
    ElMessage.success('信息已删除')
    if (isAdmin.value && !isOwner.value) router.push('/admin?tab=items')
    else router.push('/my/items')
  } catch (e) {
    // 错误提示已处理
  }
}

function openReview(claim, approved) {
  reviewTarget.value = claim
  reviewForm.approved = approved
  reviewForm.remark = ''
  reviewDialogVisible.value = true
}

async function submitReview() {
  if (!reviewTarget.value) return
  if (!reviewForm.approved && !reviewForm.remark.trim()) {
    ElMessage.warning('驳回申请时请填写审核意见')
    return
  }
  reviewSubmitting.value = true
  try {
    await claimApi.review(reviewTarget.value.id, {
      approved: reviewForm.approved,
      remark: reviewForm.remark.trim() || undefined
    })
    const kind = item.value?.type === 'LOST' ? '捡到线索' : '认领申请'
    ElMessage.success(reviewForm.approved ? `${kind}已通过` : `${kind}已驳回`)
    reviewDialogVisible.value = false
    await loadItem()
  } catch (e) {
    // 错误提示已处理
  } finally {
    reviewSubmitting.value = false
  }
}

watch(
  () => route.params.id,
  () => {
    if (route.name === 'item-detail') loadItem()
  },
  { immediate: true }
)
</script>

<style scoped>
.crumb {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 8px;
  margin-bottom: 18px;
  font-size: 13px;
  color: var(--ink-500);
}

.crumb a:hover {
  color: var(--brand-700);
}

.crumb .current {
  color: var(--ink-700);
  max-width: 320px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.detail-panel {
  padding: 28px 30px 32px;
  min-height: 300px;
}

.detail-main {
  display: grid;
  grid-template-columns: minmax(0, 0.9fr) minmax(0, 1.1fr);
  gap: 32px;
  align-items: start;
}

.media {
  border-radius: 20px;
  overflow: hidden;
  aspect-ratio: 4 / 3.2;
  background: var(--brand-50);
  border: 1px solid var(--line);
}

.media img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.media-placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 10px;
  position: relative;
}

.media-placeholder::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.55) 1px, transparent 1px);
  background-size: 18px 18px;
  opacity: 0.6;
}

.media-emoji {
  position: relative;
  z-index: 1;
  font-size: 88px;
  filter: drop-shadow(0 14px 18px rgba(20, 60, 43, 0.18));
}

.media-placeholder small {
  position: relative;
  z-index: 1;
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.08em;
  color: rgba(20, 53, 40, 0.62);
}

.pills {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.detail-title {
  margin-top: 14px;
  font-size: clamp(24px, 2.6vw, 32px);
  line-height: 1.32;
  font-weight: 800;
  letter-spacing: -0.02em;
  color: var(--ink-900);
}

.meta-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px 18px;
  margin-top: 22px;
  padding: 18px;
  border-radius: 16px;
  background: #f7fbf8;
  border: 1px solid var(--line);
}

.meta-item {
  display: flex;
  flex-direction: column;
  gap: 3px;
  min-width: 0;
}

.meta-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--ink-500);
}

.meta-label .el-icon {
  color: var(--brand-500);
  font-size: 13px;
}

.meta-value {
  font-size: 13.5px;
  font-weight: 500;
  color: var(--ink-900);
  overflow-wrap: anywhere;
}

.meta-value em {
  font-style: normal;
  color: var(--ink-500);
  font-weight: 400;
  font-size: 12.5px;
  margin-left: 4px;
}

.desc-block {
  margin-top: 22px;
}

.desc-block h3 {
  font-size: 15px;
  font-weight: 700;
  color: var(--ink-900);
}

.desc-block p {
  margin-top: 8px;
  font-size: 14px;
  line-height: 1.9;
  color: var(--ink-700);
  white-space: pre-wrap;
  overflow-wrap: anywhere;
}

.contact-block {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  flex-wrap: wrap;
  margin-top: 20px;
  padding: 15px 17px;
  border-radius: 15px;
  background: linear-gradient(135deg, #f1faf5, #e9f6ef);
  border: 1px solid var(--brand-200);
}

.contact-block > div {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.contact-label {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--ink-600);
}

.contact-block strong {
  font-size: 16px;
  font-weight: 700;
  color: var(--brand-800);
  overflow-wrap: anywhere;
}

.contact-block small {
  font-size: 11.5px;
  color: var(--ink-500);
}

.action-row {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 22px;
}

.action-row .el-button {
  margin-left: 0;
}

.my-claim-box {
  margin-top: 18px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #fbfcfe;
  border: 1px solid var(--line);
  font-size: 13px;
  color: var(--ink-600);
  line-height: 1.8;
}

.my-claim-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 10px;
  margin-bottom: 4px;
}

.my-claim-head strong {
  color: var(--ink-900);
  font-size: 13.5px;
}

.claims-section {
  margin-top: 30px;
  padding-top: 26px;
  border-top: 1px solid var(--line);
}

.count-badge {
  padding: 4px 12px;
  border-radius: 999px;
  background: var(--brand-50);
  color: var(--brand-700);
  font-size: 12px;
  font-weight: 600;
  white-space: nowrap;
}

.claim-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.claim-row {
  padding: 15px 18px;
  border-radius: 15px;
  border: 1px solid var(--line);
  background: #fcfefd;
}

.claim-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
}

.claim-applicant {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.claim-avatar {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 50%;
  color: #fff;
  font-size: 13px;
  font-weight: 700;
  background: linear-gradient(135deg, #34b77c, #157a52);
  flex-shrink: 0;
}

.claim-applicant strong {
  display: block;
  font-size: 13.5px;
  color: var(--ink-900);
}

.claim-applicant small {
  display: block;
  margin-top: 1px;
  font-size: 11.5px;
  color: var(--ink-500);
}

.claim-desc {
  margin-top: 10px;
  font-size: 13.5px;
  line-height: 1.75;
  color: var(--ink-700);
  white-space: pre-wrap;
}

.claim-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 8px 18px;
  margin-top: 9px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.claim-meta span {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.claim-remark {
  margin-top: 10px;
  padding: 8px 11px;
  border-radius: 10px;
  background: #f5f8f6;
  font-size: 12.5px;
  color: var(--ink-600);
}

.claim-actions {
  display: flex;
  gap: 8px;
  margin-top: 12px;
}

.empty-panel {
  padding: 36px 20px;
}

.dialog-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  border-radius: 14px;
  background: #f7fbf8;
  border: 1px solid var(--line);
  margin-bottom: 14px;
}

.dialog-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  font-size: 22px;
  flex-shrink: 0;
}

.dialog-item strong {
  display: block;
  font-size: 14px;
}

.dialog-item small {
  display: block;
  margin-top: 2px;
  color: var(--ink-600);
  font-size: 12px;
}

.dialog-alert {
  margin-bottom: 16px;
  border-radius: 12px;
}

.review-summary {
  margin-bottom: 16px;
  padding: 12px 14px;
  border-radius: 14px;
  background: #f7fbf8;
  border: 1px solid var(--line);
  font-size: 13px;
  line-height: 1.8;
  color: var(--ink-700);
}

.review-summary span {
  color: var(--ink-500);
}

.claim-media,
.my-claim-media,
.review-image {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-top: 10px;
  font-size: 12px;
  color: var(--ink-500);
}

.claim-photo {
  width: 104px;
  height: 78px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.my-claim-photo {
  width: 92px;
  height: 68px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.review-photo {
  width: 120px;
  height: 90px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.claim-media-tip {
  font-size: 12px;
  color: var(--ink-500);
}

.claim-upload {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.claim-upload-preview {
  display: flex;
  align-items: center;
  gap: 10px;
}

.claim-upload-img {
  width: 104px;
  height: 78px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}

.upload-hint {
  font-size: 12px;
  color: var(--ink-500);
  line-height: 1.6;
}

@media (max-width: 900px) {
  .detail-main {
    grid-template-columns: 1fr;
    gap: 22px;
  }

  .detail-panel {
    padding: 20px;
  }
}

@media (max-width: 540px) {
  .meta-grid {
    grid-template-columns: 1fr;
  }

  .claim-head {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
