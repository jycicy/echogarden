<template>
  <div
    ref="medallionRef"
    class="hero-avatar relative inline-flex items-center justify-center select-none"
    @pointermove="handleMove"
    @pointerleave="handleLeave"
  >
    <!-- Whisper-Quiet Rotating Hairline Orbital Bezel -->
    <span
      class="hero-avatar__orbit pointer-events-none absolute -inset-2.5 rounded-full border border-dashed border-black/[0.11] dark:border-white/[0.14]"
      aria-hidden="true"
    ></span>
    <span
      class="hero-avatar__glow pointer-events-none absolute -inset-1 rounded-full opacity-0 transition-opacity duration-500"
      aria-hidden="true"
    ></span>

    <!-- Jewel-Like Double-Bezel Glass Avatar Medallion with Imperative 3D Tilt & Specular Sheen -->
    <div
      ref="innerRef"
      class="hero-avatar__medallion relative w-24 h-24 sm:w-[104px] sm:h-[104px] rounded-full p-1.5 bg-white/90 dark:bg-white/[0.1] border border-black/[0.08] dark:border-white/[0.2] shadow-[0_22px_50px_-14px_rgba(0,0,0,0.26),inset_0_1px_0_rgba(255,255,255,0.95)] dark:shadow-[0_24px_56px_-14px_rgba(0,0,0,0.78),inset_0_1px_0_rgba(255,255,255,0.18)] backdrop-blur-md transition-transform duration-300 ease-out"
    >
      <img
        :src="avatarUrl || '/avatar.jpg'"
        alt="Jycicy Avatar"
        class="w-full h-full rounded-full object-cover ring-1 ring-black/[0.06] dark:ring-white/[0.14]"
      />
      <!-- Dynamic Sapphire-Glass Specular Glint -->
      <span
        class="hero-avatar__sheen pointer-events-none absolute inset-1.5 rounded-full opacity-0 transition-opacity duration-300"
        aria-hidden="true"
      ></span>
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

const { prefersReducedMotion } = useReducedMotion()
const medallionRef = ref(null)
const innerRef = ref(null)

let cachedRect = null
let cachedRectTs = 0

function handleMove(e) {
  if (prefersReducedMotion.value || e.pointerType === 'touch' || !medallionRef.value || !innerRef.value) return
  const now = performance.now()
  if (!cachedRect || now - cachedRectTs > 300) {
    cachedRect = medallionRef.value.getBoundingClientRect()
    cachedRectTs = now
  }
  const px = (e.clientX - cachedRect.left) / Math.max(1, cachedRect.width)
  const py = (e.clientY - cachedRect.top) / Math.max(1, cachedRect.height)
  const rx = -((py - 0.5) * 2) * 9
  const ry = ((px - 0.5) * 2) * 9
  const el = innerRef.value
  el.style.transform = `perspective(320px) rotateX(${rx.toFixed(1)}deg) rotateY(${ry.toFixed(1)}deg) scale(1.03)`
  el.style.setProperty('--gx', `${(px * 100).toFixed(0)}%`)
  el.style.setProperty('--gy', `${(py * 100).toFixed(0)}%`)
}

function handleLeave() {
  cachedRect = null
  if (innerRef.value) {
    innerRef.value.style.transform = ''
  }
}
</script>

<style>
.hero-avatar__orbit {
  animation: hero-avatar-bezel-spin 36s linear infinite;
}

.hero-avatar__glow {
  background: radial-gradient(circle, rgba(217, 119, 87, 0.16), rgba(99, 102, 241, 0.12) 55%, transparent 72%);
  filter: blur(10px);
}

.hero-avatar__sheen {
  background: radial-gradient(circle at var(--gx, 32%) var(--gy, 28%), rgba(255, 255, 255, 0.42), transparent 58%);
  mix-blend-mode: overlay;
}

.hero-avatar:hover .hero-avatar__glow,
.hero-avatar:hover .hero-avatar__sheen {
  opacity: 1;
}

.hero-avatar__ping {
  animation: hero-avatar-online-ping 2.8s cubic-bezier(0, 0, 0.2, 1) infinite;
}

@keyframes hero-avatar-bezel-spin {
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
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
  .hero-avatar__ping,
  .hero-avatar__orbit {
    animation: none;
  }
}
</style>
