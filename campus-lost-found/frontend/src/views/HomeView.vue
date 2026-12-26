<template>
  <div class="home">
    <section class="hero-wrap">
      <div class="container">
        <div class="hero">
          <div class="hero-deco hero-deco-1"></div>
          <div class="hero-deco hero-deco-2"></div>
          <div class="hero-content">
            <span class="hero-badge"><span class="pulse"></span>校园失物招领 · 让物品回家</span>
            <h1>丢了别着急，<br /><span>捡到请登记。</span></h1>
            <p class="hero-sub">
              校园里每一次遗失与拾获，都可以在这里被认真对待。发布信息、提交认领或线索、双方核对，让每一件失物都能回家。
            </p>
            <form class="hero-search" @submit.prevent="goSearch">
              <el-input
                v-model="keyword"
                class="hero-input"
                placeholder="搜索物品名称、地点或描述，例如：校园卡、图书馆"
                clearable
                aria-label="搜索失物拾物信息"
              >
                <template #prefix>
                  <el-icon><Search /></el-icon>
                </template>
              </el-input>
              <el-button type="primary" class="hero-search-btn" native-type="submit">
                <el-icon><Search /></el-icon>
                查找
              </el-button>
            </form>
            <div class="hero-quick">
              <span class="quick-label">热门分类</span>
              <button
                v-for="category in categories.slice(0, 6)"
                :key="category.id"
                type="button"
                class="hero-chip"
                @click="goCategory(category.id)"
              >
                {{ categoryVisual(category.name, category.id).emoji }} {{ category.name }}
              </button>
            </div>
          </div>

          <div class="hero-art" aria-hidden="true">
            <div class="art-card art-card-1">
              <span class="art-emoji">🪪</span>
              <div>
                <strong>校园卡</strong>
                <small>第一食堂 · 待认领</small>
              </div>
            </div>
            <div class="art-card art-card-2">
              <span class="art-emoji">🎧</span>
              <div>
                <strong>蓝牙耳机</strong>
                <small>图书馆 · 寻找中</small>
              </div>
            </div>
            <div class="art-card art-card-3">
              <span class="art-emoji">🔑</span>
              <div>
                <strong>宿舍钥匙</strong>
                <small>已认领 · 物归原主</small>
              </div>
            </div>
            <div class="art-badge">✨ 已帮助 {{ stats?.claimedCount ?? 0 }} 件物品回家</div>
          </div>
        </div>
      </div>
    </section>

    <section class="container stats-section">
      <div class="stats-grid">
        <div class="stat-card">
          <span class="stat-icon green"><el-icon><Collection /></el-icon></span>
          <div class="stat-info">
            <strong>{{ stats?.totalItems ?? '—' }}</strong>
            <span>累计发布信息</span>
            <small>失物 {{ stats?.lostCount ?? 0 }} 条 · 拾物 {{ stats?.foundCount ?? 0 }} 条</small>
          </div>
        </div>
        <div class="stat-card">
          <span class="stat-icon amber"><el-icon><Clock /></el-icon></span>
          <div class="stat-info">
            <strong>{{ stats?.openCount ?? '—' }}</strong>
            <span>待认领 / 寻找中</span>
            <small>正在等待失主认领或捡到者提供线索</small>
          </div>
        </div>
        <div class="stat-card">
          <span class="stat-icon blue"><el-icon><CircleCheck /></el-icon></span>
          <div class="stat-info">
            <strong>{{ stats?.claimedCount ?? '—' }}</strong>
            <span>已认领 / 已找回</span>
            <small>已完成物品交接或自行找回</small>
          </div>
        </div>
        <div class="stat-card">
          <span class="stat-icon purple"><el-icon><DataAnalysis /></el-icon></span>
          <div class="stat-info">
            <strong>{{ stats?.successRate ?? 0 }}<em>%</em></strong>
            <span>总体完成率</span>
            <small>找回 {{ stats?.lostRate ?? 0 }}% · 归还 {{ stats?.foundRate ?? 0 }}%</small>
          </div>
        </div>
      </div>

      <div v-if="isAdmin && stats?.disputes" class="admin-banner">
        <span><el-icon><Bell /></el-icon> 当前有 {{ stats.disputes }} 条交接纠纷待处理</span>
        <el-button type="primary" size="small" round @click="router.push('/admin?tab=claims')">
          去处理
        </el-button>
      </div>
    </section>

    <section class="container home-grid">
      <div class="main-col">
        <div class="charts-grid">
          <div class="panel chart-panel">
            <div class="section-head">
              <div>
                <h2>近 6 个月发布趋势</h2>
                <p class="section-sub">看看校园里的失物与拾物信息变化</p>
              </div>
            </div>
            <div class="chart-box">
              <div ref="trendRef" class="chart"></div>
              <div v-if="stats && stats.totalItems === 0" class="chart-empty">暂无数据</div>
            </div>
          </div>
          <div class="panel chart-panel">
            <div class="section-head">
              <div>
                <h2>物品分类分布</h2>
                <p class="section-sub">哪类物品最容易遗失或拾到</p>
              </div>
            </div>
            <div class="chart-box">
              <div ref="pieRef" class="chart"></div>
              <div v-if="stats && stats.totalItems === 0" class="chart-empty">暂无数据</div>
            </div>
          </div>
        </div>

        <div class="recent-section">
          <div class="section-head">
            <div>
              <h2>最新待认领 / 寻找中</h2>
              <p class="section-sub">刚刚发布、等待失主认领或捡到者提供线索的信息</p>
            </div>
            <router-link to="/items" class="link-more">查看全部 →</router-link>
          </div>
          <div v-if="recentItems.length" class="grid-cards recent-grid">
            <ItemCard v-for="item in recentItems" :key="item.id" :item="item" />
          </div>
          <div v-else class="panel empty-panel">
            <el-empty description="还没有待认领或寻找中的信息，快去发布第一条吧" :image-size="110">
              <el-button type="primary" round @click="router.push('/publish')">发布信息</el-button>
            </el-empty>
          </div>
        </div>
      </div>

      <aside class="side-col">
        <div class="panel announce-panel">
          <div class="section-head">
            <div>
              <h2>校园公告</h2>
              <p class="section-sub">认领须知与平台动态</p>
            </div>
            <span class="bell"><el-icon><Bell /></el-icon></span>
          </div>
          <div v-if="announcements.length" class="announce-list">
            <article v-for="announcement in announcements" :key="announcement.id" class="announce">
              <h4>{{ announcement.title }}</h4>
              <p>{{ announcement.content }}</p>
              <span class="announce-date">{{ formatDate(announcement.createdAt) }}</span>
            </article>
          </div>
          <el-empty v-else :image-size="70" description="暂无公告" />
        </div>

        <div class="panel flow-panel">
          <h2>如何找回物品？</h2>
          <p class="flow-sub">四步完成一次失物认领或找回</p>
          <ol class="flow-list">
            <li>
              <span class="step">1</span>
              <div>
                <strong>发布或查找信息</strong>
                <p>丢失物品发“失物”，捡到物品发“拾物”</p>
              </div>
            </li>
            <li>
              <span class="step">2</span>
              <div>
                <strong>提交认领 / 捡到线索</strong>
                <p>拾物详情页申请认领；失物详情页提供捡到线索和照片</p>
              </div>
            </li>
            <li>
              <span class="step">3</span>
              <div>
                <strong>失主确认收到</strong>
                <p>核对特征并交接，失主收到后确认</p>
              </div>
            </li>
            <li>
              <span class="step">4</span>
              <div>
                <strong>线下核验领取</strong>
                <p>携带有效证件到约定地点领取物品</p>
              </div>
            </li>
          </ol>
          <div class="quick-actions">
            <el-button type="primary" round @click="router.push('/publish')">
              <el-icon><Plus /></el-icon>
              发布信息
            </el-button>
            <el-button round @click="router.push('/items')">浏览大厅</el-button>
          </div>
        </div>
      </aside>
    </section>
  </div>
