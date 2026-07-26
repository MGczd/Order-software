<template>
  <div class="add-seat-layout">
    <!-- ========== 顶部导航栏 ========== -->
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">{{ editMode ? '编辑座位' : '添加座位' }}</span>
      </div>
    </header>

    <div class="add-seat-body">
      <form class="seat-form" @submit.prevent="handleSubmit">
        <div class="form-group">
          <label class="form-label">座位名称</label>
          <input
            type="text"
            v-model="form.category"
            placeholder="例如：1号桌、包厢1、露台A"
            class="form-input"
            maxlength="10"
            required
          />
          <span class="form-hint">{{ form.category.length }}/10</span>
        </div>

        <button type="submit" class="submit-btn" :disabled="submitting">
          {{ submitting ? (editMode ? '保存中...' : '添加中...') : (editMode ? '保存修改' : '确认添加') }}
        </button>
      </form>

      <!-- 已添加的座位列表 -->
      <section class="seat-list-section" v-if="seats.length > 0">
        <h3 class="section-title">已有座位</h3>
        <div class="seat-table">
          <div class="seat-table-header">
            <span class="col-id">编号</span>
            <span class="col-cat">类别</span>
            <span class="col-status">状态</span>
          </div>
          <div v-for="seat in seats" :key="seat.id" class="seat-table-row">
            <span class="col-id">{{ seat.id }}</span>
            <span class="col-cat">{{ seat.category }}</span>
            <span class="col-status">
              <span class="seat-status-tag" :class="statusClass(seat.status)">{{ seat.status }}</span>
            </span>
          </div>
        </div>
      </section>
    </div>

    <!-- 成功提示 -->
    <div v-if="showToast" class="toast" :class="{ show: showToast }">{{ toastMsg }}</div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'

import { API_BASE } from '../api.js'

const router = useRouter()

const form = reactive({
  category: '',
  status: '空闲'
})

const statusOptions = [
  { value: '空闲', label: '空闲', dotClass: 'dot-free' },
  { value: '已占用', label: '已占用', dotClass: 'dot-occupied' },
  { value: '已预订', label: '已预订', dotClass: 'dot-reserved' }
]

const submitting = ref(false)
const showToast = ref(false)
const toastMsg = ref('')
const seats = ref([])
const editMode = ref(false)
const editSeatId = ref(null)

const fetchSeats = async () => {
  try {
    const res = await fetch(`${API_BASE}/seats`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      seats.value = json.data
    }
  } catch (e) {
    // ignore
  }
}

const handleSubmit = async () => {
  if (!form.category.trim()) return
  submitting.value = true
  try {
    const url = editMode.value
      ? `${API_BASE}/update-seat`
      : `${API_BASE}/add-seat`
    const body = editMode.value
      ? { id: editSeatId.value, category: form.category.trim(), status: form.status }
      : { category: form.category.trim(), status: form.status }
    const res = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(body)
    })
    const json = await res.json()
    if (json.code === 200) {
      toastMsg.value = editMode.value ? '座位修改成功' : '座位添加成功'
      showToast.value = true
      form.category = ''
      form.status = '空闲'
      editMode.value = false
      editSeatId.value = null
      sessionStorage.removeItem('editSeat')
      fetchSeats()
    } else {
      toastMsg.value = json.message || '操作失败'
      showToast.value = true
    }
  } catch (e) {
    toastMsg.value = '网络错误，请重试'
    showToast.value = true
  } finally {
    submitting.value = false
    setTimeout(() => { showToast.value = false }, 2000)
  }
}

const statusClass = (status) => {
  if (status === '空闲') return 'free'
  if (status === '已占用') return 'occupied'
  if (status === '已预订') return 'reserved'
  return ''
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.replace('/home')
  }
}

