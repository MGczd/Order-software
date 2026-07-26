<template>
  <div class="home-container">
    <!-- 顶部导航栏 -->
    <header class="navbar">
      <div class="logo">福阁咖啡</div>
      <div class="nav-right">
        <template v-if="loggedInUser">
          <div class="export-dropdown" ref="commentDropdownRef">
            <button class="export-btn" @click="toggleCommentMenu">
              备注
              <svg class="export-arrow" :class="{ open: commentMenuOpen }" width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
                <polyline points="6 9 12 15 18 9"/>
              </svg>
            </button>
            <div v-if="commentMenuOpen" class="export-menu">
              <button class="export-menu-item" @click="openAddComment">添加备注</button>
              <button class="export-menu-item" @click="goComments">查看备注</button>
            </div>
          </div>
          <div class="user-info" ref="userMenuRef">
            <div class="user-avatar" @click="toggleDropdown">
              <img v-if="sessionImage" :src="getAvatarUrl(sessionImage)" alt="头像" />
              <span v-else>{{ avatarLetter }}</span>
            </div>
            <span class="user-name">{{ loggedInUser }}</span>
            <svg
              class="dropdown-arrow"
              :class="{ open: dropdownOpen }"
              width="12" height="12" viewBox="0 0 24 24" fill="none"
              stroke="currentColor" stroke-width="2.5" stroke-linecap="round"
            >
              <polyline points="6 9 12 15 18 9"/>
            </svg>
            <Transition name="dropdown-fade">
              <div v-if="dropdownOpen" class="dropdown-menu">
                <div class="dropdown-user">
                  <div class="dropdown-avatar">
                    <img v-if="sessionImage" :src="getAvatarUrl(sessionImage)" alt="头像" />
                    <span v-else>{{ avatarLetter }}</span>
                  </div>
                  <div>
                    <div class="dropdown-name">{{ loggedInUser }}</div>
                    <div class="dropdown-email">{{ sessionEmail }}</div>
                  </div>
                </div>
                <div class="dropdown-divider"></div>
                <button class="dropdown-item" @click.stop="goBillsFromDropdown">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <rect x="2" y="3" width="20" height="18" rx="2" ry="2"/>
                    <line x1="6" y1="8" x2="18" y2="8"/>
                    <line x1="6" y1="12" x2="18" y2="12"/>
                    <line x1="6" y1="16" x2="12" y2="16"/>
                  </svg>
                  <span>账单信息</span>
                </button>
                <div class="dropdown-divider"></div>
                <button class="dropdown-item" @click.stop="goSettings">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                  <span>个人信息</span>
                </button>
                <button class="dropdown-item" @click.stop="openManageModal">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                  <span>管理信息</span>
                </button>
                <div class="dropdown-divider"></div>
                <button class="dropdown-item logout" @click.stop="handleLogout">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round">
                    <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
                    <polyline points="16 17 21 12 16 7"/>
                    <line x1="21" y1="12" x2="9" y2="12"/>
                  </svg>
                  <span>退出登录</span>
                </button>
              </div>
            </Transition>
          </div>
        </template>
        <button v-else class="login-button" @click="openLoginModal">登录</button>
      </div>
    </header>
    
    <!-- 中间内容区域 -->
    <main class="main-content">
      <div class="action-buttons">
        <button class="action-button order-btn" @click="handleOrder">
          下单
        </button>
        <button class="action-button checkout-btn" @click="handleCheckout">
          结账
        </button>
      </div>
    </main>

    <!-- 登录弹窗 -->
    <Teleport to="body">
      <div v-if="showLoginModal" class="modal-overlay" @click.self="closeLoginModal">
        <div class="modal-card" :class="{ shake: shakeCard }">
          <button class="modal-close-btn" @click="closeLoginModal" aria-label="关闭">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>

          <template v-if="modalTab === 'login'">
            <div class="modal-head">
              <div class="modal-logo">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/>
                  <polyline points="10 17 15 12 10 7"/>
                  <line x1="15" y1="12" x2="3" y2="12"/>
                </svg>
              </div>
              <h2>欢迎回来</h2>
              <p>登录您的账户</p>
            </div>

            <form @submit.prevent="handleLogin" class="modal-form">
              <div class="field">
                <span class="field-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                </span>
                <input type="text" v-model="loginForm.account" placeholder="邮箱或用户名均可" required />
              </div>
              <div class="field">
                <span class="field-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </span>
                <input :type="showPwd ? 'text' : 'password'" v-model="loginForm.password" placeholder="请输入密码" required />
                <button type="button" class="toggle-pwd" @click="showPwd = !showPwd">
                  {{ showPwd ? '隐藏' : '显示' }}
                </button>
              </div>
              <div class="modal-options">
                <label class="remember">
                  <input type="checkbox" v-model="loginForm.remember" />
                  <span>记住我</span>
                </label>
                <a href="#" @click.prevent>忘记密码？</a>
              </div>
              <button type="submit" class="modal-submit" :disabled="loginLoading">
                <span v-if="loginSuccess">登录成功 ✓</span>
                <span v-else-if="loginLoading">登录中...</span>
                <span v-else>立即登录</span>
              </button>
            </form>

            <p class="modal-switch">
              还没有账户？
              <button class="link-btn" @click="modalTab = 'register'">立即注册</button>
            </p>
          </template>

          <template v-if="modalTab === 'register'">
            <div class="modal-head">
              <h2>创建账户</h2>
              <p>注册以开始点餐</p>
            </div>

            <form @submit.prevent="handleRegister" class="modal-form">
              <div class="field">
                <span class="field-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                    <circle cx="12" cy="7" r="4"/>
                  </svg>
                </span>
                <input type="text" v-model="registerForm.nickname" placeholder="请输入昵称" required />
              </div>
              <div class="field">
                <span class="field-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="2" y="4" width="20" height="16" rx="2"/>
                    <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/>
                  </svg>
                </span>
                <input type="email" v-model="registerForm.email" placeholder="请输入您的邮箱" required />
              </div>
              <div class="field">
                <span class="field-icon">
                  <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </span>
                <input :type="showPwd ? 'text' : 'password'" v-model="registerForm.password" placeholder="请输入密码" required />
                <button type="button" class="toggle-pwd" @click="showPwd = !showPwd">
                  {{ showPwd ? '隐藏' : '显示' }}
                </button>
              </div>
              <button type="submit" class="modal-submit">注册</button>
            </form>

            <p class="modal-switch">
              已有账户？
              <button class="link-btn" @click="modalTab = 'login'">立即登录</button>
            </p>
          </template>
        </div>
      </div>
    </Teleport>

    <!-- 添加备注弹窗 -->
    <Teleport to="body">
      <div v-if="showAddCommentModal" class="modal-overlay" @click.self="showAddCommentModal = false">
        <div class="modal-card" style="max-width:400px">
          <button class="modal-close-btn" @click="showAddCommentModal = false" aria-label="关闭">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
              <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
          <h2 style="font-size:18px;font-weight:600;margin-bottom:16px">添加备注</h2>
          <textarea v-model="commentForm.text" class="comment-textarea" placeholder="请输入备注内容" rows="4" maxlength="200"></textarea>
          <span class="comment-char-count">{{ commentForm.text.length }}/200</span>
          <button class="modal-submit comment-submit-btn" @click="submitComment" :disabled="commentSubmitting">
            {{ commentSubmitting ? '提交中...' : '确认添加' }}
          </button>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE, getImageUrl } from '../api.js'

