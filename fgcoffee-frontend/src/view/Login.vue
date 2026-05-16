<template>
  <div class="auth-container">
    <!-- 动态背景 -->
    <div class="animated-bg">
      <div class="gradient-sphere sphere-1"></div>
      <div class="gradient-sphere sphere-2"></div>
      <div class="gradient-sphere sphere-3"></div>
    </div>

    <!-- 登录卡片 -->
    <div class="auth-card" :class="{ 'shake': shakeCard, 'slide-in': true }">
      <div class="card-header">
        <div class="logo">
          <div class="logo-icon">
            <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M15 3h4a2 2 0 0 1 2 2v14a2 2 0 0 1-2 2h-4"/>
              <polyline points="10 17 15 12 10 7"/>
              <line x1="15" y1="12" x2="3" y2="12"/>
            </svg>
          </div>
          <h1>欢迎回来</h1>
        </div>
        <p class="subtitle">登录您的账户以继续探索</p>
      </div>

      <form @submit.prevent="handleLogin" class="auth-form">
        <!-- 邮箱输入 -->
        <div class="form-group" :class="{ 'focused': focusedField === 'email' }">
          <div class="input-wrapper">
            <span class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="2" y="4" width="20" height="16" rx="2"/>
                <path d="m22 7-8.97 5.7a1.94 1.94 0 0 1-2.06 0L2 7"/>
              </svg>
            </span>
            <input
                type="email"
                id="email"
                v-model="form.email"
                @focus="focusedField = 'email'"
                @blur="focusedField = null"
                placeholder="请输入您的邮箱"
                required
            />
          </div>
        </div>

        <!-- 密码输入 -->
        <div class="form-group" :class="{ 'focused': focusedField === 'password' }">
          <div class="input-wrapper">
            <span class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
              </svg>
            </span>
            <input
                :type="showPassword ? 'text' : 'password'"
                id="password"
                v-model="form.password"
                @focus="focusedField = 'password'"
                @blur="focusedField = null"
                placeholder="请输入密码"
                required
            />
            <button
                type="button"
                class="toggle-password"
                @click="showPassword = !showPassword"
            >
              <svg v-if="!showPassword" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M2 12s3-7 10-7 10 7 10 7-3 7-10 7-10-7-10-7Z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19m-6.72-1.07a3 3 0 1 1-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </button>
          </div>
        </div>

        <!-- 验证码输入 -->
        <div class="form-group" :class="{ 'focused': focusedField === 'verifyCode' }">
          <div class="input-wrapper">
            <span class="input-icon">
              <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
              </svg>
            </span>
            <input
                type="text"
                id="verifyCode"
                v-model="form.verifyCode"
                @focus="focusedField = 'verifyCode'"
                @blur="focusedField = null"
                placeholder="请输入验证码"
                required
                maxlength="6"
            />
            <button
                type="button"
                class="verify-code-btn"
                @click="sendVerifyCode"
                :disabled="countdown > 0"
            >
              {{ countdown > 0 ? `${countdown}s` : '获取验证码' }}
            </button>
          </div>
        </div>

        <!-- 选项栏 -->
        <div class="form-options">
          <label class="remember-me">
            <input type="checkbox" v-model="form.remember" />
            <span class="checkmark"></span>
            <span class="label-text">记住我</span>
          </label>
          <a href="#" class="forgot-link" @click.prevent="handleForgotPassword">忘记密码？</a>
        </div>

        <!-- 登录按钮 -->
        <button
            type="submit"
            class="auth-btn"
            :class="{ 'loading': isLoading, 'success': loginSuccess }"
            :disabled="isLoading || loginSuccess"
        >
          <span v-if="loginSuccess">
            <svg class="success-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
              <polyline points="20 6 9 17 4 12"/>
            </svg>
            登录成功
          </span>
          <span v-else-if="isLoading" class="spinner"></span>
          <span v-else>立即登录</span>
        </button>
      </form>

      <!-- 分隔线 -->
      <div class="divider">
        <span>其他登录方式</span>
      </div>

      <!-- 社交登录 -->
      <div class="social-login">
        <button class="social-btn google" @click="handleSocialLogin('google')">
          <svg viewBox="0 0 24 24">
            <path fill="currentColor" d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path fill="currentColor" d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path fill="currentColor" d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
            <path fill="currentColor" d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
          </svg>
        </button>
        <button class="social-btn github" @click="handleSocialLogin('github')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
          </svg>
        </button>
        <button class="social-btn wechat" @click="handleSocialLogin('wechat')">
          <svg viewBox="0 0 24 24" fill="currentColor">
            <path d="M8.691 2.188C3.891 2.188 0 5.476 0 9.53c0 2.212 1.17 4.203 3.002 5.55a.59.59 0 0 1 .213.665l-.39 1.48c-.019.07-.048.141-.048.213 0 .163.13.295.29.295a.326.326 0 0 0 .167-.054l1.903-1.114a.864.864 0 0 1 .717-.098 10.16 10.16 0 0 0 2.837.403c.276 0 .543-.027.811-.05-.857-2.578.157-4.972 1.932-6.446 1.703-1.415 3.882-1.98 5.853-1.838-.576-3.583-4.196-6.348-8.596-6.348zM5.785 5.991c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178A1.17 1.17 0 0 1 4.623 7.17c0-.651.52-1.18 1.162-1.18zm5.813 0c.642 0 1.162.529 1.162 1.18a1.17 1.17 0 0 1-1.162 1.178 1.17 1.17 0 0 1-1.162-1.178c0-.651.52-1.18 1.162-1.18zm5.34 2.867c-1.797-.052-3.746.512-5.28 1.786-1.72 1.428-2.687 3.72-1.78 6.22.942 2.453 3.666 4.229 6.884 4.229.826 0 1.622-.12 2.361-.336a.722.722 0 0 1 .598.082l1.584.926a.272.272 0 0 0 .14.047c.134 0 .24-.111.24-.247 0-.06-.023-.12-.038-.177l-.327-1.233a.582.582 0 0 1-.023-.156.49.49 0 0 1 .201-.398C23.024 18.48 24 16.82 24 14.98c0-3.21-2.931-5.837-6.656-6.088V8.89c-.135-.01-.269-.03-.407-.03zm-2.53 3.274c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.97-.982zm4.844 0c.535 0 .969.44.969.982a.976.976 0 0 1-.969.983.976.976 0 0 1-.969-.983c0-.542.434-.982.969-.982z"/>
          </svg>
        </button>
      </div>

      <!-- 跳转到注册 -->
      <div class="switch-auth">
        <span>还没有账户？</span>
        <router-link to="/register" class="switch-link">
          立即注册
          <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="5" y1="12" x2="19" y2="12"/>
            <polyline points="12 5 19 12 12 19"/>
          </svg>
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'//导入vue的reactive和ref函数
import { useRouter } from 'vue-router'//导入vue-router的useRouter函数
import { API_BASE } from '../api.js'

