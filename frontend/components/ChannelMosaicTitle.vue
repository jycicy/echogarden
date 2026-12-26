<template>
  <div
    ref="wrapRef"
    class="oc-mosaic-title relative inline-flex items-center select-none max-w-full"
    @pointermove="handlePointerMove"
    @pointerleave="handlePointerLeave"
  >
    <!-- Accessible & SEO Heading -->
    <h1 class="sr-only">{{ mutedText }}{{ solidText }}</h1>

    <!-- Crisp Pixel-Mosaic Canvas (Zero subpixel blur, exact integer grid cells) -->
    <canvas
      ref="canvasRef"
      class="block max-w-full cursor-default"
      :style="canvasStyle"
      aria-hidden="true"
    ></canvas>

    <!-- SSR / Pre-hydration Fallback (Hidden immediately once canvas mounts) -->
    <span
      v-if="!hydrated"
      class="font-sans text-3xl sm:text-4xl font-extrabold tracking-wide text-txt dark:text-txt-dark"
      aria-hidden="true"
    >
      <span class="opacity-50">{{ mutedText }}</span><span>{{ solidText }}</span>
    </span>
  </div>
</template>

<script setup>
const props = defineProps({
  mutedText: { type: String, required: true },
  solidText: { type: String, required: true },
  variant: { type: String, default: 'algo' } // 'algo' | 'dev'
})

const wrapRef = ref(null)
const canvasRef = ref(null)
const hydrated = ref(false)
const colorMode = useColorMode()
const { prefersReducedMotion } = useReducedMotion()

let ctx = null
let dpr = 1
let isDark = false
let cssWidth = 340
let cssHeight = 68
let cellSize = 4
let tileSize = 3
let cols = 0
let rows = 0

// Baked mosaic grid:
// 0 = empty
// 1 = prompt tile
// 2 = muted word tile ("算法" / "开发")
// 3 = solid word tile ("笔记" / "调优")
// 4 = stepped shadow behind prompt/muted
// 5 = stepped shadow behind solid
// 6 = cursor tile
let grid = new Uint8Array(0)
let cursorOn = true
let blinkTimer = null
let rafId = 0
let themeObserver = null
let resizeTimer = null
let cachedRect = null
let cachedRectTs = 0

const pointer = {
  x: -999,
  y: -999,
  active: false
}

const canvasStyle = computed(() =>
  hydrated.value
    ? { width: `${cssWidth}px`, height: `${cssHeight}px` }
    : { display: 'none' }
)

function syncTheme() {
  if (!import.meta.client) return
  isDark = colorMode.value === 'dark' || document.documentElement.classList.contains('dark')
}

/**
 * Sample crisp Chinese + prompt glyphs into an exact mosaic tile grid,
 * then bake OpenCode-style 1-cell stepped shadow tiles underneath.
 */
