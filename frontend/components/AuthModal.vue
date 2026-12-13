<template>
  <Teleport to="body">
    <Transition name="modal-fade">
      <div
        v-if="showAuthModal"
        class="fixed inset-0 z-[70] flex items-center justify-center p-4 bg-black/50 dark:bg-black/70 backdrop-blur-md"
        @click.self="close"
      >
        <div class="w-full max-w-sm max-h-[calc(100dvh-2rem)] overflow-y-auto overflow-x-hidden rounded-[32px] apple-glass p-5 sm:p-7 border border-white/60 dark:border-white/10 shadow-2xl relative scale-up-anim">
          <div class="absolute -top-16 -right-16 w-36 h-36 bg-accent/20 dark:bg-accent-dark/20 rounded-full blur-2xl pointer-events-none"></div>

          <button
            @click="close"
            class="absolute top-5 right-5 w-8 h-8 rounded-full bg-black/[0.04] dark:bg-white/[0.08] hover:bg-black/[0.08] dark:hover:bg-white/[0.15] flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer"
            aria-label="关闭"
          >
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>

          <div class="text-center mb-5">
            <div class="w-11 h-11 rounded-2xl bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark flex items-center justify-center mx-auto mb-3">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2">
                <path d="M12 2a10 10 0 1 0 10 10H12V2z"/>
                <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10"/>
              </svg>
            </div>
            <h3 class="font-sans text-xl font-semibold text-txt dark:text-txt-dark">
              {{ authModalTab === 'login' ? '欢迎回到花园' : '加入 EchoGarden' }}
            </h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1">
              {{ authModalTab === 'login' ? '登录后可参与评论、留言和点赞' : '注册一个访客身份，留下你的回声' }}
            </p>
          </div>

          <!-- Segmented Tabs -->
          <div class="ios-segmented-tray flex items-center p-1 mb-5">
            <button
              type="button"
              @click="switchTab('login')"
              class="flex-1 py-1.5 text-xs font-semibold rounded-full apple-spring-fast cursor-pointer"
              :class="authModalTab === 'login' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm' : 'text-txt-secondary dark:text-txt-dark-secondary'"
            >
              登录
            </button>
            <button
              type="button"
              @click="switchTab('register')"
              class="flex-1 py-1.5 text-xs font-semibold rounded-full apple-spring-fast cursor-pointer"
              :class="authModalTab === 'register' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm' : 'text-txt-secondary dark:text-txt-dark-secondary'"
            >
              注册
            </button>
          </div>

          <!-- Login Form -->
          <form v-if="authModalTab === 'login'" @submit.prevent="submitLogin" class="space-y-3.5" novalidate>
            <div>
              <input
                v-model="loginForm.username"
                type="text"
                autocomplete="username"
                placeholder="用户名或邮箱"
                class="auth-input"
              />
              <p v-if="fieldErrors.username" class="auth-field-error">{{ fieldErrors.username }}</p>
            </div>
            <div>
              <div class="relative">
                <input
                  v-model="loginForm.password"
                  :type="showLoginPassword ? 'text' : 'password'"
                  autocomplete="current-password"
                  placeholder="密码"
                  class="auth-input pr-11"
                />
                <button type="button" tabindex="-1" class="auth-eye" @click="showLoginPassword = !showLoginPassword">
                  {{ showLoginPassword ? '隐藏' : '显示' }}
                </button>
              </div>
              <p v-if="fieldErrors.password" class="auth-field-error">{{ fieldErrors.password }}</p>
            </div>

            <p v-if="errorMsg" class="auth-general-error">{{ errorMsg }}</p>

            <button type="submit" :disabled="loading" class="auth-submit">
              {{ loading ? '登录中…' : '登录' }}
            </button>
          </form>

          <!-- Register Form -->
          <form v-else @submit.prevent="submitRegister" class="space-y-3" novalidate>
            <div>
              <input
                v-model="regForm.username"
                type="text"
                autocomplete="username"
                placeholder="用户名（英文/数字，3-32 位）"
                class="auth-input"
              />
              <p v-if="fieldErrors.username" class="auth-field-error">{{ fieldErrors.username }}</p>
            </div>
            <div>
              <input
                v-model="regForm.email"
                type="email"
                autocomplete="email"
                placeholder="邮箱（用于登录）"
                class="auth-input"
              />
              <p v-if="fieldErrors.email" class="auth-field-error">{{ fieldErrors.email }}</p>
            </div>

            <!-- Math captcha -->
            <div>
              <div class="flex items-center gap-2">
                <div class="flex-1 min-w-0 px-3.5 py-2.5 rounded-xl text-sm font-mono bg-black/[0.03] dark:bg-white/[0.05] border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark select-none">
                  <span v-if="captchaLoading" class="text-txt-muted dark:text-txt-dark-muted">题目加载中…</span>
                  <span v-else-if="captcha">{{ captcha.question }}</span>
                  <span v-else class="text-red-500">题目获取失败</span>
                </div>
                <input
                  v-model="regForm.captchaAnswer"
                  type="text"
                  inputmode="numeric"
                  autocomplete="off"
                  placeholder="答案"
                  class="w-20 sm:w-24 shrink-0 min-w-0 px-3 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
                />
                <button
                  type="button"
                  class="shrink-0 text-[11px] text-accent dark:text-accent-dark hover:underline cursor-pointer"
                  @click="refreshCaptcha()"
                >
                  换一题
                </button>
              </div>
              <p v-if="fieldErrors.captchaAnswer" class="auth-field-error">{{ fieldErrors.captchaAnswer }}</p>
            </div>

            <div>
              <div class="relative">
                <input
                  v-model="regForm.password"
                  :type="showRegPassword ? 'text' : 'password'"
                  autocomplete="new-password"
                  placeholder="密码（至少 8 位）"
                  class="auth-input pr-11"
                />
                <button type="button" tabindex="-1" class="auth-eye" @click="showRegPassword = !showRegPassword">
                  {{ showRegPassword ? '隐藏' : '显示' }}
                </button>
              </div>
              <p v-if="fieldErrors.password" class="auth-field-error">{{ fieldErrors.password }}</p>
            </div>
            <div>
              <input
                v-model="regForm.confirmPassword"
                :type="showRegPassword ? 'text' : 'password'"
                autocomplete="new-password"
                placeholder="再次输入密码"
                class="auth-input"
              />
              <p v-if="fieldErrors.confirmPassword" class="auth-field-error">{{ fieldErrors.confirmPassword }}</p>
            </div>

            <p v-if="errorMsg" class="auth-general-error">{{ errorMsg }}</p>

            <button type="submit" :disabled="loading || captchaLoading" class="auth-submit">
              {{ loading ? '注册中…' : '创建账号并登录' }}
            </button>
            <p class="text-[10px] text-center text-txt-muted dark:text-txt-dark-muted pt-1">
              注册即表示你同意友善交流，昵称可在个人资料页修改
            </p>
          </form>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
