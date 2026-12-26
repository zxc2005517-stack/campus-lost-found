import dayjs from 'dayjs'

export function formatDateTime(value) {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY-MM-DD HH:mm') : value
}

export function formatDate(value) {
  if (!value) return '-'
  const d = dayjs(value)
  return d.isValid() ? d.format('YYYY-MM-DD') : value
}

export function fromNow(value) {
  if (!value) return '-'
  const d = dayjs(value)
  if (!d.isValid()) return value
  const diffMinutes = dayjs().diff(d, 'minute')
  if (diffMinutes < 1) return '刚刚'
  if (diffMinutes < 60) return `${diffMinutes} 分钟前`
  const diffHours = dayjs().diff(d, 'hour')
  if (diffHours < 24) return `${diffHours} 小时前`
  const diffDays = dayjs().diff(d, 'day')
  if (diffDays < 7) return `${diffDays} 天前`
  return d.format('YYYY-MM-DD')
}

export const itemTypeMeta = {
  LOST: { label: '失物', en: 'LOST', color: '#e8793a', bg: '#fff3e8' },
  FOUND: { label: '拾物', en: 'FOUND', color: '#1f9d6b', bg: '#e9f8f0' }
}

export const itemStatusMeta = {
  HANDOVER: { label: '待交接', type: 'warning' },
  OPEN: { label: '待认领', type: 'success' },
  CLAIMED: { label: '已认领', type: 'info' },
  CLOSED: { label: '已关闭', type: 'warning' }
}

/**
 * 物品状态文案按类型区分：
 * 失物（LOST）：寻找中 → 已找回；拾物（FOUND）：待认领 → 已认领。
 */
export function itemStatusLabel(status, type) {
  if (status === 'OPEN') return type === 'LOST' ? '寻找中' : '待认领'
  if (status === 'CLAIMED') return type === 'LOST' ? '已找回' : '已认领'
  return itemStatusMeta[status]?.label || status
}

/** 失物信息下提交的是“捡到线索”，拾物信息下提交的是“认领申请” */
export function applicationKindLabel(itemType) {
  return itemType === 'LOST' ? '捡到线索' : '认领申请'
}

export function applicationDescLabel(itemType) {
  return itemType === 'LOST' ? '捡到描述' : '认领说明'
}

export const claimStatusMeta = {
  PENDING: { label: '待审核', type: 'warning' },
  WAITING: { label: '等待中', type: 'info' },
  ACCEPTED: { label: '已采纳', type: 'success' },
  HANDOVER: { label: '待交接', type: 'warning' },
  DELIVERED: { label: '待确认收到', type: 'warning' },
  DISPUTED: { label: '纠纷处理中', type: 'danger' },
  ENDED: { label: '已结束', type: 'info' },
  APPROVED: { label: '已完成' , type: 'success' },
  REJECTED: { label: '已驳回', type: 'danger' },
  CANCELLED: { label: '已取消', type: 'info' }
}

export const systemRoleMeta = {
  ADMIN: { label: '管理员', type: 'danger' },
  USER: { label: '普通用户', type: 'info' }
}

const categoryEmojiMap = {
  证件卡片: '🪪',
  电子产品: '🎧',
  书籍资料: '📚',
  钥匙: '🔑',
  雨伞水杯: '☂️',
  衣物饰品: '🧥',
  运动器材: '🏀',
  其他: '📦'
}

const gradients = [
  'linear-gradient(135deg, #e8f7ef 0%, #c5ead9 100%)',
  'linear-gradient(135deg, #fff3e6 0%, #ffd9b8 100%)',
  'linear-gradient(135deg, #eef2ff 0%, #d6defb 100%)',
  'linear-gradient(135deg, #fdf1f5 0%, #f7d4e0 100%)',
  'linear-gradient(135deg, #fff9db 0%, #f8e6a0 100%)',
  'linear-gradient(135deg, #e6f6fb 0%, #bde4f0 100%)'
]

export function categoryVisual(name, id = 0) {
  const emoji = categoryEmojiMap[name] || '📦'
  const index = Math.abs(Number(id) || name?.length || 0) % gradients.length
  return { emoji, background: gradients[index] }
}

export function resolveImageUrl(url) {
  if (!url) return ''
  if (/^(https?:)?\/\//.test(url) || url.startsWith('data:')) return url
  return url
}
