import { reactive, computed } from 'vue'
import { authApi } from '../api'

const TOKEN_KEY = 'lf_token'
const USER_KEY = 'lf_user'

function readUser() {
  try {
    return JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  } catch (e) {
    return null
  }
}

const state = reactive({
  token: localStorage.getItem(TOKEN_KEY) || '',
  user: readUser()
})

const isLoggedIn = computed(() => !!state.token)
const isAdmin = computed(() => state.user?.role === 'ADMIN')

function persistAuth(token, user) {
  state.token = token
  state.user = user
  localStorage.setItem(TOKEN_KEY, token)
  localStorage.setItem(USER_KEY, JSON.stringify(user))
}

function logout() {
  state.token = ''
  state.user = null
  localStorage.removeItem(TOKEN_KEY)
  localStorage.removeItem(USER_KEY)
}

export function useAuthStore() {
  return {
    state,
    isLoggedIn,
    isAdmin,
    async login(form) {
      const data = await authApi.login(form)
      persistAuth(data.token, data.user)
      return data.user
    },
    async register(form) {
      const data = await authApi.register(form)
      persistAuth(data.token, data.user)
      return data.user
    },
    async fetchMe() {
      if (!state.token) return null
      try {
        const user = await authApi.me()
        state.user = user
        localStorage.setItem(USER_KEY, JSON.stringify(user))
        return user
      } catch (e) {
        logout()
        return null
      }
    },
    async updateProfile(form) {
      const user = await authApi.updateProfile(form)
      state.user = user
      localStorage.setItem(USER_KEY, JSON.stringify(user))
      return user
    },
    logout
  }
}
