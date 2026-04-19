<!-- src/views/AllComments.vue -->
<template>
  <div class="all-comments-page">
    <!-- 顶部导航 -->
    <div class="page-header">
      <button class="back-btn" @click="$router.back()">
        ← 返回
      </button>
      <h1>看看别人对非遗的态度</h1>
    </div>

    <div class="page-content">
      <!-- 发表评论入口按钮 -->
      <transition name="slide-fade">
        <div v-if="!showPublishSection" class="publish-entry">
          <button @click="showPublishSection = true" class="publish-entry-btn">
            💬 我要发表看法
          </button>
        </div>
      </transition>

      <!-- 发表评论区域 -->
      <transition name="slide-fade">
        <div v-if="showPublishSection" class="publish-section">
        <h3 class="section-title">💬 发表你的看法</h3>
        <div class="publish-form">
          <div class="form-row">
            <div class="heritage-selector">
              <input
                  v-model="heritageSearch"
                  @focus="showHeritageList = true"
                  @blur="hideHeritageList"
                  placeholder="搜索要评论的非遗项目..."
                  class="heritage-input"
              >
              <div v-if="showHeritageList && filteredHeritages.length > 0" class="heritage-dropdown">
                <div
                    v-for="h in filteredHeritages"
                    :key="h.id"
                    class="heritage-option"
                    @mousedown.prevent="selectHeritage(h)"
                >
                  <img :src="h.coverImage || '/default-heritage.jpg'" class="option-cover">
                  <div class="option-info">
                    <span class="option-name">{{ h.name }}</span>
                    <span class="option-level" :class="h.level">{{ h.level }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
          <div class="form-row" v-if="selectedHeritage">
            <span class="selected-heritage">
              评论项目：<strong>{{ selectedHeritage.name }}</strong>
              <button class="clear-btn" @click="selectedHeritage = null; heritageSearch = ''">×</button>
            </span>
          </div>
          <div class="form-row">
            <input v-model="commentForm.nickname" type="text" placeholder="昵称（选填）" class="nickname-input">
            <select v-model="commentForm.identity" class="identity-select">
              <option value="">选择身份</option>
              <option value="游客">游客</option>
              <option value="学生">学生</option>
              <option value="传承人">传承人</option>
              <option value="研究者">研究者</option>
            </select>
          </div>
          <textarea v-model="commentForm.content" placeholder="分享你对这项非遗的看法或感受..." rows="3"></textarea>
          <button @click="submitComment" :disabled="submitting || !selectedHeritage" class="submit-btn">
            {{ submitting ? '发布中...' : '发布评论' }}
          </button>
          <p v-if="commentError" class="error-msg">{{ commentError }}</p>
          <p v-if="commentSuccess" class="success-msg">{{ commentSuccess }}</p>
        </div>
        </div>
      </transition>

      <!-- 筛选栏 -->
      <div class="filter-bar">
        <select v-model="selectedCategory" class="filter-select">
          <option value="">全部分类</option>
          <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
        </select>
        <select v-model="selectedLevel" class="filter-select">
          <option value="">全部级别</option>
          <option value="国家级">国家级</option>
          <option value="省级">省级</option>
          <option value="市级">市级</option>
        </select>
        <span class="total-count">共 {{ filteredComments.length }} 条评论</span>
      </div>

      <!-- 评论列表 -->
      <div class="comments-list">
        <div v-if="filteredComments.length === 0" class="no-comments">
          <div class="no-comments-icon">💬</div>
          <p>暂无评论</p>
          <small>快来发表第一评论吧！</small>
        </div>

        <div
            v-for="comment in paginatedComments"
            :key="comment.id"
            class="comment-card"
        >
          <div class="comment-left">
            <router-link :to="`/detail/${comment.heritageId}`" class="heritage-link">
              <img
                  v-if="comment.heritageCover"
                  :src="comment.heritageCover"
                  :alt="comment.heritageName"
                  class="heritage-cover"
              >
              <div v-else class="heritage-cover-placeholder">
                🏛️
              </div>
              <div class="heritage-info">
                <span class="heritage-name">{{ comment.heritageName || '非遗项目' }}</span>
                <span class="heritage-level" :class="comment.heritageLevel">{{ comment.heritageLevel }}</span>
              </div>
            </router-link>
          </div>

          <div class="comment-right">
            <div class="comment-header">
              <span class="comment-nickname">{{ comment.nickname }}</span>
              <span v-if="comment.identity" class="comment-identity">{{ comment.identity }}</span>
              <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
            </div>
            <p class="comment-content">{{ comment.content }}</p>
            <div class="comment-footer">
              <button
                  @click="toggleLike(comment.id)"
                  :class="{ liked: likedComments.has(comment.id) }"
                  class="like-btn"
              >
                👍 {{ comment.likeCount || 0 }}
              </button>
              <router-link :to="`/detail/${comment.heritageId}`" class="view-detail">
                查看详情 →
              </router-link>
            </div>
          </div>
        </div>
      </div>

      <!-- 分页 -->
      <div v-if="totalPages > 1" class="pagination">
        <button
            @click="currentPage--"
            :disabled="currentPage === 1"
            class="page-btn"
        >
          上一页
        </button>
        <span class="page-info">{{ currentPage }} / {{ totalPages }}</span>
        <button
            @click="currentPage++"
            :disabled="currentPage === totalPages"
            class="page-btn"
        >
          下一页
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import axios from 'axios'

const comments = ref([])
const categories = ref([])
const selectedCategory = ref('')
const selectedLevel = ref('')
const currentPage = ref(1)
const pageSize = 10
const likedComments = ref(new Set())

// 发表评论相关
const showPublishSection = ref(false)
const heritages = ref([])
const heritageSearch = ref('')
const selectedHeritage = ref(null)
const showHeritageList = ref(false)
const commentForm = ref({
  nickname: '',
  identity: '',
  content: ''
})
const submitting = ref(false)
const commentError = ref('')
const commentSuccess = ref('')

// 获取设备ID
const getDeviceId = () => {
  let deviceId = localStorage.getItem('deviceId')
  if (!deviceId) {
    deviceId = 'device_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    localStorage.setItem('deviceId', deviceId)
  }
  return deviceId
}

// 加载评论
const loadComments = async () => {
  try {
    const res = await axios.get('/api/comment/list/all')
    if (res.data && res.data.length > 0) {
      comments.value = res.data
      // 提取分类
      const cats = [...new Set(res.data.map(c => c.heritageCategory).filter(Boolean))]
      categories.value = cats
    }
  } catch (err) {
    console.error('加载评论失败:', err)
  }
}

// 加载非遗列表
const loadHeritages = async () => {
  try {
    const res = await axios.get('/api/heritage/all')
    if (res.data && res.data.code === 200) {
      heritages.value = res.data.data || []
    }
  } catch (err) {
    console.error('加载非遗列表失败:', err)
  }
}

// 筛选非遗
const filteredHeritages = computed(() => {
  if (!heritageSearch.value.trim()) return heritages.value.slice(0, 10)
  const keyword = heritageSearch.value.toLowerCase()
  return heritages.value.filter(h =>
    h.name.toLowerCase().includes(keyword) ||
    (h.category && h.category.toLowerCase().includes(keyword))
  ).slice(0, 10)
})

// 选择非遗
const selectHeritage = (heritage) => {
  selectedHeritage.value = heritage
  heritageSearch.value = heritage.name
  showHeritageList.value = false
}

// 隐藏非遗列表
const hideHeritageList = () => {
  setTimeout(() => {
    showHeritageList.value = false
  }, 200)
}

// 发表评论
const submitComment = async () => {
  commentError.value = ''
  commentSuccess.value = ''

  if (!selectedHeritage.value) {
    commentError.value = '请选择要评论的非遗项目'
    return
  }

  if (!commentForm.value.content.trim()) {
    commentError.value = '请输入评论内容'
    return
  }

  submitting.value = true

  try {
    const res = await axios.post('/api/comment/add', {
      heritageId: selectedHeritage.value.id,
      nickname: commentForm.value.nickname || '匿名用户',
      identity: commentForm.value.identity,
      content: commentForm.value.content
    }, {
      headers: { 'X-Device-Id': getDeviceId() }
    })

    if (res.data.success) {
      commentSuccess.value = res.data.message || '评论已提交，等待管理员审核'
      commentForm.value.content = ''
      // 重置选择
      selectedHeritage.value = null
      heritageSearch.value = ''
      // 关闭发表区域
      showPublishSection.value = false
      setTimeout(() => { commentSuccess.value = '' }, 3000)
    } else {
      commentError.value = res.data.message || '评论失败'
    }
  } catch (err) {
    commentError.value = err.response?.data?.message || '发布失败，请稍后重试'
  } finally {
    submitting.value = false
  }
}

// 筛选后的评论
const filteredComments = computed(() => {
  let result = comments.value
  if (selectedCategory.value) {
    result = result.filter(c => c.heritageCategory === selectedCategory.value)
  }
  if (selectedLevel.value) {
    result = result.filter(c => c.heritageLevel === selectedLevel.value)
  }
  return result.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
})

// 分页
const totalPages = computed(() => Math.ceil(filteredComments.value.length / pageSize))
const paginatedComments = computed(() => {
  const start = (currentPage.value - 1) * pageSize
  return filteredComments.value.slice(start, start + pageSize)
})

// 点赞
const toggleLike = async (commentId) => {
  try {
    const res = await axios.post(`/api/comment/like/${commentId}`, {}, {
      headers: { 'X-Device-Id': getDeviceId() }
    })

    if (res.data.liked) {
      likedComments.value.add(commentId)
    } else {
      likedComments.value.delete(commentId)
    }

    // 更新点赞数
    const comment = comments.value.find(c => c.id === commentId)
    if (comment) {
      comment.likeCount = res.data.likeCount
    }
  } catch (err) {
    console.error('点赞失败:', err)
  }
}

// 时间格式化
const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'short',
    day: 'numeric',
    hour: '2-digit',
    minute: '2-digit'
  })
}