onMounted(() => {
  const editData = sessionStorage.getItem('editSeat')
  if (editData) {
    try {
      const seat = JSON.parse(editData)
      form.category = seat.category
      form.status = seat.status
      editMode.value = true
      editSeatId.value = seat.id
    } catch (e) {
      // ignore
    }
  }
  fetchSeats()
})
</script>

<style scoped>
.add-seat-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-border:    #e8e0d5;
  --color-hover:     #f0e8db;
  --radius-sm:       10px;
  --radius-md:       16px;
  --radius-full:     9999px;
  --ease-out:        cubic-bezier(.16,1,.3,1);

  height: 100vh;
  display: flex;
  flex-direction: column;
  background: var(--color-bg);
  color: var(--color-text);
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', sans-serif;
}

.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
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
  background: #f0f0f0;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background .2s;
}

.btn-icon:hover { background: #e0e0e0; }

.add-seat-body {
  flex: 1;
  overflow-y: auto;
  padding: 24px 16px;
  max-width: 480px;
  width: 100%;
  margin: 0 auto;
}

.seat-form {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  padding: 12px 14px;
  background: #f5f5f7;
  border: 2px solid transparent;
  border-radius: var(--radius-sm);
  font-size: 15px;
  color: var(--color-text);
  outline: none;
  transition: all .2s;
  box-sizing: border-box;
}

.form-input:focus {
  background: #fff;
  border-color: var(--color-text);
}

.form-hint {
  display: block;
  text-align: right;
  font-size: 12px;
  color: var(--color-secondary);
  margin-top: 4px;
}

.status-options {
  display: flex;
  gap: 10px;
}

.status-option {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 12px;
  border-radius: var(--radius-sm);
  background: #f5f5f7;
  cursor: pointer;
  font-size: 13px;
  font-weight: 500;
  transition: all .2s;
}

.status-option:hover { background: var(--color-hover); }

.status-option.active {
  background: var(--color-text);
  color: #fff;
}

.status-radio { display: none; }

.status-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  flex-shrink: 0;
}

.dot-free     { background: #30d158; }
.dot-occupied { background: #ff453a; }
.dot-reserved { background: #ff9f0a; }

.status-option.active .status-dot {
  box-shadow: 0 0 0 2px rgba(255,255,255,.4);
}

.submit-btn {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: var(--radius-full);
  background: var(--color-accent);
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all .2s;
  margin-top: 4px;
}

.submit-btn:hover:not(:disabled) {
  background: #3a3a3c;
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* ========== 已有座位列表 ========== */
.seat-list-section {
  margin-top: 24px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 12px;
}

.seat-table {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  overflow: hidden;
}

.seat-table-header {
  display: flex;
  padding: 12px 16px;
  background: #f5f5f7;
  font-size: 12px;
  font-weight: 600;
  color: var(--color-secondary);
}

.seat-table-row {
  display: flex;
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f5f5f7;
}

.seat-table-row:last-child { border-bottom: none; }

.col-id     { width: 60px; flex-shrink: 0; }
.col-cat    { flex: 1; }
.col-status { width: 80px; flex-shrink: 0; text-align: right; }

.seat-status-tag {
  font-size: 12px;
  font-weight: 500;
  padding: 2px 8px;
  border-radius: 10px;
}

.seat-status-tag.free     { background: #e8f5e9; color: #2e7d32; }
.seat-status-tag.occupied { background: #fbe9e7; color: #bf360c; }
.seat-status-tag.reserved { background: #fff3e0; color: #e65100; }

/* ========== Toast ========== */
.toast {
  position: fixed;
  bottom: 40px;
  left: 50%;
  transform: translateX(-50%) translateY(20px);
  background: var(--color-text);
  color: #fff;
  padding: 12px 24px;
  border-radius: var(--radius-full);
  font-size: 14px;
  font-weight: 500;
  opacity: 0;
  transition: all .3s var(--ease-out);
  z-index: 999;
  pointer-events: none;
}

.toast.show {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}
</style>
