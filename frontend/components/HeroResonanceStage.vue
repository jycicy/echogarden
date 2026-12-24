<template>
  <div ref="stageRef" class="hero-resonance-stage absolute inset-0 overflow-hidden pointer-events-none select-none" aria-hidden="true">
    <!-- Layer 1: Whisper-Quiet Volumetric Spatial Aura -->
    <div class="hero-resonance-stage__aura absolute inset-0"></div>
    <!-- Layer 2: HiDPI 3D Interactive Sculpture Canvas -->
    <canvas ref="canvasRef" class="block w-full h-full relative z-[1]"></canvas>
    <!-- Layer 3: Optical Depth Vignette (preserves razor-sharp center typography contrast) -->
    <div class="hero-resonance-stage__vignette absolute inset-0 z-[2]"></div>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: Number,
    default: 0
  },
  paused: {
    type: Boolean,
    default: false
  },
  // Direct DOM callback (bypasses Vue reactivity for 0 re-renders/sec on parent)
  onProgress: {
    type: Function,
    default: null
  }
})

const emit = defineEmits(['update:modelValue'])

const stageRef = ref(null)
const canvasRef = ref(null)
const colorMode = useColorMode()
const { prefersReducedMotion } = useReducedMotion()

const MODE_COUNT = 2
const AUTO_CYCLE_MS = 14000
const TRANSITION_MS = 1300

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

let activeMode = ((props.modelValue % MODE_COUNT) + MODE_COUNT) % MODE_COUNT
let prevMode = activeMode
let transitionStart = 0
let inTransition = false
let startTime = 0
let cycleElapsed = 0
let lastTickTime = 0
let lastProgressEmit = 0
let scrollProgressVal = 0
let zoom = 1

// Weighted gyroscopic pointer state (pixel + normalized [-1, 1])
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

// Click-triggered 3D acoustic shockwaves
const waves = []
const MAX_WAVES = 5

/* ========================================================================
   PRE-ALLOCATED GEOMETRY, ROTATION MATRICES & DRAW BUCKETS — ZERO GC
   ======================================================================== */
