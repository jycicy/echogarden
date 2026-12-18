<template>
  <div
    class="echo-toast-host fixed top-5 inset-x-0 z-[120] flex flex-col items-center gap-2.5 px-4 pointer-events-none"
  >
    <TransitionGroup name="toast-slide" tag="div" class="w-full flex flex-col items-center gap-2.5">
      <div
        v-for="item in toasts"
        :key="item.id"
        :role="item.type === 'error' ? 'alert' : 'status'"
        :aria-live="item.type === 'error' ? 'assertive' : 'polite'"
        @mouseenter="pause(item.id)"
        @mouseleave="resume(item.id)"
        class="pointer-events-auto w-full max-w-md rounded-2xl px-4 py-3 shadow-xl border backdrop-blur-xl relative overflow-hidden bg-white/92 dark:bg-[#18181D]/92 border-black/[0.08] dark:border-white/[0.11] text-txt dark:text-txt-dark flex items-center gap-3"
      >
        <!-- Left Icon Pill -->
        <span
          class="w-6 h-6 rounded-full flex items-center justify-center shrink-0"
          :class="iconBgClass(item.type)"
          aria-hidden="true"
        >
          <svg v-if="item.type === 'success'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="20 6 9 17 4 12" />
          </svg>
          <svg v-else-if="item.type === 'error'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.4" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="9" />
            <line x1="12" y1="8" x2="12" y2="12.5" />
            <line x1="12" y1="16" x2="12.01" y2="16" />
          </svg>
          <svg v-else-if="item.type === 'warning'" class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round">
            <path d="M10.29 3.86 1.82 18a2 2 0 0 0 1.71 3h16.94a2 2 0 0 0 1.71-3L13.71 3.86a2 2 0 0 0-3.42 0Z" />
            <line x1="12" y1="9" x2="12" y2="13.5" />
            <line x1="12" y1="17" x2="12.01" y2="17" />
          </svg>
          <svg v-else class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.3" stroke-linecap="round" stroke-linejoin="round">
            <circle cx="12" cy="12" r="9" />
            <line x1="12" y1="16" x2="12" y2="12" />
            <line x1="12" y1="8" x2="12.01" y2="8" />
          </svg>
        </span>

        <!-- Message -->
        <p class="text-[13px] font-medium leading-snug flex-1 [overflow-wrap:anywhere]">
          {{ item.message }}
        </p>

        <!-- Dismiss Button -->
        <button
          type="button"
          aria-label="关闭提示"
          @click="dismiss(item.id)"
          class="w-6 h-6 rounded-full flex items-center justify-center shrink-0 text-txt-muted dark:text-txt-dark-muted hover:text-txt dark:hover:text-txt-dark hover:bg-black/[0.06] dark:hover:bg-white/[0.08] transition-colors cursor-pointer"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
            <line x1="18" y1="6" x2="6" y2="18" />
            <line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </button>

        <!-- Subtle Bottom Auto-Dismiss Progress Line -->
        <span
          :key="`${item.id}-${item.cycle}`"
          aria-hidden="true"
          class="echo-toast-progress absolute bottom-0 left-0 right-0 h-[2px] origin-left"
          :class="progressBarClass(item.type)"
          :style="{
            animationDuration: `${item.duration}ms`,
            animationPlayState: item.paused ? 'paused' : 'running'
          }"
        ></span>
      </div>
    </TransitionGroup>
  </div>
</template>

<script setup>
const { toasts, dismiss, pause, resume } = useToast()

function iconBgClass(type) {
  if (type === 'success') {
    return 'bg-emerald-500/12 text-emerald-600 dark:bg-emerald-400/15 dark:text-emerald-400'
  }
  if (type === 'error') {
    return 'bg-red-500/12 text-red-600 dark:bg-red-400/15 dark:text-red-400'
  }
  if (type === 'warning') {
    return 'bg-amber-500/12 text-amber-600 dark:bg-amber-400/15 dark:text-amber-400'
  }
  return 'bg-black/[0.06] text-txt dark:bg-white/[0.1] dark:text-txt-dark'
}

function progressBarClass(type) {
  if (type === 'success') return 'bg-emerald-500/70 dark:bg-emerald-400/70'
  if (type === 'error') return 'bg-red-500/75 dark:bg-red-400/75'
  if (type === 'warning') return 'bg-amber-500/75 dark:bg-amber-400/75'
  return 'bg-[#141413]/45 dark:bg-[#F4F3EF]/50'
}
</script>

<style scoped>
.echo-toast-progress {
  animation-name: echo-toast-shrink;
  animation-timing-function: linear;
  animation-fill-mode: forwards;
}

@keyframes echo-toast-shrink {
  from {
    transform: scaleX(1);
  }
  to {
    transform: scaleX(0);
  }
}

.toast-slide-enter-active,
.toast-slide-leave-active,
.toast-slide-move {
  transition: all 0.28s cubic-bezier(0.16, 1, 0.3, 1);
}

.toast-slide-enter-from {
  opacity: 0;
  transform: translateY(-14px) scale(0.96);
}

.toast-slide-leave-to {
  opacity: 0;
  transform: translateY(-10px) scale(0.96);
}

@media (prefers-reduced-motion: reduce) {
  .toast-slide-enter-active,
  .toast-slide-leave-active,
  .toast-slide-move {
    transition-duration: 0.01ms !important;
  }
}
</style>
