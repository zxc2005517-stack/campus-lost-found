<template>
  <footer class="site-footer">
    <div class="container footer-inner">
      <div class="footer-brand">
        <div class="footer-title">
          <span class="footer-dot"></span>
          校园失物招领平台
        </div>
        <p>让每一件失物都能回家。丢东西别着急，捡到东西请登记。</p>
      </div>
      <div class="footer-meta">
        <p>企业级应用开发实践 · 第10组课程设计</p>
        <p class="tech">Spring Boot · Spring Data JPA · MySQL · Redis · Vue 3</p>
      </div>
    </div>
  </footer>
</template>

<style scoped>
.site-footer {
  border-top: 1px solid rgba(210, 223, 215, 0.75);
  background: rgba(255, 255, 255, 0.62);
  padding: 28px 0;
}

.footer-inner {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: 24px;
  flex-wrap: wrap;
}

.footer-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 700;
  color: var(--ink-900);
}

.footer-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: var(--brand-500);
  box-shadow: 0 0 0 4px rgba(31, 157, 107, 0.12);
}

.footer-brand p {
  margin-top: 7px;
  font-size: 12.5px;
  color: var(--ink-600);
}

.footer-meta {
  text-align: right;
  font-size: 12.5px;
  color: var(--ink-600);
}

.footer-meta .tech {
  margin-top: 4px;
  color: var(--ink-500);
  font-size: 12px;
}

@media (max-width: 640px) {
  .footer-meta {
    text-align: left;
  }
}
</style>
