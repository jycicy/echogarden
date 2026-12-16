<template>
  <main
    ref="pageRef"
    class="auth-page"
    @pointermove="handlePointerMove"
    @pointerleave="resetPointer"
  >
    <!-- Full-Bleed Interactive Ambient Light Background -->
    <div class="auth-ambient" aria-hidden="true">
      <div class="auth-ambient__mesh">
        <span class="auth-ambient__orb auth-ambient__orb--coral"></span>
        <span class="auth-ambient__orb auth-ambient__orb--indigo"></span>
        <span class="auth-ambient__orb auth-ambient__orb--pearl"></span>
      </div>
    </div>

    <!-- Unified Topbar -->
    <header class="auth-topbar">
      <div class="auth-topbar__left">
        <NuxtLink to="/" class="auth-brand-lockup">
          <span class="auth-brand-lockup__icon" aria-hidden="true">
            <svg viewBox="0 0 28 28" fill="none">
              <circle cx="14" cy="14" r="11" stroke="currentColor" stroke-width="1.25" stroke-opacity="0.28" />
              <circle cx="14" cy="14" r="7" stroke="currentColor" stroke-width="1.4" stroke-opacity="0.62" stroke-dasharray="16 8" />
              <circle cx="14" cy="14" r="2.6" fill="currentColor" />
            </svg>
          </span>
          <span class="auth-brand-lockup__name">EchoGarden</span>
        </NuxtLink>

        <NuxtLink to="/" class="auth-pill-btn">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
            <path d="m15 18-6-6 6-6" />
          </svg>
          返回首页
        </NuxtLink>
      </div>

      <button
        type="button"
        class="auth-theme-btn"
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

    <!-- Main 2-Column Stage -->
    <div class="auth-grid">
      <!-- Left Column: Open Borderless Editorial Showcase -->
      <aside class="auth-showcase" aria-hidden="true">
        <div class="auth-showcase__sculpture">
          <svg class="auth-sculpture" viewBox="0 0 360 360" fill="none">
            <defs>
              <radialGradient id="echoCoreGlow" cx="50%" cy="50%" r="50%">
                <stop offset="0%" stop-color="#E07A5F" stop-opacity="0.30" />
                <stop offset="55%" stop-color="#6366F1" stop-opacity="0.15" />
                <stop offset="100%" stop-color="#38BDF8" stop-opacity="0" />
              </radialGradient>
              <linearGradient id="echoRingA" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="currentColor" stop-opacity="0.42" />
                <stop offset="50%" stop-color="#6366F1" stop-opacity="0.22" />
                <stop offset="100%" stop-color="currentColor" stop-opacity="0.06" />
              </linearGradient>
              <linearGradient id="echoRingB" x1="100%" y1="0%" x2="0%" y2="100%">
                <stop offset="0%" stop-color="#E07A5F" stop-opacity="0.48" />
                <stop offset="50%" stop-color="currentColor" stop-opacity="0.14" />
                <stop offset="100%" stop-color="#38BDF8" stop-opacity="0.38" />
              </linearGradient>
            </defs>

            <circle cx="180" cy="180" r="118" fill="url(#echoCoreGlow)" class="auth-sculpture__halo" />

            <g class="auth-sculpture__orbit auth-sculpture__orbit--slow">
              <circle cx="180" cy="180" r="144" stroke="url(#echoRingA)" stroke-width="1" stroke-dasharray="6 10" />
              <circle cx="180" cy="36" r="2.5" fill="currentColor" fill-opacity="0.55" />
            </g>

            <g class="auth-sculpture__orbit auth-sculpture__orbit--reverse">
              <circle cx="180" cy="180" r="106" stroke="url(#echoRingB)" stroke-width="1.25" stroke-dasharray="110 42 54 42" stroke-linecap="round" />
              <circle cx="286" cy="180" r="3" fill="#E07A5F" fill-opacity="0.75" />
              <circle cx="74" cy="180" r="2" fill="#38BDF8" fill-opacity="0.75" />
            </g>

            <g class="auth-sculpture__orbit auth-sculpture__orbit--inner">
              <circle cx="180" cy="180" r="68" stroke="currentColor" stroke-opacity="0.22" stroke-width="1.2" stroke-dasharray="48 18" stroke-linecap="round" />
            </g>

            <g class="auth-sculpture__core">
              <circle cx="180" cy="180" r="32" stroke="currentColor" stroke-opacity="0.18" stroke-width="1" />
              <path
                d="M158 180h5l4-10 6 20 7-26 6 22 5-12 4 6h7"
                stroke="currentColor"
                stroke-opacity="0.78"
                stroke-width="1.6"
                stroke-linecap="round"
                stroke-linejoin="round"
              />
            </g>
          </svg>
        </div>

        <div class="auth-showcase__copy">
          <p class="auth-showcase__quote">
            {{ tab === 'login' ? '思想在静默中沉淀，在回声里重逢。' : '留下一道微光，让每一次相遇都有回响。' }}
          </p>
          <p class="auth-showcase__colophon">
            ECHOGARDEN · DIGITAL JOURNAL · © {{ new Date().getFullYear() }} JYCICY
          </p>
        </div>
      </aside>

      <!-- Right Column: Elevated Frosted-Glass Auth Card -->
      <section class="auth-card-wrap">
        <div v-if="checkingSession" class="auth-state" role="status">
          <span class="auth-state__spinner" aria-hidden="true"></span>
          正在确认登录状态…
        </div>

        <div v-else-if="isAuthenticated" class="auth-state-card">
          <img v-if="user?.avatarUrl" :src="user.avatarUrl" alt="" class="auth-state-card__avatar" />
          <div v-else class="auth-state-card__monogram" aria-hidden="true">
            {{ userInitial }}
          </div>
          <h1>你已经在花园里了</h1>
          <p>当前账号是 {{ user?.displayName || user?.username }}，可以直接继续浏览。</p>
          <div class="auth-state-card__actions">
            <NuxtLink to="/" class="is-primary">回到首页</NuxtLink>
            <NuxtLink to="/profile" class="is-secondary">个人资料</NuxtLink>
          </div>
        </div>

        <div v-else class="auth-card">
          <AuthPanel :initial-tab="tab" variant="page" @success="handleSuccess" />
        </div>
      </section>
    </div>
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
const pageRef = ref<HTMLElement | null>(null)

