<template>
  <div
    class="echo-ambient-bg fixed inset-0 -z-10 pointer-events-none overflow-hidden select-none"
    :class="[
      variant === 'reading' ? 'echo-ambient-bg--reading' : '',
      isDarkActive ? 'echo-ambient-bg--dark' : ''
    ]"
    aria-hidden="true"
  >
    <!-- Layer 1: Slow-Drifting Atmospheric Light Washes -->
    <div class="echo-ambient-bg__wash echo-ambient-bg__wash--a"></div>
    <div class="echo-ambient-bg__wash echo-ambient-bg__wash--b"></div>

    <!-- Layer 2: Interactive Echo Dot-Field & Click Ripple Canvas -->
    <canvas ref="canvasRef" class="block w-full h-full"></canvas>
  </div>
</template>

<script setup>
const props = defineProps({
  variant: {
    type: String,
    default: 'default',
    validator: (v) => v === 'default' || v === 'reading'
  }
})

const route = useRoute()
const colorMode = useColorMode()
const domDark = ref(false)
const isDarkActive = computed(() => colorMode.value === 'dark' || domDark.value)
const canvasRef = ref(null)

let rafId = 0
let ambientTimer = 0
let motionQuery = null
let classObserver = null
let handleResize = null
let handlePointerMove = null
let handlePointerLeave = null
let handlePointerDown = null
let handleVisibilityChange = null
let handleMotionChange = null
let handleThemeSync = null

