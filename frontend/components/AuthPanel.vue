<template>
  <section class="auth-panel" :class="`auth-panel--${variant}`" :aria-labelledby="headingId">
    <button
      v-if="showClose"
      type="button"
      class="auth-close"
      aria-label="关闭登录注册窗口"
      @click="$emit('close')"
    >
      <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" aria-hidden="true">
        <line x1="18" y1="6" x2="6" y2="18" />
        <line x1="6" y1="6" x2="18" y2="18" />
      </svg>
    </button>

    <!-- Minimal geometric brand mark (visible in modal & mobile) -->
    <div class="auth-brand" aria-hidden="true">
      <BrandMark :size="26" />
      <span class="auth-brand__text">EchoGarden</span>
    </div>

    <!-- Segmented Pill Switcher -->
    <nav class="auth-segmented" aria-label="切换登录或注册">
      <span
        class="auth-segmented__indicator"
        :class="{ 'is-register': tab === 'register' }"
        aria-hidden="true"
      ></span>
      <NuxtLink
        v-if="variant === 'page'"
        :to="loginLinkTo"
        class="auth-segmented__item"
        :class="{ 'is-active': tab === 'login' }"
      >
        登录
      </NuxtLink>
      <button
        v-else
        type="button"
        class="auth-segmented__item"
        :class="{ 'is-active': tab === 'login' }"
        @click="switchTab('login')"
      >
        登录
      </button>

      <NuxtLink
        v-if="variant === 'page'"
        :to="registerLinkTo"
        class="auth-segmented__item"
        :class="{ 'is-active': tab === 'register' }"
      >
        注册
      </NuxtLink>
      <button
        v-else
        type="button"
        class="auth-segmented__item"
        :class="{ 'is-active': tab === 'register' }"
        @click="switchTab('register')"
      >
        注册
      </button>
    </nav>

    <header class="auth-heading">
      <h1 :id="headingId">{{ tab === 'login' ? '欢迎回来' : '创建你的账号' }}</h1>
      <p class="auth-subtitle">
        {{ tab === 'login' ? '登录后即可参与文章评论、留言与点赞互动。' : '一个轻量访客身份，在回声里留下你的想法。' }}
      </p>
    </header>

    <!-- Login Form -->
    <form v-if="tab === 'login'" class="auth-form auth-form--login" novalidate @submit.prevent="submitLogin">
      <div class="auth-field">
        <label :for="`${variant}-login-account`">用户名或邮箱 <span class="auth-req" aria-hidden="true">*</span></label>
        <div class="auth-control">
          <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
            <circle cx="12" cy="8" r="4" />
            <path d="M4 21c1.4-4 4.2-6 8-6s6.6 2 8 6" />
          </svg>
          <input
            :id="`${variant}-login-account`"
            ref="loginAccountInput"
            v-model="loginForm.username"
            type="text"
            autocomplete="username"
            autocapitalize="none"
            spellcheck="false"
            placeholder="请输入用户名或邮箱"
            :aria-invalid="Boolean(fieldErrors.username)"
            :aria-describedby="fieldErrors.username ? `${variant}-login-account-error` : undefined"
            @input="delete fieldErrors.username"
          />
        </div>
        <p v-if="fieldErrors.username" :id="`${variant}-login-account-error`" class="auth-field-error">{{ fieldErrors.username }}</p>
      </div>

      <div class="auth-field">
        <label :for="`${variant}-login-password`">密码 <span class="auth-req" aria-hidden="true">*</span></label>
        <div class="auth-control">
          <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
            <rect x="4" y="10" width="16" height="11" rx="2" />
            <path d="M8 10V7a4 4 0 0 1 8 0v3" />
          </svg>
          <input
            :id="`${variant}-login-password`"
            v-model="loginForm.password"
            :type="showLoginPassword ? 'text' : 'password'"
            autocomplete="current-password"
            placeholder="请输入密码"
            :aria-invalid="Boolean(fieldErrors.password)"
            :aria-describedby="fieldErrors.password ? `${variant}-login-password-error` : undefined"
            @input="delete fieldErrors.password"
          />
          <button
            type="button"
            class="auth-eye"
            :aria-label="showLoginPassword ? '隐藏密码' : '显示密码'"
            :aria-pressed="showLoginPassword"
            @click="showLoginPassword = !showLoginPassword"
          >
            <svg v-if="showLoginPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z" />
              <circle cx="12" cy="12" r="3" />
            </svg>
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path d="M9.9 4.2A9.8 9.8 0 0 1 12 4c6.5 0 10 8 10 8a17.6 17.6 0 0 1-3.2 4.3M6.6 6.6A17.4 17.4 0 0 0 2 12s3.5 8 10 8a9.8 9.8 0 0 0 5.4-1.6" />
              <path d="M14.1 14.1a3 3 0 0 1-4.2-4.2" />
              <path d="m2 2 20 20" />
            </svg>
          </button>
        </div>
        <p v-if="fieldErrors.password" :id="`${variant}-login-password-error`" class="auth-field-error">{{ fieldErrors.password }}</p>
      </div>

      <div class="auth-options">
        <label class="auth-remember">
          <input v-model="rememberAccount" type="checkbox" />
          <span class="auth-checkbox" aria-hidden="true">
            <svg viewBox="0 0 12 12" fill="none" stroke="currentColor" stroke-width="2">
              <path d="m2 6.2 2.4 2.4L10 3.4" />
            </svg>
          </span>
          记住账号
        </label>
        <a href="https://github.com/jycicy" target="_blank" rel="noopener noreferrer" title="暂时通过 GitHub 联系站长重置">忘记密码？</a>
      </div>

      <p v-if="errorMsg" class="auth-general-error" role="alert">{{ errorMsg }}</p>

      <button type="submit" class="auth-submit" :disabled="loading">
        <span v-if="loading" class="auth-spinner" aria-hidden="true"></span>
        {{ loading ? '登录中…' : '继续' }}
      </button>
      <p class="auth-agreement auth-agreement--bottom">登录即表示你愿意友善交流与分享。</p>
    </form>

    <!-- Register Form (Compact 2-Column Grid) -->
    <form v-else class="auth-form auth-form--register" novalidate @submit.prevent="submitRegister">
      <div class="auth-row">
        <div class="auth-field">
          <label :for="`${variant}-register-username`">用户名 <span class="auth-req" aria-hidden="true">*</span></label>
          <div class="auth-control">
            <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <circle cx="12" cy="8" r="4" />
              <path d="M4 21c1.4-4 4.2-6 8-6s6.6 2 8 6" />
            </svg>
            <input
              :id="`${variant}-register-username`"
              ref="registerUsernameInput"
              v-model="regForm.username"
              type="text"
              autocomplete="username"
              autocapitalize="none"
              spellcheck="false"
              placeholder="3–32 位字母或数字"
              title="可使用字母、数字、下划线、点或短横线"
              :aria-invalid="Boolean(fieldErrors.username)"
              :aria-describedby="fieldErrors.username ? `${variant}-register-username-error` : undefined"
              @input="delete fieldErrors.username"
            />
          </div>
          <p v-if="fieldErrors.username" :id="`${variant}-register-username-error`" class="auth-field-error">{{ fieldErrors.username }}</p>
        </div>

        <div class="auth-field">
          <label :for="`${variant}-register-email`">邮箱 <span class="auth-req" aria-hidden="true">*</span></label>
          <div class="auth-control">
            <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <rect x="3" y="5" width="18" height="14" rx="2" />
              <path d="m3 7 9 6 9-6" />
            </svg>
            <input
              :id="`${variant}-register-email`"
              v-model="regForm.email"
              type="email"
              autocomplete="email"
              autocapitalize="none"
              spellcheck="false"
              placeholder="name@example.com"
              :aria-invalid="Boolean(fieldErrors.email)"
              :aria-describedby="fieldErrors.email ? `${variant}-register-email-error` : undefined"
              @input="delete fieldErrors.email"
            />
          </div>
          <p v-if="fieldErrors.email" :id="`${variant}-register-email-error`" class="auth-field-error">{{ fieldErrors.email }}</p>
        </div>
      </div>

      <div class="auth-row">
        <div class="auth-field">
          <div class="auth-label-row">
            <label :for="`${variant}-register-password`">密码 <span class="auth-req" aria-hidden="true">*</span></label>
            <div
              :id="`${variant}-password-strength`"
              class="auth-strength-inline"
              :title="regForm.password ? passwordStrength.label : '建议混合字母、数字和符号'"
              aria-live="polite"
            >
              <span class="auth-strength-bars" aria-hidden="true">
                <i :class="{ 'is-on': passwordStrength.percent >= 34, [`is-${passwordStrength.level}`]: passwordStrength.percent >= 34 }"></i>
                <i :class="{ 'is-on': passwordStrength.percent >= 67, [`is-${passwordStrength.level}`]: passwordStrength.percent >= 67 }"></i>
                <i :class="{ 'is-on': passwordStrength.percent === 100, [`is-${passwordStrength.level}`]: passwordStrength.percent === 100 }"></i>
              </span>
              <span v-if="regForm.password" class="auth-strength-text">{{ passwordStrength.label }}</span>
            </div>
          </div>
          <div class="auth-control">
            <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <rect x="4" y="10" width="16" height="11" rx="2" />
              <path d="M8 10V7a4 4 0 0 1 8 0v3" />
            </svg>
            <input
              :id="`${variant}-register-password`"
              v-model="regForm.password"
              :type="showRegPassword ? 'text' : 'password'"
              autocomplete="new-password"
              placeholder="至少 8 位"
              :aria-invalid="Boolean(fieldErrors.password)"
              :aria-describedby="fieldErrors.password ? `${variant}-register-password-error` : `${variant}-password-strength`"
              @input="delete fieldErrors.password"
            />
            <button
              type="button"
              class="auth-eye"
              :aria-label="showRegPassword ? '隐藏密码' : '显示密码'"
              :aria-pressed="showRegPassword"
              @click="showRegPassword = !showRegPassword"
            >
              <svg v-if="showRegPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                <path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7-10-7-10-7Z" />
                <circle cx="12" cy="12" r="3" />
              </svg>
              <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
                <path d="M9.9 4.2A9.8 9.8 0 0 1 12 4c6.5 0 10 8 10 8a17.6 17.6 0 0 1-3.2 4.3M6.6 6.6A17.4 17.4 0 0 0 2 12s3.5 8 10 8a9.8 9.8 0 0 0 5.4-1.6" />
                <path d="M14.1 14.1a3 3 0 0 1-4.2-4.2" />
                <path d="m2 2 20 20" />
              </svg>
            </button>
          </div>
          <p v-if="fieldErrors.password" :id="`${variant}-register-password-error`" class="auth-field-error">{{ fieldErrors.password }}</p>
        </div>

        <div class="auth-field">
          <label :for="`${variant}-register-confirm`">确认密码 <span class="auth-req" aria-hidden="true">*</span></label>
          <div class="auth-control">
            <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path d="M12 3 5 6v5c0 4.6 2.9 8.4 7 10 4.1-1.6 7-5.4 7-10V6l-7-3Z" />
              <path d="m9 12 2 2 4-4" />
            </svg>
            <input
              :id="`${variant}-register-confirm`"
              v-model="regForm.confirmPassword"
              :type="showRegPassword ? 'text' : 'password'"
              autocomplete="new-password"
              placeholder="再次输入密码"
              :aria-invalid="Boolean(fieldErrors.confirmPassword)"
              :aria-describedby="fieldErrors.confirmPassword ? `${variant}-register-confirm-error` : undefined"
              @input="delete fieldErrors.confirmPassword"
            />
            <span v-if="passwordsMatch" class="auth-match" aria-label="两次密码一致">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true">
                <path d="m5 12.5 4.5 4.5L19 7.5" />
              </svg>
            </span>
          </div>
          <p v-if="fieldErrors.confirmPassword" :id="`${variant}-register-confirm-error`" class="auth-field-error">{{ fieldErrors.confirmPassword }}</p>
        </div>
      </div>

      <!-- Compact Captcha Row -->
      <div class="auth-field">
        <label :for="`${variant}-register-captcha`">人机验证 <span class="auth-req" aria-hidden="true">*</span></label>
        <div class="auth-captcha-row">
          <div class="auth-control auth-captcha-input">
            <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
              <path d="M4 7h16M4 12h16M4 17h10" />
            </svg>
            <input
              :id="`${variant}-register-captcha`"
              v-model="regForm.captchaAnswer"
              type="text"
              inputmode="numeric"
              autocomplete="off"
              placeholder="输入右侧算式结果"
              :aria-invalid="Boolean(fieldErrors.captchaAnswer)"
              :aria-describedby="fieldErrors.captchaAnswer ? `${variant}-register-captcha-error` : undefined"
              @input="delete fieldErrors.captchaAnswer"
            />
          </div>

          <div class="auth-captcha-pill">
            <span class="auth-captcha-question">
              <template v-if="captchaLoading">加载中…</template>
              <template v-else-if="captcha">{{ captcha.question }}</template>
              <template v-else>获取失败</template>
            </span>
            <button
              type="button"
              class="auth-captcha-refresh"
              :disabled="captchaLoading"
              title="换一题"
              aria-label="更换验证码题目"
              @click="refreshCaptcha()"
            >
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
                <path d="M20 12a8 8 0 1 1-2.3-5.6" />
                <path d="M20 3v5h-5" />
              </svg>
            </button>
          </div>
        </div>
        <p v-if="fieldErrors.captchaAnswer" :id="`${variant}-register-captcha-error`" class="auth-field-error">{{ fieldErrors.captchaAnswer }}</p>
      </div>

      <p v-if="errorMsg" class="auth-general-error" role="alert">{{ errorMsg }}</p>

      <button type="submit" class="auth-submit" :disabled="loading || captchaLoading">
        <span v-if="loading" class="auth-spinner" aria-hidden="true"></span>
        {{ loading ? '创建中…' : '创建账号并登录' }}
      </button>
      <p class="auth-agreement">注册即表示你愿意友善交流；邮箱仅用于登录，不会发送验证邮件。</p>
    </form>
  </section>