const userInitial = computed(() => {
  const name = (user.value?.displayName || user.value?.username || 'E').trim()
  return name.charAt(0).toUpperCase()
})

let rafId: number | null = null
let pendingX = 50
let pendingY = 50

function handlePointerMove(event: PointerEvent) {
  if (event.pointerType === 'touch' || !pageRef.value) return
  const rect = pageRef.value.getBoundingClientRect()
  if (!rect.width || !rect.height) return
  pendingX = Math.max(0, Math.min(100, ((event.clientX - rect.left) / rect.width) * 100))
  pendingY = Math.max(0, Math.min(100, ((event.clientY - rect.top) / rect.height) * 100))
  if (rafId !== null) return
  rafId = window.requestAnimationFrame(() => {
    rafId = null
    pageRef.value?.style.setProperty('--mx', `${pendingX.toFixed(1)}%`)
    pageRef.value?.style.setProperty('--my', `${pendingY.toFixed(1)}%`)
  })
}

function resetPointer() {
  pageRef.value?.style.setProperty('--mx', '50%')
  pageRef.value?.style.setProperty('--my', '50%')
}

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

onBeforeUnmount(() => {
  if (rafId !== null) {
    window.cancelAnimationFrame(rafId)
    rafId = null
  }
})
</script>

<style scoped>
.auth-page {
  --auth-bg: #F5F4F0;
  --auth-ink: #141413;
  --auth-ink-2: #66645E;
  --auth-ink-3: #9A968E;
  --auth-border: rgba(20, 20, 19, 0.09);
  --auth-pill-bg: rgba(255, 255, 255, 0.68);
  --auth-card-bg: rgba(255, 255, 255, 0.80);
  --auth-card-border: rgba(255, 255, 255, 0.88);
  --auth-card-shadow:
    0 28px 70px -28px rgba(20, 20, 19, 0.14),
    0 4px 16px -4px rgba(20, 20, 19, 0.05),
    inset 0 1px 0 rgba(255, 255, 255, 0.95);
  --mx: 50%;
  --my: 50%;

  position: relative;
  display: flex;
  flex-direction: column;
  width: 100%;
  height: 100dvh;
  overflow: hidden;
  background: var(--auth-bg);
  color: var(--auth-ink);
}

