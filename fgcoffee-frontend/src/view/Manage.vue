<template>
  <div class="manage-layout">
    <!-- ========== 顶部导航栏 ========== -->
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="$router.push('/home')" aria-label="返回">
          <span class="icon-arrow">←</span>
        </button>
        <span class="topbar-title">管理信息</span>
      </div>
      <div class="topbar-end">
        <button v-if="manageTab === 'menu'" class="btn-save" @click="saveAllChanges" :disabled="saving || editCount === 0">
          {{ saving ? '保存中...' : `保存 (${editCount})` }}
        </button>
        <button class="btn-topbar" @click="goAddDish">+ 菜品</button>
        <button class="btn-topbar" @click="goAddSeat">+ 座位</button>
      </div>
    </header>

    <!-- ========== Tab 切换 ========== -->
    <div class="tab-bar">
      <button
        :class="['tab-item', { active: manageTab === 'menu' }]"
        @click="manageTab = 'menu'"
      >管理菜单</button>
      <button
        :class="['tab-item', { active: manageTab === 'seat' }]"
        @click="manageTab = 'seat'"
      >管理座位</button>
    </div>

    <!-- ========== 主体：侧栏 + 内容（去掉右侧面板） ========== -->
    <div class="manage-body">
      <!-- 菜单模式 -->
      <template v-if="manageTab === 'menu'">
        <!-- 侧边分类栏 (桌面端) -->
        <aside class="sidebar">
          <nav class="category-nav">
            <div v-if="loadingMenu" class="category-skeleton">
              <span v-for="n in 4" :key="n" class="skeleton-bar"></span>
            </div>
            <template v-else>
              <button
                :class="['category-item', { active: activeCategory === 'all' }]"
                @click="activeCategory = 'all'"
              >全部</button>
              <button
                v-for="cat in categories"
                :key="cat"
                :class="['category-item', { active: activeCategory === cat }]"
                @click="activeCategory = cat"
              >{{ cat }}</button>
            </template>
          </nav>
        </aside>

        <!-- 移动端分类标签 -->
        <div class="category-tabs-mobile" v-if="!loadingMenu && categories.length > 0">
          <button
            :class="['tab-mobile', { active: activeCategory === 'all' }]"
            @click="activeCategory = 'all'"
          >全部</button>
          <button
            v-for="cat in categories"
            :key="cat"
            :class="['tab-mobile', { active: activeCategory === cat }]"
            @click="activeCategory = cat"
          >{{ cat }}</button>
        </div>

        <!-- 菜品卡片网格 - 加载中 -->
        <div v-if="loadingMenu" class="loading-grid">
          <div v-for="n in 6" :key="n" class="skeleton-card">
            <div class="skeleton-img"></div>
            <div class="skeleton-text"></div>
            <div class="skeleton-text short"></div>
          </div>
        </div>

        <!-- 菜品卡片网格 - 空 -->
        <div v-else-if="filteredMenu.length === 0" class="empty-state">
          <p>暂无菜品</p>
        </div>

        <!-- 菜品卡片网格 - 正常展示 -->
        <main v-else class="card-grid">
          <article
            v-for="item in filteredMenu"
            :key="item.id"
            class="info-card"
          >
            <div class="info-card-body">
              <h3 class="info-card-title">{{ item.name }}</h3>
              <div class="info-card-row">
                <span class="info-badge">{{ item.category }}</span>
              </div>
              <div class="info-edit-row">
                <label class="info-label">价格</label>
                <div class="info-input-wrap">
                  <span class="info-input-prefix">¥</span>
                  <input
                    type="text"
                    inputmode="decimal"
                    class="info-input"
                    :value="editData[item.id]?.price ?? item.price"
                    @input="onPriceChange(item, $event)"
                  />
                </div>
              </div>
              <div class="info-edit-row">
                <label class="info-label">库存</label>
                <div class="info-input-wrap full">
                  <input
                    type="text"
                    inputmode="numeric"
                    class="info-input full-inner"
                    :value="editData[item.id]?.inventoryQuantity ?? formatInventory(item.inventoryQuantity)"
                    @input="onInventoryChange(item, $event)"
                  />
                  <span class="info-input-hint">-1是无限</span>
                </div>
              </div>
            </div>
            <div class="info-card-actions">
              <button class="btn-card edit" @click="editMenuItem(item)">修改</button>
              <button class="btn-card del" @click="deleteMenuItem(item)">删除</button>
            </div>
          </article>
        </main>
      </template>

      <!-- 座位模式 -->
      <template v-if="manageTab === 'seat'">
        <div v-if="loadingSeat" class="loading-grid">
          <div v-for="n in 4" :key="n" class="skeleton-card">
            <div class="skeleton-img"></div>
            <div class="skeleton-text"></div>
          </div>
        </div>
        <div v-else-if="seatList.length === 0" class="empty-state">
          <p>暂无座位</p>
        </div>
        <main v-else class="card-grid">
          <article
            v-for="seat in seatList"
            :key="seat.id"
            class="info-card"
          >
            <div class="info-card-body">
              <h3 class="info-card-title">{{ seat.category }}</h3>
              <div class="info-card-row">
                <span class="info-badge">#{{ seat.id }}</span>
                <span
                  class="info-status"
                  :class="seat.status === '已占用' ? 'occupied' : 'free'"
                >{{ seat.status }}</span>
              </div>
            </div>
            <div class="info-card-actions">
              <button class="btn-card edit" @click="editSeatItem(seat)">修改</button>
              <button class="btn-card del" @click="deleteSeatItem(seat)">删除</button>
            </div>
          </article>
        </main>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE } from '../api.js'

