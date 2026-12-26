<template>
  <div>
    <div class="toolbar">
      <el-select v-model="filters.type" placeholder="信息类型" clearable style="width: 124px" @change="handleSearch">
        <el-option label="失物" value="LOST" />
        <el-option label="拾物" value="FOUND" />
      </el-select>
      <el-select v-model="filters.status" placeholder="物品状态" clearable style="width: 132px" @change="handleSearch">
        <el-option label="待认领 / 寻找中" value="OPEN" />
        <el-option label="待交接" value="HANDOVER" />
          <el-option label="已认领 / 已找回" value="CLAIMED" />
        <el-option label="已关闭" value="CLOSED" />
      </el-select>
      <el-input
        v-model="filters.keyword"
        placeholder="搜索标题 / 描述 / 地点"
        clearable
        style="width: 220px"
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

    <el-table v-loading="loading" :data="items" style="width: 100%" empty-text="暂无物品信息">
      <el-table-column label="物品信息" min-width="240">
        <template #default="{ row }">
          <div class="item-cell">
            <div class="mini-thumb">
              <img v-if="row.imageUrl" :src="resolveImageUrl(row.imageUrl)" :alt="row.title" />
              <span v-else :style="{ background: categoryVisual(row.categoryName, row.categoryId).background }">
                {{ categoryVisual(row.categoryName, row.categoryId).emoji }}
              </span>
            </div>
            <div class="item-text">
              <router-link :to="`/items/${row.id}`" class="item-link" target="_blank">{{ row.title }}</router-link>
              <small>{{ row.categoryName }} · {{ row.location }}</small>
            </div>
          </div>
        </template>
      </el-table-column>
      <el-table-column label="类型" width="78" align="center">
        <template #default="{ row }">
          <span class="pill" :class="row.type === 'LOST' ? 'pill-lost' : 'pill-found'">
            {{ itemTypeMeta[row.type]?.label || row.type }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="状态" width="92" align="center">
        <template #default="{ row }">
          <span class="pill" :class="`pill-${row.status.toLowerCase()}`">
            {{ itemStatusLabel(row.status, row.type) }}
          </span>
        </template>
      </el-table-column>
      <el-table-column label="发布人" width="125">
        <template #default="{ row }">
          <strong class="owner">{{ row.ownerName }}</strong>
          <div class="cell-sub muted">@{{ row.ownerUsername }}</div>
        </template>
      </el-table-column>
      <el-table-column label="丢失 / 拾取时间" width="145">
        <template #default="{ row }">{{ formatDateTime(row.eventTime) }}</template>
      </el-table-column>
      <el-table-column label="浏览" width="68" align="center">
        <template #default="{ row }">{{ row.viewCount }}</template>
      </el-table-column>
      <el-table-column label="操作" width="245" fixed="right">
        <template #default="{ row }">
          <div class="row-actions">
            <el-button text type="primary" size="small" @click="router.push(`/items/${row.id}`)">
              查看
            </el-button>
            <el-button v-if="['OPEN','CLOSED'].includes(row.status)" text type="primary" size="small" @click="router.push(`/items/${row.id}/edit`)">
              编辑
            </el-button>
            <el-dropdown v-if="['OPEN','CLOSED'].includes(row.status)" trigger="click" @command="(status) => changeStatus(row, status)">
              <el-button text type="primary" size="small">
                改状态
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="OPEN" :disabled="row.status === 'OPEN'">
                    {{ row.type === 'LOST' ? '设为寻找中' : '设为待认领' }}
                  </el-dropdown-item>
                  <el-dropdown-item command="CLOSED" :disabled="row.status === 'CLOSED'">设为已关闭</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button v-if="['OPEN','CLOSED'].includes(row.status)" text type="danger" size="small" @click="handleDelete(row)">
              删除
            </el-button>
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
import { onMounted, reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { itemApi } from '../../api'
import {
  categoryVisual,
  formatDateTime,
  itemStatusLabel,
  itemTypeMeta,
  resolveImageUrl
} from '../../utils/format'

const emit = defineEmits(['changed'])
const router = useRouter()

const filters = reactive({ type: '', status: '', keyword: '' })
const page = ref(1)
const size = 8
const items = ref([])
const total = ref(0)
const loading = ref(false)

async function load() {
  loading.value = true
  try {
    const params = {
      page: page.value,
      size,
      type: filters.type || undefined,
      status: filters.status || undefined,
      keyword: filters.keyword.trim() || undefined
    }
    const data = await itemApi.list(params)
    items.value = data.content || []
    total.value = data.total || 0
  } catch (e) {
    items.value = []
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
  filters.type = ''
  filters.status = ''
  filters.keyword = ''
  page.value = 1
  load()
}

function handlePageChange(currentPage) {
  page.value = currentPage
  load()
}

async function changeStatus(row, status) {
  try {
    if (status === 'CLOSED') {
      await ElMessageBox.confirm('关闭后未完成的申请和线索将结束，重新开启不会恢复。', '确认关闭')
    }
    await itemApi.updateStatus(row.id, status)
    ElMessage.success('物品状态已更新')
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除“${row.title}”吗？仅可删除没有申请记录的未完成信息。`,
      '删除确认',
      { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    await itemApi.remove(row.id)
    ElMessage.success('信息已删除')
    if (items.value.length === 1 && page.value > 1) page.value -= 1
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

onMounted(load)
</script>

<style scoped>
.item-cell {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.mini-thumb {
  width: 48px;
  height: 44px;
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
  font-size: 20px;
}

.item-text {
  min-width: 0;
}

.item-link {
  display: block;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 240px;
}

.item-link:hover {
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
  max-width: 240px;
}

.owner {
  font-size: 13px;
  font-weight: 600;
  color: var(--ink-900);
}

.cell-sub {
  font-size: 11.5px;
  margin-top: 2px;
}

.muted {
  color: var(--ink-500);
}

.row-actions {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 0 2px;
}

.row-actions .el-button {
  margin-left: 0;
  padding: 4px 5px;
}
</style>
