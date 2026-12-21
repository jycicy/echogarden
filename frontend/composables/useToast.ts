export type ToastType = 'success' | 'error' | 'warning' | 'info'

export interface ToastItem {
  id: number
  type: ToastType
  message: string
  duration: number
  paused: boolean
  cycle: number
}

interface TimerState {
  timerId: ReturnType<typeof setTimeout> | null
  remaining: number
  startedAt: number
}

const DEFAULT_DURATIONS: Record<ToastType, number> = {
  success: 2400,
  error: 4200,
  warning: 3600,
  info: 2600
}

const MAX_VISIBLE = 3

let nextToastId = 1
const timers = new Map<number, TimerState>()

export function useToast() {
  const toasts = useState<ToastItem[]>('echo-toasts', () => [])

  function clearTimer(id: number) {
    const state = timers.get(id)
    if (state?.timerId) {
      clearTimeout(state.timerId)
    }
    timers.delete(id)
  }

  function scheduleTimer(id: number, delay: number) {
    if (!import.meta.client || delay <= 0) return
    const existing = timers.get(id)
    if (existing?.timerId) {
      clearTimeout(existing.timerId)
    }
    const timerId = setTimeout(() => {
      dismiss(id)
    }, delay)
    timers.set(id, {
      timerId,
      remaining: delay,
      startedAt: Date.now()
    })
  }

  function dismiss(id: number) {
    clearTimer(id)
    toasts.value = toasts.value.filter(t => t.id !== id)
  }

  function pause(id: number) {
    if (!import.meta.client) return
    const target = toasts.value.find(t => t.id === id)
    if (!target || target.paused) return
    const state = timers.get(id)
    if (state) {
      if (state.timerId) {
        clearTimeout(state.timerId)
        state.timerId = null
      }
      const elapsed = Date.now() - state.startedAt
      state.remaining = Math.max(400, state.remaining - elapsed)
    }
    target.paused = true
  }

  function resume(id: number) {
    if (!import.meta.client) return
    const target = toasts.value.find(t => t.id === id)
    if (!target || !target.paused) return
    target.paused = false
    const state = timers.get(id)
    const delay = state ? state.remaining : target.duration
    scheduleTimer(id, delay)
  }

  function clear() {
    for (const id of [...timers.keys()]) {
      clearTimer(id)
    }
    toasts.value = []
  }

  function show(
    message: string,
    opts?: { type?: ToastType; duration?: number }
  ) {
    const text = String(message || '').trim()
    if (!text) return -1

    const type: ToastType = opts?.type || 'info'
    const duration =
      typeof opts?.duration === 'number' && opts.duration > 0
        ? opts.duration
        : DEFAULT_DURATIONS[type]

    // Deduplicate identical active message by resetting its timer cleanly
    const existing = toasts.value.find(
      t => t.type === type && t.message === text
    )
    if (existing) {
      existing.duration = duration
      existing.paused = false
      existing.cycle += 1
      scheduleTimer(existing.id, duration)
      return existing.id
    }

    const id = nextToastId++
    const nextList = [
      ...toasts.value,
      { id, type, message: text, duration, paused: false, cycle: 0 }
    ]

    while (nextList.length > MAX_VISIBLE) {
      const removed = nextList.shift()
      if (removed) clearTimer(removed.id)
    }

    toasts.value = nextList
    scheduleTimer(id, duration)
    return id
  }

  function success(message: string, duration = DEFAULT_DURATIONS.success) {
    return show(message, { type: 'success', duration })
  }

  function error(message: string, duration = DEFAULT_DURATIONS.error) {
    return show(message, { type: 'error', duration })
  }

  function warning(message: string, duration = DEFAULT_DURATIONS.warning) {
    return show(message, { type: 'warning', duration })
  }

  function info(message: string, duration = DEFAULT_DURATIONS.info) {
    return show(message, { type: 'info', duration })
  }

  return {
    toasts,
    show,
    success,
    error,
    warning,
    info,
    dismiss,
    pause,
    resume,
    clear
  }
}
