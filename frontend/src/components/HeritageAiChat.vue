<!-- HeritageAiChat.vue - 非遗传承人AI问答卡片 -->
<template>
  <Teleport to="body">
    <Transition name="fade-scale">
      <div v-if="visible" class="ai-card-overlay" @click.self="close">
        <div class="ai-card">
          <!-- 卡片头部 -->
          <div class="ai-card-header">
            <div class="ai-card-title">
              <span class="ai-card-avatar">👨‍🎨</span>
              <div class="ai-card-info">
                <span class="ai-card-name">{{ heritageName }}传承人</span>
                <span class="ai-card-desc">以第一人称视角解答疑问</span>
              </div>
            </div>
            <button class="ai-card-close" @click="close">×</button>
          </div>

          <!-- 消息列表 -->
          <div class="ai-card-messages" ref="messagesContainer">
            <div v-if="messages.length === 0" class="ai-card-welcome">
              <div class="welcome-icon">🎋</div>
              <p>我是{{ heritageName }}的传承人，有什么想了解的尽管问我吧！</p>
              <div class="suggestion-chips">
                <span
                  v-for="suggestion in suggestions"
                  :key="suggestion"
                  class="chip"
                  @click="sendMessage(suggestion)"
                >
                  {{ suggestion }}
                </span>
              </div>
            </div>

            <div
              v-for="(msg, index) in messages"
              :key="index"
              class="message"
              :class="msg.role"
            >
              <div class="message-avatar">
                <span v-if="msg.role === 'user'">👤</span>
                <span v-else>👨‍🎨</span>
              </div>
              <div class="message-content">
                <div class="message-text" v-html="formatMessage(msg.content)"></div>
              </div>
            </div>

            <div v-if="isLoading" class="message bot">
              <div class="message-avatar"><span>👨‍🎨</span></div>
              <div class="message-content">
                <div class="loading-dots">
                  <span></span><span></span><span></span>
                </div>
              </div>
            </div>
          </div>

          <!-- 输入区域 -->
          <div class="ai-card-input">
            <input
              v-model="inputMessage"
              @keyup.enter="sendMessage"
              placeholder="问我关于这项非遗的问题..."
              :disabled="isLoading"
            />
            <button @click="sendMessage" :disabled="isLoading || !inputMessage.trim()">
              <span v-if="isLoading" class="loading-spinner"></span>
              <span v-else>发送</span>
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
import { ref, nextTick, watch } from 'vue'
import { aiApi } from '../api/ai'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  heritageId: {
    type: Number,
    default: null
  },
  heritageName: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['close'])

const messages = ref([])
const inputMessage = ref('')
const isLoading = ref(false)
const messagesContainer = ref(null)

const suggestions = [
  '这项技艺有什么特色？',
  '学习这个需要多久？',
  '现在的传承情况如何？',
  '这项非遗有什么历史？'
]

const formatMessage = (text) => {
  if (!text) return ''
  return text
    .replace(/\n/g, '<br>')
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
}

const scrollToBottom = () => {
  nextTick(() => {
    if (messagesContainer.value) {
      messagesContainer.value.scrollTop = messagesContainer.value.scrollHeight
    }
  })
}

const sendMessage = async (text) => {
  const messageText = text || inputMessage.value.trim()
  if (!messageText || isLoading.value) return

  messages.value.push({
    role: 'user',
    content: messageText
  })
  
  inputMessage.value = ''
  isLoading.value = true
  scrollToBottom()

  try {
    const res = await aiApi.chat({
      message: messageText,
      heritageId: props.heritageId,
      heritageName: props.heritageName
    })
    
    if (res.data && res.data.success) {
      messages.value.push({
        role: 'bot',
        content: res.data.answer
      })
    } else {
      messages.value.push({
        role: 'bot',
        content: `抱歉，${res.data?.error || '发生了一些错误，请稍后重试。'}`
      })
    }
  } catch (error) {
    console.error('AI对话失败:', error)
    messages.value.push({
      role: 'bot',
      content: '抱歉，AI服务暂时不可用，请检查服务是否启动。'
    })
  } finally {
    isLoading.value = false
    scrollToBottom()
  }
}

const close = () => {
  emit('close')
}

// 监听 visible 变化，重置消息
watch(() => props.visible, (newVal) => {
  if (!newVal) {
    // 可以选择保留或清空历史消息
    // messages.value = []
  }
})
</script>

