<template>
  <div class="all-inheritors">

    <nav class="page-nav">
      <div class="nav-content">
        <a href="/" class="back-home">← 返回首页</a>
        <h1>所有传承人</h1>
        <div class="search-wrapper">
          <input
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            placeholder="搜索传承人..."
            type="text"
          >
          <button @click="handleSearch">搜索</button>
        </div>
      </div>
    </nav>


    <div class="filter-bar">
      <div class="filter-group">
        <label>性别：</label>
        <select v-model="filters.gender" @change="applyFilters">
          <option value="">全部</option>
          <option value="男">男</option>
          <option value="女">女</option>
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
      <div v-else-if="inheritorList.length === 0" class="no-results">
        <div class="no-results-icon">👨‍🎨</div>
        <p>暂无数据</p>
        <small>尝试调整筛选条件</small>
      </div>
      <div v-else class="inheritor-grid">
        <div
          v-for="item in inheritorList"
          :key="item.id"
          class="inheritor-card"
        >
          <div class="card-photo">
            <img :src="item.photoUrl || '/default-avatar.jpg'" :alt="item.name">
            <span class="gender-badge" :class="item.gender">{{ item.gender }}</span>
          </div>
          <div class="card-info">
            <h3>{{ item.name }}</h3>
            <p class="title">{{ item.title }}</p>
            <p class="category">{{ item.category }}</p>
            <p class="project-name">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                <circle cx="12" cy="10" r="3"></circle>
              </svg>
              {{ item.projectName }}
            </p>
            <p class="location">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 10c0 7-9 13-9 13s-9-6-9-13a9 9 0 0 1 18 0z"></path>
                <circle cx="12" cy="10" r="3"></circle>
              </svg>
              {{ item.declarationArea }}
            </p>
            <p class="details">
              {{ item.nation }} · {{ item.birthYear }}年
            </p>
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
import { inheritorApi } from '../api/inheritor'

const inheritorList = ref([])
const searchKeyword = ref('')
const loading = ref(false)
const currentPage = ref(1)
const pageSize = 12
const totalCount = ref(0)
const totalPages = ref(0)

const filters = ref({
  gender: '',
  category: ''
})


const loadInheritorPage = async () => {
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      pageSize: pageSize,
      gender: filters.value.gender || null,
      category: filters.value.category || null,
      keyword: searchKeyword.value.trim() || null
    }
    const res = await inheritorApi.selectPage(params)
    if (res.code === 200 && res.data) {
      inheritorList.value = res.data.list || []
      totalCount.value = res.data.total || 0
      totalPages.value = res.data.totalPages || 0
    }
  } catch (error) {
    console.error('加载传承人失败:', error)
    inheritorList.value = []
  } finally {
    loading.value = false
  }
}


const handleSearch = () => {
  currentPage.value = 1
  loadInheritorPage()
}

// 应用筛选
const applyFilters = () => {
  currentPage.value = 1
  loadInheritorPage()
}


const goToPage = (page) => {
  currentPage.value = page
  loadInheritorPage()
  window.scrollTo({ top: 0, behavior: 'smooth' })
}

onMounted(() => {
  loadInheritorPage()
})
</script>

<style scoped>
.all-inheritors {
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

/* 筛选栏 */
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


.inheritor-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.inheritor-card {
  background: #ffffff;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  transition: all 0.3s;
}

.inheritor-card:hover {
  transform: translateY(-4px);
  border-color: #dc2626;
  box-shadow: 0 8px 24px rgba(220, 38, 38, 0.15);
}

.card-photo {
  position: relative;
  height: 140px;
  overflow: hidden;
  background: #f5f5f5;
}

.card-photo img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s;
}

.inheritor-card:hover .card-photo img {
  transform: scale(1.05);
}

.gender-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  padding: 3px 8px;
  border-radius: 3px;
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
}

.gender-badge.男 {
  background: #2563eb;
}

.gender-badge.女 {
  background: #ec4899;
}

.card-info {
  padding: 12px;
  text-align: left;
}

.card-info h3 {
  margin: 0 0 4px 0;
  font-size: 14px;
  color: #333333;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.title {
  margin: 0 0 4px 0;
  color: #dc2626;
  font-size: 12px;
  font-weight: 600;
}

.category {
  margin: 0 0 4px 0;
  color: #666666;
  font-size: 11px;
}

.project-name {
  margin: 0 0 4px 0;
  color: #333333;
  font-size: 11px;
  display: flex;
  align-items: center;
  gap: 4px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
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

.details {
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
  .inheritor-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 1200px) {
  .inheritor-grid {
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

  .inheritor-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .card-photo {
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
  .inheritor-grid {
    grid-template-columns: 1fr;
  }

  .card-photo {
    height: 160px;
  }
}
</style>
