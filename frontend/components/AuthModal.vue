<template>
  <Teleport to="body">
    <Transition name="modal-fade">
      <div
        v-if="showAuthModal"
        class="fixed inset-0 z-[70] flex items-center justify-center p-4 bg-black/50 dark:bg-black/70 backdrop-blur-md"
        @click.self="showAuthModal = false"
      >
        <div class="w-full max-w-sm rounded-[32px] apple-glass p-7 border border-white/60 dark:border-white/10 shadow-2xl relative scale-up-anim overflow-hidden">
          <div class="absolute -top-16 -right-16 w-36 h-36 bg-accent/20 dark:bg-accent-dark/20 rounded-full blur-2xl pointer-events-none"></div>

          <button
            @click="showAuthModal = false"
            class="absolute top-5 right-5 w-8 h-8 rounded-full bg-black/[0.04] dark:bg-white/[0.08] hover:bg-black/[0.08] dark:hover:bg-white/[0.15] flex items-center justify-center text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark apple-spring-fast cursor-pointer"
            aria-label="Close"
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
            <h3 class="font-serif text-xl font-bold text-txt dark:text-txt-dark">
              {{ authModalTab === 'login' ? '欢迎回到花园' : '加入 EchoGarden' }}
            </h3>
            <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1">
              {{ authModalTab === 'login' ? '登录以同步身份参与留言与动态互动' : '注册专属访客身份，留下你的回声' }}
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
          <form v-if="authModalTab === 'login'" @submit.prevent="submitLogin" class="space-y-3.5">
            <div>
              <input
                v-model="loginForm.username"
                type="text"
                required
                placeholder="用户名或邮箱"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>
            <div>
              <input
                v-model="loginForm.password"
                type="password"
                required
                placeholder="密码"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>

            <p v-if="errorMsg" class="text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
              {{ errorMsg }}
            </p>

            <button
              type="submit"
              :disabled="loading"
              class="w-full py-2.5 rounded-xl bg-accent dark:bg-accent-dark text-white text-sm font-semibold hover:opacity-90 active:scale-[0.99] apple-spring-fast shadow-md disabled:opacity-60 cursor-pointer"
            >
              {{ loading ? '登录中...' : '登录' }}
            </button>
          </form>

          <!-- Register Form -->
          <form v-else @submit.prevent="submitRegister" class="space-y-3">
            <div>
              <input
                v-model="regForm.username"
                type="text"
                required
                minlength="3"
                placeholder="用户名（英文/数字，3-32位）*"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>
            <div>
              <input
                v-model="regForm.displayName"
                type="text"
                placeholder="昵称（选填，默认同用户名）"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>
            <div>
              <input
                v-model="regForm.email"
                type="email"
                placeholder="邮箱（选填）"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>
            <div>
              <input
                v-model="regForm.password"
                type="password"
                required
                minlength="6"
                placeholder="密码（至少 6 位）*"
                class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated/90 dark:bg-bg-dark-elevated/90 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark"
              />
            </div>

            <p v-if="errorMsg" class="text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
              {{ errorMsg }}
            </p>

            <button
              type="submit"
              :disabled="loading"
              class="w-full py-2.5 rounded-xl bg-accent dark:bg-accent-dark text-white text-sm font-semibold hover:opacity-90 active:scale-[0.99] apple-spring-fast shadow-md disabled:opacity-60 cursor-pointer"
            >
              {{ loading ? '注册中...' : '创建账号并登录' }}
            </button>
          </form>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup>
const { showAuthModal, authModalTab, login, register } = useAuth()

const loading = ref(false)
const errorMsg = ref('')

const loginForm = reactive({ username: '', password: '' })
const regForm = reactive({ username: '', displayName: '', email: '', password: '' })

function switchTab(tab) {
  errorMsg.value = ''
  authModalTab.value = tab
}

async function submitLogin() {
  errorMsg.value = ''
  loading.value = true
  try {
    await login(loginForm.username, loginForm.password)
    showAuthModal.value = false
    loginForm.password = ''
  } catch (e) {
    errorMsg.value = e?.data?.error || '用户名或密码错误'
  } finally {
    loading.value = false
  }
}

async function submitRegister() {
  errorMsg.value = ''
  loading.value = true
  try {
    await register({
      username: regForm.username,
      password: regForm.password,
      displayName: regForm.displayName,
      email: regForm.email
    })
    showAuthModal.value = false
    regForm.password = ''
  } catch (e) {
    errorMsg.value = e?.data?.error || '注册失败，请检查输入'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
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
