/** 当前登录用户角色（ADMIN / ENTERPRISE / FARMER），未登录返回空串 */
export function currentRole() {
  try {
    return JSON.parse(localStorage.getItem('user') || '{}').roleCode || ''
  } catch (e) {
    return ''
  }
}

/**
 * 是否拥有指定角色之一；ADMIN 始终视为拥有全部权限。
 * 对应后端网关过滤器 JwtAuthFilter 中的 WRITE_RULES。
 */
export function hasRole(...roles) {
  const role = currentRole()
  return role === 'ADMIN' || roles.includes(role)
}


/** 是否管理员 */
export function isAdmin() {
  return currentRole() === 'ADMIN'
}
