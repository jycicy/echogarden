<template>
  <div class="max-w-2xl mx-auto px-6 pt-8 pb-24 animate-fade-in-up space-y-6">
    <div>
      <h1 class="font-sans text-3xl font-bold text-txt dark:text-txt-dark">个人资料</h1>
      <p class="text-xs font-mono text-txt-secondary dark:text-txt-dark-secondary mt-1">
        自定义你的昵称、头像与密码
      </p>
    </div>

    <div v-if="user" class="tonal-card p-6 sm:p-8 space-y-5">
      <div class="flex items-center gap-4">
        <img :src="form.avatarUrl || '/avatar.jpg'" class="w-16 h-16 rounded-full object-cover ring-2 ring-accent/30" />
        <div>
          <p class="font-semibold text-base text-txt dark:text-txt-dark">{{ user.username }}</p>
          <p class="text-xs font-mono text-txt-muted dark:text-txt-dark-muted mb-2">角色：{{ user.role }}</p>
          <label class="px-3 py-1 rounded-full border border-border dark:border-border-dark text-xs cursor-pointer hover:border-accent">
            {{ uploading ? '上传中...' : '更换头像' }}
            <input type="file" accept="image/*" class="hidden" @change="uploadAvatar" />
          </label>
        </div>
      </div>

      <form @submit.prevent="saveProfile" class="space-y-4">
        <div class="grid sm:grid-cols-2 gap-4">
          <div>
            <label class="block text-xs text-txt-secondary mb-1">显示昵称</label>
            <input v-model="form.displayName" type="text" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
          </div>
          <div>
            <label class="block text-xs text-txt-secondary mb-1">邮箱</label>
            <input v-model="form.email" type="email" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
          </div>
        </div>
        <div>
          <label class="block text-xs text-txt-secondary mb-1">个人签名</label>
          <textarea v-model="form.bio" rows="2" class="w-full px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent"></textarea>
        </div>
        <div class="flex items-center justify-between">
          <span class="text-xs font-mono text-emerald-500">{{ msg }}</span>
          <button type="submit" class="px-5 py-2 rounded-full bg-accent dark:bg-accent-dark text-white text-xs font-semibold cursor-pointer">保存资料</button>
        </div>
      </form>
    </div>

    <form v-if="user" @submit.prevent="updatePassword" class="tonal-card p-6 sm:p-8 space-y-4">
      <h2 class="font-sans text-lg font-bold text-txt dark:text-txt-dark">修改密码</h2>
      <div class="grid sm:grid-cols-2 gap-4">
        <input v-model="pwd.oldPassword" type="password" required placeholder="当前密码" class="px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
        <input v-model="pwd.newPassword" type="password" required minlength="6" placeholder="新密码（至少6位）" class="px-3.5 py-2 rounded-xl text-sm bg-bg/70 dark:bg-bg-dark/60 border border-border/80 dark:border-border-dark/80 outline-none focus:border-accent" />
      </div>
      <div class="flex items-center justify-between">
        <span class="text-xs font-mono" :class="pwdErr ? 'text-red-500' : 'text-emerald-500'">{{ pwdErr || pwdMsg }}</span>
        <button type="submit" class="px-5 py-2 rounded-full border border-border dark:border-border-dark hover:border-accent text-xs font-semibold cursor-pointer">更新密码</button>
      </div>
    </form>
  </div>
</template>

<script setup>
const router = useRouter()
const { token, user, authFetch, fetchMe, openAuthModal } = useAuth()

const form = reactive({ displayName: '', email: '', avatarUrl: '', bio: '' })
const uploading = ref(false)
const msg = ref('')
const pwd = reactive({ oldPassword: '', newPassword: '' })
const pwdMsg = ref('')
const pwdErr = ref('')

onMounted(async () => {
  const profile = await fetchMe()
  // Only bounce to login when there is really no session; a transient
  // network failure keeps the token and should not kick the user out.
  if (!profile && !token.value) {
    openAuthModal('login')
    router.replace('/')
    return
  }
  form.displayName = profile.displayName || ''
  form.email = profile.email || ''
  form.avatarUrl = profile.avatarUrl || ''
  form.bio = profile.bio || ''
})

async function uploadAvatar(e) {
  const file = e.target?.files?.[0]
  if (!file) return
  uploading.value = true
  try {
    const fd = new FormData()
    fd.append('file', file)
    const updated = await authFetch('/auth/avatar', { method: 'POST', body: fd })
    user.value = updated
    form.avatarUrl = updated.avatarUrl
    msg.value = '头像已更新'
  } finally {
    uploading.value = false
    e.target.value = ''
  }
}

async function saveProfile() {
  msg.value = ''
  const updated = await authFetch('/auth/profile', { method: 'PUT', body: { ...form } })
  user.value = updated
  msg.value = '资料已保存'
}

async function updatePassword() {
  pwdMsg.value = ''
  pwdErr.value = ''
  try {
    await authFetch('/auth/password', { method: 'PUT', body: { ...pwd } })
    pwdMsg.value = '密码已更新'
    pwd.oldPassword = ''
    pwd.newPassword = ''
  } catch (e) {
    pwdErr.value = e?.data?.error || '更新失败'
  }
}
</script>
