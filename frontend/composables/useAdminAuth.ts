export function useAdminAuth() {
  const token = useCookie<string | null>('echogarden_admin_token', {
    maxAge: 60 * 60 * 24 * 7,
    sameSite: 'lax'
  })
  const adminUser = useState<{ id: number; username: string; displayName: string } | null>('adminUser', () => null)
  const router = useRouter()

  const isAuthenticated = computed(() => Boolean(token.value))

  async function adminFetch<T = any>(path: string, options: any = {}): Promise<T> {
    const headers: Record<string, string> = {
      ...(options.headers || {})
    }
    if (token.value) {
      headers.Authorization = `Bearer ${token.value}`
    }

    try {
      return await $fetch<T>(useApiUrl(path), {
        ...options,
        headers
      })
    } catch (err: any) {
      if (err?.statusCode === 401 || err?.response?.status === 401) {
        token.value = null
        adminUser.value = null
        if (import.meta.client) {
          router.push('/admin/login')
        }
      }
      throw err
    }
  }

  async function login(username: string, password: string) {
    const res = await $fetch<{ token: string; user: { id: number; username: string; displayName: string } }>(
      useApiUrl('/admin/login'),
      {
        method: 'POST',
        body: { username, password }
      }
    )
    token.value = res.token
    adminUser.value = res.user
    return res
  }

  async function ensureAuth(): Promise<boolean> {
    if (!token.value) {
      if (import.meta.client) router.replace('/admin/login')
      return false
    }
    if (!adminUser.value) {
      try {
        adminUser.value = await adminFetch('/admin/me')
      } catch {
        return false
      }
    }
    return true
  }

  function logout() {
    token.value = null
    adminUser.value = null
    router.push('/admin/login')
  }

  return {
    token,
    adminUser,
    isAuthenticated,
    adminFetch,
    login,
    ensureAuth,
    logout
  }
}
