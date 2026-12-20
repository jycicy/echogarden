<template>
  <span
    class="echo-brand"
    :class="{ 'echo-brand--interactive': interactive }"
    :style="{ width: `${size}px`, height: `${size}px` }"
    aria-hidden="true"
  >
    <svg viewBox="0 0 32 32" fill="none" class="w-full h-full block">
      <!-- Squircle Tile -->
      <rect
        x="1"
        y="1"
        width="30"
        height="30"
        rx="8.25"
        class="fill-[#141413] dark:fill-[#F4F3EF] transition-colors duration-300"
      />
      <!-- Subtle Top Specular Sheen (no defs id to avoid multi-instance collisions) -->
      <path
        d="M9.25 1.5h13.5A7.75 7.75 0 0 1 30.5 9.25v5.25H1.5V9.25A7.75 7.75 0 0 1 9.25 1.5Z"
        class="fill-white/[0.05] dark:fill-white/[0.35] pointer-events-none"
      />
      <!-- Inner Hairline Bevel -->
      <rect
        x="1.5"
        y="1.5"
        width="29"
        height="29"
        rx="7.75"
        stroke-width="1"
        class="stroke-white/[0.15] dark:stroke-black/[0.12] transition-colors duration-300"
      />
      <!-- Outer Harmonic Echo Arc -->
      <path
        d="M 22.2 10.1 A 8.2 8.2 0 1 0 22.2 21.9"
        stroke-width="2.5"
        stroke-linecap="round"
        class="echo-brand__arc stroke-[#F4F3EF] dark:stroke-[#141413] transition-colors duration-300"
      />
      <!-- Center Echo Pulse Bar -->
      <path
        d="M 13.3 16 H 17.9"
        stroke-width="2.5"
        stroke-linecap="round"
        class="echo-brand__pulse stroke-[#F4F3EF] dark:stroke-[#141413] transition-colors duration-300"
      />
      <!-- Focal Resonance Seed Dot -->
      <circle
        cx="22.9"
        cy="16"
        r="1.9"
        class="echo-brand__seed fill-[#F4F3EF] dark:fill-[#141413] transition-colors duration-300"
      />
    </svg>
  </span>
</template>

<script setup lang="ts">
withDefaults(
  defineProps<{
    size?: number | string
    interactive?: boolean
  }>(),
  {
    size: 30,
    interactive: false
  }
)
</script>

<style>
.echo-brand {
  display: inline-flex;
  flex-shrink: 0;
  border-radius: 26%;
  box-shadow: 0 2px 6px -1px rgba(0, 0, 0, 0.16), 0 1px 2px rgba(0, 0, 0, 0.08);
  transition: transform 0.34s cubic-bezier(0.22, 1, 0.36, 1), box-shadow 0.34s ease;
}

.dark .echo-brand {
  box-shadow: 0 2px 8px -1px rgba(0, 0, 0, 0.45), 0 1px 2px rgba(0, 0, 0, 0.3);
}

.echo-brand__pulse {
  opacity: 0.78;
  transition: transform 0.34s cubic-bezier(0.22, 1, 0.36, 1), opacity 0.25s ease;
}

.echo-brand__seed {
  transform-origin: 22.9px 16px;
  transition: transform 0.34s cubic-bezier(0.22, 1, 0.36, 1);
}

.group:hover .echo-brand--interactive,
.echo-brand--interactive:hover {
  transform: scale(1.055);
  box-shadow: 0 6px 14px -3px rgba(0, 0, 0, 0.22);
}

.dark .group:hover .echo-brand--interactive,
.dark .echo-brand--interactive:hover {
  box-shadow: 0 6px 16px -3px rgba(0, 0, 0, 0.55);
}

.group:hover .echo-brand--interactive .echo-brand__pulse,
.echo-brand--interactive:hover .echo-brand__pulse {
  opacity: 1;
  transform: translateX(0.65px);
}

.group:hover .echo-brand--interactive .echo-brand__seed,
.echo-brand--interactive:hover .echo-brand__seed {
  transform: scale(1.15);
}

@media (prefers-reduced-motion: reduce) {
  .echo-brand,
  .echo-brand__pulse,
  .echo-brand__seed {
    transition: none;
  }

  .group:hover .echo-brand--interactive,
  .echo-brand--interactive:hover,
  .group:hover .echo-brand--interactive .echo-brand__pulse,
  .echo-brand--interactive:hover .echo-brand__pulse,
  .group:hover .echo-brand--interactive .echo-brand__seed,
  .echo-brand--interactive:hover .echo-brand__seed {
    transform: none;
  }
}
</style>
