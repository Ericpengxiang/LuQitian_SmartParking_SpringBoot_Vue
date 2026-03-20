import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  { path: '/login', name: 'Login', component: () => import('@/views/Login.vue'), meta: { guest: true } },
  { path: '/register', name: 'Register', component: () => import('@/views/Register.vue'), meta: { guest: true } },
  {
    path: '/',
    component: () => import('@/layouts/UserLayout.vue'),
    meta: { requiresAuth: true, role: 'user' },
    children: [
      { path: '', redirect: '/spaces' },
      { path: 'spaces', name: 'Spaces', component: () => import('@/views/user/Spaces.vue') },
      { path: 'reservations', name: 'MyReservations', component: () => import('@/views/user/Reservations.vue') },
      { path: 'orders', name: 'MyOrders', component: () => import('@/views/user/Orders.vue') }
    ]
  },
  {
    path: '/admin',
    component: () => import('@/layouts/AdminLayout.vue'),
    meta: { requiresAuth: true, role: 'admin' },
    children: [
      { path: '', redirect: '/admin/dashboard' },
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/admin/Dashboard.vue') },
      { path: 'spaces', name: 'AdminSpaces', component: () => import('@/views/admin/Spaces.vue') },
      { path: 'users', name: 'Users', component: () => import('@/views/admin/Users.vue') },
      { path: 'orders', name: 'AdminOrders', component: () => import('@/views/admin/Orders.vue') },
      { path: 'reservations', name: 'AdminReservations', component: () => import('@/views/admin/Reservations.vue') }
    ]
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach((to, from, next) => {
  const isLoggedIn = store.getters['user/isLoggedIn']
  const isAdmin = store.getters['user/isAdmin']

  if (to.meta.guest && isLoggedIn) {
    if (isAdmin) return next('/admin')
    return next('/')
  }

  if (to.meta.requiresAuth && !isLoggedIn) {
    return next('/login')
  }

  if (to.meta.role === 'admin' && !isAdmin) {
    return next('/')
  }

  if (to.meta.role === 'user' && isAdmin) {
    return next('/admin')
  }

  next()
})

export default router
