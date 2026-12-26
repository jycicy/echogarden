<template>
  <div ref="stageRef" class="hero-resonance-stage absolute inset-0 overflow-hidden pointer-events-none select-none">
    <!-- Layer 1 (z-0): Whisper-Quiet Volumetric Spatial Aura -->
    <div class="hero-resonance-stage__aura absolute inset-0" aria-hidden="true"></div>

    <!-- Layer 2 (z-1): BACK 3D Canvas (Deep-space dust + z > 0 far hemisphere — passes BEHIND nucleus) -->
    <canvas ref="backCanvasRef" class="block w-full h-full absolute inset-0 z-[1]" aria-hidden="true"></canvas>

    <!-- Layer 3 (z-2): CENTER NUCLEUS SLOT (Avatar at z = 0, locked to exact optical center) -->
    <div
      ref="nucleusWrapRef"
      class="absolute inset-x-0 top-[35%] lg:top-[45%] -translate-y-1/2 z-[2] flex justify-center pointer-events-none will-change-[transform,opacity]"
    >
      <slot name="nucleus" />
    </div>

    <!-- Layer 4 (z-3): FRONT 3D Canvas (z <= 0 near hemisphere — passes IN FRONT OF nucleus!) -->
    <canvas ref="frontCanvasRef" class="block w-full h-full absolute inset-0 z-[3] pointer-events-none" aria-hidden="true"></canvas>

    <!-- Layer 5 (z-4): Subtle Bottom Editorial Cushion (leaves center sculpture 100% unobstructed) -->
    <div class="hero-resonance-stage__vignette absolute inset-0 z-[4] pointer-events-none" aria-hidden="true"></div>
  </div>
</template>

<script setup>
const stageRef = ref(null)
const backCanvasRef = ref(null)
const frontCanvasRef = ref(null)
const nucleusWrapRef = ref(null)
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
let scrollProgressVal = 0
let zoom = 1

// Cached stage bounding rect (eliminates 120Hz+ layout thrashing on pointermove)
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
const MAX_WAVES = 5

/* ========================================================================
   ULTRA-FAST SoA 3D TOROIDAL LATTICE (48 × 15 = 720 NODES) — ZERO GC
   + PRE-CACHED RGBA PALETTE STRINGS + PRE-BAKED NUCLEUS GLOW SPRITE
   + BATCHED ACCENT DRAW CALLS + ANALYTICAL LAMBERTIAN/FRESNEL LIGHTING
   ======================================================================== */
const M = new Float64Array(9)
const ALPHA_BUCKETS = 8
const lineBuckets = Array.from({ length: ALPHA_BUCKETS }, () => [])
const dotBuckets = Array.from({ length: ALPHA_BUCKETS }, () => [])
// Batched accent buckets: 3 accent colors × [x, y, r, alpha]
const accentFront = [[], [], []]
const accentBack = [[], [], []]
const glowHaloPts = []

const U_STEPS = 48
const V_STEPS = 15
const PARTICLE_COUNT = U_STEPS * V_STEPS

const cosUArr = new Float64Array(U_STEPS)
const sinUArr = new Float64Array(U_STEPS)
const waveCrestArr = new Float64Array(U_STEPS)
const majorModArr = new Float64Array(U_STEPS)
const vTwistArr = new Float64Array(U_STEPS)

const nodeV = new Float32Array(PARTICLE_COUNT)
const nodeSize = new Float32Array(PARTICLE_COUNT)
const nodeAccent = new Uint8Array(PARTICLE_COUNT)

const projX = new Float32Array(PARTICLE_COUNT)
const projY = new Float32Array(PARTICLE_COUNT)
const projZ = new Float32Array(PARTICLE_COUNT)
const projR = new Float32Array(PARTICLE_COUNT)
const projDepth = new Float32Array(PARTICLE_COUNT)
const projShade = new Float32Array(PARTICLE_COUNT)
const projGlow = new Float32Array(PARTICLE_COUNT)

for (let ui = 0; ui < U_STEPS; ui++) {
  for (let vi = 0; vi < V_STEPS; vi++) {
    const idx = ui * V_STEPS + vi
    nodeV[idx] = (vi / V_STEPS) * Math.PI * 2 + (ui % 2) * (Math.PI / V_STEPS)
    nodeSize[idx] = 0.88 + ((ui + vi * 3) % 4) * 0.25
    nodeAccent[idx] = (idx % 31 === 0) ? 1 : (idx % 43 === 0 ? 2 : (idx % 59 === 0 ? 3 : 0))
  }
}

