import DOMPurify from 'dompurify'

function escapeHtmlBasic(str: string): string {
  return str
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#039;')
}

/**
 * Validate URLs bound to href attributes to block javascript:, data:, vbscript: XSS.
 */
export function isSafeUrl(url: string | null | undefined): boolean {
  if (!url) return false
  const trimmed = String(url).trim()
  if (!trimmed) return false
  if (trimmed.startsWith('/') && !trimmed.startsWith('//')) return true
  if (trimmed.startsWith('#')) return true
  try {
    const parsed = new URL(trimmed)
    return parsed.protocol === 'http:' || parsed.protocol === 'https:' || parsed.protocol === 'mailto:'
  } catch {
    return false
  }
}

export function safeHref(url: string | null | undefined): string {
  return isSafeUrl(url) ? String(url).trim() : '#'
}

/**
 * Sanitize HTML rendered via v-html (AI chat output & Markdown articles).
 * On SSR where DOMPurify lacks a DOM, escape entities safely instead of emitting raw HTML.
 */
export function sanitizeHtml(html: string): string {
  if (!html) return ''
  if (typeof window === 'undefined' || typeof DOMPurify.sanitize !== 'function') {
    return escapeHtmlBasic(html)
  }
  return DOMPurify.sanitize(html, {
    USE_PROFILES: { html: true, mathMl: true, svg: true },
    ADD_ATTR: ['id', 'target', 'rel', 'aria-hidden', 'data-processed']
  })
}