const router = useRouter()

const handleOrder = () => {
  router.push('/order')
}

const handleCheckout = () => {
  router.push('/checkout')
}

const goBills = () => {
  router.push('/bills')
}

const goBillsFromDropdown = () => {
  dropdownOpen.value = false
  router.push('/bills')
}

const showLoginModal = ref(false)
const modalTab = ref('login')
const showPwd = ref(false)
const shakeCard = ref(false)
const loginLoading = ref(false)
const loginSuccess = ref(false)
const loggedInUser = ref('')
const sessionImage = ref(sessionStorage.getItem('image') || '')
const avatarLetter = computed(() => {
  return loggedInUser.value ? loggedInUser.value.charAt(0).toUpperCase() : ''
})

const loginForm = reactive({
  account: '',
  password: '',
  remember: false
})

const registerForm = reactive({
  nickname: '',
  email: '',
  password: ''
})

const openLoginModal = () => {
  modalTab.value = 'login'
  showLoginModal.value = true
}

const closeLoginModal = () => {
  showLoginModal.value = false
}

const handleLogin = async () => {
  if (!loginForm.account || !loginForm.password) {
    shakeCard.value = true
    setTimeout(() => shakeCard.value = false, 500)
    return
  }
  loginLoading.value = true
  console.log('[Login] Sending POST to /api/login with:', { account: loginForm.account })
  try {
    const response = await fetch(`${API_BASE}/login`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ account: loginForm.account, password: loginForm.password })
    })
    console.log('[Login] Response status:', response.status)
    if (!response.ok) {
      const err = await response.json().catch(() => ({}))
      throw new Error(err.message || '登录失败')
    }
    const json = await response.json()
    console.log('[Login] Response body:', json)
    if (json.code === 200 && json.data) {
      sessionStorage.setItem('loggedIn', 'true')
      sessionStorage.setItem('username', json.data.username)
      sessionStorage.setItem('email', json.data.email || '')
      sessionStorage.setItem('userId', json.data.id || '')
      sessionStorage.setItem('image', json.data.image || '')
      sessionEmail.value = json.data.email || ''
      sessionImage.value = json.data.image || ''
      loggedInUser.value = json.data.username
      loginSuccess.value = true
      setTimeout(() => {
        closeLoginModal()
        loginSuccess.value = false
      }, 1000)
    }
  } catch (error) {
    console.error('[Login] Error:', error)
  } finally {
    loginLoading.value = false
  }
}