const router = useRouter()
const manageTab = ref('menu')
const activeCategory = ref('all')
const menuList = ref([])
const seatList = ref([])
const loadingMenu = ref(false)
const loadingSeat = ref(false)
const saving = ref(false)

// 编辑追踪：key = item.id, value = { price, inventoryQuantity }
const editData = reactive({})
const editCount = computed(() => Object.keys(editData).length)

const goAddDish = () => {
  router.push('/add-dish')
}

const goAddSeat = () => {
  router.push('/add-seat')
}

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

const formatInventory = (qty) => {
  if (qty == null || qty === -1) return '-1'
  return String(qty)
}

const onPriceChange = (item, event) => {
  const val = event.target.value
  if (!editData[item.id]) {
    editData[item.id] = { price: val, inventoryQuantity: String(item.inventoryQuantity ?? -1) }
  } else {
    editData[item.id].price = val
  }
}

const onInventoryChange = (item, event) => {
  const val = event.target.value
  if (!editData[item.id]) {
    editData[item.id] = { price: String(item.price), inventoryQuantity: val }
  } else {
    editData[item.id].inventoryQuantity = val
  }
}

const saveAllChanges = async () => {
  if (editCount.value === 0 || saving.value) return
  saving.value = true
  try {
    const updates = Object.keys(editData).map(id => ({
      id: Number(id),
      price: editData[id].price === '' ? 0 : Number(editData[id].price),
      inventoryQuantity: editData[id].inventoryQuantity === '' ? -1 : Number(editData[id].inventoryQuantity)
    }))
    const res = await fetch(`${API_BASE}/menu/batch-update`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(updates)
    })
    const json = await res.json()
    if (json.code === 200) {
      // 更新本地数据
      updates.forEach(u => {
        const item = menuList.value.find(m => m.id === u.id)
        if (item) {
          item.price = u.price
          item.inventoryQuantity = u.inventoryQuantity
        }
      })
      // 清除编辑记录
      Object.keys(editData).forEach(k => delete editData[k])
    } else {
      alert(json.message || '保存失败')
    }
  } catch (e) {
    alert('网络错误，保存失败')
  } finally {
    saving.value = false
  }
}

const categories = computed(() => {
  const cats = new Set()
  menuList.value.forEach(item => {
    if (item.category) cats.add(item.category)
  })
  return [...cats]
})

const filteredMenu = computed(() => {
  if (activeCategory.value === 'all') return menuList.value
  return menuList.value.filter(item => item.category === activeCategory.value)
})

const loadMenuList = async () => {
  loadingMenu.value = true
  try {
    const res = await fetch(`${API_BASE}/menu`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      menuList.value = json.data
    }
  } catch (e) {
    console.error('加载菜品失败', e)
  } finally {
    loadingMenu.value = false
  }
}

const loadSeatList = async () => {
  loadingSeat.value = true
  try {
    const res = await fetch(`${API_BASE}/seats`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      seatList.value = json.data
    }
  } catch (e) {
    console.error('加载座位失败', e)
  } finally {
    loadingSeat.value = false
  }
}

const editMenuItem = (item) => {
  router.push({ path: '/add-dish', query: { edit: item.id } })
}

const deleteMenuItem = async (item) => {
  if (!confirm(`确定删除菜品"${item.name}"吗？`)) return
  try {
    const res = await fetch(`${API_BASE}/menu/${item.id}`, { method: 'DELETE' })
    const json = await res.json()
    if (json.code === 200) {
      menuList.value = menuList.value.filter(m => m.id !== item.id)
    }
  } catch (e) {
    console.error('删除菜品失败', e)
  }
}

