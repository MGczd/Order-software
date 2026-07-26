<template>
  <div class="bills-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">账单信息</span>
      </div>
      <button class="export-btn" @click="handleExport" :disabled="exporting">
        {{ exporting ? '导出中...' : '导出' }}
      </button>
    </header>

    <div class="date-bar">
      <div class="date-field">
        <label class="date-label">从</label>
        <input type="date" v-model="startDate" class="date-input" />
      </div>
      <span class="date-sep">—</span>
      <div class="date-field">
        <label class="date-label">至</label>
        <input type="date" v-model="endDate" class="date-input" />
      </div>
    </div>

    <div class="bills-body">
      <div v-if="loading" class="loading-state">加载中...</div>
      <div v-else-if="filteredBills.length === 0" class="empty-state">暂无账单记录</div>
      <div v-else class="table-wrapper">
        <table class="bill-table">
          <thead>
            <tr>
              <th>序号</th>
              <th>结账座位</th>
              <th>应收</th>
              <th>实收</th>
              <th>结账日期</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="bill in filteredBills" :key="bill.id" class="bill-row" @click="goDetail(bill.id)">
              <td>{{ bill.id }}</td>
              <td>{{ bill.seatName }}</td>
              <td>¥{{ formatPrice(bill.accountsReceivable) }}</td>
              <td>¥{{ formatPrice(bill.actualRevenue) }}</td>
              <td>{{ bill.date }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <footer class="bottom-bar">
      <span class="total-count">共 {{ filteredBills.length }} 条记录</span>
      <span class="total-amount" v-if="filteredBills.length > 0">合计：¥{{ totalAmount }}</span>
    </footer>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'

import { API_BASE } from '../api.js'

const router = useRouter()

const bills = ref([])
const loading = ref(true)
const startDate = ref('')
const endDate = ref('')
const exporting = ref(false)

const filteredBills = computed(() => {
  let result = bills.value

  if (startDate.value) {
    const start = new Date(startDate.value)
    start.setHours(0, 0, 0, 0)
    result = result.filter(b => {
      if (!b.date) return false
      return new Date(b.date) >= start
    })
  }

  if (endDate.value) {
    const end = new Date(endDate.value)
    end.setHours(23, 59, 59, 999)
    result = result.filter(b => {
      if (!b.date) return false
      return new Date(b.date) <= end
    })
  }

  return result
})

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const totalAmount = computed(() => {
  return filteredBills.value.reduce((sum, b) => sum + (Number(b.actualRevenue) || 0), 0).toFixed(2)
})

const fetchBills = async () => {
  loading.value = true
  try {
    const res = await fetch(`${API_BASE}/bill/list`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      bills.value = json.data
    }
  } catch (e) {
    // ignore
  } finally {
    loading.value = false
  }
}

const handleExport = () => {
  exporting.value = true
  const url = `${API_BASE}/bill/export?range=all`
  const anchor = document.createElement('a')
  anchor.href = url
  anchor.target = '_blank'
  anchor.rel = 'noopener'
  document.body.appendChild(anchor)
  anchor.click()
  document.body.removeChild(anchor)
  setTimeout(() => { exporting.value = false }, 1000)
}

const goBack = () => {
  router.back()
}

const goDetail = (id) => {
  router.push(`/bill-detail/${id}`)
}

onMounted(() => {
  fetchBills()
})
</script>

<style scoped>
.bills-layout {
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
  justify-content: space-between;
  height: 52px;
  padding: 0 16px;
  background: rgba(255,252,248,.85);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid #e8e0d5;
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

.export-btn {
  padding: 8px 20px;
  background-color: #5c3d2e;
  color: #fffcf8;
  border: none;
  border-radius: 20px;
  cursor: pointer;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s ease;
}

.export-btn:hover:not(:disabled) {
  background-color: #4a3024;
}

.export-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.date-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: #fffcf8;
  border-bottom: 1px solid #e8e0d5;
}

.date-field {
  display: flex;
  align-items: center;
  gap: 6px;
}

.date-label {
  font-size: 13px;
  color: #9b8c7d;
  flex-shrink: 0;
}

.date-input {
  padding: 6px 10px;
  border: 1px solid #e8e0d5;
  border-radius: 8px;
  background: #faf7f2;
  font-size: 13px;
  color: #3d322b;
  outline: none;
  font-family: inherit;
  transition: border-color .2s;
}

.date-input:focus {
  border-color: #5c3d2e;
}

.date-sep {
  font-size: 13px;
  color: #9b8c7d;
}

.bills-body {
  flex: 1;
  overflow: auto;
  padding: 16px;
}

.loading-state,
.empty-state {
  text-align: center;
  padding: 60px 20px;
  color: #9b8c7d;
  font-size: 15px;
}

.table-wrapper {
  background: #fffcf8;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 1px 4px rgba(0,0,0,.04);
}

.bill-table {
  width: 100%;
  border-collapse: collapse;
}

.bill-table thead {
  background: #f5f0ea;
}

.bill-table th {
  padding: 12px 16px;
  text-align: left;
  font-size: 13px;
  font-weight: 600;
  color: #5c3d2e;
  border-bottom: 1px solid #e8e0d5;
}

.bill-table td {
  padding: 12px 16px;
  font-size: 14px;
  border-bottom: 1px solid #f8f4ef;
}

.bill-table tbody tr:last-child td {
  border-bottom: none;
}

.bill-table tbody tr:hover {
  background: #fdfaf6;
}

.bill-row {
  cursor: pointer;
}

.bottom-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 20px;
  background: rgba(255,252,248,.92);
  border-top: 1px solid #e8e0d5;
  font-size: 14px;
}

.total-count {
  color: #9b8c7d;
}

.total-amount {
  font-weight: 600;
  color: #5c3d2e;
}
</style>
