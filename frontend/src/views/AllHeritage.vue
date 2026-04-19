<template>
  <div class="all-heritage">
    <!-- 导航栏 -->
    <nav class="page-nav">
      <div class="nav-content">
        <a href="/" class="back-home">← 返回首页</a>
        <h1>所有非遗项目</h1>
        <div class="search-wrapper">
          <input
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            placeholder="搜索非遗项目..."
            type="text"
          >
          <button @click="handleSearch">搜索</button>
        </div>
      </div>
    </nav>


    <div class="filter-bar">
      <div class="filter-group">
        <label>级别：</label>
        <select v-model="filters.level" @change="applyFilters">
          <option value="">全部</option>
          <option value="国家级">国家级</option>
          <option value="省级">省级</option>
          <option value="市级">市级</option>
          <option value="县级">县级</option>
        </select>
      </div>
      <div class="filter-group">
        <label>类别：</label>
        <select v-model="filters.category" @change="applyFilters">
          <option value="">全部</option>
          <option value="民间文学">民间文学</option>
          <option value="传统音乐">传统音乐</option>
          <option value="传统舞蹈">传统舞蹈</option>
          <option value="传统戏剧">传统戏剧</option>
          <option value="曲艺">曲艺</option>
          <option value="传统体育、游艺与杂技">传统体育、游艺与杂技</option>
          <option value="传统美术">传统美术</option>
          <option value="传统技艺">传统技艺</option>
          <option value="传统医药">传统医药</option>
          <option value="民俗">民俗</option>
        </select>
      </div>
    </div>


    <div class="content-container">
      <div v-if="loading" class="loading">加载中...</div>
      <div v-else-if="heritageList.length === 0" class="no-results">
        <div class="no-results-icon">📜</div>
        <p>暂无数据</p>
        <small>尝试调整筛选条件</small>
      </div>
      <div v-else class="heritage-grid">
        <div
          v-for="item in heritageList"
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
            <p class="location">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                <circle cx="12" cy="10" r="3"></circle>
              </svg>
              {{ item.declarationArea }}
            </p>
            <p class="protect-unit" v-if="item.protectUnit">{{ item.protectUnit }}</p>
          </div>
        </div>
      </div>
    </div>


    <div v-if="!loading && totalCount > 0" class="pagination">
      <button
        :disabled="currentPage === 1"
        @click="goToPage(currentPage - 1)"
        class="page-btn"
      >上一页</button>
      <span class="page-info">第 {{ currentPage }} 页 / 共 {{ totalPages }} 页 (共 {{ totalCount }} 条)</span>
      <button
        :disabled="currentPage >= totalPages"
        @click="goToPage(currentPage + 1)"
        class="page-btn"
      >下一页</button>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { heritageApi } from '../api/heritage'

const router = useRouter()

const heritageList = ref([])
const searchKeyword = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 12
const totalCount = ref(0)
const totalPages = ref(0)

const filters = ref({
  level: '',
  category: ''
})

// 加载分页数据
const loadHeritagePage = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize,
      level: filters.value.level || null,
      category: filters.value.category || null,
      keyword: searchKeyword.value.trim() || null
    }
    const res = await heritageApi.selectPage(params)
    if (res.code === 200 && res.data) {
      heritageList.value = res.data.list || []
      totalCount.value = res.data.total || 0
      totalPages.value = res.data.totalPages || 0
    }
  } catch (error) {
    console.error('加载非遗项目失败:', error)
    heritageList.value = []
  } finally {
    loading.value = false
  }
}


const handleSearch = () => {
  currentPage.value = 1
  loadHeritagePage()
}


const applyFilters = () => {
  currentPage.value = 1
  loadHeritagePage()
}

// 跳转页面
const goToPage = (page) => {
  currentPage.value = page
  loadHeritagePage()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}


const goToDetail = (id) => {
  router.push(`/detail/${id}`)
}

onMounted(() => {
  loadHeritagePage()
})
</script>