onMounted(() => {
  loadComments()
  loadHeritages()
})
</script>

<style scoped>
.all-comments-page {
  min-height: 100vh;
  background: #f5f5f5;
  color: #333333;
}

.page-header {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: #ffffff;
  padding: 60px 40px 40px;
  text-align: center;
}

.back-btn {
  position: absolute;
  left: 40px;
  top: 80px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.3);
  color: #ffffff;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.3);
}

.page-header h1 {
  font-size: 36px;
  margin: 0;
  font-weight: 700;
}

.page-content {
  max-width: 1000px;
  margin: 0 auto;
  padding: 40px 20px;
}

/* 过渡动画 */
.slide-fade-enter-active {
  transition: all 0.4s ease-out;
}

.slide-fade-leave-active {
  transition: all 0.3s cubic-bezier(1, 0.5, 0.8, 1);
}

.slide-fade-enter-from,
.slide-fade-leave-to {
  transform: translateY(-20px);
  opacity: 0;
}

/* 发表区域入口 */
.publish-entry {
  display: flex;
  justify-content: center;
  margin-bottom: 24px;
}

.publish-entry-btn {
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: #ffffff;
  border: none;
  padding: 16px 40px;
  border-radius: 50px;
  cursor: pointer;
  font-size: 16px;
  font-weight: 600;
  box-shadow: 0 4px 16px rgba(220, 38, 38, 0.3);
  transition: all 0.3s;
}

