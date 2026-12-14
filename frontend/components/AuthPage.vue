<template>
  <main class="auth-page">
    <section class="auth-showcase" aria-label="EchoGarden 介绍">
      <div class="auth-showcase__mesh" aria-hidden="true"></div>
      <div class="auth-showcase__orbit" aria-hidden="true">
        <span class="orbit-ring orbit-ring--one"></span>
        <span class="orbit-ring orbit-ring--two"></span>
        <span class="orbit-ring orbit-ring--three"></span>
        <span class="orbit-dot orbit-dot--one"></span>
        <span class="orbit-dot orbit-dot--two"></span>
        <span class="orbit-dot orbit-dot--three"></span>
        <img src="/avatar.jpg" alt="" />
      </div>

      <NuxtLink to="/" class="auth-showcase__brand">
        <span class="auth-showcase__mark" aria-hidden="true">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8">
            <path d="M12 21c-4.8-2.7-7-6-7-10.2C5 6.6 8 3.8 12 3.8s7 2.8 7 7c0 4.2-2.2 7.5-7 10.2Z" />
            <path d="M12 21V9" />
            <path d="M12 13c-2.2-.2-3.7-1.4-4.4-3.4C9.8 9.8 11.3 11 12 13Z" />
            <path d="M12 11c2-.2 3.4-1.3 4.1-3.1C14 8.1 12.7 9.2 12 11Z" />
          </svg>
        </span>
        <span>
          <strong>EchoGarden</strong>
          <small>JYCICY'S DIGITAL GARDEN</small>
        </span>
      </NuxtLink>

      <div class="auth-showcase__copy">
        <p class="auth-showcase__eyebrow">WRITE · BUILD · ECHO</p>
        <h2>把想法种进土里，<br />等它长出回声。</h2>
        <p>
          这里记录开发、算法、二次元和日常碎片。登录之后，
          你也可以在文章与留言里留下自己的声音。
        </p>
        <div class="auth-showcase__chips" aria-label="花园频道">
          <span>开发调优</span>
          <span>算法</span>
          <span>二次元</span>
          <span>谈天说地</span>
        </div>
      </div>

      <div class="auth-showcase__cards" aria-hidden="true">
        <article class="echo-card echo-card--mint">
          <small>GARDEN NOTE</small>
          <strong>每一次真诚的记录，都会在未来某个时刻长出回声。</strong>
        </article>
        <article class="echo-card echo-card--cream">
          <small>VISITOR PASS</small>
          <strong>评论 · 留言 · 点赞</strong>
          <span>一个账号，参与整座花园。</span>
        </article>
      </div>

      <p class="auth-showcase__foot">© {{ new Date().getFullYear() }} Jycicy · 持续更新中</p>
    </section>

    <section class="auth-entry">
      <header class="auth-entry__topbar">
        <NuxtLink to="/" class="auth-entry__back">
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" aria-hidden="true">
            <path d="m15 18-6-6 6-6" />
          </svg>
          返回花园
        </NuxtLink>
        <button
          type="button"
          class="auth-entry__theme"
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

      <div class="auth-entry__content">
        <div v-if="checkingSession" class="auth-entry__state" role="status">
          <span class="auth-entry__spinner" aria-hidden="true"></span>
          正在确认登录状态…
        </div>

        <div v-else-if="isAuthenticated" class="auth-entry__state auth-entry__state--card">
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

      <footer class="auth-entry__footer">
        <span>EchoGarden</span>
        <small>文章无需登录即可阅读，互动需要账号。</small>
      </footer>
    </section>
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
  display: grid;
  grid-template-columns: minmax(0, 1.08fr) minmax(28rem, 0.92fr);
  min-height: 100dvh;
  color: var(--text);
  background: #faf9f5;
}

.auth-showcase {
  position: relative;
  display: flex;
  min-height: 100dvh;
  flex-direction: column;
  overflow: hidden;
  padding: clamp(1.5rem, 3.2vw, 3rem);
  background:
    radial-gradient(circle at 82% 18%, rgba(154, 175, 143, 0.2), transparent 31rem),
    radial-gradient(circle at 12% 88%, rgba(120, 145, 150, 0.13), transparent 26rem),
    linear-gradient(145deg, #1a241c 0%, #121712 52%, #0d110e 100%);
  color: #f7f4ec;
}

.auth-showcase__mesh {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.035) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.035) 1px, transparent 1px);
  background-size: 44px 44px;
  mask-image: linear-gradient(to bottom, black, transparent 82%);
  pointer-events: none;
}

.auth-showcase__orbit {
  position: absolute;
  top: 7%;
  right: -7rem;
  width: clamp(22rem, 34vw, 34rem);
  aspect-ratio: 1;
  pointer-events: none;
}

.orbit-ring {
  position: absolute;
  inset: 0;
  border: 1px solid rgba(216, 232, 211, 0.18);
  border-radius: 999px;
}

.orbit-ring--two { inset: 13%; border-style: dashed; animation: auth-orbit-spin 46s linear infinite; }
.orbit-ring--three { inset: 27%; border-color: rgba(216, 232, 211, 0.28); }