const editSeatItem = (seat) => {
  sessionStorage.setItem('editSeat', JSON.stringify(seat))
  router.push('/add-seat')
}

const deleteSeatItem = async (seat) => {
  if (!confirm(`确定删除"${seat.category}"吗？\n（该座位的订单也将被删除）`)) return
  try {
    const res = await fetch(`${API_BASE}/seat/${seat.id}`, { method: 'DELETE' })
    const json = await res.json()
    if (json.code === 200) {
      seatList.value = seatList.value.filter(s => s.id !== seat.id)
    }
  } catch (e) {
    console.error('删除座位失败', e)
  }
}

onMounted(() => {
  loadMenuList()
  loadSeatList()
})
</script>

<style scoped>
/* ========================================
   Design Tokens（与 Order 统一）
   ======================================== */
.manage-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-danger:    #ff453a;
  --color-border:    #e8e0d5;
  --color-hover:     #f0e8db;
  --color-btn-bg:    #f0e8db;
  --radius-sm:       10px;
  --radius-md:       16px;
  --radius-full:     9999px;
  --shadow-sm:       0 1px 3px rgba(0,0,0,.04);
  --shadow-md:       0 4px 16px rgba(0,0,0,.06);
  --ease-out:        cubic-bezier(.16,1,.3,1);

  height: 100vh;
  display: flex;
  flex-direction: column;
  background-color: var(--color-bg);
  color: var(--color-text);
  font-family: -apple-system, BlinkMacSystemFont, 'SF Pro Display', 'Segoe UI', sans-serif;
}

/* ========================================
   Topbar
   ======================================== */
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 52px;
  padding: 0 16px;
  background: rgba(255,252,248,.85);
  backdrop-filter: blur(20px) saturate(180%);
  border-bottom: 1px solid var(--color-border);
  position: sticky;
  top: 0;
  z-index: 50;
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
  letter-spacing: -.02em;
}

.btn-icon {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 50%;
  background: var(--color-btn-bg);
  font-size: 16px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-text);
  transition: background .2s var(--ease-out);
}

.btn-icon:hover {
  background: var(--color-hover);
}

.topbar-end {
  display: flex;
  align-items: center;
  gap: 8px;
}

.btn-topbar {
  padding: 7px 14px;
  border: 2px solid var(--color-border);
  border-radius: 10px;
  background: var(--color-surface);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  color: var(--color-text);
  transition: all .2s var(--ease-out);
}

.btn-topbar:hover {
  background: var(--color-hover);
  border-color: var(--color-text);
}

.btn-save {
  padding: 7px 14px;
  border: none;
  border-radius: 10px;
  background: var(--color-accent);
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  color: #fff;
  transition: all .2s var(--ease-out);
}

.btn-save:hover:not(:disabled) {
  opacity: .85;
}

.btn-save:disabled {
  opacity: .4;
  cursor: not-allowed;
}

/* ========================================
   Tab Bar
   ======================================== */
.tab-bar {
  display: flex;
  padding: 0 16px;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
  flex-shrink: 0;
}

.tab-item {
  padding: 10px 20px;
  border: none;
  border-bottom: 2px solid transparent;
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-secondary);
  cursor: pointer;
  transition: all .15s;
}

.tab-item:hover {
  color: var(--color-text);
}

.tab-item.active {
  color: var(--color-accent);
  border-bottom-color: var(--color-accent);
  font-weight: 600;
}

/* ========================================
   Body: sidebar + grid
   ======================================== */
