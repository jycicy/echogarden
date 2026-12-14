<template>
  <main class="auth-page">
    <div class="auth-page__glow auth-page__glow--one" aria-hidden="true"></div>
    <div class="auth-page__glow auth-page__glow--two" aria-hidden="true"></div>
    <div class="auth-page__rings" aria-hidden="true">
      <span></span><span></span><span></span>
      <img src="/avatar.jpg" alt="" />
    </div>

    <header class="auth-page__topbar">
      <NuxtLink to="/" class="auth-page__back">
        <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <path d="m15 18-6-6 6-6" />
        </svg>
        返回花园
      </NuxtLink>
      <button
        type="button"
        class="auth-page__theme"
        :aria-label="isDark ? '切换到浅色主题' : '切换到深色主题'"
        title="切换明暗主题"
        @click="toggleTheme($event)"
      >
        <svg v-if="isDark" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <circle cx="12" cy="12" r="4" />
          <path d="M12 2v2M12 20v2M4.9 4.9l1.4 1.4M17.7 17.7l1.4 1.4M2 12h2M20 12h2M4.9 19.1l1.4-1.4M17.7 6.3l1.4-1.4" />
        </svg>
        <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
          <path d="M21 12.8A9 9 0 1 1 11.2 3a7 7 0 0 0 9.8 9.8Z" />
        </svg>
      </button>
    </header>

    <div class="auth-page__content">
      <div v-if="checkingSession" class="auth-page__state" role="status">
        <span class="auth-page__spinner" aria-hidden="true"></span>
        正在确认登录状态…
      </div>

      <div v-else-if="isAuthenticated" class="auth-page__state auth-page__state--card">
        <img :src="user?.avatarUrl || '/avatar.jpg'" alt="" />
        <h1>你已经在花园里了</h1>
        <p>当前账号是 {{ user?.displayName || user?.username }}，可以直接继续逛逛。</p>
        <div>
          <NuxtLink to="/">回到首页</NuxtLink>
          <NuxtLink to="/profile" class="is-secondary">个人资料</NuxtLink>
        </div>
      </div>

      <AuthPanel v-else :initial-tab="tab" variant="page" @success="handleSuccess" />
    </div>

    <footer class="auth-page__footer">
      <span>EchoGarden</span>
      <p>每一次真诚的记录，都会在未来某个时刻长出回声。</p>
      <small>© {{ new Date().getFullYear() }} Jycicy · 持续更新中</small>
    </footer>
  </main>
</template>

<script setup lang="ts">
defineProps<{
  tab: 'login' | 'register'
}>()

const route = useRoute()
const { isDark, toggleTheme } = useThemeToggle()
const { user, isAuthenticated, fetchMe } = useAuth()
const checkingSession = ref(true)

function safeRedirect() {
  const redirect = route.query.redirect
  if (typeof redirect !== 'string') return '/'
  if (!redirect.startsWith('/') || redirect.startsWith('//') || redirect.startsWith('/login') || redirect.startsWith('/register')) return '/'
  return redirect
}

async function handleSuccess() {
  await navigateTo(safeRedirect())
}

onMounted(async () => {
  await fetchMe()
  checkingSession.value = false
})
</script>

<style scoped>
.auth-page {
  position: relative;
  display: flex;
  min-height: 100dvh;
  flex-direction: column;
  overflow: hidden;
  color: var(--text);
}

.auth-page__glow {
  position: absolute;
  border-radius: 999px;
  filter: blur(70px);
  pointer-events: none;
}

.auth-page__glow--one {
  top: -12rem;
  left: 50%;
  width: 42rem;
  height: 24rem;
  background: color-mix(in srgb, var(--accent) 9%, transparent);
  transform: translateX(-50%);
}

.auth-page__glow--two {
  right: -10rem;
  bottom: 4rem;
  width: 24rem;
  height: 24rem;
  background: rgba(120, 145, 150, 0.07);
}

.auth-page__rings {
  position: absolute;
  right: clamp(-7rem, -4vw, -2rem);
  bottom: clamp(3rem, 9vh, 7rem);
  width: clamp(12rem, 24vw, 20rem);
  aspect-ratio: 1;
  opacity: 0.45;
  pointer-events: none;
}

.auth-page__rings span {
  position: absolute;
  inset: 0;
  border: 1px solid color-mix(in srgb, var(--accent) 24%, transparent);
  border-radius: 999px;
  animation: auth-page-ripple 5.5s ease-out infinite;
}

.auth-page__rings span:nth-child(2) { animation-delay: 1.8s; }
.auth-page__rings span:nth-child(3) { animation-delay: 3.6s; }