const LIGHT_X = -0.42
const LIGHT_Y = -0.56
const LIGHT_Z = -0.71

function hash01(n) {
  const s = Math.sin(n * 12.9898 + 78.233) * 43758.5453
  return s - Math.floor(s)
}
const STAR_COUNT = 140
const stars = Array.from({ length: STAR_COUNT }, (_, i) => ({
  x: hash01(i * 3.1 + 1),
  y: hash01(i * 7.7 + 2),
  z: 0.2 + hash01(i * 5.3 + 3) * 0.8,
  phase: hash01(i * 2.9 + 4) * Math.PI * 2,
  twinkle: 0.6 + hash01(i * 4.1 + 5) * 1.4
}))

const LINE_MAX = 0.68
const DOT_MAX = 0.98

// Pre-computed CSS color strings per theme (0 string allocations in drawFrame)
let monoRgb = '20, 20, 19'
const lineStyles = new Array(ALPHA_BUCKETS)
const dotStyles = new Array(ALPHA_BUCKETS)
const starStyles = new Array(ALPHA_BUCKETS)
const accentSolidStyles = ['', '', '']
const accentHaloStyles = ['', '', '']
const accentGlintStyles = ['', '', '']
let glowHaloStyle = ''

// Pre-baked offscreen radial glow sprite for nucleus (replaces per-frame createRadialGradient)
let glowSprite = null
const GLOW_SPRITE_SIZE = 256

function bakeGlowSprite() {
  if (!import.meta.client) return
  if (!glowSprite) {
    glowSprite = document.createElement('canvas')
    glowSprite.width = GLOW_SPRITE_SIZE
    glowSprite.height = GLOW_SPRITE_SIZE
  }
  const gctx = glowSprite.getContext('2d')
  if (!gctx) return
  const half = GLOW_SPRITE_SIZE * 0.5
  gctx.clearRect(0, 0, GLOW_SPRITE_SIZE, GLOW_SPRITE_SIZE)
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
  gctx.fillRect(0, 0, GLOW_SPRITE_SIZE, GLOW_SPRITE_SIZE)
}

function rebuildStyleCache() {
  monoRgb = isDark ? '242, 240, 235' : '20, 20, 19'
  const starMax = isDark ? 0.74 : 0.42
  for (let b = 0; b < ALPHA_BUCKETS; b++) {
    const frac = (b + 0.5) / ALPHA_BUCKETS
    lineStyles[b] = `rgba(${monoRgb}, ${(frac * LINE_MAX).toFixed(3)})`
    dotStyles[b] = `rgba(${monoRgb}, ${(frac * DOT_MAX).toFixed(3)})`
    starStyles[b] = `rgba(${monoRgb}, ${(frac * starMax).toFixed(3)})`
  }
  const accRgbs = isDark
    ? ['240, 154, 128', '139, 147, 248', '86, 204, 242']
    : ['217, 119, 87', '99, 102, 241', '56, 189, 248']
  for (let c = 0; c < 3; c++) {
    accentSolidStyles[c] = `rgba(${accRgbs[c]}, 0.90)`
    accentHaloStyles[c] = `rgba(${accRgbs[c]}, 0.24)`
    accentGlintStyles[c] = `rgba(${isDark ? '255, 255, 255' : accRgbs[c]}, 0.36)`
  }
  glowHaloStyle = `rgba(${monoRgb}, ${isDark ? '0.16' : '0.13'})`
  bakeGlowSprite()
}

function syncTheme() {
  if (!import.meta.client) return
  const nextDark = colorMode.value === 'dark' || document.documentElement.classList.contains('dark')
  if (nextDark !== isDark || !glowSprite) {
    isDark = nextDark
    rebuildStyleCache()
  }
}

