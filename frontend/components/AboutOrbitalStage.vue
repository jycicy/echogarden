<template>
  <div
    ref="stageRef"
    class="about-orbital-stage absolute inset-0 overflow-hidden pointer-events-none select-none"
    :class="props.align === 'left' ? 'about-orbital-stage--left' : 'about-orbital-stage--right'"
  >
    <!-- Layer 1 (z-0): Subtle Volumetric Aura behind the Horological Gyroscope -->
    <div class="about-orbital-stage__aura absolute inset-0" aria-hidden="true"></div>

    <!-- Layer 2 (z-1): BACK 3D Canvas (Deep-space dust + core glow + z > 0 far hemisphere BEHIND avatar) -->
    <canvas ref="backCanvasRef" class="block w-full h-full absolute inset-0 z-[1]" aria-hidden="true"></canvas>

    <!-- Layer 3 (z-2): CENTER NUCLEUS SLOT (Avatar at z = 0, locked to exact optical center of the 6-axis Orbital) -->
    <div
      class="absolute -translate-x-1/2 -translate-y-1/2 z-[2] pointer-events-none"
      :class="props.align === 'left' ? 'left-1/2 top-[48%] lg:left-[26%] lg:top-[50%]' : 'left-1/2 top-[30%] lg:left-[69%] lg:top-[52%]'"
    >
      <slot name="nucleus" />
    </div>

    <!-- Layer 4 (z-3): FRONT 3D Canvas (z <= 0 near hemisphere IN FRONT OF avatar + click shockwaves) -->
    <canvas ref="frontCanvasRef" class="block w-full h-full absolute inset-0 z-[3] pointer-events-none" aria-hidden="true"></canvas>

    <!-- Layer 5 (z-4): Soft Editorial Readability Cushion (leaves orbital sculpture unobstructed) -->
    <div class="about-orbital-stage__cushion absolute inset-0 z-[4] pointer-events-none" aria-hidden="true"></div>
  </div>
</template>

<script setup>
const props = defineProps({
  align: {
    type: String,
    default: 'right'
  },
  rippleOnly: {
    type: Boolean,
    default: false
  }
})

const stageRef = ref(null)
const backCanvasRef = ref(null)
const frontCanvasRef = ref(null)
const colorMode = useColorMode()
const { prefersReducedMotion } = useReducedMotion()

let backCtx = null
let frontCtx = null
let ctx = null
let width = 0
let height = 0
let dpr = 1
let rafId = 0
let isVisible = true
let isDark = false
let resizeObserver = null
let visibilityObserver = null
let themeObserver = null
let startTime = 0
let lastFrameTime = 0
let cachedRect = null
let cachedRectTs = 0

function getStageRect() {
  const stage = stageRef.value
  if (!stage) return null
  const now = performance.now()
  if (!cachedRect || now - cachedRectTs > 250) {
    cachedRect = stage.getBoundingClientRect()
    cachedRectTs = now
  }
  return cachedRect
}

const pointer = {
  x: 0,
  y: 0,
  tx: 0,
  ty: 0,
  nx: 0,
  ny: 0,
  tnx: 0,
  tny: 0,
  strength: 0,
  tStrength: 0
}

const waves = []
const MAX_WAVES = 4

/* ========================================================================
   PRE-ALLOCATED 6-AXIS ORBITAL HOROLOGICAL GYROSCOPE — ZERO GC
   Dual-Canvas True 3D Front/Back Occlusion around Center Avatar
   ======================================================================== */
const ORBIT_RINGS = [
  { rx: 0.47, tiltX: 1.18, tiltY: -0.18, tiltZ: 0.08, speed: -0.085, ticks: 120, weight: 0.72, nodes: 2, trail: 0.26, accent: 0 },
  { rx: 0.39, tiltX: 0.96, tiltY: 0.24, tiltZ: 0.14, speed: 0.19, ticks: 72, weight: 1.32, nodes: 3, trail: 0.46, accent: 1 },
  { rx: 0.325, tiltX: 0.54, tiltY: -0.66, tiltZ: 0.38, speed: -0.26, ticks: 60, weight: 1.12, nodes: 2, trail: 0.50, accent: 2 },
  { rx: 0.265, tiltX: 1.26, tiltY: 0.52, tiltZ: -0.28, speed: 0.34, ticks: 48, weight: 0.98, nodes: 2, trail: 0.46, accent: 3 },
  { rx: 0.205, tiltX: 0.78, tiltY: 0.88, tiltZ: 0.52, speed: -0.44, ticks: 36, weight: 0.90, nodes: 2, trail: 0.38, accent: 1 },
  { rx: 0.16, tiltX: 1.42, tiltY: -0.42, tiltZ: -0.48, speed: 0.58, ticks: 0, weight: 0.82, nodes: 1, trail: 0.54, accent: 2 }
]

