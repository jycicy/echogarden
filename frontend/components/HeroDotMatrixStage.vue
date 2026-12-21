<template>
  <div ref="rootRef" class="hero-matrix-stage absolute inset-0 pointer-events-none select-none overflow-hidden" aria-hidden="true">
    <!-- Feathered veil to prevent Moiré clash with AmbientBackground dot field -->
    <div class="hero-stage__veil absolute inset-0"></div>
    <!-- Full-bleed edge-to-edge optical LED matrix canvas -->
    <canvas ref="canvasRef" class="absolute inset-0 w-full h-full block"></canvas>
  </div>
</template>

<script setup>
const props = defineProps({
  modelValue: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['update:modelValue'])

const PITCH = 11
const MORPH_DURATION = 1050
const CYCLE_INTERVAL = 4600
const SHOCKWAVE_DURATION = 950
const SPRITE_SIZE = 36

const TOTEM_COUNT = 4

const rootRef = ref(null)
const canvasRef = ref(null)
const { prefersReducedMotion } = useReducedMotion()
const colorMode = useColorMode()

let ctx = null
let dpr = 1
let width = 0
let height = 0
let cols = 0
let rows = 0
let usableRows = 0
let offsetX = 0
let offsetY = 0
let poolSize = 720
let latticeCanvas = null

let isDark = false
let isVisible = true
let rafId = null
let cycleTimer = null
let resizeObserver = null
let visibilityObserver = null
let themeObserver = null

let pointerTarget = { x: -9999, y: -9999, active: false }
let pointerSmooth = { x: -9999, y: -9999 }

let morphStart = 0
let isMorphing = false
let shockwaveStart = -9999
let currentIdx = props.modelValue % TOTEM_COUNT
let particles = []
let normalizedShapes = []

let spritePrimary = null

function createLedSprite(stops) {
  const off = document.createElement('canvas')
  off.width = SPRITE_SIZE
  off.height = SPRITE_SIZE
  const octx = off.getContext('2d')
  const r = SPRITE_SIZE / 2
  const grad = octx.createRadialGradient(r, r, 0, r, r, r)
  for (const [offset, color] of stops) {
    grad.addColorStop(offset, color)
  }
  octx.fillStyle = grad
  octx.fillRect(0, 0, SPRITE_SIZE, SPRITE_SIZE)
  return off
}

function buildSprites() {
  if (!import.meta.client) return
  if (isDark) {
    spritePrimary = createLedSprite([
      [0, 'rgba(244, 243, 239, 0.96)'],
      [0.24, 'rgba(244, 243, 239, 0.86)'],
      [0.45, 'rgba(244, 243, 239, 0.32)'],
      [0.74, 'rgba(244, 243, 239, 0.08)'],
      [1, 'rgba(244, 243, 239, 0)']
    ])
  } else {
    spritePrimary = createLedSprite([
      [0, 'rgba(18, 18, 17, 0.94)'],
      [0.24, 'rgba(18, 18, 17, 0.84)'],
      [0.45, 'rgba(18, 18, 17, 0.28)'],
      [0.74, 'rgba(18, 18, 17, 0.07)'],
      [1, 'rgba(18, 18, 17, 0)']
    ])
  }
}

function distSqToSegment(px, py, x1, y1, x2, y2) {
  const dx = x2 - x1
  const dy = y2 - y1
  const l2 = dx * dx + dy * dy
  if (l2 === 0) return (px - x1) * (px - x1) + (py - y1) * (py - y1)
  let t = ((px - x1) * dx + (py - y1) * dy) / l2
  if (t < 0) t = 0
  else if (t > 1) t = 1
  const qx = x1 + t * dx
  const qy = y1 + t * dy
  return (px - qx) * (px - qx) + (py - qy) * (py - qy)
}

function sampleCubic(p0, p1, p2, p3, steps = 24) {
  const pts = []
  for (let i = 0; i <= steps; i++) {
    const t = i / steps
    const u = 1 - t
    pts.push([
      u * u * u * p0[0] + 3 * u * u * t * p1[0] + 3 * u * t * t * p2[0] + t * t * t * p3[0],
      u * u * u * p0[1] + 3 * u * u * t * p1[1] + 3 * u * t * t * p2[1] + t * t * t * p3[1]
    ])
  }
  return pts
}

function sampleChain(segs, steps = 24) {
  const out = []
  for (const seg of segs) {
    const pts = sampleCubic(seg[0], seg[1], seg[2], seg[3], steps)
    for (let i = out.length ? 1 : 0; i < pts.length; i++) {
      out.push(pts[i])
    }
  }
  return out
}

function buildShapePoints(idx, cx, cy, S, isDesktop) {
  const rawPts = []
  const seen = new Uint8Array(cols * rows)
  const addCell = (ci, ri) => {
    if (ci < 0 || ci >= cols || ri < 0 || ri >= rows) return
    const flat = ri * cols + ci
    if (seen[flat]) return
    seen[flat] = 1
    rawPts.push({ c: ci, r: ri, tone: null })
  }
  const rasterSeg = (x1, y1, x2, y2, th) => {
    const thSq = th * th
    const cMin = Math.max(0, Math.ceil((x1 < x2 ? x1 : x2) - th))
    const cMax = Math.min(cols - 1, Math.floor((x1 > x2 ? x1 : x2) + th))
    const rMin = Math.max(0, Math.ceil((y1 < y2 ? y1 : y2) - th))
    const rMax = Math.min(rows - 1, Math.floor((y1 > y2 ? y1 : y2) + th))
    for (let r = rMin; r <= rMax; r++) {
      for (let c = cMin; c <= cMax; c++) {
        if (distSqToSegment(c, r, x1, y1, x2, y2) <= thSq) {
          addCell(c, r)
        }
      }
    }
  }
  const rasterPolyline = (pts, th) => {
    for (let i = 0; i < pts.length - 1; i++) {
      rasterSeg(pts[i][0], pts[i][1], pts[i + 1][0], pts[i + 1][1], th)
    }
  }
  const rasterDisk = (dcx, dcy, rad) => {
    const rSq = rad * rad
    const cMin = Math.max(0, Math.ceil(dcx - rad))
    const cMax = Math.min(cols - 1, Math.floor(dcx + rad))
    const rMin = Math.max(0, Math.ceil(dcy - rad))
    const rMax = Math.min(rows - 1, Math.floor(dcy + rad))
    for (let r = rMin; r <= rMax; r++) {
      for (let c = cMin; c <= cMax; c++) {
        if ((c - dcx) * (c - dcx) + (r - dcy) * (r - dcy) <= rSq) {
          addCell(c, r)
        }
      }
    }
  }

  const wingX = (isDesktop ? 1.18 : 0.84) * S
  const xL = cx - wingX
  const xR = cx + wingX

  if (idx === 0) {
    // 01 · HELLO — Flowing Apple-inspired rounded cursive handwritten "hello"
    const curves = [
      // h: curved lead-in -> airy open ascender loop -> baseline stem
      [[3.5, 22.5], [10.0, 18.8], [18.2, 10.6], [16.8, 4.4]],
      [[16.8, 4.4], [15.4, -0.4], [10.0, 3.2], [9.2, 17.0]],
      [[9.2, 17.0], [8.8, 24.0], [8.4, 29.0], [8.2, 32.2]],
      // h: rounded shoulder arch & gentle valley toward e
      [[8.2, 32.2], [9.2, 23.0], [14.6, 17.6], [19.4, 18.2]],
      [[19.4, 18.2], [23.8, 18.8], [19.8, 32.0], [26.8, 32.2]],
      // e: smooth climb into bright bubbly loop -> open rounded bowl
      [[26.8, 32.2], [32.8, 32.4], [41.6, 26.8], [40.2, 21.4]],
      [[40.2, 21.4], [38.9, 16.8], [29.8, 18.0], [29.4, 25.8]],
      [[29.4, 25.8], [29.0, 32.8], [38.2, 34.0], [45.0, 27.6]],
      // l (1): soaring forward-slanted loop -> soft rounded baseline swing
      [[45.0, 27.6], [51.0, 21.8], [59.8, 10.8], [57.2, 4.2]],
      [[57.2, 4.2], [55.0, -0.4], [49.4, 4.8], [48.2, 24.6]],
      [[48.2, 24.6], [47.6, 33.4], [55.8, 34.2], [62.4, 27.6]],
      // l (2): twin soaring loop -> gentle entry toward o
      [[62.4, 27.6], [68.4, 21.8], [77.2, 10.8], [74.6, 4.2]],
      [[74.6, 4.2], [72.4, -0.4], [66.8, 4.8], [65.6, 24.6]],
      [[65.6, 24.6], [65.0, 33.4], [73.4, 34.0], [79.8, 25.8]],
      // o: clean open round oval + airy right smile exit tail
      [[79.8, 25.8], [78.6, 33.8], [91.6, 34.8], [93.2, 26.2]],
      [[93.2, 26.2], [94.8, 18.2], [83.2, 16.2], [80.0, 23.8]],
      [[80.0, 23.8], [80.0, 22.8], [86.0, 20.6], [91.2, 21.6]],
      [[91.2, 21.6], [96.0, 22.6], [99.8, 21.8], [103.0, 18.6]]
    ]

    const sampled = sampleChain(curves, 24)
    const effRows = usableRows || rows
    const K = Math.min((cols * (isDesktop ? 0.78 : 0.90)) / 99.5, (effRows * 0.56) / 34.0)
    const th = Math.max(0.74, Math.min(0.95, K * 0.98))
    const mapped = sampled.map(([nx, ny]) => [cx + (nx - 53.25) * K, cy + (ny - 17.5) * K])
    rasterPolyline(mapped, th)
  } else if (idx === 1) {
    // 02 · CODE — Single monumental </> framing the Hero
    const H = 0.70 * S
    const W = 0.50 * S
    const slashX = 0.22 * S
    const slashY = 0.80 * S

    rasterSeg(xL - W * 0.5, cy, xL + W * 0.5, cy - H, 0.94)
    rasterSeg(xL - W * 0.5, cy, xL + W * 0.5, cy + H, 0.94)
    rasterSeg(xR + W * 0.5, cy, xR - W * 0.5, cy - H, 0.94)
    rasterSeg(xR + W * 0.5, cy, xR - W * 0.5, cy + H, 0.94)
    rasterSeg(cx - slashX, cy + slashY, cx + slashX, cy - slashY, 0.86)
  } else if (idx === 2) {
    // 03 · PAPER — True origami paper plane with collinear rear wing edges & arched breeze trail
    const P = (isDesktop ? 1.05 : 0.78) * S
    const N = [cx + 1.38 * P, cy - 0.62 * P]
    const WL = [cx - 0.88 * P, cy - 0.24 * P]
    const WR = [cx + 0.66 * P, cy + 0.58 * P]
    const F1 = [WL[0] + (WR[0] - WL[0]) * 0.32, WL[1] + (WR[1] - WL[1]) * 0.32]
    const F2 = [WL[0] + (WR[0] - WL[0]) * 0.54, WL[1] + (WR[1] - WL[1]) * 0.54]
    const K = [cx - 0.30 * P, cy + 0.52 * P]

    const planeEdges = [
      [N, WL], [WL, F1], [N, F1], [F1, K],
      [K, F2], [N, F2], [F2, WR], [N, WR]
    ]
    const trailEdges = [
      [[cx - 1.56 * P, cy + 0.68 * P], [cx - 1.34 * P, cy + 0.62 * P]],
      [[cx - 1.20 * P, cy + 0.58 * P], [cx - 1.00 * P, cy + 0.51 * P]],
      [[cx - 0.86 * P, cy + 0.46 * P], [cx - 0.68 * P, cy + 0.39 * P]],
      [[cx - 0.56 * P, cy + 0.35 * P], [cx - 0.44 * P, cy + 0.30 * P]]
    ]

    for (let i = 0; i < planeEdges.length; i++) {
      const [a, b] = planeEdges[i]
      rasterSeg(a[0], a[1], b[0], b[1], 0.84)
    }
    for (let i = 0; i < trailEdges.length; i++) {
      const [a, b] = trailEdges[i]
      rasterSeg(a[0], a[1], b[0], b[1], 0.76)
    }
  } else {
    // 04 · NAME — Flowing rounded cursive handwritten "Jycicy" matching "hello"
    const strokes = [
      // Capital J: airy cursive upper loop -> ~10deg slanted stem -> open lower descender loop -> ligature into y1
      sampleChain([
        [[16.4, 17.6], [6.2, 15.6], [6.4, 3.8], [15.2, 3.6]],
        [[15.2, 3.6], [19.2, 3.5], [18.4, 9.6], [16.8, 18.0]],
        [[16.8, 18.0], [15.4, 25.4], [14.0, 31.8], [12.8, 36.6]],
        [[12.8, 36.6], [11.2, 42.4], [5.2, 42.2], [5.6, 37.0]],
        [[5.6, 37.0], [6.0, 32.8], [17.4, 30.8], [22.4, 18.2]]
      ]),
      // y1: rounded u-bowl
      sampleChain([
        [[22.4, 18.2], [21.0, 24.4], [21.2, 29.0], [25.8, 29.0]],
        [[25.8, 29.0], [29.8, 29.0], [32.6, 23.0], [33.8, 17.4]]
      ]),
      // y1: right stem -> open descender loop -> clean low crossing into c1 waist
      sampleChain([
        [[33.8, 17.4], [32.4, 24.8], [30.8, 31.8], [29.2, 36.8]],
        [[29.2, 36.8], [27.4, 42.4], [21.6, 42.2], [22.0, 37.2]],
        [[22.0, 37.2], [22.4, 33.2], [33.2, 31.0], [39.6, 23.6]]
      ]),
      // c1: open rounded cursive c -> connector climbing into i peak
      sampleChain([
        [[48.8, 19.8], [47.0, 16.2], [40.6, 16.4], [39.6, 23.6]],
        [[39.6, 23.6], [38.6, 30.0], [45.8, 31.0], [51.6, 25.8]],
        [[51.6, 25.8], [54.4, 23.2], [56.4, 20.2], [57.8, 17.4]]
      ]),
      // i: slanted stem -> rounded baseline smile into c2 waist
      sampleChain([
        [[57.8, 17.4], [56.4, 23.6], [55.6, 29.6], [59.4, 29.6]],
        [[59.4, 29.6], [62.4, 29.6], [64.6, 26.8], [66.4, 23.6]]
      ]),
      // c2: twin open rounded cursive c -> connector into y2 top-left
      sampleChain([
        [[75.6, 19.8], [73.8, 16.2], [67.4, 16.4], [66.4, 23.6]],
        [[66.4, 23.6], [65.4, 30.0], [72.6, 31.0], [78.4, 25.6]],
        [[78.4, 25.6], [80.6, 23.4], [82.0, 20.4], [83.2, 17.8]]
      ]),
      // y2: rounded u-bowl
      sampleChain([
        [[83.2, 17.8], [81.8, 24.4], [82.0, 29.0], [86.6, 29.0]],
        [[86.6, 29.0], [90.6, 29.0], [93.4, 23.0], [94.6, 17.4]]
      ]),
      // y2: right stem -> open descender loop -> airy upward smile exit tail
      sampleChain([
        [[94.6, 17.4], [93.2, 24.8], [91.6, 31.8], [90.0, 36.8]],
        [[90.0, 36.8], [88.2, 42.4], [82.4, 42.2], [82.8, 37.2]],
        [[82.8, 37.2], [83.2, 33.0], [95.0, 30.2], [103.2, 21.8]]
      ])
    ]

    const effRows = usableRows || rows
    const K = Math.min((cols * (isDesktop ? 0.80 : 0.90)) / 99.0, (effRows * 0.62) / 39.5)
    const th = Math.max(0.74, Math.min(0.94, K * 0.96))
    const mapPt = ([nx, ny]) => [cx + (nx - 54.2) * K, cy + (ny - 22.8) * K]
    const mappedStrokes = strokes.map((s) => s.map(mapPt))
    const [dotX, dotY] = mapPt([59.0, 11.4])
    const dotR = Math.max(1.18, th * 1.45)

    rasterDisk(dotX, dotY, dotR)
    for (let sIdx = 0; sIdx < mappedStrokes.length; sIdx++) {
      rasterPolyline(mappedStrokes[sIdx], th)
    }
  }

  // Fallback safety if viewport is extremely tiny
  if (rawPts.length === 0) {
    rawPts.push({ c: Math.round(cx), r: Math.round(cy), tone: null })
  }

  // Precompute polar sort keys once for fast, strictly transitive sorting
  for (let i = 0; i < rawPts.length; i++) {
    const pt = rawPts[i]
    pt.angKey = Math.round(Math.atan2(pt.r - cy, pt.c - cx) * 125)
    pt.distSq = (pt.c - cx) * (pt.c - cx) + (pt.r - cy) * (pt.r - cy)
  }
  rawPts.sort((a, b) => (a.angKey - b.angKey) || (a.distSq - b.distSq))

  // Build poolSize entries with ghost flag to prevent double-stacked blotches
  const result = []
  if (rawPts.length >= poolSize) {
    for (let i = 0; i < poolSize; i++) {
      const pick = Math.floor((i * rawPts.length) / poolSize)
      result.push({ c: rawPts[pick].c, r: rawPts[pick].r, ghost: false, tone: rawPts[pick].tone, angKey: rawPts[pick].angKey })
    }
  } else {
    for (let i = 0; i < rawPts.length; i++) {
      result.push({ c: rawPts[i].c, r: rawPts[i].r, ghost: false, tone: rawPts[i].tone, angKey: rawPts[i].angKey })
    }
    for (let i = rawPts.length; i < poolSize; i++) {
      const pair = rawPts[i % rawPts.length]
      result.push({ c: pair.c, r: pair.r, ghost: true, tone: null, angKey: pair.angKey })
    }
    result.sort((a, b) => (a.angKey - b.angKey) || (Number(a.ghost) - Number(b.ghost)))
  }
  return result
}

function cellToXY(c, r) {
  return [offsetX + c * PITCH + PITCH * 0.5, offsetY + r * PITCH + PITCH * 0.5]
}

function getNavClearance() {
  return width >= 768 ? 76 : 68
}

function getOpticalCenterY() {
  const navClearance = getNavClearance()
  return navClearance + (height - navClearance) * 0.45
}

function rebuildGeometry() {
  if (!width || !height) return
  const isDesktop = width >= 768
  cols = Math.max(24, Math.floor(width / PITCH))
  rows = Math.max(20, Math.floor(height / PITCH))
  usableRows = Math.max(18, Math.floor((height - getNavClearance()) / PITCH))
  offsetX = (width - cols * PITCH) * 0.5
  offsetY = (height - rows * PITCH) * 0.5
  poolSize = isDesktop ? 720 : 400

  const cx = (cols - 1) / 2
  const centerY = getOpticalCenterY()
  const cy = (centerY - offsetY - PITCH * 0.5) / PITCH
  const S = isDesktop ? Math.min(cols * 0.34, usableRows * 0.42) : Math.min(cols * 0.38, usableRows * 0.36)

  normalizedShapes = []
  for (let i = 0; i < TOTEM_COUNT; i++) {
    normalizedShapes.push(buildShapePoints(i, cx, cy, S, isDesktop))
  }

  const shape = normalizedShapes[currentIdx] || normalizedShapes[0]
  particles = shape.map((pt, i) => {
    const [x, y] = cellToXY(pt.c, pt.r)
    const accentRoll = i % 13 === 0 ? 'coral' : (i % 13 === 6 ? 'indigo' : 'primary')
    return {
      x,
      y,
      sx: x,
      sy: y,
      tx: x,
      ty: y,
      startGhost: pt.ghost,
      targetGhost: pt.ghost,
      targetTone: pt.tone || null,
      delay: (i / poolSize) * 0.25,
      arcSign: i % 2 === 0 ? 1 : -1,
      phase: (i * 0.37) % (Math.PI * 2),
      kind: accentRoll
    }
  })
}

function smoothstep(edge0, edge1, x) {
  const t = Math.max(0, Math.min(1, (x - edge0) / (edge1 - edge0)))
  return t * t * (3 - 2 * t)
}

function easeInOutQuint(t) {
  return t < 0.5 ? 16 * t * t * t * t * t : 1 - Math.pow(-2 * t + 2, 5) / 2
}

function morphTo(idx, emitChange = true) {
  const next = ((idx % TOTEM_COUNT) + TOTEM_COUNT) % TOTEM_COUNT
  currentIdx = next
  if (emitChange && props.modelValue !== next) {
    emit('update:modelValue', next)
  }
  const target = normalizedShapes[next]
  if (!target || !particles.length) return

  if (prefersReducedMotion.value) {
    for (let i = 0; i < particles.length; i++) {
      const pt = target[i]
      const [tx, ty] = cellToXY(pt.c, pt.r)
      particles[i].x = tx
      particles[i].y = ty
      particles[i].sx = tx
      particles[i].sy = ty
      particles[i].tx = tx
      particles[i].ty = ty
      particles[i].startGhost = pt.ghost
      particles[i].targetGhost = pt.ghost
      particles[i].targetTone = pt.tone || null
    }
    isMorphing = false
    drawFrame(performance.now())
    return
  }

  for (let i = 0; i < particles.length; i++) {
    const p = particles[i]
    const pt = target[i]
    const [tx, ty] = cellToXY(pt.c, pt.r)
    p.sx = p.x
    p.sy = p.y
    p.tx = tx
    p.ty = ty
    p.startGhost = p.targetGhost
    p.targetGhost = pt.ghost
    p.targetTone = pt.tone || null
  }
  const now = performance.now()
  morphStart = now
  shockwaveStart = now
  isMorphing = true
  ensureRaf()
}

function selectTotem(idx) {
  if (idx !== currentIdx) {
    morphTo(idx, true)
  }
  restartCycleTimer()
}

function cycleTotem() {
  morphTo((currentIdx + 1) % TOTEM_COUNT, true)
  restartCycleTimer()
}

function updatePointer(clientX, clientY) {
  const root = rootRef.value
  if (!root) return
  const rect = root.getBoundingClientRect()
  const lx = clientX - rect.left
  const ly = clientY - rect.top
  if (!pointerTarget.active) {
    pointerSmooth.x = lx
    pointerSmooth.y = ly
  }
  pointerTarget.x = lx
  pointerTarget.y = ly
  pointerTarget.active = true
  ensureRaf()
}

function clearPointer() {
  pointerTarget.active = false
  ensureRaf()
}

defineExpose({
  selectTotem,
  cycleTotem,
  updatePointer,
  clearPointer
})

function rebuildLatticeCache() {
  if (!import.meta.client || !width || !height || !cols || !rows) return
  if (!latticeCanvas) {
    latticeCanvas = document.createElement('canvas')
  }
  latticeCanvas.width = Math.round(width * dpr)
  latticeCanvas.height = Math.round(height * dpr)
  const lctx = latticeCanvas.getContext('2d')
  if (!lctx) return
  lctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  lctx.clearRect(0, 0, width, height)

  const centerX = width * 0.5
  const centerY = getOpticalCenterY()
  const maxCornerDist = Math.hypot(centerX, Math.max(centerY, height - centerY))
  const latticeRgb = isDark ? '244,243,239' : '20,20,19'
  const baseLatticeAlpha = isDark ? 0.075 : 0.068

  const BUCKETS = 12
  const buckets = Array.from({ length: BUCKETS }, () => [])

  for (let r = 0; r < rows; r++) {
    const gy = offsetY + r * PITCH + PITCH * 0.5
    for (let c = 0; c < cols; c++) {
      const gx = offsetX + c * PITCH + PITCH * 0.5
      const dc = Math.hypot(gx - centerX, gy - centerY)
      const vignette = 1 - smoothstep(maxCornerDist * 0.45, maxCornerDist * 1.02, dc) * 0.48
      const alpha = baseLatticeAlpha * vignette
      if (alpha < 0.012) continue
      const b = Math.min(BUCKETS - 1, Math.floor(vignette * BUCKETS))
      buckets[b].push(gx, gy)
    }
  }

  for (let b = 0; b < BUCKETS; b++) {
    const coords = buckets[b]
    if (!coords.length) continue
    const alpha = baseLatticeAlpha * ((b + 0.5) / BUCKETS)
    lctx.fillStyle = `rgba(${latticeRgb},${alpha.toFixed(3)})`
    lctx.beginPath()
    for (let i = 0; i < coords.length; i += 2) {
      const gx = coords[i]
      const gy = coords[i + 1]
      lctx.moveTo(gx + 0.78, gy)
      lctx.arc(gx, gy, 0.78, 0, Math.PI * 2)
    }
    lctx.fill()
  }
}

function resizeCanvas() {
  const root = rootRef.value
  const canvas = canvasRef.value
  if (!root || !canvas) return
  const rect = root.getBoundingClientRect()
  if (rect.width < 10 || rect.height < 10) return
  const nextW = Math.round(rect.width)
  const nextH = Math.round(rect.height)
  const nextDpr = Math.min(window.devicePixelRatio || 1, 2)
  if (ctx && nextW === width && nextH === height && nextDpr === dpr) return
  width = nextW
  height = nextH
  dpr = nextDpr
  canvas.width = Math.round(width * dpr)
  canvas.height = Math.round(height * dpr)
  ctx = canvas.getContext('2d')
  rebuildGeometry()
  rebuildLatticeCache()
  drawFrame(performance.now())
}

function syncDarkState() {
  if (!import.meta.client) return
  const nextDark = document.documentElement.classList.contains('dark') || colorMode.value === 'dark'
  if (nextDark !== isDark) {
    isDark = nextDark
    buildSprites()
    rebuildLatticeCache()
    drawFrame(performance.now())
  }
}

function drawFrame(now) {
  if (!ctx || !width || !height) return
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)
  ctx.clearRect(0, 0, width, height)

  // Smoothly lerp pointer
  if (pointerTarget.active) {
    pointerSmooth.x += (pointerTarget.x - pointerSmooth.x) * 0.16
    pointerSmooth.y += (pointerTarget.y - pointerSmooth.y) * 0.16
  }

  const centerX = width * 0.5
  const centerY = getOpticalCenterY()
  const maxCornerDist = Math.hypot(centerX, Math.max(centerY, height - centerY))

  // Mild reading sanctuary attenuation (keeps single full-screen shapes continuous)
  const sanRx = Math.min(280, width * 0.34)
  const sanRy = 130

  // Morph shockwave radius
  const swElapsed = now - shockwaveStart
  const swActive = !prefersReducedMotion.value && swElapsed >= 0 && swElapsed < SHOCKWAVE_DURATION
  const swProgress = swActive ? swElapsed / SHOCKWAVE_DURATION : 1
  const swRadius = swActive ? swProgress * maxCornerDist * 1.08 : -999
  const swStrength = swActive ? Math.pow(1 - swProgress, 1.5) : 0

  // 1. Blit pre-rendered static micro-lattice in 1 GPU drawImage call
  const latticeRgb = isDark ? '244,243,239' : '20,20,19'
  if (latticeCanvas) {
    ctx.drawImage(latticeCanvas, 0, 0, width, height)
  }

  // Dynamic boost overlay only for active shockwave ring or cursor spotlight
  if (swActive) {
    const rStart = Math.max(0, Math.floor((centerY - swRadius - 68 - offsetY) / PITCH))
    const rEnd = Math.min(rows - 1, Math.ceil((centerY + swRadius + 68 - offsetY) / PITCH))
    const cStart = Math.max(0, Math.floor((centerX - swRadius - 68 - offsetX) / PITCH))
    const cEnd = Math.min(cols - 1, Math.ceil((centerX + swRadius + 68 - offsetX) / PITCH))
    for (let r = rStart; r <= rEnd; r++) {
      const gy = offsetY + r * PITCH + PITCH * 0.5
      for (let c = cStart; c <= cEnd; c++) {
        const gx = offsetX + c * PITCH + PITCH * 0.5
        const dc = Math.hypot(gx - centerX, gy - centerY)
        const band = Math.abs(dc - swRadius)
        if (band < 64) {
          const wave = (1 - band / 64) * swStrength
          const alpha = wave * (isDark ? 0.16 : 0.12)
          if (alpha < 0.02) continue
          ctx.fillStyle = `rgba(${latticeRgb},${Math.min(0.6, alpha).toFixed(3)})`
          ctx.beginPath()
          ctx.arc(gx, gy, 0.78 + wave * 0.75, 0, Math.PI * 2)
          ctx.fill()
        }
      }
    }
  }

  if (pointerTarget.active) {
    const spotR = 148
    const rStart = Math.max(0, Math.floor((pointerSmooth.y - spotR - offsetY) / PITCH))
    const rEnd = Math.min(rows - 1, Math.ceil((pointerSmooth.y + spotR - offsetY) / PITCH))
    const cStart = Math.max(0, Math.floor((pointerSmooth.x - spotR - offsetX) / PITCH))
    const cEnd = Math.min(cols - 1, Math.ceil((pointerSmooth.x + spotR - offsetX) / PITCH))
    for (let r = rStart; r <= rEnd; r++) {
      const gy = offsetY + r * PITCH + PITCH * 0.5
      for (let c = cStart; c <= cEnd; c++) {
        const gx = offsetX + c * PITCH + PITCH * 0.5
        const dp = Math.hypot(gx - pointerSmooth.x, gy - pointerSmooth.y)
        if (dp < spotR) {
          const boost = 1 - dp / spotR
          const alpha = boost * boost * (isDark ? 0.22 : 0.16)
          if (alpha < 0.02) continue
          ctx.fillStyle = `rgba(${latticeRgb},${Math.min(0.55, alpha).toFixed(3)})`
          ctx.beginPath()
          ctx.arc(gx, gy, 0.78 + boost * 0.5, 0, Math.PI * 2)
          ctx.fill()
        }
      }
    }
  }

  // 2. Active 320 Choreographed Optical LED Sprites
  const elapsed = isMorphing ? (now - morphStart) / MORPH_DURATION : 1
  let stillMorphing = false

  for (let i = 0; i < particles.length; i++) {
    const p = particles[i]
    let localT = 1
    let easedT = 1
    if (isMorphing) {
      localT = Math.max(0, Math.min(1, (elapsed - p.delay) / 0.75))
      if (localT < 1) stillMorphing = true
      easedT = easeInOutQuint(localT)
      const dx = p.tx - p.sx
      const dy = p.ty - p.sy
      const dist = Math.hypot(dx, dy)
      const arcMag = Math.min(26, dist * 0.12) * Math.sin(localT * Math.PI) * p.arcSign
      const nx = dist > 0.001 ? -dy / dist : 0
      const ny = dist > 0.001 ? dx / dist : 0
      p.x = p.sx + dx * easedT + nx * arcMag
      p.y = p.sy + dy * easedT + ny * arcMag
    }

    // Ghost fade interpolation eliminates double-stacked padding blotches
    let ghostMul = 1
    if (!p.startGhost && p.targetGhost) {
      ghostMul = 1 - easedT
    } else if (p.startGhost && !p.targetGhost) {
      ghostMul = easedT
    } else if (p.startGhost && p.targetGhost) {
      ghostMul = isMorphing ? Math.sin(localT * Math.PI) * 0.65 : 0
    }
    if (ghostMul < 0.02) continue

    let drawX = p.x
    let drawY = p.y

    if (pointerTarget.active && !prefersReducedMotion.value) {
      const pdx = drawX - pointerSmooth.x
      const pdy = drawY - pointerSmooth.y
      const pd = Math.hypot(pdx, pdy)
      if (pd < 80 && pd > 0.001) {
        const push = (1 - pd / 80) * 9
        drawX += (pdx / pd) * push
        drawY += (pdy / pd) * push
      }
    }

    // Mild center reading sanctuary attenuation so single shapes stay unbroken
    const ed = Math.hypot((drawX - centerX) / sanRx, (drawY - centerY) / sanRy)
    const sanctuaryMul = ed >= 1 ? 1 : (0.42 + 0.58 * smoothstep(0.15, 1.0, ed))

    let shimmer = 1
    if (!prefersReducedMotion.value) {
      shimmer = 0.82 + 0.18 * Math.sin(now * 0.0024 + p.phase)
    }

    const inFlight = isMorphing && localT > 0.08 && localT < 0.92
    const drawSize = inFlight ? 11.6 : 10.2
    const baseOpacity = isDark ? 0.62 : 0.56
    const alpha = Math.max(0.02, Math.min(1, ghostMul * shimmer * sanctuaryMul * baseOpacity))
    ctx.globalAlpha = alpha
    ctx.drawImage(spritePrimary, drawX - drawSize * 0.5, drawY - drawSize * 0.5, drawSize, drawSize)
  }
  ctx.globalAlpha = 1

  if (isMorphing && !stillMorphing) {
    isMorphing = false
  }
}

