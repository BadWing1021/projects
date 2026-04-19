<!-- src/components/ProvinceTooltip.vue -->
<template>
  <Teleport to="body">
    <Transition name="fade">
      <div
          class="province-tooltip"
          :style="positionStyle"
          @mouseenter="clearTimer"
          @mouseleave="startCloseTimer"
      >
        <div class="tooltip-header">
          <h3>{{ province.provinceName }}</h3>
          <span class="heritage-count">{{ province.heritageCount || 0 }} 项非遗</span>
          <button class="close-btn" @click="$emit('close')">×</button>
        </div>

        <div class="tooltip-body">
          <div v-if="province.heritageList?.length" class="heritage-grid">
            <div
                v-for="item in province.heritageList.slice(0, 4)"
                :key="item.id"
                class="heritage-item"
                @click="$emit('view-detail', item.id)"
            >
              <div class="item-image">
                <img :src="item.coverImage || '/default-heritage.jpg'" :alt="item.name">
                <span class="level-tag" :class="item.level">{{ item.level }}</span>
              </div>
              <div class="item-info">
                <h4>{{ item.name }}</h4>
                <p class="category">{{ item.category }}</p>
              </div>
            </div>
          </div>

          <div v-else class="empty-state">
            <p>暂无非遗数据</p>
          </div>

          <div v-if="province.heritageCount > 4" class="more-hint">
            还有 {{ province.heritageCount - 4 }} 项非遗...
          </div>
        </div>

        <div class="tooltip-footer">
          <button class="view-all-btn" @click="viewAll">
            查看全部非遗 →
          </button>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { computed, ref } from 'vue'

const props = defineProps({
  province: {
    type: Object,
    required: true
  },
  position: {
    type: Object,
    default: () => ({ x: 0, y: 0 })
  }
})

const emit = defineEmits(['close', 'view-detail', 'view-all'])

const closeTimer = ref(null)

const positionStyle = computed(() => {

  const x = props.position.x + 20
  const y = props.position.y - 100

  return {
    position: 'fixed',
    left: `${Math.min(x, window.innerWidth - 400)}px`,
    top: `${Math.max(y, 20)}px`,
    zIndex: 9999
  }
})

const clearTimer = () => {
  if (closeTimer.value) {
    clearTimeout(closeTimer.value)
    closeTimer.value = null
  }
}

const startCloseTimer = () => {
  closeTimer.value = setTimeout(() => {
  
  }, 3000)
}

const viewAll = () => {

  emit('view-all')
}
</script>

<style scoped>
.province-tooltip {
  width: 380px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.12);
  overflow: hidden;
  animation: slideIn 0.3s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(-10px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.tooltip-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: #fafafa;
  border-bottom: 1px solid #e5e7eb;
}

.tooltip-header h3 {
  margin: 0;
  color: #333333;
  font-size: 18px;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.heritage-count {
  background: #dc2626;
  color: #ffffff;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
}

.close-btn {
  background: none;
  border: none;
  color: #999999;
  font-size: 20px;
  cursor: pointer;
  padding: 0;
  width: 24px;
  height: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 4px;
  transition: all 0.2s;
}

.close-btn:hover {
  background: #f5f5f5;
  color: #666666;
}

.tooltip-body {
  padding: 16px;
  max-height: 400px;
  overflow-y: auto;
}

.heritage-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.heritage-item {
  background: #ffffff;
  border-radius: 6px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.3s ease;
  border: 1px solid #e5e7eb;
}

.heritage-item:hover {
  transform: translateY(-2px);
  border-color: #dc2626;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.15);
}

.item-image {
  position: relative;
  height: 100px;
  overflow: hidden;
}

.item-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.heritage-item:hover .item-image img {
  transform: scale(1.1);
}

.level-tag {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 2px 8px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: 600;
}

.level-tag.国家级 {
  background: #dc2626;
  color: #ffffff;
}

.level-tag.省级 {
  background: #ea580c;
  color: #ffffff;
}

.level-tag.市级 {
  background: #f97316;
  color: #ffffff;
}

.item-info {
  padding: 12px;
  background: #fafafa;
}

.item-info h4 {
  margin: 0 0 4px 0;
  color: #333333;
  font-size: 14px;
  font-weight: 600;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.category {
  margin: 0;
  color: #666666;
  font-size: 12px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.more-hint {
  text-align: center;
  padding: 12px;
  color: #999999;
  font-size: 13px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.tooltip-footer {
  padding: 12px 16px;
  border-top: 1px solid #e5e7eb;
  background: #fafafa;
}

.view-all-btn {
  width: 100%;
  padding: 10px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.view-all-btn:hover {
  background: #b91c1c;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s, transform 0.3s;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: scale(0.95);
}


.tooltip-body::-webkit-scrollbar {
  width: 6px;
}

.tooltip-body::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.tooltip-body::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

.tooltip-body::-webkit-scrollbar-thumb:hover {
  background: #9ca3af;
}


@media (max-width: 768px) {
  .province-tooltip {
    width: calc(100vw - 32px);
    max-width: 360px;
  }

  .tooltip-header {
    padding: 12px 16px;
  }

  .tooltip-header h3 {
    font-size: 16px;
  }

  .heritage-count {
    font-size: 11px;
    padding: 3px 10px;
  }

  .close-btn {
    width: 20px;
    height: 20px;
    font-size: 18px;
  }

  .tooltip-body {
    padding: 12px;
    max-height: 350px;
  }

  .heritage-grid {
    gap: 10px;
  }

  .item-image {
    height: 80px;
  }

  .item-info {
    padding: 10px;
  }

  .item-info h4 {
    font-size: 13px;
  }

  .category {
    font-size: 11px;
  }

  .level-tag {
    padding: 2px 6px;
    font-size: 9px;
  }

  .more-hint {
    padding: 10px;
    font-size: 12px;
  }

  .tooltip-footer {
    padding: 10px 12px;
  }

  .view-all-btn {
    padding: 8px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .province-tooltip {
    width: calc(100vw - 20px);
    max-width: none;
  }

  .tooltip-header {
    padding: 10px 12px;
  }

  .tooltip-header h3 {
    font-size: 15px;
  }

  .tooltip-body {
    padding: 10px;
    max-height: 300px;
  }

  .heritage-grid {
    grid-template-columns: 1fr;
    gap: 8px;
  }

  .item-image {
    height: 100px;
  }

  .item-info {
    padding: 8px;
  }

  .item-info h4 {
    font-size: 14px;
  }

  .category {
    font-size: 12px;
  }

  .more-hint {
    padding: 8px;
    font-size: 11px;
  }

  .tooltip-footer {
    padding: 8px 10px;
  }

  .view-all-btn {
    padding: 10px;
    font-size: 14px;
  }
}
</style>