function clamp01(v) {
  return v < 0 ? 0 : v > 1 ? 1 : v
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

function pushLine(alpha, x1, y1, x2, y2) {
  if (alpha <= 0.005) return
  let b = (alpha / LINE_MAX * ALPHA_BUCKETS) | 0
  if (b >= ALPHA_BUCKETS) b = ALPHA_BUCKETS - 1
  lineBuckets[b].push(x1, y1, x2, y2)
}

function flushLines(lineWidth) {
  ctx.lineWidth = lineWidth
  for (let b = 0; b < ALPHA_BUCKETS; b++) {
    const arr = lineBuckets[b]
    if (!arr.length) continue
    ctx.strokeStyle = lineStyles[b]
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
  if (alpha <= 0.005) return
  let b = (alpha / maxA * ALPHA_BUCKETS) | 0
  if (b >= ALPHA_BUCKETS) b = ALPHA_BUCKETS - 1
  dotBuckets[b].push(x, y, r)
}

function flushDots(styles, useRect = false) {
  for (let b = 0; b < ALPHA_BUCKETS; b++) {
    const arr = dotBuckets[b]
    if (!arr.length) continue
    ctx.fillStyle = styles[b]
    if (useRect) {
      for (let i = 0; i < arr.length; i += 3) {
        const r = arr[i + 2]
        const d = r * 2
        ctx.fillRect(arr[i] - r, arr[i + 1] - r, d, d)
      }
    } else {
      ctx.beginPath()
      for (let i = 0; i < arr.length; i += 3) {
        ctx.moveTo(arr[i] + arr[i + 2], arr[i + 1])
        ctx.arc(arr[i], arr[i + 1], arr[i + 2], 0, Math.PI * 2)
      }
      ctx.fill()
    }
    arr.length = 0
  }
}

function getWaveImpulseScalar(px, py, now) {
  let boost = 0
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    if (age <= 0) continue
    const radius = age * 440
    const dx = px - w.x
    const dy = py - w.y
    const band = Math.abs(Math.sqrt(dx * dx + dy * dy) - radius)
    if (band < 86) {
      const fade = Math.max(0, 1 - age / 2.2)
      const crest = Math.cos((band / 86) * Math.PI * 0.5)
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
   ATMOSPHERE: Deep-Space Parallax Dust (BACK canvas, fast fillRect)
   ======================================================================== */
function drawStarfield(t) {
  ctx = backCtx
  const maxA = isDark ? 0.74 : 0.42
  const step = width < 640 ? 2 : 1
  const px = pointer.nx * 24
  const py = pointer.ny * 15
  for (let i = 0; i < STAR_COUNT; i += step) {
    const s = stars[i]
    let y = (s.y - t * 0.0052 * s.z) % 1
    if (y < 0) y += 1
    const x = s.x * width - px * s.z
    const yy = y * height - py * s.z
    const tw = 0.5 + 0.5 * Math.sin(t * s.twinkle + s.phase)
    pushDot(maxA * s.z * (0.35 + 0.65 * tw), maxA, x, yy, 0.45 + s.z * 0.78)
  }
  flushDots(starStyles, true)
}

/* ========================================================================
   LATTICE — Silk Torus + Lambertian/Fresnel Rim Lighting + Batched Accents
   ======================================================================== */
function drawLattice(t, now) {
  const cx = width * 0.5
  const cy = width >= 1024 ? height * 0.45 : height * 0.35
  const minDim = Math.min(width, height) * zoom
  const majorR = minDim * 0.365
  const minorR = minDim * 0.148
  const fov = minDim * 1.18

  setRot(
    0.64 + pointer.ny * 0.38 + Math.sin(t * 0.21) * 0.13,
    t * 0.14 + pointer.nx * 0.46,
    Math.cos(t * 0.17) * 0.10
  )
  const m0 = M[0], m1 = M[1], m2 = M[2]
  const m3 = M[3], m4 = M[4], m5 = M[5]
  const m6 = M[6], m7 = M[7], m8 = M[8]

  const uDrift = t * 0.17
  const vDrift = t * 0.34
  const hasPointer = pointer.strength > 0.01
  const hasWaves = waves.length > 0
  const pRad = 210
  const pRadSq = pRad * pRad
  const invMajor2 = 1 / (majorR * 2.2)

  for (let ui = 0; ui < U_STEPS; ui++) {
    const u = (ui / U_STEPS) * Math.PI * 2 + uDrift
    cosUArr[ui] = Math.cos(u)
    sinUArr[ui] = Math.sin(u)
    waveCrestArr[ui] = Math.sin(u * 3 - t * 0.85)
    majorModArr[ui] = majorR * (1 + 0.038 * Math.sin(u * 2 + t * 0.45))
    vTwistArr[ui] = Math.sin(u * 2 - t * 0.55) * 0.35
  }

  for (let ui = 0; ui < U_STEPS; ui++) {
    const cosU = cosUArr[ui]
    const sinU = sinUArr[ui]
    const waveCrest = waveCrestArr[ui]
    const baseMajor = majorModArr[ui]
    const vTwist = vTwistArr[ui]
    const rowOffset = ui * V_STEPS

    for (let vi = 0; vi < V_STEPS; vi++) {
      const idx = rowOffset + vi
      const v = nodeV[idx] + vDrift + vTwist
      const cosV = Math.cos(v)
      const sinV = Math.sin(v)

      const rMod = minorR * (1 + 0.15 * waveCrest + 0.075 * Math.cos(v * 2 + t * 0.6))
      const ring = baseMajor + rMod * cosV
      const tx = ring * cosU
      const ty = ring * sinU
      const tz = rMod * sinV

      const rx = m0 * tx + m1 * ty + m2 * tz
      const ry = m3 * tx + m4 * ty + m5 * tz
      const rz = m6 * tx + m7 * ty + m8 * tz
      const sc = fov / (fov + rz)

      let sx = cx + rx * sc
      let sy = cy + ry * sc

      const nLocalX = cosV * cosU
      const nLocalY = cosV * sinU
      const nLocalZ = sinV
      const nx = m0 * nLocalX + m1 * nLocalY + m2 * nLocalZ
      const ny = m3 * nLocalX + m4 * nLocalY + m5 * nLocalZ
      const nz = m6 * nLocalX + m7 * nLocalY + m8 * nLocalZ

      const nDotL = Math.max(0, nx * LIGHT_X + ny * LIGHT_Y + nz * LIGHT_Z)
      const fresnelRaw = 1 - Math.abs(nz)
      const fresnel = fresnelRaw * fresnelRaw
      const shade = 0.44 + nDotL * 0.40 + fresnel * 0.34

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
        const imp = getWaveImpulseScalar(sx, sy, now)
        if (imp > 0.01) {
          sy -= imp * 26
          if (imp > glow) glow = imp
        }
      }

      const depth = Math.max(0.08, clamp01(0.52 - rz * invMajor2))
      const crestLift = Math.max(0, waveCrest) * 0.22
      const totalGlow = Math.max(glow, crestLift)

      projX[idx] = sx
      projY[idx] = sy
      projZ[idx] = rz
      projR[idx] = nodeSize[idx] * sc * (0.60 + depth * 0.72 + fresnel * 0.26 + crestLift * 0.48 + totalGlow * 0.42)
      projDepth[idx] = depth
      projShade[idx] = shade
      projGlow[idx] = totalGlow
    }
  }

  for (let pass = 0; pass < 2; pass++) {
    const front = pass === 1
    ctx = front ? frontCtx : backCtx

    const baseU = front ? (isDark ? 0.31 : 0.27) : (isDark ? 0.115 : 0.095)
    const baseV = front ? (isDark ? 0.23 : 0.19) : (isDark ? 0.08 : 0.068)
    for (let ui = 0; ui < U_STEPS; ui++) {
      const nextUi = (ui + 1) % U_STEPS
      const rowA = ui * V_STEPS
      const rowB = nextUi * V_STEPS
      for (let vi = 0; vi < V_STEPS; vi += 2) {
        const ia = rowA + vi
        const ib = rowB + vi
        if (((projZ[ia] + projZ[ib]) * 0.5 <= 0) === front) {
          const boost = projGlow[ia] > projGlow[ib] ? projGlow[ia] : projGlow[ib]
          const shadeMid = (projShade[ia] + projShade[ib]) * 0.5
          const depthMid = (projDepth[ia] + projDepth[ib]) * 0.5
          pushLine(baseU * depthMid * shadeMid + boost * 0.28, projX[ia], projY[ia], projX[ib], projY[ib])
        }

        if (ui % 2 === 0) {
          const ic = rowA + ((vi + 1) % V_STEPS)
          if (((projZ[ia] + projZ[ic]) * 0.5 <= 0) === front) {
            const shadeMid = (projShade[ia] + projShade[ic]) * 0.5
            const depthMid = (projDepth[ia] + projDepth[ic]) * 0.5
            pushLine(baseV * depthMid * shadeMid, projX[ia], projY[ia], projX[ic], projY[ic])
          }
        }
      }
    }
    flushLines(front ? 0.84 : 0.48)

    const accGroup = front ? accentFront : accentBack
    accGroup[0].length = 0
    accGroup[1].length = 0
    accGroup[2].length = 0
    glowHaloPts.length = 0

    for (let i = 0; i < PARTICLE_COUNT; i++) {
      if ((projZ[i] <= 0) !== front) continue
      const depth = projDepth[i]
      const shade = projShade[i]
      const glow = projGlow[i]
      const x = projX[i]
      const y = projY[i]
      const r = projR[i]

      const acc = nodeAccent[i]
      if (acc) {
        accGroup[acc - 1].push(x, y, r, depth)
        continue
      }

      const dotAlpha = Math.min(DOT_MAX, isDark
        ? (0.12 + depth * 0.72 * shade + glow * 0.36)
        : (0.10 + depth * 0.68 * shade + glow * 0.34))

      if (glow > 0.34) {
        glowHaloPts.push(x, y, r * 3.0)
      }
      pushDot(dotAlpha, DOT_MAX, x, y, r)
    }

    // Flush soft glow halos in 1 batched draw call
    if (glowHaloPts.length) {
      ctx.fillStyle = glowHaloStyle
      ctx.beginPath()
      for (let i = 0; i < glowHaloPts.length; i += 3) {
        ctx.moveTo(glowHaloPts[i] + glowHaloPts[i + 2], glowHaloPts[i + 1])
        ctx.arc(glowHaloPts[i], glowHaloPts[i + 1], glowHaloPts[i + 2], 0, Math.PI * 2)
      }
      ctx.fill()
    }

    flushDots(dotStyles, false)

    // Flush accent stars batched by color (3 colors = ~6 draw calls total instead of 60+)
    for (let c = 0; c < 3; c++) {
      const arr = accGroup[c]
      if (!arr.length) continue
      if (front) {
        ctx.fillStyle = accentHaloStyles[c]
        ctx.beginPath()
        for (let i = 0; i < arr.length; i += 4) {
          const hr = arr[i + 2] * 3.5
          ctx.moveTo(arr[i] + hr, arr[i + 1])
          ctx.arc(arr[i], arr[i + 1], hr, 0, Math.PI * 2)
        }
        ctx.fill()
      }
      ctx.fillStyle = accentSolidStyles[c]
      ctx.beginPath()
      for (let i = 0; i < arr.length; i += 4) {
        const sr = arr[i + 2] * 1.12
        ctx.moveTo(arr[i] + sr, arr[i + 1])
        ctx.arc(arr[i], arr[i + 1], sr, 0, Math.PI * 2)
      }
      ctx.fill()

      if (front) {
        ctx.fillStyle = 'rgba(255, 255, 255, 0.84)'
        ctx.beginPath()
        for (let i = 0; i < arr.length; i += 4) {
          if (arr[i + 3] <= 0.68) continue
          const cr = arr[i + 2] * 0.44
          ctx.moveTo(arr[i] + cr, arr[i + 1])
          ctx.arc(arr[i], arr[i + 1], cr, 0, Math.PI * 2)
        }
        ctx.fill()

        ctx.strokeStyle = accentGlintStyles[c]
        ctx.lineWidth = 0.75
        ctx.beginPath()
        for (let i = 0; i < arr.length; i += 4) {
          if (arr[i + 3] <= 0.78) continue
          const flare = arr[i + 2] * 2.8
          ctx.moveTo(arr[i] - flare, arr[i + 1])
          ctx.lineTo(arr[i] + flare, arr[i + 1])
          ctx.moveTo(arr[i], arr[i + 1] - flare)
          ctx.lineTo(arr[i], arr[i + 1] + flare)
        }
        ctx.stroke()
      }
    }
  }
}

function drawNucleusRimGlow(t, now) {
  if (!glowSprite) return
  const cx = width * 0.5
  const cy = width >= 1024 ? height * 0.45 : height * 0.35
  const pulse = waves.length > 0 ? getWaveImpulseScalar(cx, cy, now) : 0
  const breath = 0.5 + 0.5 * Math.sin(t * 1.15)
  const rimR = (width >= 1024 ? 110 : 88) * (1 + breath * 0.06 + pulse * 0.16)
  backCtx.drawImage(glowSprite, cx - rimR, cy - rimR, rimR * 2, rimR * 2)
}

function drawClickWaves(now) {
  if (!waves.length) return
  ctx = frontCtx
  for (let i = 0; i < waves.length; i++) {
    const w = waves[i]
    const age = (now - w.born) * 0.001
    if (age <= 0) continue
    const progress = age / 2.2
    if (progress >= 1) continue
    const fade = (1 - progress) * (1 - progress)
    const r = age * 440
    if (r <= 0.5) continue

    ctx.strokeStyle = `rgba(${monoRgb}, ${(fade * (isDark ? 0.56 : 0.42)).toFixed(3)})`
    ctx.lineWidth = 1.45
    ctx.beginPath()
    ctx.arc(w.x, w.y, r, 0, Math.PI * 2)
    ctx.stroke()

    if (r > 26) {
      ctx.strokeStyle = `rgba(${monoRgb}, ${(fade * (isDark ? 0.22 : 0.16)).toFixed(3)})`
      ctx.lineWidth = 0.8
      ctx.beginPath()
      ctx.arc(w.x, w.y, r - 22, 0, Math.PI * 2)
      ctx.stroke()
    }
  }
}

function drawFrame(now) {
  if (!backCtx || !frontCtx || !width || !height) return
  if (!startTime) startTime = now
  const reduced = prefersReducedMotion.value
  const sp = reduced ? 0 : scrollProgressVal
  if (sp >= 0.78) return

  const dt = reduced
    ? 0
    : (lastFrameTime ? Math.min(0.045, Math.max(0.001, (now - lastFrameTime) * 0.001)) : 0.016)
  lastFrameTime = now

  const t = reduced ? 1.8 : (now - startTime) * 0.001
  zoom = 1 + sp * 0.32

  const hasPointer = pointer.tStrength > 0
  const targetNx = hasPointer ? pointer.tnx : Math.sin(t * 0.11) * 0.3
  const targetNy = hasPointer ? pointer.tny : Math.cos(t * 0.083) * 0.2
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

  const frameAlpha = 1 - sp * 0.72
  backCtx.globalAlpha = frameAlpha
  frontCtx.globalAlpha = frameAlpha

  drawStarfield(t)
  drawNucleusRimGlow(t, now)
  drawLattice(t, now)
  drawClickWaves(now)

  backCtx.globalAlpha = 1
  frontCtx.globalAlpha = 1
}

function tick(now) {
  rafId = 0
  if (!isVisible || document.hidden || prefersReducedMotion.value || scrollProgressVal >= 0.78) {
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
  if (!rafId && isVisible && !document.hidden && scrollProgressVal < 0.78) {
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
  // Cap DPR at 1.5 (cuts GPU pixel fill rate by 44% vs 2.0 while staying razor-sharp)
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

function setScrollProgress(val) {
  const prev = scrollProgressVal
  scrollProgressVal = clamp01(Number(val) || 0)
  cachedRect = null
  const el = nucleusWrapRef.value
  if (el) {
    if (scrollProgressVal <= 0) {
      el.style.transform = ''
      el.style.opacity = ''
    } else {
      el.style.transform = `translate3d(0, calc(-50% - ${(scrollProgressVal * 56).toFixed(1)}px), 0) scale(${(1 - scrollProgressVal * 0.08).toFixed(4)})`
      el.style.opacity = String(Math.max(0, 1 - scrollProgressVal * 1.25).toFixed(3))
    }
  }
  // Clean handoff: sleep Hero 3D dual-canvas before AmbientBackground wakes up
  if (scrollProgressVal >= 0.78) {
    stopRaf()
  } else if (prev >= 0.78) {
    ensureRaf()
  }
}

function triggerPulse(clientX, clientY) {
  const rect = getStageRect()
  if (!rect || prefersReducedMotion.value) return
  if (waves.length >= MAX_WAVES) waves.shift()
  waves.push({ x: clientX - rect.left, y: clientY - rect.top, born: performance.now() })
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
  if (nextDark !== isDark || !glowSprite) {
    isDark = nextDark
    rebuildStyleCache()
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
  clearPointer,
  setScrollProgress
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
      { threshold: 0.14 }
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

<style scoped>
.hero-resonance-stage__aura {
  background:
    radial-gradient(ellipse 46% 38% at 50% 45%, rgba(217, 119, 87, 0.045) 0%, rgba(99, 102, 241, 0.032) 48%, transparent 78%);
}

.dark .hero-resonance-stage__aura {
  background:
    radial-gradient(ellipse 46% 38% at 50% 45%, rgba(139, 147, 248, 0.085) 0%, rgba(240, 154, 128, 0.045) 48%, transparent 78%);
}

.hero-resonance-stage__vignette {
  background:
    linear-gradient(to top, rgba(247, 246, 243, 0.65) 0%, rgba(247, 246, 243, 0.10) 26%, transparent 48%);
}

.dark .hero-resonance-stage__vignette {
  background:
    linear-gradient(to top, rgba(12, 12, 14, 0.70) 0%, rgba(12, 12, 14, 0.12) 26%, transparent 48%);
}
</style>
