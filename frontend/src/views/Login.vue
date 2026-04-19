<template>
  <div class="login-page">
    <div class="login-container">
      <div class="login-header">
        <h1>非遗文化管理系统</h1>
        <p>Intangible Cultural Heritage Management System</p>
      </div>
      
      <form class="login-form" @submit.prevent="handleLogin">
        <div class="form-group">
          <label>用户名</label>
          <input 
            v-model="username" 
            type="text" 
            placeholder="请输入用户名"
            required
          >
        </div>
        
        <div class="form-group">
          <label>密码</label>
          <input 
            v-model="password" 
            type="password" 
            placeholder="请输入密码"
            required
          >
        </div>
        
        <div v-if="errorMessage" class="error-message">
          {{ errorMessage }}
        </div>
        
        <button type="submit" class="login-btn" :disabled="isLoading">
          {{ isLoading ? '登录中...' : '登录' }}
        </button>
      </form>
      
      <div class="login-footer">
        <button class="back-btn" @click="$router.back()">返回首页</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import axios from 'axios'

const router = useRouter()
const username = ref('')
const password = ref('')
const errorMessage = ref('')
const isLoading = ref(false)

const handleLogin = async () => {
  errorMessage.value = ''
  isLoading.value = true

  console.log('=== 登录流程开始 ===')
  console.log('用户名:', username.value)
  console.log('请求URL:', '/api/api/auth/login')

  try {
    const res = await axios.post('/api/api/auth/login', {
    // const res = await axios.post('http://localhost:8080/api/auth/login', {
      username: username.value,
      password: password.value
    })

    console.log('=== 登录响应 ===')
    console.log('响应状态:', res.status)
    console.log('响应数据:', res.data)

    if (res.data.code === 200) {
      console.log('登录成功')
      console.log('Token:', res.data.data.token)
      console.log('用户信息:', res.data.data.user)

      localStorage.setItem('token', res.data.data.token)
      localStorage.setItem('user', JSON.stringify(res.data.data.user))

      console.log('Token已保存到localStorage')
      console.log('准备跳转到 /admin/dashboard')

      await router.push('/admin/dashboard')

      console.log('跳转完成')
    } else {
      console.log('登录失败:', res.data.message)
      errorMessage.value = res.data.message || '登录失败'
    }
  } catch (error) {
    console.log('=== 登录错误 ===')
    console.log('错误对象:', error)
    console.log('错误响应:', error.response)
    console.log('错误响应数据:', error.response?.data)
    console.log('错误状态码:', error.response?.status)
    console.log('错误消息:', error.message)

    if (error.response) {
      errorMessage.value = error.response.data?.message || `登录失败 (${error.response.status})`
    } else if (error.request) {
      errorMessage.value = '网络请求失败，请检查后端服务是否启动'
    } else {
      errorMessage.value = error.message || '登录失败，请检查网络连接'
    }
  } finally {
    isLoading.value = false
    console.log('=== 登录流程结束 ===')
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
}

.login-container {
  background: white;
  border-radius: 16px;
  padding: 48px 40px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
}

.login-header {
  text-align: center;
  margin-bottom: 40px;
}

.login-header h1 {
  font-size: 28px;
  color: #333;
  margin: 0 0 8px 0;
  font-weight: 700;
}

.login-header p {
  color: #999;
  font-size: 14px;
  margin: 0;
}

.login-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  color: #333;
  font-weight: 600;
}

.form-group input {
  padding: 12px 16px;
  border: 2px solid #e5e7eb;
  border-radius: 8px;
  font-size: 14px;
  transition: all 0.3s;
}

.form-group input:focus {
  outline: none;
  border-color: #667eea;
}

.error-message {
  padding: 12px;
  background: #fee;
  color: #dc2626;
  border-radius: 8px;
  font-size: 14px;
  text-align: center;
}

.login-btn {
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
  margin-top: 8px;
}

.login-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.login-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.login-footer {
  margin-top: 24px;
  text-align: center;
}

.back-btn {
  padding: 8px 24px;
  background: transparent;
  color: #666;
  border: 1px solid #e5e7eb;
  border-radius: 6px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  background: #f5f5f5;
  color: #333;
}

@media (max-width: 480px) {
  .login-container {
    padding: 32px 24px;
  }
  
  .login-header h1 {
    font-size: 24px;
  }
}
</style>
