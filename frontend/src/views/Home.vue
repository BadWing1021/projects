<!-- src/views/Home.vue -->
<template>
  <div class="home">

    <nav class="global-nav" :class="{ 'nav-transparent': currentSection <= 1 }">
      <div class="global-nav-content">
        <div class="global-nav-logo">中国非物质文化遗产</div>
        <div class="global-nav-links">
          <a
              v-for="(section, index) in sections"
              :key="index"
              href="#"
              class="global-nav-link"
              :class="{ active: currentSection === index }"
              @click.prevent="goToSection(index)"
          >
            {{ section.title }}
          </a>
          <a href="/all-heritage" class="global-nav-link">所有非遗项目</a>
          <a href="/all-inheritors" class="global-nav-link">看看传承人</a>
          <a href="/all-comments" class="global-nav-link">看看评论</a>
          <a href="#" class="global-nav-link ai-nav-link" @click.prevent="toggleAiChat">
            <span class="ai-icon">🤖</span> AI问答
          </a>
          <a href="#" class="global-nav-link" @click.prevent="goToAdmin">后台管理</a>
        </div>
      </div>
    </nav>


    <div
        class="fullpage-container"
        @wheel="handleWheel"
        @touchstart="handleTouchStart"
        @touchmove="handleTouchMove"
        @touchend="handleTouchEnd"
        ref="containerRef"
    >
      <div
          class="fullpage-slides"
          :style="{ transform: `translateY(-${currentSection * 100}%)` }"
      >

        <section class="slide hero-slide">
    
          <div class="hero-background">
            <transition-group name="bg-fade">
              <div
                  v-for="(bg, index) in bgImages"
                  :key="bg"
                  v-show="currentBgIndex === index"
                  class="bg-image"
                  :style="{ backgroundImage: `url(${bg})` }"
              ></div>
            </transition-group>
            <div class="bg-overlay"></div>
          </div>

          <div class="slide-content">
            <h1 class="title">中国非物质文化遗产</h1>
            <p class="subtitle">探索千年传承的文化瑰宝，感受中华文明的博大精深</p>
            <div class="search-box">
              <div class="search-input-wrapper">
                <input
                    v-model="searchKeyword"
                    @keyup.enter="handleSearch"
                    @focus="showSearchResults = searchResults.length > 0"
                    placeholder="搜索非遗项目、传承人、地区..."
                    type="text"
                >
                <button @click="handleSearch">
                  <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="11" cy="11" r="8"></circle>
                    <path d="m21 21-4.35-4.35"></path>
                  </svg>
                </button>
              </div>
            </div>


            <div v-if="showSearchResults && searchResults.length > 0" class="search-results-popup">
              <div class="search-results-header">
                <span>找到 {{ searchResults.length }} 条结果</span>
                <span class="close-btn" @click="closeSearchResults">✕</span>
              </div>
              <div class="search-results-list">
                <div
                    v-for="item in searchResults"
                    :key="item.id"
                    class="search-result-item"
                    @click="goToSearchResult(item.id)"
                >
                  <div class="result-image" v-if="item.coverImage">
                    <img :src="item.coverImage" :alt="item.name">
                  </div>
                  <div class="result-info">
                    <h4>{{ item.name }}</h4>
                    <p class="result-category">{{ item.category }}</p>
                    <p class="result-location">
                      <span class="level-badge" :class="item.level">{{ item.level }}</span>
                      {{ item.declarationArea || item.province?.provinceName }}
                    </p>
                  </div>
                </div>
              </div>
            </div>


            <div v-if="showSearchResults && searchResults.length === 0" class="search-results-popup no-results">
              <div class="no-results-content">
                <div class="no-results-icon">🔍</div>
                <p>未找到相关结果</p>
                <small>尝试使用其他关键词搜索</small>
              </div>
            </div>
            <div class="scroll-hint">
              <span>向下滚动探索</span>
              <div class="scroll-arrow"></div>
            </div>
          </div>
        </section>


        <section class="slide map-slide">
          <div class="slide-content">
            <h2 class="section-title">非遗地图分布</h2>
            <p class="section-subtitle">全国34个省级行政区非遗项目一览</p>
            <div class="map-wrapper">
              <ChinaMap />

              <div class="map-footer">
                <span class="filing-icon">©</span>
                <span class="filing-number">2026 Amap - GS(2025)5996</span>
              </div>
            </div>
          </div>
        </section>


        <section class="slide cards-slide">
          <div class="slide-content">
            <h2 class="section-title">精选非遗项目</h2>
            <p class="section-subtitle">感受中华文化的独特魅力</p>
            <div class="heritage-cards">
              <div
                  v-for="item in featuredHeritage"
                  :key="item.id"
                  class="heritage-card"
                  @click="goToDetail(item.id)"
              >
                <div class="card-image">
                  <img :src="item.coverImage || '/default-heritage.jpg'" :alt="item.name">
                  <span class="level-tag" :class="item.level">{{ item.level }}</span>

                  <button
                    class="ask-inheritor-btn"
                    @click.stop="openAiChat(item)"
                    title="问问传承人"
                  >
                    👨‍🎨 问问传承人
                  </button>
                </div>
                <div class="card-info">
                  <h3>{{ item.name }}</h3>
                  <p class="category">{{ item.category }}</p>
                  <p class="location">{{ item.province?.provinceName }}</p>
                </div>
              </div>
            </div>
          </div>
        </section>


        <section class="slide stats-slide">
          <div class="slide-content">
            <h2 class="section-title">非遗数据概览</h2>
            <p class="section-subtitle">数字见证文化传承的力量</p>
            <div class="stats-grid">
              <div class="stat-card clickable" @click="goToAllHeritage">
                <div class="stat-icon">📜</div>
                <div class="stat-number">{{ statsData.nationalHeritage || 0 }}</div>
                <div class="stat-label">国家级非遗项目</div>
                <div class="stat-hint">点击查看全部 →</div>
              </div>
              <div class="stat-card clickable" @click="goToAllInheritors">
                <div class="stat-icon">👨‍🎨</div>
                <div class="stat-number">{{ statsData.nationalInheritors || 0 }}</div>
                <div class="stat-label">国家级传承人</div>
                <div class="stat-hint">点击查看全部 →</div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">🗺️</div>
                <div class="stat-number">{{ statsData.provinces || 0 }}</div>
                <div class="stat-label">省级行政区</div>
              </div>
              <div class="stat-card">
                <div class="stat-icon">🏛️</div>
                <div class="stat-number">{{ statsData.categories || 0 }}</div>
                <div class="stat-label">非遗类别</div>
              </div>
            </div>
          </div>
        </section>
      </div>


      <div class="page-indicators">
        <div
            v-for="(section, index) in sections"
            :key="index"
            class="indicator"
            :class="{ active: currentSection === index }"
            @click="goToSection(index)"
        >
          <span class="indicator-number">{{ index + 1 }}</span>
        </div>
      </div>
    </div>


    <footer class="home-footer">
      <p class="footer-text">© 2024 中国非物质文化遗产 | 版权所有</p>
      <!-- 不显眼的管理入口 -->
      <a href="/login" class="admin-link" title="管理员登录">Admin</a>
    </footer>


    <div class="ai-float-button" @click="toggleAiChat" :class="{ 'has-new': hasNewMessage }">
      <span class="ai-float-icon">🤖</span>
      <span class="ai-float-text">AI助手</span>
    </div>

    <!-- AI聊天窗口 -->
    <Transition name="slide-up">
      <div v-if="showAiChat" class="ai-chat-widget">
        <div class="ai-chat-header">
          <div class="ai-chat-title">
            <span class="ai-chat-avatar">🤖</span>
            <span>非遗知识问答助手</span>
          </div>
          <button class="ai-chat-close" @click="showAiChat = false">×</button>
        </div>

        <div class="ai-chat-messages" ref="aiMessagesContainer">

          <div v-if="aiMessages.length === 0" class="ai-welcome">
            <div class="ai-welcome-icon">🎋</div>
            <p>您好！我是非遗知识问答助手</p>
            <p class="ai-welcome-hint">可以问我关于非遗项目的问题：</p>
            <div class="ai-suggestions">
              <span @click="sendAiMessage('北京有哪些国家级非遗项目？')">北京有哪些国家级非遗？</span>
              <span @click="sendAiMessage('昆曲的传承历史是怎样的？')">昆曲的传承历史</span>
              <span @click="sendAiMessage('四川有哪些著名的非遗项目？')">四川有哪些非遗？</span>
            </div>
          </div>

          <!-- 消息列表 -->
          <div
            v-for="(msg, index) in aiMessages"
            :key="index"
            class="ai-message"
            :class="msg.role"
          >
            <div class="ai-message-avatar">
              {{ msg.role === 'user' ? '👤' : '🤖' }}
            </div>
            <div class="ai-message-content">
              <div class="ai-message-text" v-html="formatAiMessage(msg.content)"></div>

              <div v-if="msg.references && msg.references.length > 0" class="ai-references">
                <div class="ai-references-title">
                  <span>📚</span> 相关非遗项目
                </div>
                <router-link
                  v-for="ref in msg.references"
                  :key="ref.id"
                  :to="`/detail/${ref.id}`"
                  class="ai-reference-item"
                >
                  <span class="ai-ref-badge" :class="ref.level">{{ ref.level }}</span>
                  <span class="ai-ref-name">{{ ref.name }}</span>
                  <span class="ai-ref-arrow">→</span>
                </router-link>
              </div>
            </div>
          </div>


          <div v-if="aiLoading" class="ai-message bot">
            <div class="ai-message-avatar">🤖</div>
            <div class="ai-message-content">
              <div class="ai-loading">
                <span></span><span></span><span></span>
              </div>
            </div>
          </div>
        </div>

        <div class="ai-chat-input">
          <input
            v-model="aiInputMessage"
            @keyup.enter="sendAiMessage"
            placeholder="输入您关于非遗的问题..."
            :disabled="aiLoading"
          />
          <button @click="sendAiMessage" :disabled="aiLoading || !aiInputMessage.trim()">
            {{ aiLoading ? '' : '发送' }}
          </button>
        </div>
      </div>
    </Transition>


    <HeritageAiChat
      :visible="showHeritageAi"
      :heritage-id="currentHeritage.id"
      :heritage-name="currentHeritage.name"
      @close="showHeritageAi = false"
    />
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'
import ChinaMap from '../components/ChinaMap.vue'
import HeritageAiChat from '../components/HeritageAiChat.vue'
import { heritageApi } from '../api/heritage'
import { aiApi } from '../api/ai'

