<template>
  <main class="admin-login-page">
    <!-- Full-Bleed Subtle Tri-Tone Ambient Light -->
    <div class="admin-login__ambient" aria-hidden="true">
      <span class="admin-login__orb admin-login__orb--coral"></span>
      <span class="admin-login__orb admin-login__orb--indigo"></span>
      <span class="admin-login__orb admin-login__orb--pearl"></span>
    </div>

    <!-- Topbar -->
    <header class="admin-login__topbar">
      <NuxtLink to="/" class="admin-login__pill">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <path d="m15 18-6-6 6-6" />
        </svg>
        <span>返回花园</span>
      </NuxtLink>

      <button
        type="button"
        class="admin-login__theme"
        :aria-label="isDark ? '切换到浅色主题' : '切换到深色主题'"
        title="切换明暗主题"
        @click="toggleTheme($event)"
      >
        <svg v-if="isDark" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
          <circle cx="12" cy="12" r="4" />
          <path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
        </svg>
        <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.9" aria-hidden="true">
          <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
        </svg>
      </button>
    </header>

    <!-- Frosted Glass Card -->
    <section class="admin-login__center">
      <div class="admin-login__card">
        <div class="admin-login__head">
          <div class="admin-login__mark" aria-hidden="true">
            <svg viewBox="0 0 28 28" fill="none">
              <circle cx="14" cy="14" r="11" stroke="currentColor" stroke-width="1.25" stroke-opacity="0.28" />
              <circle cx="14" cy="14" r="7" stroke="currentColor" stroke-width="1.45" stroke-opacity="0.65" stroke-dasharray="16 8" />
              <circle cx="14" cy="14" r="2.6" fill="currentColor" />
            </svg>
          </div>
          <p class="admin-login__eyebrow">ADMIN CONSOLE</p>
          <h1>EchoStudio</h1>
          <p class="admin-login__sub">数字花园写作、图床与内容管理工作台</p>
        </div>

        <form @submit.prevent="handleLogin" class="admin-login__form">
          <div class="admin-login__field">
            <label for="admin-username">管理员账号</label>
            <input
              id="admin-username"
              v-model="username"
              type="text"
              required
              autocomplete="username"
              placeholder="admin"
            />
          </div>

          <div class="admin-login__field">
            <label for="admin-password">密码</label>
            <div class="admin-login__pwd-wrap">
              <input
                id="admin-password"
                v-model="password"
                :type="showPassword ? 'text' : 'password'"
                required
                autocomplete="current-password"
                placeholder="请输入管理员密码"
              />
              <button
                type="button"
                class="admin-login__eye"
                :aria-label="showPassword ? '隐藏密码' : '显示密码'"
                @click="showPassword = !showPassword"
              >
                <svg v-if="showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" aria-hidden="true">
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
          </div>

          <p v-if="errorMsg" class="admin-login__error" role="alert">
            {{ errorMsg }}
          </p>

          <button type="submit" :disabled="loading" class="admin-login__submit">
            <span v-if="loading" class="admin-login__spinner" aria-hidden="true"></span>
            <span>{{ loading ? '验证中…' : '进入写作台' }}</span>
          </button>
        </form>

        <div class="admin-login__footer">
          <span>请使用 .env 中配置的管理员凭据登录</span>
        </div>
      </div>
    </section>
  </main>
</template>

<script setup>
definePageMeta({ layout: false })

const router = useRouter()
const { isDark, toggleTheme } = useThemeToggle()
const { login, isAuthenticated } = useAdminAuth()

const username = ref('admin')
const password = ref('')
const showPassword = ref(false)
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

<style scoped>
.admin-login-page {
  --al-bg: #F5F4F0;
  --al-ink: #141413;
  --al-ink-2: #66645E;
  --al-ink-3: #9A968E;
  --al-border: rgba(20, 20, 19, 0.10);
  --al-card-bg: rgba(255, 255, 255, 0.82);
  --al-card-border: rgba(255, 255, 255, 0.90);
  --al-input-bg: rgba(255, 255, 255, 0.78);
  --al-cta-bg: #141413;
  --al-cta-ink: #FAF9F7;
  --al-ring: rgba(20, 20, 19, 0.10);

  position: relative;
  display: flex;
  flex-direction: column;
  min-height: 100dvh;
  overflow: hidden;
  background: var(--al-bg);
  color: var(--al-ink);
}

.dark .admin-login-page {
  --al-bg: #0C0C0E;
  --al-ink: #DFDDD7;
  --al-ink-2: #A19E97;
  --al-ink-3: #6D6A64;
  --al-border: rgba(255, 255, 255, 0.10);
  --al-card-bg: rgba(22, 22, 26, 0.78);
  --al-card-border: rgba(255, 255, 255, 0.10);
  --al-input-bg: rgba(255, 255, 255, 0.05);
  --al-cta-bg: #F4F3EF;
  --al-cta-ink: #111113;
  --al-ring: rgba(244, 243, 239, 0.14);
}

.admin-login__ambient {
  position: absolute;
  inset: -10%;
  z-index: 0;
  pointer-events: none;
  filter: blur(72px);
}

.admin-login__orb {
  position: absolute;
  border-radius: 999px;
}

.admin-login__orb--coral {
  top: 10%;
  left: 18%;
  width: 28rem;
  height: 28rem;
  background: radial-gradient(circle, rgba(224, 122, 95, 0.22), transparent 70%);
}

.admin-login__orb--indigo {
  top: 22%;
  right: 16%;
  width: 30rem;
  height: 30rem;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.18), transparent 70%);
}

