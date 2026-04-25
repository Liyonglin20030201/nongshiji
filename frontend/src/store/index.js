import Vue from 'vue'
import Vuex from 'vuex'
import * as authApi from '@/api/auth'
import * as cartApi from '@/api/cart'

Vue.use(Vuex)

export default new Vuex.Store({
  state: {
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    cartItems: []
  },
  getters: {
    isLoggedIn: state => !!state.token,
    isFarmer: state => state.user?.role === 'FARMER',
    isConsumer: state => state.user?.role === 'CONSUMER',
    username: state => state.user?.username || '',
    userId: state => state.user?.id || null,
    cartCount: state => {
      return state.cartItems.reduce((sum, item) => sum + (item.quantity || 0), 0)
    },
    cartTotal: state => {
      return state.cartItems.reduce((sum, item) => {
        return sum + (item.product?.price || 0) * (item.quantity || 0)
      }, 0)
    }
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        localStorage.setItem('token', token)
      } else {
        localStorage.removeItem('token')
      }
    },
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem('user', JSON.stringify(user))
      } else {
        localStorage.removeItem('user')
      }
    },
    SET_CART_ITEMS(state, items) {
      state.cartItems = items
    },
    ADD_CART_ITEM(state, item) {
      const existing = state.cartItems.find(i => i.id === item.id)
      if (existing) {
        existing.quantity = item.quantity
      } else {
        state.cartItems.push(item)
      }
    },
    REMOVE_CART_ITEM(state, id) {
      state.cartItems = state.cartItems.filter(i => i.id !== id)
    },
    UPDATE_CART_ITEM(state, { id, quantity }) {
      const item = state.cartItems.find(i => i.id === id)
      if (item) {
        item.quantity = quantity
      }
    },
    CLEAR_CART(state) {
      state.cartItems = []
    }
  },
  actions: {
    async login({ commit }, credentials) {
      const response = await authApi.login(credentials)
      commit('SET_TOKEN', response.token)
      const userInfo = {
        id: response.id,
        username: response.username,
        role: response.role
      }
      commit('SET_USER', userInfo)
      return response
    },
    async register({ commit }, data) {
      const response = await authApi.register(data)
      commit('SET_TOKEN', response.token)
      const userInfo = {
        id: response.id,
        username: response.username,
        role: response.role
      }
      commit('SET_USER', userInfo)
      return response
    },
    async fetchCurrentUser({ commit, state }) {
      if (state.token) {
        try {
          const response = await authApi.getCurrentUser()
          commit('SET_USER', response)
          return response
        } catch (error) {
          commit('SET_TOKEN', '')
          commit('SET_USER', null)
          throw error
        }
      }
    },
    logout({ commit }) {
      commit('SET_TOKEN', '')
      commit('SET_USER', null)
      commit('CLEAR_CART')
    },
    async fetchCart({ commit }) {
      const response = await cartApi.getCart()
      commit('SET_CART_ITEMS', response)
      return response
    },
    async addToCart({ commit }, { productId, quantity }) {
      const response = await cartApi.addToCart({ productId, quantity })
      commit('ADD_CART_ITEM', response)
      return response
    },
    async updateCartItem({ commit }, { id, quantity }) {
      const response = await cartApi.updateCartItem(id, { quantity })
      if (quantity <= 0) {
        commit('REMOVE_CART_ITEM', id)
      } else if (response && response.id) {
        commit('UPDATE_CART_ITEM', { id, quantity })
      }
      return response
    },
    async removeFromCart({ commit }, id) {
      await cartApi.removeFromCart(id)
      commit('REMOVE_CART_ITEM', id)
    }
  }
})