const RING_STEPS = 96
const COS_T = new Float64Array(RING_STEPS + 1)
const SIN_T = new Float64Array(RING_STEPS + 1)
for (let s = 0; s <= RING_STEPS; s++) {
  const a = (s / RING_STEPS) * Math.PI * 2
  COS_T[s] = Math.cos(a)
  SIN_T[s] = Math.sin(a)
}
const ringMats = new Float64Array(ORBIT_RINGS.length * 9)
const ringRadius = new Float64Array(ORBIT_RINGS.length)
const M = new Float64Array(9)

const DEPTH_BUCKETS = 8
const segBuckets = Array.from({ length: DEPTH_BUCKETS }, () => [])

const ALPHA_BUCKETS = 8
const dotBuckets = Array.from({ length: ALPHA_BUCKETS }, () => [])

function hash01(n) {
  const s = Math.sin(n * 12.9898 + 78.233) * 43758.5453
  return s - Math.floor(s)
}
const STAR_COUNT = 110
const stars = Array.from({ length: STAR_COUNT }, (_, i) => ({
  x: hash01(i * 3.1 + 11),
  y: hash01(i * 7.7 + 13),
  z: 0.2 + hash01(i * 5.3 + 17) * 0.8,
  phase: hash01(i * 2.9 + 19) * Math.PI * 2,
  twinkle: 0.6 + hash01(i * 4.1 + 23) * 1.4
}))

const G = { cx: 0, cy: 0, fov: 0, rgb: '', t: 0, pulse: 0 }

// Pre-baked radial rim glow sprite behind the avatar nucleus
let coreSprite = null
const CORE_SPRITE_SIZE = 256

function bakeCoreSprite() {
  if (!import.meta.client) return
  if (!coreSprite) {
    coreSprite = document.createElement('canvas')
    coreSprite.width = CORE_SPRITE_SIZE
    coreSprite.height = CORE_SPRITE_SIZE
  }
  const gctx = coreSprite.getContext('2d')
  if (!gctx) return
  const half = CORE_SPRITE_SIZE * 0.5
  gctx.clearRect(0, 0, CORE_SPRITE_SIZE, CORE_SPRITE_SIZE)
  const grad = gctx.createRadialGradient(half, half, half * 0.36, half, half, half)
  if (isDark) {
    grad.addColorStop(0, 'rgba(242, 240, 235, 0.16)')
    grad.addColorStop(0.55, 'rgba(139, 147, 248, 0.06)')
    grad.addColorStop(1, 'rgba(12, 12, 14, 0)')
  } else {
    grad.addColorStop(0, 'rgba(20, 20, 19, 0.095)')
    grad.addColorStop(0.55, 'rgba(217, 119, 87, 0.038)')
    grad.addColorStop(1, 'rgba(247, 246, 243, 0)')
  }
  gctx.fillStyle = grad
  gctx.fillRect(0, 0, CORE_SPRITE_SIZE, CORE_SPRITE_SIZE)
}

function syncTheme() {
  if (!import.meta.client) return
  const nextDark = colorMode.value === 'dark' || document.documentElement.classList.contains('dark')
  if (nextDark !== isDark || !coreSprite) {
    isDark = nextDark
    bakeCoreSprite()
  }
}

function clamp01(v) {
  return v < 0 ? 0 : v > 1 ? 1 : v
}

function accentRgbFor(code) {
  if (code === 1) return isDark ? '240, 154, 128' : '217, 119, 87'
  if (code === 2) return isDark ? '139, 147, 248' : '99, 102, 241'
  if (code === 3) return isDark ? '86, 204, 242' : '56, 189, 248'
  return isDark ? '242, 240, 235' : '20, 20, 19'
}

function setRot(ax, ay, az) {
  const cX = Math.cos(ax), sX = Math.sin(ax)
  const cY = Math.cos(ay), sY = Math.sin(ay)
  const cZ = Math.cos(az), sZ = Math.sin(az)
  M[0] = cY * cZ
  M[1] = sX * sY * cZ - cX * sZ
  M[2] = cX * sY * cZ + sX * sZ
  M[3] = cY * sZ
  M[4] = sX * sY * sZ + cX * cZ
  M[5] = cX * sY * sZ - sX * cZ
  M[6] = -sY
  M[7] = sX * cY
  M[8] = cX * cY
}