const handleRegister = async () => {
  if (!registerForm.email || !registerForm.password || !registerForm.nickname) {
    shakeCard.value = true
    setTimeout(() => shakeCard.value = false, 500)
    return
  }
  console.log('[Register] Sending POST to /api/register with:', { nickname: registerForm.nickname, email: registerForm.email })
  try {
    const response = await fetch(`${API_BASE}/register`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(registerForm)
    })
    console.log('[Register] Response status:', response.status)
    const json = await response.json()
    console.log('[Register] Response body:', json)
    if (json.code === 200) {
      modalTab.value = 'login'
    }
  } catch (error) {
    console.error('[Register] Error:', error)
  }
}

const dropdownOpen = ref(false)
const userMenuRef = ref(null)

// 备注相关
const commentMenuOpen = ref(false)
const commentDropdownRef = ref(null)
const showAddCommentModal = ref(false)
const commentSubmitting = ref(false)
const commentForm = reactive({ text: '' })
const sessionEmail = ref(sessionStorage.getItem('email') || '')

const toggleDropdown = () => {
  dropdownOpen.value = !dropdownOpen.value
}

const closeDropdown = (e) => {
  if (userMenuRef.value && !userMenuRef.value.contains(e.target)) {
    dropdownOpen.value = false
  }
  if (commentDropdownRef.value && !commentDropdownRef.value.contains(e.target)) {
    commentMenuOpen.value = false
  }
}

const goSettings = () => {
  dropdownOpen.value = false
  router.push('/settings')
}

// 备注功能
const toggleCommentMenu = () => {
  commentMenuOpen.value = !commentMenuOpen.value
}

const openAddComment = () => {
  commentMenuOpen.value = false
  commentForm.text = ''
  showAddCommentModal.value = true
}

const goComments = () => {
  commentMenuOpen.value = false
  router.push('/comments')
}

const submitComment = async () => {
  if (!commentForm.text.trim()) return
  commentSubmitting.value = true
  try {
    const res = await fetch(`${API_BASE}/comment/add`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ comment: commentForm.text.trim() })
    })
    const json = await res.json()
    if (json.code === 200) {
      showAddCommentModal.value = false
      commentForm.text = ''
    } else {
      alert(json.message || '添加失败')
    }
  } catch (e) {
    alert('网络错误')
  }
  commentSubmitting.value = false
}

const getAvatarUrl = (image) => getImageUrl(image)

const openManageModal = () => {
  dropdownOpen.value = false
  router.push('/manage')
}

const handleLogout = () => {
  sessionStorage.removeItem('loggedIn')
  sessionStorage.removeItem('username')
  sessionStorage.removeItem('email')
  sessionStorage.removeItem('userId')
  sessionStorage.removeItem('image')
  loggedInUser.value = ''
  sessionImage.value = ''
  dropdownOpen.value = false
}

onMounted(() => {
  if (sessionStorage.getItem('loggedIn') === 'true') {
    loggedInUser.value = sessionStorage.getItem('username') || ''
    sessionEmail.value = sessionStorage.getItem('email') || ''
    sessionImage.value = sessionStorage.getItem('image') || ''
  }
  document.addEventListener('click', closeDropdown)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', closeDropdown)
})
</script>

<style scoped>
.home-container {
  width: 100%;
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: #faf7f2;
}

