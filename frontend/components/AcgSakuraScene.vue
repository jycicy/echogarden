<template>
  <div ref="stageRef" class="acg-sakura-scene absolute inset-0 overflow-hidden pointer-events-none select-none">
    <canvas ref="canvasRef" class="block w-full h-full" aria-hidden="true"></canvas>
  </div>
</template>

<script setup>
const stageRef = ref(null)
const canvasRef = ref(null)
const colorMode = useColorMode()
const { prefersReducedMotion } = useReducedMotion()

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

/* ========================================================================
   MINIMALIST SAKURA PETAL CYCLE (Pure, Serene, Zero Visual Clutter)
   - Seamless 15s loop:
     1. Petals drift gently downward with 3D fluttering & sunlit glints
     2. Petals settle softly along the bottom edge into a delicate pink drift
     3. A whisper-soft wind sweeps across with translucent wind ribbons,
        curling the accumulated petals upward into a graceful mid-air swirl
     4. Wind calms and petals slowly float back down to settle again
   - Synchronously repaints on `echogarden:theme-sync` so the 1050ms theme
     ripple sweeps cleanly over the box in 100% visual lockstep
   ======================================================================== */
const MAX_PETALS = 92
const BOKEH_COUNT = 4
const GROUND_BINS = 56
const CYCLE_SECONDS = 15.0

const groundHeight = new Float32Array(GROUND_BINS)
const petals = []
const bokehPetals = []
const windRibbons = []

let manualGustBoost = 0
let manualGustFrontX = -200
let gustWaveActive = false
let gustWaveX = 0
let prevCycleIndex = -1

const pointer = {
  x: -999,
  y: -999,
  vx: 0,
  vy: 0,
  active: false
}

const PETAL_W = 26
const PETAL_H = 20
const BOKEH_SIZE = 44
let petalSprites = []
let bokehSprite = null

function createCanvas(w, h) {
  const c = document.createElement('canvas')
  c.width = w
  c.height = h
  return c
}

function bakeSprites() {
  if (!import.meta.client) return

  const palettes = isDark
    ? [
        ['rgba(255, 236, 244, 0.90)', 'rgba(244, 152, 188, 0.72)', 'rgba(255, 255, 255, 0.42)'],
        ['rgba(255, 218, 234, 0.86)', 'rgba(232, 126, 170, 0.66)', 'rgba(255, 238, 246, 0.34)'],
        ['rgba(255, 246, 250, 0.88)', 'rgba(248, 176, 206, 0.68)', 'rgba(255, 255, 255, 0.48)'],
        ['rgba(244, 204, 228, 0.78)', 'rgba(196, 134, 198, 0.56)', 'rgba(255, 234, 246, 0.30)']
      ]
    : [
        ['rgba(255, 249, 251, 0.96)', 'rgba(252, 162, 192, 0.88)', 'rgba(255, 255, 255, 0.90)'],
        ['rgba(255, 232, 242, 0.94)', 'rgba(244, 132, 170, 0.84)', 'rgba(255, 246, 250, 0.82)'],
        ['rgba(255, 252, 254, 0.96)', 'rgba(253, 184, 208, 0.84)', 'rgba(255, 255, 255, 0.92)'],
        ['rgba(255, 224, 236, 0.90)', 'rgba(238, 118, 162, 0.78)', 'rgba(255, 242, 248, 0.76)']
      ]

  petalSprites = palettes.map(([c0, c1, rim]) => {
    const c = createCanvas(PETAL_W, PETAL_H)
    const g = c.getContext('2d')
    if (!g) return c
    const cx = PETAL_W * 0.5
    const cy = PETAL_H * 0.5
    const grad = g.createLinearGradient(cx - 9, cy - 5, cx + 9, cy + 5)
    grad.addColorStop(0, c0)
    grad.addColorStop(0.55, c0)
    grad.addColorStop(1, c1)

    g.fillStyle = grad
    g.beginPath()
    g.moveTo(cx - 9.5, cy)
    g.bezierCurveTo(cx - 7.5, cy - 7.5, cx + 2, cy - 8.5, cx + 9.5, cy - 3)
    g.lineTo(cx + 6, cy)
    g.lineTo(cx + 9.5, cy + 3)
    g.bezierCurveTo(cx + 2, cy + 8.5, cx - 7.5, cy + 7.5, cx - 9.5, cy)
    g.closePath()
    g.fill()

    g.strokeStyle = rim
    g.lineWidth = 0.75
    g.stroke()
    return c
  })

  bokehSprite = createCanvas(BOKEH_SIZE, BOKEH_SIZE)
  const bg = bokehSprite.getContext('2d')
  if (bg) {
    const h = BOKEH_SIZE * 0.5
    const grad = bg.createRadialGradient(h, h, 2, h, h, h * 0.85)
    if (isDark) {
      grad.addColorStop(0, 'rgba(255, 218, 238, 0.20)')
      grad.addColorStop(0.55, 'rgba(244, 146, 190, 0.09)')
      grad.addColorStop(1, 'rgba(244, 146, 190, 0)')
    } else {
      grad.addColorStop(0, 'rgba(255, 236, 244, 0.44)')
      grad.addColorStop(0.55, 'rgba(252, 166, 196, 0.20)')
      grad.addColorStop(1, 'rgba(252, 166, 196, 0)')
    }
    bg.fillStyle = grad
    bg.beginPath()
    bg.ellipse(h, h, h * 0.82, h * 0.54, 0, 0, Math.PI * 2)
    bg.fill()
  }
}

