<template>
  <el-popover trigger="click" placement="bottom-end" :width="310" @show="load">
    <template #reference>
      <el-badge :value="unread" :hidden="!unread" :max="99">
        <el-button text round>消息</el-button>
      </el-badge>
    </template>
    <strong>最近消息</strong>
    <el-scrollbar max-height="360px">
      <p v-if="!list.length">暂无消息</p>
      <button v-for="n in list" :key="n.id" class="notice" :class="{ seen: n.seen }" @click="open(n)">
        <small>{{ n.seen ? '已读' : '未读' }} · {{ formatDateTime(n.createdAt) }}</small>
        {{ n.message }}
      </button>
    </el-scrollbar>
  </el-popover>
</template>
<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import http from '../api/http'
import { formatDateTime } from '../utils/format'
const list = ref([])
const unread = computed(() => list.value.filter(n => !n.seen).length)
const router = useRouter()
let timer
async function load() {
  try { list.value = await http.get('/notices', { silent: true }) }
  catch { list.value = [] }
}
async function open(n) {
  await http.patch('/notices/' + n.id)
  n.seen = true
  const path = '/items/' + n.itemId
  if (router.currentRoute.value.path === path) router.go(0)
  else router.push(path)
}
onMounted(() => { load(); timer = setInterval(load, 60000) })
onUnmounted(() => clearInterval(timer))
</script>
<style scoped>
.notice { width:100%; display:block; text-align:left; padding:12px 4px; color:#167458;
  border:0; border-bottom:1px solid #eee; background:white; cursor:pointer; overflow-wrap:anywhere; }
.notice small { display:block; margin-bottom:5px; }
.notice:hover { background:#f2faf6 }
.seen { color:#667085 }
</style>