</template>

<script setup>
import { computed, nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import * as echarts from 'echarts'
import ItemCard from '../components/ItemCard.vue'
import { announcementApi, categoryApi, statsApi } from '../api'
import { useAuthStore } from '../stores/auth'
import { categoryVisual, formatDate } from '../utils/format'

const router = useRouter()
const auth = useAuthStore()

const keyword = ref('')
const stats = ref(null)
const categories = ref([])
const announcements = ref([])
const recentItems = ref([])
const loading = ref(false)

const trendRef = ref(null)
const pieRef = ref(null)
let trendChart = null
let pieChart = null

const isAdmin = computed(() => auth.state.user?.role === 'ADMIN')

const palette = ['#1f9d6b', '#4a86e8', '#f39c3d', '#8b5cf6', '#e05757', '#14b8a6', '#f472b6', '#64748b']

function goSearch() {
  router.push({ path: '/items', query: keyword.value.trim() ? { keyword: keyword.value.trim() } : {} })
}

function goCategory(id) {
  router.push({ path: '/items', query: { categoryId: id } })
}

function renderCharts() {
  if (!stats.value) return
  const monthly = stats.value.monthlyStats || []
  const categoryStats = stats.value.categoryStats || []

  if (trendRef.value) {
    trendChart = trendChart || echarts.init(trendRef.value)
    trendChart.setOption({
      grid: { left: 6, right: 16, top: 24, bottom: 4, containLabel: true },
      tooltip: {
        trigger: 'axis',
        backgroundColor: '#14231c',
        borderWidth: 0,
        padding: [10, 14],
        textStyle: { color: '#ffffff' }
      },
      xAxis: {
        type: 'category',
        boundaryGap: false,
        data: monthly.map((item) => item.month),
        axisLine: { lineStyle: { color: '#d2dfd7' } },
        axisTick: { show: false },
        axisLabel: {
          color: '#7d8d85',
          fontSize: 12,
          formatter: (value) => (typeof value === 'string' && value.includes('-') ? `${value.slice(5)}月` : value)
        }
      },
      yAxis: {
        type: 'value',
        minInterval: 1,
        splitLine: { lineStyle: { color: '#edf2ee' } },
        axisLabel: { color: '#7d8d85', fontSize: 12 }
      },
      series: [
        {
          name: '发布数量',
          type: 'line',
          smooth: true,
          symbol: 'circle',
          symbolSize: 7,
          data: monthly.map((item) => item.count),
          lineStyle: { width: 3, color: '#1f9d6b' },
          itemStyle: { color: '#1f9d6b', borderColor: '#ffffff', borderWidth: 2 },
          areaStyle: {
            color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
              { offset: 0, color: 'rgba(31, 157, 107, 0.3)' },
              { offset: 1, color: 'rgba(31, 157, 107, 0.02)' }
            ])
          }
        }
      ]
    })
  }

  if (pieRef.value) {
    pieChart = pieChart || echarts.init(pieRef.value)
    pieChart.setOption({
      color: palette,
      tooltip: {
        trigger: 'item',
        backgroundColor: '#14231c',
        borderWidth: 0,
        padding: [10, 14],
        textStyle: { color: '#ffffff' },
        formatter: '{b}<br/>共 {c} 条（{d}%）'
      },
      legend: {
        orient: 'vertical',
        right: 0,
        top: 'middle',
        type: 'scroll',
        icon: 'circle',
        itemWidth: 8,
        itemHeight: 8,
        itemGap: 10,
        textStyle: { color: '#5b6d64', fontSize: 11.5 }
      },
      series: [
        {
          name: '物品分类',
          type: 'pie',
          radius: ['46%', '68%'],
          center: ['34%', '50%'],
          avoidLabelOverlap: true,
          itemStyle: { borderRadius: 7, borderColor: '#ffffff', borderWidth: 2 },
          label: { show: false },
          emphasis: {
            label: {
              show: true,
              fontSize: 13,
              fontWeight: 'bold',
              color: '#14231c',
              formatter: '{b}\n{c} 条'
            }
          },
          data: categoryStats.map((item, index) => ({
            name: item.name,
            value: item.count,
            itemStyle: { color: palette[index % palette.length] }
          }))
        }
      ]
    })
  }
}