function pushDot(alpha, maxA, x, y, r) {
  if (alpha <= 0.004) return
  let b = (alpha / maxA * ALPHA_BUCKETS) | 0
  if (b >= ALPHA_BUCKETS) b = ALPHA_BUCKETS - 1
  dotBuckets[b].push(x, y, r)
}

function flushDots(rgb, maxA) {
  for (let b = 0; b < ALPHA_BUCKETS; b++) {
    const arr = dotBuckets[b]
    if (!arr.length) continue
    ctx.fillStyle = `rgba(${rgb}, ${((b + 0.5) / ALPHA_BUCKETS * maxA).toFixed(3)})`
    for (let i = 0; i < arr.length; i += 3) {
      const r = arr[i + 2]
      const d = r * 2
      ctx.fillRect(arr[i] - r, arr[i + 1] - r, d, d)
    }
    arr.length = 0
  }
}

const WAVE_DURATION = 1.2
const WAVE_MAX_RADIUS = 220

function waveRadiusAt(age) {
  const p = clamp01(age / WAVE_DURATION)
  return WAVE_MAX_RADIUS * (1 - Math.pow(1 - p, 2.2))
}

function getWaveImpulse(px, py, now) {
  let boost = 0
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    if (age <= 0 || age >= WAVE_DURATION) continue
    const radius = waveRadiusAt(age)
    const dx = px - w.x
    const dy = py - w.y
    const band = Math.abs(Math.sqrt(dx * dx + dy * dy) - radius)
    if (band < 52) {
      const fade = Math.max(0, 1 - age / WAVE_DURATION)
      const crest = Math.cos((band / 52) * Math.PI * 0.5)
      boost += crest * crest * fade * fade
    }
  }
  return boost
}

function pruneWaves(now) {
  for (let i = waves.length - 1; i >= 0; i--) {
    if ((now - waves[i].born) > 1300) waves.splice(i, 1)
  }
}

function drawStarfield(t) {
  ctx = backCtx
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  const maxA = isDark ? 0.68 : 0.38
  const step = width < 640 ? 2 : 1
  const px = pointer.nx * 20
  const py = pointer.ny * 12
  for (let i = 0; i < STAR_COUNT; i += step) {
    const s = stars[i]
    let y = (s.y - t * 0.0055 * s.z) % 1
    if (y < 0) y += 1
    const x = s.x * width - px * s.z
    const yy = y * height - py * s.z
    const tw = 0.5 + 0.5 * Math.sin(t * s.twinkle + s.phase)
    pushDot(maxA * s.z * (0.35 + 0.65 * tw), maxA, x, yy, 0.45 + s.z * 0.78)
  }
  flushDots(rgb, maxA)
}

