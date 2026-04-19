// src/api/admin.js
import axios from 'axios'

// API 基础配置 - 使用代理时只需 /api 前缀
const adminApi = axios.create({
    baseURL: '/api',
    timeout: 30000
})

// API配置
adminApi.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => Promise.reject(error)
)

// 响应拦截
adminApi.interceptors.response.use(
    response => response,
    error => {
        if (error.response?.status === 401) {
            localStorage.removeItem('token')
            localStorage.removeItem('user')
            window.location.href = '/login'
        }
        return Promise.reject(error)
    }
)



export const getHeritageList = (params) => {
    return adminApi.get('/admin/heritage/list', { params })
}

export const updateHeritage = (data) => {
    return adminApi.put('/admin/heritage/update', data)
}

export const deleteHeritage = (id) => {
    return adminApi.delete(`/admin/heritage/${id}`)
}

export const batchImportHeritage = (data) => {
    return adminApi.post('/admin/heritage/batch', data)
}



export const getInheritorList = (params) => {
    return adminApi.get('/admin/inheritor/list', { params })
}

export const updateInheritor = (data) => {
    return adminApi.put('/admin/inheritor/update', data)
}

export const deleteInheritor = (id) => {
    return adminApi.delete(`/admin/inheritor/${id}`)
}

export const batchImportInheritor = (data) => {
    return adminApi.post('/admin/inheritor/batch-import', data)
}



export const logout = () => {
    return adminApi.post('/auth/logout', {})
}



export const getPendingCount = () => {
    return adminApi.get('/admin/comment/pending/count')
}

export const getPendingComments = () => {
    return adminApi.get('/admin/comment/pending/list')
}

export const getAllComments = () => {
    return adminApi.get('/admin/comment/all')
}

export const reviewComment = (data) => {
    return adminApi.post('/admin/comment/review', data)
}



export const getPublishedComments = () => {
    return adminApi.get('/admin/comment/published/list')
}

export const deletePublishedComment = (id) => {
    return adminApi.delete(`/admin/comment/published/${id}`)
}

export const editPublishedComment = (id, data) => {
    return adminApi.put(`/admin/comment/published/${id}`, data)
}

// 默认导出
export default {
    getHeritageList,
    updateHeritage,
    deleteHeritage,
    batchImportHeritage,
    getInheritorList,
    updateInheritor,
    deleteInheritor,
    batchImportInheritor,
    logout,
    getPendingCount,
    getPendingComments,
    getAllComments,
    reviewComment,
    getPublishedComments,
    deletePublishedComment,
    editPublishedComment
}