const ORBIT_RINGS = [
  { rx: 0.465, tiltX: 1.18, tiltY: -0.18, tiltZ: 0.08, speed: -0.085, ticks: 120, weight: 0.72, nodes: 2, trail: 0.26, accent: 0 },
  { rx: 0.39, tiltX: 0.96, tiltY: 0.24, tiltZ: 0.14, speed: 0.19, ticks: 72, weight: 1.28, nodes: 3, trail: 0.46, accent: 1 },
  { rx: 0.328, tiltX: 0.54, tiltY: -0.66, tiltZ: 0.38, speed: -0.26, ticks: 60, weight: 1.08, nodes: 2, trail: 0.50, accent: 2 },
  { rx: 0.266, tiltX: 1.26, tiltY: 0.52, tiltZ: -0.28, speed: 0.34, ticks: 48, weight: 0.96, nodes: 2, trail: 0.46, accent: 3 },
  { rx: 0.205, tiltX: 0.78, tiltY: 0.88, tiltZ: 0.52, speed: -0.44, ticks: 36, weight: 0.88, nodes: 2, trail: 0.38, accent: 1 },
  { rx: 0.145, tiltX: 1.42, tiltY: -0.42, tiltZ: -0.48, speed: 0.58, ticks: 0, weight: 0.8, nodes: 1, trail: 0.54, accent: 2 }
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

const ALPHA_BUCKETS = 10
const lineBuckets = Array.from({ length: ALPHA_BUCKETS }, () => [])
const dotBuckets = Array.from({ length: ALPHA_BUCKETS }, () => [])

// Structured 3D toroidal manifold grid (48 x 15 = 720 particles)
const U_STEPS = 48
const V_STEPS = 15
const PARTICLE_COUNT = U_STEPS * V_STEPS
const latticeParticles = new Array(PARTICLE_COUNT)
const projectedLattice = new Array(PARTICLE_COUNT)

for (let ui = 0; ui < U_STEPS; ui++) {
  for (let vi = 0; vi < V_STEPS; vi++) {
    const idx = ui * V_STEPS + vi
    latticeParticles[idx] = {
      u: (ui / U_STEPS) * Math.PI * 2,
      v: (vi / V_STEPS) * Math.PI * 2 + (ui % 2) * (Math.PI / V_STEPS),
      size: 0.88 + ((ui + vi * 3) % 4) * 0.26,
      accent: (idx % 31 === 0) ? 1 : (idx % 43 === 0 ? 2 : (idx % 59 === 0 ? 3 : 0))
    }
    projectedLattice[idx] = { x: 0, y: 0, r: 1, depth: 0.5, accent: 0, glow: 0 }
  }
}

// Deep-space parallax dust field (shared atmosphere behind both sculptures)
function hash01(n) {
  const s = Math.sin(n * 12.9898 + 78.233) * 43758.5453
  return s - Math.floor(s)
}
const STAR_COUNT = 180
const stars = Array.from({ length: STAR_COUNT }, (_, i) => ({
  x: hash01(i * 3.1 + 1),
  y: hash01(i * 7.7 + 2),
  z: 0.2 + hash01(i * 5.3 + 3) * 0.8,
  phase: hash01(i * 2.9 + 4) * Math.PI * 2,
  twinkle: 0.6 + hash01(i * 4.1 + 5) * 1.4
}))

// Per-frame shared render context (mutated in place, never re-allocated)
const G = { cx: 0, cy: 0, fov: 0, rgb: '', t: 0, pulse: 0, alpha: 1 }

function syncTheme() {
  if (!import.meta.client) return
  isDark = colorMode.value === 'dark' || document.documentElement.classList.contains('dark')
}

function clamp01(v) {
  return v < 0 ? 0 : v > 1 ? 1 : v
}

function easeInOutCubic(t) {
  return t < 0.5 ? 4 * t * t * t : 1 - Math.pow(-2 * t + 2, 3) / 2
}

function accentRgbFor(code) {
  if (code === 1) return isDark ? '240, 154, 128' : '217, 119, 87'
  if (code === 2) return isDark ? '139, 147, 248' : '99, 102, 241'
  if (code === 3) return isDark ? '86, 204, 242' : '56, 189, 248'
  return isDark ? '242, 240, 235' : '20, 20, 19'
}

// Pre-multiplied XYZ Euler rotation matrix (replaces 6 trig calls per vertex)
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

function pushLine(alpha, maxA, x1, y1, x2, y2) {
  if (alpha <= 0.004) return
  let b = (alpha / maxA * ALPHA_BUCKETS) | 0
  if (b >= ALPHA_BUCKETS) b = ALPHA_BUCKETS - 1
  lineBuckets[b].push(x1, y1, x2, y2)
}

function flushLines(rgb, maxA, lineWidth) {
  ctx.lineWidth = lineWidth
  for (let b = 0; b < ALPHA_BUCKETS; b++) {
    const arr = lineBuckets[b]
    if (!arr.length) continue
    ctx.strokeStyle = `rgba(${rgb}, ${((b + 0.5) / ALPHA_BUCKETS * maxA).toFixed(3)})`
    ctx.beginPath()
    for (let i = 0; i < arr.length; i += 4) {
      ctx.moveTo(arr[i], arr[i + 1])
      ctx.lineTo(arr[i + 2], arr[i + 3])
    }
    ctx.stroke()
    arr.length = 0
  }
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
    ctx.beginPath()
    for (let i = 0; i < arr.length; i += 3) {
      ctx.moveTo(arr[i] + arr[i + 2], arr[i + 1])
      ctx.arc(arr[i], arr[i + 1], arr[i + 2], 0, Math.PI * 2)
    }
    ctx.fill()
    arr.length = 0
  }
}

