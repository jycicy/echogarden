<template>
  <div class="hero-avatar relative inline-flex items-center justify-center select-none">
    <!-- Jewel-Like Double-Bezel Glass Avatar Medallion -->
    <div class="relative w-20 h-20 sm:w-[88px] sm:h-[88px] rounded-full p-1.5 bg-white/85 dark:bg-white/[0.09] border border-black/[0.08] dark:border-white/[0.18] shadow-[0_18px_40px_-14px_rgba(0,0,0,0.22)] dark:shadow-[0_22px_48px_-14px_rgba(0,0,0,0.72)] backdrop-blur-md">
      <img
        :src="avatarUrl || '/avatar.jpg'"
        alt="Jycicy Avatar"
        class="w-full h-full rounded-full object-cover ring-1 ring-black/[0.06] dark:ring-white/[0.14]"
      />
      <!-- Online Status Dot (Emerald Green) -->
      <span
        class="absolute bottom-0.5 right-0.5 w-4 h-4 rounded-full bg-emerald-500 ring-2 ring-white dark:ring-[#16161a] flex items-center justify-center shadow-sm"
        title="在线 · Online"
        aria-hidden="true"
      >
        <span class="absolute inset-0 rounded-full bg-emerald-500/45 hero-avatar__ping"></span>
        <span class="relative w-1.5 h-1.5 rounded-full bg-white"></span>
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

<style>
.hero-avatar__ping {
  animation: hero-avatar-online-ping 2.8s cubic-bezier(0, 0, 0.2, 1) infinite;
}

@keyframes hero-avatar-online-ping {
  0% {
    opacity: 0.6;
    transform: scale(1);
  }
  75%, 100% {
    opacity: 0;
    transform: scale(2);
  }
}

@media (prefers-reduced-motion: reduce) {
  .hero-avatar__ping {
    animation: none;
  }
}
</style>
