<template>
  <section class="auth-panel" :class="`auth-panel--${variant}`" :aria-labelledby="headingId">
    <button
      v-if="showClose"
      type="button"
      class="auth-close"
      aria-label="关闭登录注册窗口"
      @click="$emit('close')"
    >
      <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" aria-hidden="true">
        <line x1="18" y1="6" x2="6" y2="18" />
        <line x1="6" y1="6" x2="18" y2="18" />
      </svg>
    </button>

    <div v-if="variant === 'modal'" class="auth-brand" aria-hidden="true">
      <span class="auth-brand__mark">
        <img src="/avatar.jpg" alt="" />
      </span>
      <span>
        <strong>EchoGarden</strong>
        <small>GARDEN ACCESS</small>
      </span>
    </div>

    <nav class="auth-segmented" aria-label="登录或注册">
      <template v-if="variant === 'page'">
        <NuxtLink to="/login" :class="{ 'is-active': tab === 'login' }" :aria-current="tab === 'login' ? 'page' : undefined">登录</NuxtLink>
        <NuxtLink to="/register" :class="{ 'is-active': tab === 'register' }" :aria-current="tab === 'register' ? 'page' : undefined">注册</NuxtLink>
      </template>
      <template v-else>
        <button type="button" :class="{ 'is-active': tab === 'login' }" :aria-pressed="tab === 'login'" @click="switchTab('login')">登录</button>
        <button type="button" :class="{ 'is-active': tab === 'register' }" :aria-pressed="tab === 'register'" @click="switchTab('register')">注册</button>
      </template>
    </nav>

    <header class="auth-heading">
      <p class="auth-eyebrow">{{ tab === 'login' ? 'WELCOME BACK' : 'CREATE ACCOUNT' }}</p>
      <h1 :id="headingId">{{ tab === 'login' ? '欢迎回来' : '创建账户' }}</h1>
      <p class="auth-subtitle">
        {{ tab === 'login' ? '登录后可参与评论、留言和点赞。' : '注册一个访客身份，在花园里留下你的回声。' }}
      </p>
    </header>

    <form v-if="tab === 'login'" class="auth-form" novalidate @submit.prevent="submitLogin">
      <div class="auth-field">
        <label :for="`${variant}-login-account`">电子邮件 / 用户名 <span aria-hidden="true">*</span></label>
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
        <label :for="`${variant}-login-password`">密码 <span aria-hidden="true">*</span></label>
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
            {{ showLoginPassword ? '隐藏' : '显示' }}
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
        {{ loading ? '登录中…' : '登录' }}
      </button>
    </form>

    <form v-else class="auth-form" novalidate @submit.prevent="submitRegister">
      <div class="auth-field">
        <label :for="`${variant}-register-username`">用户名 <span aria-hidden="true">*</span></label>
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
            placeholder="英文、数字，3–32 位"
            :aria-invalid="Boolean(fieldErrors.username)"
            :aria-describedby="fieldErrors.username ? `${variant}-register-username-error` : `${variant}-register-username-hint`"
            @input="delete fieldErrors.username"
          />
        </div>
        <p v-if="fieldErrors.username" :id="`${variant}-register-username-error`" class="auth-field-error">{{ fieldErrors.username }}</p>
        <p v-else :id="`${variant}-register-username-hint`" class="auth-field-hint">可使用字母、数字、下划线、点或短横线，之后可在个人资料页设置昵称。</p>
      </div>

      <div class="auth-field">
        <label :for="`${variant}-register-email`">Email <span aria-hidden="true">*</span></label>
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
            placeholder="用于登录的邮箱"
            :aria-invalid="Boolean(fieldErrors.email)"
            :aria-describedby="fieldErrors.email ? `${variant}-register-email-error` : undefined"
            @input="delete fieldErrors.email"
          />
        </div>
        <p v-if="fieldErrors.email" :id="`${variant}-register-email-error`" class="auth-field-error">{{ fieldErrors.email }}</p>
      </div>

      <div class="auth-field">
        <label :for="`${variant}-register-password`">密码 <span aria-hidden="true">*</span></label>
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
            {{ showRegPassword ? '隐藏' : '显示' }}
          </button>
        </div>
        <div :id="`${variant}-password-strength`" class="auth-strength" aria-live="polite">
          <span class="auth-strength__track" aria-hidden="true">
            <span :style="{ width: `${passwordStrength.percent}%` }" :class="`is-${passwordStrength.level}`"></span>
          </span>
          <span>{{ regForm.password ? passwordStrength.label : '建议混合字母、数字和符号' }}</span>
        </div>
        <p v-if="fieldErrors.password" :id="`${variant}-register-password-error`" class="auth-field-error">{{ fieldErrors.password }}</p>
      </div>

      <div class="auth-field">
        <label :for="`${variant}-register-confirm`">确认密码 <span aria-hidden="true">*</span></label>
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

      <div class="auth-field">
        <div class="auth-captcha-label">
          <label :for="`${variant}-register-captcha`">
            验证码：<span v-if="captchaLoading">题目加载中…</span><span v-else-if="captcha">{{ captcha.question }}</span><span v-else>题目获取失败</span>
            <span aria-hidden="true">*</span>
          </label>
          <button type="button" :disabled="captchaLoading" @click="refreshCaptcha()">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
              <path d="M20 12a8 8 0 1 1-2.3-5.6" />
              <path d="M20 3v5h-5" />
            </svg>
            换一题
          </button>
        </div>
        <div class="auth-control">
          <svg class="auth-control__icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
            <path d="M4 7h16M4 12h16M4 17h10" />
          </svg>
          <input
            :id="`${variant}-register-captcha`"
            v-model="regForm.captchaAnswer"
            type="text"
            inputmode="numeric"
            autocomplete="off"
            placeholder="请输入计算结果"
            :aria-invalid="Boolean(fieldErrors.captchaAnswer)"
            :aria-describedby="fieldErrors.captchaAnswer ? `${variant}-register-captcha-error` : undefined"
            @input="delete fieldErrors.captchaAnswer"
          />
        </div>
        <p v-if="fieldErrors.captchaAnswer" :id="`${variant}-register-captcha-error`" class="auth-field-error">{{ fieldErrors.captchaAnswer }}</p>
      </div>

      <p v-if="errorMsg" class="auth-general-error" role="alert">{{ errorMsg }}</p>

      <button type="submit" class="auth-submit" :disabled="loading || captchaLoading">
        <span v-if="loading" class="auth-spinner" aria-hidden="true"></span>
        {{ loading ? '注册中…' : '注册并登录' }}
      </button>
      <p class="auth-agreement">注册即表示你愿意友善交流；邮箱本轮仅用于登录，不会发送验证邮件。</p>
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