</template>

<script setup lang="ts">
const props = withDefaults(defineProps<{
  initialTab?: 'login' | 'register'
  variant?: 'modal' | 'page'
  showClose?: boolean
}>(), {
  initialTab: 'login',
  variant: 'modal',
  showClose: false
})

const emit = defineEmits<{
  close: []
  success: [tab: 'login' | 'register']
  'tab-change': [tab: 'login' | 'register']
}>()

const route = useRoute()
const toast = useToast()
const { user, login, register } = useAuth()
const tab = ref<'login' | 'register'>(props.initialTab)
const headingId = computed(() => `${props.variant}-auth-heading`)

const loginLinkTo = computed(() =>
  typeof route.query.redirect === 'string'
    ? { path: '/login', query: { redirect: route.query.redirect } }
    : '/login'
)
const registerLinkTo = computed(() =>
  typeof route.query.redirect === 'string'
    ? { path: '/register', query: { redirect: route.query.redirect } }
    : '/register'
)

const loading = ref(false)
const errorMsg = ref('')
const fieldErrors = reactive<Record<string, string>>({})
const loginForm = reactive({ username: '', password: '' })
const regForm = reactive({
  username: '',
  email: '',
  captchaAnswer: '',
  password: '',
  confirmPassword: ''
})
const rememberAccount = ref(false)
const showLoginPassword = ref(false)
const showRegPassword = ref(false)
const loginAccountInput = ref<HTMLInputElement | null>(null)
const registerUsernameInput = ref<HTMLInputElement | null>(null)