function handleResize() {
  trendChart?.resize()
  pieChart?.resize()
}

async function loadData() {
  loading.value = true
  try {
    const [overview, categoryList, announcementList] = await Promise.all([
      statsApi.overview(),
      categoryApi.list(),
      announcementApi.active()
    ])
    stats.value = overview
    categories.value = categoryList
    announcements.value = announcementList
    recentItems.value = overview.recentItems || []
    await nextTick()
    renderCharts()
  } catch (e) {
    // 错误提示已在 axios 拦截器中统一处理
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  loadData()
  window.addEventListener('resize', handleResize)
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', handleResize)
  trendChart?.dispose()
  pieChart?.dispose()
})
</script>

<style scoped>
.hero-wrap {
  padding-top: 24px;
}

.hero {
  position: relative;
  overflow: hidden;
  display: grid;
  grid-template-columns: minmax(0, 1.25fr) minmax(0, 0.85fr);
  gap: 24px;
  padding: 52px 52px 76px;
  border-radius: 30px;
  color: #ffffff;
  background: radial-gradient(circle at 84% 18%, rgba(122, 227, 178, 0.34), transparent 38%),
    linear-gradient(125deg, #0d4f3a 0%, #147554 48%, #219a6d 100%);
  box-shadow: 0 28px 60px rgba(15, 82, 58, 0.22);
}

.hero-deco {
  position: absolute;
  border-radius: 50%;
  pointer-events: none;
}

.hero-deco-1 {
  width: 380px;
  height: 380px;
  right: -150px;
  bottom: -190px;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.14), transparent 66%);
}