const { login, register } = useAuth()
const tab = ref<'login' | 'register'>(props.initialTab)
const headingId = computed(() => `${props.variant}-auth-heading`)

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
  if (score <= 2) return { percent: 34, level: 'weak', label: '强度较弱' }
  if (score <= 3) return { percent: 67, level: 'medium', label: '强度中等' }
  return { percent: 100, level: 'strong', label: '强度较强' }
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
    fieldErrors.username = '用户名需 3–32 位，仅支持字母、数字、下划线、点或短横线'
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
    errorMsg.value = '验证码题目获取失败，请点击“换一题”重试'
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
  color-scheme: light;
  position: relative;
  width: 100%;
  color: var(--text);
  animation: auth-enter 0.45s cubic-bezier(0.16, 1, 0.3, 1) both;
}

.auth-panel--page {
  max-width: 25rem;
  margin-inline: auto;
}

.auth-panel--modal {
  max-width: 27.5rem;
  max-height: calc(100dvh - 2rem);
  overflow-y: auto;
  overscroll-behavior: contain;
  padding: clamp(1.35rem, 4vw, 2rem);
  border: 1px solid #e6dfd2;
  border-radius: 1.5rem;
  background: #fffdf8;
  box-shadow: 0 24px 70px -30px rgba(26, 22, 19, 0.38), 0 2px 10px rgba(26, 22, 19, 0.06);
  backdrop-filter: blur(24px) saturate(160%);
  -webkit-backdrop-filter: blur(24px) saturate(160%);
}

.dark .auth-panel {
  color-scheme: dark;
}

.dark .auth-panel--modal {
  border-color: rgba(255, 255, 255, 0.09);
  background: #1c1a17;
  box-shadow: 0 28px 80px -24px rgba(0, 0, 0, 0.78);
}

