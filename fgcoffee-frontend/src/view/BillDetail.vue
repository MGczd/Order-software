<template>
  <div class="detail-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">账单详情</span>
      </div>
    </header>

    <div v-if="loading" class="loading-state">加载中...</div>
    <div v-else-if="!detail" class="empty-state">账单不存在</div>
    <template v-else>
      <!-- 账单信息 -->
      <section class="card info-card">
        <h3 class="card-heading info-heading">基本信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">账单编号</span>
            <span class="info-value">{{ detail.id }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">结账座位</span>
            <span class="info-value">{{ detail.seatName }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">应收金额</span>
            <span class="info-value price">¥{{ formatPrice(detail.accountsReceivable) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">实收金额</span>
            <span class="info-value price">¥{{ formatPrice(detail.actualRevenue) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">结账日期</span>
            <span class="info-value">{{ detail.date }}</span>
          </div>
        </div>
      </section>

      <!-- 菜品明细 -->
      <section class="card">
        <h3 class="card-heading">菜品明细</h3>
        <div v-if="!detail.items || detail.items.length === 0" class="empty-hint">暂无菜品记录</div>
        <div v-else class="items-table-wrapper">
          <table class="items-table">
            <thead>
              <tr>
                <th>菜品名称</th>
                <th>单价</th>
                <th>数量</th>
                <th>小计</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, idx) in detail.items" :key="item.id || idx"
                  :class="{ 'special-row': item.isSpecial }">
                <td>{{ item.dishname }}</td>
                <td>¥{{ formatPrice(item.dishprice) }}</td>
                <td>×{{ item.dishsum }}</td>
                <td class="price">¥{{ formatPrice(item.subtotal) }}</td>
              </tr>
            </tbody>
          </table>
        </div>
      </section>
    </template>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { API_BASE } from '../api.js'

const route = useRoute()
const router = useRouter()
const detail = ref(null)
const loading = ref(true)

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const fetchDetail = async () => {
  const id = route.params.id
  if (!id) {
    loading.value = false
    return
  }
  try {
    const res = await fetch(`${API_BASE}/bill/${id}/detail`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      detail.value = json.data
    }
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

const goBack = () => {
  if (window.history.length > 1) {
    router.back()
  } else {
    router.push('/bills')
  }
}

onMounted(() => {
  fetchDetail()
})
</script>

<style scoped>
.detail-layout {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #faf7f2;
  color: #3d322b;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', sans-serif;
}

.topbar {
  display: flex;
  align-items: center;
  height: 52px;
  padding: 0 16px;
  background: rgba(255,252,248,.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid #e8e0d5;
  flex-shrink: 0;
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
  width: 36px; height: 36px;
  border: none; border-radius: 50%;
  background: #f0e8db;
  font-size: 16px;
  display: inline-flex;
  align-items: center; justify-content: center;
  cursor: pointer;
}

.loading-state, .empty-state, .empty-hint {
  padding: 60px 20px;
  text-align: center;
  color: #9b8c7d;
  font-size: 15px;
}

.card {
  margin: 12px 16px;
  padding: 16px;
  background: #fffcf8;
  border-radius: 14px;
  border: 1px solid #e8e0d5;
  overflow: auto;
}

.card-heading {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 12px;
  color: #5c3d2e;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #9b8c7d;
}

.info-value {
  font-size: 15px;
  font-weight: 500;
}

.price { color: #5c3d2e; font-weight: 600; }

/* 基本信息卡片紧凑样式 */
.info-card {
  padding: 10px 14px;
  margin: 8px 16px;
  border-radius: 12px;
  flex-shrink: 0;
}

.info-heading {
  font-size: 13px;
  margin: 0 0 6px;
}

.info-card .info-grid {
  gap: 6px 10px;
}

.info-card .info-item {
  gap: 1px;
}

.info-card .info-label {
  font-size: 11px;
}

.info-card .info-value {
  font-size: 13px;
}

.items-table-wrapper {
  overflow-x: auto;
}

.items-table {
  width: 100%;
  border-collapse: collapse;
}

.items-table th {
  text-align: left;
  font-size: 12px;
  font-weight: 500;
  color: #9b8c7d;
  padding: 8px 4px;
  border-bottom: 1px solid #e8e0d5;
}

.items-table td {
  padding: 10px 4px;
  font-size: 14px;
  border-bottom: 1px solid #f0e8db;
}

.special-row td:first-child::after {
  content: ' (特殊)';
  font-size: 11px;
  color: #d4a017;
}
</style>
