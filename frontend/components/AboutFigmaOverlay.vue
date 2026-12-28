<template>
  <div ref="rootRef" class="about-stage-overlay" aria-hidden="true"></div>
</template>

<script setup>
const rootRef = ref(null)

// Lightweight pooled DOM nodes per overlay instance (zero Vue VNode diff / GC per rAF frame)
const pool = {
  guides: [],
  marks: [],
  boxes: [],
  cursors: []
}

const SVG_NS = 'http://www.w3.org/2000/svg'

function getOrCreateGuide(idx) {
  let el = pool.guides[idx]
  if (!el) {
    el = document.createElement('div')
    el.className = 'about-guide'
    rootRef.value.appendChild(el)
    pool.guides[idx] = el
  }
  return el
}

function getOrCreateMark(idx) {
  let el = pool.marks[idx]
  if (!el) {
    el = document.createElement('span')
    el.className = 'about-crosshair'
    rootRef.value.appendChild(el)
    pool.marks[idx] = el
  }
  return el
}

function getOrCreateBox(idx) {
  let rec = pool.boxes[idx]
  if (!rec) {
    const el = document.createElement('div')
    el.className = 'about-sel-box'

    const hTL = document.createElement('span')
    hTL.className = 'about-handle about-handle--tl'
    const hTR = document.createElement('span')
    hTR.className = 'about-handle about-handle--tr'
    const hBL = document.createElement('span')
    hBL.className = 'about-handle about-handle--bl'
    const hBR = document.createElement('span')
    hBR.className = 'about-handle about-handle--br'
    const pill = document.createElement('span')
    pill.className = 'about-dim-pill'

    el.append(hTL, hTR, hBL, hBR, pill)
    rootRef.value.appendChild(el)
    rec = { el, handles: [hTL, hTR, hBL, hBR], hBR, pill, lastColor: '', lastGrabbed: false, lastDim: '' }
    pool.boxes[idx] = rec
  }
  return rec
}

function getOrCreateCursor(idx) {
  let rec = pool.cursors[idx]
  if (!rec) {
    const el = document.createElement('div')
    el.className = 'about-cursor'

    const tap = document.createElement('span')
    tap.className = 'about-cursor__tap'
    tap.style.display = 'none'

    const svg = document.createElementNS(SVG_NS, 'svg')
    svg.setAttribute('class', 'about-cursor__arrow')
    svg.setAttribute('width', '15')
    svg.setAttribute('height', '17')
    svg.setAttribute('viewBox', '0 0 15 17')
    svg.setAttribute('fill', 'none')

    const path = document.createElementNS(SVG_NS, 'path')
    path.setAttribute('d', 'M1.2 1.2L5.5 14.8L8.1 9.4L13.6 7.4L1.2 1.2Z')
    path.setAttribute('stroke', '#FFFFFF')
    path.setAttribute('stroke-width', '1.35')
    path.setAttribute('stroke-linejoin', 'round')
    svg.appendChild(path)

    const tag = document.createElement('span')
    tag.className = 'about-cursor__tag'

    el.append(tap, svg, tag)
    rootRef.value.appendChild(el)
    rec = { el, tap, path, tag, lastColor: '', lastName: '', lastPressing: false, tapShown: false }
    pool.cursors[idx] = rec
  }
  return rec
}