const router = useRouter()//创建路由实例

const form = reactive({//创建响应式对象，用于存储登录表单数据
  phone: '',//手机号
  password: '',//密码
  remember: true//是否记住登录状态
})



const focusedField = ref(null)
const showPassword = ref(false)
const isLoading = ref(false)
const loginSuccess = ref(false)
const shakeCard = ref(false)
const countdown = ref(0)

const sendVerifyCode = async () => {
  if (!form.email) {
    alert('请先输入手机号')
    return
  }
  
  try {
    const response = await fetch(`${API_BASE}/sendVerifyCode`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ phone: form.email })
    })
    
    const data = await response.json()
    
    if (data.success) {
      countdown.value = 60
      const timer = setInterval(() => {
        countdown.value--
        if (countdown.value <= 0) {
          clearInterval(timer)
        }
      }, 1000)
      alert('验证码已发送，请注意查收')
    } else {
      alert(data.message || '发送失败，请重试')
    }
  } catch (error) {
    console.error('发送验证码失败:', error)
    alert('网络错误，请稍后重试')
  }
}

const handleLogin = async () => {
  if (!form.email || !form.password) {
    shakeCard.value = true
    setTimeout(() => shakeCard.value = false, 500)
    return
  }

  isLoading.value = true
  // 登录接口调用
  try {//
    // 准备提交的数据
    const loginData = {//登录数据
      phone: form.phone,//手机号
      password: form.password,//密码
      // 可以根据后端需要添加其他字段
    }

    // 发送注册请求到后端
    const response = await fetch(`${API_BASE}/login`, {//登录接口
      // 其他请求配置
      method: 'POST',//POST请求
      headers: {
        'Content-Type': 'application/json'//设置请求头为JSON格式
      },
      body: JSON.stringify(loginData)//将数据转换为JSON字符串
    })

    if (!response.ok) {//如果响应状态码不是200-299之间的数字
      const errorData = await response.json().catch(() => ({}));//将响应体转换为JSON对象，如果失败则返回空对象
      throw new Error(errorData.message || '登录失败，请稍后重试',
          console.log(errorData)
      )
    }

    // 注册成功
    isLoading.value = false//隐藏加载状态
    registerSuccess.value = true//设置注册成功状态为true

    // 登录成功后跳转到首页
    setTimeout(() => {
      router.push('/home')
    }, 1500)
  } catch (error) {
    isLoading.value = false
    alert(`登录失败: ${error.message}`)
  }
}
</script>

