<template>
  <div>
    <div class="toolbar">
      <el-select v-model="filters.status" placeholder="申请状态" clearable style="width: 140px" @change="handleSearch">
        <el-option v-for="(meta,key) in claimStatusMeta" :key="key" :label="meta.label" :value="key" />
      </el-select>
      <el-input
        v-model="filters.keyword"
        placeholder="搜索物品标题 / 申请人"
        clearable
        style="width: 230px"
        @keyup.enter="handleSearch"
      >
        <template #prefix><el-icon><Search /></el-icon></template>
      </el-input>
      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="resetFilters">重置</el-button>
      <div class="grow"></div>
      <el-button circle :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <el-table v-loading="loading" :data="claims" style="width: 100%" empty-text="暂无认领申请或捡到线索">
      <el-table-column label="物品信息" min-width="190">
        <template #default="{ row }">
          <div class="item-cell">
            <router-link :to="`/items/${row.itemId}`" class="item-link" target="_blank">
              {{ row.itemTitle }}
            </router-link>
            <div class="cell-sub">
              <span class="pill" :class="row.itemType === 'LOST' ? 'pill-lost' : 'pill-found'">
                {{ itemTypeMeta[row.itemType]?.label || row.itemType }}
              </span>
              <span class="pill" :class="`pill-${row.itemStatus?.toLowerCase()}`">
                {{ itemStatusLabel(row.itemStatus, row.itemType) }}
              </span>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="申请人" min-width="125">
        <template #default="{ row }">
          <strong class="applicant">{{ row.applicantName }}</strong>
          <div class="apply-kind">{{ applicationKindLabel(row.itemType) }}</div>
          <div class="cell-sub muted">@{{ row.applicantUsername }}</div>
        </template>
      </el-table-column>
      <el-table-column label="申请说明" min-width="250" show-overflow-tooltip>
        <template #default="{ row }">
          <div class="desc-cell">
            <el-image
              v-if="row.imageUrl"
              :src="resolveImageUrl(row.imageUrl)"
              :preview-src-list="[resolveImageUrl(row.imageUrl)]"
              fit="cover"
              class="evidence-thumb"
              preview-teleported
            />
            <strong v-if="row.status === 'DISPUTED'">{{ row.reviewRemark }}</strong><span class="desc-text">{{ row.description }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="联系方式" min-width="135" show-overflow-tooltip>
        <template #default="{ row }">{{ row.contact }}</template>
      </el-table-column>
      <el-table-column label="提交时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
      </el-table-column>
      <el-table-column label="状态" width="94" align="center">
        <template #default="{ row }">
          <span
            class="pill"
            :class="`pill-${row.status.toLowerCase()}`"
            :title="row.reviewRemark ? `${row.reviewRemark}${row.reviewerName ? '（' + row.reviewerName + '）' : ''}` : ''"
          >
            {{ claimStatusMeta[row.status]?.label || row.status }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <div class="row-actions">
            <ClaimActions :claim="row" role="admin" @changed="afterResolution" />
            <el-button text type="primary" size="small" @click="viewItem(row)">查看物品</el-button>
          </div>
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
import ClaimActions from '../../components/ClaimActions.vue'
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { claimApi } from '../../api'
import {
  applicationKindLabel,
  claimStatusMeta,
  formatDateTime,
  itemStatusLabel,
  itemTypeMeta,
  resolveImageUrl
} from '../../utils/format'

const emit = defineEmits(['changed'])
const router = useRouter()

const filters = reactive({ status: 'DISPUTED', keyword: '' })
const page = ref(1)
const size = 8
const claims = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const data = await claimApi.adminList({
      status: filters.status || undefined,
      keyword: filters.keyword.trim() || undefined,
      page: page.value,
      size
    })
    claims.value = data.content || []
    total.value = data.total || 0
  } catch (e) {
    claims.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function afterResolution() {
  emit('changed')
  load()
}

function handleSearch() {
  page.value = 1
  load()
}

function resetFilters() {
  filters.status = ''
  filters.keyword = ''
  page.value = 1
  load()
}

function handlePageChange(currentPage) {
  page.value = currentPage
  load()
}

function viewItem(row) {
  router.push(`/items/${row.itemId}`)
}

onMounted(load)
</script>

<style scoped>
.item-cell {
  min-width: 0;
  display: flex;
  flex-direction: column;
  gap: 5px;
}

.item-link {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
  line-height: 1.5;
}

.item-link:hover {
  color: var(--brand-700);
}

.cell-sub {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 5px;
  font-size: 11.5px;
}

.muted {
  color: var(--ink-500);
}

.applicant {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink-900);
}

.apply-kind {
  display: inline-block;
  margin-top: 2px;
  padding: 1px 8px;
  border-radius: 999px;
  background: var(--brand-50);
  border: 1px solid var(--brand-200);
  color: var(--brand-700);
  font-size: 11px;
  font-weight: 600;
  white-space: nowrap;
}

.desc-cell {
  display: flex;
  align-items: center;
  gap: 8px;
  min-width: 0;
}

.evidence-thumb {
  width: 46px;
  height: 36px;
  border-radius: 7px;
  border: 1px solid var(--line);
  flex-shrink: 0;
  cursor: pointer;
}

.desc-text {
  font-size: 12.5px;
  color: var(--ink-700);
  overflow: hidden;
  text-overflow: ellipsis;
}

.review-text {
  font-size: 12.5px;
  color: var(--ink-700);
}

.row-actions {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
  align-items: center;
}

.row-actions .el-button {
  margin-left: 0;
}

.review-summary {
  margin-bottom: 16px;
  padding: 14px 16px;
  border-radius: 14px;
  background: #f7fbf8;
  border: 1px solid var(--line);
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.summary-row {
  display: flex;
  gap: 10px;
  font-size: 13px;
  line-height: 1.65;
}

.summary-row > span {
  width: 64px;
  flex-shrink: 0;
  color: var(--ink-500);
}

.summary-row strong {
  color: var(--ink-900);
  font-weight: 600;
}

.summary-row p {
  color: var(--ink-700);
  white-space: pre-wrap;
}

.summary-photo {
  width: 116px;
  height: 86px;
  border-radius: 10px;
  border: 1px solid var(--line);
  cursor: pointer;
  flex-shrink: 0;
}
</style>