function orbitalPass(front) {
  ctx = front ? frontCtx : backCtx
  const { cx, cy, fov, rgb, t, pulse } = G

  for (let r = 0; r < ORBIT_RINGS.length; r++) {
    const ring = ORBIT_RINGS[r]
    const o = r * 9
    const m0 = ringMats[o], m1 = ringMats[o + 1]
    const m3 = ringMats[o + 3], m4 = ringMats[o + 4]
    const m6 = ringMats[o + 6], m7 = ringMats[o + 7]
    const radius = ringRadius[r]

    for (let s = 0; s < RING_STEPS; s++) {
      const x0 = COS_T[s] * radius
      const y0 = SIN_T[s] * radius
      const x1 = COS_T[s + 1] * radius
      const y1 = SIN_T[s + 1] * radius
      const Z0 = m6 * x0 + m7 * y0
      const Z1 = m6 * x1 + m7 * y1
      const Zmid = (Z0 + Z1) * 0.5
      if ((Zmid <= 0) !== front) continue
      const s0 = fov / (fov + Z0)
      const s1 = fov / (fov + Z1)
      const dn = clamp01(0.5 - Zmid / (radius * 2.0))
      let b = (dn * DEPTH_BUCKETS) | 0
      if (b >= DEPTH_BUCKETS) b = DEPTH_BUCKETS - 1
      segBuckets[b].push(
        cx + (m0 * x0 + m1 * y0) * s0, cy + (m3 * x0 + m4 * y0) * s0,
        cx + (m0 * x1 + m1 * y1) * s1, cy + (m3 * x1 + m4 * y1) * s1
      )
    }
    for (let b = 0; b < DEPTH_BUCKETS; b++) {
      const arr = segBuckets[b]
      if (!arr.length) continue
      const dn = (b + 0.5) / DEPTH_BUCKETS
      const a = front
        ? (isDark ? 0.24 + dn * 0.50 : 0.20 + dn * 0.46)
        : (isDark ? 0.06 + dn * 0.16 : 0.05 + dn * 0.14)
      ctx.strokeStyle = `rgba(${rgb}, ${a.toFixed(3)})`
      ctx.lineWidth = ring.weight * (front ? (0.76 + dn * 0.88) : (0.50 + dn * 0.34))
      ctx.beginPath()
      for (let i = 0; i < arr.length; i += 4) {
        ctx.moveTo(arr[i], arr[i + 1])
        ctx.lineTo(arr[i + 2], arr[i + 3])
      }
      ctx.stroke()
      arr.length = 0
    }

    if (r === 0 && front) {
      const innerR = radius - 10
      ctx.strokeStyle = `rgba(${rgb}, ${(isDark ? 0.16 : 0.13).toFixed(3)})`
      ctx.lineWidth = 0.55
      ctx.beginPath()
      let started = false
      for (let s = 0; s <= RING_STEPS; s++) {
        const x0 = COS_T[s] * innerR
        const y0 = SIN_T[s] * innerR
        const Z0 = m6 * x0 + m7 * y0
        if (Z0 > 0) {
          started = false
          continue
        }
        const sc = fov / (fov + Z0)
        const px = cx + (m0 * x0 + m1 * y0) * sc
        const py = cy + (m3 * x0 + m4 * y0) * sc
        if (!started) {
          ctx.moveTo(px, py)
          started = true
        } else {
          ctx.lineTo(px, py)
        }
      }
      ctx.stroke()
    }

    if (front && ring.ticks > 0 && r <= 2) {
      ctx.strokeStyle = `rgba(${rgb}, ${(isDark ? 0.36 : 0.30).toFixed(3)})`
      ctx.lineWidth = r === 1 ? 1.0 : 0.75
      ctx.beginPath()
      for (let k = 0; k < ring.ticks; k++) {
        const ang = (k / ring.ticks) * Math.PI * 2
        const c = Math.cos(ang)
        const sn = Math.sin(ang)
        const len = k % 6 === 0 ? 7.0 : 3.0
        const xi = c * (radius - len)
        const yi = sn * (radius - len)
        const Zi = m6 * xi + m7 * yi
        if (Zi > 0) continue
        const xo = c * radius
        const yo = sn * radius
        const Zo = m6 * xo + m7 * yo
        const si = fov / (fov + Zi)
        const so = fov / (fov + Zo)
        ctx.moveTo(cx + (m0 * xi + m1 * yi) * si, cy + (m3 * xi + m4 * yi) * si)
        ctx.lineTo(cx + (m0 * xo + m1 * yo) * so, cy + (m3 * xo + m4 * yo) * so)
      }
      ctx.stroke()
    }

    const dir = r % 2 === 0 ? 1 : -1
    const nodeSpeed = (0.50 + r * 0.11) * dir
    for (let n = 0; n < ring.nodes; n++) {
      const headAng = t * nodeSpeed + (n / ring.nodes) * Math.PI * 2 + pulse * 0.25 * dir
      const isPrimary = n === 0
      const nodeRgb = isPrimary ? accentRgbFor(ring.accent) : rgb
      const trailLen = ring.trail * (isPrimary ? 1 : 0.62)
      const trailSegs = 10
      const stepAng = (dir * trailLen) / trailSegs
      const cosStep = Math.cos(stepAng)
      const sinStep = Math.sin(stepAng)

      let curCos = Math.cos(headAng)
      let curSin = Math.sin(headAng)
      let x0 = curCos * radius
      let y0 = curSin * radius
      let Z0 = m6 * x0 + m7 * y0
      let s0 = fov / (fov + Z0)
      let px0 = cx + (m0 * x0 + m1 * y0) * s0
      let py0 = cy + (m3 * x0 + m4 * y0) * s0

      const headIsFront = Z0 <= 0
      const headX = px0
      const headY = py0
      const headZ = Z0
      const headScale = s0

      for (let ts = 0; ts < trailSegs; ts++) {
        const f0 = ts / trailSegs
        const nextCos = curCos * cosStep + curSin * sinStep
        const nextSin = curSin * cosStep - curCos * sinStep
        curCos = nextCos
        curSin = nextSin
        const x1 = curCos * radius
        const y1 = curSin * radius
        const Z1 = m6 * x1 + m7 * y1
        const s1 = fov / (fov + Z1)
        const px1 = cx + (m0 * x1 + m1 * y1) * s1
        const py1 = cy + (m3 * x1 + m4 * y1) * s1

        const segMidZ = (Z0 + Z1) * 0.5
        if ((segMidZ <= 0) === front) {
          const depth = Math.max(0.18, clamp01(0.56 - segMidZ / (radius * 2.0)))
          const taper = (1 - f0) * (1 - f0)
          const coreA = taper * depth * (isPrimary ? 0.94 : 0.56)
          if (front && isPrimary && ts < 5) {
            ctx.strokeStyle = `rgba(${nodeRgb}, ${(coreA * 0.24).toFixed(3)})`
            ctx.lineWidth = 5.8 * (1 - f0 * 0.65) * s0
            ctx.beginPath()
            ctx.moveTo(px0, py0)
            ctx.lineTo(px1, py1)
            ctx.stroke()
          }
          ctx.strokeStyle = `rgba(${nodeRgb}, ${coreA.toFixed(3)})`
          ctx.lineWidth = (isPrimary ? 2.65 : 1.6) * (1 - f0 * 0.72) * s0
          ctx.beginPath()
          ctx.moveTo(px0, py0)
          ctx.lineTo(px1, py1)
          ctx.stroke()
        }

        Z0 = Z1
        s0 = s1
        px0 = px1
        py0 = py1
      }

      if (headIsFront === front) {
        const depth = Math.max(0.22, clamp01(0.58 - headZ / (radius * 2.0)))
        const nodeR = (isPrimary ? 2.75 : 1.95) * (0.65 + depth * 0.72) * headScale

        ctx.fillStyle = `rgba(${nodeRgb}, ${(0.32 * depth).toFixed(3)})`
        ctx.beginPath()
        ctx.arc(headX, headY, nodeR * 4.0, 0, Math.PI * 2)
        ctx.fill()

        ctx.fillStyle = `rgba(${nodeRgb}, ${(0.98 * depth).toFixed(3)})`
        ctx.beginPath()
        ctx.arc(headX, headY, nodeR, 0, Math.PI * 2)
        ctx.fill()

        if (front && isPrimary) {
          ctx.fillStyle = `rgba(255, 255, 255, ${(0.92 * depth).toFixed(3)})`
          ctx.beginPath()
          ctx.arc(headX, headY, nodeR * 0.46, 0, Math.PI * 2)
          ctx.fill()

          if (depth > 0.55) {
            const flare = nodeR * (2.5 + depth * 1.35)
            ctx.strokeStyle = `rgba(${isDark ? '255, 255, 255' : nodeRgb}, ${(0.52 * depth).toFixed(3)})`
            ctx.lineWidth = 0.85
            ctx.beginPath()
            ctx.moveTo(headX - flare, headY)
            ctx.lineTo(headX + flare, headY)
            ctx.moveTo(headX, headY - flare)
            ctx.lineTo(headX, headY + flare)
            ctx.stroke()
          }
        }
      }
    }
  }
}