.auth-close {
  position: absolute;
  z-index: 2;
  top: 1rem;
  right: 1rem;
  display: grid;
  width: 2.25rem;
  height: 2.25rem;
  place-items: center;
  border-radius: 999px;
  color: var(--text-secondary);
  background: color-mix(in srgb, var(--text) 4%, transparent);
  cursor: pointer;
  transition: color 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.auth-close:hover {
  color: var(--text);
  background: color-mix(in srgb, var(--text) 8%, transparent);
  transform: rotate(4deg);
}

.auth-brand {
  display: flex;
  align-items: center;
  gap: 0.7rem;
  width: fit-content;
}

.auth-brand__mark {
  position: relative;
  display: grid;
  width: 2.65rem;
  height: 2.65rem;
  place-items: center;
  border-radius: 999px;
  background: #eef0e8;
  box-shadow: 0 0 0 1px #e0d9ca, 0 8px 20px -14px rgba(26, 22, 19, 0.45);
}

.auth-brand__mark::after {
  position: absolute;
  inset: -0.34rem;
  border: 1px solid color-mix(in srgb, var(--accent) 22%, transparent);
  border-radius: inherit;
  content: '';
  animation: auth-orbit 18s linear infinite;
}

.auth-brand__mark img {
  width: 2.25rem;
  height: 2.25rem;
  border-radius: inherit;
  object-fit: cover;
}

.auth-brand strong,
.auth-brand small {
  display: block;
  line-height: 1.15;
}

.auth-brand strong {
  font-size: 0.95rem;
  font-weight: 700;
  letter-spacing: -0.01em;
}

.auth-brand small {
  margin-top: 0.18rem;
  color: var(--text-muted);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.58rem;
  letter-spacing: 0.18em;
}

.auth-heading {
  margin-top: 1.65rem;
  text-align: left;
}

.auth-panel--modal .auth-heading {
  margin-top: 1.45rem;
}

.auth-eyebrow {
  color: #68765f;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.64rem;
  font-weight: 700;
  letter-spacing: 0.24em;
}

.auth-heading h1 {
  margin-top: 0.65rem;
  color: var(--text);
  font-size: clamp(2rem, 6vw, 2.45rem);
  font-weight: 600;
  line-height: 1.12;
  letter-spacing: -0.045em;
}

.auth-switch-line {
  margin-top: 0.85rem;
  color: var(--text-secondary);
  font-size: 0.92rem;
}

.auth-switch-line a,
.auth-switch-line button {
  margin-left: 0.25rem;
  color: var(--accent);
  font-weight: 700;
  cursor: pointer;
}

.auth-switch-line a:hover,
.auth-switch-line button:hover {
  text-decoration: underline;
  text-underline-offset: 0.22rem;
}

.auth-subtitle {
  margin-top: 0.55rem;
  color: var(--text-muted);
  font-size: 0.9rem;
  line-height: 1.6;
}

.auth-form {
  display: grid;
  gap: 1.05rem;
  margin-top: 1.75rem;
}

.auth-field > label,
.auth-captcha-label label {
  display: block;
  margin-bottom: 0.48rem;
  color: var(--text-secondary);
  font-size: 0.8125rem;
  font-weight: 600;
  letter-spacing: 0.01em;
}

.auth-field > label span,
.auth-captcha-label label > span:last-child {
  color: #dc2626;
}

.auth-control {
  position: relative;
}

.auth-control__icon {
  position: absolute;
  z-index: 1;
  top: 50%;
  left: 0.95rem;
  width: 1.05rem;
  height: 1.05rem;
  color: var(--text-muted);
  pointer-events: none;
  transform: translateY(-50%);
  transition: color 0.2s ease;
}

.auth-control input {
  width: 100%;
  min-width: 0;
  height: 3.25rem;
  box-sizing: border-box;
  padding: 0 3.6rem 0 2.75rem;
  border: 1px solid #ddd6c9;
  border-radius: 0.75rem;
  outline: none;
  background: #ffffff;
  color: var(--text);
  font-size: 0.95rem;
  transition: border-color 0.2s ease, box-shadow 0.2s ease, background 0.2s ease, transform 0.2s ease;
}

.dark .auth-control input {
  background: rgba(255, 255, 255, 0.045);
}

.auth-control input:-webkit-autofill,
.auth-control input:-webkit-autofill:hover,
.auth-control input:-webkit-autofill:focus {
  -webkit-text-fill-color: var(--text);
  box-shadow: 0 0 0 1000px var(--bg-elevated) inset;
  caret-color: var(--text);
  transition: background-color 9999s ease-out;
}

.auth-control input::placeholder {
  color: var(--text-muted);
  font-size: 0.88rem;
}

.auth-control:focus-within .auth-control__icon {
  color: var(--accent);
}

.auth-control input:focus {
  border-color: #445c48;
  background: #ffffff;
  box-shadow: 0 0 0 4px rgba(68, 92, 72, 0.14);
}

.auth-control input[aria-invalid='true'] {
  border-color: rgba(220, 38, 38, 0.72);
  box-shadow: 0 0 0 4px rgba(220, 38, 38, 0.09);
}

.auth-eye {
  position: absolute;
  top: 50%;
  right: 0.7rem;
  padding: 0.35rem 0.45rem;
  border-radius: 999px;
  color: var(--text-muted);
  font-size: 0.72rem;
  font-weight: 650;
  cursor: pointer;
  transform: translateY(-50%);
  transition: color 0.2s ease, background 0.2s ease;
}

.auth-eye:hover {
  color: var(--accent);
  background: var(--accent-light);
}

.auth-match {
  position: absolute;
  top: 50%;
  right: 0.95rem;
  display: grid;
  width: 1.35rem;
  height: 1.35rem;
  place-items: center;
  border-radius: 999px;
  background: var(--accent-light);
  color: var(--accent);
  transform: translateY(-50%);
}

.auth-match svg {
  width: 0.8rem;
  height: 0.8rem;
}

.auth-field-error,
.auth-field-hint {
  margin-top: 0.42rem;
  font-size: 0.72rem;
  line-height: 1.55;
}

.auth-field-error {
  color: #dc2626;
}

.auth-field-hint {
  color: var(--text-muted);
}

.auth-options {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-top: -0.2rem;
  font-size: 0.82rem;
}

.auth-remember {
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  color: var(--text-secondary);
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
  width: 1.05rem;
  height: 1.05rem;
  place-items: center;
  border: 1px solid color-mix(in srgb, var(--border) 72%, #9db4c4);
  border-radius: 0.28rem;
  background: var(--bg-elevated);
  color: transparent;
  transition: background 0.18s ease, border-color 0.18s ease, color 0.18s ease, transform 0.18s ease;
}

.auth-checkbox svg {
  width: 0.68rem;
  height: 0.68rem;
}

.auth-remember input:checked + .auth-checkbox {
  border-color: var(--accent);
  background: var(--accent);
  color: #fff;
  transform: scale(1.04);
}

.auth-remember input:focus-visible + .auth-checkbox {
  box-shadow: 0 0 0 4px color-mix(in srgb, var(--accent) 16%, transparent);
}

.auth-options a {
  color: var(--accent);
  font-weight: 650;
}

.auth-options a:hover {
  text-decoration: underline;
  text-underline-offset: 0.22rem;
}

.auth-captcha-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
}

.auth-captcha-label label {
  margin-bottom: 0.48rem;
}

.auth-captcha-label button {
  display: inline-flex;
  align-items: center;
  gap: 0.3rem;
  margin-bottom: 0.48rem;
  color: var(--accent);
  font-size: 0.74rem;
  font-weight: 700;
  cursor: pointer;
}

.auth-captcha-label button svg {
  width: 0.85rem;
  height: 0.85rem;
}

.auth-captcha-label button:hover:not(:disabled) svg {
  transform: rotate(70deg);
}

.auth-captcha-label button svg {
  transition: transform 0.3s ease;
}

.auth-captcha-label button:disabled {
  cursor: wait;
  opacity: 0.55;
}

.auth-strength {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-top: 0.5rem;
  color: var(--text-muted);
  font-size: 0.7rem;
}

.auth-strength__track {
  width: 6.5rem;
  height: 0.28rem;
  overflow: hidden;
  border-radius: 999px;
  background: color-mix(in srgb, var(--border) 72%, transparent);
}

.auth-strength__track span {
  display: block;
  height: 100%;
  border-radius: inherit;
  transition: width 0.3s ease, background 0.3s ease;
}

.auth-strength__track .is-weak { background: #e11d48; }
.auth-strength__track .is-medium { background: #d97706; }
.auth-strength__track .is-strong { background: var(--accent); }

.auth-general-error {
  padding: 0.75rem 0.9rem;
  border: 1px solid rgba(220, 38, 38, 0.2);
  border-radius: 0.8rem;
  background: rgba(220, 38, 38, 0.07);
  color: #dc2626;
  font-size: 0.8rem;
  line-height: 1.55;
}

.auth-submit {
  display: flex;
  width: 100%;
  height: 3.25rem;
  align-items: center;
  justify-content: center;
  gap: 0.55rem;
  margin-top: 0.25rem;
  border-radius: 999px;
  background: #1d1d1f;
  color: #fff;
  font-size: 0.98rem;
  font-weight: 750;
  letter-spacing: 0.01em;
  box-shadow: 0 12px 26px -16px rgba(20, 20, 18, 0.55);
  cursor: pointer;
  transition: filter 0.2s ease, transform 0.2s ease, box-shadow 0.2s ease, opacity 0.2s ease;
}

.auth-submit:hover:not(:disabled) {
  background: #2e4634;
  box-shadow: 0 16px 30px -16px rgba(35, 55, 40, 0.55);
  transform: translateY(-1px);
}

.auth-submit:active:not(:disabled) {
  transform: translateY(0) scale(0.992);
}

.auth-submit:disabled {
  cursor: not-allowed;
  opacity: 0.62;
}

.auth-spinner {
  width: 1rem;
  height: 1rem;
  border: 2px solid rgba(255, 255, 255, 0.38);
  border-top-color: #fff;
  border-radius: 999px;
  animation: auth-spin 0.7s linear infinite;
}

.auth-agreement {
  color: var(--text-muted);
  font-size: 0.72rem;
  line-height: 1.65;
  text-align: center;
}

@keyframes auth-enter {
  from { opacity: 0; transform: translateY(12px); }
  to { opacity: 1; transform: translateY(0); }
}

@keyframes auth-orbit {
  to { transform: rotate(360deg); }
}

@keyframes auth-spin {
  to { transform: rotate(360deg); }
}


.auth-segmented {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 0.25rem;
  padding: 0.25rem;
  border: 1px solid #e6dfd2;
  border-radius: 999px;
  background: #f1ede3;
}

.auth-panel--modal .auth-segmented { margin-top: 1.35rem; }

.auth-segmented a,
.auth-segmented button {
  display: grid;
  height: 2.35rem;
  place-items: center;
  border-radius: 999px;
  color: var(--text-secondary);
  font-size: 0.86rem;
  font-weight: 600;
  transition: background 0.2s ease, color 0.2s ease, box-shadow 0.2s ease;
}

.auth-segmented .is-active {
  background: #fffdf8;
  color: var(--text);
  box-shadow: 0 1px 3px rgba(26, 22, 19, 0.1), 0 0 0 1px rgba(26, 22, 19, 0.04);
}

.dark .auth-segmented {
  border-color: rgba(255, 255, 255, 0.09);
  background: rgba(255, 255, 255, 0.055);
}

.dark .auth-segmented .is-active {
  background: #f5f1e8;
  color: #171713;
}

.dark .auth-submit {
  background: #f5f1e8;
  color: #171713;
  box-shadow: 0 14px 30px -18px rgba(0, 0, 0, 0.8);
}

.dark .auth-submit:hover:not(:disabled) {
  background: #dfe8d8;
}

.auth-control input {
  box-shadow: inset 0 1px 2px rgba(26, 22, 19, 0.035);
}

.dark .auth-control input:focus {
  background: rgba(255, 255, 255, 0.065);
}

.dark .auth-control input {
  border-color: rgba(255, 255, 255, 0.13);
  box-shadow: none;
}

@media (max-width: 480px) {
  .auth-panel--modal {
    padding: 1.2rem;
    border-radius: 1.45rem;
  }

  .auth-heading {
    margin-top: 2.2rem;
  }

  .auth-panel--modal .auth-heading {
    margin-top: 1.35rem;
  }

  .auth-form {
    gap: 1rem;
    margin-top: 1.65rem;
  }

  .auth-control input,
  .auth-submit {
    height: 3.1rem;
  }
}
</style>
