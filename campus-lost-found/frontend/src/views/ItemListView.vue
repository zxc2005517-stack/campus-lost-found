<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">LOST &amp; FOUND HALL</span>
          <h1>失物招领大厅</h1>
          <p class="page-desc">
            按类型、分类、地点、时间快速筛选校园里的失物与拾物信息，找到你的物品或联系失主。
          </p>
        </div>
        <el-button type="primary" size="large" round @click="router.push('/publish')">
          <el-icon><Plus /></el-icon>
          发布信息
        </el-button>
      </div>

      <div class="panel filter-panel">
        <div class="type-row">
          <el-radio-group v-model="filters.type" @change="handleSearch">
            <el-radio-button value="">全部</el-radio-button>
            <el-radio-button value="LOST">失物</el-radio-button>
            <el-radio-button value="FOUND">拾物</el-radio-button>
          </el-radio-group>
          <div class="result-hint">
            共找到 <strong>{{ total }}</strong> 条信息
          </div>
        </div>

        <div class="filter-row">
          <el-input
            v-model="filters.keyword"
            placeholder="物品名称 / 描述关键词"
            clearable
            style="width: 200px"
            @keyup.enter="handleSearch"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>
          <el-select v-model="filters.categoryId" placeholder="物品分类" clearable style="width: 146px">
            <el-option v-for="category in categories" :key="category.id" :label="category.name" :value="category.id" />
          </el-select>
          <el-input
            v-model="filters.location"
            placeholder="地点（如：图书馆）"
            clearable
            style="width: 184px"
            @keyup.enter="handleSearch"
          >
            <template #prefix><el-icon><Location /></el-icon></template>
          </el-input>
          <el-date-picker
            v-model="dateRange"
            type="daterange"
            value-format="YYYY-MM-DD"
            range-separator="至"
            start-placeholder="开始日期"
            end-placeholder="结束日期"
            style="width: 250px"
          />
          <el-select v-model="filters.status" placeholder="物品状态" clearable style="width: 126px">
            <el-option label="待认领 / 寻找中" value="OPEN" />
            <el-option label="待交接" value="HANDOVER" />
          <el-option label="已认领 / 已找回" value="CLAIMED" />
            <el-option label="已关闭" value="CLOSED" />
          </el-select>
          <el-select v-model="filters.sort" style="width: 142px">
            <el-option label="最新发布" value="latest" />
            <el-option label="丢失/拾取时间" value="eventTime" />
            <el-option label="浏览量最高" value="views" />
            <el-option label="最早发布" value="oldest" />
          </el-select>
          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>
          <el-button @click="resetFilters">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </div>
      </div>

      <div v-loading="loading" class="list-wrap">
        <div v-if="items.length" class="grid-cards">
          <ItemCard v-for="item in items" :key="item.id" :item="item" />
        </div>
        <div v-else class="panel empty-panel">
          <el-empty description="没有找到符合条件的物品信息">
            <el-button type="primary" round @click="resetFilters">清除筛选条件</el-button>
          </el-empty>
        </div>
      </div>

      <div v-if="total > size" class="pagination-wrap">
        <el-pagination
          background
          layout="prev, pager, next, jumper"
          :total="total"
          :page-size="size"
          :current-page="page"
          @current-change="handlePageChange"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import ItemCard from '../components/ItemCard.vue'
import { categoryApi, itemApi } from '../api'

const route = useRoute()
const router = useRouter()

const filters = reactive({
  type: '',
  categoryId: '',
  status: '',
  keyword: '',
  location: '',
  sort: 'latest'
})
const dateRange = ref(null)
const page = ref(1)
const size = 9
const total = ref(0)
const items = ref([])
const categories = ref([])
const loading = ref(false)

function applyRouteQuery(query) {
  filters.type = query.type || ''
  filters.categoryId = query.categoryId ? Number(query.categoryId) : ''
  filters.status = query.status || ''
  filters.keyword = query.keyword || ''
  filters.location = query.location || ''
  filters.sort = query.sort || 'latest'
  dateRange.value =
    query.startDate && query.endDate ? [String(query.startDate), String(query.endDate)] : null
  page.value = query.page ? Math.max(Number(query.page) || 1, 1) : 1
}

function buildQuery() {
  const query = {}
  if (filters.type) query.type = filters.type
  if (filters.categoryId) query.categoryId = String(filters.categoryId)
  if (filters.status) query.status = filters.status
  if (filters.keyword.trim()) query.keyword = filters.keyword.trim()
  if (filters.location.trim()) query.location = filters.location.trim()
  if (filters.sort && filters.sort !== 'latest') query.sort = filters.sort
  if (Array.isArray(dateRange.value) && dateRange.value.length === 2) {
    query.startDate = dateRange.value[0]
    query.endDate = dateRange.value[1]
  }
  if (page.value > 1) query.page = String(page.value)
  return query
}

async function fetchItems() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size,
      sort: filters.sort,
      type: filters.type || undefined,
      categoryId: filters.categoryId || undefined,
      status: filters.status || undefined,
      keyword: filters.keyword.trim() || undefined,
      location: filters.location.trim() || undefined,
      startDate: dateRange.value?.[0] || undefined,
      endDate: dateRange.value?.[1] || undefined
    }
    Object.keys(params).forEach((key) => {
      if (params[key] === undefined || params[key] === '') delete params[key]
    })
    const data = await itemApi.list(params)
    items.value = data.content
    total.value = data.total
  } catch (e) {
    items.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  page.value = 1
  router.push({ path: '/items', query: buildQuery() })
}

function resetFilters() {
  router.push({ path: '/items' })
}

function handlePageChange(currentPage) {
  page.value = currentPage
  router.push({ path: '/items', query: buildQuery() })
}

async function loadCategories() {
  try {
    categories.value = await categoryApi.list()
  } catch (e) {
    categories.value = []
  }
}

watch(
  () => route.query,
  (query) => {
    applyRouteQuery(query)
    fetchItems()
  },
  { immediate: true }
)

onMounted(loadCategories)
</script>

<style scoped>
.type-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding-bottom: 16px;
  margin-bottom: 16px;
  border-bottom: 1px dashed var(--line);
}

.result-hint {
  font-size: 13px;
  color: var(--ink-600);
}

.result-hint strong {
  color: var(--brand-700);
  font-size: 15px;
}

.list-wrap {
  min-height: 240px;
}

.empty-panel {
  padding: 28px;
}

@media (max-width: 640px) {
  .type-row {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