const { showAuthModal, authModalTab, login, register } = useAuth()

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
const showLoginPassword = ref(false)
const showRegPassword = ref(false)

const captcha = ref<{ challengeId: string; question: string } | null>(null)
const captchaLoading = ref(false)
let captchaRequest: Promise<void> | null = null

function clearErrors() {
  errorMsg.value = ''
  Object.keys(fieldErrors).forEach((key) => delete fieldErrors[key])
}

function close() {
  showAuthModal.value = false
  clearErrors()
  // Drop the question so the next time the register tab opens it fetches
  // exactly one fresh challenge (the old one may be consumed/expired).
  captcha.value = null
  regForm.captchaAnswer = ''
}

function switchTab(tab: 'login' | 'register') {
  // The watcher below reacts to the tab change; fetching here as well
  // would request the captcha twice.
  authModalTab.value = tab
  clearErrors()
}

/**
 * Fetch a new math captcha. Concurrent calls share one in-flight request.
 * `preserveError` keeps an existing captcha field error visible: after a
 * failed registration we must swap in a new question (the old one is
 * consumed) without wiping the "wrong answer" message the user just got.
 */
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

/** Fetch a captcha only if we do not already have a usable question. */
function ensureCaptcha() {
  if (!captcha.value && !captchaLoading.value) {
    refreshCaptcha()
  }
}

