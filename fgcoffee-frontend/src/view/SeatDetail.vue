<template>
  <div class="seat-detail-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">座位详情</span>
      </div>
      <div class="topbar-end">
        <button class="btn-checkout" @click="goCheckout">去结账</button>
      </div>
    </header>

    <div class="detail-body">
      <div v-if="loading" class="loading-state">
        <div v-for="n in 4" :key="n" class="skeleton-row"></div>
      </div>

      <div v-else-if="loadFailed" class="empty-state">
        <span class="empty-icon">⚠️</span>
        <p>加载失败，请重试</p>
        <button class="btn-retry" @click="fetchSeatDetail">重新加载</button>
      </div>

      <div v-else-if="!seatInfo" class="empty-state">
        <span class="empty-icon">☕</span>
        <p>未找到该座位信息</p>
        <button class="btn-back" @click="goBack">返回</button>
      </div>

      <template v-else>
        <section class="card section-room">
          <div class="room-header">
            <div class="room-title-row">
              <span class="room-category">{{ seatInfo.category }}</span>
              <span class="room-status" :class="statusClass(seatInfo.status)">{{ seatInfo.status }}</span>
            </div>
          </div>
        </section>

        <section class="card section-items">
          <h3 class="section-heading">点单明细</h3>
          <div v-if="dishItems.length === 0" class="empty-hint">
            <p>该座位暂无消费记录</p>
          </div>
          <div v-else>
            <div class="bill-header">
              <span class="bill-col-name">菜品</span>
              <span class="bill-col-price">单价</span>
              <span class="bill-col-qty">数量</span>
              <span class="bill-col-sub">小计</span>
            </div>
            <div v-for="(item, index) in dishItems" :key="index" class="bill-row">
              <span class="bill-col-name">{{ item.dishname }}</span>
              <span class="bill-col-price">¥{{ formatPrice(item.dishprice) }}</span>
              <span class="bill-col-qty">×{{ item.dishsum }}</span>
              <span class="bill-col-sub">¥{{ formatPrice(item.subtotal) }}</span>
            </div>
          </div>
        </section>

        <section class="card section-total">
          <div class="total-row">
            <span>商品总件数</span>
            <span>{{ totalQuantity }} 件</span>
          </div>
          <div class="total-row final">
            <span>合计金额</span>
            <span class="final-price">¥{{ formatPrice(totalAmount) }}</span>
          </div>
        </section>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import { API_BASE } from '../api.js'

const router = useRouter()
const route = useRoute()

const loading = ref(true)
const loadFailed = ref(false)
const seatInfo = ref(null)
const dishItems = ref([])
const menuMap = ref({})

const totalQuantity = computed(() => {
  return dishItems.value.reduce((sum, item) => sum + (item.dishsum || 0), 0)
})

const totalAmount = computed(() => {
  return dishItems.value.reduce((sum, item) => sum + (item.subtotal || 0), 0)
})

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const statusClass = (status) => {
  if (status === '空闲') return 'free'
  if (status === '已占用') return 'occupied'
  if (status === '已预订') return 'reserved'
  return ''
}

const loadMenuMap = async () => {
  try {
    const res = await fetch(`${API_BASE}/menu`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      json.data.forEach(m => {
        menuMap.value[m.id] = m.name
      })
    }
  } catch (e) {
    // ignore
  }
}

const resolveDishNames = (dishes) => dishes.map(d => ({
  ...d,
  dishname: menuMap.value[d.dishid] || ('菜品#' + d.dishid)
}))

const fetchSeatDetail = async () => {
  const seatId = route.query.id
  if (!seatId) {
    loading.value = false
    return
  }

  loading.value = true
  loadFailed.value = false

  try {
    const res = await fetch(`${API_BASE}/seat-detail/${seatId}`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      seatInfo.value = {
        id: json.data.id,
        category: json.data.category,
        status: json.data.status
      }
      dishItems.value = resolveDishNames(json.data.dishes || []).map(d => ({
        ...d,
        subtotal: (Number(d.dishprice) || 0) * (d.dishsum || 0)
      }))
    } else {
      loadFailed.value = true
    }
  } catch (e) {
    loadFailed.value = true
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  router.back()
}

const goCheckout = () => {
  if (seatInfo.value) {
    sessionStorage.setItem('directCheckoutSeat', JSON.stringify(seatInfo.value))
    router.push('/checkout')
  }
}

onMounted(async () => {
  await loadMenuMap()
  fetchSeatDetail()
})
</script>

<style scoped>
.seat-detail-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-border:    #e8e0d5;
  --color-danger:    #ff453a;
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

.topbar-end {
  display: flex;
  gap: 8px;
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

.btn-checkout {
  padding: 8px 20px;
  border: none;
  border-radius: var(--radius-full);
  background: var(--color-accent);
  color: #fffcf8;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: transform .2s;
}

.btn-checkout:hover { transform: translateY(-1px); }

.detail-body {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
}

.loading-state {
  padding: 16px 0;
}

.skeleton-row {
  height: 60px;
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

.btn-retry, .btn-back {
  padding: 10px 28px;
  border: none;
  border-radius: var(--radius-full);
  background: #f0e8db;
  color: var(--color-text);
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
}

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

.room-header {
  display: flex;
  align-items: center;
}

.room-title-row {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 100%;
}

.room-number {
  font-size: 20px;
  font-weight: 700;
}

.room-category {
  font-size: 14px;
  color: var(--color-secondary);
  background: #f0e8db;
  padding: 2px 10px;
  border-radius: 20px;
}

.room-status {
  margin-left: auto;
  font-size: 13px;
  font-weight: 600;
  padding: 4px 12px;
  border-radius: 20px;
}

.room-status.free {
  background: #e8f5e9;
  color: #2e7d32;
}

.room-status.occupied {
  background: #fff3e0;
  color: #e65100;
}

.room-status.reserved {
  background: #e3f2fd;
  color: #1565c0;
}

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
  font-size: 22px;
  font-weight: 700;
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
</style>
