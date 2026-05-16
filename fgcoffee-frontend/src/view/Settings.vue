<template>
  <div class="settings-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">个人信息</span>
      </div>
    </header>

    <main class="settings-body">
      <!-- 头像区域 -->
      <section class="profile-section">
        <div class="avatar-wrapper" @click="triggerAvatar">
          <div class="avatar">
            <img v-if="avatarPreview" :src="avatarPreview" alt="头像" />
            <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
          </div>
          <div class="avatar-edit-badge">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
              <path d="M12 20h9"/>
              <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4L16.5 3.5z"/>
            </svg>
          </div>
        </div>
        <input
          ref="avatarInput"
          type="file"
          accept="image/*"
          class="file-input-hidden"
          @change="onAvatarChange"
        />
        <h2 class="profile-name">{{ profile.nickname || '未设置昵称' }}</h2>
      </section>

      <!-- 个人信息 -->
      <section class="card">
        <h3 class="card-heading">个人信息</h3>
        <div class="form-list">
          <div class="form-item">
            <label class="item-label">昵称</label>
            <input
              type="text"
              v-model="profile.nickname"
              class="item-input"
              placeholder="请输入昵称"
              maxlength="20"
            />
          </div>
          <div class="form-item">
            <label class="item-label">邮箱</label>
            <div class="item-value-row">
              <span class="item-value">{{ profile.email || '未设置' }}</span>
            </div>
          </div>
        </div>
        <button class="save-row-btn" @click="saveProfile" :disabled="saving || avatarUploading">
          {{ saving || avatarUploading ? '保存中...' : '保存修改' }}
        </button>
      </section>

      <!-- 手机号 -->
      <section class="card">
        <h3 class="card-heading">手机号</h3>
        <div class="form-list">
          <div class="form-item">
            <label class="item-label">当前手机号</label>
            <div class="item-value-row">
              <span class="item-value">{{ maskPhone(profile.phone) }}</span>
              <button class="item-action" @click="showPhoneEdit = !showPhoneEdit">
                {{ showPhoneEdit ? '取消' : '更改' }}
              </button>
            </div>
          </div>
          <template v-if="showPhoneEdit">
            <div class="form-item">
              <label class="item-label">新手机号</label>
              <input
                type="text"
                v-model="phoneForm.newPhone"
                class="item-input"
                placeholder="请输入新手机号"
                maxlength="11"
              />
            </div>
            <div class="form-item">
              <label class="item-label">验证码</label>
              <div class="verify-row">
                <input
                  type="text"
                  v-model="phoneForm.verifyCode"
                  class="item-input flex-1"
                  placeholder="请输入验证码"
                  maxlength="6"
                />
                <button
                  class="verify-btn"
                  @click="sendSmsCode"
                  :disabled="smsCountdown > 0"
                >
                  {{ smsCountdown > 0 ? `${smsCountdown}s` : '获取验证码' }}
                </button>
              </div>
            </div>
            <button class="save-row-btn" @click="confirmPhoneChange">确认更改</button>
          </template>
        </div>
      </section>

      <!-- 密码 -->
      <section class="card">
        <h3 class="card-heading">登录密码</h3>
        <div class="form-list">
          <div class="form-item">
            <button class="full-row-btn" @click="showPwdEdit = !showPwdEdit">
              <span>{{ showPwdEdit ? '取消修改' : '修改密码' }}</span>
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="9 18 15 12 9 6"/>
              </svg>
            </button>
          </div>
          <template v-if="showPwdEdit">
            <div class="form-item">
              <label class="item-label">当前密码</label>
              <input
                type="password"
                v-model="pwdForm.oldPassword"
                class="item-input"
                placeholder="请输入当前密码"
              />
            </div>
            <div class="form-item">
              <label class="item-label">新密码</label>
              <input
                type="password"
                v-model="pwdForm.newPassword"
                class="item-input"
                placeholder="请输入新密码"
              />
            </div>
            <div class="form-item">
              <label class="item-label">确认新密码</label>
              <input
                type="password"
                v-model="pwdForm.confirmPassword"
                class="item-input"
                placeholder="请再次输入新密码"
              />
            </div>
            <button class="save-row-btn" @click="confirmPwdChange">确认修改</button>
          </template>
        </div>
      </section>

    </main>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE, getImageUrl } from '../api.js'

const router = useRouter()
const userId = ref(sessionStorage.getItem('userId') || '')

const avatarInput = ref(null)
const avatarPreview = ref(null)
const avatarFile = ref(null)
const avatarUploading = ref(false)
const saving = ref(false)

const profile = reactive({
  nickname: '',
  email: '',
  phone: ''
})

const getAvatarUrl = (image) => getImageUrl(image)

const loadProfile = async () => {
  if (!userId.value) return
  try {
    const res = await fetch(`${API_BASE}/user/profile?userId=${userId.value}`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      profile.nickname = json.data.username || ''
      profile.email = json.data.email || ''
      profile.phone = json.data.phone || ''
      if (json.data.image) {
        avatarPreview.value = getAvatarUrl(json.data.image)
      }
    }
  } catch (e) {
    console.error('加载个人信息失败', e)
  }
}

const triggerAvatar = () => {
  avatarInput.value.click()
}

const onAvatarChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  avatarFile.value = file
  const reader = new FileReader()
  reader.onload = (ev) => {
    avatarPreview.value = ev.target.result
  }
  reader.readAsDataURL(file)
}