.hero-deco-2 {
  width: 260px;
  height: 260px;
  left: -110px;
  top: -140px;
  border: 1px solid rgba(255, 255, 255, 0.14);
}

.hero-content {
  position: relative;
  z-index: 2;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 14px;
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.12);
  border: 1px solid rgba(255, 255, 255, 0.18);
  font-size: 12.5px;
  letter-spacing: 0.02em;
  color: #d9f6e8;
}

.pulse {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: #7ae3b2;
  box-shadow: 0 0 0 0 rgba(122, 227, 178, 0.7);
  animation: pulse 2.2s infinite;
}

@keyframes pulse {
  0% {
    box-shadow: 0 0 0 0 rgba(122, 227, 178, 0.65);
  }
  70% {
    box-shadow: 0 0 0 9px rgba(122, 227, 178, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(122, 227, 178, 0);
  }
}

.hero h1 {
  margin-top: 20px;
  font-size: clamp(34px, 4.1vw, 50px);
  line-height: 1.18;
  font-weight: 800;
  letter-spacing: -0.02em;
}

.hero h1 span {
  color: #a9f3cf;
}

.hero-sub {
  max-width: 540px;
  margin-top: 16px;
  color: rgba(232, 248, 240, 0.82);
  font-size: 14.5px;
  line-height: 1.8;
}

.hero-search {
  display: flex;
  gap: 8px;
  align-items: center;
  margin-top: 26px;
  padding: 6px;
  max-width: 610px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.97);
  box-shadow: 0 18px 40px rgba(4, 34, 23, 0.24);
}

.hero-input {
  flex: 1;
}

.hero-input :deep(.el-input__wrapper) {
  box-shadow: none !important;
  background: transparent;
  padding-left: 14px;
}

.hero-input :deep(.el-input__inner) {
  height: 44px;
  font-size: 14px;
}

.hero-input :deep(.el-input__prefix) {
  color: var(--brand-600);
  font-size: 17px;
}