.dark .auth-page {
  --auth-bg: #0C0C0E;
  --auth-ink: #F4F3EF;
  --auth-ink-2: #A19E97;
  --auth-ink-3: #6D6A64;
  --auth-border: rgba(255, 255, 255, 0.09);
  --auth-pill-bg: rgba(255, 255, 255, 0.06);
  --auth-card-bg: rgba(22, 22, 26, 0.74);
  --auth-card-border: rgba(255, 255, 255, 0.10);
  --auth-card-shadow:
    0 32px 84px -24px rgba(0, 0, 0, 0.68),
    inset 0 1px 0 rgba(255, 255, 255, 0.09);
}

/* Full-Bleed Interactive Ambient Light Background */
.auth-ambient {
  position: absolute;
  inset: 0;
  z-index: 0;
  overflow: hidden;
  pointer-events: none;
}

.auth-ambient__mesh {
  position: absolute;
  inset: -12%;
  filter: blur(72px);
}

.auth-ambient__orb {
  position: absolute;
  border-radius: 999px;
  transition: transform 0.65s cubic-bezier(0.22, 1, 0.36, 1);
  will-change: transform;
}

.auth-ambient__orb--coral {
  top: 8%;
  left: 10%;
  width: 34rem;
  height: 34rem;
  background: radial-gradient(circle, rgba(224, 122, 95, 0.28), transparent 70%);
  transform: translate(calc((var(--mx) - 50%) * 0.42), calc((var(--my) - 50%) * 0.34));
}

.auth-ambient__orb--indigo {
  top: 18%;
  right: 12%;
  width: 36rem;
  height: 36rem;
  background: radial-gradient(circle, rgba(99, 102, 241, 0.24), transparent 70%);
  transform: translate(calc((var(--mx) - 50%) * -0.34), calc((var(--my) - 50%) * 0.42));
}

.auth-ambient__orb--pearl {
  bottom: 4%;
  left: 34%;
  width: 32rem;
  height: 32rem;
  background: radial-gradient(circle, rgba(56, 189, 248, 0.22), transparent 70%);
  transform: translate(calc((var(--mx) - 50%) * 0.28), calc((var(--my) - 50%) * -0.36));
}

.dark .auth-ambient__orb--coral {
  background: radial-gradient(circle, rgba(224, 122, 95, 0.22), transparent 70%);
}

.dark .auth-ambient__orb--indigo {
  background: radial-gradient(circle, rgba(99, 102, 241, 0.22), transparent 70%);
}

.dark .auth-ambient__orb--pearl {
  background: radial-gradient(circle, rgba(56, 189, 248, 0.16), transparent 70%);
}

/* Unified Topbar */
.auth-topbar {
  position: relative;
  z-index: 3;
  display: flex;
  width: min(78rem, 100%);
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  margin-inline: auto;
  padding: 1rem clamp(1.25rem, 3.5vw, 2.5rem);
  flex-shrink: 0;
}

.auth-topbar__left {
  display: flex;
  align-items: center;
  gap: 0.9rem;
}