function applyThemeState(nextDark) {
  if (nextDark !== isDark || !petalSprites.length) {
    isDark = nextDark
    bakeSprites()
  }
}

function syncTheme() {
  if (!import.meta.client) return
  const nextDark = colorMode.value === 'dark' || document.documentElement.classList.contains('dark')
  applyThemeState(nextDark)
}

function handleThemeSync(e) {
  const nextDark = typeof e?.detail?.dark === 'boolean'
    ? e.detail.dark
    : (colorMode.value === 'dark' || document.documentElement.classList.contains('dark'))
  applyThemeState(nextDark)
  drawFrame(performance.now())
}

function groundYAt(x) {
  if (!width || !height) return 0
  const nx = x / Math.max(1, width)
  const contour = Math.sin(nx * Math.PI) * 3.5
  const bin = Math.max(0, Math.min(GROUND_BINS - 1, Math.floor(nx * GROUND_BINS)))
  return height - 4 - contour - groundHeight[bin]
}

function addGroundDrift(x, amount) {
  if (!width) return
  const nx = x / Math.max(1, width)
  const bin = Math.max(0, Math.min(GROUND_BINS - 1, Math.floor(nx * GROUND_BINS)))
  groundHeight[bin] = Math.min(16, groundHeight[bin] + amount)
  if (bin > 0) groundHeight[bin - 1] = Math.min(16, groundHeight[bin - 1] + amount * 0.55)
  if (bin < GROUND_BINS - 1) groundHeight[bin + 1] = Math.min(16, groundHeight[bin + 1] + amount * 0.55)
}

function erodeGroundDrift(x, amount) {
  if (!width) return
  const nx = x / Math.max(1, width)
  const bin = Math.max(0, Math.min(GROUND_BINS - 1, Math.floor(nx * GROUND_BINS)))
  groundHeight[bin] = Math.max(0, groundHeight[bin] - amount)
  if (bin > 0) groundHeight[bin - 1] = Math.max(0, groundHeight[bin - 1] - amount * 0.4)
  if (bin < GROUND_BINS - 1) groundHeight[bin + 1] = Math.max(0, groundHeight[bin + 1] - amount * 0.4)
}

