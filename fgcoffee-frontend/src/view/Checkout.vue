<template>
  <div class="checkout-layout">
    <!-- ========== 顶部导航栏 ========== -->
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="handleBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">{{ currentStep === 'rooms' ? '选择结账座位' : '账单详情' }}</span>
      </div>
    </header>

    <!-- ========== 步骤一：选择已点单的座位 ========== -->
    <div v-if="currentStep === 'rooms'" class="checkout-body">
      <div v-if="loading" class="loading-state">
        <div v-for="n in 4" :key="n" class="skeleton-row"></div>
      </div>
      <div v-else-if="occupiedRooms.length === 0" class="empty-state">
        <span class="empty-icon">☕</span>
        <p>当前没有已点单的座位</p>
        <button class="btn-back-home" @click="goHome">返回首页</button>
      </div>
      <section v-else class="room-grid">
        <div
          v-for="room in processedRooms"
          :key="room.id"
          class="room-card"
          :class="{ 'settled': room.allSpecial }"
        >
          <div class="room-card-main" @click="selectRoom(room)">
            <span class="room-card-number">{{ room.category }}</span>
            <template v-if="room.allSpecial">
              <span class="room-card-settled">已结账</span>
            </template>
            <template v-else>
              <span class="room-card-count">{{ room.dishCount || 0 }} 件商品</span>
              <span class="room-card-total">¥{{ formatPrice(room.totalAmount) }}</span>
            </template>
          </div>
        </div>
      </section>
    </div>

    <!-- ========== 步骤二：账单详情 ========== -->
    <div v-else class="checkout-body">
      <!-- 座位信息 -->
      <section class="card section-room">
        <div class="room-info-row">
          <span class="room-info-label">结账座位</span>
          <span class="room-info-value">{{ selectedRoom.category }}</span>
        </div>
      </section>

      <!-- 账单明细 -->
      <section class="card section-items">
        <h3 class="section-heading">账单明细</h3>
        <div v-if="billLoading" class="empty-hint"><p>加载中...</p></div>
        <div v-else-if="regularItems.length === 0 && specialItems.length === 0" class="empty-hint"><p>该座位暂无消费记录</p></div>
        <div v-else>
          <div v-if="regularItems.length > 0">
            <div class="bill-header">
              <span class="bill-col-name">菜品</span>
              <span class="bill-col-price">单价</span>
              <span class="bill-col-qty">数量</span>
              <span class="bill-col-sub">小计</span>
            </div>
            <div v-for="item in regularItems" :key="item.id" class="bill-row">
              <span class="bill-col-name">{{ item.dishname }}</span>
              <span class="bill-col-price">¥{{ formatPrice(item.dishprice) }}</span>
              <span class="bill-col-qty">×{{ item.dishsum }}</span>
              <span class="bill-col-sub">¥{{ formatPrice(item.subtotal) }}</span>
            </div>
          </div>
          <div v-if="specialItems.length > 0" class="special-section">
            <h4 class="special-heading">特殊菜品（需逐项确认）</h4>
            <div v-for="(item, idx) in specialItems" :key="item.id || 'sp-' + idx" class="bill-row special-row">
              <span class="bill-col-name" :class="{ 'crossed-out': crossedOutItems.includes(item.id) }">{{ item.dishname }}</span>
              <span class="bill-col-price">¥{{ formatPrice(item.dishprice) }}</span>
              <span class="bill-col-qty">×{{ item.dishsum }}</span>
              <button class="cross-btn" @click="toggleCrossOut(item.id)">
                {{ crossedOutItems.includes(item.id) ? '✓' : '×' }}
              </button>
            </div>
          </div>
        </div>
      </section>

      <!-- 金额汇总 -->
      <section class="card section-total">
        <div class="total-row">
          <span>商品数量</span>
          <span>{{ totalQuantity }} 件</span>
        </div>
        <div class="total-row final">
          <span>合计金额</span>
          <span class="final-price">¥{{ formatPrice(totalPrice) }}</span>
        </div>
      </section>

      <!-- 备注 -->
      <section class="card section-comment">
        <h3 class="section-heading">备注</h3>
        <textarea
          v-model="comment"
          class="comment-input"
          placeholder="可输入订单备注..."
          rows="2"
          maxlength="200"
        ></textarea>
        <span class="comment-count">{{ comment.length }}/200</span>
      </section>
    </div>

    <!-- ========== 底部操作栏 ========== -->
    <footer v-if="currentStep === 'checkout'" class="bottombar">
      <div class="bottombar-summary">
        <span class="bottombar-label">实付金额</span>
        <div class="bottombar-input-wrap">
          <span class="bottombar-prefix">¥</span>
          <input
            type="text"
            inputmode="decimal"
            class="bottombar-input"
            v-model="actualPaid"
          />
        </div>
      </div>
      <button class="bottombar-action" @click="submitOrder" :disabled="submitting">
        {{ submitting ? '结算中...' : '确认结账' }}
      </button>
    </footer>

    <!-- ========== 结账成功弹窗 ========== -->
    <div v-if="showSuccess" class="overlay" @click="closeSuccess">
      <div class="success-card" @click.stop>
        <div class="success-icon">✓</div>
        <h3>已结账</h3>
        <p>{{ selectedRoom.category }}已结算完成</p>
        <p v-if="remainingSpecialCount > 0" class="success-remaining">
          {{ remainingSpecialCount }} 项特殊菜品未划掉，已保留在座位上
        </p>
        <button class="btn-full" @click="closeSuccess">返回列表</button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch, nextTick } from 'vue'
