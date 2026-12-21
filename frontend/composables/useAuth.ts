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

/**
 * The auth cookie is `secure` whenever the site is actually served over
 * HTTPS (production behind TLS / reverse proxy). On a plain-HTTP local
 * preview a secure cookie would silently never be stored and login would
 * appear broken, so it stays off there.
 */
function isHttpsRequest(): boolean {
  if (import.meta.client) {
    return window.location.protocol === 'https:'
  }
  const headers = useRequestHeaders(['x-forwarded-proto'])
  return headers['x-forwarded-proto']?.split(',')[0]?.trim() === 'https'
}

let inflightMePromise: Promise<BlogUserProfile | null> | null = null

export function useAuth() {
  const token = useCookie<string | null>('echogarden_token', {
    maxAge: 60 * 60 * 24 * 7,
    sameSite: 'lax',
    path: '/',
    secure: isHttpsRequest()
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

  function clearSession() {
    token.value = null
    user.value = null
  }

  /**
   * Authenticated request with unified 401 handling: an expired/invalid
   * token always clears the local session, and write requests (which
   * require login) additionally open the login modal. Plain GETs are
   * public reads, so they never pop the modal. Pass
   * `openAuthOn401: false` to suppress the modal for a write request.
   */
  async function authFetch<T = any>(path: string, options: any = {}): Promise<T> {
    const { openAuthOn401, ...fetchOptions } = options
    const headers: Record<string, string> = {
      ...(fetchOptions.headers || {})
    }
    if (token.value) {
      headers.Authorization = `Bearer ${token.value}`
    }
    try {
      return await $fetch<T>(useApiUrl(path), {
        ...fetchOptions,
        headers
      })
    } catch (error: any) {
      if (getErrorStatus(error) === 401) {
        clearSession()
        const method = String(fetchOptions.method || 'GET').toUpperCase()
        if (openAuthOn401 ?? method !== 'GET') {
          openAuthModal('login')
        }
      }
      throw error
    }
  }

  const authLoaded = useState<boolean>('authMeLoaded', () => false)

  async function fetchMe(force = false): Promise<BlogUserProfile | null> {
    if (!token.value) {
      user.value = null
      authLoaded.value = true
      return null
    }
    if (!force && authLoaded.value && user.value) {
      return user.value
    }
    if (!force && inflightMePromise) {
      return inflightMePromise
    }
    const requestedToken = token.value
    inflightMePromise = (async () => {
      try {
        const profile = await authFetch<BlogUserProfile>('/auth/me', { openAuthOn401: false })
        if (token.value === requestedToken) {
          user.value = profile
          authLoaded.value = true
        }
        return profile
      } catch (error: any) {
        const status = getErrorStatus(error)
        if (status === 401 || status === 403) {
          clearSession()
          authLoaded.value = true
          return null
        }
        return user.value
      } finally {
        inflightMePromise = null
      }
    })()
    return inflightMePromise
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
    clearSession()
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