function getWaveImpulse(px, py, now) {
  let boost = 0
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    const radius = age * 430
    const dx = px - w.x
    const dy = py - w.y
    const band = Math.abs(Math.sqrt(dx * dx + dy * dy) - radius)
    if (band < 84) {
      const fade = Math.max(0, 1 - age / 2.2)
      const crest = Math.cos((band / 84) * Math.PI * 0.5)
      boost += crest * crest * fade * fade
    }
  }
  return boost
}

function pruneWaves(now) {
  for (let i = waves.length - 1; i >= 0; i--) {
    if ((now - waves[i].born) > 2300) waves.splice(i, 1)
  }
}

/* ========================================================================
   SHARED ATMOSPHERE: Deep-Space Parallax Dust with Slow Ascent & Twinkle
   ======================================================================== */
function drawStarfield(t) {
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  const maxA = isDark ? 0.62 : 0.3
  const step = width < 640 ? 2 : 1
  const px = pointer.nx * 26
  const py = pointer.ny * 16
  for (let i = 0; i < STAR_COUNT; i += step) {
    const s = stars[i]
    let y = (s.y - t * 0.0055 * s.z) % 1
    if (y < 0) y += 1
    const x = s.x * width - px * s.z
    const yy = y * height - py * s.z
    const tw = 0.5 + 0.5 * Math.sin(t * s.twinkle + s.phase)
    const alpha = maxA * s.z * (0.35 + 0.65 * tw)
    pushDot(alpha, maxA, x, yy, 0.45 + s.z * 0.85)
  }
  flushDots(rgb, maxA)
}

/* ========================================================================
   MODE 0: ORBITAL — Depth-Sorted Horological Gyroscope & Comet Trails
   ======================================================================== */