import { useRouter } from 'vue-router'

import { API_BASE } from '../api.js'

const router = useRouter()

const currentStep = ref('rooms')
const loading = ref(false)
const billLoading = ref(false)
const submitting = ref(false)
const occupiedRooms = ref([])
const selectedRoom = ref(null)
const showSuccess = ref(false)
const billItems = ref([])
const menuMap = ref({})
const menuStatusMap = ref({})
const actualPaid = ref('')
const comment = ref('')

const loadMenuMap = async () => {
  try {
    const res = await fetch(`${API_BASE}/menu`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      json.data.forEach(m => {
        menuMap.value[m.id] = m.name
        menuStatusMap.value[m.id] = m.status
      })
    }
  } catch (e) {
    // ignore
  }
}

const resolveDishNames = (items) => {
  return items.map(d => ({
    ...d,
    dishname: menuMap.value[d.dishid] || ('菜品#' + d.dishid)
  }))
}

const totalQuantity = computed(() => {
  return billItems.value.reduce((sum, item) => sum + item.dishsum, 0)
})

const totalPrice = computed(() => {
  return billItems.value.reduce((sum, item) => sum + item.subtotal, 0)
})

const actualTotal = computed(() => {
  return billItems.value.reduce((sum, item) => {
    if (menuStatusMap.value[item.dishid] === 0 && crossedOutItems.value.includes(item.id)) {
      return sum
    }
    return sum + item.subtotal
  }, 0)
})

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const crossedOutItems = ref([])

const menuMapLoaded = computed(() => Object.keys(menuStatusMap.value).length > 0)

const regularItems = computed(() => {
  return billItems.value.filter(item => menuStatusMap.value[item.dishid] !== 0)
})

const specialItems = computed(() => {
  return billItems.value.filter(item => menuStatusMap.value[item.dishid] === 0)
})

const allSpecialCrossed = computed(() => {
  if (specialItems.value.length === 0) return true
  if (!menuMapLoaded.value) return false
  return specialItems.value.every(item => crossedOutItems.value.includes(item.id))
})

const remainingSpecialCount = computed(() => {
  return specialItems.value.filter(item => !crossedOutItems.value.includes(item.id)).length
})

const processedRooms = computed(() => {
  if (!menuMapLoaded.value) return occupiedRooms.value
  return occupiedRooms.value.map(room => {
    const dishes = room.dishes || []
    if (dishes.length === 0) return { ...room, allSpecial: false }
    const allSpecial = dishes.every(d => menuStatusMap.value[d.dishid] === 0)
    return { ...room, allSpecial }
  })
})

const toggleCrossOut = (itemId) => {
  const idx = crossedOutItems.value.indexOf(itemId)
  if (idx >= 0) {
    crossedOutItems.value.splice(idx, 1)
  } else {
    crossedOutItems.value.push(itemId)
  }
}