let lastIdleDrawAt = 0

function tick(now) {
  rafId = null
  if (!isVisible || document.hidden) return
  const swActive = !prefersReducedMotion.value && (now - shockwaveStart) >= 0 && (now - shockwaveStart) < SHOCKWAVE_DURATION
  const highFreq = isMorphing || swActive || pointerTarget.active
  // Throttle passive idle shimmer to ~20fps while keeping full 60fps during morph/pointer interaction.
  if (highFreq || now - lastIdleDrawAt >= 48) {
    lastIdleDrawAt = now
    drawFrame(now)
  }
  if (!prefersReducedMotion.value) {
    rafId = requestAnimationFrame(tick)
  }
}

function ensureRaf() {
  if (!import.meta.client || rafId !== null || !isVisible || document.hidden) return
  if (prefersReducedMotion.value && !pointerTarget.active) {
    drawFrame(performance.now())
    return
  }
  rafId = requestAnimationFrame(tick)
}

function stopRaf() {
  if (rafId !== null) {
    cancelAnimationFrame(rafId)
    rafId = null
  }
}

function restartCycleTimer() {
  stopCycleTimer()
  if (prefersReducedMotion.value) return
  cycleTimer = setInterval(() => {
    if (isVisible && !document.hidden) {
      morphTo((currentIdx + 1) % TOTEM_COUNT, true)
    }
  }, CYCLE_INTERVAL)
}

