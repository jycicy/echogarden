<template>
  <div class="min-h-screen bg-transparent text-txt dark:text-txt-dark font-sans transition-colors duration-300 flex flex-col relative selection:bg-accent/20 selection:text-accent dark:selection:text-accent-dark">
    <!-- Ambient Background Light Orb (Google / Apple Style Subtle Glow) -->
    <div class="fixed top-0 left-1/2 -translate-x-1/2 w-[700px] h-[320px] bg-gradient-to-b from-accent/10 via-accent/5 to-transparent dark:from-accent-dark/8 dark:via-accent-dark/3 dark:to-transparent blur-3xl pointer-events-none -z-10"></div>

    <!-- Apple-style Floating Island Navigation Capsule -->
    <header class="fixed top-4 left-0 right-0 z-50 flex justify-center px-4 pointer-events-none">
      <nav class="pointer-events-auto w-full max-w-4xl h-14 rounded-full apple-glass px-4 md:px-6 flex items-center justify-between apple-spring">
        <!-- Logo -->
        <NuxtLink to="/" class="flex items-center gap-2 group">
          <div class="w-7 h-7 rounded-full bg-accent/15 dark:bg-accent-dark/20 flex items-center justify-center text-accent dark:text-accent-dark group-hover:scale-110 apple-spring-fast">
            <svg width="15" height="15" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
              <path d="M12 12 2.1 12a10.1 10.1 0 0 0 9.9 10"></path>
            </svg>
          </div>
          <div class="font-serif text-base font-semibold tracking-tight text-txt dark:text-txt-dark flex items-center">
            <span>Echo</span>
            <span class="text-accent dark:text-accent-dark font-sans font-bold ml-0.5">Garden</span>
          </div>
        </NuxtLink>

        <!-- Center Nav Links: iOS Pill Style -->
        <div class="flex items-center gap-1 bg-black/[0.03] dark:bg-white/[0.04] p-1 rounded-full border border-black/[0.04] dark:border-white/[0.04]">
          <NuxtLink
            to="/"
            class="px-4 py-1.5 text-xs font-medium rounded-full apple-spring-fast"
            :class="route.path === '/' ? 'bg-white dark:bg-bg-dark-elevated text-txt dark:text-txt-dark shadow-sm' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            首页
          </NuxtLink>
          <NuxtLink
            to="/chat"
            class="px-4 py-1.5 text-xs font-medium rounded-full flex items-center gap-1.5 apple-spring-fast"
            :class="route.path === '/chat' ? 'bg-white dark:bg-bg-dark-elevated text-accent dark:text-accent-dark shadow-sm font-semibold' : 'text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark'"
          >
            <span class="w-1.5 h-1.5 rounded-full bg-accent dark:bg-accent-dark animate-pulse"></span>
            AI 导师
          </NuxtLink>
        </div>

        <!-- Right: Actions -->
        <div class="flex items-center gap-3">
          <!-- Dark mode toggle with circular sweep wave animation -->
          <button
            @click="toggleTheme($event)"
            class="w-8 h-8 flex items-center justify-center rounded-full hover:bg-black/[0.04] dark:hover:bg-white/[0.08] apple-spring-fast text-txt-secondary dark:text-txt-dark-secondary hover:text-txt dark:hover:text-txt-dark cursor-pointer"
            aria-label="Toggle dark mode"
          >
            <svg v-if="isDark" class="w-4 h-4 transform rotate-0 hover:rotate-45 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <circle cx="12" cy="12" r="5"/><path d="M12 1v2M12 21v2M4.22 4.22l1.42 1.42M18.36 18.36l1.42 1.42M1 12h2M21 12h2M4.22 19.78l1.42-1.42M18.36 5.64l1.42-1.42"/>
            </svg>
            <svg v-else class="w-4 h-4 transform rotate-0 hover:-rotate-12 transition-transform duration-500" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
              <path d="M21 12.79A9 9 0 1 1 11.21 3 7 7 0 0 0 21 12.79z"/>
            </svg>
          </button>

          <!-- User Avatar Pill with Clickable Sponsor Action -->
          <button
            @click="showSponsor = true"
            class="flex items-center gap-2 pl-2 border-l border-border/50 dark:border-border-dark/50 hover:opacity-80 apple-spring-fast cursor-pointer"
            title="查看博主赞赏 / 投喂"
          >
            <div class="relative flex-shrink-0">
              <img src="/avatar.jpg" alt="jycicy avatar" class="w-7 h-7 rounded-full object-cover ring-2 ring-accent/20 dark:ring-accent-dark/30" />
              <span class="absolute -bottom-0.5 -right-0.5 w-2.5 h-2.5 rounded-full bg-accent dark:bg-accent-dark ring-2 ring-bg dark:ring-bg-dark"></span>
            </div>
            <span class="hidden sm:inline-block text-xs font-semibold text-txt-secondary dark:text-txt-dark-secondary font-mono tracking-wide">jycicy</span>
          </button>
        </div>
      </nav>
    </header>

    <!-- Content -->
    <main class="pt-24 flex-1">
      <slot />
    </main>

    <!-- Footer: Clean Apple/Google Tone -->
    <footer class="mt-20 border-t border-border/40 dark:border-border-dark/40 py-12 transition-colors duration-300">
      <div class="max-w-5xl mx-auto px-6">
        <div class="flex flex-col md:flex-row items-center justify-between gap-6">
          <div class="flex items-center gap-2">
            <div class="w-6 h-6 rounded-full bg-accent/15 dark:bg-accent-dark/20 flex items-center justify-center text-accent dark:text-accent-dark">
              <svg width="13" height="13" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 2a10 10 0 1 0 10 10H12V2z"></path>
              </svg>
            </div>
            <span class="font-serif text-sm font-semibold text-txt dark:text-txt-dark">EchoGarden</span>
          </div>
          <p class="text-xs text-txt-muted dark:text-txt-dark-muted font-serif italic text-center">
            在知识的花园里，播种每一次真诚的思考
          </p>
          <div class="flex items-center gap-4 text-xs font-mono text-txt-muted dark:text-txt-dark-muted">
            <span>© {{ new Date().getFullYear() }}</span>
            <span>·</span>
            <span class="flex items-center gap-1">
              <span class="w-1.5 h-1.5 rounded-full bg-accent/80 dark:bg-accent-dark/80"></span>
              All Systems Nominal
            </span>
          </div>
        </div>
      </div>
    </footer>

    <!-- Global Sponsor Modal -->
    <SponsorModal v-model="showSponsor" />
  </div>
</template>

<script setup>
const route = useRoute()
const showSponsor = ref(false)
const { isDark, toggleTheme } = useThemeToggle()
</script>
