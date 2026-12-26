<template>
  <div class="not-found">
    <div class="container">
      <div class="panel not-found-card">
        <div class="big">404</div>
        <h1>页面走丢了</h1>
        <p>你访问的页面不存在，或许它和失物一样，正在等待被找回。</p>
        <div class="actions">
          <el-button type="primary" size="large" round @click="router.push('/')">
            <el-icon><HomeFilled /></el-icon>
            返回首页
          </el-button>
          <el-button size="large" round @click="router.push('/items')">去失物招领大厅</el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()
</script>

<style scoped>
.not-found {
  padding: 70px 0 100px;
}

.not-found-card {
  padding: 60px 30px;
  text-align: center;
}

.big {
  font-size: clamp(80px, 16vw, 150px);
  line-height: 1;
  font-weight: 800;
  letter-spacing: -0.05em;
  background: linear-gradient(135deg, #1f9d6b, #b7e5d0);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}

.not-found-card h1 {
  margin-top: 8px;
  font-size: 26px;
  font-weight: 800;
  color: var(--ink-900);
}

.not-found-card p {
  margin-top: 10px;
  color: var(--ink-600);
  font-size: 14px;
}

.actions {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 26px;
}
</style>