.navbar {
  width: 100%;
  height: 60px;
  background-color: rgba(255,252,248,.85);
  backdrop-filter: blur(20px);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 20px;
  box-shadow: 0 1px 3px rgba(0,0,0,.04);
}

.logo {
  font-size: 24px;
  font-weight: normal;
  color: #3d322b;
  font-family: 'KaiTi', 'STKaiti', 'AR PL UKai CN', 'Noto Serif SC', serif;
  letter-spacing: 4px;
}

.nav-right {
  display: flex;
  align-items: center;
}

.export-btn {
  padding: 8px 16px;
  background-color: #5c3d2e;
  color: #fffcf8;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  margin-right: 12px;
  transition: all 0.2s ease;
}

.export-btn:hover:not(:disabled) {
  background-color: #4a3024;
}

.export-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.export-btn .export-arrow {
  margin-left: 4px;
  transition: transform .2s;
}

.export-btn .export-arrow.open {
  transform: rotate(180deg);
}

.export-dropdown {
  position: relative;
  display: inline-block;
  margin-right: 12px;
}

.export-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 6px;
  background: #fffcf8;
  border: 1px solid #e8e0d5;
  border-radius: 10px;
  box-shadow: 0 8px 24px rgba(92,61,46,.12);
  z-index: 100;
  min-width: 120px;
  overflow: hidden;
}

.export-menu-item {
  display: block;
  width: 100%;
  padding: 10px 16px;
  border: none;
  background: transparent;
  font-size: 13px;
  color: #3d322b;
  cursor: pointer;
  text-align: left;
  transition: background .15s;
}

.export-menu-item:hover {
  background: #f0e8db;
}

.login-button {
  padding: 8px 16px;
  background-color: #fffcf8;
  color: #3d322b;
  border: 1px solid #d5cdc4;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.2s ease;
}

.login-button:hover {
  background-color: #f0e8db;
  border-color: #5c3d2e;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
  cursor: pointer;
}

.user-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5c3d2e 0%, #8b6f4e 100%);
  color: #fff;
  font-size: 14px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
  transition: transform .2s;
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-avatar:hover {
  transform: scale(1.08);
}

.user-name {
  font-size: 14px;
  font-weight: 500;
  color: #3d322b;
  max-width: 100px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.dropdown-arrow {
  color: #9b8c7d;
  transition: transform .2s;
  flex-shrink: 0;
}

.dropdown-arrow.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: calc(100% + 8px);
  right: 0;
  width: 220px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 8px 32px rgba(0,0,0,.12);
  padding: 6px;
  z-index: 100;
  transform-origin: top right;
}

.dropdown-fade-enter-active {
  transition: all .2s cubic-bezier(.16,1,.3,1);
}

.dropdown-fade-leave-active {
  transition: all .15s ease-in;
}

.dropdown-fade-enter-from {
  opacity: 0;
  transform: scale(.92) translateY(-6px);
}

.dropdown-fade-leave-to {
  opacity: 0;
  transform: scale(.92) translateY(-6px);
}

.dropdown-user {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 10px 12px;
}

.dropdown-avatar {
  width: 38px;
  height: 38px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5c3d2e 0%, #8b6f4e 100%);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.dropdown-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.dropdown-name {
  font-size: 14px;
  font-weight: 600;
  color: #3d322b;
}

.dropdown-email {
  font-size: 12px;
  color: #9b8c7d;
  margin-top: 2px;
}

.dropdown-divider {
  height: 1px;
  background: #f0f0f0;
  margin: 2px 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
  padding: 10px 10px;
  border: none;
  border-radius: 10px;
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: #3d322b;
  cursor: pointer;
  text-align: left;
  transition: background .15s;
}

.dropdown-item:hover {
  background: #f5f0eb;
}

.dropdown-item.logout {
  color: #ff453a;
}

.dropdown-item.logout:hover {
  background: #ffebeb;
}

.main-content {
  flex: 1;
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 40px;
}

.action-buttons {
  display: flex;
  gap: 60px;
}

.action-button {
  width: 280px;
  height: 280px;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  display: flex;
  justify-content: center;
  align-items: center;
  font-size: 48px;
  font-weight: bold;
  transition: transform 0.3s ease, box-shadow 0.3s ease;
}

.order-btn {
  background: #5c3d2e;
  color: #fffcf8;
}

.checkout-btn {
  background: #fffcf8;
  color: #5c3d2e;
  border: 2px solid #e8e0d5;
}

