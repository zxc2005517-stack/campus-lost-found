<template>
  <div class="page">
    <div class="container">
      <div class="page-header">
        <div>
          <span class="eyebrow">{{ isEdit ? 'EDIT INFORMATION' : 'PUBLISH INFORMATION' }}</span>
          <h1>{{ isEdit ? '编辑物品信息' : '发布失物 / 拾物信息' }}</h1>
          <p class="page-desc">
            {{
              isEdit
                ? '完善物品信息，让失主或拾主更快联系到你。'
                : '信息越详细，越容易被人找到。发布后可在“我的发布”中管理。'
            }}
          </p>
        </div>
      </div>

      <div class="form-layout">
        <div v-loading="loading" class="panel form-panel">
          <el-form ref="formRef" :model="form" :rules="rules" label-position="top">
            <el-form-item label="信息类型" prop="type">
              <div class="type-cards">
                <button
                  type="button"
                  class="type-card"
                  :class="{ active: form.type === 'LOST' }"
                  @click="form.type = 'LOST'"
                >
                  <span class="type-emoji">🔍</span>
                  <div>
                    <strong>失物</strong>
                    <small>我丢了东西，发布信息寻找</small>
                  </div>
                </button>
                <button
                  type="button"
                  class="type-card"
                  :class="{ active: form.type === 'FOUND' }"
                  @click="form.type = 'FOUND'"
                >
                  <span class="type-emoji">🤝</span>
                  <div>
                    <strong>拾物</strong>
                    <small>我捡到东西，发布信息招领</small>
                  </div>
                </button>
              </div>
            </el-form-item>

            <div class="form-grid">
              <el-form-item label="标题" prop="title" class="span-2">
                <el-input
                  v-model="form.title"
                  maxlength="100"
                  show-word-limit
                  :placeholder="form.type === 'LOST' ? '例如：丢失黑色双肩包（内有笔记本电脑）' : '例如：拾到一张校园卡'"
                />
              </el-form-item>

              <el-form-item label="物品分类" prop="categoryId">
                <el-select v-model="form.categoryId" placeholder="请选择物品分类" style="width: 100%">
                  <el-option
                    v-for="category in categories"
                    :key="category.id"
                    :label="category.name"
                    :value="category.id"
                  />
                </el-select>
              </el-form-item>

              <el-form-item :label="form.type === 'LOST' ? '丢失时间' : '拾取时间'" prop="eventTime">
                <el-date-picker
                  v-model="form.eventTime"
                  type="datetime"
                  value-format="YYYY-MM-DDTHH:mm:ss"
                  :disabled-date="date => date.getTime() > Date.now()"
                  placeholder="请选择时间"
                  style="width: 100%"
                />
              </el-form-item>

              <el-form-item :label="form.type === 'LOST' ? '丢失地点' : '拾取地点'" prop="location">
                <el-input
                  v-model="form.location"
                  maxlength="150"
                  placeholder="例如：图书馆三楼自习区 / 第二食堂门口"
                />
              </el-form-item>

              <el-form-item label="联系方式" prop="contact">
                <el-input
                  v-model="form.contact"
                  maxlength="100"
                  placeholder="手机号 / 微信号 / QQ 号"
                />
              </el-form-item>

              <el-form-item v-if="form.type === 'FOUND'" label="私密核验信息（仅发布者和管理员可见）" class="span-2">
                <el-input v-model="form.verification" maxlength="500" type="textarea" placeholder="例如刻字、内部物品等，请勿在公开描述或照片中透露这些细节" />
              </el-form-item>
              <el-form-item label="公开描述" prop="description" class="span-2">
                <el-input
                  v-model="form.description"
                  type="textarea"
                  :rows="5"
                  maxlength="2000"
                  show-word-limit
                  placeholder="请详细描述物品的颜色、品牌、特征、数量，以及丢失或拾取的具体经过。贵重物品可补充说明是否已交至保卫处。"
                />
              </el-form-item>

              <el-form-item label="物品图片（选填）" class="span-2">
                <div class="upload-area">
                  <div v-if="form.imageUrl" class="preview">
                    <img :src="form.imageUrl" alt="物品图片预览" />
                    <div class="preview-actions">
                      <el-upload
                        :show-file-list="false"
                        :http-request="handleUpload"
                        accept="image/*"
                      >
                        <el-button size="small" round :loading="uploading">更换图片</el-button>
                      </el-upload>
                      <el-button size="small" round type="danger" plain @click="form.imageUrl = ''">
                        移除图片
                      </el-button>
                    </div>
                  </div>
                  <el-upload
                    v-else
                    class="uploader"
                    drag
                    :show-file-list="false"
                    :http-request="handleUpload"
                    accept="image/*"
                  >
                    <el-icon class="el-icon--upload"><UploadFilled /></el-icon>
                    <div class="el-upload__text">
                      将图片拖到此处，或 <em>点击上传</em>
                    </div>
                    <template #tip>
                      <div class="el-upload__tip">
                        支持 jpg / jpeg / png / gif / webp 格式，图片大小不超过 5MB
                      </div>
                    </template>
                  </el-upload>
                  <div v-if="uploading" class="uploading">图片上传中，请稍候...</div>
                </div>
              </el-form-item>
            </div>
          </el-form>

          <div class="form-actions">
            <el-button size="large" round @click="router.back()">取消</el-button>
            <el-button type="primary" size="large" round :loading="submitting" @click="handleSubmit">
              <el-icon><Finished /></el-icon>
              {{ isEdit ? '保存修改' : '立即发布' }}
            </el-button>
          </div>
        </div>

        <aside class="side-tips">
          <div class="panel tip-panel">
            <h3>发布小贴士</h3>
            <ul class="tip-list">
              <li>
                <span class="tip-index">1</span>
                <p><strong>标题写清特征</strong>如“黑色双肩包”“卡面姓名张同学”，方便检索。</p>
              </li>
              <li>
                <span class="tip-index">2</span>
                <p><strong>描述尽量详细</strong>颜色、品牌、划痕、挂件等细节能帮助确认归属。</p>
              </li>
              <li>
                <span class="tip-index">3</span>
                <p><strong>保留关键特征</strong>认领或归还时可通过未公开的细节核实身份，避免冒领或错领。</p>
              </li>
              <li>
                <span class="tip-index">4</span>
                <p><strong>贵重物品及时上交</strong>证件、电脑等建议同时交至保卫处或失物招领处。</p>
              </li>
            </ul>
          </div>

          <div class="panel preview-tip">
            <div class="mini-preview">
              <span class="mini-emoji" :style="{ background: visual.background }">{{ visual.emoji }}</span>
              <div>
                <strong>{{ form.title || '物品标题预览' }}</strong>
                <small>{{ form.type === 'LOST' ? '失物 · 寻找中' : '拾物 · 待认领' }}</small>
              </div>
            </div>
            <p>发布后信息会展示在失物招领大厅和首页最新待认领 / 寻找中。</p>
          </div>
        </aside>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import dayjs from 'dayjs'