onMounted(() => {
  domDark.value = document.documentElement.classList.contains('dark')
  if (typeof MutationObserver !== 'undefined') {
    classObserver = new MutationObserver(() => {
      domDark.value = document.documentElement.classList.contains('dark')
    })
    classObserver.observe(document.documentElement, {
      attributes: true,
      attributeFilter: ['class']
    })
  }

  const canvas = canvasRef.value
  if (!canvas) return
  const ctx = canvas.getContext('2d')
  if (!ctx) return

  motionQuery = window.matchMedia('(prefers-reduced-motion: reduce)')
  let reducedMotion = motionQuery.matches
  const isReading = () => props.variant === 'reading'

  let width = 0
  let height = 0
  let dpr = 1
  let spacing = 36

  const pointer = {
    x: -9999,
    y: -9999,
    targetX: -9999,
    targetY: -9999,
    strength: 0,
    targetStrength: 0
  }

  const ripples = []
  const MAX_RIPPLES = 5
  const RIPPLE_MAX_RADIUS = 380
  const RIPPLE_SPEED = 4.2
  const RIPPLE_BAND = 54
  const AMBIENT_IDLE_MS = 7500

  let lastInteractionAt = performance.now()
  let lastAmbientAt = performance.now() - 4000
  let startTime = performance.now()

  const BUCKETS = 8
  const bucketCoords = Array.from({ length: BUCKETS }, () => [])
  const bucketRadii = Array.from({ length: BUCKETS }, () => [])

  function resizeCanvas() {
    width = window.innerWidth
    height = window.innerHeight
    dpr = Math.min(window.devicePixelRatio || 1, 1.5)
    spacing = width < 640 ? 42 : 36
    canvas.width = Math.max(1, Math.floor(width * dpr))
    canvas.height = Math.max(1, Math.floor(height * dpr))
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  }

  function spawnRipple(x, y, maxStrength = 1) {
    if (ripples.length >= MAX_RIPPLES) {
      ripples.shift()
    }
    ripples.push({
      x,
      y,
      radius: 4,
      alpha: maxStrength
    })
  }

  function drawFrame(now, animate) {
    // Always clear 100% of physical backing-store pixels at identity transform, then restore DPR scale
    ctx.setTransform(1, 0, 0, 1, 0, 0)
    ctx.clearRect(0, 0, canvas.width, canvas.height)
    ctx.setTransform(dpr, 0, 0, dpr, 0, 0)

    const dark = isDarkActive.value || document.documentElement.classList.contains('dark')
    const reading = isReading()
    const time = animate ? (now - startTime) * 0.001 : 0

    // Smoothly interpolate pointer state
    if (animate) {
      pointer.x += (pointer.targetX - pointer.x) * 0.14
      pointer.y += (pointer.targetY - pointer.y) * 0.14
      pointer.strength += (pointer.targetStrength - pointer.strength) * 0.12
    }

    // Soft radial cursor spotlight (balanced for light & dark canvas)
    if (pointer.strength > 0.015) {
      const spotRadius = reading ? 155 : 220
      const spotAlpha = dark
        ? (reading ? 0.045 : 0.09) * pointer.strength
        : (reading ? 0.028 : 0.05) * pointer.strength
      const grad = ctx.createRadialGradient(
        pointer.x,
        pointer.y,
        0,
        pointer.x,
        pointer.y,
        spotRadius
      )
      if (dark) {
        grad.addColorStop(0, `rgba(244, 243, 239, ${spotAlpha})`)
        grad.addColorStop(0.48, `rgba(129, 140, 248, ${spotAlpha * 0.52})`)
        grad.addColorStop(1, 'rgba(12, 12, 14, 0)')
      } else {
        grad.addColorStop(0, `rgba(20, 20, 19, ${spotAlpha})`)
        grad.addColorStop(0.55, `rgba(51, 65, 85, ${spotAlpha * 0.4})`)
        grad.addColorStop(1, 'rgba(247, 246, 243, 0)')
      }
      ctx.fillStyle = grad
      ctx.beginPath()
      ctx.arc(pointer.x, pointer.y, spotRadius, 0, Math.PI * 2)
      ctx.fill()
    }

    // Advance and draw echo ripple rings
    for (let i = ripples.length - 1; i >= 0; i--) {
      const rp = ripples[i]
      if (animate) {
        rp.radius += RIPPLE_SPEED
      }
      const progress = rp.radius / RIPPLE_MAX_RADIUS
      if (progress >= 1) {
        ripples.splice(i, 1)
        continue
      }
      const fade = (1 - progress) * (1 - progress) * rp.alpha

      if (dark) {
        const glowAlpha = (reading ? 0.04 : 0.08) * fade
        ctx.strokeStyle = `rgba(148, 163, 184, ${glowAlpha})`
        ctx.lineWidth = 2.8
        ctx.beginPath()
        ctx.arc(rp.x, rp.y, rp.radius, 0, Math.PI * 2)
        ctx.stroke()

        const ringAlpha = (reading ? 0.20 : 0.34) * fade
        ctx.strokeStyle = `rgba(244, 243, 239, ${ringAlpha})`
        ctx.lineWidth = 1.05
        ctx.beginPath()
        ctx.arc(rp.x, rp.y, rp.radius, 0, Math.PI * 2)
        ctx.stroke()
      } else {
        const ringAlpha = (reading ? 0.095 : 0.18) * fade
        ctx.strokeStyle = `rgba(20, 20, 19, ${ringAlpha})`
        ctx.lineWidth = 0.85
        ctx.beginPath()
        ctx.arc(rp.x, rp.y, rp.radius, 0, Math.PI * 2)
        ctx.stroke()
      }
    }

    // Draw interactive dot matrix batched into 8 discrete alpha buckets (zero per-dot rgba allocs)
    const dotRgb = dark ? '244, 243, 239' : '20, 20, 19'
    const baseOpacity = dark
      ? (reading ? 0.08 : 0.13)
      : (reading ? 0.055 : 0.085)
    const waveAlphaBoost = dark
      ? (reading ? 0.035 : 0.06)
      : (reading ? 0.02 : 0.04)
    const baseRadius = dark
      ? (reading ? 0.95 : 1.05)
      : (reading ? 0.9 : 1.0)
    const pointerRadius = reading ? 120 : 165
    const pointerRadiusSq = pointerRadius * pointerRadius
    const maxPush = reading ? 3.2 : 6.5
    const maxDotAlpha = dark ? 0.58 : 0.45

    const cols = Math.ceil(width / spacing) + 1
    const rows = Math.ceil(height / spacing) + 1
    const offsetX = (width - (cols - 1) * spacing) * 0.5
    const offsetY = (height - (rows - 1) * spacing) * 0.5

    for (let b = 0; b < BUCKETS; b++) {
      bucketCoords[b].length = 0
      bucketRadii[b].length = 0
    }
    const hasPointer = pointer.strength > 0.01
    const hasRipples = ripples.length > 0

    for (let row = 0; row < rows; row++) {
      const gy = offsetY + row * spacing
      for (let col = 0; col < cols; col++) {
        const gx = offsetX + col * spacing

        const wave = animate
          ? 0.5 + 0.5 * Math.sin(gx * 0.014 + gy * 0.011 - time * 1.15)
          : 0.45

        let px = gx
        let py = gy
        let radius = baseRadius + wave * (reading ? 0.16 : 0.32)
        let alpha = baseOpacity + wave * waveAlphaBoost

        if (hasPointer) {
          const dx = gx - pointer.x
          const dy = gy - pointer.y
          const distSq = dx * dx + dy * dy
          if (distSq < pointerRadiusSq && distSq > 0.001) {
            const dist = Math.sqrt(distSq)
            const t = 1 - dist / pointerRadius
            const ease = t * t * pointer.strength
            const push = ease * maxPush
            px += (dx / dist) * push
            py += (dy / dist) * push
            radius += ease * (dark ? (reading ? 0.6 : 1.15) : (reading ? 0.55 : 1.05))
            alpha += ease * (dark ? (reading ? 0.16 : 0.32) : (reading ? 0.10 : 0.20))
          }
        }

        if (hasRipples) {
          for (let r = 0; r < ripples.length; r++) {
            const rp = ripples[r]
            const rdx = gx - rp.x
            const rdy = gy - rp.y
            const rDist = Math.sqrt(rdx * rdx + rdy * rdy)
            const diff = Math.abs(rDist - rp.radius)
            if (diff < RIPPLE_BAND && rDist > 0.001) {
              const progress = rp.radius / RIPPLE_MAX_RADIUS
              const fade = (1 - progress) * rp.alpha
              const crest = Math.cos((diff / RIPPLE_BAND) * Math.PI * 0.5)
              const impulse = crest * crest * fade
              const push = impulse * (reading ? 2.4 : 4.8)
              px += (rdx / rDist) * push
              py += (rdy / rDist) * push
              radius += impulse * (dark ? (reading ? 0.65 : 1.25) : (reading ? 0.55 : 1.1))
              alpha += impulse * (dark ? (reading ? 0.18 : 0.35) : (reading ? 0.11 : 0.22))
            }
          }
        }

        const clamped = Math.min(alpha, maxDotAlpha)
        const b = Math.min(BUCKETS - 1, Math.floor((clamped / maxDotAlpha) * BUCKETS))
        bucketCoords[b].push(px, py)
        bucketRadii[b].push(radius)
      }
    }

    for (let b = 0; b < BUCKETS; b++) {
      const coords = bucketCoords[b]
      if (!coords.length) continue
      const radii = bucketRadii[b]
      const bAlpha = maxDotAlpha * ((b + 0.5) / BUCKETS)
      ctx.fillStyle = `rgba(${dotRgb}, ${bAlpha.toFixed(3)})`
      ctx.beginPath()
      for (let i = 0, j = 0; i < coords.length; i += 2, j++) {
        const px = coords[i]
        const py = coords[i + 1]
        const rad = radii[j]
        ctx.moveTo(px + rad, py)
        ctx.arc(px, py, rad, 0, Math.PI * 2)
      }
      ctx.fill()
    }
  }

  function scheduleIdleRipple() {
    if (ambientTimer || isReading() || reducedMotion) return
    ambientTimer = window.setTimeout(() => {
      ambientTimer = 0
      if (reducedMotion || document.hidden || isReading()) return
      if (isHomeHeroCovered()) {
        scheduleIdleRipple()
        return
      }
      const now = performance.now()
      if (now - lastInteractionAt >= AMBIENT_IDLE_MS) {
        const rx = width * (0.18 + Math.random() * 0.64)
        const ry = height * (0.18 + Math.random() * 0.58)
        spawnRipple(rx, ry, 0.75)
        lastAmbientAt = now
        startLoop()
      } else {
        scheduleIdleRipple()
      }
    }, AMBIENT_IDLE_MS)
  }

  function loop(now) {
    rafId = 0
    if (reducedMotion || document.hidden) {
      return
    }

    const active = pointer.strength > 0.006 || pointer.targetStrength > 0 || ripples.length > 0
    if (!active) {
      // Sleep rAF completely when idle (0% CPU/GPU usage) instead of redrawing 60fps.
      pointer.strength = 0
      drawFrame(now, false)
      scheduleIdleRipple()
      return
    }

    drawFrame(now, true)
    rafId = window.requestAnimationFrame(loop)
  }

  function startLoop() {
    if (reducedMotion) {
      if (rafId) {
        window.cancelAnimationFrame(rafId)
        rafId = 0
      }
      drawFrame(performance.now(), false)
      return
    }
    if (!document.hidden && !rafId) {
      rafId = window.requestAnimationFrame(loop)
    }
  }

  watch(isDarkActive, async () => {
    await nextTick()
    if (reducedMotion || !rafId) {
      drawFrame(performance.now(), !reducedMotion)
    }
  })

  handleResize = () => {
    resizeCanvas()
    if (reducedMotion) {
      drawFrame(performance.now(), false)
    }
  }

  function isHomeHeroCovered() {
    return (route.path === '/' || route.path === '/about' || route.path === '/profile') && window.scrollY < window.innerHeight * 0.86
  }

  handlePointerMove = (e) => {
    if (reducedMotion || e.pointerType === 'touch' || isHomeHeroCovered()) return
    if (pointer.targetStrength === 0) {
      pointer.x = e.clientX
      pointer.y = e.clientY
    }
    pointer.targetX = e.clientX
    pointer.targetY = e.clientY
    pointer.targetStrength = 1
    lastInteractionAt = performance.now()
    startLoop()
  }

  handlePointerLeave = () => {
    pointer.targetStrength = 0
    if (!rafId && pointer.strength > 0.006) {
      startLoop()
    }
  }

  handlePointerDown = (e) => {
    if (reducedMotion || isHomeHeroCovered()) return
    lastInteractionAt = performance.now()
    lastAmbientAt = lastInteractionAt
    spawnRipple(e.clientX, e.clientY, 1)
    startLoop()
  }

  handleVisibilityChange = () => {
    if (document.hidden) {
      if (rafId) {
        window.cancelAnimationFrame(rafId)
        rafId = 0
      }
    } else {
      startLoop()
    }
  }

  handleMotionChange = (e) => {
    reducedMotion = e.matches
    if (reducedMotion) {
      ripples.length = 0
      pointer.targetStrength = 0
      pointer.strength = 0
    }
    startLoop()
  }

  handleThemeSync = (e) => {
    domDark.value = typeof e?.detail?.dark === 'boolean'
      ? e.detail.dark
      : document.documentElement.classList.contains('dark')
    drawFrame(performance.now(), false)
  }

  resizeCanvas()
  window.addEventListener('echogarden:theme-sync', handleThemeSync)
  window.addEventListener('resize', handleResize, { passive: true })
  window.addEventListener('pointermove', handlePointerMove, { passive: true })
  document.addEventListener('mouseleave', handlePointerLeave)
  window.addEventListener('blur', handlePointerLeave)
  window.addEventListener('pointerdown', handlePointerDown, { passive: true })
  document.addEventListener('visibilitychange', handleVisibilityChange)
  if (typeof motionQuery.addEventListener === 'function') {
    motionQuery.addEventListener('change', handleMotionChange)
  }

  startLoop()
})