function orbitalPass(front) {
  const { cx, cy, fov, rgb, t, pulse, alpha } = G

  for (let r = 0; r < ORBIT_RINGS.length; r++) {
    const ring = ORBIT_RINGS[r]
    const o = r * 9
    const m0 = ringMats[o], m1 = ringMats[o + 1]
    const m3 = ringMats[o + 3], m4 = ringMats[o + 4]
    const m6 = ringMats[o + 6], m7 = ringMats[o + 7]
    const radius = ringRadius[r]

    // 1. Depth-bucketed ring body: 8 strokes per ring instead of ~100
    for (let s = 0; s < RING_STEPS; s++) {
      const x0 = COS_T[s] * radius
      const y0 = SIN_T[s] * radius
      const Z0 = m6 * x0 + m7 * y0
      if ((Z0 <= 0) !== front) continue
      const x1 = COS_T[s + 1] * radius
      const y1 = SIN_T[s + 1] * radius
      const Z1 = m6 * x1 + m7 * y1
      const s0 = fov / (fov + Z0)
      const s1 = fov / (fov + Z1)
      const dn = clamp01(0.52 - Z0 / (radius * 2.05))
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
      const a = (front
        ? (isDark ? 0.12 + dn * 0.28 : 0.09 + dn * 0.24)
        : (isDark ? 0.035 + dn * 0.11 : 0.025 + dn * 0.09)) * alpha
      ctx.strokeStyle = `rgba(${rgb}, ${a.toFixed(3)})`
      ctx.lineWidth = ring.weight * (front ? (0.62 + dn * 0.68) : 0.55)
      ctx.beginPath()
      for (let i = 0; i < arr.length; i += 4) {
        ctx.moveTo(arr[i], arr[i + 1])
        ctx.lineTo(arr[i + 2], arr[i + 3])
      }
      ctx.stroke()
      arr.length = 0
    }

    // 2. Watchmaker degree ticks (front hemisphere only)
    if (front && ring.ticks > 0 && r <= 2) {
      ctx.strokeStyle = `rgba(${rgb}, ${((isDark ? 0.18 : 0.14) * alpha).toFixed(3)})`
      ctx.lineWidth = r === 1 ? 0.85 : 0.65
      ctx.beginPath()
      for (let k = 0; k < ring.ticks; k++) {
        const ang = (k / ring.ticks) * Math.PI * 2
        const c = Math.cos(ang)
        const sn = Math.sin(ang)
        const len = k % 6 === 0 ? 7.5 : 3.2
        const xi = c * (radius - len)
        const yi = sn * (radius - len)
        const Zi = m6 * xi + m7 * yi
        if (Zi > radius * 0.18) continue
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

    // 3. Satellites + tapered comet trails riding the exact 3D trajectory
    const dir = r % 2 === 0 ? 1 : -1
    const nodeSpeed = (0.50 + r * 0.11) * dir
    for (let n = 0; n < ring.nodes; n++) {
      const headAng = t * nodeSpeed + (n / ring.nodes) * Math.PI * 2 + pulse * 0.25 * dir
      const hx = Math.cos(headAng) * radius
      const hy = Math.sin(headAng) * radius
      const HZ = m6 * hx + m7 * hy
      if ((HZ <= 0) !== front) continue

      const isPrimary = n === 0
      const nodeRgb = isPrimary ? accentRgbFor(ring.accent) : rgb
      const trailLen = ring.trail * (isPrimary ? 1 : 0.62)
      const trailSegs = 10
      const stepAng = (dir * trailLen) / trailSegs
      const cosStep = Math.cos(stepAng)
      const sinStep = Math.sin(stepAng)

      // Angle-subtraction recurrence: zero Math.cos/sin inside the trail loop
      let curCos = Math.cos(headAng)
      let curSin = Math.sin(headAng)
      let x0 = curCos * radius
      let y0 = curSin * radius
      let Z0 = m6 * x0 + m7 * y0
      let s0 = fov / (fov + Z0)
      let px0 = cx + (m0 * x0 + m1 * y0) * s0
      let py0 = cy + (m3 * x0 + m4 * y0) * s0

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

        const depth = Math.max(0.14, clamp01(0.56 - Z0 / (radius * 2.1)))
        const taper = (1 - f0) * (1 - f0)
        ctx.strokeStyle = `rgba(${nodeRgb}, ${(taper * depth * (isPrimary ? 0.68 : 0.36) * alpha).toFixed(3)})`
        ctx.lineWidth = (isPrimary ? 2.25 : 1.4) * (1 - f0 * 0.72) * s0
        ctx.beginPath()
        ctx.moveTo(px0, py0)
        ctx.lineTo(px1, py1)
        ctx.stroke()

        Z0 = Z1
        s0 = s1
        px0 = px1
        py0 = py1
      }

      const sc = fov / (fov + HZ)
      const qx = cx + (m0 * hx + m1 * hy) * sc
      const qy = cy + (m3 * hx + m4 * hy) * sc
      const depth = Math.max(0.18, clamp01(0.58 - HZ / (radius * 2.1)))
      const nodeR = (isPrimary ? 2.5 : 1.8) * (0.65 + depth * 0.62) * sc

      ctx.fillStyle = `rgba(${nodeRgb}, ${(0.2 * depth * alpha).toFixed(3)})`
      ctx.beginPath()
      ctx.arc(qx, qy, nodeR * 3.4, 0, Math.PI * 2)
      ctx.fill()

      ctx.fillStyle = `rgba(${nodeRgb}, ${(0.92 * depth * alpha).toFixed(3)})`
      ctx.beginPath()
      ctx.arc(qx, qy, nodeR, 0, Math.PI * 2)
      ctx.fill()

      if (front && isPrimary) {
        ctx.fillStyle = `rgba(255, 255, 255, ${(0.75 * depth * alpha).toFixed(3)})`
        ctx.beginPath()
        ctx.arc(qx, qy, nodeR * 0.42, 0, Math.PI * 2)
        ctx.fill()
      }
    }
  }
}

function drawOrbital(t, now, alphaScale) {
  const cx = width * 0.5
  const cy = height * 0.485
  const minDim = Math.min(width, height) * zoom
  const fov = minDim * 1.38
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  const pulse = waves.length > 0 ? getWaveImpulse(cx, cy, now) : 0
  const expand = 1 + pulse * 0.065
  const tiltX = pointer.ny * 0.42
  const tiltY = pointer.nx * 0.46

  for (let r = 0; r < ORBIT_RINGS.length; r++) {
    const ring = ORBIT_RINGS[r]
    setRot(
      ring.tiltX + Math.sin(t * 0.26 + r * 1.1) * 0.14 + tiltX,
      ring.tiltY + t * ring.speed * 0.42 + tiltY,
      ring.tiltZ + t * ring.speed * 0.18
    )
    ringMats.set(M, r * 9)
    ringRadius[r] = minDim * ring.rx * expand
  }

  // Aerospace equatorial crosshair & cardinal brackets (deepest layer)
  const spanX = minDim * 0.51
  const spanY = minDim * 0.42
  ctx.strokeStyle = `rgba(${rgb}, ${((isDark ? 0.065 : 0.055) * alphaScale).toFixed(3)})`
  ctx.lineWidth = 0.75
  ctx.beginPath()
  ctx.moveTo(cx - spanX, cy)
  ctx.lineTo(cx + spanX, cy)
  ctx.moveTo(cx, cy - spanY)
  ctx.lineTo(cx, cy + spanY)
  ctx.stroke()

  ctx.strokeStyle = `rgba(${rgb}, ${((isDark ? 0.16 : 0.12) * alphaScale).toFixed(3)})`
  ctx.lineWidth = 0.9
  ctx.beginPath()
  for (let d = -1; d <= 1; d += 2) {
    ctx.moveTo(cx + d * spanX, cy - 4.5)
    ctx.lineTo(cx + d * spanX, cy + 4.5)
    ctx.moveTo(cx - 4.5, cy + d * spanY)
    ctx.lineTo(cx + 4.5, cy + d * spanY)
  }
  ctx.stroke()

  G.cx = cx
  G.cy = cy
  G.fov = fov
  G.rgb = rgb
  G.t = t
  G.pulse = pulse
  G.alpha = alphaScale

  orbitalPass(false)
  orbitalPass(true)
}

/* ========================================================================
   MODE 1: LATTICE — Volumetric 3D Toroidal Flow & Geodesic Silk Mesh
   ======================================================================== */
const LINE_MAX = 0.42
const DOT_MAX = 0.95

function drawLattice(t, now, alphaScale) {
  const cx = width * 0.5
  const cy = height * 0.49
  const minDim = Math.min(width, height) * zoom
  const majorR = minDim * 0.36
  const minorR = minDim * 0.148
  const fov = minDim * 1.48
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'

  setRot(
    0.66 + pointer.ny * 0.40 + Math.sin(t * 0.21) * 0.14,
    t * 0.145 + pointer.nx * 0.48,
    Math.cos(t * 0.17) * 0.11
  )
  const m0 = M[0], m1 = M[1], m2 = M[2]
  const m3 = M[3], m4 = M[4], m5 = M[5]
  const m6 = M[6], m7 = M[7], m8 = M[8]

  const uDrift = t * 0.175
  const vDrift = t * 0.35
  const hasPointer = pointer.strength > 0.01
  const hasWaves = waves.length > 0
  const pRad = 205
  const pRadSq = pRad * pRad

  for (let i = 0; i < PARTICLE_COUNT; i++) {
    const p = latticeParticles[i]
    const u = p.u + uDrift
    const v = p.v + vDrift + Math.sin(u * 2 - t * 0.55) * 0.35
    const cosV = Math.cos(v)

    const rMod = minorR * (1 + 0.16 * Math.sin(u * 3 - t * 0.85) + 0.08 * Math.cos(v * 2 + t * 0.6))
    const ring = majorR * (1 + 0.04 * Math.sin(u * 2 + t * 0.45)) + rMod * cosV

    const tx = ring * Math.cos(u)
    const ty = ring * Math.sin(u)
    const tz = rMod * Math.sin(v)

    const rx = m0 * tx + m1 * ty + m2 * tz
    const ry = m3 * tx + m4 * ty + m5 * tz
    const rz = m6 * tx + m7 * ty + m8 * tz
    const sc = fov / (fov + rz)

    let sx = cx + rx * sc
    let sy = cy + ry * sc
    let glow = 0

    if (hasPointer) {
      const dx = sx - pointer.x
      const dy = sy - pointer.y
      const dSq = dx * dx + dy * dy
      if (dSq < pRadSq && dSq > 1) {
        const d = Math.sqrt(dSq)
        const k = 1 - d / pRad
        const push = k * k * 34 * pointer.strength
        sx += (dx / d) * push
        sy += (dy / d) * push
        glow = k * pointer.strength
      }
    }

    if (hasWaves) {
      const imp = getWaveImpulse(sx, sy, now)
      if (imp > 0.01) {
        sy -= imp * 26
        if (imp > glow) glow = imp
      }
    }

    const depth = Math.max(0.08, clamp01(0.58 - rz / (majorR * 2.35)))
    const out = projectedLattice[i]
    out.x = sx
    out.y = sy
    out.r = p.size * sc * (0.68 + depth * 0.72 + glow * 0.48)
    out.depth = depth
    out.accent = p.accent
    out.glow = glow
  }

  for (let pass = 0; pass < 2; pass++) {
    const front = pass === 1

    // Geodesic silk mesh, alpha-bucketed into ≤10 strokes per hemisphere
    const baseU = front ? (isDark ? 0.17 : 0.13) : (isDark ? 0.08 : 0.06)
    const baseV = front ? (isDark ? 0.12 : 0.095) : (isDark ? 0.055 : 0.045)
    for (let ui = 0; ui < U_STEPS; ui++) {
      const nextUi = (ui + 1) % U_STEPS
      for (let vi = 0; vi < V_STEPS; vi += 2) {
        const a = projectedLattice[ui * V_STEPS + vi]
        if ((a.depth >= 0.5) !== front || a.depth < 0.18) continue

        const b = projectedLattice[nextUi * V_STEPS + vi]
        const boost = a.glow > b.glow ? a.glow : b.glow
        pushLine((baseU * (a.depth + b.depth) * 0.5 + boost * 0.2) * alphaScale, LINE_MAX, a.x, a.y, b.x, b.y)

        if (ui % 2 === 0) {
          const c = projectedLattice[ui * V_STEPS + (vi + 1) % V_STEPS]
          pushLine(baseV * (a.depth + c.depth) * 0.5 * alphaScale, LINE_MAX, a.x, a.y, c.x, c.y)
        }
      }
    }
    flushLines(rgb, LINE_MAX, front ? 0.64 : 0.42)

    // Particles: neutral dots batched, accent stars & lit halos drawn individually
    for (let i = 0; i < PARTICLE_COUNT; i++) {
      const pt = projectedLattice[i]
      if ((pt.depth >= 0.5) !== front) continue
      const dotAlpha = Math.min(DOT_MAX, isDark
        ? 0.09 + pt.depth * 0.56 + pt.glow * 0.36
        : 0.07 + pt.depth * 0.45 + pt.glow * 0.32) * alphaScale

      if (pt.accent) {
        const aRgb = accentRgbFor(pt.accent)
        if (front) {
          ctx.fillStyle = `rgba(${aRgb}, ${(dotAlpha * 0.24).toFixed(3)})`
          ctx.beginPath()
          ctx.arc(pt.x, pt.y, pt.r * 3.2, 0, Math.PI * 2)
          ctx.fill()
        }
        ctx.fillStyle = `rgba(${aRgb}, ${dotAlpha.toFixed(3)})`
        ctx.beginPath()
        ctx.arc(pt.x, pt.y, pt.r, 0, Math.PI * 2)
        ctx.fill()
        continue
      }

      if (pt.glow > 0.34) {
        ctx.fillStyle = `rgba(${rgb}, ${(dotAlpha * 0.2).toFixed(3)})`
        ctx.beginPath()
        ctx.arc(pt.x, pt.y, pt.r * 3.2, 0, Math.PI * 2)
        ctx.fill()
      }
      pushDot(dotAlpha, DOT_MAX, pt.x, pt.y, pt.r)
    }
    flushDots(rgb, DOT_MAX)
  }
}

function drawModeByIndex(modeIdx, t, now, alphaScale) {
  if (alphaScale <= 0.005) return
  if (modeIdx === 0) drawOrbital(t, now, alphaScale)
  else drawLattice(t, now, alphaScale)
}

function drawClickWaves(now) {
  if (!waves.length) return
  const rgb = isDark ? '242, 240, 235' : '20, 20, 19'
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    const progress = age / 2.2
    if (progress >= 1) continue
    const fade = (1 - progress) * (1 - progress)
    ctx.strokeStyle = `rgba(${rgb}, ${(fade * (isDark ? 0.36 : 0.24)).toFixed(3)})`
    ctx.lineWidth = 1.2
    ctx.beginPath()
    ctx.arc(w.x, w.y, age * 430, 0, Math.PI * 2)
    ctx.stroke()
  }
}

