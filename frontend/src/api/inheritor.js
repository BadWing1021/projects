// src/api/inheritor.js
import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    timeout: 30000
})

// 响应拦截
api.interceptors.response.use(
    res => res.data,
    err => Promise.reject(err)
)

export const inheritorApi = {
    // 获取所有传承人
    selectAll: () => api.get('/inheritor/all'),

    // 根据ID获取传承人
    getById: (id) => api.get(`/admin/inheritor/${id}`),

    // 更新传承人
    update: (data) => api.put('/admin/inheritor/update', data),

    // 删除传承人
    deleteById: (id) => api.delete(`/admin/inheritor/${id}`),

    // 分页查询传承人
    selectPage: (params) => api.get('/inheritor/page', { params }),
}
