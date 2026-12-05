export function useApiUrl(path: string): string {
  const normalized = path.startsWith('/') ? path : `/${path}`
  if (import.meta.server) {
    const internalBase = process.env.INTERNAL_API_URL || 'http://127.0.0.1:8080/api'
    return `${internalBase.replace(/\/$/, '')}${normalized}`
  }
  const config = useRuntimeConfig()
  const publicBase = (config.public.apiBase || '/api').replace(/\/$/, '')
  return `${publicBase}${normalized}`
}
