export interface BlogUserProfile {
  id: number
  username: string
  displayName: string
  email: string
  avatarUrl: string
  bio: string
  role: 'ADMIN' | 'USER' | string
  emailVerified?: boolean
  status?: string
}

export function useAuth() {
  const token = useCookie<string | null>('echogarden_token', {
    maxAge: 60 * 60 * 24 * 7,
    sameSite: 'lax'
  })
  const user = useState<BlogUserProfile | null>('blogAuthUser', () => null)
  const showAuthModal = useState<boolean>('showAuthModal', () => false)
  const authModalTab = useState<'login' | 'register'>('authModalTab', () => 'login')

  const isAuthenticated = computed(() => Boolean(token.value && user.value))
  const isAdmin = computed(() => user.value?.role?.toUpperCase() === 'ADMIN')

  function openAuthModal(tab: 'login' | 'register' = 'login') {
    authModalTab.value = tab
    showAuthModal.value = true
  }

  async function authFetch<T = any>(path: string, options: any = {}): Promise<T> {
    const headers: Record<string, string> = {
      ...(options.headers || {})
    }
    if (token.value) {
      headers.Authorization = `Bearer ${token.value}`
    }
    return await $fetch<T>(useApiUrl(path), {
      ...options,
      headers
    })
  }

  async function fetchMe(): Promise<BlogUserProfile | null> {
    if (!token.value) {
      user.value = null
      return null
    }
    try {
      const profile = await authFetch<BlogUserProfile>('/auth/me')
      user.value = profile
      return profile
    } catch {
      token.value = null
      user.value = null
      return null
    }
  }

  async function login(username: string, password: string) {
    const res = await $fetch<{ token: string; user: BlogUserProfile }>(useApiUrl('/auth/login'), {
      method: 'POST',
      body: { username, password }
    })
    token.value = res.token
    user.value = res.user
    return res
  }

  async function register(payload: {
    username: string
    email: string
    captchaId: string
    captchaAnswer: string
    password: string
    confirmPassword: string
  }) {
    const res = await $fetch<{ token: string; user: BlogUserProfile }>(useApiUrl('/auth/register'), {
      method: 'POST',
      body: payload
    })
    token.value = res.token
    user.value = res.user
    return res
  }

  function logout() {
    token.value = null
    user.value = null
  }

  return {
    token,
    user,
    isAuthenticated,
    isAdmin,
    showAuthModal,
    authModalTab,
    openAuthModal,
    authFetch,
    fetchMe,
    login,
    register,
    logout
  }
}