.hero-search-btn {
  height: 44px;
  padding: 0 26px;
  border-radius: 13px;
  font-size: 14.5px;
  font-weight: 600;
  background: linear-gradient(135deg, #1c9c6b, #0f6b4a);
  border: none;
}

.hero-search-btn:hover {
  background: linear-gradient(135deg, #25ab77, #137c57);
}

.hero-quick {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: 8px;
  margin-top: 18px;
}

.quick-label {
  font-size: 12px;
  color: rgba(220, 245, 233, 0.72);
  margin-right: 2px;
}

.hero-chip {
  padding: 5px 12px;
  border-radius: 999px;
  border: 1px solid rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.1);
  color: #e6f8ef;
  font-size: 12.5px;
  cursor: pointer;
  transition: all 0.2s ease;
}

.hero-chip:hover {
  background: rgba(255, 255, 255, 0.2);
  transform: translateY(-1px);
}

.hero-art {
  position: relative;
  z-index: 2;
  min-height: 290px;
}

.art-card {
  position: absolute;
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 196px;
  padding: 13px 16px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.94);
  color: var(--ink-900);
  box-shadow: 0 20px 40px rgba(4, 38, 25, 0.25);
  backdrop-filter: blur(8px);
}

.art-card strong {
  display: block;
  font-size: 14px;
  font-weight: 700;
}

.art-card small {
  display: block;
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--ink-600);
}

.art-emoji {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 42px;
  height: 42px;
  border-radius: 13px;
  font-size: 23px;
  background: var(--brand-50);
  flex-shrink: 0;
}

.art-card-1 {
  top: 4px;
  right: 24px;
  transform: rotate(-3deg);
  animation: float1 6s ease-in-out infinite;
}

.art-card-2 {
  top: 110px;
  left: 0;
  transform: rotate(3deg);
  animation: float2 7s ease-in-out infinite;
}

.art-card-3 {
  top: 218px;
  right: 2px;
  transform: rotate(-1.5deg);
  animation: float1 8s ease-in-out infinite;
}

@keyframes float1 {
  0%,
  100% {
    translate: 0 0;
  }
  50% {
    translate: 0 -8px;
  }
}

@keyframes float2 {
  0%,
  100% {
    translate: 0 0;
  }
  50% {
    translate: 0 9px;
  }
}

.art-badge {
  position: absolute;
  left: 8px;
  bottom: 4px;
  padding: 7px 14px;
  border-radius: 999px;
  font-size: 12px;
  color: #eafff4;
  background: rgba(7, 48, 32, 0.42);
  border: 1px solid rgba(255, 255, 255, 0.16);
}

.stats-section {
  position: relative;
  z-index: 3;
  margin-top: -42px;
  padding-bottom: 18px;
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 18px 18px;
  border-radius: 18px;
  background: rgba(255, 255, 255, 0.98);
  border: 1px solid var(--line);
  box-shadow: 0 16px 36px rgba(16, 62, 42, 0.08);
}

.stat-icon {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 14px;
  font-size: 21px;
  flex-shrink: 0;
}

.stat-icon.green {
  color: #17845a;
  background: var(--brand-100);
}

.stat-icon.amber {
  color: #c47a16;
  background: #fff1dd;
}

.stat-icon.blue {
  color: #3b6fd4;
  background: #e9f0ff;
}

.stat-icon.purple {
  color: #7c4ddb;
  background: #f1eaff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-info strong {
  font-size: 25px;
  line-height: 1.1;
  font-weight: 800;
  color: var(--ink-900);
  letter-spacing: -0.02em;
}

.stat-info strong em {
  font-style: normal;
  font-size: 14px;
  font-weight: 600;
  margin-left: 2px;
  color: var(--ink-600);
}

.stat-info span {
  margin-top: 3px;
  font-size: 13px;
  font-weight: 600;
  color: var(--ink-700);
}