function drawFrame(now) {
  if (!ctx || !width || !height) return
  if (!startTime) startTime = now
  const dt = lastTickTime ? Math.min(80, now - lastTickTime) : 16
  lastTickTime = now
  const reduced = prefersReducedMotion.value

  // Auto-cycle clock (pauses when the dial is hovered, during transitions, or with reduced motion)
  if (!reduced && !props.paused && !inTransition) {
    cycleElapsed += dt
    if (cycleElapsed >= AUTO_CYCLE_MS) {
      cycleElapsed = 0
      switchTo(activeMode + 1, true)
    }
    if (now - lastProgressEmit >= 64) {
      lastProgressEmit = now
      props.onProgress?.(Math.min(1, cycleElapsed / AUTO_CYCLE_MS))
    }
  }

  const t = reduced ? 1.8 : (now - startTime) * 0.001
  const sp = reduced ? 0 : scrollProgressVal
  zoom = 1 + sp * 0.32

  // Pointer spring; with no cursor (touch / idle) the camera drifts on a slow Lissajous path
  const hasPointer = pointer.tStrength > 0
  const targetNx = hasPointer ? pointer.tnx : Math.sin(t * 0.11) * 0.3
  const targetNy = hasPointer ? pointer.tny : Math.cos(t * 0.083) * 0.2
  const camEase = hasPointer ? 0.07 : 0.03
  pointer.x += (pointer.tx - pointer.x) * 0.085
  pointer.y += (pointer.ty - pointer.y) * 0.085
  pointer.nx += (targetNx - pointer.nx) * camEase
  pointer.ny += (targetNy - pointer.ny) * camEase
  pointer.strength += (pointer.tStrength - pointer.strength) * 0.075

  pruneWaves(now)
  ctx.clearRect(0, 0, width, height)
  ctx.globalAlpha = 1 - sp * 0.72

  drawStarfield(t)

  if (inTransition) {
    const raw = Math.min(1, (now - transitionStart) / TRANSITION_MS)
    const p = easeInOutCubic(raw)
    drawModeByIndex(prevMode, t, now, 1 - p)
    drawModeByIndex(activeMode, t, now, p)
    if (raw >= 1) {
      inTransition = false
      prevMode = activeMode
    }
  } else {
    drawModeByIndex(activeMode, t, now, 1)
  }

  drawClickWaves(now)
  ctx.globalAlpha = 1
}

