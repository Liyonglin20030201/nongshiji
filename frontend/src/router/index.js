import Vue from 'vue'
import VueRouter from 'vue-router'
import store from '@/store'

Vue.use(VueRouter)

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { requiresAuth: false, guest: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { requiresAuth: false, guest: true }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/views/Home.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/products',
    name: 'Products',
    component: () => import('@/views/Products.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/products/:id',
    name: 'ProductDetail',
    component: () => import('@/views/ProductDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/Cart.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders',
    name: 'Orders',
    component: () => import('@/views/Orders.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/orders/:id',
    name: 'OrderDetail',
    component: () => import('@/views/OrderDetail.vue'),
    meta: { requiresAuth: true }
  },
  {
    path: '/farmer/products',
    name: 'FarmerProducts',
    component: () => import('@/views/farmer/FarmerProducts.vue'),
    meta: { requiresAuth: true, requiresFarmer: true }
  },
  {
    path: '/farmer/products/add',
    name: 'AddProduct',
    component: () => import('@/views/farmer/AddProduct.vue'),
    meta: { requiresAuth: true, requiresFarmer: true }
  },
  {
    path: '/farmer/products/edit/:id',
    name: 'EditProduct',
    component: () => import('@/views/farmer/AddProduct.vue'),
    meta: { requiresAuth: true, requiresFarmer: true }
  },
  {
    path: '/farmer/orders',
    name: 'FarmerOrders',
    component: () => import('@/views/farmer/FarmerOrders.vue'),
    meta: { requiresAuth: true, requiresFarmer: true }
  }
]

const router = new VueRouter({
  mode: 'history',
  base: process.env.BASE_URL,
  routes
})

router.beforeEach(async (to, from, next) => {
  const isLoggedIn = store.getters.isLoggedIn
  const requiresAuth = to.matched.some(record => record.meta.requiresAuth)
  const requiresGuest = to.matched.some(record => record.meta.guest)
  const requiresFarmer = to.matched.some(record => record.meta.requiresFarmer)

  if (isLoggedIn && !store.getters.user) {
    try {
      await store.dispatch('fetchCurrentUser')
    } catch (error) {
      store.dispatch('logout')
      next('/login')
      return
    }
  }

  if (requiresAuth && !isLoggedIn) {
    next('/login')
    return
  }

  if (requiresGuest && isLoggedIn) {
    next('/')
    return
  }

  if (requiresFarmer && !store.getters.isFarmer) {
    next('/')
    return
  }

  next()
})

export default router
