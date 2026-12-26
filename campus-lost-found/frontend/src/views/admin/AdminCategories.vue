<template>
  <div>
    <div class="toolbar">
      <span class="hint">物品分类会用于发布信息时的选择、首页分类筛选与统计图表。</span>
      <div class="grow"></div>
      <el-button type="primary" round @click="openCreate">
        <el-icon><Plus /></el-icon>
        新增分类
      </el-button>
      <el-button circle :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <el-table v-loading="loading" :data="categories" style="width: 100%" empty-text="暂无分类">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column label="分类名称" min-width="170">
        <template #default="{ row }">
          <span class="cat-emoji">{{ categoryVisual(row.name, row.id).emoji }}</span>
          <strong class="cat-name">{{ row.name }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="分类说明" min-width="280">
        <template #default="{ row }">
          <span class="muted">{{ row.description || '—' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button text type="primary" size="small" @click="openEdit(row)">
            <el-icon><Edit /></el-icon>
            编辑
          </el-button>
          <el-button text type="danger" size="small" @click="handleDelete(row)">
            <el-icon><Delete /></el-icon>
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? '编辑分类' : '新增分类'"
      width="460px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="form.name" maxlength="50" show-word-limit placeholder="例如：电子产品" />
        </el-form-item>
        <el-form-item label="分类说明" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            maxlength="255"
            show-word-limit
            placeholder="简单描述该分类包含哪些物品（选填）"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { categoryApi } from '../../api'
import { categoryVisual } from '../../utils/format'

const emit = defineEmits(['changed'])

const categories = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const saving = ref(false)
const form = reactive({ name: '', description: '' })
const rules = {
  name: [
    { required: true, message: '请输入分类名称', trigger: 'blur' },
    { max: 50, message: '分类名称不能超过 50 个字符', trigger: 'blur' }
  ],
  description: [{ max: 255, message: '分类说明不能超过 255 个字符', trigger: 'blur' }]
}

async function load() {
  loading.value = true
  try {
    const data = await categoryApi.list()
    categories.value = Array.isArray(data) ? data : []
  } catch (e) {
    categories.value = []
  } finally {
    loading.value = false
  }
}

function resetForm() {
  form.name = ''
  form.description = ''
}

function openCreate() {
  editingId.value = null
  resetForm()
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  editingId.value = row.id
  form.name = row.name
  form.description = row.description || ''
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

async function submit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  saving.value = true
  try {
    const payload = { name: form.name.trim(), description: form.description.trim() || null }
    if (editingId.value) {
      await categoryApi.update(editingId.value, payload)
      ElMessage.success('分类已更新')
    } else {
      await categoryApi.create(payload)
      ElMessage.success('分类已创建')
    }
    dialogVisible.value = false
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    saving.value = false
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(
      `确定删除分类“${row.name}”吗？该分类下存在物品信息时无法删除。`,
      '删除分类',
      { type: 'warning', confirmButtonText: '确定删除', cancelButtonText: '取消' }
    )
  } catch (e) {
    return
  }
  try {
    await categoryApi.remove(row.id)
    ElMessage.success('分类已删除')
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  }
}

onMounted(load)
</script>

<style scoped>
.toolbar .hint {
  font-size: 12.5px;
  color: var(--ink-600);
}

.cat-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 30px;
  height: 30px;
  border-radius: 9px;
  background: var(--brand-50);
  margin-right: 8px;
  font-size: 16px;
  vertical-align: middle;
}

.cat-name {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
  vertical-align: middle;
}

.muted {
  color: var(--ink-600);
  font-size: 12.5px;
}
</style>