onBeforeUnmount(() => {
  if (ambientTimer) {
    window.clearTimeout(ambientTimer)
    ambientTimer = 0
  }
  if (rafId) {
    window.cancelAnimationFrame(rafId)
    rafId = 0
  }
  if (classObserver) {
    classObserver.disconnect()
    classObserver = null
  }
  if (typeof window !== 'undefined') {
    if (handleThemeSync) window.removeEventListener('echogarden:theme-sync', handleThemeSync)
    if (handleResize) window.removeEventListener('resize', handleResize)
    if (handlePointerMove) window.removeEventListener('pointermove', handlePointerMove)
    if (handlePointerLeave) window.removeEventListener('blur', handlePointerLeave)
    if (handlePointerDown) window.removeEventListener('pointerdown', handlePointerDown)
  }
  if (typeof document !== 'undefined') {
    if (handlePointerLeave) document.removeEventListener('mouseleave', handlePointerLeave)
    if (handleVisibilityChange) document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
  if (motionQuery && handleMotionChange && typeof motionQuery.removeEventListener === 'function') {
    motionQuery.removeEventListener('change', handleMotionChange)
  }
})
</script>

<style scoped>
.echo-ambient-bg__wash {
  position: absolute;
  border-radius: 9999px;
  will-change: transform;
}

.echo-ambient-bg__wash--a {
  top: -18%;
  left: 2%;
  width: min(68vw, 820px);
  height: min(56vh, 520px);
  background: radial-gradient(
    ellipse at center,
    rgba(224, 122, 95, 0.07) 0%,
    rgba(99, 102, 241, 0.036) 42%,
    transparent 70%
  );
  animation: echo-wash-drift-a 26s ease-in-out infinite alternate;
}

.echo-ambient-bg__wash--b {
  bottom: -18%;
  right: 0%;
  width: min(72vw, 860px);
  height: min(58vh, 560px);
  background: radial-gradient(
    ellipse at center,
    rgba(56, 189, 248, 0.062) 0%,
    rgba(51, 65, 85, 0.04) 44%,
    transparent 70%
  );
  animation: echo-wash-drift-b 30s ease-in-out infinite alternate;
}

.echo-ambient-bg--dark .echo-ambient-bg__wash--a {
  background: radial-gradient(
    ellipse at center,
    rgba(129, 140, 248, 0.15) 0%,
    rgba(56, 189, 248, 0.08) 48%,
    transparent 76%
  );
}

.echo-ambient-bg--dark .echo-ambient-bg__wash--b {
  background: radial-gradient(
    ellipse at center,
    rgba(224, 122, 95, 0.12) 0%,
    rgba(148, 163, 184, 0.07) 50%,
    transparent 76%
  );
}

/* Reading variant: whisper-quiet monochrome atmosphere */
.echo-ambient-bg--reading .echo-ambient-bg__wash--a {
  background: radial-gradient(
    ellipse at center,
    rgba(20, 20, 19, 0.04) 0%,
    transparent 72%
  );
}

.echo-ambient-bg--reading .echo-ambient-bg__wash--b {
  background: radial-gradient(
    ellipse at center,
    rgba(51, 65, 85, 0.035) 0%,
    transparent 72%
  );
}

.echo-ambient-bg--reading.echo-ambient-bg--dark .echo-ambient-bg__wash--a {
  background: radial-gradient(
    ellipse at center,
    rgba(148, 163, 184, 0.08) 0%,
    transparent 74%
  );
}

.echo-ambient-bg--reading.echo-ambient-bg--dark .echo-ambient-bg__wash--b {
  background: radial-gradient(
    ellipse at center,
    rgba(129, 140, 248, 0.06) 0%,
    transparent 74%
  );
}

@keyframes echo-wash-drift-a {
  0% {
    transform: translate3d(0, 0, 0) scale(1);
  }
  100% {
    transform: translate3d(6vw, 4vh, 0) scale(1.08);
  }
}

@keyframes echo-wash-drift-b {
  0% {
    transform: translate3d(0, 0, 0) scale(1);
  }
  100% {
    transform: translate3d(-6vw, -5vh, 0) scale(1.06);
  }
}

@media (prefers-reduced-motion: reduce) {
  .echo-ambient-bg__wash--a,
  .echo-ambient-bg__wash--b {
    animation: none;
  }
}
</style>