const router = useRouter()
const searchKeyword = ref('')
const searchResults = ref([])
const showSearchResults = ref(false)
const currentSection = ref(0)
const containerRef = ref(null)


const showAiChat = ref(false)
const aiMessages = ref([])
const aiInputMessage = ref('')
const aiLoading = ref(false)
const aiMessagesContainer = ref(null)
const hasNewMessage = ref(false)


const showHeritageAi = ref(false)
const currentHeritage = ref({ id: null, name: '' })

// 定义各个板块
const sections = ref([
  { title: '首页', id: 'home' },
  { title: '地图', id: 'map' },
  { title: '精选', id: 'featured' },
  { title: '数据', id: 'stats' }
])


let isScrolling = false
let scrollTimeout = null


let touchStartY = 0
let touchEndY = 0


const currentBgIndex = ref(0)
const bgImages = ref([
  'https://ts4.tc.mm.bing.net/th/id/OIP-C.l9ANIXd1zipjFaL7Q1mLGQHaEK?rs=1&pid=ImgDetMain&o=7&rm=3',
  'https://ts1.tc.mm.bing.net/th/id/R-C.5daf62c9bc30ebf14eb1fc33dbcdcc8e?rik=UemW9SH%2faqXhWg&riu=http%3a%2f%2fn.sinaimg.cn%2fsinacn19%2f1%2fw1441h960%2f20180906%2f6b3f-hitesuz3563670.jpg&ehk=wAA3bcw59%2f%2f7bMdBsiC1Xm3mVLGQUp7VZx1JwlkxNgI%3d&risl=&pid=ImgRaw&r=0',
  'https://r1.visitbeijing.com.cn/vbj-s/2025/1209/d9fb33a9550c3e2eaccc51eedb5951ea.jpg',
  'https://img95.699pic.com/photo/50769/0223.jpg_wh860.jpg'
])
let bgInterval = null