function buildMosaicGrid() {
  if (!import.meta.client) return
  const compact = window.innerWidth < 640
  cellSize = compact ? 3 : 4
  tileSize = compact ? 2.25 : 3

  const glyphPx = 18 // 18×18 mosaic tiles per Chinese char -> razor-legible yet unmistakably blocky
  const fontStack = '"Noto Sans SC Variable", "Microsoft YaHei", "PingFang SC", "Inter Variable", sans-serif'
  const promptStr = props.variant === 'algo' ? '>' : '//'
  const fullText = `${props.mutedText}${props.solidText}`

  // Measure glyph cells on an offscreen unscaled sampling canvas
  const measureCanvas = document.createElement('canvas')
  measureCanvas.width = 256
  measureCanvas.height = 48
  const mctx = measureCanvas.getContext('2d', { willReadFrequently: true })
  if (!mctx) return

  // Compute exact column widths for prompt, muted chars, solid chars, and cursor
  mctx.font = `800 ${glyphPx}px ${fontStack}`
  const charGap = 2
  const charWidths = Array.from(fullText).map((ch) => Math.max(glyphPx, Math.ceil(mctx.measureText(ch).width)))
  const mutedCount = Array.from(props.mutedText).length

  const promptCols = props.variant === 'algo' ? 7 : 10
  const promptGap = 3
  const cursorGap = 3
  const cursorCols = props.variant === 'algo' ? 4 : 6

  let wordCols = 0
  for (let i = 0; i < charWidths.length; i++) {
    wordCols += charWidths[i] + (i < charWidths.length - 1 ? charGap : 0)
  }

  // Add +1 col/row right/bottom padding for the stepped OpenCode shadow
  cols = promptCols + promptGap + wordCols + cursorGap + cursorCols + 2
  rows = glyphPx + 4

  // Offscreen sampling for each character separately so we tag muted vs solid accurately
  const off = document.createElement('canvas')
  off.width = cols
  off.height = rows
  const octx = off.getContext('2d', { willReadFrequently: true })
  if (!octx) return

  grid = new Uint8Array(cols * rows)

  // 1. Hand-crafted crisp pixel-mosaic prompt on the left
  if (props.variant === 'algo') {
    // OpenCode ">" chevron in pure mosaic blocks
    const baseY = 5
    const chevron = [
      [0, 0], [1, 0],
      [1, 1], [2, 1],
      [2, 2], [3, 2],
      [3, 3], [4, 3],
      [4, 4], [5, 4],
      [3, 5], [4, 5],
      [2, 6], [3, 6],
      [1, 7], [2, 7],
      [0, 8], [1, 8]
    ]
    for (const [cx, cy] of chevron) {
      grid[(baseY + cy) * cols + cx] = 1
    }
  } else {
    // Crisp "//" code comment slashes in pure mosaic blocks
    const baseY = 3
    for (let r = 0; r < 12; r++) {
      const shift = Math.floor((11 - r) * 0.36)
      grid[(baseY + r) * cols + shift] = 1
      grid[(baseY + r) * cols + shift + 1] = 1
      grid[(baseY + r) * cols + shift + 4] = 1
      grid[(baseY + r) * cols + shift + 5] = 1
    }
  }

  // 2. Sample each Chinese glyph cleanly onto the tile grid
  let cursorX = promptCols + promptGap
  const chars = Array.from(fullText)
  for (let i = 0; i < chars.length; i++) {
    const ch = chars[i]
    const cw = charWidths[i]
    octx.clearRect(0, 0, cols, rows)
    octx.fillStyle = '#000'
    octx.textBaseline = 'top'
    octx.font = `800 ${glyphPx}px ${fontStack}`
    octx.fillText(ch, cursorX, 1)

    const img = octx.getImageData(cursorX, 0, Math.min(cw + 2, cols - cursorX), rows).data
    const spanW = Math.min(cw + 2, cols - cursorX)
    const code = i < mutedCount ? 2 : 3

    for (let y = 0; y < rows - 1; y++) {
      for (let x = 0; x < spanW; x++) {
        const alpha = img[(y * spanW + x) * 4 + 3]
        if (alpha >= 108) {
          grid[y * cols + (cursorX + x)] = code
        }
      }
    }
    cursorX += cw + charGap
  }

  // 3. Bake OpenCode-style 1-cell stepped mosaic shadow tiles (+1x, +1y)
  for (let y = rows - 2; y >= 0; y--) {
    for (let x = cols - 2; x >= 0; x--) {
      const cell = grid[y * cols + x]
      if (cell === 1 || cell === 2 || cell === 3) {
        const belowRight = (y + 1) * cols + (x + 1)
        if (grid[belowRight] === 0) {
          grid[belowRight] = cell === 3 ? 5 : 4
        }
      }
    }
  }

  // 4. Mark OpenCode blinking mosaic cursor tiles on the right
  const curStartX = promptCols + promptGap + wordCols + cursorGap
  if (props.variant === 'algo') {
    // Tall iconic OpenCode block cursor (4×14 mosaic tiles)
    for (let y = 2; y <= 16; y++) {
      for (let x = 0; x < cursorCols; x++) {
        grid[y * cols + (curStartX + x)] = 6
      }
    }
  } else {
    // Crisp Dev underscore mosaic cursor (6×2 mosaic tiles)
    for (let y = 15; y <= 16; y++) {
      for (let x = 0; x < cursorCols; x++) {
        grid[y * cols + (curStartX + x)] = 6
      }
    }
  }

  cssWidth = cols * cellSize
  cssHeight = rows * cellSize

  const canvas = canvasRef.value
  if (!canvas) return
  dpr = Math.min(window.devicePixelRatio || 1, 2)
  canvas.width = Math.ceil(cssWidth * dpr)
  canvas.height = Math.ceil(cssHeight * dpr)
  ctx = canvas.getContext('2d', { alpha: true })
  hydrated.value = true
  renderMosaic()
}