function spawnPetal(p, preSettle = false) {
  const depth = 0.52 + Math.random() * 0.68
  p.depth = depth
  p.size = (0.38 + Math.random() * 0.42) * depth
  p.sprite = (Math.random() * 4) | 0
  p.rot = Math.random() * Math.PI * 2
  p.rotSpeed = (Math.random() - 0.5) * 2.0
  p.flip = Math.random() * Math.PI * 2
  p.flipSpeed = 1.4 + Math.random() * 1.8
  p.swayPhase = Math.random() * Math.PI * 2
  p.swayAmp = 14 + Math.random() * 18
  p.swayFreq = 0.85 + Math.random() * 0.85
  p.alpha = 0.52 + depth * 0.40
  p.settleOffset = Math.random() * 4.5
  p.liftThreshold = 0.16 + Math.random() * 0.56
  p.swirlSpin = (Math.random() > 0.5 ? 1 : -1) * (1.8 + Math.random() * 2.4)
  p.swirlAge = 0

  if (preSettle) {
    p.x = width * (0.04 + Math.random() * 0.92)
    addGroundDrift(p.x, 0.34)
    p.y = groundYAt(p.x) + p.settleOffset * 0.5 - 1.2
    p.vx = 0
    p.vy = 0
    p.state = 'settled'
    p.rot = (Math.random() - 0.5) * 0.5
    p.flip = 0.22 + Math.random() * 0.32
    return
  }

  p.state = 'falling'
  p.x = width * (0.08 + Math.random() * 1.04)
  p.y = -10 - Math.random() * 34
  p.vx = -10 - Math.random() * 16
  p.vy = 15 + Math.random() * 17 * depth
}

function initScene() {
  petals.length = 0
  groundHeight.fill(0)
  for (let i = 0; i < MAX_PETALS; i++) {
    const p = {}
    if (i < Math.floor(MAX_PETALS * 0.42)) {
      spawnPetal(p, true)
    } else {
      spawnPetal(p, false)
      p.y = Math.random() * (height * 0.86)
      p.x = Math.random() * width
    }
    petals.push(p)
  }

  bokehPetals.length = 0
  for (let i = 0; i < BOKEH_COUNT; i++) {
    bokehPetals.push({
      x: Math.random() * width,
      y: Math.random() * height,
      scale: 0.68 + Math.random() * 0.58,
      rot: Math.random() * Math.PI * 2,
      rotSpeed: (Math.random() - 0.5) * 0.75,
      vx: -20 - Math.random() * 18,
      vy: 12 + Math.random() * 12,
      phase: Math.random() * Math.PI * 2
    })
  }
}

function spawnWindRibbons() {
  windRibbons.length = 0
  const count = width < 640 ? 2 : 3
  for (let i = 0; i < count; i++) {
    windRibbons.push({
      progress: -i * 0.24,
      yFrac: 0.42 + i * 0.20 + (Math.random() - 0.5) * 0.04,
      amp: 13 + i * 5,
      freq: 0.010 + i * 0.002,
      len: 185 + i * 45,
      speed: 0.44 + i * 0.06,
      curlDir: i % 2 === 0 ? -1 : 1
    })
  }
}

function drawGroundDrift() {
  ctx.save()
  const grad = ctx.createLinearGradient(0, height - 24, 0, height)
  if (isDark) {
    grad.addColorStop(0, 'rgba(244, 156, 192, 0.04)')
    grad.addColorStop(0.5, 'rgba(244, 148, 184, 0.16)')
    grad.addColorStop(1, 'rgba(255, 206, 228, 0.26)')
  } else {
    grad.addColorStop(0, 'rgba(255, 224, 236, 0.10)')
    grad.addColorStop(0.5, 'rgba(252, 180, 206, 0.26)')
    grad.addColorStop(1, 'rgba(246, 152, 186, 0.38)')
  }

  ctx.fillStyle = grad
  ctx.beginPath()
  ctx.moveTo(0, height)
  for (let b = 0; b < GROUND_BINS; b++) {
    const x = (b / (GROUND_BINS - 1)) * width
    ctx.lineTo(x, groundYAt(x))
  }
  ctx.lineTo(width, height)
  ctx.closePath()
  ctx.fill()

  // Delicate hairline sheen along the crest of the settled petal bank
  ctx.strokeStyle = isDark ? 'rgba(255, 228, 240, 0.20)' : 'rgba(255, 255, 255, 0.72)'
  ctx.lineWidth = 0.9
  ctx.beginPath()
  for (let b = 0; b < GROUND_BINS; b++) {
    const x = (b / (GROUND_BINS - 1)) * width
    const y = groundYAt(x)
    if (b === 0) ctx.moveTo(x, y)
    else ctx.lineTo(x, y)
  }
  ctx.stroke()
  ctx.restore()
}

