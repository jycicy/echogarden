<template>
  <div class="max-w-2xl mx-auto px-6 pt-8 pb-24 animate-fade-in-up space-y-6">
    <div>
      <h1 class="font-sans text-3xl font-bold text-txt dark:text-txt-dark">个人资料</h1>
      <p class="text-xs font-mono text-txt-secondary dark:text-txt-dark-secondary mt-1">
        自定义你的昵称、系统像素头像与登录密码
      </p>
    </div>

    <div v-if="user" class="tonal-card p-6 sm:p-8 space-y-6">
      <!-- Current Avatar + Role Header -->
      <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4 pb-5 border-b border-border/40 dark:border-border-dark/40">
        <div class="flex items-center gap-4">
          <img
            :src="displayAvatar"
            :alt="user.displayName || user.username"
            class="w-16 h-16 rounded-2xl object-cover ring-2 ring-border dark:ring-border-dark bg-black/[0.03] dark:bg-white/[0.05] shrink-0"
            :class="{ 'pixel-crisp': isPixelAvatar(displayAvatar) }"
          />
          <div>
            <div class="flex items-center gap-2">
              <p class="font-semibold text-base text-txt dark:text-txt-dark">{{ user.username }}</p>
              <span
                class="px-2 py-0.5 rounded-full text-[10px] font-mono font-semibold"
                :class="isAdmin ? 'bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113]' : 'bg-black/[0.05] dark:bg-white/[0.08] text-txt-secondary dark:text-txt-dark-secondary'"
              >
                {{ isAdmin ? 'ADMIN' : 'USER' }}
              </span>
            </div>
            <p class="text-xs text-txt-muted dark:text-txt-dark-muted mt-1">
              {{ isAdmin ? '管理员支持上传自定义图片或选用像素头像' : '普通用户可随时挑选系统极简像素头像' }}
            </p>
          </div>
        </div>

        <!-- Admin-only Custom Image Upload -->
        <label
          v-if="isAdmin"
          class="px-4 py-2 rounded-full border border-border/80 dark:border-border-dark/80 text-xs font-medium text-txt dark:text-txt-dark hover:border-txt/35 dark:hover:border-txt-dark/35 cursor-pointer apple-spring-fast inline-flex items-center gap-1.5 self-start sm:self-auto shrink-0"
        >
          <svg class="w-3.5 h-3.5" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4" />
            <polyline points="17 8 12 3 7 8" />
            <line x1="12" y1="3" x2="12" y2="15" />
          </svg>
          <span>{{ uploading ? '上传中...' : '上传自定义图片' }}</span>
          <input type="file" accept="image/*" class="hidden" @change="uploadAvatar" />
        </label>
      </div>

      <!-- Preset Pixel Avatar Gallery -->
      <div class="space-y-3">
        <div class="flex items-center justify-between gap-2">
          <span class="text-xs font-semibold text-txt dark:text-txt-dark">极简像素头像库</span>
          <span class="text-[11px] font-mono text-txt-muted dark:text-txt-dark-muted">
            {{ savingAvatar ? '切换中...' : '点击即刻更换' }}
          </span>
        </div>

        <div class="grid grid-cols-4 sm:grid-cols-8 gap-2.5">
          <button
            v-for="preset in PRESET_AVATARS"
            :key="preset.url"
            type="button"
            :disabled="savingAvatar"
            :title="preset.label"
            :aria-label="`选择「${preset.label}」像素头像`"
            :aria-pressed="form.avatarUrl === preset.url"
            @click="selectPresetAvatar(preset)"
            class="group relative p-1.5 rounded-2xl border transition-all duration-200 cursor-pointer flex flex-col items-center gap-1 disabled:opacity-60"
            :class="
              form.avatarUrl === preset.url
                ? 'border-[#141413] dark:border-[#F4F3EF] ring-2 ring-[#141413]/15 dark:ring-[#F4F3EF]/20 bg-black/[0.04] dark:bg-white/[0.08]'
                : 'border-border/70 dark:border-border-dark/70 hover:border-txt/35 dark:hover:border-txt-dark/35 hover:-translate-y-0.5 bg-bg/60 dark:bg-bg-dark/40'
            "
          >
            <img
              :src="preset.url"
              :alt="preset.label"
              class="w-11 h-11 rounded-xl pixel-crisp object-cover"
            />
            <span class="text-[10px] font-mono text-txt-secondary dark:text-txt-dark-secondary truncate max-w-full">
              {{ preset.label }}
            </span>
            <span
              v-if="form.avatarUrl === preset.url"
              class="absolute -top-1 -right-1 w-4 h-4 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] flex items-center justify-center text-[9px] font-bold shadow-xs"
              aria-hidden="true"
            >
              ✓
            </span>
          </button>
        </div>
      </div>

      <!-- Profile Form -->
      <form @submit.prevent="saveProfile" class="space-y-4 pt-2 border-t border-border/40 dark:border-border-dark/40">
        <div class="grid sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs text-txt-secondary dark:text-txt-dark-secondary mb-1">显示昵称</label>
            <input v-model="form.displayName" type="text" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent" />
          </div>
          <div>
            <label class="block text-xs text-txt-secondary dark:text-txt-dark-secondary mb-1">邮箱</label>
            <input v-model="form.email" type="email" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent" />
          </div>
        </div>
        <div>
          <label class="block text-xs text-txt-secondary dark:text-txt-dark-secondary mb-1">个人签名</label>
          <textarea v-model="form.bio" rows="2" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent"></textarea>
        </div>
        <div class="flex items-center justify-end">
          <button type="submit" class="px-5 py-2 rounded-full bg-[#141413] dark:bg-[#F4F3EF] text-[#FAF9F7] dark:text-[#111113] text-xs font-semibold hover:opacity-90 active:scale-95 apple-spring-fast cursor-pointer">保存资料</button>
        </div>
      </form>
    </div>

    <form v-if="user" @submit.prevent="updatePassword" class="tonal-card p-6 sm:p-8 space-y-4">
      <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark">修改密码</h2>
      <div class="grid sm:grid-cols-2 gap-4">
        <input v-model="pwd.oldPassword" type="password" required placeholder="当前密码" class="px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent" />
        <input v-model="pwd.newPassword" type="password" required minlength="6" placeholder="新密码（至少6位）" class="px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 text-txt dark:text-txt-dark outline-none focus:border-accent" />
      </div>
      <div class="flex items-center justify-end">
        <button type="submit" class="px-5 py-2 rounded-full border border-border dark:border-border-dark hover:border-txt/35 dark:hover:border-txt-dark/35 text-xs font-semibold text-txt dark:text-txt-dark cursor-pointer transition-colors">更新密码</button>
      </div>
    </form>
  </div>
