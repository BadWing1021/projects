<!-- src/views/ProvinceHeritage.vue -->
<template>
  <div class="province-heritage-page" v-if="province">

    <header class="province-header">
      <button class="back-btn" @click="$router.back()">← 返回地图</button>
      <div class="header-content">
        <h1>{{ province.provinceName }}</h1>
        <p class="subtitle">共有 {{ heritageList.length }} 项非物质文化遗产</p>
      </div>
    </header>


    <div class="filter-bar">
      <div class="filter-group">
        <span>级别：</span>
        <button
            v-for="level in levels"
            :key="level"
            :class="{ active: selectedLevel === level }"
            @click="selectedLevel = level"
        >
          {{ level }}
        </button>
        <button :class="{ active: selectedLevel === '全部' }" @click="selectedLevel = '全部'">全部</button>
      </div>

      <div class="filter-group">
        <span>类别：</span>
        <button
            v-for="cat in categories"
            :key="cat"
            :class="{ active: selectedCategory === cat }"
            @click="selectedCategory = cat"
        >
          {{ cat }}
        </button>
        <button :class="{ active: selectedCategory === '全部' }" @click="selectedCategory = '全部'">全部</button>
      </div>
    </div>


    <div class="heritage-grid">
      <div
          v-for="item in filteredList"
          :key="item.id"
          class="heritage-card"
          @click="goToDetail(item.id)"
      >
        <div class="card-image">
          <img :src="item.coverImage || '/default-heritage.jpg'" :alt="item.name">
          <span class="level-tag" :class="item.level">{{ item.level }}</span>
        </div>
        <div class="card-info">
          <h3>{{ item.name }}</h3>
          <p class="category">{{ item.category }}</p>
          <p class="desc">{{ truncateDesc(item.description) }}</p>
        </div>
      </div>
    </div>


    <div v-if="filteredList.length === 0" class="empty-state">
      <p>暂无符合条件的非遗项目</p>
    </div>
  </div>

  <!-- 加载中 -->
  <div v-else class="loading">
    加载中...
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { heritageApi } from '../api/heritage'

const route = useRoute()
const router = useRouter()

const province = ref(null)
const heritageList = ref([])
const selectedLevel = ref('全部')
const selectedCategory = ref('全部')

const levels = ['国家级', '省级', '市级', '县级']
const categories = ['民间文学', '传统音乐', '传统舞蹈', '传统戏剧', '曲艺',
  '传统体育', '传统美术', '传统技艺', '传统医药', '民俗']


const filteredList = computed(() => {
  return heritageList.value.filter(item => {
    const matchLevel = selectedLevel.value === '全部' || item.level === selectedLevel.value
    const matchCategory = selectedCategory.value === '全部' || item.category === selectedCategory.value
    return matchLevel && matchCategory
  })
})

onMounted(async () => {
  const code = route.params.code
  await loadData(code)
})

const loadData = async (code) => {

  const provinceRes = await heritageApi.getProvinceDetail(code)
  if (provinceRes.code === 200) {
    province.value = provinceRes.data
  }


  const listRes = await heritageApi.getProvinceAllHeritage(code)
  if (listRes.code === 200) {
    heritageList.value = listRes.data
  }
}

const goToDetail = (id) => {
  router.push(`/detail/${id}`)
}

const truncateDesc = (desc) => {
  if (!desc) return '暂无简介'
  return desc.length > 60 ? desc.substring(0, 60) + '...' : desc
}
</script>

<style scoped>
.province-heritage-page {
  min-height: 100vh;
  background: #f5f5f5;
  color: #333333;
  padding-top: 64px;
  overflow-y: auto;
}

.province-header {
  position: relative;
  padding: 40px 10%;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
}

