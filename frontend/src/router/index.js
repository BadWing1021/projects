// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Detail from '../views/Detail.vue'
import ProvinceHeritage from "../views/ProvinceHeritage.vue";
import Login from "../views/Login.vue";
import AdminDashboard from "../views/AdminDashboard.vue";
import AdminImport from "../views/AdminImport.vue";
import AllHeritage from "../views/AllHeritage.vue";
import AllInheritors from "../views/AllInheritors.vue";
import AiChat from "../views/AiChat.vue";
import AllComments from "../views/AllComments.vue";

const routes = [
    { path: '/', name: 'Home', component: Home },
    { path: '/detail/:id', name: 'Detail', component: Detail, props: true },
    { path: '/province/:code', name: 'ProvinceHeritage', component: ProvinceHeritage, props: true },
    { path: '/all-heritage', name: 'AllHeritage', component: AllHeritage },
    { path: '/all-inheritors', name: 'AllInheritors', component: AllInheritors },
    { path: '/all-comments', name: 'AllComments', component: AllComments },
    { path: '/ai-chat', name: 'AiChat', component: AiChat },
    { path: '/login', name: 'Login', component: Login },
    { path: '/admin/dashboard', name: 'AdminDashboard', component: AdminDashboard, meta: { requiresAuth: true } },
    { path: '/admin/import', name: 'AdminImport', component: AdminImport, meta: { requiresAuth: true } },
]

const router = createRouter({
    history: createWebHistory(),
    routes
})

// 路由守卫
router.beforeEach((to, from, next) => {
    const token = localStorage.getItem('token')
    if (to.meta.requiresAuth) {
        if (token) {
            next()
        } else {
            next('/login')
        }
    } else {
        next()
    }
})

export default router