const fetchOccupiedRooms = async () => {
  loading.value = true
  try {
    const res = await fetch(`${API_BASE}/occupied-rooms-detail`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      occupiedRooms.value = json.data
    }
  } catch (e) {
    console.error('获取已点单座位失败', e)
  } finally {
    loading.value = false
  }
}

const fetchBillForSeat = async (seatId) => {
  billLoading.value = true
  try {
    const res = await fetch(`${API_BASE}/dish/seat/${seatId}`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      billItems.value = resolveDishNames(json.data).map(d => ({
        ...d,
        subtotal: (Number(d.dishprice) || 0) * (d.dishsum || 0)
      }))
    } else {
      billItems.value = []
    }
  } catch (e) {
    billItems.value = []
  } finally {
    billLoading.value = false
  }
}

const selectRoom = (room) => {
  selectedRoom.value = room
  currentStep.value = 'checkout'
  crossedOutItems.value = []
  if (room.dishes && room.dishes.length > 0) {
    billItems.value = resolveDishNames(room.dishes).map(d => ({
      ...d,
      subtotal: (Number(d.dishprice) || 0) * (d.dishsum || 0)
    }))
    billLoading.value = false
  } else {
    billItems.value = []
    fetchBillForSeat(room.id)
  }
}

const handleBack = () => {
  if (currentStep.value === 'checkout') {
    currentStep.value = 'rooms'
    selectedRoom.value = null
    billItems.value = []
    crossedOutItems.value = []
    comment.value = ''
  } else {
    router.push('/home')
  }
}

const goHome = () => {
  router.push('/home')
}

const closeSuccess = () => {
  showSuccess.value = false
  selectedRoom.value = null
  billItems.value = []
  currentStep.value = 'rooms'
  fetchOccupiedRooms()
}

const submitOrder = async () => {
  if (!selectedRoom.value) return
  submitting.value = true
  try {
    // 1. 创建账单，使用 actualPaid 作为实收金额
    const billRes = await fetch(`${API_BASE}/bill/save`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ seatid: selectedRoom.value.id, accountsReceivable: totalPrice.value, actualRevenue: parseFloat(actualPaid.value) || 0 })
    })
    const billJson = await billRes.json()
    if (billJson.code !== 200) {
      throw new Error(billJson.message || '创建账单失败')
    }
    const billId = billJson.data

    // 2. 只转移已确认的菜品（普通菜品 + 已划掉的特殊菜品），未划掉的特殊菜品保留在 dish 表
    const toSettleIds = billItems.value
      .filter(item => !(menuStatusMap.value[item.dishid] === 0 && !crossedOutItems.value.includes(item.id)))
      .map(item => item.id)
    if (toSettleIds.length > 0) {
      const settleRes = await fetch(`${API_BASE}/dish/settle`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ billId: billId, dishIds: toSettleIds, comment: comment.value })
      })
      const settleJson = await settleRes.json()
      if (settleJson.code !== 200) {
        throw new Error(settleJson.message || '菜品转移失败')
      }
    }

    const hasRemaining = billItems.value.some(item =>
      menuStatusMap.value[item.dishid] === 0 && !crossedOutItems.value.includes(item.id)
    )

    await fetch(`${API_BASE}/update-room-status`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ id: String(selectedRoom.value.id), status: hasRemaining ? '已占用' : '空闲' })
    })

    showSuccess.value = true
  } catch (e) {
    alert('结账失败: ' + (e.message || '未知错误'))
  }
  submitting.value = false
}

watch(totalPrice, (val) => {
  actualPaid.value = val.toFixed(2)
}, { immediate: true })

onMounted(async () => {
  await loadMenuMap()
  const savedCart = sessionStorage.getItem('cart')
  const savedSeat = sessionStorage.getItem('selectedSeat')
  const directSeat = sessionStorage.getItem('directCheckoutSeat')
  if (savedCart && savedSeat) {
    try {
      const seat = JSON.parse(savedSeat)
      selectedRoom.value = seat
      currentStep.value = 'checkout'
      fetchBillForSeat(seat.id)
      sessionStorage.removeItem('cart')
      sessionStorage.removeItem('selectedSeat')
    } catch (e) {
      fetchOccupiedRooms()
    }
  } else if (directSeat) {
    try {
      const seat = JSON.parse(directSeat)
      selectedRoom.value = seat
      currentStep.value = 'checkout'
      fetchBillForSeat(seat.id)
      sessionStorage.removeItem('directCheckoutSeat')
    } catch (e) {
      fetchOccupiedRooms()
    }
  } else {
    fetchOccupiedRooms()
  }
})
</script>

