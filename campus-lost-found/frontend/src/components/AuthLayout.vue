<template>
  <div class="auth-page">
    <div class="container">
      <div class="auth-shell panel">
        <section class="auth-visual">
          <div class="visual-glow"></div>
          <router-link to="/" class="visual-brand">
            <span class="visual-mark">
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <circle cx="10.2" cy="10.2" r="6.2" fill="none" stroke="currentColor" stroke-width="2" />
                <path d="M15 15l5 5" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" />
              </svg>
            </span>
            校园失物招领
          </router-link>

          <div class="visual-content">
            <span class="visual-badge">CAMPUS LOST &amp; FOUND</span>
            <h2>让每一件失物，<br />都能找到回家的路。</h2>
            <p>一个属于全体同学的失物招领平台，发布、检索、认领、寻找、审核，全流程线上完成。</p>
            <ul class="visual-points">
              <li><span>✓</span> 发布失物 / 拾物信息，支持图片上传</li>
              <li><span>✓</span> 按分类、地点、时间快速检索</li>
              <li><span>✓</span> 拾物可申请认领，失物可提供捡到线索</li>
              <li><span>✓</span> 双方核验并确认交接，防止冒领错领</li>
            </ul>
          </div>

          <div class="visual-foot">
            <span class="visual-foot-dot"></span>
            企业级应用开发实践 · 第10组课程设计
          </div>
        </section>

        <section class="auth-form-area">
          <slot />
        </section>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  padding: 36px 0 60px;
}

.auth-shell {
  display: grid;
  grid-template-columns: minmax(0, 1fr) minmax(0, 0.92fr);
  overflow: hidden;
  min-height: 620px;
}

.auth-visual {
  position: relative;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  padding: 38px 40px;
  color: #ffffff;
  background: radial-gradient(circle at 82% 16%, rgba(122, 227, 178, 0.3), transparent 38%),
    linear-gradient(145deg, #0d4f3a 0%, #147554 55%, #229b6e 100%);
}

.visual-glow {
  position: absolute;
  width: 360px;
  height: 360px;
  right: -140px;
  bottom: -160px;
  border-radius: 50%;
  background: radial-gradient(circle, rgba(255, 255, 255, 0.16), transparent 68%);
  pointer-events: none;
}

.visual-brand {
  display: inline-flex;
  align-items: center;
  gap: 9px;
  font-size: 16px;
  font-weight: 700;
  color: #ffffff;
  position: relative;
  z-index: 1;
}

.visual-mark {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 34px;
  height: 34px;
  border-radius: 11px;
  background: rgba(255, 255, 255, 0.16);
  border: 1px solid rgba(255, 255, 255, 0.2);
}

.visual-mark svg {
  width: 20px;
  height: 20px;
}

.visual-content {
  position: relative;
  z-index: 1;
  margin: auto 0;
  padding: 36px 0 26px;
}

.visual-badge {
  font-size: 10.5px;
  font-weight: 700;
  letter-spacing: 0.16em;
  color: #b6f1d5;
}

.visual-content h2 {
  margin-top: 14px;
  font-size: clamp(27px, 3vw, 36px);
  line-height: 1.36;
  font-weight: 800;
  letter-spacing: -0.01em;
}

.visual-content > p {
  margin-top: 14px;
  max-width: 400px;
  font-size: 13.5px;
  line-height: 1.85;
  color: rgba(228, 246, 237, 0.8);
}

.visual-points {
  display: flex;
  flex-direction: column;
  gap: 12px;
  margin-top: 26px;
}

.visual-points li {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 13px;
  color: rgba(237, 250, 243, 0.94);
}

.visual-points li span {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 20px;
  height: 20px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.16);
  color: #a9f3cf;
  font-size: 12px;
  font-weight: 700;
  flex-shrink: 0;
}

.visual-foot {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: rgba(220, 244, 232, 0.7);
}

.visual-foot-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #8be7bd;
}

.auth-form-area {
  display: flex;
  flex-direction: column;
  justify-content: center;
  padding: 44px 46px;
  background: #ffffff;
}

@media (max-width: 820px) {
  .auth-shell {
    grid-template-columns: 1fr;
    min-height: auto;
  }

  .auth-visual {
    padding: 28px 26px;
  }

  .visual-content {
    padding: 24px 0 8px;
  }

  .visual-points,
  .visual-foot {
    display: none;
  }

  .auth-form-area {
    padding: 30px 26px 34px;
  }
}
</style>