.auth-brand-lockup {
  display: inline-flex;
  align-items: center;
  gap: 0.55rem;
  color: var(--auth-ink);
  text-decoration: none;
}

.auth-brand-lockup__icon {
  display: grid;
  width: 2rem;
  height: 2rem;
  place-items: center;
  border: 1px solid var(--auth-border);
  border-radius: 999px;
  background: var(--auth-pill-bg);
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.auth-brand-lockup__icon svg {
  width: 1.2rem;
  height: 1.2rem;
}

.auth-brand-lockup__name {
  font-size: 0.92rem;
  font-weight: 650;
  letter-spacing: -0.02em;
}

.auth-pill-btn,
.auth-theme-btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.3rem;
  border: 1px solid var(--auth-border);
  border-radius: 999px;
  background: var(--auth-pill-bg);
  color: var(--auth-ink-2);
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
  transition: color 0.2s ease, border-color 0.2s ease, transform 0.2s ease, background 0.2s ease;
}

.auth-pill-btn {
  height: 2.05rem;
  padding: 0 0.8rem 0 0.6rem;
  font-size: 0.76rem;
  font-weight: 550;
  text-decoration: none;
}

.auth-pill-btn svg,
.auth-theme-btn svg {
  width: 0.92rem;
  height: 0.92rem;
}

.auth-theme-btn {
  width: 2.2rem;
  height: 2.2rem;
  cursor: pointer;
}

.auth-pill-btn:hover,
.auth-theme-btn:hover {
  border-color: color-mix(in srgb, var(--auth-ink) 24%, transparent);
  color: var(--auth-ink);
  transform: translateY(-1px);
}

/* Main 2-Column Grid */
.auth-grid {
  position: relative;
  z-index: 2;
  display: grid;
  flex: 1;
  grid-template-columns: minmax(0, 1fr) minmax(0, 1fr);
  align-items: center;
  gap: clamp(1.5rem, 4vw, 4rem);
  width: min(78rem, 100%);
  min-height: 0;
  margin-inline: auto;
  padding: 0 clamp(1.25rem, 3.5vw, 2.5rem) 1.5rem;
}

/* Left Open Editorial Showcase */
.auth-showcase {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 1.5rem;
  min-width: 0;
  text-align: center;
}

.auth-showcase__sculpture {
  display: grid;
  place-items: center;
}

.auth-sculpture {
  width: min(22rem, 50vh);
  height: auto;
  color: var(--auth-ink);
}

.auth-sculpture__halo {
  transform-origin: 180px 180px;
  animation: auth-breathe 7s ease-in-out infinite;
}

.auth-sculpture__orbit {
  transform-origin: 180px 180px;
}

.auth-sculpture__orbit--slow {
  animation: auth-spin 42s linear infinite;
}

.auth-sculpture__orbit--reverse {
  animation: auth-spin 28s linear infinite reverse;
}

.auth-sculpture__orbit--inner {
  animation: auth-spin 18s linear infinite;
}

.auth-sculpture__core {
  transform-origin: 180px 180px;
  animation: auth-pulse 4.5s ease-in-out infinite;
}

.auth-showcase__copy {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0.55rem;
}

.auth-showcase__quote {
  max-width: 24rem;
  color: var(--auth-ink);
  font-size: 1.05rem;
  font-weight: 500;
  line-height: 1.55;
  letter-spacing: -0.015em;
}

.auth-showcase__colophon {
  color: var(--auth-ink-3);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.65rem;
  letter-spacing: 0.14em;
}

/* Right Frosted-Glass Card */
.auth-card-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 0;
}

.auth-card {
  display: flex;
  flex-direction: column;
  width: min(31.5rem, 100%);
  min-height: 32.5rem;
  padding: clamp(1.75rem, 3.2vh, 2.25rem) clamp(1.65rem, 3.2vw, 2.35rem);
  border: 1px solid var(--auth-card-border);
  border-radius: 1.65rem;
  background: var(--auth-card-bg);
  box-shadow: var(--auth-card-shadow);
  backdrop-filter: blur(28px) saturate(165%);
  -webkit-backdrop-filter: blur(28px) saturate(165%);
}