.auth-page__rings img {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 4.2rem;
  height: 4.2rem;
  border: 4px solid var(--bg);
  border-radius: 999px;
  object-fit: cover;
  box-shadow: 0 18px 42px -20px var(--accent);
  transform: translate(-50%, -50%);
}

.auth-page__topbar {
  position: relative;
  z-index: 2;
  display: flex;
  width: min(72rem, 100%);
  align-items: center;
  justify-content: space-between;
  margin-inline: auto;
  padding: 1.25rem clamp(1.25rem, 4vw, 2rem);
}

.auth-page__back,
.auth-page__theme {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  border: 1px solid color-mix(in srgb, var(--border) 78%, transparent);
  border-radius: 999px;
  background: color-mix(in srgb, var(--bg-elevated) 76%, transparent);
  color: var(--text-secondary);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transition: color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.auth-page__back {
  padding: 0.55rem 0.85rem 0.55rem 0.65rem;
  font-size: 0.8rem;
  font-weight: 650;
}

.auth-page__back svg,
.auth-page__theme svg {
  width: 1rem;
  height: 1rem;
}

.auth-page__theme {
  width: 2.45rem;
  height: 2.45rem;
  justify-content: center;
  cursor: pointer;
}

.auth-page__back:hover,
.auth-page__theme:hover {
  border-color: color-mix(in srgb, var(--accent) 42%, transparent);
  color: var(--accent);
  transform: translateY(-1px);
}

.auth-page__content {
  position: relative;
  z-index: 1;
  display: flex;
  flex: 1;
  align-items: flex-start;
  justify-content: center;
  width: 100%;
  padding: clamp(1rem, 5vh, 3.5rem) clamp(1.25rem, 5vw, 2rem) 5rem;
}

.auth-page__state {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  margin-top: 8rem;
  color: var(--text-secondary);
  font-size: 0.88rem;
}

.auth-page__spinner {
  width: 1.05rem;
  height: 1.05rem;
  border: 2px solid color-mix(in srgb, var(--accent) 24%, transparent);
  border-top-color: var(--accent);
  border-radius: 999px;
  animation: auth-page-spin 0.7s linear infinite;
}

.auth-page__state--card {
  flex-direction: column;
  max-width: 25rem;
  margin-top: 4rem;
  padding: 2rem;
  border: 1px solid var(--border);
  border-radius: 1.6rem;
  background: color-mix(in srgb, var(--bg-elevated) 88%, transparent);
  box-shadow: 0 24px 60px -34px rgba(26, 22, 19, 0.45);
  text-align: center;
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
}

.auth-page__state--card img {
  width: 4.5rem;
  height: 4.5rem;
  border-radius: 999px;
  object-fit: cover;
  box-shadow: 0 0 0 5px var(--accent-light);
}

.auth-page__state--card h1 {
  margin-top: 0.7rem;
  color: var(--text);
  font-size: 1.45rem;
  font-weight: 750;
}

.auth-page__state--card p {
  line-height: 1.7;
}

.auth-page__state--card div {
  display: flex;
  gap: 0.65rem;
  margin-top: 0.7rem;
}

.auth-page__state--card a {
  padding: 0.65rem 1rem;
  border-radius: 999px;
  background: var(--accent);
  color: #fff;
  font-size: 0.82rem;
  font-weight: 700;
}

.auth-page__state--card a.is-secondary {
  border: 1px solid var(--border);
  background: transparent;
  color: var(--text-secondary);
}

.auth-page__footer {
  position: relative;
  z-index: 1;
  padding: 1.6rem 1.25rem 2rem;
  border-top: 1px solid color-mix(in srgb, var(--border) 62%, transparent);
  color: var(--text-muted);
  text-align: center;
}

.auth-page__footer span {
  color: var(--text-secondary);
  font-size: 0.82rem;
  font-weight: 750;
}

.auth-page__footer p {
  margin-top: 0.45rem;
  font-size: 0.76rem;
}

.auth-page__footer small {
  display: block;
  margin-top: 0.35rem;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.66rem;
}

@keyframes auth-page-ripple {
  0% { opacity: 0.75; transform: scale(0.38); }
  72%, 100% { opacity: 0; transform: scale(1); }
}

@keyframes auth-page-spin {
  to { transform: rotate(360deg); }
}

@media (max-width: 640px) {
  .auth-page__rings {
    right: -8.5rem;
    bottom: 8rem;
    opacity: 0.38;
  }

  .auth-page__content {
    padding-top: 0.6rem;
  }
}
</style>
