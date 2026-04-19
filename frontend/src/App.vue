<!-- src/App.vue -->
<template>
  <router-view v-slot="{ Component }">
    <transition name="fade" mode="out-in">
      <component :is="Component" />
    </transition>
  </router-view>
</template>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  width: 100%;
  min-height: 100%;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto,
  'Helvetica Neue', Arial, 'Microsoft YaHei', '微软雅黑', sans-serif;
  background: #f5f5f5;
  color: #333333;
}

#app {
  width: 100%;
  min-height: 100vh;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 移动端优化 */
@media (max-width: 768px) {
  body {
    font-size: 14px;
    -webkit-tap-highlight-color: transparent;
  }

  * {
    -webkit-tap-highlight-color: transparent;
  }
}

@media (max-width: 480px) {
  body {
    font-size: 13px;
  }
}
</style>