const captcha = ref<{ challengeId: string; question: string } | null>(null)
const captchaLoading = ref(false)
let captchaRequest: Promise<void> | null = null

const passwordsMatch = computed(() => Boolean(regForm.password && regForm.confirmPassword && regForm.password === regForm.confirmPassword))
const passwordStrength = computed(() => {
  const value = regForm.password
  if (!value) return { percent: 0, level: 'empty', label: '' }
  let score = 0
  if (value.length >= 8) score++
  if (value.length >= 12) score++
  if (/[a-z]/.test(value) && /[A-Z]/.test(value)) score++
  if (/\d/.test(value)) score++
  if (/[^a-zA-Z0-9]/.test(value)) score++
  if (score <= 2) return { percent: 34, level: 'weak', label: '较弱' }
  if (score <= 3) return { percent: 67, level: 'medium', label: '中等' }
  return { percent: 100, level: 'strong', label: '较强' }
})

function clearErrors() {
  errorMsg.value = ''
  Object.keys(fieldErrors).forEach((key) => delete fieldErrors[key])
}

function switchTab(next: 'login' | 'register') {
  tab.value = next
  clearErrors()
  emit('tab-change', next)
  if (next === 'register') ensureCaptcha()
  nextTick(() => focusFirstField())
}

function focusFirstField() {
  if (tab.value === 'login') loginAccountInput.value?.focus({ preventScroll: true })
  else registerUsernameInput.value?.focus({ preventScroll: true })
}