<style scoped>
.checkout-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-border:    #e8e0d5;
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
  background: #f0e8db;
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background .2s;
}

.btn-icon:hover { background: #e5dbcf; }

.checkout-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

/* ========== 加载骨架屏 ========== */
.loading-state {
  padding: 16px 0;
}

.skeleton-row {
  height: 72px;
  border-radius: var(--radius-md);
  background: linear-gradient(90deg, #e8e0d5 25%, #f0e8db 50%, #e8e0d5 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
  margin-bottom: 12px;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ========== 空状态 ========== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: var(--color-secondary);
}

.empty-icon {
  font-size: 56px;
  margin-bottom: 16px;
}

.empty-state p {
  font-size: 15px;
  margin: 0 0 20px;
}

.btn-back-home {
  padding: 10px 28px;
  border: none;
  border-radius: var(--radius-full);
  background: var(--color-accent);
  color: #fffcf8;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

/* ========== 座位卡片网格 ========== */
.room-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  padding: 4px 0;
}

.room-card {
  display: flex;
  flex-direction: column;
  border: none;
  border-radius: var(--radius-md);
  background: var(--color-surface);
  box-shadow: 0 1px 3px rgba(0,0,0,.04);
  overflow: hidden;
  transition: transform .3s var(--ease-out), box-shadow .3s var(--ease-out);
}

.room-card:hover {
  transform: translateY(-3px);
  box-shadow: 0 8px 24px rgba(92,61,46,.12);
}

.room-card-main {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 24px 16px 16px;
  cursor: pointer;
  gap: 4px;
  flex: 1;
}

.room-card-number {
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
}

.room-card-category {
  font-size: 13px;
  color: var(--color-secondary);
}

.room-card-count {
  font-size: 12px;
  color: var(--color-accent);
  margin-top: 4px;
  background: #f0e8db;
  padding: 2px 10px;
  border-radius: 20px;
}

.room-card-total {
  font-size: 16px;
  font-weight: 700;
  color: var(--color-accent);
}

.room-card.settled {
  opacity: 0.7;
  background: #f8fAf5;
}

.room-card-settled {
  font-size: 13px;
  font-weight: 600;
  color: #2e7d32;
  background: #e8f5e9;
  padding: 3px 12px;
  border-radius: 10px;
  margin-top: 2px;
}

/* ========== 卡片通用 ========== */
.card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 16px;
  margin-bottom: 12px;
}

.section-heading {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 12px;
}

.section-room {
  display: flex;
  align-items: center;
}

.room-info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
}

.room-info-label {
  font-size: 14px;
  color: var(--color-secondary);
}

.room-info-value {
  font-size: 15px;
  font-weight: 600;
}

/* ========== 账单明细 ========== */
.bill-header {
  display: flex;
  padding: 0 0 8px;
  border-bottom: 1px solid var(--color-border);
  font-size: 12px;
  color: var(--color-secondary);
  font-weight: 600;
}

.bill-row {
  display: flex;
  padding: 12px 0;
  border-bottom: 1px solid #f8f4ef;
  font-size: 14px;
}

.bill-row:last-child { border-bottom: none; }

.bill-col-name { flex: 1; min-width: 0; font-weight: 500; }
.bill-col-price { width: 64px; text-align: right; color: var(--color-secondary); }
.bill-col-qty { width: 48px; text-align: right; color: var(--color-secondary); }
.bill-col-sub { width: 72px; text-align: right; font-weight: 600; }

/* ========== 特殊菜品 ========== */
.special-section {
  margin-top: 16px;
  padding-top: 16px;
  border-top: 2px dashed #e0c8a8;
}

.special-heading {
  font-size: 14px;
  font-weight: 600;
  color: #c0392b;
  margin: 0 0 8px;
}

.special-row {
  align-items: center;
}

.crossed-out {
  text-decoration: line-through;
  color: #b0b0b0;
}

.cross-btn {
  width: 32px;
  height: 32px;
  border: 1.5px solid #c0392b;
  border-radius: 50%;
  background: #fff;
  color: #c0392b;
  font-size: 18px;
  font-weight: 700;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  transition: all .15s;
  flex-shrink: 0;
  margin-left: 8px;
}

