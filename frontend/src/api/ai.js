// src/api/ai.js
import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    timeout: 180000,
    headers: {
        'Content-Type': 'application/json'
    }
})

export const aiApi = {
    chat: (params) => api.post('/ai/chat', params),
    health: () => api.get('/ai/health')
}