const saveProfile = async () => {
  if (!userId.value) return
  saving.value = true

  let imageUrl = null

  if (avatarFile.value) {
    imageUrl = await uploadAvatar()
    if (!imageUrl) {
      saving.value = false
      return
    }
  }

  try {
    const body = {
      id: String(userId.value),
      nickname: profile.nickname
    }
    if (imageUrl) body.image = imageUrl

    const res = await fetch(`${API_BASE}/user/profile`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    })
    const json = await res.json()
    if (json.code === 200) {
      sessionStorage.setItem('username', profile.nickname)
      if (imageUrl) {
        sessionStorage.setItem('image', imageUrl)
        avatarPreview.value = getAvatarUrl(imageUrl)
      }
      avatarFile.value = null
    }
  } catch (e) {
    console.error('保存失败', e)
  } finally {
    saving.value = false
  }
}

const uploadAvatar = async () => {
  avatarUploading.value = true
  try {
    const formData = new FormData()
    formData.append('file', avatarFile.value)
    const res = await fetch(`${API_BASE}/upload`, {
      method: 'POST',
      body: formData
    })
    const json = await res.json()
    if (json.code === 200) {
      return json.data
    }
  } catch (e) {
    console.error('头像上传失败', e)
  } finally {
    avatarUploading.value = false
  }
  return null
}

const maskPhone = (phone) => {
  if (!phone || phone.length < 11) return phone
  return phone.slice(0, 3) + '****' + phone.slice(7)
}

const showPhoneEdit = ref(false)
const smsCountdown = ref(0)
const phoneForm = reactive({
  newPhone: '',
  verifyCode: ''
})

const sendSmsCode = () => {
  if (!phoneForm.newPhone || phoneForm.newPhone.length < 11) {
    return
  }
  smsCountdown.value = 60
  const timer = setInterval(() => {
    smsCountdown.value--
    if (smsCountdown.value <= 0) clearInterval(timer)
  }, 1000)
}

const confirmPhoneChange = () => {
  if (!phoneForm.newPhone || !phoneForm.verifyCode) {
    return
  }
  profile.phone = phoneForm.newPhone
  showPhoneEdit.value = false
  phoneForm.newPhone = ''
  phoneForm.verifyCode = ''
}

const showPwdEdit = ref(false)
const pwdForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const confirmPwdChange = () => {
  if (!pwdForm.oldPassword || !pwdForm.newPassword || !pwdForm.confirmPassword) {
    return
  }
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    return
  }
  showPwdEdit.value = false
  pwdForm.oldPassword = ''
  pwdForm.newPassword = ''
  pwdForm.confirmPassword = ''
}

const goBack = () => {
  router.back()
}

onMounted(() => {
  loadProfile()
})
</script>

<style scoped>
.settings-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-border:    #e8e0d5;
  --color-danger:    #ff453a;
  --radius-md:       16px;
  --ease-out:        cubic-bezier(.16,1,.3,1);

  min-height: 100vh;
  background: var(--color-bg);
  color: var(--color-text);
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', sans-serif;
}

/* ---- Topbar ---- */
.topbar {
  display: flex;
  align-items: center;
  height: 52px;
  padding: 0 16px;
  background: rgba(255,252,248,.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 50;
}

.topbar-start {
  display: flex;
  align-items: center;
  gap: 10px;
}

.topbar-title {
  font-size: 17px;
  font-weight: 600;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: #f0e8db;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background .2s;
}

.btn-icon:hover { background: #e5dbcf; }

.file-input-hidden { display: none; }

/* ---- Body ---- */
.settings-body {
  max-width: 560px;
  margin: 0 auto;
  padding: 24px 16px;
}

/* ---- Profile Section ---- */
.profile-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 0 28px;
}

.avatar-wrapper {
  position: relative;
  cursor: pointer;
}

.avatar {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  overflow: hidden;
}

.avatar svg {
  width: 40px;
  height: 40px;
}

.avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-edit-badge {
  position: absolute;
  bottom: -2px;
  right: -2px;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  background: var(--color-accent);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 2px 6px rgba(0,0,0,.15);
}

.profile-name {
  font-size: 20px;
  font-weight: 600;
  margin: 14px 0 0;
}

/* ---- Card ---- */
.card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 16px 18px;
  margin-bottom: 12px;
}

.card-heading {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 12px;
}

/* ---- Form List ---- */
.form-list {
  display: flex;
  flex-direction: column;
}

.form-item {
  padding: 12px 0;
  border-bottom: 1px solid #f8f4ef;
}

.form-item:last-child {
  border-bottom: none;
}

.item-label {
  display: block;
  font-size: 13px;
  color: var(--color-secondary);
  margin-bottom: 6px;
}

.item-input {
  width: 100%;
  padding: 10px 0;
  border: none;
  font-size: 16px;
  color: var(--color-text);
  background: transparent;
  outline: none;
}

.item-input::placeholder {
  color: #b8a99c;
}

.item-value-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.item-value {
  font-size: 16px;
}

.item-action {
  border: none;
  background: none;
  color: #5c3d2e;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
}

/* ---- Verify Row ---- */
.verify-row {
  display: flex;
  gap: 10px;
}

.flex-1 { flex: 1; }

.verify-btn {
  padding: 10px 14px;
  border: none;
  border-radius: 10px;
  background: var(--color-accent);
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: background .2s;
}

.verify-btn:hover { background: #4a3024; }
.verify-btn:disabled {
  background: #d5cdc4;
  cursor: not-allowed;
}

.save-row-btn {
  width: 100%;
  padding: 12px;
  border: none;
  border-radius: 10px;
  background: var(--color-accent);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  margin-top: 4px;
  transition: background .2s;
}

.save-row-btn:hover { background: #4a3024; }
.save-row-btn:disabled {
  background: #d5cdc4;
  cursor: not-allowed;
}

/* ---- Full Row Btn ---- */
.full-row-btn {
  width: 100%;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border: none;
  background: none;
  padding: 4px 0;
  font-size: 15px;
  color: #5c3d2e;
  cursor: pointer;
}

</style>