function drawOrbital(t, now) {
  const isWide = width >= 1024
  const isLeft = props.align === 'left'
  const cx = isWide ? width * (isLeft ? 0.26 : 0.69) : width * 0.50
  const cy = isWide ? height * (isLeft ? 0.50 : 0.52) : height * (isLeft ? 0.48 : 0.30)
  const scaleRef = isWide
    ? Math.min(width * (isLeft ? 0.48 : 0.52), height * (isLeft ? 0.86 : 0.92))
    : Math.min(width * 0.84, height * (isLeft ? 0.84 : 0.58))
  const fov = scaleRef * 1.18
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  const pulse = (!props.rippleOnly && waves.length > 0) ? getWaveImpulse(cx, cy, now) : 0
  const expand = 1 + pulse * 0.065
  const tiltX = pointer.ny * 0.40
  const tiltY = pointer.nx * 0.44

  for (let r = 0; r < ORBIT_RINGS.length; r++) {
    const ring = ORBIT_RINGS[r]
    setRot(
      ring.tiltX + Math.sin(t * 0.26 + r * 1.1) * 0.14 + tiltX,
      ring.tiltY + t * ring.speed * 0.42 + tiltY,
      ring.tiltZ + t * ring.speed * 0.18
    )
    ringMats.set(M, r * 9)
    ringRadius[r] = scaleRef * ring.rx * expand
  }

  // Hairline cross-axis reticle on BACK canvas
  ctx = backCtx
  const spanX = scaleRef * 0.51
  const spanY = scaleRef * 0.42
  ctx.strokeStyle = `rgba(${rgb}, ${(isDark ? 0.095 : 0.085).toFixed(3)})`
  ctx.lineWidth = 0.75
  ctx.beginPath()
  ctx.moveTo(cx - spanX, cy)
  ctx.lineTo(cx + spanX, cy)
  ctx.moveTo(cx, cy - spanY)
  ctx.lineTo(cx, cy + spanY)
  ctx.stroke()

  ctx.strokeStyle = `rgba(${rgb}, ${(isDark ? 0.26 : 0.22).toFixed(3)})`
  ctx.lineWidth = 1.0
  ctx.beginPath()
  for (let d = -1; d <= 1; d += 2) {
    ctx.moveTo(cx + d * spanX, cy - 4)
    ctx.lineTo(cx + d * spanX, cy + 4)
    ctx.moveTo(cx - 4, cy + d * spanY)
    ctx.lineTo(cx + 4, cy + d * spanY)
  }
  ctx.stroke()

  // Center breathing rim glow BEHIND avatar nucleus
  if (coreSprite) {
    const breath = 0.5 + 0.5 * Math.sin(t * 1.15)
    const rimR = (isWide ? 104 : 84) * (1 + breath * 0.06 + pulse * 0.16)
    backCtx.drawImage(coreSprite, cx - rimR, cy - rimR, rimR * 2, rimR * 2)
  }

  G.cx = cx
  G.cy = cy
  G.fov = fov
  G.rgb = rgb
  G.t = t
  G.pulse = pulse

  orbitalPass(false)
  orbitalPass(true)
}