function render(frame) {
  const root = rootRef.value
  if (!root) return

  const guides = frame.guides || []
  for (let i = 0; i < guides.length; i++) {
    const g = guides[i]
    const el = getOrCreateGuide(i)
    el.style.display = ''
    el.className = g.dir === 'v' ? 'about-guide about-guide--v' : 'about-guide about-guide--h'
    if (g.dir === 'v') {
      el.style.left = `${g.x.toFixed(1)}px`
      el.style.top = `${g.top.toFixed(1)}px`
      el.style.height = `${Math.max(0, g.len).toFixed(1)}px`
      el.style.width = ''
    } else {
      el.style.top = `${g.y.toFixed(1)}px`
      el.style.left = `${g.left.toFixed(1)}px`
      el.style.width = `${Math.max(0, g.len).toFixed(1)}px`
      el.style.height = ''
    }
    el.style.opacity = g.opacity.toFixed(3)
  }
  for (let i = guides.length; i < pool.guides.length; i++) {
    pool.guides[i].style.display = 'none'
  }

  const marks = frame.marks || []
  for (let i = 0; i < marks.length; i++) {
    const m = marks[i]
    const el = getOrCreateMark(i)
    el.style.display = ''
    el.style.transform = `translate3d(${m.x.toFixed(1)}px, ${m.y.toFixed(1)}px, 0)`
    el.style.opacity = m.opacity.toFixed(3)
  }
  for (let i = marks.length; i < pool.marks.length; i++) {
    pool.marks[i].style.display = 'none'
  }

  const boxes = frame.boxes || []
  for (let i = 0; i < boxes.length; i++) {
    const b = boxes[i]
    const rec = getOrCreateBox(i)
    rec.el.style.display = ''
    rec.el.style.transform = `translate3d(${b.x.toFixed(1)}px, ${b.y.toFixed(1)}px, 0)`
    rec.el.style.width = `${Math.max(12, b.w).toFixed(1)}px`
    rec.el.style.height = `${Math.max(12, b.h).toFixed(1)}px`
    rec.el.style.opacity = b.opacity.toFixed(3)

    if (rec.lastColor !== b.color) {
      rec.lastColor = b.color
      rec.el.style.borderColor = b.color
      rec.pill.style.backgroundColor = b.color
      for (let h = 0; h < 4; h++) rec.handles[h].style.borderColor = b.color
      if (rec.lastGrabbed) rec.hBR.style.backgroundColor = b.color
    }
    if (rec.lastGrabbed !== b.grabbed) {
      rec.lastGrabbed = b.grabbed
      rec.hBR.classList.toggle('is-grabbed', b.grabbed)
      rec.hBR.style.backgroundColor = b.grabbed ? b.color : ''
    }
    if (rec.lastDim !== b.dim) {
      rec.lastDim = b.dim
      rec.pill.textContent = b.dim
    }
  }
  for (let i = boxes.length; i < pool.boxes.length; i++) {
    pool.boxes[i].el.style.display = 'none'
  }

  const cursors = frame.cursors || []
  for (let i = 0; i < cursors.length; i++) {
    const c = cursors[i]
    const rec = getOrCreateCursor(i)
    rec.el.style.display = ''
    rec.el.style.transform = `translate3d(${c.x.toFixed(1)}px, ${c.y.toFixed(1)}px, 0)`
    rec.el.style.opacity = c.opacity.toFixed(3)

    if (rec.lastColor !== c.color) {
      rec.lastColor = c.color
      rec.path.setAttribute('fill', c.color)
      rec.tag.style.backgroundColor = c.color
      rec.tap.style.borderColor = c.color
    }
    if (rec.lastName !== c.name) {
      rec.lastName = c.name
      rec.tag.textContent = c.name
    }
    if (rec.lastPressing !== c.pressing) {
      rec.lastPressing = c.pressing
      rec.el.classList.toggle('is-pressing', c.pressing)
    }
    const showTap = c.tapProgress > 0 && c.tapProgress < 1
    if (showTap) {
      if (!rec.tapShown) {
        rec.tapShown = true
        rec.tap.style.display = ''
      }
      rec.tap.style.transform = `translate(-50%, -50%) scale(${(0.35 + c.tapProgress * 1.15).toFixed(2)})`
      rec.tap.style.opacity = (1 - c.tapProgress).toFixed(3)
    } else if (rec.tapShown) {
      rec.tapShown = false
      rec.tap.style.display = 'none'
    }
  }
  for (let i = cursors.length; i < pool.cursors.length; i++) {
    pool.cursors[i].el.style.display = 'none'
  }
}

function clear() {
  const root = rootRef.value
  if (root) root.textContent = ''
  pool.guides.length = 0
  pool.marks.length = 0
  pool.boxes.length = 0
  pool.cursors.length = 0
}

onBeforeUnmount(() => {
  clear()
})

defineExpose({ render, clear })
</script>
