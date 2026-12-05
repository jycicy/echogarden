<template>
  <div class="min-h-screen flex items-center justify-center px-4 py-12 relative">
    <div class="w-full max-w-sm rounded-[32px] apple-glass p-8 shadow-2xl animate-fade-in-up">
      <div class="text-center mb-8">
        <div class="w-12 h-12 rounded-2xl bg-accent/15 dark:bg-accent-dark/20 text-accent dark:text-accent-dark flex items-center justify-center mx-auto mb-4">
          <svg width="22" height="22" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <path d="M12 2a10 10 0 1 0 10 10H12V2z"/>
            <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10"/>
          </svg>
        </div>
        <h1 class="font-serif text-2xl font-bold text-txt dark:text-txt-dark">EchoStudio</h1>
        <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary mt-1.5 font-mono">
          数字花园写作与内容后台
        </p>
      </div>

      <form @submit.prevent="handleLogin" class="space-y-4">
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">管理员账号</label>
          <input
            v-model="username"
            type="text"
            required
            autocomplete="username"
            placeholder="admin"
            class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated dark:bg-bg-dark-elevated border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark transition-colors"
          />
        </div>

        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">密码</label>
          <input
            v-model="password"
            type="password"
            required
            autocomplete="current-password"
            placeholder="••••••••"
            class="w-full px-4 py-2.5 rounded-xl text-sm bg-bg-elevated dark:bg-bg-dark-elevated border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent dark:focus:border-accent-dark transition-colors"
          />
        </div>

        <p v-if="errorMsg" class="text-xs text-red-500 bg-red-500/10 border border-red-500/20 rounded-xl px-3 py-2">
          {{ errorMsg }}
        </p>

        <button
          type="submit"
          :disabled="loading"
          class="w-full py-2.5 rounded-xl bg-accent dark:bg-accent-dark hover:opacity-90 active:scale-[0.99] text-white text-sm font-semibold apple-spring-fast shadow-md disabled:opacity-60 cursor-pointer"
        >
          {{ loading ? '登录中...' : '进入写作台' }}
        </button>
      </form>

      <div class="mt-6 pt-5 border-t border-border/40 dark:border-border-dark/40 flex items-center justify-between text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
        <NuxtLink to="/" class="hover:text-accent dark:hover:text-accent-dark transition-colors">← 返回博客首页</NuxtLink>
        <span>默认账号: admin / admin123</span>
      </div>
    </div>
  </div>
</template>

<script setup>
definePageMeta({ layout: false })

const router = useRouter()
const { login, isAuthenticated } = useAdminAuth()

const username = ref('admin')
const password = ref('')
const loading = ref(false)
const errorMsg = ref('')

onMounted(() => {
  if (isAuthenticated.value) {
    router.replace('/admin')
  }
})

async function handleLogin() {
  errorMsg.value = ''
  loading.value = true
  try {
    await login(username.value, password.value)
    router.push('/admin')
  } catch (e) {
    errorMsg.value = e?.data?.error || '登录失败，请检查账号密码'
  } finally {
    loading.value = false
  }
}
</script>
