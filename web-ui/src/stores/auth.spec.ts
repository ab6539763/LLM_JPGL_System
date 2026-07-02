import { describe, expect, it, beforeEach } from 'vitest'
import { setActivePinia, createPinia } from 'pinia'
import { useAuthStore } from '@/stores/auth'
import { clearAuth, setStoredUser, setToken } from '@/utils/auth'

describe('auth store', () => {
  beforeEach(() => {
    setActivePinia(createPinia())
    clearAuth()
  })

  it('isLoggedIn is false without token', () => {
    const store = useAuthStore()
    expect(store.isLoggedIn).toBe(false)
  })

  it('hasPermission checks stored permissions', () => {
    setStoredUser({
      userId: 1,
      tenantId: 1001,
      username: 'admin',
      realName: '管理员',
      roles: ['ADMIN'],
      permissions: ['crm:lead:list', 'student:list'],
    })
    const store = useAuthStore()
    expect(store.hasPermission('crm:lead:list')).toBe(true)
    expect(store.hasPermission('finance:escrow:view')).toBe(false)
  })

  it('logout clears session', () => {
    setToken('test-token')
    setStoredUser({
      userId: 1,
      tenantId: 1001,
      username: 'admin',
      realName: '管理员',
      roles: ['ADMIN'],
      permissions: ['crm:lead:list'],
    })
    const store = useAuthStore()
    expect(store.isLoggedIn).toBe(true)
    store.logout()
    expect(store.isLoggedIn).toBe(false)
    expect(store.permissions).toEqual([])
  })
})