function refreshCaptcha(options: { preserveError?: boolean } = {}): Promise<void> {
  if (captchaRequest) return captchaRequest
  if (!options.preserveError) delete fieldErrors.captchaAnswer
  captchaLoading.value = true
  captchaRequest = (async () => {
    try {
      captcha.value = await $fetch(useApiUrl('/auth/captcha'))
      regForm.captchaAnswer = ''
    } catch {
      captcha.value = null
    } finally {
      captchaLoading.value = false
      captchaRequest = null
    }
  })()
  return captchaRequest
}

function ensureCaptcha() {
  if (!captcha.value && !captchaLoading.value) refreshCaptcha()
}

watch(() => props.initialTab, (next) => {
  if (next !== tab.value) switchTab(next)
})

onMounted(() => {
  const remembered = window.localStorage.getItem('echogarden_remembered_account')
  if (remembered) {
    loginForm.username = remembered
    rememberAccount.value = true
  }
  if (tab.value === 'register') ensureCaptcha()
  focusFirstField()
})

async function submitLogin() {
  clearErrors()
  const username = loginForm.username.trim()
  if (!username) {
    fieldErrors.username = '请输入用户名或邮箱'
    loginAccountInput.value?.focus()
    return
  }
  if (!loginForm.password) {
    fieldErrors.password = '请输入密码'
    return
  }

  loading.value = true
  try {
    await login(username, loginForm.password)
    if (rememberAccount.value) window.localStorage.setItem('echogarden_remembered_account', username)
    else window.localStorage.removeItem('echogarden_remembered_account')
    loginForm.password = ''
    const welcomeName = user.value?.displayName || user.value?.username
    toast.success(welcomeName ? `登录成功，欢迎回来 ${welcomeName}` : '登录成功，欢迎回来')
    emit('success', 'login')
  } catch (e: any) {
    errorMsg.value = getErrorMessage(e, '登录失败，请稍后重试')
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  clearErrors()
  const username = regForm.username.trim()
  const email = regForm.email.trim()

  if (!/^[a-zA-Z0-9_.-]{3,32}$/.test(username)) {
    fieldErrors.username = '需 3–32 位字母、数字、_、. 或 -'
    registerUsernameInput.value?.focus()
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || email.length > 120) {
    fieldErrors.email = '请输入正确的邮箱地址'
    return
  }
  if (regForm.password.length < 8 || regForm.password.length > 64) {
    fieldErrors.password = '密码长度需在 8 到 64 位之间'
    return
  }
  if (regForm.password !== regForm.confirmPassword) {
    fieldErrors.confirmPassword = '两次输入的密码不一致'
    return
  }
  if (!regForm.captchaAnswer.trim()) {
    fieldErrors.captchaAnswer = '请填写验证码答案'
    return
  }
  if (!captcha.value) {
    errorMsg.value = '验证码题目获取失败，请点击刷新重试'
    return
  }

  loading.value = true
  try {
    await register({
      username,
      email,
      captchaId: captcha.value.challengeId,
      captchaAnswer: regForm.captchaAnswer.trim(),
      password: regForm.password,
      confirmPassword: regForm.confirmPassword
    })
    regForm.password = ''
    regForm.confirmPassword = ''
    regForm.captchaAnswer = ''
    captcha.value = null
    toast.success('注册成功，欢迎来到 EchoGarden')
    emit('success', 'register')
  } catch (e: any) {
    const backendMessage = getBackendError(e)
    const message = backendMessage || getErrorMessage(e, '注册失败，请稍后重试')
    if (backendMessage?.includes('验证码')) fieldErrors.captchaAnswer = backendMessage
    else if (backendMessage?.includes('不一致') || backendMessage?.includes('再次输入')) fieldErrors.confirmPassword = backendMessage
    else if (backendMessage?.includes('密码')) fieldErrors.password = backendMessage
    else if (backendMessage?.includes('用户名')) fieldErrors.username = backendMessage
    else if (backendMessage?.includes('邮箱')) fieldErrors.email = backendMessage
    else errorMsg.value = message

    captcha.value = null
    await refreshCaptcha({ preserveError: true })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-panel {
  --ap-surface: #FFFFFF;
  --ap-input-bg: rgba(255, 255, 255, 0.72);
  --ap-ink: #141413;
  --ap-ink-2: #66645E;
  --ap-ink-3: #9A968E;
  --ap-border: rgba(20, 20, 19, 0.11);
  --ap-border-focus: #141413;
  --ap-ring: rgba(20, 20, 19, 0.08);
  --ap-seg-bg: rgba(20, 20, 19, 0.055);
  --ap-seg-thumb: #FFFFFF;
  --ap-cta-bg: #141413;
  --ap-cta-hover: #2A2A27;
  --ap-cta-ink: #FAF9F7;
  --ap-accent: #6366F1;
  --ap-danger: #DC2626;

  color-scheme: light;
  position: relative;
  width: 100%;
  color: var(--ap-ink);
  animation: auth-enter 0.42s cubic-bezier(0.16, 1, 0.3, 1) both;
}

.dark .auth-panel {
  --ap-surface: #16161A;
  --ap-input-bg: rgba(255, 255, 255, 0.045);
  --ap-ink: #F4F3EF;
  --ap-ink-2: #A19E97;
  --ap-ink-3: #6D6A64;
  --ap-border: rgba(255, 255, 255, 0.11);
  --ap-border-focus: rgba(244, 243, 239, 0.58);
  --ap-ring: rgba(244, 243, 239, 0.12);
  --ap-seg-bg: rgba(255, 255, 255, 0.06);
  --ap-seg-thumb: #242429;
  --ap-cta-bg: #F4F3EF;
  --ap-cta-hover: #FFFFFF;
  --ap-cta-ink: #111113;
  --ap-accent: #818CF8;

  color-scheme: dark;
}

.auth-panel--page {
  display: flex;
  flex-direction: column;
  flex: 1;
  max-width: 100%;
  margin-inline: auto;
}

.auth-panel--modal {
  max-width: 28rem;
  max-height: calc(100dvh - 2rem);
  overflow-y: auto;
  overscroll-behavior: contain;
  padding: clamp(1.35rem, 3.5vw, 1.85rem);
  border: 1px solid var(--ap-border);
  border-radius: 1.5rem;
  background: var(--ap-surface);
  box-shadow: 0 28px 80px -28px rgba(17, 17, 19, 0.38);
}

.auth-close {
  position: absolute;
  z-index: 2;
  top: 1rem;
  right: 1rem;
  display: grid;
  width: 2.1rem;
  height: 2.1rem;
  place-items: center;
  border-radius: 999px;
  color: var(--ap-ink-2);
  background: var(--ap-seg-bg);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.auth-close:hover {
  color: var(--ap-ink);
  transform: rotate(90deg);
}

/* Brand Mark (shown in modal or mobile page) */
.auth-brand {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-bottom: 1.1rem;
}

.auth-panel--page .auth-brand {
  display: none;
}

.auth-brand__mark {
  display: grid;
  width: 1.85rem;
  height: 1.85rem;
  place-items: center;
  border: 1px solid var(--ap-border);
  border-radius: 999px;
  background: var(--ap-input-bg);
  color: var(--ap-ink);
}

.auth-brand__mark svg {
  width: 1.1rem;
  height: 1.1rem;
}

.auth-brand__text {
  font-size: 0.9rem;
  font-weight: 650;
  letter-spacing: -0.02em;
}

/* Segmented Pill Switcher */
.auth-segmented {
  position: relative;
  display: grid;
  grid-template-columns: 1fr 1fr;
  width: 11.5rem;
  margin-inline: auto;
  padding: 0.22rem;
  border-radius: 999px;
  background: var(--ap-seg-bg);
  border: 1px solid var(--ap-border);
}

.auth-segmented__indicator {
  position: absolute;
  top: 0.22rem;
  bottom: 0.22rem;
  left: 0.22rem;
  width: calc(50% - 0.22rem);
  border-radius: 999px;
  background: var(--ap-seg-thumb);
  box-shadow: 0 2px 8px -2px rgba(0, 0, 0, 0.14);
  transition: transform 0.28s cubic-bezier(0.22, 1, 0.36, 1);
}

.auth-segmented__indicator.is-register {
  transform: translateX(100%);
}

.auth-segmented__item {
  position: relative;
  z-index: 1;
  display: grid;
  place-items: center;
  height: 1.95rem;
  border-radius: 999px;
  color: var(--ap-ink-2);
  font-size: 0.8rem;
  font-weight: 600;
  text-decoration: none;
  cursor: pointer;
  transition: color 0.2s ease;
}

.auth-segmented__item.is-active {
  color: var(--ap-ink);
}

/* Heading */
.auth-heading {
  margin-top: 1.2rem;
  text-align: center;
}

.auth-heading h1 {
  color: var(--ap-ink);
  font-size: clamp(1.65rem, 3.6vw, 2.05rem);
  font-weight: 700;
  line-height: 1.15;
  letter-spacing: -0.035em;
}

.auth-subtitle {
  margin-top: 0.4rem;
  color: var(--ap-ink-2);
  font-size: 0.82rem;
  line-height: 1.5;
}

/* Form Layout */
.auth-form {
  display: grid;
  gap: 0.9rem;
  margin-top: 1.35rem;
}

.auth-form--register {
  gap: 0.78rem;
  margin-top: 1.2rem;
}

.auth-panel--page .auth-form--login {
  gap: 1.1rem;
  margin-top: 1.65rem;
  flex: 1;
}

.auth-panel--page .auth-form--register {
  flex: 1;
}

.auth-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.72rem;
  align-items: start;
}

.auth-field {
  min-width: 0;
}

.auth-field > label,
.auth-label-row label {
  display: block;
  margin-bottom: 0.36rem;
  color: var(--ap-ink-2);
  font-size: 0.76rem;
  font-weight: 600;
  letter-spacing: 0.01em;
}

.auth-label-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.5rem;
  margin-bottom: 0.36rem;
}

.auth-label-row label {
  margin-bottom: 0;
}

.auth-req {
  color: var(--ap-danger);
}

.auth-control {
  position: relative;
}

.auth-control__icon {
  position: absolute;
  z-index: 1;
  top: 50%;
  left: 0.82rem;
  width: 0.98rem;
  height: 0.98rem;
  color: var(--ap-ink-3);
  pointer-events: none;
  transform: translateY(-50%);
  transition: color 0.2s ease;
}

.auth-control input {
  width: 100%;
  min-width: 0;
  height: 2.75rem;
  box-sizing: border-box;
  padding: 0 2.45rem 0 2.35rem;
  border: 1px solid var(--ap-border);
  border-radius: 0.75rem;
  outline: none;
  background: var(--ap-input-bg);
  color: var(--ap-ink);
  font-size: 0.88rem;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease;
}

.auth-control input:-webkit-autofill,
.auth-control input:-webkit-autofill:hover,
.auth-control input:-webkit-autofill:focus {
  -webkit-text-fill-color: var(--ap-ink);
  box-shadow: 0 0 0 1000px var(--ap-surface) inset;
  caret-color: var(--ap-ink);
  transition: background-color 9999s ease-out;
}

.auth-control input::placeholder {
  color: var(--ap-ink-3);
  font-size: 0.82rem;
}

.auth-control:focus-within .auth-control__icon {
  color: var(--ap-ink);
}

.auth-control input:focus {
  border-color: var(--ap-border-focus);
  background: var(--ap-surface);
  box-shadow: 0 0 0 3.5px var(--ap-ring);
}

.dark .auth-control input:focus {
  background: rgba(255, 255, 255, 0.065);
}

.auth-control input[aria-invalid='true'] {
  border-color: rgba(220, 38, 38, 0.7);
  box-shadow: 0 0 0 3.5px rgba(220, 38, 38, 0.1);
}

.auth-eye {
  position: absolute;
  top: 50%;
  right: 0.55rem;
  display: grid;
  width: 1.75rem;
  height: 1.75rem;
  place-items: center;
  border-radius: 0.5rem;
  color: var(--ap-ink-3);
  cursor: pointer;
  transform: translateY(-50%);
  transition: color 0.18s ease, background 0.18s ease;
}

.auth-eye svg {
  width: 0.98rem;
  height: 0.98rem;
}

.auth-eye:hover {
  color: var(--ap-ink);
  background: var(--ap-seg-bg);
}

.auth-match {
  position: absolute;
  top: 50%;
  right: 0.72rem;
  display: grid;
  width: 1.25rem;
  height: 1.25rem;
  place-items: center;
  border-radius: 999px;
  background: rgba(99, 102, 241, 0.14);
  color: var(--ap-accent);
  transform: translateY(-50%);
}

.auth-match svg {
  width: 0.75rem;
  height: 0.75rem;
}

.auth-field-error {
  margin-top: 0.3rem;
  color: var(--ap-danger);
  font-size: 0.7rem;
  line-height: 1.4;
}

/* Inline Strength Indicator */
.auth-strength-inline {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}

.auth-strength-bars {
  display: inline-flex;
  gap: 0.18rem;
}

.auth-strength-bars i {
  display: block;
  width: 0.78rem;
  height: 0.2rem;
  border-radius: 999px;
  background: var(--ap-border);
  transition: background 0.25s ease;
}

.auth-strength-bars i.is-weak { background: #E11D48; }
.auth-strength-bars i.is-medium { background: #F59E0B; }
.auth-strength-bars i.is-strong { background: var(--ap-accent); }

.auth-strength-text {
  color: var(--ap-ink-3);
  font-size: 0.66rem;
  font-weight: 550;
}

/* Captcha Compact Row */
.auth-captcha-row {
  display: flex;
  align-items: stretch;
  gap: 0.6rem;
}

.auth-captcha-input {
  flex: 1;
  min-width: 0;
}

.auth-captcha-input input {
  padding-right: 0.75rem;
}

.auth-captcha-pill {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  height: 2.75rem;
  padding: 0 0.45rem 0 0.85rem;
  border: 1px solid var(--ap-border);
  border-radius: 0.75rem;
  background: var(--ap-input-bg);
  color: var(--ap-ink);
  flex-shrink: 0;
}

.auth-captcha-question {
  font-family: SFMono-Regular, Menlo, Consolas, ui-monospace, "Liberation Mono", monospace;
  font-size: 0.82rem;
  font-weight: 600;
  white-space: nowrap;
}

.auth-captcha-refresh {
  display: grid;
  width: 1.9rem;
  height: 1.9rem;
  place-items: center;
  border-radius: 0.52rem;
  color: var(--ap-ink-2);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, transform 0.3s ease;
}

.auth-captcha-refresh svg {
  width: 0.9rem;
  height: 0.9rem;
}

.auth-captcha-refresh:hover:not(:disabled) {
  color: var(--ap-ink);
  background: var(--ap-seg-bg);
}

.auth-captcha-refresh:hover:not(:disabled) svg {
  transform: rotate(75deg);
}

.auth-captcha-refresh:disabled {
  opacity: 0.45;
  cursor: wait;
}

/* Login Options */
.auth-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-top: -0.1rem;
  font-size: 0.78rem;
}

.auth-remember {
  display: inline-flex;
  align-items: center;
  gap: 0.45rem;
  color: var(--ap-ink-2);
  cursor: pointer;
  user-select: none;
}

.auth-remember input {
  position: absolute;
  opacity: 0;
  pointer-events: none;
}

.auth-checkbox {
  display: grid;
  width: 1rem;
  height: 1rem;
  place-items: center;
  border: 1px solid var(--ap-border);
  border-radius: 0.3rem;
  background: var(--ap-input-bg);
  color: transparent;
  transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease;
}

.auth-checkbox svg {
  width: 0.65rem;
  height: 0.65rem;
}

.auth-remember input:checked + .auth-checkbox {
  border-color: var(--ap-cta-bg);
  background: var(--ap-cta-bg);
  color: var(--ap-cta-ink);
}

.auth-remember input:focus-visible + .auth-checkbox {
  box-shadow: 0 0 0 3px var(--ap-ring);
}

.auth-options a {
  color: var(--ap-ink-2);
  font-weight: 550;
  text-decoration: none;
  transition: color 0.18s ease;
}

.auth-options a:hover {
  color: var(--ap-ink);
  text-decoration: underline;
  text-underline-offset: 0.22rem;
}

/* Errors & Submit */
.auth-general-error {
  padding: 0.65rem 0.85rem;
  border: 1px solid rgba(220, 38, 38, 0.22);
  border-radius: 0.75rem;
  background: rgba(220, 38, 38, 0.07);
  color: var(--ap-danger);
  font-size: 0.76rem;
  line-height: 1.5;
}

.auth-submit {
  display: flex;
  width: 100%;
  height: 2.85rem;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  margin-top: 0.15rem;
  border-radius: 0.78rem;
  background: var(--ap-cta-bg);
  color: var(--ap-cta-ink);
  font-size: 0.9rem;
  font-weight: 600;
  letter-spacing: 0.01em;
  box-shadow: 0 10px 24px -14px rgba(0, 0, 0, 0.45);
  cursor: pointer;
  transition: background 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease, opacity 0.2s ease;
}

.auth-submit:hover:not(:disabled) {
  background: var(--ap-cta-hover);
  transform: translateY(-1px);
  box-shadow: 0 14px 28px -14px rgba(0, 0, 0, 0.5);
}

.auth-submit:active:not(:disabled) {
  transform: translateY(0) scale(0.992);
}

.auth-submit:disabled {
  cursor: not-allowed;
  opacity: 0.58;
}

.auth-spinner {
  width: 0.95rem;
  height: 0.95rem;
  border: 2px solid color-mix(in srgb, var(--ap-cta-ink) 35%, transparent);
  border-top-color: var(--ap-cta-ink);
  border-radius: 999px;
  animation: auth-spin 0.7s linear infinite;
}

.auth-agreement {
  color: var(--ap-ink-3);
  font-size: 0.68rem;
  line-height: 1.5;
  text-align: center;
}

.auth-panel--page .auth-agreement {
  margin-top: auto;
  padding-top: 0.35rem;
}

@keyframes auth-enter {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes auth-spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 519px) {
  .auth-row {
    grid-template-columns: 1fr;
    gap: 0.72rem;
  }

  .auth-panel--modal {
    padding: 1.15rem;
  }
}
</style>