// Single watcher for open + tab so opening straight into the register tab
// triggers exactly one captcha request.
watch([showAuthModal, authModalTab], ([open, tab]) => {
  if (!open) return
  clearErrors()
  if (tab === 'register') ensureCaptcha()
})

async function submitLogin() {
  clearErrors()
  if (!loginForm.username.trim()) {
    fieldErrors.username = '请输入用户名或邮箱'
    return
  }
  if (!loginForm.password) {
    fieldErrors.password = '请输入密码'
    return
  }
  loading.value = true
  try {
    await login(loginForm.username.trim(), loginForm.password)
    showAuthModal.value = false
    loginForm.password = ''
  } catch (e: any) {
    // Backend credential errors ("用户名或密码错误", "该账号已被停用") are
    // shown as a general error; a network failure must not be reported
    // as a wrong password.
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
    fieldErrors.username = '用户名需 3-32 位，仅支持字母、数字、下划线、点或短横线'
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email) || email.length > 120) {
    fieldErrors.email = '请输入正确的邮箱地址'
    return
  }
  if (!regForm.captchaAnswer.trim()) {
    fieldErrors.captchaAnswer = '请填写验证码答案'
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
    showAuthModal.value = false
    regForm.password = ''
    regForm.confirmPassword = ''
    regForm.captchaAnswer = ''
    captcha.value = null
  } catch (e: any) {
    const backendMessage = getBackendError(e)
    const message = backendMessage || getErrorMessage(e, '注册失败，请稍后重试')
    if (backendMessage?.includes('验证码')) {
      fieldErrors.captchaAnswer = backendMessage
    } else if (backendMessage?.includes('不一致') || backendMessage?.includes('再次输入')) {
      fieldErrors.confirmPassword = backendMessage
    } else if (backendMessage?.includes('密码')) {
      // e.g. "密码长度需在 8 到 64 位之间" belongs to the password field,
      // not the confirm-password field.
      fieldErrors.password = backendMessage
    } else if (backendMessage?.includes('用户名')) {
      fieldErrors.username = backendMessage
    } else if (backendMessage?.includes('邮箱')) {
      fieldErrors.email = backendMessage
    } else {
      errorMsg.value = message
    }
    // Any failed registration attempt consumes/invalidates the question
    // server-side (or may have), so always swap in a fresh one — while
    // preserving the error message set above.
    captcha.value = null
    await refreshCaptcha({ preserveError: true })
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.auth-input {
  width: 100%;
  min-width: 0;
  box-sizing: border-box;
  padding: 0.625rem 1rem;
  border-radius: 0.75rem;
  font-size: 0.875rem;
  background: rgba(255, 255, 255, 0.9);
  border: 1px solid var(--border);
  color: var(--text);
  outline: none;
  transition: border-color 0.2s ease;
}
.dark .auth-input {
  background: rgba(30, 28, 25, 0.9);
  border-color: var(--border);
}
.auth-input:focus {
  border-color: var(--accent);
}
.auth-eye {
  position: absolute;
  right: 0.75rem;
  top: 50%;
  transform: translateY(-50%);
  font-size: 10px;
  color: var(--text-muted);
  cursor: pointer;
}
.auth-field-error {
  margin-top: 0.35rem;
  font-size: 11px;
  color: #ef4444;
}
.auth-general-error {
  font-size: 12px;
  color: #ef4444;
  background: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.2);
  border-radius: 0.75rem;
  padding: 0.5rem 0.75rem;
}
.auth-submit {
  width: 100%;
  padding: 0.625rem;
  border-radius: 0.75rem;
  background: var(--accent);
  color: #fff;
  font-size: 0.875rem;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.auth-submit:hover {
  opacity: 0.92;
}
.auth-submit:active {
  transform: scale(0.99);
}
.auth-submit:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.modal-fade-enter-active,
.modal-fade-leave-active {
  transition: opacity 0.25s ease;
}
.modal-fade-enter-from,
.modal-fade-leave-to {
  opacity: 0;
}
.scale-up-anim {
  animation: scaleUp 0.3s cubic-bezier(0.16, 1, 0.3, 1) both;
}
@keyframes scaleUp {
  from { transform: scale(0.92) translateY(8px); opacity: 0; }
  to { transform: scale(1) translateY(0); opacity: 1; }
}
</style>
