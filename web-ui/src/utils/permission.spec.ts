import { describe, expect, it } from 'vitest'
import { hasAnyPermission, hasPermission } from '@/utils/permission'

describe('permission utils', () => {
  const perms = ['crm:lead:list', 'student:list']

  it('hasPermission returns true when any required perm matches', () => {
    expect(hasPermission(perms, 'crm:lead:list')).toBe(true)
    expect(hasPermission(perms, ['admin:dict:list', 'student:list'])).toBe(true)
  })

  it('hasPermission returns false when no match', () => {
    expect(hasPermission(perms, 'finance:escrow:view')).toBe(false)
  })

  it('hasPermission returns true when required is empty', () => {
    expect(hasPermission(perms)).toBe(true)
    expect(hasPermission(perms, [])).toBe(true)
  })

  it('hasAnyPermission checks list membership', () => {
    expect(hasAnyPermission(perms, ['admin:dict:list', 'crm:lead:list'])).toBe(true)
    expect(hasAnyPermission(perms, ['admin:dict:list', 'bi:dashboard:view'])).toBe(false)
  })
})