function drawClickWaves(now) {
  if (!waves.length) return
  ctx = frontCtx
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    if (age <= 0) continue
    const progress = age / WAVE_DURATION
    if (progress >= 1) continue
    const fade = (1 - progress) * (1 - progress)
    const r = waveRadiusAt(age)
    if (r <= 0.5) continue

    ctx.strokeStyle = `rgba(${rgb}, ${(fade * (isDark ? 0.44 : 0.34)).toFixed(3)})`
    ctx.lineWidth = 1.15
    ctx.beginPath()
    ctx.arc(w.x, w.y, r, 0, Math.PI * 2)
    ctx.stroke()

    if (r > 16) {
      ctx.strokeStyle = `rgba(${rgb}, ${(fade * (isDark ? 0.17 : 0.12)).toFixed(3)})`
      ctx.lineWidth = 0.65
      ctx.beginPath()
      ctx.arc(w.x, w.y, r - 12, 0, Math.PI * 2)
      ctx.stroke()
    }
  }
}

function drawFrame(now) {
  if (!backCtx || !frontCtx || !width || !height) return
  if (!startTime) startTime = now
  const reduced = prefersReducedMotion.value
  const dt = reduced
    ? 0
    : (lastFrameTime ? Math.min(0.045, Math.max(0.001, (now - lastFrameTime) * 0.001)) : 0.016)
  lastFrameTime = now
  const t = reduced ? 1.8 : (now - startTime) * 0.001

  const hasPointer = pointer.tStrength > 0
  const targetNx = hasPointer ? pointer.tnx : Math.sin(t * 0.12) * 0.28
  const targetNy = hasPointer ? pointer.tny : Math.cos(t * 0.09) * 0.18
  const posEase = dt > 0 ? 1 - Math.exp(-9.5 * dt) : 1
  const camEase = dt > 0 ? 1 - Math.exp((hasPointer ? -5.8 : -2.2) * dt) : 1
  const strEase = dt > 0 ? 1 - Math.exp(-6.5 * dt) : 1
  pointer.x += (pointer.tx - pointer.x) * posEase
  pointer.y += (pointer.ty - pointer.y) * posEase
  pointer.nx += (targetNx - pointer.nx) * camEase
  pointer.ny += (targetNy - pointer.ny) * camEase
  pointer.strength += (pointer.tStrength - pointer.strength) * strEase

  pruneWaves(now)
  const bCanvas = backCanvasRef.value
  const fCanvas = frontCanvasRef.value
  backCtx.setTransform(1, 0, 0, 1, 0, 0)
  frontCtx.setTransform(1, 0, 0, 1, 0, 0)
  backCtx.clearRect(0, 0, bCanvas.width, bCanvas.height)
  frontCtx.clearRect(0, 0, fCanvas.width, fCanvas.height)
  backCtx.setTransform(dpr, 0, 0, dpr, 0, 0)
  frontCtx.setTransform(dpr, 0, 0, dpr, 0, 0)

  drawStarfield(t)
  drawOrbital(t, now)
  drawClickWaves(now)
}

function tick(now) {
  rafId = 0
  if (!isVisible || document.hidden || prefersReducedMotion.value) {
    return
  }
  drawFrame(now)
  rafId = window.requestAnimationFrame(tick)
}