const featuredHeritage = ref([])

// 统计数据
const statsData = ref({})


const loadStats = async () => {
  try {
    const res = await axios.get('/api/statistics/overview')
    if (res.data && res.data.code === 200) {
      statsData.value = res.data.data || {}
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}


const goToAllHeritage = () => {
  router.push('/all-heritage')
}


const goToAllInheritors = () => {
  router.push('/all-inheritors')
}

// 加载精选非遗
const loadFeaturedHeritage = async () => {
  try {
    const res = await heritageApi.getRandomNational()
    if (res.code === 200 && res.data) {
      featuredHeritage.value = res.data
    }
  } catch (error) {
    console.error('加载精选非遗失败:', error)
  }
}

// 背景轮换
const startBgRotation = () => {
  bgInterval = setInterval(() => {
    currentBgIndex.value = (currentBgIndex.value + 1) % bgImages.value.length
  }, 5000)
}

const stopBgRotation = () => {
  if (bgInterval) {
    clearInterval(bgInterval)
    bgInterval = null
  }
}

const handleSearch = async () => {
  if (!searchKeyword.value.trim()) return
  try {
    const res = await heritageApi.search(searchKeyword.value)
    if (res.code === 200 && res.data) {
      searchResults.value = res.data
      showSearchResults.value = true
    } else {
      searchResults.value = []
      showSearchResults.value = false
    }
  } catch (error) {
    console.error('搜索失败:', error)
    searchResults.value = []
    showSearchResults.value = false
  }
}

const closeSearchResults = () => {
  showSearchResults.value = false
}

const goToSearchResult = (id) => {
  showSearchResults.value = false
  goToDetail(id)
}

const goToDetail = (id) => {
  router.push(`/detail/${id}`)
}

const goToAdmin = () => {
  router.push('/login')
}


const handleWheel = (e) => {
  if (isScrolling) return

  isScrolling = true
  clearTimeout(scrollTimeout)

  if (e.deltaY > 0) {
    if (currentSection.value < sections.value.length - 1) {
      currentSection.value++
    }
  } else {
    if (currentSection.value > 0) {
      currentSection.value--
    }
  }

  scrollTimeout = setTimeout(() => {
    isScrolling = false
  }, 800)
}


const handleTouchStart = (e) => {
  touchStartY = e.touches[0].clientY
}

const handleTouchMove = (e) => {
  e.preventDefault()
}

const handleTouchEnd = (e) => {
  if (isScrolling) return

  touchEndY = e.changedTouches[0].clientY
  const diff = touchStartY - touchEndY

  if (Math.abs(diff) > 50) {
    isScrolling = true
    clearTimeout(scrollTimeout)

    if (diff > 0) {
      if (currentSection.value < sections.value.length - 1) {
        currentSection.value++
      }
    } else {
      if (currentSection.value > 0) {
        currentSection.value--
      }
    }

    scrollTimeout = setTimeout(() => {
      isScrolling = false
    }, 800)
  }
}


const handleKeydown = (e) => {
  if (isScrolling) return

  if (e.key === 'ArrowDown' || e.key === 'PageDown') {
    if (currentSection.value < sections.value.length - 1) {
      currentSection.value++
    }
  } else if (e.key === 'ArrowUp' || e.key === 'PageUp') {
    if (currentSection.value > 0) {
      currentSection.value--
    }
  }
}

const goToSection = (index) => {
  currentSection.value = index
}

方法
const toggleAiChat = () => {
  showAiChat.value = !showAiChat.value
  if (showAiChat.value) {
    hasNewMessage.value = false
    nextTick(() => {
      scrollAiToBottom()
    })
  }
}


const openAiChat = (item) => {
  currentHeritage.value = { id: item.id, name: item.name }
  showHeritageAi.value = true
}

const scrollAiToBottom = () => {
  if (aiMessagesContainer.value) {
    aiMessagesContainer.value.scrollTop = aiMessagesContainer.value.scrollHeight
  }
}

const formatAiMessage = (text) => {
  if (!text) return ''
  return text.replace(/\n/g, '<br>')
}

const sendAiMessage = async (text) => {
  const messageText = typeof text === 'string' ? text : aiInputMessage.value.trim()
  if (!messageText || aiLoading.value) return

  // 如果是点击建议，填入输入框
  if (typeof text === 'string') {
    aiInputMessage.value = text
  }

  
  aiMessages.value.push({
    role: 'user',
    content: aiInputMessage.value,
    references: []
  })

  const userMsg = aiInputMessage.value
  aiInputMessage.value = ''
  aiLoading.value = true
  scrollAiToBottom()

  try {
    const res = await aiApi.chat({ message: userMsg })

    
    aiLoading.value = false

    if (res.data.success) {
      aiMessages.value.push({
        role: 'bot',
        content: res.data.answer,
        references: res.data.references || []
      })
    } else {
      aiMessages.value.push({
        role: 'bot',
        content: `抱歉，${res.data.error || '发生了一些错误'}`,
        references: []
      })
    }
  } catch (error) {
    aiLoading.value = false
    aiMessages.value.push({
      role: 'bot',
      content: '抱歉，AI服务暂时不可用，请检查Ollama是否启动。',
      references: []
    })
  }

  scrollAiToBottom()
}

onMounted(async () => {
  window.addEventListener('keydown', handleKeydown)
  await Promise.all([
    loadFeaturedHeritage(),
    loadStats()
  ])
  startBgRotation()
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
  clearTimeout(scrollTimeout)
  stopBgRotation()
})
</script>

<style scoped>
.home {
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: #f5f5f5;
  color: #333333;
}


.global-nav {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  height: 64px;
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  transition: all 0.3s ease;
}

.global-nav.nav-transparent {
  background: transparent;
  box-shadow: none;
  backdrop-filter: none;
}

.global-nav.nav-transparent .global-nav-logo {
  color: #dc2626;
}

.global-nav.nav-transparent .global-nav-link {
  color: #333333;
}

.global-nav.nav-transparent .global-nav-link:hover,
.global-nav.nav-transparent .global-nav-link.active {
  color: #dc2626;
}

.global-nav-content {
  width: 100%;
  max-width: 1400px;
  padding: 0 40px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.global-nav-logo {
  font-size: 24px;
  font-weight: 700;
  color: #dc2626;
  letter-spacing: 1px;
}

.global-nav-links {
  display: flex;
  gap: 40px;
}

.global-nav-link {
  font-size: 15px;
  color: #666666;
  text-decoration: none;
  padding: 8px 0;
  position: relative;
  transition: color 0.3s;
  cursor: pointer;
}

.global-nav-link:hover,
.global-nav-link.active {
  color: #dc2626;
  font-weight: 600;
}

.global-nav-link.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 3px;
  background: #dc2626;
  border-radius: 2px;
}


.fullpage-container {
  position: relative;
  width: 100%;
  height: 100vh;
  overflow: hidden;
  background: #f5f5f5;
}

.fullpage-slides {
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100%;
  transition: transform 0.8s cubic-bezier(0.645, 0.045, 0.355, 1);
}


.slide {
  flex-shrink: 0;
  width: 100%;
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
}

.slide-content {
  width: 100%;
  max-width: 1400px;
  padding: 0 40px;
  text-align: center;
  position: relative;
  z-index: 1;
}


.hero-slide {
  position: relative;
  overflow: hidden;
}

.hero-background {
  position: absolute;
  inset: 0;
  z-index: 0;
}

.bg-image {
  position: absolute;
  inset: 0;
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  width: 100%;
  height: 100%;
}

.bg-overlay {
  position: absolute;
  inset: 0;
  background: linear-gradient(135deg, rgba(0, 0, 0, 0.6) 0%, rgba(220, 38, 38, 0.4) 100%);
  z-index: 1;
}

.bg-fade-enter-active,
.bg-fade-leave-active {
  transition: opacity 1.5s ease-in-out;
}

.bg-fade-enter-from,
.bg-fade-leave-to {
  opacity: 0;
}

.bg-fade-leave-active {
  position: absolute;
}

.hero-slide .slide-content {
  position: relative;
  z-index: 2;
}

.hero-slide .title {
  font-size: 56px;
  font-weight: 700;
  margin: 0 0 20px 0;
  color: #ffffff;
  text-shadow: 0 4px 20px rgba(0, 0, 0, 0.5);
  animation: fadeInUp 0.8s ease-out;
}

.hero-slide .subtitle {
  font-size: 20px;
  color: #ffffff;
  margin-bottom: 40px;
  max-width: 700px;
  margin-left: auto;
  margin-right: auto;
  line-height: 1.8;
  text-shadow: 0 2px 10px rgba(0, 0, 0, 0.3);
  animation: fadeInUp 0.8s ease-out 0.2s backwards;
}

.hero-slide .search-box {
  display: flex;
  gap: 12px;
  justify-content: center;
  max-width: 600px;
  margin: 0 auto;
  animation: fadeInUp 0.8s ease-out 0.4s backwards;
  position: relative;
}

.hero-slide .search-input-wrapper {
  display: flex;
  gap: 12px;
  width: 100%;
}

.hero-slide .search-box input {
  flex: 1;
  padding: 16px 24px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.95);
  color: #333333;
  font-size: 16px;
  outline: none;
  transition: all 0.3s;
}

.hero-slide .search-box input:focus {
  border-color: #dc2626;
  background: #ffffff;
  box-shadow: 0 0 0 4px rgba(220, 38, 38, 0.2);
}

.hero-slide .search-box button {
  padding: 16px 32px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.hero-slide .search-box button:hover {
  background: #b91c1c;
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(220, 38, 38, 0.4);
}


.search-results-popup {
  position: absolute;
  top: calc(100% + 12px);
  left: 0;
  right: 0;
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  max-height: 500px;
  overflow: hidden;
  z-index: 1000;
  animation: slideDown 0.3s ease-out;
}

.search-results-popup.no-results {
  padding: 40px 20px;
  text-align: center;
}

@keyframes slideDown {
  from {
    opacity: 0;
    transform: translateY(-10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}



.search-results-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid #e5e7eb;
  background: #f9fafb;
}

.search-results-header span {
  font-size: 14px;
  color: #666666;
}

.close-btn {
  cursor: pointer;
  color: #999999;
  font-size: 20px;
  transition: color 0.3s;
}

.close-btn:hover {
  color: #dc2626;
}

.search-results-list {
  overflow-y: auto;
  max-height: 420px;
}

.search-results-list::-webkit-scrollbar {
  width: 6px;
}

.search-results-list::-webkit-scrollbar-track {
  background: #f1f1f1;
}

.search-results-list::-webkit-scrollbar-thumb {
  background: #dc2626;
  border-radius: 3px;
}

.search-result-item {
  display: flex;
  gap: 16px;
  padding: 16px 20px;
  border-bottom: 1px solid #f1f1f1;
  cursor: pointer;
  transition: all 0.3s;
}

.search-result-item:hover {
  background: #fef2f2;
}

.search-result-item:last-child {
  border-bottom: none;
}

.result-image {
  width: 80px;
  height: 80px;
  border-radius: 8px;
  overflow: hidden;
  background: #f5f5f5;
  flex-shrink: 0;
}

.result-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.result-info {
  flex: 1;
  display: flex;
  flex-direction: column;
  justify-content: center;
}

.result-info h4 {
  margin: 0 0 6px 0;
  font-size: 16px;
  color: #333333;
  font-weight: 600;
}

.result-category {
  margin: 0 0 6px 0;
  color: #dc2626;
  font-size: 13px;
}

.result-location {
  margin: 0;
  color: #666666;
  font-size: 13px;
  display: flex;
  align-items: center;
  gap: 8px;
}

.level-badge {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 12px;
  font-weight: 500;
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
  background: #2e7d32;
  color: #ffffff;
}

.level-badge.县级 {
  background: #0288d1;
  color: #ffffff;
}

.no-results-content {
  text-align: center;
}

.no-results-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.no-results-content p {
  margin: 0 0 8px 0;
  font-size: 16px;
  color: #333333;
  font-weight: 500;
}

.no-results-content small {
  font-size: 13px;
  color: #999999;
}

.hero-slide .scroll-hint span {
  color: #ffffff;
  text-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
}


.scroll-hint {
  position: absolute;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%);
  text-align: center;
  animation: fadeInUp 0.8s ease-out 0.6s backwards;
}

.scroll-hint span {
  display: block;
  color: #999999;
  font-size: 14px;
  margin-bottom: 12px;
}

.scroll-arrow {
  width: 24px;
  height: 24px;
  border-right: 3px solid #dc2626;
  border-bottom: 3px solid #dc2626;
  transform: rotate(45deg);
  animation: scrollBounce 2s infinite;
}

@keyframes scrollBounce {
  0%, 20%, 50%, 80%, 100% {
    transform: rotate(45deg) translateY(0);
  }
  40% {
    transform: rotate(45deg) translateY(10px);
  }
  60% {
    transform: rotate(45deg) translateY(5px);
  }
}


.map-slide {
  background: #ffffff;
}

.section-title {
  font-size: 48px;
  font-weight: 700;
  margin: 0 0 16px 0;
  color: #dc2626;
}

.section-subtitle {
  font-size: 18px;
  color: #666666;
  margin-bottom: 40px;
}

.map-wrapper {
  width: 100%;
  height: calc(100vh - 200px);
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  padding: 24px;
  position: relative;
}

/* 地图左下角备案号 */
.map-footer {
  position: absolute;
  bottom: 16px;
  left: 24px;
  z-index: 10;
  display: flex;
  align-items: center;
  gap: 4px;
  background: rgba(255, 255, 255, 0.9);
  padding: 4px 10px;
  border-radius: 4px;
}

.filing-icon {
  font-size: 12px;
  color: #333333;
  font-weight: bold;
}

.filing-number {
  font-size: 12px;
  color: #999999;
}


.cards-slide {
  background: #f5f5f5;
}

.heritage-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 24px;
  max-width: 1400px;
  margin: 0 auto;
  padding: 20px 40px;
}

.heritage-card {
  background: #ffffff;
  border-radius: 12px;
  overflow: hidden;
  border: 1px solid #e5e7eb;
  cursor: pointer;
  transition: all 0.3s;
}

.heritage-card:hover {
  transform: translateY(-8px);
  border-color: #dc2626;
  box-shadow: 0 12px 30px rgba(220, 38, 38, 0.2);
}

.card-image {
  position: relative;
  height: 200px;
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
  transform: scale(1.1);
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
  color: #ffffff;
}

.level-tag.省级 {
  background: #ea580c;
  color: #ffffff;
}

/* 问问传承人按钮 */
.ask-inheritor-btn {
  position: absolute;
  top: 12px;
  left: 12px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: #ffffff;
  border: none;
  padding: 8px 14px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
  cursor: pointer;
  opacity: 0;
  transform: translateY(-10px);
  transition: all 0.3s ease;
  box-shadow: 0 4px 12px rgba(220, 38, 38, 0.4);
  z-index: 10;
}

.heritage-card:hover .ask-inheritor-btn {
  opacity: 1;
  transform: translateY(0);
}

.ask-inheritor-btn:hover {
  background: linear-gradient(135deg, #b91c1c 0%, #991b1b 100%);
  box-shadow: 0 6px 16px rgba(220, 38, 38, 0.5);
}

.card-info {
  padding: 20px;
  text-align: left;
}

.card-info h3 {
  margin: 0 0 8px 0;
  font-size: 18px;
  color: #333333;
  font-weight: 600;
}

.category {
  margin: 0 0 8px 0;
  color: #dc2626;
  font-size: 14px;
  font-weight: 500;
}

.location {
  margin: 0;
  color: #999999;
  font-size: 13px;
}


.stats-slide {
  background: linear-gradient(135deg, #ffffff 0%, #fef2f2 100%);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 32px;
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px 40px;
}

.stat-card {
  background: #ffffff;
  border-radius: 16px;
  padding: 40px 30px;
  text-align: center;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
  transition: all 0.3s;
  border: 1px solid #e5e7eb;
}

.stat-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 30px rgba(220, 38, 38, 0.15);
  border-color: #dc2626;
}

.stat-card.clickable {
  cursor: pointer;
}

.stat-card.clickable:hover {
  background: linear-gradient(135deg, #fef2f2 0%, #ffffff 100%);
}

.stat-hint {
  font-size: 12px;
  color: #dc2626;
  margin-top: 8px;
  opacity: 0;
  transition: opacity 0.3s;
}

.stat-card.clickable:hover .stat-hint {
  opacity: 1;
}

.stat-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.stat-number {
  font-size: 56px;
  font-weight: 700;
  color: #dc2626;
  margin-bottom: 12px;
  line-height: 1;
}

.stat-label {
  font-size: 16px;
  color: #666666;
  font-weight: 500;
}

/* 页面指示器 */
.page-indicators {
  position: fixed;
  right: 40px;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  flex-direction: column;
  gap: 16px;
  z-index: 999;
}

.indicator {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: #ffffff;
  border: 2px solid #e5e7eb;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 600;
  color: #999999;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.indicator:hover {
  border-color: #dc2626;
  color: #dc2626;
}

.indicator.active {
  background: #dc2626;
  border-color: #dc2626;
  color: #ffffff;
}

.indicator-number {
  font-size: 14px;
}

/* 动画 */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}




@media (max-width: 1200px) {
  .heritage-cards {
    grid-template-columns: repeat(2, 1fr);
  }

  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  /* 导航栏调整 */
  .global-nav {
    height: 56px;
  }

  .global-nav-content {
    padding: 0 16px;
  }

  .global-nav-logo {
    font-size: 16px;
  }

  .global-nav-links {
    gap: 12px;
  }

  .global-nav-link {
    font-size: 12px;
    padding: 6px 0;
  }

  .global-nav-link.active::after {
    height: 2px;
  }

  /* 内容区域 */
  .slide-content {
    padding: 0 16px;
  }

  /* Hero区域 */
  .hero-slide .title {
    font-size: 28px;
    margin-bottom: 12px;
  }

  .hero-slide .subtitle {
    font-size: 14px;
    margin-bottom: 24px;
    line-height: 1.6;
    padding: 0 8px;
  }

  .hero-slide .search-box {
    max-width: 100%;
    padding: 0 8px;
  }

  .hero-slide .search-box input {
    padding: 12px 16px;
    font-size: 14px;
  }

  .hero-slide .search-box button {
    padding: 12px 20px;
    font-size: 14px;
  }

  
  .search-results-popup {
    max-height: 400px;
  }

  .search-results-list {
    max-height: 340px;
  }

  .search-result-item {
    padding: 12px 16px;
  }

  .result-image {
    width: 60px;
    height: 60px;
  }

  .result-info h4 {
    font-size: 14px;
  }

  .result-category {
    font-size: 12px;
  }

  .result-location {
    font-size: 12px;
  }

  /* 章节标题 */
  .section-title {
    font-size: 24px;
    margin-bottom: 12px;
  }

  .section-subtitle {
    font-size: 14px;
    margin-bottom: 24px;
  }

  /* 地图区域 */
  .map-wrapper {
    height: calc(100vh - 180px);
    padding: 16px;
  }

  /* 卡片区域 */
  .heritage-cards {
    grid-template-columns: 1fr;
    padding: 16px;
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

  .location {
    font-size: 12px;
  }

  /* 统计区域 */
  .stats-grid {
    grid-template-columns: 1fr;
    padding: 16px;
    gap: 16px;
  }

  .stat-card {
    padding: 24px 20px;
  }

  .stat-icon {
    font-size: 36px;
    margin-bottom: 12px;
  }

  .stat-number {
    font-size: 36px;
    margin-bottom: 8px;
  }

  .stat-label {
    font-size: 14px;
  }

  /* 页面指示器 */
  .page-indicators {
    right: 12px;
    gap: 12px;
  }

  .indicator {
    width: 32px;
    height: 32px;
  }

  .indicator-number {
    font-size: 12px;
  }

  
  .scroll-hint {
    bottom: 24px;
  }

  .scroll-hint span {
    font-size: 12px;
  }

  .scroll-arrow {
    width: 20px;
    height: 20px;
  }
}



@media (max-width: 480px) {
  /* 超小屏幕优化 */
  .global-nav-logo {
    font-size: 14px;
  }

  .global-nav-link {
    font-size: 11px;
  }

  .hero-slide .title {
    font-size: 24px;
  }

  .hero-slide .subtitle {
    font-size: 13px;
  }

  .hero-slide .search-box {
    flex-direction: column;
  }

  .hero-slide .search-input-wrapper {
    flex-direction: column;
  }

  .hero-slide .search-box button {
    width: 100%;
  }

  .section-title {
    font-size: 20px;
  }

  .map-wrapper {
    height: calc(100vh - 160px);
    padding: 12px;
  }

  .card-image {
    height: 140px;
  }

  .stat-card {
    padding: 20px 16px;
  }

  .stat-number {
    font-size: 32px;
  }

  .page-indicators {
    right: 8px;
  }

  .indicator {
    width: 28px;
    height: 28px;
  }
}


.ai-nav-link {
  display: flex;
  align-items: center;
  gap: 4px;
}

.ai-icon {
  font-size: 16px;
}


.ai-float-button {
  position: fixed;
  bottom: 100px;
  right: 30px;
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  border-radius: 50%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 20px rgba(220, 38, 38, 0.4);
  z-index: 1001;
  transition: all 0.3s;
}

.ai-float-button:hover {
  transform: scale(1.1);
  box-shadow: 0 6px 24px rgba(220, 38, 38, 0.5);
}

.ai-float-button.has-new {
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% {
    box-shadow: 0 4px 20px rgba(220, 38, 38, 0.4);
  }
  50% {
    box-shadow: 0 4px 30px rgba(220, 38, 38, 0.8);
  }
}

.ai-float-icon {
  font-size: 24px;
}

.ai-float-text {
  font-size: 10px;
  color: #ffffff;
  font-weight: 600;
}


.ai-chat-widget {
  position: fixed;
  bottom: 20px;
  right: 30px;
  width: 380px;
  height: 520px;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 8px 40px rgba(0, 0, 0, 0.2);
  display: flex;
  flex-direction: column;
  z-index: 1002;
  overflow: hidden;
}

.ai-chat-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: #ffffff;
}

.ai-chat-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
}

.ai-chat-avatar {
  font-size: 24px;
}

.ai-chat-close {
  width: 28px;
  height: 28px;
  border: none;
  background: rgba(255, 255, 255, 0.2);
  color: #ffffff;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.3s;
}

.ai-chat-close:hover {
  background: rgba(255, 255, 255, 0.3);
}

.ai-chat-messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  background: #f8f9fa;
}


