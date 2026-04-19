<template>
  <div class="ai-chat-page">

    <nav class="page-nav">
      <div class="nav-content">
        <div class="nav-logo">
          <a href="/" class="logo-link">中国非物质文化遗产</a>
        </div>
        <div class="nav-links">
          <a href="/" class="nav-link">首页</a>
          <a href="/all-heritage" class="nav-link">所有非遗</a>
          <a href="/ai-chat" class="nav-link active">AI问答</a>
        </div>
      </div>
    </nav>

    <div class="chat-container">
      <div class="chat-header">
        <div class="ai-avatar">
          <span class="avatar-icon">🤖</span>
        </div>
        <div class="header-info">
          <h1>非遗知识问答助手</h1>
          <p>基于数据库中的非遗信息，为您解答关于中国非物质文化遗产的问题</p>
        </div>
      </div>

      <div class="chat-messages" ref="messagesContainer">
        <div v-if="messages.length === 0" class="welcome-message">
          <div class="welcome-icon">🎋</div>
          <h2>欢迎使用非遗知识问答</h2>
          <p>您可以问我以下问题：</p>
          <ul class="suggestion-list">
            <li @click="sendSuggestion('北京有哪些国家级非遗项目？')">北京有哪些国家级非遗项目？</li>
            <li @click="sendSuggestion('昆曲的传承历史是怎样的？')">昆曲的传承历史是怎样的？</li>
            <li @click="sendSuggestion('介绍一下京剧的特点和分类')">介绍一下京剧的特点和分类</li>
            <li @click="sendSuggestion('四川有哪些著名的非遗项目？')">四川有哪些著名的非遗项目？</li>
          </ul>
        </div>

        <div
          v-for="(msg, index) in messages"
          :key="index"
          class="message"
          :class="msg.role"
        >
          <div class="message-avatar">
            <span v-if="msg.role === 'user'">👤</span>
            <span v-else>🤖</span>
          </div>
          <div class="message-content">
            <div class="message-text" v-html="formatMessage(msg.content)"></div>
            

            <div v-if="msg.references && msg.references.length > 0" class="references">
              <div class="references-title">
                <span class="ref-icon">📚</span>
                相关非遗项目
              </div>
              <div class="references-list">
                <a
                  v-for="ref in msg.references"
                  :key="ref.id"
                  :href="`/detail/${ref.id}`"
                  class="reference-item"
                  target="_blank"
                >
                  <div class="ref-badge" :class="ref.level">{{ ref.level }}</div>
                  <div class="ref-info">
                    <div class="ref-name">{{ ref.name }}</div>
                    <div class="ref-meta">{{ ref.category }} · {{ ref.province }}</div>
                  </div>
                  <span class="ref-arrow">→</span>
                </a>
              </div>
            </div>
          </div>
        </div>

        <div v-if="isLoading" class="message bot">
          <div class="message-avatar"><span>🤖</span></div>
          <div class="message-content">
            <div class="loading-indicator">
              <span class="dot"></span>
              <span class="dot"></span>
              <span class="dot"></span>
            </div>
          </div>
        </div>
      </div>

      <div class="chat-input-area">
        <div class="input-wrapper">
          <input
            v-model="inputMessage"
            @keyup.enter="sendMessage"
            placeholder="请输入您关于非遗的问题..."
            :disabled="isLoading"
          />
          <button @click="sendMessage" :disabled="isLoading || !inputMessage.trim()">
            <span v-if="isLoading" class="loading-spinner"></span>
            <span v-else>发送</span>
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { aiApi } from '../api/ai'

const messages = ref([])
const inputMessage = ref('')
const isLoading = ref(false)

const scrollToBottom = () => {
  nextTick(() => {
    const container = document.querySelector('.chat-messages')
    if (container) {
      container.scrollTop = container.scrollHeight
    }
  })
}

const sendSuggestion = (text) => {
  inputMessage.value = text
  sendMessage()
}