function renderMosaic() {
  const canvas = canvasRef.value
  if (!ctx || !canvas || !grid.length) return

  // Physical-pixel identity clear (safe on Windows 150% DPI Chromium)
  ctx.setTransform(1, 0, 0, 1, 0, 0)
  ctx.clearRect(0, 0, canvas.width, canvas.height)
  ctx.setTransform(dpr, 0, 0, dpr, 0, 0)

  // OpenCode Dual-Tone Mosaic Palettes (2 subtle checker shades per role for rich mosaic tile feel)
  const palette = isDark
    ? {
        promptA: '#64636D',
        promptB: '#54535C',
        mutedA: '#8B8A94',
        mutedB: '#76757F',
        solidA: '#F5F4F0',
        solidB: '#DFDDD7',
        shadowMuted: '#23232A',
        shadowSolid: '#3B3B46',
        cursorA: '#F4F3EF',
        cursorB: '#D8D7D1',
        hoverAccent: props.variant === 'algo' ? '#8B93F8' : '#F09A80'
      }
    : {
        promptA: '#9D9A92',
        promptB: '#B0ADA5',
        mutedA: '#7F7D77',
        mutedB: '#6E6C66',
        solidA: '#141413',
        solidB: '#2A2A28',
        shadowMuted: '#DCD9D1',
        shadowSolid: '#BDB9AF',
        cursorA: '#141413',
        cursorB: '#32322F',
        hoverAccent: props.variant === 'algo' ? '#6366F1' : '#D97757'
      }

  const hoverRadiusSq = 46 * 46

  for (let y = 0; y < rows; y++) {
    const py = y * cellSize
    for (let x = 0; x < cols; x++) {
      const code = grid[y * cols + x]
      if (code === 0) continue
      if (code === 6 && !cursorOn && !prefersReducedMotion.value) continue

      const px = x * cellSize
      const checker = ((x + y) & 1) === 0
      let fill = ''

      if (code === 1) fill = checker ? palette.promptA : palette.promptB
      else if (code === 2) fill = checker ? palette.mutedA : palette.mutedB
      else if (code === 3) fill = checker ? palette.solidA : palette.solidB
      else if (code === 4) fill = palette.shadowMuted
      else if (code === 5) fill = palette.shadowSolid
      else if (code === 6) fill = checker ? palette.cursorA : palette.cursorB

      // Subtle tactile mosaic tile highlight under cursor (foreground tiles only)
      if (pointer.active && (code === 2 || code === 3 || code === 1)) {
        const dx = px + tileSize * 0.5 - pointer.x
        const dy = py + tileSize * 0.5 - pointer.y
        const dSq = dx * dx + dy * dy
        if (dSq < hoverRadiusSq) {
          const hash = ((x * 73856093) ^ (y * 19349663)) & 3
          if (dSq < 22 * 22 || hash === 0) {
            fill = palette.hoverAccent
          }
        }
      }

      ctx.fillStyle = fill
      ctx.fillRect(px, py, tileSize, tileSize)
    }
  }
}

function scheduleRender() {
  if (rafId || !import.meta.client) return
  rafId = window.requestAnimationFrame(() => {
    rafId = 0
    renderMosaic()
  })
}

function handlePointerMove(e) {
  if (e.pointerType === 'touch' || prefersReducedMotion.value || !canvasRef.value) return
  const now = performance.now()
  if (!cachedRect || now - cachedRectTs > 250) {
    cachedRect = canvasRef.value.getBoundingClientRect()
    cachedRectTs = now
  }
  pointer.x = e.clientX - cachedRect.left
  pointer.y = e.clientY - cachedRect.top
  pointer.active = true
  scheduleRender()
}

function handlePointerLeave() {
  pointer.active = false
  cachedRect = null
  scheduleRender()
}

function handleThemeSync(e) {
  isDark = typeof e?.detail?.dark === 'boolean'
    ? e.detail.dark
    : (colorMode.value === 'dark' || document.documentElement.classList.contains('dark'))
  renderMosaic()
}

function handleResize() {
  if (resizeTimer) clearTimeout(resizeTimer)
  resizeTimer = setTimeout(() => {
    cachedRect = null
    buildMosaicGrid()
  }, 140)
}

watch(
  () => [props.mutedText, props.solidText, props.variant],
  () => {
    nextTick(() => buildMosaicGrid())
  }
)

watch(() => colorMode.value, () => {
  syncTheme()
  renderMosaic()
})

onMounted(async () => {
  if (!import.meta.client) return
  syncTheme()
  buildMosaicGrid()

  // Re-sample once custom webfont finishes loading so strokes are 100% crisp
  if (document.fonts?.ready) {
    document.fonts.ready.then(() => {
      if (canvasRef.value) buildMosaicGrid()
    })
  }

  if (!prefersReducedMotion.value) {
    blinkTimer = setInterval(() => {
      if (document.hidden) return
      cursorOn = !cursorOn
      renderMosaic()
    }, 560)
  }

  if (typeof MutationObserver !== 'undefined') {
    themeObserver = new MutationObserver(() => {
      syncTheme()
      renderMosaic()
    })
    themeObserver.observe(document.documentElement, { attributes: true, attributeFilter: ['class'] })
  }

  window.addEventListener('echogarden:theme-sync', handleThemeSync)
  window.addEventListener('resize', handleResize, { passive: true })
})

onBeforeUnmount(() => {
  if (blinkTimer) clearInterval(blinkTimer)
  if (resizeTimer) clearTimeout(resizeTimer)
  if (rafId) window.cancelAnimationFrame(rafId)
  if (themeObserver) themeObserver.disconnect()
  if (import.meta.client) {
    window.removeEventListener('echogarden:theme-sync', handleThemeSync)
    window.removeEventListener('resize', handleResize)
  }
})
</script>
