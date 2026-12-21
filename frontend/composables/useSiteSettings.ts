export interface SiteSettings {
  siteTitle: string
  siteSubtitle: string
  authorName: string
  authorRole: string
  authorBio: string
  authorAvatar: string
  githubUrl: string
  email: string
  wechatQrUrl: string
  alipayQrUrl: string
}

const defaultSettings: SiteSettings = {
  siteTitle: 'EchoGarden',
  siteSubtitle: '把想法种进土里，等它长出回声。',
  authorName: 'jycicy',
  authorRole: '全栈工程师 · AI 架构探索者',
  authorBio: '“把想法种进土里，等它长出回声。在系统架构、算法与真实世界的缝隙中播种探索。”',
  authorAvatar: '/avatar.jpg',
  githubUrl: 'https://github.com/jycicy',
  email: 'jycicy412@163.com',
  wechatQrUrl: '',
  alipayQrUrl: ''
}

let inflightSettingsPromise: Promise<SiteSettings> | null = null

export function useSiteSettings() {
  const settings = useState<SiteSettings>('siteSettings', () => ({ ...defaultSettings }))
  const loaded = useState<boolean>('siteSettingsLoaded', () => false)

  const refreshSettings = async (force = false) => {
    if (loaded.value && !force) return settings.value
    if (inflightSettingsPromise && !force) return inflightSettingsPromise

    inflightSettingsPromise = (async () => {
      try {
        const data = await $fetch<Partial<SiteSettings>>(useApiUrl('/site/settings'))
        if (data) {
          settings.value = { ...defaultSettings, ...data }
          loaded.value = true
        }
      } catch {
        // Fall back silently to defaults if backend is unavailable
      } finally {
        inflightSettingsPromise = null
      }
      return settings.value
    })()

    return inflightSettingsPromise
  }

  return {
    settings,
    refreshSettings
  }
}