const sendMessage = async () => {
  const text = inputMessage.value.trim()
  if (!text || isLoading.value) return


  messages.value.push({
    role: 'user',
    content: text
  })
  
  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  try {
    const res = await aiApi.chat(text)
    
    if (res.data.success) {
      messages.value.push({
        role: 'bot',
        content: res.data.answer,
        references: res.data.references || []
      })
    } else {
      messages.value.push({
        role: 'bot',
        content: `抱歉，${res.data.error || '发生了一些错误，请稍后重试。'}`,
        references: []
      })
    }
  } catch (error) {
    console.error('AI对话失败:', error)
    messages.value.push({
      role: 'bot',
      content: '抱歉，AI服务暂时不可用，请检查Ollama服务是否启动。',
      references: []
    })
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

const formatMessage = (text) => {
  if (!text) return ''
  // 简单的格式化：将换行转换为 <br>
  return text
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}
</script>

<style scoped>
.ai-chat-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #fdf2f2 0%, #fef9f9 100%);
}

.page-nav {
  background: #ffffff;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  padding: 0 40px;
  height: 64px;
  display: flex;
  align-items: center;
}

.nav-content {
  width: 100%;
  max-width: 1200px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.nav-logo .logo-link {
  font-size: 20px;
  font-weight: 700;
  color: #dc2626;
  text-decoration: none;
}

.nav-links {
  display: flex;
  gap: 32px;
}

.nav-link {
  color: #666;
  text-decoration: none;
  font-size: 15px;
  padding: 8px 0;
  position: relative;
  transition: color 0.3s;
}

.nav-link:hover,
.nav-link.active {
  color: #dc2626;
}

.nav-link.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: #dc2626;
}

.chat-container {
  max-width: 900px;
  margin: 0 auto;
  padding: 20px;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px;
  background: #ffffff;
  border-radius: 16px;
  margin-bottom: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.ai-avatar {
  width: 60px;
  height: 60px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 28px;
}

.header-info h1 {
  margin: 0 0 8px 0;
  font-size: 20px;
  color: #333;
}

.header-info p {
  margin: 0;
  font-size: 14px;
  color: #666;
}

.chat-messages {
  background: #ffffff;
  border-radius: 16px;
  min-height: 400px;
  max-height: calc(100vh - 350px);
  overflow-y: auto;
  padding: 20px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  margin-bottom: 20px;
}

.welcome-message {
  text-align: center;
  padding: 40px 20px;
}

.welcome-icon {
  font-size: 64px;
  margin-bottom: 20px;
}

.welcome-message h2 {
  margin: 0 0 16px 0;
  font-size: 24px;
  color: #333;
}

.welcome-message p {
  color: #666;
  margin-bottom: 24px;
}

.suggestion-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  justify-content: center;
}

.suggestion-list li {
  background: #fef2f2;
  color: #dc2626;
  padding: 12px 20px;
  border-radius: 24px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
  border: 1px solid #fecaca;
}

.suggestion-list li:hover {
  background: #dc2626;
  color: #ffffff;
}

.message {
  display: flex;
  gap: 12px;
  margin-bottom: 20px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 20px;
  flex-shrink: 0;
}

.message.user .message-avatar {
  background: #3b82f6;
}

.message.bot .message-avatar {
  background: #dc2626;
}

.message-content {
  max-width: 75%;
}

.message.user .message-content {
  text-align: right;
}

.message-text {
  display: inline-block;
  padding: 12px 16px;
  border-radius: 16px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-word;
}

.message.user .message-text {
  background: #3b82f6;
  color: #ffffff;
  border-bottom-right-radius: 4px;
}

.message.bot .message-text {
  background: #f3f4f6;
  color: #333;
  border-bottom-left-radius: 4px;
}

.references {
  margin-top: 16px;
  background: #fef9f9;
  border-radius: 12px;
  padding: 16px;
  border: 1px solid #fecaca;
}

.references-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #dc2626;
  margin-bottom: 12px;
}

.ref-icon {
  font-size: 16px;
}

.references-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.reference-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  background: #ffffff;
  border-radius: 8px;
  text-decoration: none;
  transition: all 0.3s;
  border: 1px solid #e5e7eb;
}

.reference-item:hover {
  border-color: #dc2626;
  box-shadow: 0 2px 8px rgba(220, 38, 38, 0.15);
}

.ref-badge {
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  color: #ffffff;
  flex-shrink: 0;
}

.ref-badge.国家级 {
  background: #dc2626;
}

.ref-badge.省级 {
  background: #ea580c;
}

.ref-badge.市级 {
  background: #2e7d32;
}

.ref-badge.县级 {
  background: #0288d1;
}

.ref-info {
  flex: 1;
}

.ref-name {
  font-size: 14px;
  font-weight: 600;
  color: #333;
  margin-bottom: 2px;
}

.ref-meta {
  font-size: 12px;
  color: #666;
}

.ref-arrow {
  color: #dc2626;
  font-weight: bold;
}

.loading-indicator {
  display: flex;
  gap: 4px;
  padding: 12px 16px;
}

.loading-indicator .dot {
  width: 8px;
  height: 8px;
  background: #dc2626;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-indicator .dot:nth-child(1) {
  animation-delay: -0.32s;
}

.loading-indicator .dot:nth-child(2) {
  animation-delay: -0.16s;
}

@keyframes bounce {
  0%, 80%, 100% {
    transform: scale(0);
  }
  40% {
    transform: scale(1);
  }
}

.chat-input-area {
  background: #ffffff;
  border-radius: 16px;
  padding: 16px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}

.input-wrapper {
  display: flex;
  gap: 12px;
}

.input-wrapper input {
  flex: 1;
  padding: 14px 20px;
  border: 2px solid #e5e7eb;
  border-radius: 24px;
  font-size: 15px;
  outline: none;
  transition: border-color 0.3s;
}

.input-wrapper input:focus {
  border-color: #dc2626;
}

.input-wrapper input:disabled {
  background: #f9fafb;
}

.input-wrapper button {
  padding: 14px 28px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  min-width: 80px;
}

.input-wrapper button:hover:not(:disabled) {
  background: #b91c1c;
}

.input-wrapper button:disabled {
  background: #d1d5db;
  cursor: not-allowed;
}

.loading-spinner {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid #ffffff;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

@media (max-width: 768px) {
  .page-nav {
    padding: 0 16px;
  }

  .nav-logo .logo-link {
    font-size: 16px;
  }

  .nav-links {
    gap: 16px;
  }

  .nav-link {
    font-size: 13px;
  }

  .chat-container {
    padding: 12px;
  }

  .chat-header {
    padding: 16px;
  }

  .ai-avatar {
    width: 48px;
    height: 48px;
    font-size: 24px;
  }

  .header-info h1 {
    font-size: 18px;
  }

  .header-info p {
    font-size: 13px;
  }

  .message-content {
    max-width: 85%;
  }

  .suggestion-list li {
    font-size: 13px;
    padding: 10px 16px;
  }
}
</style>