.admin-login__orb--pearl {
  bottom: 6%;
  left: 38%;
  width: 26rem;
  height: 26rem;
  background: radial-gradient(circle, rgba(56, 189, 248, 0.16), transparent 70%);
}

.admin-login__topbar {
  position: relative;
  z-index: 2;
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: min(72rem, 100%);
  margin-inline: auto;
  padding: 1.15rem clamp(1.25rem, 4vw, 2rem);
}

.admin-login__pill,
.admin-login__theme {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  border: 1px solid var(--al-border);
  border-radius: 999px;
  background: var(--al-card-bg);
  color: var(--al-ink-2);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transition: color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.admin-login__pill {
  height: 2.1rem;
  padding: 0 0.85rem 0 0.65rem;
  font-size: 0.78rem;
  font-weight: 550;
  text-decoration: none;
}

.admin-login__theme {
  width: 2.2rem;
  height: 2.2rem;
  cursor: pointer;
}

.admin-login__pill svg,
.admin-login__theme svg {
  width: 0.95rem;
  height: 0.95rem;
}

.admin-login__pill:hover,
.admin-login__theme:hover {
  color: var(--al-ink);
  transform: translateY(-1px);
}

.admin-login__center {
  position: relative;
  z-index: 2;
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  padding: 0.5rem 1.25rem 2rem;
}

.admin-login__card {
  width: min(25.5rem, 100%);
  padding: 2rem clamp(1.5rem, 3.5vw, 2.1rem);
  border: 1px solid var(--al-card-border);
  border-radius: 1.65rem;
  background: var(--al-card-bg);
  box-shadow: 0 28px 70px -28px rgba(0, 0, 0, 0.22);
  backdrop-filter: blur(28px) saturate(165%);
  -webkit-backdrop-filter: blur(28px) saturate(165%);
}

.admin-login__head {
  text-align: center;
  margin-bottom: 1.6rem;
}

.admin-login__mark {
  display: grid;
  width: 2.75rem;
  height: 2.75rem;
  margin-inline: auto;
  margin-bottom: 0.85rem;
  place-items: center;
  border: 1px solid var(--al-border);
  border-radius: 999px;
  background: var(--al-input-bg);
  color: var(--al-ink);
}

.admin-login__mark svg {
  width: 1.45rem;
  height: 1.45rem;
}

.admin-login__eyebrow {
  color: var(--al-ink-3);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.64rem;
  font-weight: 600;
  letter-spacing: 0.2em;
}

.admin-login__head h1 {
  margin-top: 0.35rem;
  font-size: 1.75rem;
  font-weight: 700;
  letter-spacing: -0.03em;
}

.admin-login__sub {
  margin-top: 0.35rem;
  color: var(--al-ink-2);
  font-size: 0.8rem;
}

.admin-login__form {
  display: grid;
  gap: 0.95rem;
}

.admin-login__field label {
  display: block;
  margin-bottom: 0.38rem;
  color: var(--al-ink-2);
  font-size: 0.76rem;
  font-weight: 600;
}

.admin-login__field input {
  width: 100%;
  height: 2.75rem;
  box-sizing: border-box;
  padding: 0 0.9rem;
  border: 1px solid var(--al-border);
  border-radius: 0.75rem;
  outline: none;
  background: var(--al-input-bg);
  color: var(--al-ink);
  font-size: 0.88rem;
  transition: border-color 0.2s ease, box-shadow 0.2s ease;
}

.admin-login__field input:focus {
  border-color: var(--al-ink);
  box-shadow: 0 0 0 3.5px var(--al-ring);
}

.admin-login__pwd-wrap {
  position: relative;
}

.admin-login__pwd-wrap input {
  padding-right: 2.6rem;
}

.admin-login__eye {
  position: absolute;
  top: 50%;
  right: 0.55rem;
  display: grid;
  width: 1.75rem;
  height: 1.75rem;
  place-items: center;
  border-radius: 0.5rem;
  color: var(--al-ink-3);
  cursor: pointer;
  transform: translateY(-50%);
}

.admin-login__eye svg {
  width: 0.98rem;
  height: 0.98rem;
}

.admin-login__eye:hover {
  color: var(--al-ink);
}

.admin-login__error {
  padding: 0.65rem 0.85rem;
  border: 1px solid rgba(220, 38, 38, 0.24);
  border-radius: 0.75rem;
  background: rgba(220, 38, 38, 0.08);
  color: #dc2626;
  font-size: 0.76rem;
}

.admin-login__submit {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  width: 100%;
  height: 2.85rem;
  margin-top: 0.2rem;
  border-radius: 0.78rem;
  background: var(--al-cta-bg);
  color: var(--al-cta-ink);
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s ease, transform 0.2s ease;
}

.admin-login__submit:hover:not(:disabled) {
  opacity: 0.92;
  transform: translateY(-1px);
}

.admin-login__submit:disabled {
  opacity: 0.58;
  cursor: not-allowed;
}

.admin-login__spinner {
  width: 0.95rem;
  height: 0.95rem;
  border: 2px solid color-mix(in srgb, var(--al-cta-ink) 35%, transparent);
  border-top-color: var(--al-cta-ink);
  border-radius: 999px;
  animation: al-spin 0.7s linear infinite;
}

.admin-login__footer {
  margin-top: 1.35rem;
  padding-top: 1rem;
  border-top: 1px solid var(--al-border);
  color: var(--al-ink-3);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.68rem;
  text-align: center;
}

@keyframes al-spin {
  to { transform: rotate(360deg); }
}
</style>