function drawWindRibbons(dt) {
  if (!windRibbons.length) return
  ctx.save()
  ctx.lineCap = 'round'
  for (let i = windRibbons.length - 1; i >= 0; i--) {
    const r = windRibbons[i]
    r.progress += dt * r.speed
    if (r.progress > 1.35) {
      windRibbons.splice(i, 1)
      continue
    }
    if (r.progress < 0) continue

    const headX = width * (1.06 - r.progress * 1.22)
    const tailX = headX + r.len
    const fade = Math.sin(Math.min(1, r.progress / 1.15) * Math.PI)
    const alpha = Math.max(0, fade * (isDark ? 0.26 : 0.38))
    const baseY = height * r.yFrac

    const grad = ctx.createLinearGradient(headX, baseY, tailX, baseY)
    const col = isDark ? '255, 228, 240' : '244, 140, 178'
    grad.addColorStop(0, `rgba(${col}, 0)`)
    grad.addColorStop(0.28, `rgba(${col}, ${alpha.toFixed(3)})`)
    grad.addColorStop(0.72, `rgba(${col}, ${(alpha * 0.50).toFixed(3)})`)
    grad.addColorStop(1, `rgba(${col}, 0)`)

    ctx.strokeStyle = grad
    ctx.lineWidth = 1.4
    ctx.beginPath()
    const segs = 20
    for (let s = 0; s <= segs; s++) {
      const f = s / segs
      const x = headX + (tailX - headX) * f
      const y = baseY + Math.sin(x * r.freq + r.progress * 6.0) * r.amp * (0.35 + 0.65 * f) - (1 - f) * 12
      if (s === 0) ctx.moveTo(x, y)
      else ctx.lineTo(x, y)
    }
    ctx.stroke()

    const curlX = headX + r.len * 0.16
    const curlY = baseY + Math.sin(curlX * r.freq + r.progress * 6.0) * r.amp * 0.45 - 10
    ctx.strokeStyle = `rgba(${col}, ${(alpha * 0.62).toFixed(3)})`
    ctx.lineWidth = 1.0
    ctx.beginPath()
    for (let a = 0; a <= 12; a++) {
      const ang = a * 0.36
      const rad = (1 - a / 12) * 10
      const sx = curlX + Math.cos(ang) * rad
      const sy = curlY + Math.sin(ang) * rad * r.curlDir
      if (a === 0) ctx.moveTo(sx, sy)
      else ctx.lineTo(sx, sy)
    }
    ctx.stroke()
  }
  ctx.restore()
}

function drawBokehForeground(t, dt, windStrength) {
  if (!bokehSprite) return
  for (let i = 0; i < bokehPetals.length; i++) {
    const b = bokehPetals[i]
    if (dt > 0) {
      b.x += (b.vx - windStrength * 135) * dt
      b.y += (b.vy + Math.sin(t * 1.1 + b.phase) * 9 - windStrength * 20) * dt
      b.rot += b.rotSpeed * dt
      if (b.x < -50 || b.y > height + 50 || b.y < -60) {
        b.x = width + 20 + Math.random() * 60
        b.y = Math.random() * height * 0.72
      }
    }
    const sz = BOKEH_SIZE * b.scale
    ctx.save()
    ctx.translate(b.x, b.y)
    ctx.rotate(b.rot)
    ctx.drawImage(bokehSprite, -sz * 0.5, -sz * 0.5, sz, sz)
    ctx.restore()
  }
}

