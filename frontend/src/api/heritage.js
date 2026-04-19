// src/api/heritage.js
import axios from 'axios'

const api = axios.create({
    baseURL: '/api',
    timeout: 30000
})


api.interceptors.response.use(
    res => res.data,
    err => Promise.reject(err)
)

export const heritageApi = {
    // 地图数据
    getMapData: () => api.get('/heritage/map'),

    // 省份详情
    getProvinceDetail: (code) => api.get(`/heritage/province/${code}`),

    // 详情
    getHeritageDetail: (id) => api.get(`/heritage/detail/${id}`),

    // 搜索
    search: (keyword) => api.get('/heritage/search', { params: { keyword } }),

    // 省份非遗
    getProvinceAllHeritage: (code) => api.get(`/heritage/province/${code}/all`),

    // 随机国家级
    getRandomNational: () => api.get('/heritage/random'),

    // 全部非遗
    selectAll: () => api.get('/heritage/all'),

    // 分页查询
    selectPage: (params) => api.get('/heritage/page', { params }),
}