import { ElMessage } from 'element-plus'
import { categoryApi, itemApi, uploadApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { categoryVisual } from '../utils/format'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const formRef = ref(null)
const categories = ref([])
const loading = ref(false)
const submitting = ref(false)
const uploading = ref(false)

const isEdit = computed(() => !!route.params.id)

const form = reactive({
  type: 'LOST',
  title: '',
  description: '',
  verification: '',
  categoryId: null,
  location: '',
  eventTime: dayjs().format('YYYY-MM-DDTHH:mm:ss'),
  contact: auth.state.user?.phone || '',
  imageUrl: ''
})

const rules = {
  type: [{ required: true, message: '请选择信息类型', trigger: 'change' }],
  title: [
    { required: true, message: '请输入标题', trigger: 'blur' },
    { min: 2, max: 100, message: '标题长度需为 2-100 个字符', trigger: 'blur' }
  ],
  categoryId: [{ required: true, message: '请选择物品分类', trigger: 'change' }],
  eventTime: [{ required: true, message: '请选择丢失或拾取时间', trigger: 'change' }],
  location: [{ required: true, message: '请输入丢失或拾取地点', trigger: 'blur' }],
  contact: [{ required: true, message: '请输入联系方式', trigger: 'blur' }],
  description: [
    { required: true, message: '请填写物品描述', trigger: 'blur' },
    { min: 5, message: '物品描述至少填写 5 个字', trigger: 'blur' }
  ]
}

const visual = computed(() => {
  const category = categories.value.find((item) => item.id === form.categoryId)
  return categoryVisual(category?.name || '', form.categoryId || 0)
})

async function loadCategories() {
  try {
    categories.value = await categoryApi.list()
  } catch (e) {
    categories.value = []
  }
}

async function loadItem() {
  if (!isEdit.value) return
  loading.value = true
  try {
    const item = await itemApi.detail(route.params.id)
    const canEdit = item.ownerId === auth.state.user?.id || auth.state.user?.role === 'ADMIN'
    if (!canEdit) {
      ElMessage.warning('只能编辑自己发布的信息')
      router.replace(`/items/${route.params.id}`)
      return
    }
    form.type = item.type
    form.title = item.title
    form.description = item.description
    form.categoryId = item.categoryId
    form.location = item.location
    form.eventTime = item.eventTime
    form.verification = item.verification || ''
    form.contact = item.contact
    form.imageUrl = item.imageUrl || ''
  } catch (e) {
    router.replace('/items')
  } finally {
    loading.value = false
  }
}

async function handleUpload(options) {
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
    const url = await uploadApi.upload(file)
    form.imageUrl = url
    ElMessage.success('图片上传成功')
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    uploading.value = false
  }
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch (e) {
    return
  }
  submitting.value = true
  try {
    const payload = {
      type: form.type,
      title: form.title.trim(),
      description: form.description.trim(),
      categoryId: form.categoryId,
      location: form.location.trim(),
      eventTime: form.eventTime,
      verification: form.verification.trim(),
      contact: form.contact.trim(),
      imageUrl: form.imageUrl || null
    }
    const result = isEdit.value
      ? await itemApi.update(route.params.id, payload)
      : await itemApi.create(payload)
    ElMessage.success(isEdit.value ? '信息已更新' : '信息发布成功')
    router.replace(`/items/${result.id}`)
  } catch (e) {
    // 错误提示由拦截器处理
  } finally {
    submitting.value = false
  }
}