<style scoped>
.all-heritage {
  min-height: 100vh;
  background: #f5f5f5;
}


.page-nav {
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  position: sticky;
  top: 0;
  z-index: 100;
}

.nav-content {
  max-width: 1400px;
  margin: 0 auto;
  padding: 16px 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
}

.back-home {
  color: #dc2626;
  text-decoration: none;
  font-weight: 600;
  white-space: nowrap;
  transition: color 0.3s;
}

.back-home:hover {
  color: #b91c1c;
}

.page-nav h1 {
  margin: 0;
  font-size: 24px;
  color: #dc2626;
  white-space: nowrap;
}

.search-wrapper {
  display: flex;
  gap: 8px;
  flex: 1;
  max-width: 400px;
}

.search-wrapper input {
  flex: 1;
  padding: 10px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  transition: all 0.3s;
}

.search-wrapper input:focus {
  border-color: #dc2626;
  box-shadow: 0 0 0 3px rgba(220, 38, 38, 0.1);
}

.search-wrapper button {
  padding: 10px 24px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.search-wrapper button:hover {
  background: #b91c1c;
}


.filter-bar {
  background: #ffffff;
  padding: 16px 40px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  gap: 24px;
  flex-wrap: wrap;
  align-items: center;
  max-width: 1400px;
  margin: 0 auto;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  color: #666666;
  font-weight: 500;
}

.filter-group select {
  padding: 8px 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  background: #ffffff;
  cursor: pointer;
  outline: none;
  transition: all 0.3s;
}

.filter-group select:focus {
  border-color: #dc2626;
}


.content-container {
  max-width: 1400px;
  margin: 24px auto;
  padding: 0 40px;
  min-height: calc(100vh - 200px);
}

.loading {
  text-align: center;
  padding: 80px 20px;
  color: #999999;
  font-size: 16px;
}

.no-results {
  text-align: center;
  padding: 80px 20px;
  color: #999999;
}

.no-results-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.no-results p {
  font-size: 18px;
  color: #666666;
  margin: 0 0 8px 0;
}

.no-results small {
  font-size: 14px;
}

/* 卡片网格 */
.heritage-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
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
  box-shadow: 0 8px 24px rgba(220, 38, 38, 0.15);
}

.card-image {
  position: relative;
  height: 140px;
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
  top: 8px;
  right: 8px;
  padding: 3px 8px;
  border-radius: 3px;
  font-size: 11px;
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
  background: #2e7d32;
  color: #ffffff;
}

.level-tag.县级 {
  background: #0288d1;
  color: #ffffff;
}

.card-info {
  padding: 12px;
  text-align: left;
}

.card-info h3 {
  margin: 0 0 6px 0;
  font-size: 14px;
  color: #333333;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.category {
  margin: 0 0 6px 0;
  color: #dc2626;
  font-size: 12px;
  font-weight: 500;
}

.location {
  margin: 0 0 4px 0;
  color: #666666;
  font-size: 11px;
  display: flex;
  align-items: center;
  gap: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.protect-unit {
  margin: 0;
  color: #999999;
  font-size: 11px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}


.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 24px 0 40px;
}

.page-btn {
  padding: 10px 20px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  color: #333333;
  cursor: pointer;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 14px;
  color: #666666;
}


@media (max-width: 1400px) {
  .heritage-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1200px) {
  .heritage-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (max-width: 768px) {
  .nav-content {
    flex-direction: column;
    padding: 16px;
  }

  .search-wrapper {
    width: 100%;
    max-width: none;
  }

  .filter-bar {
    padding: 16px;
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group {
    justify-content: space-between;
  }

  .content-container {
    padding: 0 16px;
  }

  .heritage-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .card-image {
    height: 120px;
  }

  .card-info {
    padding: 10px;
  }

  .card-info h3 {
    font-size: 13px;
  }
}

@media (max-width: 480px) {
  .heritage-grid {
    grid-template-columns: 1fr;
  }

  .card-image {
    height: 160px;
  }
}
</style>