.manage-body {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* ---- Sidebar (desktop) ---- */
.sidebar {
  display: none;
  width: 140px;
  flex-shrink: 0;
  overflow-y: auto;
  padding: 12px 8px;
  background: var(--color-surface);
  border-right: 1px solid var(--color-border);
}

.category-nav {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.category-item {
  width: 100%;
  text-align: left;
  padding: 12px 16px;
  border: none;
  border-radius: var(--radius-sm);
  background: transparent;
  font-size: 14px;
  font-weight: 500;
  color: var(--color-secondary);
  cursor: pointer;
  transition: all .2s var(--ease-out);
}

.category-item:hover {
  background: var(--color-hover);
  color: var(--color-text);
}

.category-item.active {
  background: var(--color-accent);
  color: #fff;
}

/* ---- Skeleton ---- */
.category-skeleton {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 8px;
}

.skeleton-bar {
  height: 36px;
  border-radius: 8px;
  background: linear-gradient(90deg, #e5e5ea 25%, #f0f0f0 50%, #e5e5ea 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

/* ---- Mobile tabs ---- */
.category-tabs-mobile {
  display: flex;
  gap: 8px;
  padding: 10px 16px;
  overflow-x: auto;
  background: var(--color-surface);
  border-bottom: 1px solid var(--color-border);
}

.tab-mobile {
  padding: 7px 16px;
  border: none;
  border-radius: var(--radius-full);
  background: var(--color-btn-bg);
  font-size: 13px;
  font-weight: 500;
  white-space: nowrap;
  cursor: pointer;
  color: var(--color-secondary);
  transition: all .2s var(--ease-out);
  flex-shrink: 0;
}

.tab-mobile.active {
  background: var(--color-accent);
  color: #fff;
}

/* ---- Loading Grid ---- */
.loading-grid {
  flex: 1;
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  align-content: start;
  overflow-y: auto;
}

.skeleton-card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  overflow: hidden;
  box-shadow: var(--shadow-sm);
}

.skeleton-img {
  aspect-ratio: 4 / 3;
  background: linear-gradient(90deg, #e5e5ea 25%, #f0f0f0 50%, #e5e5ea 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-text {
  height: 14px;
  margin: 10px 12px 6px;
  border-radius: 4px;
  background: linear-gradient(90deg, #e5e5ea 25%, #f0f0f0 50%, #e5e5ea 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.skeleton-text.short {
  width: 60%;
  margin-bottom: 12px;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* ---- Empty ---- */
.empty-state {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-secondary);
  font-size: 15px;
}

/* ---- Unified Card Grid ---- */
.card-grid {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  align-content: start;
}

/* ========================================
   Info Card (unified for menu & seat)
   ======================================== */
.info-card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  padding: 16px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  transition: transform .3s var(--ease-out), box-shadow .3s var(--ease-out);
}

.info-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.info-card-body {
  display: flex;
  flex-direction: column;
  gap: 8px;
  margin-bottom: 12px;
}

.info-card-title {
  font-size: 16px;
  font-weight: 600;
  margin: 0;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.info-card-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.info-badge {
  font-size: 12px;
  color: var(--color-secondary);
  background: var(--color-btn-bg);
  padding: 2px 8px;
  border-radius: 4px;
}

.info-status {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
}

.info-status.free {
  background: #e5f5e5;
  color: #2e7d32;
}

.info-status.occupied {
  background: #ffeaea;
  color: #c62828;
}

.info-card-actions {
  display: flex;
  gap: 6px;
}

.info-edit-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.info-label {
  font-size: 12px;
  color: var(--color-secondary);
  width: 28px;
  flex-shrink: 0;
}

.info-input-wrap {
  display: flex;
  align-items: center;
  flex: 1;
  background: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: 6px;
  overflow: hidden;
}

.info-input-wrap:focus-within {
  border-color: var(--color-accent);
}

.info-input-prefix {
  padding: 0 6px;
  font-size: 13px;
  color: var(--color-secondary);
}

.info-input {
  flex: 1;
  padding: 5px 8px 5px 0;
  border: none;
  background: transparent;
  font-size: 13px;
  color: var(--color-text);
  outline: none;
  width: 100%;
}

.info-input-wrap.full {
  position: relative;
  background: var(--color-bg);
  border: 1px solid var(--color-border);
  border-radius: 6px;
  overflow: hidden;
  flex: 1;
}

.info-input-wrap.full:focus-within {
  border-color: var(--color-accent);
}

.info-input.full-inner {
  flex: 1;
  padding: 5px 52px 5px 8px;
  border: none;
  background: transparent;
  font-size: 13px;
  color: var(--color-text);
  outline: none;
  width: 100%;
}

.info-input-hint {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 11px;
  color: #c0b8ad;
  pointer-events: none;
}

.btn-card {
  padding: 5px 12px;
  border: none;
  border-radius: 8px;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all .15s;
}

.btn-card.edit {
  background: var(--color-btn-bg);
  color: var(--color-accent);
}

.btn-card.edit:hover {
  background: #e0d5c2;
}

.btn-card.del {
  background: #f5e8e0;
  color: var(--color-danger);
}

.btn-card.del:hover {
  background: #ffebeb;
}

/* ========================================
   Responsive
   ======================================== */
@media (min-width: 768px) {
  .sidebar {
    display: block;
  }

  .category-tabs-mobile {
    display: none;
  }

  .card-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 16px;
    padding: 20px;
  }
}

@media (min-width: 1024px) {
  .card-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 20px;
    padding: 24px;
  }
}
</style>