</template>

<script setup>
useHead({ title: '个人资料 | EchoGarden' })

const router = useRouter()
const { token, user, isAdmin, authFetch, fetchMe, openAuthModal } = useAuth()
const toast = useToast()

const PRESET_AVATARS = [
  { url: '/avatars/pixel-cat.svg', label: '像素黑猫' },
  { url: '/avatars/pixel-ghost.svg', label: '回声幽灵' },
  { url: '/avatars/pixel-sprout.svg', label: '花园嫩芽' },
  { url: '/avatars/pixel-bot.svg', label: '极简小机' },
  { url: '/avatars/pixel-fox.svg', label: '赤陶狐狸' },
  { url: '/avatars/pixel-moon.svg', label: '星夜新月' },
  { url: '/avatars/pixel-coffee.svg', label: '热气咖啡' },
  { url: '/avatars/pixel-planet.svg', label: '轨道星球' }
]

const form = reactive({ displayName: '', email: '', avatarUrl: '', bio: '' })
const uploading = ref(false)
const savingAvatar = ref(false)
const pwd = reactive({ oldPassword: '', newPassword: '' })

const displayAvatar = computed(() =>
  form.avatarUrl || (isAdmin.value ? '/avatar.jpg' : '/avatars/pixel-cat.svg')
)

function isPixelAvatar(url) {
  return typeof url === 'string' && url.startsWith('/avatars/pixel-')
}

onMounted(async () => {
  const profile = await fetchMe()
  // Only bounce to login when there is really no session; a transient
  // network failure keeps the token and should not kick the user out.
  if (!profile && !token.value) {
    openAuthModal('login')
    router.replace('/')
    return
  }
  if (profile) {
    form.displayName = profile.displayName || ''
    form.email = profile.email || ''
    form.avatarUrl = profile.avatarUrl || ''
    form.bio = profile.bio || ''
  }
})

async function selectPresetAvatar(preset) {
  if (savingAvatar.value || form.avatarUrl === preset.url) return
  savingAvatar.value = true
  try {
    const updated = await authFetch('/auth/profile', {
      method: 'PUT',
      body: { avatarUrl: preset.url }
    })
    user.value = updated
    form.avatarUrl = updated.avatarUrl || preset.url
    toast.success(`已更换为「${preset.label}」头像`)
  } catch (err) {
    toast.error(err?.data?.error || '更换头像失败')
  } finally {
    savingAvatar.value = false
  }
}

async function uploadAvatar(e) {
  if (!isAdmin.value) return
  const file = e.target?.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const updated = await authFetch('/auth/avatar', { method: 'POST', body: fd })
    user.value = updated
    form.avatarUrl = updated.avatarUrl
    toast.success('自定义头像已上传')
  } catch (err) {
    toast.error(err?.data?.error || '头像上传失败')
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}

async function saveProfile() {
  try {
    const payload = {
      displayName: form.displayName,
      email: form.email,
      bio: form.bio
    }
    const updated = await authFetch('/auth/profile', { method: 'PUT', body: payload })
    user.value = updated
    toast.success('资料已保存')
  } catch (err) {
    toast.error(err?.data?.error || '保存资料失败')
  }
}

async function updatePassword() {
  try {
    await authFetch('/auth/password', { method: 'PUT', body: { ...pwd } })
    toast.success('密码已更新')
    pwd.oldPassword = ''
    pwd.newPassword = ''
  } catch (e) {
    toast.error(e?.data?.error || '更新失败')
  }
}
</script>

<style scoped>
.pixel-crisp {
  image-rendering: pixelated;
  image-rendering: crisp-edges;
}
</style>
