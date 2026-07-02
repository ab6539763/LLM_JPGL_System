export function hasPermission(permissions: string[], required?: string | string[]): boolean {
  if (!required) return true
  const requiredList = Array.isArray(required) ? required : [required]
  if (requiredList.length === 0) return true
  return requiredList.some((perm) => permissions.includes(perm))
}

export function hasAnyPermission(permissions: string[], required: string[]): boolean {
  return required.some((perm) => permissions.includes(perm))
}
