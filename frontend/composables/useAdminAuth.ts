export function useAdminAuth() {
  const { token, user, isAdmin, authFetch, fetchMe, login: unifiedLogin, logout: unifiedLogout } = useAuth()
  const router = useRouter()

  const isAuthenticated = computed(() => Boolean(token.value) && isAdmin.value)

  async function adminFetch<T = any>(path: string, options: any = {}): Promise<T> {
    try {
      return await authFetch<T>(path, options)
    } catch (err: any) {
      const code = err?.statusCode || err?.response?.status
      if (code === 401 || code === 403) {
        if (import.meta.client) {
          router.push('/admin/login')
        }
      }
      throw err
    }
  }

  async function login(username: string, password: string) {
    const res = await $fetch<{ token: string; user: any }>(useApiUrl('/admin/login'), {
      method: 'POST',
      body: { username, password }
    })
    token.value = res.token
    user.value = res.user
    return res
  }

  async function ensureAuth(): Promise<boolean> {
    if (!token.value) {
      if (import.meta.client) router.replace('/admin/login')
      return false
    }
    const profile = user.value || (await fetchMe())
    if (!profile || profile.role?.toUpperCase() !== 'ADMIN') {
      if (import.meta.client) router.replace('/admin/login')
      return false
    }
    return true
  }

  function logout() {
    unifiedLogout()
    router.push('/admin/login')
  }

  return {
    token,
    adminUser: user,
    isAuthenticated,
    adminFetch,
    login,
    ensureAuth,
    logout
  }
}
