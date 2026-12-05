<template>
  <div class="max-w-4xl mx-auto px-6 animate-fade-in-up space-y-6">
    <div>
      <h1 class="font-serif text-3xl font-bold text-txt dark:text-txt-dark">站点与个人设置</h1>
      <p class="text-xs text-txt-secondary dark:text-txt-dark-secondary font-mono mt-1">
        修改博主名片、社交链接与真实赞赏收款码，保存后立即同步前台展示
      </p>
    </div>

    <!-- Site & Author Form -->
    <form @submit.prevent="saveSettings" class="tonal-card p-6 sm:p-8 space-y-5">
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">博主名称</label>
          <input v-model="form.authorName" type="text" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">头衔 / 签名</label>
          <input v-model="form.authorRole" type="text" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">GitHub 地址</label>
          <input v-model="form.githubUrl" type="text" class="w-full px-3.5 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">联系邮箱</label>
          <input v-model="form.email" type="email" class="w-full px-3.5 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
      </div>

      <div>
        <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">个人简介（首页名片展示）</label>
        <textarea v-model="form.authorBio" rows="3" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"></textarea>
      </div>

      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4 pt-2 border-t border-border/40 dark:border-border-dark/40">
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">微信赞赏码 URL</label>
          <div class="flex gap-2">
            <input v-model="form.wechatQrUrl" type="text" placeholder="/api/images/..." class="flex-1 min-w-0 px-3 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
            <label class="px-3 py-2 rounded-xl border border-border dark:border-border-dark text-xs cursor-pointer hover:border-accent shrink-0">
              上传
              <input type="file" accept="image/*" class="hidden" @change="(e) => uploadQr(e, 'wechatQrUrl')" />
            </label>
          </div>
        </div>

        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">支付宝赞赏码 URL</label>
          <div class="flex gap-2">
            <input v-model="form.alipayQrUrl" type="text" placeholder="/api/images/..." class="flex-1 min-w-0 px-3 py-2 rounded-xl text-xs font-mono bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
            <label class="px-3 py-2 rounded-xl border border-border dark:border-border-dark text-xs cursor-pointer hover:border-accent shrink-0">
              上传
              <input type="file" accept="image/*" class="hidden" @change="(e) => uploadQr(e, 'alipayQrUrl')" />
            </label>
          </div>
        </div>
      </div>

      <div class="flex items-center justify-between pt-2">
        <span class="text-xs font-mono text-emerald-600 dark:text-emerald-400">{{ saveMsg }}</span>
        <button type="submit" :disabled="saving" class="px-5 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold hover:opacity-90 cursor-pointer disabled:opacity-60">
          {{ saving ? '保存中...' : '保存设置' }}
        </button>
      </div>
    </form>

    <!-- Change Admin Password -->
    <form @submit.prevent="changePassword" class="tonal-card p-6 sm:p-8 space-y-4">
      <h2 class="font-serif text-xl font-bold text-txt dark:text-txt-dark">修改管理员密码</h2>
      <div class="grid grid-cols-1 sm:grid-cols-2 gap-4">
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">当前密码</label>
          <input v-model="pwd.oldPassword" type="password" required class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
        <div>
          <label class="block text-xs font-medium text-txt-secondary dark:text-txt-dark-secondary mb-1.5">新密码（至少 6 位）</label>
          <input v-model="pwd.newPassword" type="password" required minlength="6" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        </div>
      </div>
      <div class="flex items-center justify-between">
        <span class="text-xs font-mono" :class="pwdErr ? 'text-red-500' : 'text-emerald-600 dark:text-emerald-400'">{{ pwdErr || pwdMsg }}</span>
        <button type="submit" class="px-5 py-2 rounded-full border border-border dark:border-border-dark hover:border-accent text-xs font-semibold cursor-pointer">
          更新密码
        </button>
      </div>
    </form>
  </div>
</template>

<script setup>
definePageMeta({ layout: 'admin' })

const { adminFetch, ensureAuth } = useAdminAuth()
const { refreshSettings } = useSiteSettings()

const form = reactive({
  siteTitle: 'EchoGarden',
  siteSubtitle: '',
  authorName: '',
  authorRole: '',
  authorBio: '',
  authorAvatar: '/avatar.jpg',
  githubUrl: '',
  email: '',
  wechatQrUrl: '',
  alipayQrUrl: ''
})

const saving = ref(false)
const saveMsg = ref('')
const pwd = reactive({ oldPassword: '', newPassword: '' })
const pwdMsg = ref('')
const pwdErr = ref('')

onMounted(async () => {
  if (!(await ensureAuth())) return
  try {
    const data = await adminFetch('/admin/settings')
    Object.assign(form, data)
  } catch (e) {
    console.error(e)
  }
})

async function saveSettings() {
  saving.value = true
  saveMsg.value = ''
  try {
    await adminFetch('/admin/settings', { method: 'PUT', body: { ...form } })
    await refreshSettings(true)
    saveMsg.value = '设置已保存并生效'
  } finally {
    saving.value = false
  }
}

async function uploadQr(e, key) {
  const file = e.target?.files?.[0]
  if (!file) return
  try {
    const fd = new FormData()
    fd.append('file', file)
    const asset = await adminFetch('/admin/media/upload', { method: 'POST', body: fd })
    form[key] = asset.url
  } finally {
    e.target.value = ''
  }
}

async function changePassword() {
  pwdMsg.value = ''
  pwdErr.value = ''
  try {
    await adminFetch('/admin/password', { method: 'PUT', body: { ...pwd } })
    pwdMsg.value = '密码修改成功'
    pwd.oldPassword = ''
    pwd.newPassword = ''
  } catch (e) {
    pwdErr.value = e?.data?.error || '修改失败'
  }
}
</script>