function tick(now) {
  if (!isVisible || document.hidden || prefersReducedMotion.value) {
    rafId = 0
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
    lastTickTime = performance.now()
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
  const canvas = canvasRef.value
  if (!stage || !canvas) return
  const rect = stage.getBoundingClientRect()
  const nextW = Math.max(1, Math.round(rect.width))
  const nextH = Math.max(1, Math.round(rect.height))
  if (nextW === width && nextH === height) return
  width = nextW
  height = nextH
  dpr = Math.min(window.devicePixelRatio || 1, width > 1920 ? 1.5 : 2)
  canvas.width = Math.floor(width * dpr)
  canvas.height = Math.floor(height * dpr)
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  drawFrame(performance.now())
}

function switchTo(idx, emitChange = true) {
  const next = ((idx % MODE_COUNT) + MODE_COUNT) % MODE_COUNT
  if (next === activeMode) return
  prevMode = activeMode
  activeMode = next
  cycleElapsed = 0
  props.onProgress?.(0)
  transitionStart = performance.now()
  inTransition = !prefersReducedMotion.value
  if (emitChange && props.modelValue !== next) {
    emit('update:modelValue', next)
  }
  ensureRaf()
}

function setScrollProgress(val) {
  scrollProgressVal = clamp01(Number(val) || 0)
}

function selectMode(idx) {
  switchTo(idx, true)
}

function cycleMode() {
  switchTo(activeMode + 1, true)
}

function triggerPulse(clientX, clientY) {
  const stage = stageRef.value
  if (!stage || prefersReducedMotion.value) return
  const rect = stage.getBoundingClientRect()
  if (waves.length >= MAX_WAVES) waves.shift()
  waves.push({ x: clientX - rect.left, y: clientY - rect.top, born: performance.now() })
  ensureRaf()
}

function updatePointer(clientX, clientY) {
  const stage = stageRef.value
  if (!stage) return
  const rect = stage.getBoundingClientRect()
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

function handleVisibilityChange() {
  if (document.hidden) stopRaf()
  else ensureRaf()
}

watch(() => props.modelValue, (val) => {
  const norm = ((Number(val) || 0) % MODE_COUNT + MODE_COUNT) % MODE_COUNT
  if (norm !== activeMode) switchTo(norm, false)
})

watch(() => colorMode.value, () => {
  syncTheme()
  drawFrame(performance.now())
})

defineExpose({
  selectMode,
  cycleMode,
  triggerPulse,
  updatePointer,
  clearPointer,
  setScrollProgress
})

onMounted(() => {
  if (!import.meta.client) return
  const canvas = canvasRef.value
  if (!canvas) return
  ctx = canvas.getContext('2d', { alpha: true, desynchronized: true }) || canvas.getContext('2d')
  if (!ctx) return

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
      if (prefersReducedMotion.value) drawFrame(performance.now())
    })
    themeObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] })
  }

  document.addEventListener('visibilitychange', handleVisibilityChange)
  ensureRaf()
})