/* Session States */
.auth-state {
  display: inline-flex;
  align-items: center;
  gap: 0.65rem;
  color: var(--auth-ink-2);
  font-size: 0.88rem;
}

.auth-state__spinner {
  width: 1rem;
  height: 1rem;
  border: 2px solid var(--auth-border);
  border-top-color: var(--auth-ink);
  border-radius: 999px;
  animation: auth-spin 0.7s linear infinite;
}

.auth-state-card {
  display: flex;
  flex-direction: column;
  align-items: center;
  width: min(24rem, 100%);
  padding: 2rem 1.75rem;
  border: 1px solid var(--auth-card-border);
  border-radius: 1.65rem;
  background: var(--auth-card-bg);
  box-shadow: var(--auth-card-shadow);
  backdrop-filter: blur(28px) saturate(165%);
  -webkit-backdrop-filter: blur(28px) saturate(165%);
  text-align: center;
}

.auth-state-card__avatar,
.auth-state-card__monogram {
  width: 3.75rem;
  height: 3.75rem;
  border-radius: 999px;
}

.auth-state-card__avatar {
  object-fit: cover;
  border: 1px solid var(--auth-border);
}

.auth-state-card__monogram {
  display: grid;
  place-items: center;
  background: linear-gradient(135deg, rgba(224, 122, 95, 0.16), rgba(99, 102, 241, 0.18));
  border: 1px solid var(--auth-border);
  color: var(--auth-ink);
  font-size: 1.35rem;
  font-weight: 650;
}

.auth-state-card h1 {
  margin-top: 1rem;
  color: var(--auth-ink);
  font-size: 1.35rem;
  font-weight: 650;
  letter-spacing: -0.025em;
}

.auth-state-card p {
  margin-top: 0.45rem;
  color: var(--auth-ink-2);
  font-size: 0.86rem;
  line-height: 1.6;
}

.auth-state-card__actions {
  display: flex;
  gap: 0.65rem;
  margin-top: 1.25rem;
}

.auth-state-card__actions a {
  padding: 0.55rem 1.1rem;
  border-radius: 999px;
  font-size: 0.82rem;
  font-weight: 600;
  text-decoration: none;
  transition: transform 0.18s ease, opacity 0.18s ease;
}

.auth-state-card__actions a.is-primary {
  background: var(--auth-ink);
  color: var(--auth-bg);
}

.auth-state-card__actions a.is-secondary {
  border: 1px solid var(--auth-border);
  color: var(--auth-ink-2);
}

.auth-state-card__actions a:hover {
  transform: translateY(-1px);
}

@keyframes auth-spin {
  to { transform: rotate(360deg); }
}

@keyframes auth-breathe {
  0%, 100% { transform: scale(0.95); opacity: 0.85; }
  50% { transform: scale(1.06); opacity: 1; }
}

@keyframes auth-pulse {
  0%, 100% { transform: scale(0.98); }
  50% { transform: scale(1.03); }
}

/* Responsive: Mobile / Tablet (< 960px) or very short viewports (< 640px height) */
@media (max-width: 959px), (max-height: 639px) {
  .auth-page {
    height: auto;
    min-height: 100dvh;
    overflow-y: auto;
  }

  .auth-grid {
    grid-template-columns: 1fr;
    padding-bottom: 2rem;
  }

  .auth-showcase {
    display: none;
  }
}

@media (max-width: 639px) {
  .auth-card {
    min-height: auto;
  }
}

@media (prefers-reduced-motion: reduce) {
  .auth-ambient__orb,
  .auth-sculpture__halo,
  .auth-sculpture__orbit,
  .auth-sculpture__core {
    animation: none !important;
    transition: none !important;
  }
}
</style>
