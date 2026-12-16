<template>
  <div class="relative w-56 h-56 sm:w-64 sm:h-64 flex items-center justify-center select-none pointer-events-none">
    <!-- Ambient Tri-Tone Prism Aura -->
    <div class="absolute inset-4 rounded-full bg-gradient-to-tr from-[#E07A5F]/20 via-[#6366F1]/14 to-[#38BDF8]/16 dark:from-[#E07A5F]/18 dark:via-[#818CF8]/18 dark:to-[#38BDF8]/14 blur-2xl animate-pulse"></div>

    <!-- Echo Ripples (3 staggered concentric waves) -->
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-txt/15 dark:border-txt-dark/15 animate-echo-ripple"></span>
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-[#6366F1]/25 dark:border-[#818CF8]/25 animate-echo-ripple" style="animation-delay: 1.25s;"></span>
    <span class="absolute w-36 h-36 sm:w-40 sm:h-40 rounded-full border border-[#E07A5F]/20 dark:border-[#E07A5F]/20 animate-echo-ripple" style="animation-delay: 2.5s;"></span>

    <!-- Outer Dashed Blueprint Orbit (CCW) -->
    <div class="absolute inset-1 rounded-full border border-dashed border-txt/15 dark:border-txt-dark/15 animate-orbit-ccw">
      <!-- Orbiting Satellite Dot 1 -->
      <span class="absolute -top-1.5 left-1/2 -translate-x-1/2 w-3 h-3 rounded-full bg-bg-elevated dark:bg-bg-dark-elevated border-2 border-[#6366F1] dark:border-[#818CF8] shadow-sm"></span>
      <!-- Orbiting Satellite Dot 2 -->
      <span class="absolute -bottom-1 left-1/2 -translate-x-1/2 w-2 h-2 rounded-full bg-[#38BDF8]/85"></span>
    </div>

    <!-- Inner Precision Ring (CW) -->
    <div class="absolute inset-7 sm:inset-8 rounded-full border border-border/80 dark:border-border-dark/80 animate-orbit-cw">
      <span class="absolute top-1/2 -right-1.5 -translate-y-1/2 w-2.5 h-2.5 rounded-full bg-[#E07A5F] shadow-sm"></span>
      <span class="absolute top-3 left-4 w-1.5 h-1.5 rounded-full bg-[#6366F1]/80 dark:bg-[#818CF8]/80"></span>
    </div>

    <!-- Floating Micro Tag Chips around the Orbit -->
    <div class="absolute left-0 sm:-left-10 top-8 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary shadow-sm animate-float inline-flex items-center gap-1.5">
      <span class="w-1.5 h-1.5 rounded-full bg-[#6366F1]" aria-hidden="true"></span>
      <span>Java · Spring</span>
    </div>
    <div class="absolute right-0 sm:-right-10 bottom-10 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary shadow-sm animate-float inline-flex items-center gap-1.5" style="animation-delay: 1.4s;">
      <span class="w-1.5 h-1.5 rounded-full bg-[#E07A5F]" aria-hidden="true"></span>
      <span>AI · RAG</span>
    </div>
    <div class="hidden sm:inline-flex items-center gap-1.5 absolute -right-8 top-6 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary shadow-sm animate-float" style="animation-delay: 0.7s;">
      <span class="w-1.5 h-1.5 rounded-full bg-amber-500" aria-hidden="true"></span>
      <span>ACG</span>
    </div>
    <div class="hidden sm:inline-flex items-center gap-1.5 absolute -left-8 bottom-8 px-2.5 py-1 rounded-full apple-glass text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary shadow-sm animate-float" style="animation-delay: 2.1s;">
      <span class="w-1.5 h-1.5 rounded-full bg-[#38BDF8]" aria-hidden="true"></span>
      <span>Algorithm</span>
    </div>

    <!-- Center Floating Avatar Core -->
    <div class="relative z-10 w-24 h-24 sm:w-28 sm:h-28 rounded-full p-1.5 apple-glass shadow-xl animate-float">
      <img
        :src="avatarUrl || '/avatar.jpg'"
        alt="Jycicy Avatar"
        class="w-full h-full rounded-full object-cover ring-2 ring-accent/25 dark:ring-accent-dark/30"
      />
      <span
        class="absolute bottom-1 right-1 w-5 h-5 rounded-full bg-emerald-500 ring-2 ring-white dark:ring-bg-dark-elevated flex items-center justify-center shadow-sm"
        title="在线 · Online"
        aria-hidden="true"
      >
        <span class="w-2 h-2 rounded-full bg-white"></span>
      </span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  avatarUrl: {
    type: String,
    default: '/avatar.jpg'
  }
})
</script>
