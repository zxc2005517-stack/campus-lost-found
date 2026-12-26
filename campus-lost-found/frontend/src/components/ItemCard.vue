<template>
  <router-link :to="`/items/${item.id}`" class="item-card">
    <div class="thumb">
      <img v-if="item.imageUrl" :src="resolveImageUrl(item.imageUrl)" :alt="item.title" loading="lazy" />
      <div v-else class="placeholder" :style="{ background: visual.background }">
        <span class="emoji">{{ visual.emoji }}</span>
        <span class="placeholder-category">{{ item.categoryName || '物品' }}</span>
      </div>
      <span class="pill type-pill" :class="item.type === 'LOST' ? 'pill-lost' : 'pill-found'">
        {{ typeMeta.label }}
      </span>
      <span class="pill status-pill" :class="`pill-${item.status.toLowerCase()}`">
        {{ statusMeta.label }}
      </span>
    </div>

    <div class="body">
      <h3 class="title clamp-2">{{ item.title }}</h3>
      <p class="desc clamp-2">{{ item.description }}</p>

      <div class="meta-row">
        <span class="meta">
          <el-icon><Location /></el-icon>
          <span class="ellipsis">{{ item.location }}</span>
        </span>
        <span class="meta">
          <el-icon><Clock /></el-icon>
          {{ fromNow(item.eventTime) }}
        </span>
      </div>

      <div class="footer-row">
        <span class="category">{{ item.categoryName || '未分类' }}</span>
        <span class="views">
          <el-icon><View /></el-icon>
          {{ item.viewCount }}
        </span>
      </div>
    </div>
  </router-link>
</template>

<script setup>
import { computed } from 'vue'
import {
  categoryVisual,
  fromNow,
  itemStatusLabel,
  itemStatusMeta,
  itemTypeMeta,
  resolveImageUrl
} from '../utils/format'

const props = defineProps({
  item: {
    type: Object,
    required: true
  }
})

const visual = computed(() => categoryVisual(props.item.categoryName, props.item.categoryId))
const typeMeta = computed(() => itemTypeMeta[props.item.type] || { label: props.item.type })
const statusMeta = computed(() => ({
  ...(itemStatusMeta[props.item.status] || {}),
  label: itemStatusLabel(props.item.status, props.item.type)
}))
</script>

<style scoped>
.item-card {
  display: flex;
  flex-direction: column;
  background: #ffffff;
  border: 1px solid var(--line);
  border-radius: 20px;
  overflow: hidden;
  box-shadow: 0 8px 24px rgba(21, 61, 43, 0.045);
  transition: transform 0.22s ease, box-shadow 0.22s ease, border-color 0.22s ease;
}

.item-card:hover {
  transform: translateY(-4px);
  border-color: var(--brand-200);
  box-shadow: var(--shadow-hover);
}

.thumb {
  position: relative;
  aspect-ratio: 16 / 9.5;
  overflow: hidden;
  background: var(--brand-50);
}

.thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.35s ease;
}

.item-card:hover .thumb img {
  transform: scale(1.04);
}

.placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  position: relative;
}

.placeholder::after {
  content: '';
  position: absolute;
  inset: 0;
  background-image: radial-gradient(rgba(255, 255, 255, 0.55) 1px, transparent 1px);
  background-size: 16px 16px;
  opacity: 0.55;
}

.emoji {
  position: relative;
  z-index: 1;
  font-size: 48px;
  filter: drop-shadow(0 8px 12px rgba(20, 60, 43, 0.16));
}

.placeholder-category {
  position: relative;
  z-index: 1;
  font-size: 12px;
  letter-spacing: 0.08em;
  color: rgba(20, 53, 40, 0.62);
  font-weight: 600;
}

.type-pill,
.status-pill {
  position: absolute;
  top: 12px;
  z-index: 2;
  backdrop-filter: blur(6px);
}

.type-pill {
  left: 12px;
}

.status-pill {
  right: 12px;
}

.body {
  display: flex;
  flex-direction: column;
  gap: 9px;
  padding: 16px 17px 15px;
  flex: 1;
}

.title {
  font-size: 16px;
  font-weight: 700;
  line-height: 1.45;
  color: var(--ink-900);
  min-height: 46px;
}

.desc {
  font-size: 13px;
  line-height: 1.65;
  color: var(--ink-600);
  min-height: 42px;
}

.meta-row {
  display: flex;
  align-items: center;
  gap: 14px;
  font-size: 12.5px;
  color: var(--ink-600);
  margin-top: 2px;
}

.meta {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  min-width: 0;
}

.meta .el-icon {
  font-size: 14px;
  color: var(--brand-500);
  flex-shrink: 0;
}

.ellipsis {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  max-width: 120px;
}

.footer-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 11px;
  border-top: 1px dashed var(--line);
  font-size: 12px;
  color: var(--ink-500);
}

.category {
  padding: 2px 9px;
  border-radius: 999px;
  background: var(--brand-50);
  color: var(--brand-700);
  font-weight: 500;
}

.views {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}
</style>
