import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import * as authApi from '@/api/auth'
import { useChatStore } from '@/stores/chat'

const TOKEN_KEY = 'auth_token'
const USER_KEY = 'auth_user'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem(TOKEN_KEY) || '')
  const user = ref(JSON.parse(localStorage.getItem(USER_KEY) || 'null'))

  const isLoggedIn = computed(() => !!token.value)

  const setSession = (resp) => {
    // resp may be token string or object
    const t = (resp && (resp.token || resp.accessToken)) || (typeof resp === 'string' ? resp : null)
    const u = (resp && resp.user) || resp || null
    token.value = t || ''
    user.value = u || null
    if (token.value) localStorage.setItem(TOKEN_KEY, token.value)
    else localStorage.removeItem(TOKEN_KEY)
    if (user.value) localStorage.setItem(USER_KEY, JSON.stringify(user.value))
    else localStorage.removeItem(USER_KEY)
  }

  const login = async (payload) => {
    const data = await authApi.login(payload)
    setSession(data)
    try {
      const chatStore = useChatStore()
      const u = user.value || (data && (data.user || data))
      const id = u && (u.id || u.userId || u.uid)
      if (id && typeof chatStore.setCurrentSession === 'function') {
        await chatStore.setCurrentSession(id)
      }
    } catch (e) {
      // ignore
    }
    return data
  }

  const register = async (payload) => {
    const data = await authApi.register(payload)
    setSession(data)
    try {
      const chatStore = useChatStore()
      const u = user.value || (data && (data.user || data))
      const id = u && (u.id || u.userId || u.uid)
      if (id && typeof chatStore.setCurrentSession === 'function') {
        await chatStore.setCurrentSession(id)
      }
    } catch (e) {
      // ignore
    }
    return data
  }

  const logout = () => {
    token.value = ''
    user.value = null
    localStorage.removeItem(TOKEN_KEY)
    localStorage.removeItem(USER_KEY)
  }

  return { token, user, isLoggedIn, login, register, logout, setSession }
})
