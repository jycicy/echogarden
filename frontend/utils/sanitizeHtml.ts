import DOMPurify from 'dompurify'

/**
 * Sanitize HTML rendered via v-html (AI chat markdown output).
 * DOMPurify needs a DOM; AI messages only exist on the client, so during
 * SSR we fall back to stripping tags entirely rather than emitting raw HTML.
 */
export function sanitizeHtml(html: string): string {
  if (!html) return ''
  if (typeof window === 'undefined' || typeof DOMPurify.sanitize !== 'function') {
    return html.replace(/<[^>]*>/g, '')
  }
  return DOMPurify.sanitize(html, { USE_PROFILES: { html: true } })
}