<style scoped>
.auth-container {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  overflow: hidden;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.animated-bg {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
  z-index: -1;
}

.gradient-sphere {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.6;
  animation: float 20s infinite ease-in-out;
}

.sphere-1 {
  width: 400px;
  height: 400px;
  background: #d4a574;
  top: -100px;
  left: -100px;
}

.sphere-2 {
  width: 300px;
  height: 300px;
  background: #c4a882;
  bottom: -50px;
  right: -50px;
  animation-delay: -5s;
}

.sphere-3 {
  width: 250px;
  height: 250px;
  background: #e8cfa0;
  top: 50%;
  left: 30%;
  animation-delay: -10s;
}

@keyframes float {
  0%, 100% { transform: translate(0, 0) scale(1); }
  33% { transform: translate(30px, -30px) scale(1.1); }
  66% { transform: translate(-20px, 20px) scale(0.9); }
}

.auth-card {
  background: rgba(255,252,248,0.15);
  backdrop-filter: blur(20px);
  -webkit-backdrop-filter: blur(20px);
  border: 1px solid rgba(255,252,248,0.2);
  border-radius: 24px;
  padding: 48px 40px;
  width: 100%;
  max-width: 420px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  transition: all 0.3s ease;
}

.slide-in {
  animation: slideIn 0.5s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.auth-card.shake {
  animation: shake 0.5s cubic-bezier(.36,.07,.19,.97) both;
}

@keyframes shake {
  10%, 90% { transform: translate3d(-1px, 0, 0); }
  20%, 80% { transform: translate3d(2px, 0, 0); }
  30%, 50%, 70% { transform: translate3d(-4px, 0, 0); }
  40%, 60% { transform: translate3d(4px, 0, 0); }
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
  color: #fffcf8;
  box-shadow: 0 10px 25px rgba(102, 126, 234, 0.4);
}

.logo-icon svg {
  width: 32px;
  height: 32px;
}

h1 {
  color: #fffcf8;
  font-size: 28px;
  font-weight: 700;
}

.subtitle {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin-top: 8px;
}

.auth-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  position: relative;
}

.input-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.input-icon {
  position: absolute;
  left: 16px;
  color: rgba(255,252,248,0.6);
  z-index: 1;
  transition: all 0.3s ease;
}

.input-icon svg {
  width: 20px;
  height: 20px;
}

input {
  width: 100%;
  padding: 16px 48px;
  background: rgba(255,252,248,0.1);
  border: 2px solid rgba(255,252,248,0.2);
  border-radius: 12px;
  color: #fffcf8;
  font-size: 15px;
  outline: none;
  transition: all 0.3s ease;
}

input::placeholder {
  color: rgba(255, 255, 255, 0.5);
}

input:focus {
  background: rgba(255,252,248,0.2);
  border-color: rgba(255, 255, 255, 0.5);
}

.form-group.focused .input-icon {
  color: rgba(255, 255, 255, 0.9);
}

.toggle-password {
  position: absolute;
  right: 16px;
  background: none;
  border: none;
  color: rgba(255,252,248,0.6);
  cursor: pointer;
  padding: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: color 0.3s ease;
}

.toggle-password:hover {
  color: rgba(255, 255, 255, 0.9);
}

.toggle-password svg {
  width: 20px;
  height: 20px;
}

.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.remember-me {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.8);
  font-size: 14px;
}

.remember-me input {
  display: none;
}

.checkmark {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.4);
  border-radius: 4px;
  position: relative;
  transition: all 0.3s ease;
}

.remember-me input:checked + .checkmark {
  background: #8b6f4e;
  border-color: #8b6f4e;
}

.remember-me input:checked + .checkmark::after {
  content: '';
  position: absolute;
  left: 5px;
  top: 1px;
  width: 4px;
  height: 9px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
}

.forgot-link {
  color: rgba(255, 255, 255, 0.8);
  text-decoration: none;
  font-size: 14px;
  transition: color 0.3s ease;
}

.forgot-link:hover {
  color: #fffcf8;
  text-decoration: underline;
}

.auth-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
  border: none;
  border-radius: 12px;
  color: #fffcf8;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 4px 15px rgba(102, 126, 234, 0.4);
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.auth-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 25px rgba(102, 126, 234, 0.5);
}

.auth-btn:disabled {
  cursor: not-allowed;
}

.auth-btn.success {
  background: linear-gradient(135deg, #8b6f4e 0%, #5c3d2e 100%);
}

.success-icon {
  width: 20px;
  height: 20px;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fffcf8;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.divider {
  display: flex;
  align-items: center;
  margin: 24px 0;
  color: rgba(255, 255, 255, 0.5);
  font-size: 13px;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(255,252,248,0.2);
}

.divider span {
  padding: 0 16px;
}

.social-login {
  display: flex;
  justify-content: center;
  gap: 16px;
}

.social-btn {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  border: 1px solid rgba(255,252,248,0.2);
  background: rgba(255,252,248,0.1);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fffcf8;
  transition: all 0.3s ease;
}

.social-btn:hover {
  background: rgba(255,252,248,0.2);
  transform: translateY(-2px);
}

.social-btn svg {
  width: 24px;
  height: 24px;
}

.switch-auth {
  text-align: center;
  margin-top: 24px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.switch-link {
  color: #fffcf8;
  text-decoration: none;
  font-weight: 600;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  transition: all 0.3s ease;
}

.switch-link:hover {
  gap: 8px;
}

.switch-link svg {
  width: 16px;
  height: 16px;
  transition: transform 0.3s ease;
}

.switch-link:hover svg {
  transform: translateX(4px);
}

@media (max-width: 480px) {
  .auth-card {
    margin: 20px;
    padding: 36px 24px;
  }
}
</style>