<template>
  <div v-if="actions.length" class="handover-actions">
    <el-button v-for="key in actions" :key="key" round size="small"
      :type="options[key][1]" :disabled="busy" @click="run(key)">
      {{ options[key][0] }}
    </el-button>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { claimApi } from '../api'

const props = defineProps({ claim: Object, role: String })
const emit = defineEmits(['changed'])
const busy = ref(false)
const options = {
  confirm: ['确认收到', 'primary', '请确认已实际收到物品。确认后将完成认领并结束其他申请。'],
  deliver: ['标记已交付', 'primary', '请确认已将物品交给申请人。标记后如有问题需申请管理员介入。'],
  release: ['取消交接', 'warning'],
  dispute: ['申请管理员介入', 'danger'],
  invalid: ['标记线索无效', 'warning'],
  resolve: ['核实已交付', 'primary'],
  reopen: ['恢复待认领', 'danger']
}
const actions = computed(() => {
  const state = props.claim.status
  if (props.role === 'admin') return state === 'DISPUTED' ? ['resolve', 'reopen'] : []
  const owner = props.role === 'owner'
  if (owner && state === 'ACCEPTED') return ['invalid']
  if (state === 'HANDOVER') return [owner ? 'deliver' : 'confirm', 'release', 'dispute']
  if (state === 'DELIVERED') return owner ? ['dispute'] : ['confirm', 'dispute']
  return []
})
async function run(key) {
  const [label, , prompt] = options[key]
  busy.value = true
  try {
    let reason
    if (prompt) await ElMessageBox.confirm(prompt, label)
    else {
      const result = await ElMessageBox.prompt('请填写原因，双方均可查看', label, {
        inputValidator: v => (!!v?.trim() && v.length <= 400) || '请填写 1 至 400 字'
      })
      reason = result.value.trim()
    }
    await claimApi.act(props.claim.id, key, reason)
    ElMessage.success('处理成功')
    emit('changed')
  } catch (error) {
    if (error instanceof Error) emit('changed')
  } finally {
    busy.value = false
  }
}
</script>

<style scoped>
.handover-actions { display:flex; gap:8px; flex-wrap:wrap; margin:10px 0; }
.handover-actions .el-button { margin:0; }
</style>