function ensureRaf() {
  if (!import.meta.client) return
  if (prefersReducedMotion.value) {
    drawFrame(performance.now())
    return
  }
  if (!rafId && isVisible && !document.hidden) {
    lastFrameTime = performance.now()
    rafId = window.requestAnimationFrame(tick)
  }
}

function stopRaf() {
  if (rafId) {
    window.cancelAnimationFrame(rafId)
    rafId = 0
  }
}

function resizeCanvas() {
  const stage = stageRef.value
  const bCanvas = backCanvasRef.value
  const fCanvas = frontCanvasRef.value
  if (!stage || !bCanvas || !fCanvas || !backCtx || !frontCtx) return
  const rect = stage.getBoundingClientRect()
  cachedRect = rect
  cachedRectTs = performance.now()
  const nextW = Math.max(1, Math.round(rect.width))
  const nextH = Math.max(1, Math.round(rect.height))
  if (nextW === width && nextH === height) return
  width = nextW
  height = nextH
  dpr = Math.min(window.devicePixelRatio || 1, 1.5)
  const pw = Math.floor(width * dpr)
  const ph = Math.floor(height * dpr)
  bCanvas.width = pw
  bCanvas.height = ph
  fCanvas.width = pw
  fCanvas.height = ph
  backCtx.setTransform(dpr, 0, 0, dpr, 0, 0)
  frontCtx.setTransform(dpr, 0, 0, dpr, 0, 0)
  drawFrame(performance.now())
}

function triggerPulse(clientX, clientY) {
  const rect = getStageRect()
  if (!rect || prefersReducedMotion.value) return
  if (waves.length >= MAX_WAVES) waves.shift()
  const isLeft = props.align === 'left'
  const x = typeof clientX === 'number'
    ? clientX - rect.left
    : (rect.width >= 1024 ? rect.width * (isLeft ? 0.26 : 0.69) : rect.width * 0.50)
  const y = typeof clientY === 'number'
    ? clientY - rect.top
    : (rect.width >= 1024 ? rect.height * (isLeft ? 0.50 : 0.52) : rect.height * (isLeft ? 0.48 : 0.30))
  waves.push({ x, y, born: performance.now() })
  ensureRaf()
}

function updatePointer(clientX, clientY) {
  const rect = getStageRect()
  if (!rect) return
  const x = clientX - rect.left
  const y = clientY - rect.top
  if (pointer.tStrength === 0) {
    pointer.x = x
    pointer.y = y
  }
  pointer.tx = x
  pointer.ty = y
  pointer.tnx = (x / Math.max(1, rect.width) - 0.5) * 2
  pointer.tny = (y / Math.max(1, rect.height) - 0.5) * 2
  pointer.tStrength = 1
}

function clearPointer() {
  pointer.tStrength = 0
}

function handleThemeSync(e) {
  const nextDark = typeof e?.detail?.dark === 'boolean'
    ? e.detail.dark
    : (colorMode.value === 'dark' || document.documentElement.classList.contains('dark'))
  if (nextDark !== isDark || !coreSprite) {
    isDark = nextDark
    bakeCoreSprite()
  }
  drawFrame(performance.now())
}

function handleVisibilityChange() {
  if (document.hidden) stopRaf()
  else ensureRaf()
}

watch(() => colorMode.value, () => {
  syncTheme()
  drawFrame(performance.now())
})

defineExpose({
  triggerPulse,
  updatePointer,
  clearPointer
})

onMounted(() => {
  if (!import.meta.client) return
  const bCanvas = backCanvasRef.value
  const fCanvas = frontCanvasRef.value
  if (!bCanvas || !fCanvas) return
  backCtx = bCanvas.getContext('2d', { alpha: true })
  frontCtx = fCanvas.getContext('2d', { alpha: true })
  if (!backCtx || !frontCtx) return

  syncTheme()
  resizeCanvas()

  if (typeof ResizeObserver !== 'undefined' && stageRef.value) {
    resizeObserver = new ResizeObserver(() => resizeCanvas())
    resizeObserver.observe(stageRef.value)
  }

  if (typeof IntersectionObserver !== 'undefined' && stageRef.value) {
    visibilityObserver = new IntersectionObserver(
      (entries) => {
        isVisible = Boolean(entries[0]?.isIntersecting)
        if (isVisible) ensureRaf()
        else stopRaf()
      },
      { threshold: 0.02 }
    )
    visibilityObserver.observe(stageRef.value)
  }

  if (typeof MutationObserver !== 'undefined') {
    themeObserver = new MutationObserver(() => {
      syncTheme()
      drawFrame(performance.now())
    })
    themeObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] })
  }

  window.addEventListener('echogarden:theme-sync', handleThemeSync)
  document.addEventListener('visibilitychange', handleVisibilityChange)
  ensureRaf()
})