function stopCycleTimer() {
  if (cycleTimer !== null) {
    clearInterval(cycleTimer)
    cycleTimer = null
  }
}

function handleVisibilityChange() {
  if (document.hidden) {
    stopRaf()
  } else if (isVisible) {
    ensureRaf()
  }
}

watch(() => props.modelValue, (val) => {
  const next = ((Number(val) || 0) % TOTEM_COUNT + TOTEM_COUNT) % TOTEM_COUNT
  if (next !== currentIdx) {
    morphTo(next, false)
    restartCycleTimer()
  }
})

watch(() => colorMode.value, () => {
  syncDarkState()
})

watch(prefersReducedMotion, (reduced) => {
  if (reduced) {
    stopCycleTimer()
    stopRaf()
    isMorphing = false
    drawFrame(performance.now())
  } else {
    restartCycleTimer()
    ensureRaf()
  }
})

onMounted(() => {
  isDark = document.documentElement.classList.contains('dark') || colorMode.value === 'dark'
  buildSprites()
  resizeCanvas()

  themeObserver = new MutationObserver(() => syncDarkState())
  themeObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] })

  if (typeof ResizeObserver !== 'undefined' && rootRef.value) {
    resizeObserver = new ResizeObserver(() => {
      resizeCanvas()
    })
    resizeObserver.observe(rootRef.value)
  }

  if (typeof IntersectionObserver !== 'undefined' && rootRef.value) {
    visibilityObserver = new IntersectionObserver(
      (entries) => {
        isVisible = Boolean(entries[0]?.isIntersecting)
        if (isVisible) {
          ensureRaf()
        } else {
          stopRaf()
        }
      },
      { threshold: 0.04 }
    )
    visibilityObserver.observe(rootRef.value)
  }

  document.addEventListener('visibilitychange', handleVisibilityChange)
  restartCycleTimer()
  ensureRaf()
})

onBeforeUnmount(() => {
  stopRaf()
  stopCycleTimer()
  if (resizeObserver) resizeObserver.disconnect()
  if (visibilityObserver) visibilityObserver.disconnect()
  if (themeObserver) themeObserver.disconnect()
  if (import.meta.client) {
    document.removeEventListener('visibilitychange', handleVisibilityChange)
  }
})
</script>

<style>
.hero-matrix-stage {
  -webkit-mask-image: linear-gradient(to bottom, #000 0%, #000 94%, transparent 100%);
  mask-image: linear-gradient(to bottom, #000 0%, #000 94%, transparent 100%);
}

.hero-stage__veil {
  background: rgba(250, 249, 247, 0.9);
}

.dark .hero-stage__veil {
  background: rgba(12, 12, 14, 0.9);
}
</style>