.stat-info small {
  margin-top: 2px;
  font-size: 11.5px;
  color: var(--ink-500);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.admin-banner {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 14px;
  margin-top: 16px;
  padding: 12px 18px;
  border-radius: 14px;
  background: #fff8ec;
  border: 1px solid #f5dfb9;
  color: #8a5a12;
  font-size: 13.5px;
}

.admin-banner span {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  font-weight: 500;
}

.home-grid {
  display: grid;
  grid-template-columns: minmax(0, 1fr) 336px;
  gap: 24px;
  padding-top: 20px;
  padding-bottom: 64px;
  align-items: start;
}

.main-col {
  min-width: 0;
}

.charts-grid {
  display: grid;
  grid-template-columns: minmax(0, 1.15fr) minmax(0, 0.85fr);
  gap: 20px;
}

.chart-panel {
  padding: 20px 22px 14px;
}

.chart-panel .section-head {
  margin-bottom: 2px;
}

.chart-box {
  position: relative;
  height: 248px;
}

.chart {
  width: 100%;
  height: 100%;
}

.chart-empty {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--ink-400);
  font-size: 13px;
  background: rgba(255, 255, 255, 0.72);
  border-radius: 12px;
}

.recent-section {
  margin-top: 28px;
}

.recent-grid {
  grid-template-columns: repeat(3, minmax(0, 1fr));
}

.empty-panel {
  padding: 20px;
}

.side-col {
  display: flex;
  flex-direction: column;
  gap: 20px;
  position: sticky;
  top: 90px;
}

.announce-panel,
.flow-panel {
  padding: 22px 22px 20px;
}

.bell {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 11px;
  color: var(--brand-700);
  background: var(--brand-50);
}

.announce-list {
  display: flex;
  flex-direction: column;
}

.announce {
  padding: 14px 0;
  border-top: 1px solid var(--line);
}

.announce:first-child {
  border-top: none;
  padding-top: 4px;
}

.announce h4 {
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
  line-height: 1.5;
}

.announce p {
  margin-top: 6px;
  font-size: 12.5px;
  line-height: 1.75;
  color: var(--ink-600);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.announce-date {
  display: inline-block;
  margin-top: 8px;
  font-size: 11.5px;
  color: var(--ink-400);
}

.flow-panel h2 {
  font-size: 18px;
  font-weight: 700;
}

.flow-sub {
  margin-top: 4px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.flow-list {
  margin-top: 18px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.flow-list li {
  display: flex;
  gap: 12px;
  align-items: flex-start;
}

.step {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 10px;
  flex-shrink: 0;
  font-size: 13px;
  font-weight: 700;
  color: var(--brand-700);
  background: var(--brand-100);
}

.flow-list strong {
  display: block;
  font-size: 13.5px;
  font-weight: 600;
  color: var(--ink-900);
}

.flow-list p {
  margin-top: 2px;
  font-size: 12px;
  line-height: 1.65;
  color: var(--ink-600);
}

.quick-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  padding-top: 18px;
  border-top: 1px dashed var(--line);
}

.quick-actions .el-button {
  flex: 1;
  margin-left: 0;
}

@media (max-width: 1080px) {
  .home-grid {
    grid-template-columns: 1fr;
  }

  .side-col {
    position: static;
    display: grid;
    grid-template-columns: 1fr 1fr;
    align-items: start;
  }

  .stats-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 900px) {
  .hero {
    grid-template-columns: 1fr;
    padding: 38px 32px 72px;
  }

  .hero-art {
    display: none;
  }

  .recent-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 700px) {
  .charts-grid {
    grid-template-columns: 1fr;
  }

  .side-col {
    grid-template-columns: 1fr;
  }

  .stats-grid {
    grid-template-columns: 1fr;
  }

  .hero {
    padding: 30px 22px 68px;
    border-radius: 24px;
  }

  .hero-search {
    flex-direction: column;
    align-items: stretch;
  }

  .hero-search-btn {
    width: 100%;
  }

  .recent-grid {
    grid-template-columns: 1fr;
  }

  .admin-banner {
    flex-direction: column;
    align-items: flex-start;
  }
}
</style>