onMounted(async () => {
  await loadCategories()
  await loadItem()
})
</script>

<style scoped>
.form-layout {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 296px;
  gap: 20px;
  align-items: start;
}

.form-panel {
  padding: 26px 28px 24px;
}

.form-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 0 18px;
}

.span-2 {
  grid-column: span 2;
}

.type-cards {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
  width: 100%;
}

.type-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 13px 15px;
  text-align: left;
  border-radius: 14px;
  border: 1.5px solid var(--line-strong);
  background: #ffffff;
  cursor: pointer;
  transition: all 0.2s ease;
}

.type-card:hover {
  border-color: var(--brand-300);
  background: #fbfefc;
}

.type-card.active {
  border-color: var(--brand-500);
  background: var(--brand-50);
  box-shadow: 0 0 0 3px rgba(31, 157, 107, 0.1);
}

.type-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 12px;
  background: #f4f8f5;
  font-size: 22px;
  flex-shrink: 0;
}

.type-card.active .type-emoji {
  background: #ffffff;
}

.type-card strong {
  display: block;
  font-size: 14.5px;
  font-weight: 700;
  color: var(--ink-900);
}

.type-card small {
  display: block;
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--ink-600);
}

.upload-area {
  width: 100%;
}

.uploader {
  width: 100%;
}

.uploader :deep(.el-upload-dragger) {
  padding: 26px 10px;
  border-radius: 14px;
  background: #fbfefc;
  border-color: var(--line-strong);
  transition: all 0.2s ease;
}

.uploader :deep(.el-upload-dragger:hover) {
  border-color: var(--brand-500);
}

.uploader :deep(.el-icon--upload) {
  font-size: 38px;
  color: var(--brand-400, #8ad3b3);
  margin-bottom: 6px;
}

.uploading {
  margin-top: 8px;
  font-size: 12.5px;
  color: var(--brand-700);
}

.preview {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  flex-wrap: wrap;
}

.preview img {
  width: 190px;
  height: 130px;
  object-fit: cover;
  border-radius: 14px;
  border: 1px solid var(--line);
  background: #f4f8f5;
}

.preview-actions {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: 8px;
}

.preview-actions .el-button {
  margin-left: 0;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 10px;
  padding-top: 20px;
  border-top: 1px solid var(--line);
}

.side-tips {
  display: flex;
  flex-direction: column;
  gap: 16px;
  position: sticky;
  top: 90px;
}

.tip-panel {
  padding: 20px 20px 16px;
}

.tip-panel h3 {
  font-size: 16px;
  font-weight: 700;
  color: var(--ink-900);
}

.tip-list {
  display: flex;
  flex-direction: column;
  gap: 14px;
  margin-top: 16px;
}

.tip-list li {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.tip-index {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 22px;
  height: 22px;
  border-radius: 8px;
  background: var(--brand-100);
  color: var(--brand-700);
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
  margin-top: 1px;
}

.tip-list p {
  font-size: 12.5px;
  line-height: 1.7;
  color: var(--ink-600);
}

.tip-list strong {
  display: block;
  color: var(--ink-900);
  font-weight: 600;
  font-size: 12.5px;
}

.preview-tip {
  padding: 16px;
  background: linear-gradient(135deg, #f4fbf7, #e8f6ef);
  border-color: var(--brand-200);
}

.mini-preview {
  display: flex;
  align-items: center;
  gap: 10px;
}

.mini-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 12px;
  font-size: 21px;
  flex-shrink: 0;
}

.mini-preview strong {
  display: block;
  font-size: 13px;
  color: var(--ink-900);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 170px;
}

.mini-preview small {
  display: block;
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--ink-600);
}

.preview-tip p {
  margin-top: 10px;
  font-size: 12px;
  line-height: 1.7;
  color: var(--ink-600);
}

@media (max-width: 980px) {
  .form-layout {
    grid-template-columns: 1fr;
  }

  .side-tips {
    position: static;
  }
}

@media (max-width: 640px) {
  .form-panel {
    padding: 18px;
  }

  .form-grid {
    grid-template-columns: 1fr;
  }

  .span-2 {
    grid-column: span 1;
  }

  .type-cards {
    grid-template-columns: 1fr;
  }
}
</style>