.action-button:hover {
  transform: translateY(-8px);
  box-shadow: 0 12px 32px rgba(92,61,46,.18);
}

.action-button:active {
  transform: translateY(-4px);
}

/* ========== 登录弹窗样式 ========== */
.modal-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.45);
  backdrop-filter: blur(8px);
  animation: modalFadeIn .25s ease;
}

@keyframes modalFadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

.modal-card {
  position: relative;
  width: 420px;
  max-width: 90vw;
  max-height: 90vh;
  overflow-y: auto;
  background: #fffcf8;
  border-radius: 24px;
  padding: 40px 36px;
  box-shadow: 0 25px 60px rgba(92,61,46,.12);
  animation: modalCardIn .35s cubic-bezier(.16,1,.3,1);
}

@keyframes modalCardIn {
  from { transform: translateY(24px) scale(.96); opacity: 0; }
  to { transform: translateY(0) scale(1); opacity: 1; }
}

.modal-card.shake {
  animation: modalShake .5s cubic-bezier(.36,.07,.19,.97);
}

@keyframes modalShake {
  10%, 90% { transform: translateX(-1px); }
  20%, 80% { transform: translateX(2px); }
  30%, 50%, 70% { transform: translateX(-4px); }
  40%, 60% { transform: translateX(4px); }
}

.modal-close-btn {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 50%;
  background: #f0e8db;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: #9b8c7d;
  transition: all .2s;
}

.modal-close-btn:hover {
  background: #e5dbcf;
  color: #5c3d2e;
}

.modal-head {
  text-align: center;
  margin-bottom: 28px;
}

.modal-logo {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 14px;
  color: #fff;
  box-shadow: 0 8px 20px rgba(92,61,46,.25);
}

.modal-logo svg {
  width: 28px;
  height: 28px;
}

.modal-head h2 {
  font-size: 22px;
  font-weight: 700;
  color: #3d322b;
  margin: 0 0 4px;
}

.modal-head p {
  font-size: 14px;
  color: #9b8c7d;
  margin: 0;
}

.modal-form {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.field {
  position: relative;
  display: flex;
  align-items: center;
}

.field-icon {
  position: absolute;
  left: 14px;
  color: #9b8c7d;
  display: flex;
}

.field-icon svg {
  width: 18px;
  height: 18px;
}

.field input {
  width: 100%;
  padding: 13px 42px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 12px;
  font-size: 15px;
  color: #3d322b;
  outline: none;
  transition: all .2s;
}

.field input:focus {
  background: #fffcf8;
  border-color: #5c3d2e;
}

.field input::placeholder {
  color: #b8a99c;
}

.toggle-pwd {
  position: absolute;
  right: 14px;
  border: none;
  background: none;
  font-size: 13px;
  color: #9b8c7d;
  cursor: pointer;
}

.modal-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 13px;
}

.remember {
  display: flex;
  align-items: center;
  gap: 6px;
  color: #9b8c7d;
  cursor: pointer;
}

.modal-options a {
  color: #9b8c7d;
  text-decoration: none;
}

.modal-options a:hover {
  color: #5c3d2e;
}

.modal-submit {
  width: 100%;
  padding: 14px;
  background: #5c3d2e;
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all .2s;
  margin-top: 4px;
}

.modal-submit:hover {
  background: #4a3024;
}

.modal-submit:disabled {
  background: #d5cdc4;
  cursor: not-allowed;
}

.modal-switch {
  text-align: center;
  font-size: 14px;
  color: #9b8c7d;
  margin-top: 20px;
}

.link-btn {
  border: none;
  background: none;
  color: #5c3d2e;
  font-weight: 600;
  font-size: 14px;
  cursor: pointer;
  padding: 0;
}

.link-btn:hover {
  text-decoration: underline;
}

.comment-textarea {
  width: 100%;
  padding: 12px 14px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 12px;
  font-size: 15px;
  color: #3d322b;
  outline: none;
  resize: vertical;
  font-family: inherit;
  box-sizing: border-box;
  transition: all .2s;
}

.comment-textarea:focus {
  background: #fffcf8;
  border-color: #5c3d2e;
}

.comment-textarea::placeholder {
  color: #b8a99c;
}

.comment-char-count {
  display: block;
  text-align: right;
  margin-top: 4px;
  font-size: 12px;
  color: #9b8c7d;
}

.comment-submit-btn {
  margin-top: 16px;
  width: 100%;
}
</style>