.publish-entry-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 24px rgba(220, 38, 38, 0.4);
}

/* 发表区域 */
.publish-section {
  background: #ffffff;
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.section-title {
  font-size: 18px;
  color: #333;
  margin: 0 0 20px 0;
  font-weight: 600;
}

.publish-form {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.form-row {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
}

/* 非遗选择器 */
.heritage-selector {
  position: relative;
  width: 100%;
}

.heritage-input {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
}

.heritage-input:focus {
  border-color: #dc2626;
}

.heritage-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.12);
  max-height: 300px;
  overflow-y: auto;
  z-index: 100;
  margin-top: 4px;
}

.heritage-option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.2s;
}

.heritage-option:hover {
  background: #fef2f2;
}

.option-cover {
  width: 50px;
  height: 40px;
  object-fit: cover;
  border-radius: 4px;
  background: #f5f5f5;
}

.option-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.option-name {
  font-size: 14px;
  color: #333;
  font-weight: 500;
}

.option-level {
  font-size: 11px;
  padding: 2px 6px;
  border-radius: 3px;
  width: fit-content;
}

.option-level.国家级 { background: #dc2626; color: #fff; }
.option-level.省级 { background: #ea580c; color: #fff; }
.option-level.市级 { background: #2e7d32; color: #fff; }

.selected-heritage {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  background: #fef2f2;
  border-radius: 6px;
  font-size: 14px;
  color: #333;
}

.selected-heritage strong {
  color: #dc2626;
}

.clear-btn {
  background: none;
  border: none;
  color: #999;
  font-size: 18px;
  cursor: pointer;
  padding: 0 4px;
}

.clear-btn:hover {
  color: #dc2626;
}

.nickname-input {
  flex: 1;
  min-width: 150px;
  padding: 12px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
}

.nickname-input:focus {
  border-color: #dc2626;
}

.identity-select {
  padding: 12px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  min-width: 140px;
}

.identity-select:focus {
  border-color: #dc2626;
}

.publish-form textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  resize: vertical;
  font-family: inherit;
  outline: none;
}

.publish-form textarea:focus {
  border-color: #dc2626;
}

.submit-btn {
  background: #dc2626;
  color: #fff;
  border: none;
  padding: 12px 32px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 15px;
  font-weight: 600;
  align-self: flex-start;
  transition: all 0.3s;
}

.submit-btn:hover:not(:disabled) {
  background: #b91c1c;
  transform: translateY(-2px);
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.error-msg {
  color: #dc2626;
  font-size: 13px;
  margin: 0;
}

.success-msg {
  color: #16a34a;
  font-size: 13px;
  margin: 0;
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  gap: 16px;
  align-items: center;
  margin-bottom: 24px;
  background: #ffffff;
  padding: 16px 20px;
  border-radius: 12px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.filter-select {
  padding: 10px 16px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  outline: none;
  cursor: pointer;
}

.filter-select:focus {
  border-color: #dc2626;
}

.total-count {
  margin-left: auto;
  color: #666666;
  font-size: 14px;
}

/* 评论列表 */
.comments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.no-comments {
  text-align: center;
  padding: 60px 20px;
  background: #ffffff;
  border-radius: 12px;
}

.no-comments-icon {
  font-size: 64px;
  margin-bottom: 16px;
}

.no-comments p {
  font-size: 18px;
  color: #333;
  margin: 0 0 8px;
}

.no-comments small {
  color: #999;
}

.comment-card {
  display: flex;
  gap: 20px;
  background: #ffffff;
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
  transition: all 0.3s;
}

.comment-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
}

/* 左侧非遗信息 */
.comment-left {
  width: 180px;
  flex-shrink: 0;
}

.heritage-link {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-decoration: none;
  transition: all 0.3s;
}

.heritage-link:hover {
  transform: translateY(-4px);
}

.heritage-cover {
  width: 160px;
  height: 120px;
  object-fit: cover;
  border-radius: 8px;
  background: #f5f5f5;
}

.heritage-cover-placeholder {
  width: 160px;
  height: 120px;
  background: #fef2f2;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 48px;
}

.heritage-info {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  margin-top: 10px;
}

.heritage-name {
  font-size: 14px;
  color: #333;
  font-weight: 600;
  text-align: center;
}

.heritage-level {
  padding: 2px 10px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 600;
  color: #ffffff;
}

.heritage-level.国家级 { background: #dc2626; }
.heritage-level.省级 { background: #ea580c; }
.heritage-level.市级 { background: #2e7d32; }
.heritage-level.县级 { background: #0288d1; }

/* 右侧评论内容 */
.comment-right {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  flex-wrap: wrap;
}

.comment-nickname {
  font-weight: 600;
  color: #333;
  font-size: 15px;
}

.comment-identity {
  padding: 2px 10px;
  background: #fef3c7;
  color: #92400e;
  border-radius: 4px;
  font-size: 12px;
}

.comment-time {
  color: #999;
  font-size: 12px;
  margin-left: auto;
}

.comment-content {
  color: #444;
  line-height: 1.7;
  margin: 0 0 16px;
  font-size: 15px;
}

.comment-footer {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-top: auto;
}

.like-btn {
  background: #f5f5f5;
  border: none;
  padding: 8px 14px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 13px;
  color: #666;
  transition: all 0.2s;
}

.like-btn:hover {
  background: #fee2e2;
}

.like-btn.liked {
  background: #fee2e2;
  color: #dc2626;
}

.view-detail {
  color: #dc2626;
  text-decoration: none;
  font-size: 13px;
  font-weight: 500;
  transition: all 0.2s;
}

.view-detail:hover {
  color: #b91c1c;
}

/* 分页 */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  margin-top: 32px;
}

.page-btn {
  padding: 10px 24px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  color: #666;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  border-color: #dc2626;
  color: #dc2626;
}

.page-btn:disabled {
  background: #f5f5f5;
  color: #999;
  cursor: not-allowed;
}

.page-info {
  color: #666;
  font-size: 14px;
}

/* 响应式 */
@media (max-width: 768px) {
  .page-header {
    padding: 50px 20px 30px;
  }

  .page-header h1 {
    font-size: 24px;
  }

  .back-btn {
    position: static;
    margin-bottom: 16px;
  }

  .publish-section {
    padding: 16px;
  }

  .form-row {
    flex-direction: column;
  }

  .nickname-input {
    width: 100%;
  }

  .identity-select {
    width: 100%;
  }

  .submit-btn {
    width: 100%;
  }

  .filter-bar {
    flex-wrap: wrap;
  }

  .total-count {
    width: 100%;
    text-align: center;
    margin-left: 0;
    margin-top: 8px;
  }

  .comment-card {
    flex-direction: column;
  }

  .comment-left {
    width: 100%;
  }

  .heritage-link {
    flex-direction: row;
    gap: 16px;
  }

  .heritage-cover,
  .heritage-cover-placeholder {
    width: 80px;
    height: 60px;
  }

  .heritage-cover-placeholder {
    font-size: 24px;
  }

  .heritage-info {
    align-items: flex-start;
    margin-top: 0;
  }

  .comment-time {
    margin-left: 0;
  }
}
</style>