function drawFrame(now) {
  if (!ctx || !width || !height) return
  if (!startTime) startTime = now
  const reduced = prefersReducedMotion.value
  const dt = reduced
    ? 0
    : (lastFrameTime ? Math.min(0.045, Math.max(0.001, (now - lastFrameTime) * 0.001)) : 0.016)
  lastFrameTime = now
  const t = reduced ? 2.5 : (now - startTime) * 0.001

  const cycleIndex = Math.floor(t / CYCLE_SECONDS)
  const cyclePhase = t % CYCLE_SECONDS
  let autoGust = 0

  if (!reduced && cyclePhase >= 8.5 && cyclePhase <= 12.2) {
    const p = (cyclePhase - 8.5) / 3.7
    autoGust = Math.sin(p * Math.PI)
    autoGust = autoGust * autoGust
    if (prevCycleIndex !== cycleIndex) {
      prevCycleIndex = cycleIndex
      gustWaveActive = true
      gustWaveX = width + 40
      spawnWindRibbons()
    }
  } else if (cyclePhase < 8.5) {
    gustWaveActive = false
  }

  if (manualGustBoost > 0.005) {
    manualGustBoost = Math.max(0, manualGustBoost - dt * 0.52)
    manualGustFrontX -= dt * 380
  } else {
    manualGustBoost = 0
  }

  if (gustWaveActive) {
    gustWaveX -= dt * 300
    if (gustWaveX < -160) gustWaveActive = false
  }

  const windStrength = Math.min(1.2, autoGust + manualGustBoost)
  const activeFrontX = manualGustBoost > autoGust ? manualGustFrontX : (gustWaveActive ? gustWaveX : -9999)

  if (dt > 0 && windStrength > 0.14) {
    const erode = dt * windStrength * 2.0
    for (let b = 0; b < GROUND_BINS; b++) {
      if (groundHeight[b] > 0) groundHeight[b] = Math.max(0, groundHeight[b] - erode)
    }
  }

  const canvas = canvasRef.value
  ctx.setTransform(1, 0, 0, 1, 0, 0)
  ctx.clearRect(0, 0, canvas.width, canvas.height)
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  drawGroundDrift()

  for (let i = 0; i < petals.length; i++) {
    const p = petals[i]
    const gy = groundYAt(p.x)

    if (!reduced && dt > 0) {
      if (p.state === 'settled') {
        const nearWave = activeFrontX > -9000 && Math.abs(p.x - activeFrontX) < 135
        if (windStrength > 0.16 && (nearWave || windStrength > p.liftThreshold)) {
          p.state = 'swirling'
          p.swirlAge = 0
          const power = Math.max(0.6, windStrength)
          p.vx = -(28 + Math.random() * 64) * power
          p.vy = -(72 + Math.random() * 94) * power
          p.rotSpeed = (Math.random() - 0.5) * 6.4
          p.flipSpeed = 3.2 + Math.random() * 2.8
          erodeGroundDrift(p.x, 0.42)
        } else if (pointer.active) {
          const dx = p.x - pointer.x
          const dy = p.y - pointer.y
          if (dx * dx + dy * dy < 72 * 72) {
            p.state = 'swirling'
            p.swirlAge = 0
            p.vx = (dx >= 0 ? 1 : -1) * (18 + Math.random() * 34) + pointer.vx * 0.14
            p.vy = -(48 + Math.random() * 58)
            p.rotSpeed = (Math.random() - 0.5) * 5.2
            erodeGroundDrift(p.x, 0.32)
          }
        } else {
          const targetY = gy + p.settleOffset * 0.45 - 1
          p.y += (targetY - p.y) * Math.min(1, dt * 6)
        }
      } else {
        if (p.state === 'swirling') {
          p.swirlAge += dt
          const curl = Math.sin(p.swirlAge * p.swirlSpin + p.swayPhase)
          const targetVx = -16 - windStrength * 66 + curl * 40
          p.vx += (targetVx - p.vx) * Math.min(1, dt * 1.9)
          const gravity = 44 * p.depth
          const updraft = windStrength * (36 + Math.cos(p.swirlAge * 3.2 + p.swayPhase) * 18)
          p.vy += (gravity - updraft) * dt
          if (p.y < height * 0.14 && p.vy < 0) p.vy *= 0.88
          if (p.vy > 10 && windStrength < 0.28) {
            p.state = 'falling'
            p.rotSpeed *= 0.48
            p.flipSpeed = 1.6 + Math.random() * 1.4
          }
        } else {
          const sway = Math.sin(t * p.swayFreq + p.swayPhase) * p.swayAmp
          const targetVx = -12 - windStrength * (90 + p.depth * 30) + sway
          p.vx += (targetVx - p.vx) * Math.min(1, dt * 2.5)
          const gravity = 25 * p.depth
          const gustLift = windStrength * (20 + Math.sin(t * 3 + p.swayPhase) * 15)
          p.vy += (gravity - gustLift) * dt
        }

        if (p.vy > 44 * p.depth) p.vy = 44 * p.depth
        if (p.vy < -130) p.vy = -130

        if (pointer.active) {
          const dx = p.x - pointer.x
          const dy = p.y - pointer.y
          const dSq = dx * dx + dy * dy
          if (dSq < 92 * 92 && dSq > 1) {
            const d = Math.sqrt(dSq)
            const k = 1 - d / 92
            p.vx += ((dx / d) * 80 + pointer.vx * 0.16) * k * dt
            p.vy += ((dy / d) * 56 - 24) * k * dt
          }
        }

        p.x += p.vx * dt
        p.y += p.vy * dt
        p.rot += p.rotSpeed * dt
        p.flip += p.flipSpeed * dt

        if (p.y >= gy && p.vy > 0 && windStrength < 0.38) {
          p.y = gy + p.settleOffset * 0.45 - 1
          p.vx = 0
          p.vy = 0
          p.state = 'settled'
          p.rot = (Math.random() - 0.5) * 0.5
          p.flip = 0.20 + Math.random() * 0.32
          addGroundDrift(p.x, 0.40)
        } else if (p.x < -34 || p.y < -65 || p.y > height + 30) {
          spawnPetal(p, false)
        }
      }
    }

    const sprite = petalSprites[p.sprite]
    if (!sprite) continue
    const cosFlip = Math.abs(Math.cos(p.flip))
    const flipScale = p.state === 'settled' ? 0.50 : (0.26 + 0.74 * cosFlip)
    const drawW = PETAL_W * p.size
    const drawH = PETAL_H * p.size * flipScale

    ctx.save()
    ctx.globalAlpha = p.state === 'settled' ? p.alpha * 0.88 : p.alpha
    ctx.translate(p.x, p.y)
    ctx.rotate(p.rot)
    ctx.drawImage(sprite, -drawW * 0.5, -drawH * 0.5, drawW, drawH)

    if (p.state !== 'settled' && p.depth > 0.96 && cosFlip > 0.96) {
      ctx.fillStyle = isDark ? 'rgba(255, 246, 254, 0.65)' : 'rgba(255, 255, 255, 0.85)'
      ctx.fillRect(-0.55, -3.8, 1.1, 7.6)
      ctx.fillRect(-3.8, -0.55, 7.6, 1.1)
    }
    ctx.restore()
  }

  drawWindRibbons(dt)
  drawBokehForeground(t, dt, windStrength)
}