.orbit-dot {
  position: absolute;
  width: 0.65rem;
  height: 0.65rem;
  border-radius: 999px;
  box-shadow: 0 0 0 6px rgba(255, 255, 255, 0.06);
}

.orbit-dot--one { top: 12%; left: 20%; background: #d9f3e1; }
.orbit-dot--two { right: 9%; bottom: 28%; background: #f5d75e; }
.orbit-dot--three { bottom: 8%; left: 34%; background: #dcecfa; }

.auth-showcase__orbit img {
  position: absolute;
  top: 50%;
  left: 50%;
  width: clamp(6.5rem, 10vw, 9rem);
  height: clamp(6.5rem, 10vw, 9rem);
  border: 1px solid rgba(255, 255, 255, 0.28);
  border-radius: 999px;
  object-fit: cover;
  box-shadow: 0 28px 70px rgba(0, 0, 0, 0.42), 0 0 0 12px rgba(255, 255, 255, 0.045);
  transform: translate(-50%, -50%);
}

.auth-showcase__brand,
.auth-showcase__copy,
.auth-showcase__cards,
.auth-showcase__foot {
  position: relative;
  z-index: 1;
}

.auth-showcase__brand {
  display: inline-flex;
  align-items: center;
  gap: 0.75rem;
  width: fit-content;
  color: inherit;
}

.auth-showcase__mark {
  display: grid;
  width: 2.75rem;
  height: 2.75rem;
  place-items: center;
  border: 1px solid rgba(255, 255, 255, 0.16);
  border-radius: 0.9rem;
  background: rgba(255, 255, 255, 0.08);
  color: #d9f3e1;
  backdrop-filter: blur(16px);
  -webkit-backdrop-filter: blur(16px);
}

.auth-showcase__mark svg { width: 1.35rem; height: 1.35rem; }
.auth-showcase__brand strong,
.auth-showcase__brand small { display: block; line-height: 1.15; }
.auth-showcase__brand strong { font-size: 1rem; font-weight: 700; letter-spacing: -0.02em; }
.auth-showcase__brand small {
  margin-top: 0.22rem;
  color: rgba(247, 244, 236, 0.56);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.58rem;
  letter-spacing: 0.16em;
}

.auth-showcase__copy {
  max-width: 39rem;
  margin-top: clamp(4rem, 11vh, 8rem);
}

.auth-showcase__eyebrow {
  color: #b9d8ad;
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.22em;
}

.auth-showcase__copy h2 {
  margin-top: 1.1rem;
  font-size: clamp(2.7rem, 5.2vw, 5.15rem);
  font-weight: 650;
  letter-spacing: -0.055em;
  line-height: 1.08;
}

.auth-showcase__copy > p:last-of-type {
  max-width: 31rem;
  margin-top: 1.35rem;
  color: rgba(247, 244, 236, 0.68);
  font-size: 1rem;
  line-height: 1.75;
}

.auth-showcase__chips {
  display: flex;
  flex-wrap: wrap;
  gap: 0.55rem;
  margin-top: 1.7rem;
}

.auth-showcase__chips span {
  padding: 0.48rem 0.78rem;
  border: 1px solid rgba(255, 255, 255, 0.14);
  border-radius: 999px;
  background: rgba(255, 255, 255, 0.065);
  color: rgba(247, 244, 236, 0.82);
  font-size: 0.78rem;
  font-weight: 600;
  backdrop-filter: blur(14px);
  -webkit-backdrop-filter: blur(14px);
}

.auth-showcase__cards {
  display: grid;
  grid-template-columns: 1.25fr 0.75fr;
  gap: 0.9rem;
  max-width: 42rem;
  margin-top: auto;
  padding-top: 3rem;
}

.echo-card {
  min-height: 8.2rem;
  padding: 1.15rem;
  border: 1px solid rgba(255, 255, 255, 0.5);
  border-radius: 1.25rem;
  color: #1d2a20;
  box-shadow: 0 24px 50px rgba(0, 0, 0, 0.22);
}

.echo-card--mint { background: linear-gradient(145deg, #e3ead9, #eef0e4); transform: rotate(-1.2deg); }
.echo-card--cream { background: linear-gradient(145deg, #f2ead8, #f8f5e8); transform: rotate(1.4deg) translateY(0.65rem); }
.echo-card small {
  display: block;
  color: rgba(29, 42, 32, 0.52);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.58rem;
  font-weight: 700;
  letter-spacing: 0.16em;
}
.echo-card strong { display: block; margin-top: 0.65rem; font-size: 1rem; line-height: 1.55; letter-spacing: -0.02em; }
.echo-card span { display: block; margin-top: 0.45rem; color: rgba(29, 42, 32, 0.62); font-size: 0.8rem; line-height: 1.55; }

.auth-showcase__foot {
  margin-top: 2rem;
  color: rgba(247, 244, 236, 0.42);
  font-family: ui-monospace, SFMono-Regular, Menlo, Consolas, monospace;
  font-size: 0.66rem;
}

.auth-entry {
  position: relative;
  display: flex;
  min-height: 100dvh;
  flex-direction: column;
  background:
    radial-gradient(circle at 90% 0%, rgba(91, 117, 83, 0.1), transparent 22rem),
    #faf9f5;
}

.dark .auth-entry {
  background:
    radial-gradient(circle at 90% 0%, rgba(122, 154, 112, 0.13), transparent 22rem),
    #141210;
}

.auth-entry__topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 1.25rem clamp(1.25rem, 3vw, 2.25rem);
}

.auth-entry__back,
.auth-entry__theme {
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
  border: 1px solid color-mix(in srgb, var(--border) 80%, transparent);
  border-radius: 999px;
  background: color-mix(in srgb, var(--bg-elevated) 82%, transparent);
  color: var(--text-secondary);
  transition: color 0.2s ease, border-color 0.2s ease, transform 0.2s ease;
}

.auth-entry__back { padding: 0.55rem 0.85rem 0.55rem 0.65rem; font-size: 0.8rem; font-weight: 650; }
.auth-entry__back svg,
.auth-entry__theme svg { width: 1rem; height: 1rem; }
.auth-entry__theme { width: 2.45rem; height: 2.45rem; justify-content: center; cursor: pointer; }
.auth-entry__back:hover,
.auth-entry__theme:hover {
  border-color: color-mix(in srgb, var(--accent) 42%, transparent);
  color: var(--accent);
  transform: translateY(-1px);
}

.auth-entry__content {
  display: flex;
  flex: 1;
  align-items: center;
  justify-content: center;
  width: 100%;
  padding: clamp(1rem, 4vh, 2.5rem) clamp(1.25rem, 4vw, 3rem) 3rem;
}

.auth-entry__state {
  display: flex;
  align-items: center;
  gap: 0.65rem;
  color: var(--text-secondary);
  font-size: 0.88rem;
}

.auth-entry__spinner {
  width: 1.05rem;
  height: 1.05rem;
  border: 2px solid color-mix(in srgb, var(--accent) 24%, transparent);
  border-top-color: var(--accent);
  border-radius: 999px;
  animation: auth-entry-spin 0.7s linear infinite;
}

.auth-entry__state--card {
  flex-direction: column;
  max-width: 25rem;
  padding: 2rem;
  border: 1px solid var(--border);
  border-radius: 1.5rem;
  background: color-mix(in srgb, var(--bg-elevated) 92%, transparent);
  box-shadow: 0 24px 60px -34px rgba(26, 22, 19, 0.45);
  text-align: center;
}

.auth-entry__state--card img {
  width: 4.5rem;
  height: 4.5rem;
  border-radius: 999px;
  object-fit: cover;
  box-shadow: 0 0 0 5px var(--accent-light);
}
.auth-entry__state--card h1 { margin-top: 0.7rem; color: var(--text); font-size: 1.45rem; font-weight: 700; letter-spacing: -0.03em; }
.auth-entry__state--card p { line-height: 1.7; }
.auth-entry__state--card div { display: flex; gap: 0.65rem; margin-top: 0.7rem; }
.auth-entry__state--card a {
  padding: 0.65rem 1rem;
  border-radius: 999px;
  background: var(--accent);
  color: #fff;
  font-size: 0.82rem;
  font-weight: 700;
}
.auth-entry__state--card a.is-secondary {
  border: 1px solid var(--border);
  background: transparent;
  color: var(--text-secondary);
}

.auth-entry__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1.15rem clamp(1.25rem, 3vw, 2.25rem);
  border-top: 1px solid color-mix(in srgb, var(--border) 62%, transparent);
  color: var(--text-muted);
  font-size: 0.72rem;
}
.auth-entry__footer span { color: var(--text-secondary); font-weight: 700; }

@keyframes auth-orbit-spin { to { transform: rotate(360deg); } }
@keyframes auth-entry-spin { to { transform: rotate(360deg); } }

@media (max-width: 980px) {
  .auth-page { grid-template-columns: 1fr; }
  .auth-showcase {
    min-height: auto;
    padding: 1.25rem 1.25rem 1.6rem;
  }
  .auth-showcase__orbit {
    top: -5.5rem;
    right: -6rem;
    width: 17rem;
    opacity: 0.82;
  }
  .auth-showcase__orbit img { width: 5.2rem; height: 5.2rem; }
  .auth-showcase__copy { max-width: 32rem; margin-top: 2.6rem; }
  .auth-showcase__copy h2 { font-size: clamp(2.25rem, 10vw, 3.4rem); }
  .auth-showcase__copy > p:last-of-type { font-size: 0.92rem; }
  .auth-showcase__cards,
  .auth-showcase__foot { display: none; }
  .auth-entry { min-height: auto; }
  .auth-entry__content { align-items: flex-start; padding-top: 1.4rem; }
}

@media (max-width: 520px) {
  .auth-showcase__chips { gap: 0.42rem; }
  .auth-showcase__chips span { padding: 0.42rem 0.65rem; font-size: 0.72rem; }
  .auth-entry__footer { align-items: flex-start; flex-direction: column; gap: 0.25rem; }
}
</style>
