<!-- src/views/Detail.vue -->
<template>
  <div class="detail-page" v-if="heritage">
    <div class="hero-banner" :style="bannerStyle">
      <div class="overlay"></div>
      <div class="content">
        <span class="category-tag">{{ heritage.category }}</span>
        <h1>{{ heritage.name }}</h1>
        <div class="meta">
          <span class="level-badge" :class="heritage.level">{{ heritage.level }}</span>
          <span class="location">📍 {{ heritage.province?.provinceName }} · {{ heritage.declarationArea }}</span>
        </div>
      </div>
    </div>

    <div class="main-content">
      <div class="left-column">
        <section class="section">
          <h2>项目简介</h2>
          <p class="description">{{ heritage.description }}</p>
        </section>

        <section class="section" v-if="heritage.history">
          <h2>历史渊源</h2>
          <p>{{ heritage.history }}</p>
        </section>

        <section class="section" v-if="heritage.inheritance">
          <h2>传承情况</h2>
          <p>{{ heritage.inheritance }}</p>
        </section>

        <section class="section" v-if="heritage.inheritors?.length">
          <h2>代表性传承人</h2>
          <div class="inheritors-grid">
            <div
                v-for="inheritor in heritage.inheritors"
                :key="inheritor.id"
                class="inheritor-card"
            >
              <img :src="inheritor.photoUrl || '/default-avatar.jpg'" :alt="inheritor.name">
              <div class="info">
                <h4>{{ inheritor.name }}</h4>
                <p>{{ inheritor.title }}</p>
                <span class="birth">{{ inheritor.birthYear }}年出生</span>
              </div>
            </div>
          </div>
        </section>
      </div>

      <div class="right-column">
        <div class="info-card">
          <h3>项目信息</h3>
          <div class="info-row">
            <span>保护单位</span>
            <p>{{ heritage.protectUnit || '暂无信息' }}</p>
          </div>
          <div class="info-row">
            <span>申报批次</span>
            <p>{{ heritage.batchNo || '暂无信息' }}</p>
          </div>
          <div class="info-row">
            <span>所属类别</span>
            <p>{{ heritage.category }}</p>
          </div>
        </div>

        <div class="gallery-card" v-if="galleryList.length">
          <h3>图集</h3>
          <div class="gallery-grid">
            <img
                v-for="(img, index) in galleryList"
                :key="index"
                :src="img"
                @click="openGallery(index)"
            >
          </div>
        </div>
      </div>
    </div>


    <div class="comments-section">
      <h2 class="comments-title">💬 看看别人对非遗的态度</h2>
      

      <div class="comment-form">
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
        <button @click="submitComment" :disabled="submitting" class="submit-btn">
          {{ submitting ? '发布中...' : '发布评论' }}
        </button>
        <p v-if="commentError" class="error-msg">{{ commentError }}</p>
        <p v-if="commentSuccess" class="success-msg">{{ commentSuccess }}</p>
      </div>


      <div class="comments-list">
        <div v-if="comments.length === 0" class="no-comments">
          还没有评论，来做第一个评论者吧！
        </div>
        <div v-for="comment in comments" :key="comment.id" class="comment-item">
          <div class="comment-header">
            <span class="comment-nickname">{{ comment.nickname }}</span>
            <span v-if="comment.identity" class="comment-identity">{{ comment.identity }}</span>
            <span class="comment-time">{{ formatTime(comment.createTime) }}</span>
          </div>
          <p class="comment-content">{{ comment.content }}</p>
          <div class="comment-actions">
            <button @click="toggleLike(comment.id)" :class="{ liked: likedComments.has(comment.id) }" class="like-btn">
              👍 {{ comment.likeCount || 0 }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <button class="back-btn" @click="$router.back()">
      ← 返回地图
    </button>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { heritageApi } from '../api/heritage'
import axios from 'axios'

const props = defineProps({
  id: {
    type: String,
    required: true
  }
})

const heritage = ref(null)


const comments = ref([])
const commentForm = ref({
  nickname: '',
  identity: '',
  content: ''
})
const submitting = ref(false)
const commentError = ref('')
const commentSuccess = ref('')
const likedComments = ref(new Set())


const getDeviceId = () => {
  let deviceId = localStorage.getItem('deviceId')
  if (!deviceId) {
    deviceId = 'device_' + Date.now() + '_' + Math.random().toString(36).substr(2, 9)
    localStorage.setItem('deviceId', deviceId)
  }
  return deviceId
}

const bannerStyle = computed(() => ({
  backgroundImage: `url(${heritage.value?.coverImage || '/default-banner.jpg'})`
}))

const galleryList = computed(() => {
  if (!heritage.value?.gallery) return []
  try {
    return JSON.parse(heritage.value.gallery)
  } catch {
    return []
  }
})

onMounted(async () => {
  const res = await heritageApi.getHeritageDetail(props.id)
  if (res.code === 200) {
    heritage.value = res.data
    document.title = `${res.data.name} - 中国非物质文化遗产`
  }
  await loadComments()
})

const loadComments = async () => {
  try {
    const res = await axios.get(`/api/comment/list/${props.id}`)
    comments.value = res.data || []
  } catch (err) {
    console.error('加载评论失败:', err)
  }
}

const submitComment = async () => {
  commentError.value = ''
  commentSuccess.value = ''
  
  if (!commentForm.value.content.trim()) {
    commentError.value = '请输入评论内容'
    return
  }
  
  submitting.value = true
  
  try {
    const res = await axios.post('/api/comment/add', {
      heritageId: parseInt(props.id),
      nickname: commentForm.value.nickname || '匿名用户',
      identity: commentForm.value.identity,
      content: commentForm.value.content
    }, {
      headers: { 'X-Device-Id': getDeviceId() }
    })
    
    if (res.data.success) {
      commentSuccess.value = res.data.message
      commentForm.value.content = ''
      await loadComments()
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
    

    const comment = comments.value.find(c => c.id === commentId)
    if (comment) {
      comment.likeCount = res.data.likeCount
    }
  } catch (err) {
    console.error('点赞失败:', err)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleDateString('zh-CN', { year: 'numeric', month: 'short', day: 'numeric' })
}

const openGallery = (index) => {
  console.log('打开图集', index)
}
</script>

<style scoped>
.detail-page {
  min-height: 100vh;
  background: #f5f5f5;
  color: #333333;
}

.hero-banner {
  height: 400px;
  background-size: cover;
  background-position: center;
  position: relative;
  display: flex;
  align-items: flex-end;
}

.overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(to top, rgba(255, 255, 255, 0.95) 0%, transparent 60%, rgba(0,0,0,0.3) 100%);
}

.content {
  position: relative;
  z-index: 1;
  padding: 40px 10%;
  width: 100%;
}

.category-tag {
  display: inline-block;
  padding: 6px 16px;
  background: #dc2626;
  color: #ffffff;
  border-radius: 4px;
  font-size: 14px;
  margin-bottom: 16px;
}

.content h1 {
  font-size: 42px;
  margin: 0 0 20px 0;
  font-weight: 700;
  color: #333333;
  text-shadow: 0 2px 10px rgba(0,0,0,0.1);
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.meta {
  display: flex;
  align-items: center;
  gap: 20px;
}

.level-badge {
  padding: 6px 16px;
  border-radius: 4px;
  font-size: 14px;
  font-weight: 600;
}

.level-badge.国家级 {
  background: #dc2626;
  color: #ffffff;
}

.level-badge.省级 {
  background: #ea580c;
  color: #ffffff;
}

.level-badge.市级 {
  background: #f97316;
  color: #ffffff;
}

.location {
  color: #666666;
  font-size: 16px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.main-content {
  display: grid;
  grid-template-columns: 2fr 1fr;
  gap: 40px;
  padding: 40px 10%;
  max-width: 1400px;
  margin: 0 auto;
}

.section {
  margin-bottom: 40px;
}

.section h2 {
  font-size: 24px;
  color: #dc2626;
  margin-bottom: 20px;
  padding-bottom: 12px;
  border-bottom: 2px solid #dc2626;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
  font-weight: 600;
}

.section p {
  line-height: 1.8;
  color: #333333;
  font-size: 16px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.description {
  font-size: 18px !important;
  line-height: 1.9 !important;
}

.inheritors-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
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
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.15);
}

.inheritor-card img {
  width: 100%;
  height: 200px;
  object-fit: cover;
  background: #f5f5f5;
}

.inheritor-card .info {
  padding: 16px;
  background: #fafafa;
}

.inheritor-card h4 {
  margin: 0 0 8px 0;
  color: #333333;
  font-size: 16px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.inheritor-card p {
  margin: 0 0 8px 0;
  color: #666666;
  font-size: 14px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.birth {
  font-size: 12px;
  color: #999999;
}

.right-column {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.info-card, .gallery-card {
  background: #ffffff;
  border-radius: 8px;
  padding: 24px;
  border: 1px solid #e5e7eb;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.06);
}

.info-card h3, .gallery-card h3 {
  margin: 0 0 20px 0;
  color: #dc2626;
  font-size: 18px;
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
  padding-bottom: 12px;
  border-bottom: 2px solid #dc2626;
}

.info-row {
  margin-bottom: 20px;
}

.info-row span {
  display: block;
  color: #999999;
  font-size: 13px;
  margin-bottom: 6px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
}

.info-row p {
  margin: 0;
  color: #333333;
  font-size: 15px;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.gallery-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 8px;
}

.gallery-grid img {
  width: 100%;
  height: 100px;
  object-fit: cover;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.3s;
  background: #f5f5f5;
}

.gallery-grid img:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}


.comments-section {
  max-width: 900px;
  margin: 40px auto;
  padding: 0 20px;
}

.comments-title {
  font-size: 24px;
  color: #333;
  margin-bottom: 24px;
  padding-bottom: 12px;
  border-bottom: 2px solid #dc2626;
}

.comment-form {
  background: #fff;
  padding: 20px;
  border-radius: 12px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.08);
  margin-bottom: 24px;
}

.form-row {
  display: flex;
  gap: 12px;
  margin-bottom: 12px;
}

.nickname-input, .identity-select {
  padding: 10px 14px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
}

.nickname-input {
  flex: 1;
}

.identity-select {
  width: 140px;
}

.comment-form textarea {
  width: 100%;
  padding: 12px;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  resize: vertical;
  font-family: inherit;
  margin-bottom: 12px;
}

.comment-form textarea:focus {
  outline: none;
  border-color: #dc2626;
}

.submit-btn {
  background: #dc2626;
  color: #fff;
  border: none;
  padding: 10px 24px;
  border-radius: 6px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 600;
}

.submit-btn:hover:not(:disabled) {
  background: #b91c1c;
}

.submit-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.error-msg {
  color: #dc2626;
  font-size: 13px;
  margin-top: 8px;
}

.success-msg {
  color: #16a34a;
  font-size: 13px;
  margin-top: 8px;
}

.comments-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.no-comments {
  text-align: center;
  padding: 40px;
  color: #999;
  background: #fff;
  border-radius: 12px;
}

.comment-item {
  background: #fff;
  padding: 16px;
  border-radius: 10px;
  box-shadow: 0 1px 6px rgba(0, 0, 0, 0.06);
}

.comment-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.comment-nickname {
  font-weight: 600;
  color: #333;
}

.comment-identity {
  padding: 2px 8px;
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
  line-height: 1.6;
  margin-bottom: 10px;
}

.comment-actions {
  display: flex;
  gap: 12px;
}

.like-btn {
  background: #f5f5f5;
  border: none;
  padding: 6px 12px;
  border-radius: 4px;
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

.back-btn {
  position: fixed;
  top: 80px;
  left: 40px;
  padding: 12px 24px;
  background: #ffffff;
  border: 1px solid #e5e7eb;
  color: #333333;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  z-index: 100;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  font-weight: 600;
  font-family: 'Microsoft YaHei, 微软雅黑, Arial, sans-serif';
}

.back-btn:hover {
  background: #dc2626;
  color: #ffffff;
  border-color: #dc2626;
  transform: translateX(-4px);
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.3);
}

@media (max-width: 1024px) {
  .main-content {
    grid-template-columns: 1fr;
    gap: 24px;
  }

  .content h1 {
    font-size: 32px;
  }

  .back-btn {
    top: 80px;
    left: 20px;
  }
}

@media (max-width: 768px) {
  /* Hero banner */
  .hero-banner {
    height: 300px;
  }

  .content {
    padding: 24px 20px;
  }

  .category-tag {
    font-size: 12px;
    padding: 4px 12px;
    margin-bottom: 12px;
  }

  .content h1 {
    font-size: 28px;
    margin-bottom: 16px;
  }

  .meta {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .location {
    font-size: 14px;
  }

  .level-badge {
    padding: 4px 12px;
    font-size: 12px;
  }


  .main-content {
    padding: 24px 20px;
    gap: 24px;
  }

  .section {
    margin-bottom: 32px;
  }

  .section h2 {
    font-size: 20px;
    margin-bottom: 16px;
    padding-bottom: 10px;
  }

  .section p {
    font-size: 15px;
    line-height: 1.7;
  }

  .description {
    font-size: 16px !important;
    line-height: 1.7 !important;
  }


  .inheritors-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }

  .inheritor-card img {
    height: 180px;
  }

  .inheritor-card .info {
    padding: 12px;
  }

  .inheritor-card h4 {
    font-size: 15px;
  }

  .inheritor-card p {
    font-size: 13px;
  }


  .info-card, .gallery-card {
    padding: 20px;
  }

  .info-card h3, .gallery-card h3 {
    font-size: 16px;
    margin-bottom: 16px;
    padding-bottom: 10px;
  }

  .info-row {
    margin-bottom: 16px;
  }

  .info-row span {
    font-size: 12px;
  }

  .info-row p {
    font-size: 14px;
  }


  .gallery-grid {
    grid-template-columns: repeat(3, 1fr);
  }

  .gallery-grid img {
    height: 80px;
  }


  .back-btn {
    top: 20px;
    left: 16px;
    padding: 10px 20px;
    font-size: 13px;
  }
}

@media (max-width: 480px) {

  .hero-banner {
    height: 240px;
  }

  .content {
    padding: 20px 16px;
  }

  .content h1 {
    font-size: 24px;
  }

  .category-tag {
    font-size: 11px;
    padding: 3px 10px;
  }

  .main-content {
    padding: 20px 16px;
  }

  .section h2 {
    font-size: 18px;
  }

  .section p {
    font-size: 14px;
    line-height: 1.6;
  }

  .description {
    font-size: 15px !important;
  }

  .inheritor-card img {
    height: 160px;
  }

  .info-card, .gallery-card {
    padding: 16px;
  }

  .gallery-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 6px;
  }

  .gallery-grid img {
    height: 70px;
  }

  .back-btn {
    top: 16px;
    left: 12px;
    padding: 8px 16px;
    font-size: 12px;
  }
}
</style>