.back-btn {
  position: absolute;
  top: 30px;
  left: 40px;
  padding: 10px 20px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  color: #333333;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.back-btn:hover {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}

.header-content {
  text-align: center;
}

.header-content h1 {
  font-size: 42px;
  margin: 0 0 16px 0;
  color: #dc2626;
  font-weight: 700;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.subtitle {
  font-size: 18px;
  color: #666666;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.filter-bar {
  display: flex;
  gap: 40px;
  padding: 24px 10%;
  background: #ffffff;
  border-bottom: 1px solid #e5e7eb;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 12px;
}

.filter-group span {
  color: #666666;
  font-size: 14px;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.filter-group button {
  padding: 6px 16px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  color: #666666;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.filter-group button.active,
.filter-group button:hover {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}

.heritage-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 24px;
  padding: 40px 10%;
}

.heritage-card {
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  cursor: pointer;
  transition: all 0.3s;
}

.heritage-card:hover {
  transform: translateY(-4px);
  border-color: #dc2626;
  box-shadow: 0 4px 16px rgba(220, 38, 38, 0.15);
}

.card-image {
  position: relative;
  height: 180px;
  overflow: hidden;
  background: #f5f5f5;
}

.card-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.heritage-card:hover .card-image img {
  transform: scale(1.05);
}

.level-tag {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
}

.level-tag.国家级 {
  background: #dc2626;
  color: #fff;
}

.level-tag.省级 {
  background: #ea580c;
  color: #fff;
}

.level-tag.市级 {
  background: #f97316;
  color: #fff;
}

.level-tag.县级 {
  background: #fbbf24;
  color: #fff;
}

.card-info {
  padding: 20px;
}

.card-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333333;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.category {
  margin: 0 0 12px 0;
  color: #dc2626;
  font-size: 14px;
  font-weight: 500;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.desc {
  margin: 0;
  color: #666666;
  font-size: 14px;
  line-height: 1.6;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.empty-state,
.loading {
  text-align: center;
  padding: 100px;
  color: #666666;
  font-size: 18px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

@media (max-width: 768px) {
  .province-header {
    padding: 30px 20px;
  }

  .header-content h1 {
    font-size: 28px;
  }

  .subtitle {
    font-size: 14px;
  }

  .back-btn {
    left: 16px;
    top: 16px;
    padding: 8px 16px;
    font-size: 13px;
  }

  .filter-bar {
    flex-direction: column;
    gap: 16px;
    padding: 20px 20px;
  }

  .filter-group {
    flex-wrap: wrap;
  }

  .filter-group span {
    font-size: 13px;
    width: 100%;
  }

  .filter-group button {
    padding: 5px 12px;
    font-size: 13px;
  }

  .heritage-grid {
    grid-template-columns: 1fr;
    padding: 20px;
    gap: 16px;
  }

  .card-image {
    height: 160px;
  }

  .card-info {
    padding: 16px;
  }

  .card-info h3 {
    font-size: 16px;
  }

  .category {
    font-size: 13px;
  }

  .desc {
    font-size: 13px;
  }

  .empty-state,
  .loading {
    padding: 80px 20px;
    font-size: 16px;
  }
}

@media (max-width: 480px) {
  .province-header {
    padding: 24px 16px;
  }

  .header-content h1 {
    font-size: 24px;
  }

  .subtitle {
    font-size: 13px;
  }

  .back-btn {
    left: 12px;
    top: 12px;
    padding: 6px 12px;
    font-size: 12px;
  }

  .filter-bar {
    padding: 16px;
  }

  .filter-group button {
    padding: 4px 10px;
    font-size: 12px;
  }

  .heritage-grid {
    padding: 16px;
    gap: 12px;
  }

  .card-image {
    height: 140px;
  }

  .card-info {
    padding: 12px;
  }

  .card-info h3 {
    font-size: 15px;
  }

  .category,
  .desc {
    font-size: 12px;
  }

  .level-tag {
    padding: 3px 8px;
    font-size: 11px;
    top: 8px;
    right: 8px;
  }
}
</style>
