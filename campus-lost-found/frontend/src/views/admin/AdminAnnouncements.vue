<template>
  <div>
    <div class="toolbar">
      <span class="hint">启用状态的公告会展示在首页“校园公告”中。</span>
      <div class="grow"></div>
      <el-button type="primary" round @click="openCreate">
        <el-icon><Plus /></el-icon>
        发布公告
      </el-button>
      <el-button circle :loading="loading" @click="load">
        <el-icon><Refresh /></el-icon>
      </el-button>
    </div>

    <el-table v-loading="loading" :data="announcements" style="width: 100%" empty-text="暂无公告">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="标题" min-width="170">
        <template #default="{ row }">
          <strong class="a-title">{{ row.title }}</strong>
        </template>
      </el-table-column>
      <el-table-column label="内容" min-width="300" show-overflow-tooltip>
        <template #default="{ row }">
          <span class="muted">{{ row.content }}</span>
        </template>
      </el-table-column>
      <el-table-column label="首页展示" width="100" align="center">
        <template #default="{ row }">
          <el-switch
            :model-value="row.active"
            :loading="togglingId === row.id"
            @change="toggleActive(row)"
          />
        </template>
      </el-table-column>
      <el-table-column label="创建时间" width="150">
        <template #default="{ row }">{{ formatDateTime(row.createdAt) }}</template>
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
      :title="editingId ? '编辑公告' : '发布公告'"
      width="560px"
      :close-on-click-modal="false"
    >
      <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
        <el-form-item label="公告标题" prop="title">
          <el-input v-model="form.title" maxlength="120" show-word-limit placeholder="请输入公告标题" />
        </el-form-item>
        <el-form-item label="公告内容" prop="content">
          <el-input
            v-model="form.content"
            type="textarea"
            :rows="5"
            maxlength="2000"
            show-word-limit
            placeholder="请输入公告内容，例如失物招领处开放时间、认领须知等"
          />
        </el-form-item>
        <el-form-item label="是否在首页展示">
          <el-switch v-model="form.active" active-text="展示" inactive-text="隐藏" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">
          {{ editingId ? '保存修改' : '发布公告' }}
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { announcementApi } from '../../api'
import { formatDateTime } from '../../utils/format'

const emit = defineEmits(['changed'])

const announcements = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const editingId = ref(null)
const formRef = ref(null)
const saving = ref(false)
const togglingId = ref(null)

const form = reactive({ title: '', content: '', active: true })
const rules = {
  title: [
    { required: true, message: '请输入公告标题', trigger: 'blur' },
    { max: 120, message: '公告标题不能超过 120 个字符', trigger: 'blur' }
  ],
  content: [
    { required: true, message: '请输入公告内容', trigger: 'blur' },
    { max: 2000, message: '公告内容不能超过 2000 个字符', trigger: 'blur' }
  ]
}

async function load() {
  loading.value = true
  try {
    const data = await announcementApi.all()
    announcements.value = Array.isArray(data) ? data : []
  } catch (e) {
    announcements.value = []
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingId.value = null
  form.title = ''
  form.content = ''
  form.active = true
  dialogVisible.value = true
  nextTick(() => formRef.value?.clearValidate())
}

function openEdit(row) {
  editingId.value = row.id
  form.title = row.title
  form.content = row.content
  form.active = row.active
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
    const payload = { title: form.title.trim(), content: form.content.trim(), active: form.active }
    if (editingId.value) {
      await announcementApi.update(editingId.value, payload)
      ElMessage.success('公告已更新')
    } else {
      await announcementApi.create(payload)
      ElMessage.success('公告已发布')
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

async function toggleActive(row) {
  togglingId.value = row.id
  try {
    await announcementApi.update(row.id, {
      title: row.title,
      content: row.content,
      active: !row.active
    })
    ElMessage.success(!row.active ? '公告已设为首页展示' : '公告已从首页隐藏')
    await load()
    emit('changed')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    togglingId.value = null
  }
}

async function handleDelete(row) {
  try {
    await ElMessageBox.confirm(`确定删除公告“${row.title}”吗？`, '删除公告', {
      type: 'warning',
      confirmButtonText: '确定删除',
      cancelButtonText: '取消'
    })
  } catch (e) {
    return
  }
  try {
    await announcementApi.remove(row.id)
    ElMessage.success('公告已删除')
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

.a-title {
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
}

.muted {
  font-size: 12.5px;
  color: var(--ink-600);
}
</style>