function tick(now) {
  rafId = 0
  if (!isVisible || document.hidden || prefersReducedMotion.value) return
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
  const canvas = canvasRef.value
  if (!stage || !canvas || !ctx) return
  const rect = stage.getBoundingClientRect()
  cachedRect = rect
  cachedRectTs = performance.now()
  const nextW = Math.max(1, Math.round(rect.width))
  const nextH = Math.max(1, Math.round(rect.height))
  if (nextW === width && nextH === height) return
  width = nextW
  height = nextH
  dpr = Math.min(window.devicePixelRatio || 1, 1.5)
  canvas.width = Math.floor(width * dpr)
  canvas.height = Math.floor(height * dpr)
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  if (!petals.length) initScene()
  drawFrame(performance.now())
}

function triggerGust(clientX) {
  if (prefersReducedMotion.value) return
  const rect = getStageRect()
  manualGustBoost = 1.02
  manualGustFrontX = typeof clientX === 'number' && rect
    ? Math.max(width * 0.40, clientX - rect.left + 110)
    : width + 40
  spawnWindRibbons()
  ensureRaf()
}

function updatePointer(clientX, clientY) {
  const rect = getStageRect()
  if (!rect) return
  const nx = clientX - rect.left
  const ny = clientY - rect.top
  if (pointer.active) {
    pointer.vx = Math.max(-450, Math.min(450, (nx - pointer.x) * 28))
    pointer.vy = Math.max(-450, Math.min(450, (ny - pointer.y) * 28))
  } else {
    pointer.vx = 0
    pointer.vy = 0
  }
  pointer.x = nx
  pointer.y = ny
  pointer.active = true
}

function clearPointer() {
  pointer.active = false
  pointer.vx = 0
  pointer.vy = 0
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
  triggerGust,
  updatePointer,
  clearPointer
})

onMounted(() => {
  if (!import.meta.client) return
  const canvas = canvasRef.value
  if (!canvas) return
  ctx = canvas.getContext('2d', { alpha: true })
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