onBeforeUnmount(() => {
  stopRaf()
  if (resizeObserver) resizeObserver.disconnect()
  if (visibilityObserver) visibilityObserver.disconnect()
  if (themeObserver) themeObserver.disconnect()
  if (import.meta.client) {
    document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
})
</script>

<style scoped>
.hero-resonance-stage__aura {
  background:
    radial-gradient(ellipse 46% 38% at 50% 47%, rgba(217, 119, 87, 0.045) 0%, rgba(99, 102, 241, 0.032) 48%, transparent 78%);
}

.dark .hero-resonance-stage__aura {
  background:
    radial-gradient(ellipse 46% 38% at 50% 47%, rgba(139, 147, 248, 0.085) 0%, rgba(240, 154, 128, 0.045) 48%, transparent 78%);
}

.hero-resonance-stage__vignette {
  background: radial-gradient(
    ellipse 52% 40% at 50% 46%,
    rgba(247, 246, 243, 0.70) 0%,
    rgba(247, 246, 243, 0.16) 58%,
    transparent 100%
  );
}

.dark .hero-resonance-stage__vignette {
  background: radial-gradient(
    ellipse 52% 40% at 50% 46%,
    rgba(12, 12, 14, 0.70) 0%,
    rgba(12, 12, 14, 0.18) 58%,
    transparent 100%
  );
}
</style>