onBeforeUnmount(() => {
  stopRaf()
  if (resizeObserver) resizeObserver.disconnect()
  if (visibilityObserver) visibilityObserver.disconnect()
  if (themeObserver) themeObserver.disconnect()
  if (import.meta.client) {
    window.removeEventListener('echogarden:theme-sync', handleThemeSync)
    document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
})
</script>

<style>
.about-orbital-stage--right .about-orbital-stage__aura {
  background:
    radial-gradient(ellipse 42% 58% at 69% 52%, rgba(217, 119, 87, 0.05) 0%, rgba(99, 102, 241, 0.038) 48%, transparent 78%);
}

.dark .about-orbital-stage--right .about-orbital-stage__aura {
  background:
    radial-gradient(ellipse 42% 58% at 69% 52%, rgba(139, 147, 248, 0.09) 0%, rgba(240, 154, 128, 0.048) 48%, transparent 78%);
}

.about-orbital-stage--right .about-orbital-stage__cushion {
  background:
    linear-gradient(to right, rgba(247, 246, 243, 0.78) 0%, rgba(247, 246, 243, 0.36) 36%, transparent 56%),
    linear-gradient(to top, rgba(247, 246, 243, 0.70) 0%, transparent 24%);
}

.dark .about-orbital-stage--right .about-orbital-stage__cushion {
  background:
    linear-gradient(to right, rgba(12, 12, 14, 0.80) 0%, rgba(12, 12, 14, 0.38) 36%, transparent 56%),
    linear-gradient(to top, rgba(12, 12, 14, 0.74) 0%, transparent 24%);
}

/* Left-aligned Orbital Stage (Personal Homepage /profile "我") */
.about-orbital-stage--left .about-orbital-stage__aura {
  background:
    radial-gradient(ellipse 44% 58% at 26% 50%, rgba(217, 119, 87, 0.055) 0%, rgba(99, 102, 241, 0.042) 48%, transparent 78%);
}

.dark .about-orbital-stage--left .about-orbital-stage__aura {
  background:
    radial-gradient(ellipse 44% 58% at 26% 50%, rgba(139, 147, 248, 0.095) 0%, rgba(240, 154, 128, 0.05) 48%, transparent 78%);
}

.about-orbital-stage--left .about-orbital-stage__cushion {
  background:
    linear-gradient(to left, rgba(247, 246, 243, 0.82) 0%, rgba(247, 246, 243, 0.42) 42%, transparent 62%),
    linear-gradient(to top, rgba(247, 246, 243, 0.68) 0%, transparent 22%);
}

.dark .about-orbital-stage--left .about-orbital-stage__cushion {
  background:
    linear-gradient(to left, rgba(12, 12, 14, 0.84) 0%, rgba(12, 12, 14, 0.44) 42%, transparent 62%),
    linear-gradient(to top, rgba(12, 12, 14, 0.72) 0%, transparent 22%);
}

@media (max-width: 1023px) {
  .about-orbital-stage--right .about-orbital-stage__aura {
    background:
      radial-gradient(ellipse 66% 42% at 50% 30%, rgba(217, 119, 87, 0.045) 0%, rgba(99, 102, 241, 0.032) 52%, transparent 78%);
  }
  .dark .about-orbital-stage--right .about-orbital-stage__aura {
    background:
      radial-gradient(ellipse 66% 42% at 50% 30%, rgba(139, 147, 248, 0.085) 0%, rgba(240, 154, 128, 0.045) 52%, transparent 78%);
  }
  .about-orbital-stage--left .about-orbital-stage__aura {
    background:
      radial-gradient(ellipse 72% 58% at 50% 48%, rgba(217, 119, 87, 0.05) 0%, rgba(99, 102, 241, 0.036) 52%, transparent 78%);
  }
  .dark .about-orbital-stage--left .about-orbital-stage__aura {
    background:
      radial-gradient(ellipse 72% 58% at 50% 48%, rgba(139, 147, 248, 0.09) 0%, rgba(240, 154, 128, 0.048) 52%, transparent 78%);
  }
  .about-orbital-stage__cushion {
    background:
      linear-gradient(to top, rgba(247, 246, 243, 0.88) 0%, rgba(247, 246, 243, 0.34) 28%, transparent 54%);
  }
  .dark .about-orbital-stage__cushion {
    background:
      linear-gradient(to top, rgba(12, 12, 14, 0.88) 0%, rgba(12, 12, 14, 0.38) 28%, transparent 54%);
  }
}
</style>