.cross-btn:hover {
  background: #c0392b;
  color: #fff;
}

/* ========== 金额汇总 ========== */
.total-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 14px;
  color: var(--color-secondary);
}

.total-row.final {
  padding-top: 12px;
  margin-top: 8px;
  border-top: 1px dashed #d5cdc4;
  color: var(--color-text);
  font-size: 16px;
  font-weight: 600;
}

.final-price {
  font-size: 20px;
  font-weight: 700;
}

/* ========== 备注 ========== */
.comment-input {
  width: 100%;
  padding: 10px 12px;
  background: #f8f4ef;
  border: 1px solid #e8e0d5;
  border-radius: 10px;
  font-size: 14px;
  color: var(--color-text);
  outline: none;
  resize: vertical;
  font-family: inherit;
  box-sizing: border-box;
}

.comment-input:focus {
  border-color: var(--color-accent);
}

.comment-input::placeholder {
  color: #b8a99c;
}

.comment-count {
  display: block;
  text-align: right;
  font-size: 12px;
  color: var(--color-secondary);
  margin-top: 4px;
}

/* ========== 底部操作栏 ========== */
.bottombar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 56px;
  padding: 0 16px;
  background: rgba(255,252,248,.9);
  backdrop-filter: blur(20px);
  border-top: 1px solid var(--color-border);
}

.bottombar-summary {
  display: flex;
  align-items: center;
  gap: 6px;
}

.bottombar-label {
  font-size: 13px;
  color: var(--color-secondary);
  flex-shrink: 0;
}

.bottombar-input-wrap {
  display: flex;
  align-items: center;
  background: #f8f4ef;
  border: 1px solid #e8e0d5;
  border-radius: 8px;
  overflow: hidden;
}

.bottombar-input-wrap:focus-within {
  border-color: var(--color-accent);
}

.bottombar-prefix {
  padding: 4px 6px;
  font-size: 18px;
  font-weight: 700;
  color: var(--color-secondary);
}

.bottombar-input {
  width: 80px;
  padding: 4px 8px 4px 0;
  border: none;
  background: transparent;
  font-size: 22px;
  font-weight: 700;
  color: var(--color-text);
  outline: none;
}

.bottombar-action {
  padding: 10px 28px;
  border: none;
  border-radius: var(--radius-full);
  background: var(--color-accent);
  color: #fffcf8;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: transform .2s, box-shadow .2s;
}

.bottombar-action:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(92,61,46,.2);
}

.bottombar-action:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.empty-hint {
  text-align: center;
  padding: 24px 0;
  color: var(--color-secondary);
}

.empty-hint p {
  margin: 0;
  font-size: 14px;
}

/* ========== 成功弹窗 ========== */
.overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 200;
}

.success-card {
  background: var(--color-surface);
  border-radius: 24px;
  padding: 40px;
  text-align: center;
  max-width: 320px;
  width: 90%;
  animation: cardIn .35s var(--ease-out);
}

@keyframes cardIn {
  from { transform: translateY(20px); opacity: 0; }
  to   { transform: translateY(0); opacity: 1; }
}

.success-icon {
  width: 72px;
  height: 72px;
  border-radius: 50%;
  background: #30d158;
  color: #fff;
  font-size: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 20px;
}

.success-card h3 {
  font-size: 20px;
  font-weight: 600;
  margin: 0 0 8px;
}

.success-card p {
  font-size: 14px;
  color: var(--color-secondary);
  margin: 0 0 24px;
}

.success-remaining {
  font-size: 12px !important;
  color: #e68900 !important;
  background: #fff8f0;
  padding: 8px 12px;
  border-radius: 8px;
  margin: -12px 0 16px !important;
}

.btn-full {
  width: 100%;
  padding: 14px;
  border: none;
  border-radius: 25px;
  background: var(--color-accent);
  color: #fffcf8;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
}

/* ========== 响应式 ========== */
@media (min-width: 768px) {
  .room-grid {
    grid-template-columns: repeat(3, 1fr);
  }
}

@media (min-width: 1024px) {
  .room-grid {
    grid-template-columns: repeat(4, 1fr);
  }
}
</style>