.ai-welcome {
  text-align: center;
  padding: 30px 20px;
}

.ai-welcome-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.ai-welcome p {
  margin: 0 0 8px 0;
  color: #333;
  font-size: 14px;
}

.ai-welcome-hint {
  color: #666 !important;
  font-size: 13px !important;
  margin-bottom: 16px !important;
}

.ai-suggestions {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.ai-suggestions span {
  background: #fef2f2;
  color: #dc2626;
  padding: 8px 14px;
  border-radius: 16px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #fecaca;
}

.ai-suggestions span:hover {
  background: #dc2626;
  color: #ffffff;
}


.ai-message {
  display: flex;
  gap: 10px;
  margin-bottom: 16px;
}

.ai-message.user {
  flex-direction: row-reverse;
}

.ai-message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  flex-shrink: 0;
}

.ai-message.bot .ai-message-avatar {
  background: #dc2626;
}

.ai-message.user .ai-message-avatar {
  background: #3b82f6;
}

.ai-message-content {
  max-width: 75%;
}

.ai-message-text {
  display: inline-block;
  padding: 10px 14px;
  border-radius: 12px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.ai-message.bot .ai-message-text {
  background: #ffffff;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
}

.ai-message.user .ai-message-text {
  background: #3b82f6;
  color: #ffffff;
  border-bottom-right-radius: 4px;
}


.ai-references {
  margin-top: 12px;
  background: #ffffff;
  border-radius: 10px;
  padding: 12px;
  border: 1px solid #fecaca;
}

.ai-references-title {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #dc2626;
  font-weight: 600;
  margin-bottom: 8px;
}

.ai-reference-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 10px;
  background: #fef9f9;
  border-radius: 6px;
  text-decoration: none;
  transition: all 0.3s;
  margin-bottom: 6px;
}