<style scoped>
.ai-card-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 10000;
}

.ai-card {
  width: 420px;
  max-width: 95vw;
  max-height: 80vh;
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.ai-card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 20px;
  background: linear-gradient(135deg, #dc2626 0%, #b91c1c 100%);
  color: #ffffff;
}

.ai-card-title {
  display: flex;
  align-items: center;
  gap: 12px;
}

.ai-card-avatar {
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}

.ai-card-info {
  display: flex;
  flex-direction: column;
}

.ai-card-name {
  font-size: 16px;
  font-weight: 600;
}

.ai-card-desc {
  font-size: 12px;
  opacity: 0.85;
}

.ai-card-close {
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 50%;
  color: #ffffff;
  font-size: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.ai-card-close:hover {
  background: rgba(255, 255, 255, 0.3);
  transform: scale(1.1);
}

.ai-card-messages {
  flex: 1;
  min-height: 300px;
  max-height: 400px;
  overflow-y: auto;
  padding: 16px;
  background: #fafafa;
}

.ai-card-welcome {
  text-align: center;
  padding: 20px;
}

.welcome-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.ai-card-welcome p {
  color: #666;
  font-size: 14px;
  margin-bottom: 16px;
}

.suggestion-chips {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  justify-content: center;
}

.chip {
  background: #fef2f2;
  color: #dc2626;
  padding: 8px 14px;
  border-radius: 16px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 1px solid #fecaca;
}

.chip:hover {
  background: #dc2626;
  color: #ffffff;
}

.message {
  display: flex;
  gap: 10px;
  margin-bottom: 12px;
}

.message.user {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 32px;
  height: 32px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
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

.message-text {
  display: inline-block;
  padding: 10px 14px;
  border-radius: 14px;
  font-size: 14px;
  line-height: 1.5;
  word-break: break-word;
}

.message.user .message-text {
  background: #3b82f6;
  color: #ffffff;
  border-bottom-right-radius: 4px;
}

.message.bot .message-text {
  background: #ffffff;
  color: #333;
  border-bottom-left-radius: 4px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
}

.loading-dots {
  display: flex;
  gap: 4px;
  padding: 10px 14px;
}

.loading-dots span {
  width: 8px;
  height: 8px;
  background: #dc2626;
  border-radius: 50%;
  animation: bounce 1.4s infinite ease-in-out both;
}

.loading-dots span:nth-child(1) { animation-delay: -0.32s; }
.loading-dots span:nth-child(2) { animation-delay: -0.16s; }

@keyframes bounce {
  0%, 80%, 100% { transform: scale(0); }
  40% { transform: scale(1); }
}

.ai-card-input {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  background: #ffffff;
  border-top: 1px solid #e5e7eb;
}

.ai-card-input input {
  flex: 1;
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 24px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.3s;
}

.ai-card-input input:focus {
  border-color: #dc2626;
}

.ai-card-input button {
  padding: 12px 20px;
  background: #dc2626;
  color: #ffffff;
  border: none;
  border-radius: 24px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.ai-card-input button:hover:not(:disabled) {
  background: #b91c1c;
}

.ai-card-input button:disabled {
  background: #d1d5db;
  cursor: not-allowed;
}

.loading-spinner {
  display: inline-block;
  width: 14px;
  height: 14px;
  border: 2px solid #ffffff;
  border-top-color: transparent;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 过渡动画 */
.fade-scale-enter-active,
.fade-scale-leave-active {
  transition: all 0.3s ease;
}

.fade-scale-enter-from,
.fade-scale-leave-to {
  opacity: 0;
}

.fade-scale-enter-from .ai-card,
.fade-scale-leave-to .ai-card {
  transform: scale(0.9);
  opacity: 0;
}

/* 滚动条 */
.ai-card-messages::-webkit-scrollbar {
  width: 6px;
}

.ai-card-messages::-webkit-scrollbar-track {
  background: #f5f5f5;
}

.ai-card-messages::-webkit-scrollbar-thumb {
  background: #d1d5db;
  border-radius: 3px;
}

/* 响应式 */
@media (max-width: 480px) {
  .ai-card {
    width: 95vw;
    max-height: 90vh;
  }

  .ai-card-messages {
    min-height: 250px;
    max-height: 350px;
  }
}
</style>
