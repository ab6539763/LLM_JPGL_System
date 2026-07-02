import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi } from '@/api/auth'
import {
  getToken,
  setToken,
  getStoredUser,
  setStoredUser,
  clearAuth,
  type StoredUser,
} from '@/utils/auth'
import type { LoginRequest } from '@/types'

export const useAuthStore = defineStore('auth', () => {
  const token = ref<string | null>(getToken())
  const user = ref<StoredUser | null>(getStoredUser())

  const isLoggedIn = computed(() => !!token.value)
  const permissions = computed(() => user.value?.permissions ?? [])
  const displayName = computed(() => user.value?.realName || user.value?.username || '')

  async function login(form: LoginRequest) {
    const data = await loginApi(form)
    token.value = data.accessToken
    setToken(data.accessToken)
    const stored: StoredUser = {
      userId: data.userId,
      tenantId: data.tenantId,
      username: data.username,
      realName: data.realName,
      roles: data.roles,
      permissions: data.permissions,
    }
    user.value = stored
    setStoredUser(stored)
    return data
  }

  function logout() {
    token.value = null
    user.value = null
    clearAuth()
  }

  function hasPermission(perm: string | string[]): boolean {
    const list = Array.isArray(perm) ? perm : [perm]
    return list.some((p) => permissions.value.includes(p))
  }

  return { token, user, isLoggedIn, permissions, displayName, login, logout, hasPermission }
})