.ai-reference-item:last-child {
  margin-bottom: 0;
}

.ai-reference-item:hover {
  background: #fef2f2;
}

.ai-ref-badge {
  padding: 2px 6px;
  border-radius: 3px;
  font-size: 10px;
  font-weight: 600;
  color: #ffffff;
  flex-shrink: 0;
}

.ai-ref-badge.国家级 { background: #dc2626; }
.ai-ref-badge.省级 { background: #ea580c; }
.ai-ref-badge.市级 { background: #2e7d32; }
.ai-ref-badge.县级 { background: #0288d1; }

.ai-ref-name {
  flex: 1;
  font-size: 13px;
  color: #333;
  font-weight: 500;
}

.ai-ref-arrow {
  color: #dc2626;
  font-weight: bold;
}


.ai-loading {
  display: flex;
  gap: 4px;
  padding: 4px 0;
}

.ai-loading span {
  width: 8px;
  height: 8px;
  background: #dc2626;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.ai-loading span:nth-child(1) { animation-delay: -0.32s; }
.ai-loading span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

/* 输入区域 */
.ai-chat-input {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: #ffffff;
  border-top: 1px solid #e5e7eb;
}

.ai-chat-input input {
  flex: 1;
  padding: 10px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 20px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
}

.ai-chat-input input:focus {
  border-color: #dc2626;
}

.ai-chat-input button {
  padding: 10px 20px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.ai-chat-input button:hover:not(:disabled) {
  background: #b91c1c;
}

.ai-chat-input button:disabled {
  background: #d1d5db;
  cursor: not-allowed;
}

/* 动画 */
.slide-up-enter-active,
.slide-up-leave-active {
  transition: all 0.3s ease;
}

.slide-up-enter-from,
.slide-up-leave-to {
  opacity: 0;
  transform: translateY(20px);
}

/* 响应式 - 移动端 */
@media (max-width: 768px) {
  .ai-float-button {
    bottom: 80px;
    right: 16px;
    width: 50px;
    height: 50px;
  }

  .ai-float-icon {
    font-size: 20px;
  }

  .ai-float-text {
    display: none;
  }

  .ai-chat-widget {
    bottom: 0;
    right: 0;
    width: 100%;
    height: 80vh;
    border-radius: 16px 16px 0 0;
  }
}


</style>
