<template>
  <div class="not-found-container">
    <div class="not-found-content">
      <img src="/imgs/radar_404.png" alt="404 达仔迷路啦" class="not-found-image" />
      <h2 class="not-found-title">糟糕，达仔的雷达失去信号了</h2>
      <p class="not-found-desc">你要找的页面仿佛进入了未知的迷宫，不存在或者已经被移除了。</p>
      <el-button type="primary" size="large" class="back-home-btn" @click="goHome">
        跟随达仔返回安全区 (首页)
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const goHome = () => {
  router.replace('/')
}
</script>

<style scoped>
.not-found-container {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: calc(100vh - 64px);
  background-color: #FAFAFC;
  padding: 40px 20px;
}

.not-found-content {
  text-align: center;
  background: white;
  padding: 48px;
  border-radius: 24px;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.06);
  max-width: 600px;
  width: 100%;
}

.not-found-image {
  width: 320px;
  max-width: 100%;
  margin-bottom: 24px;
  animation: float 4s ease-in-out infinite;
}

.not-found-title {
  font-size: 24px;
  font-weight: 800;
  color: var(--rh-text-main);
  margin-bottom: 12px;
}

.not-found-desc {
  font-size: 15px;
  color: var(--rh-text-sub);
  margin-bottom: 32px;
  line-height: 1.6;
}

.back-home-btn {
  border-radius: 24px !important;
  font-weight: 600;
  padding: 12px 32px;
  background: linear-gradient(135deg, var(--rh-primary), #FF8855);
  border: none;
  box-shadow: 0 8px 24px rgba(255, 102, 51, 0.2);
}

.back-home-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 12px 28px rgba(255, 102, 51, 0.3);
}

@keyframes float {
  0% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
  100% { transform: translateY(0); }
}
</style>
