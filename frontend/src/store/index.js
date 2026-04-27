import Vue from 'vue'
import Vuex from 'vuex'

Vue.use(Vuex)

const userKey = 'cloths_user'
const tokenKey = 'cloths_token'
const permissionsKey = 'cloths_permissions'

export default new Vuex.Store({
  state: {
    user: JSON.parse(localStorage.getItem(userKey) || 'null'),
    permissions: JSON.parse(localStorage.getItem(permissionsKey) || '[]')
  },
  
  mutations: {
    SET_USER(state, user) {
      state.user = user
      if (user) {
        localStorage.setItem(userKey, JSON.stringify(user))
      } else {
        localStorage.removeItem(userKey)
      }
    },
    
    SET_PERMISSIONS(state, permissions) {
      state.permissions = permissions || []
      if (permissions && permissions.length > 0) {
        localStorage.setItem(permissionsKey, JSON.stringify(permissions))
      } else {
        localStorage.removeItem(permissionsKey)
      }
    },
    
    LOGOUT(state) {
      state.user = null
      state.permissions = []
      localStorage.removeItem(userKey)
      localStorage.removeItem(tokenKey)
      localStorage.removeItem(permissionsKey)
    }
  },
  
  actions: {
    login({ commit }, userInfo) {
      commit('SET_USER', userInfo.user)
      commit('SET_PERMISSIONS', userInfo.permissions)
    },
    
    logout({ commit }) {
      commit('LOGOUT')
    }
  },
  
  getters: {
    isLoggedIn: state => !!state.user,
    username: state => state.user?.username || '',
    realName: state => state.user?.realName || '',
    userId: state => state.user?.userId || null,
    permissions: state => state.permissions,
    
    hasPermission: state => (permission) => {
      if (!permission || permission === '') {
        return true
      }
      if (!state.permissions || state.permissions.length === 0) {
        return false
      }
      return state.permissions.includes(permission)
    },
    
    hasAnyPermission: state => (permissions) => {
      if (!permissions || permissions.length === 0) {
        return true
      }
      if (!state.permissions || state.permissions.length === 0) {
        return false
      }
      return permissions.some(p => state.permissions.includes(p))
    }
  }
})
