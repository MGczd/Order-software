<template>
  <div class="order-layout">
    <!-- ========== 顶部导航栏 ========== -->
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span class="icon-arrow">←</span>
        </button>
        <span class="topbar-title">点餐</span>
      </div>
      <div class="topbar-end"></div>
    </header>

    <!-- ========== 主体：侧栏 + 内容 ========== -->
    <div class="order-body">
      <!-- 侧边分类栏 (桌面端) -->
      <aside class="sidebar">
        <nav class="category-nav">
          <div v-if="showCategorySearch && !loadingCategories" class="category-search-wrap">
            <input
              type="text"
              v-model="categorySearch"
              class="category-search-input"
              placeholder="搜索分类…"
            />
          </div>
          <div v-if="loadingCategories" class="category-skeleton">
            <span v-for="n in 4" :key="n" class="skeleton-bar"></span>
          </div>
          <template v-else-if="!loadFailed && filteredCategories.length > 0">
            <button
              v-for="category in filteredCategories"
              :key="category.id"
              :class="['category-item', { active: activeCategory === category.id }]"
              @click="activeCategory = category.id"
            >
              {{ category.name }}
            </button>
          </template>
        </nav>
      </aside>

      <!-- 移动端分类标签 -->
      <div class="category-tabs-mobile" v-if="!loadingCategories && !loadFailed && filteredCategories.length > 0">
        <button
          v-for="category in filteredCategories"
          :key="category.id"
          :class="['tab-mobile', { active: activeCategory === category.id }]"
          @click="activeCategory = category.id"
        >
          {{ category.name }}
        </button>
      </div>

      <!-- 商品网格 - 加载中 -->
      <div v-if="loadingDishes" class="loading-grid">
        <div v-for="n in 6" :key="n" class="skeleton-card">
          <div class="skeleton-img"></div>
          <div class="skeleton-text"></div>
          <div class="skeleton-text short"></div>
        </div>
      </div>

      <!-- 商品网格 - 当前无菜品 -->
      <div v-else-if="filteredProducts.length === 0 && !loadingDishes" class="empty-category">
        <span class="empty-icon">🍽️</span>
        <p>当前无菜品</p>
      </div>

      <!-- 商品网格 - 正常展示 -->
      <main v-else class="product-grid">
        <article
          v-for="product in filteredProducts"
          :key="product.id"
          class="product-card"
        >
          <div class="card-media">
            <img :src="getImageUrl(product.image)" :alt="product.name" class="card-image" @error="e => e.target.src = IMG_PLACEHOLDER" />
          </div>
          <div class="card-body">
            <h3 class="card-name">{{ product.name }}</h3>
            <p class="card-desc">{{ product.description }}</p>
            <div class="card-footer">
              <span class="card-price">¥{{ formatPrice(product.price) }}</span>
              <div class="stepper">
                <button
                  v-if="getQuantity(product.id) > 0"
                  class="stepper-btn"
                  @click="decreaseQuantity(product.id)"
                >
                  −
                </button>
                <span v-if="getQuantity(product.id) > 0" class="stepper-value">
                  {{ getQuantity(product.id) }}
                </span>
                <button
                  class="stepper-btn stepper-plus"
                  @click="increaseQuantity(product.id)"
                  :disabled="product.status !== 0 && product.inventoryQuantity !== -1 && product.inventoryQuantity <= getQuantity(product.id)"
                >
                  +
                </button>
              </div>
            </div>
            <div class="card-stock" :class="{ 'stock-low': product.status !== 0 && product.inventoryQuantity !== -1 && product.inventoryQuantity <= 10 }">
              库存：{{ product.status === 0 || product.inventoryQuantity === -1 ? '无限' : product.inventoryQuantity }}
            </div>
          </div>
        </article>
      </main>

      <!-- ========== 座位面板（右侧固定） ========== -->
      <aside class="seat-panel-fixed" :class="{ 'seat-hint': seatHint, 'transfer-mode': transferMode, 'is-detail': selectedSeat && !transferMode }">
        <!-- 转台模式：显示目标座位列表 -->
        <template v-if="transferMode">
          <div class="detail-head">
            <div class="detail-head-left">
              <h4 class="detail-title">选择目标座位</h4>
            </div>
            <button class="detail-close" @click="cancelTransfer" aria-label="取消">×</button>
          </div>
          <div class="transfer-hint-panel">点击目标座位完成转台（已占用座位不可选）</div>
          <div v-if="loadingSeats" class="seat-skeleton">
            <span v-for="n in 4" :key="n" class="seat-skel-bar"></span>
          </div>
          <div v-else-if="filteredTransferSeats.length === 0" class="seat-empty">暂无可用座位</div>
          <div v-else class="seat-list">
            <div
              v-for="seat in filteredTransferSeats"
              :key="seat.id"
              class="seat-row"
            >
              <button
                class="seat-item transfer-target"
                :disabled="seat.status === '已占用'"
                @click="transferToSeat(seat)"
              >
                <span class="seat-type">{{ seat.category }}</span>
                <span class="seat-status-dot" :class="statusClass(seat.status)"></span>
              </button>
            </div>
          </div>
        </template>
        <template v-else-if="selectedSeat">
          <div class="detail-head">
            <div class="detail-head-left">
              <h4 class="detail-title">{{ selectedSeat.category }}</h4>
              <button class="detail-back" @click="backToSeatList">更换座位</button>
            </div>
            <button class="detail-close" @click="backToSeatList" aria-label="关闭">×</button>
          </div>
          <div class="detail-divider"></div>
          <div class="detail-body" v-if="cartItems.length > 0">
            <div
              v-for="item in cartItems"
              :key="item.id"
              class="detail-item"
            >
              <span class="detail-item-name">{{ truncateText(item.name, 10) }}</span>
              <div class="detail-item-row">
                <span class="detail-item-price">¥{{ formatPrice(item.lineTotal) }}</span>
                <span class="detail-item-qty">×{{ item.quantity }}</span>
                <button class="detail-del-btn" @click="removeItem(item.id)">×</button>
              </div>
            </div>
          </div>
          <div v-else class="detail-empty">暂未点单</div>
          <div class="detail-divider"></div>
          <div class="detail-summary">
            <div class="detail-summary-row">
              <span>共 {{ cartTotal }} 件</span>
              <span class="detail-total-price">¥{{ formatPrice(totalPrice) }}</span>
            </div>
          </div>
          <div class="detail-actions" v-if="cartTotal > 0 && isLoggedIn">
            <button class="btn-transfer" @click="startTransfer">转台 →</button>
          </div>
        </template>
        <template v-else>
          <h4 class="seat-panel-title">座位</h4>
          <div v-if="seatHint" class="seat-hint-toast">请先选择座位</div>
          <div v-if="loadingSeats" class="seat-skeleton">
            <span v-for="n in 4" :key="n" class="seat-skel-bar"></span>
          </div>
          <div v-else-if="seats.length === 0" class="seat-empty">暂无座位</div>
          <div v-else class="seat-list">
            <div
              v-for="seat in seats"
              :key="seat.id"
              class="seat-row"
            >
              <button
                class="seat-item"
                :class="{
                  active: selectedSeat && selectedSeat.id === seat.id,
                  occupied: seat.status === '已占用'
                }"
                @click="selectSeat(seat)"
              >
                <span class="seat-type">{{ seat.category }}</span>
                <span class="seat-status-dot" :class="statusClass(seat.status)"></span>
              </button>
            </div>
          </div>
        </template>
      </aside>
    </div>

    <!-- 特殊菜品价格弹窗 -->
    <Teleport to="body">
      <div v-if="showSpecialPriceModal" class="modal-overlay" @click.self="cancelSpecialPrice">
        <div class="modal-card special-price-card">
          <button class="modal-close-btn" @click="cancelSpecialPrice" aria-label="关闭">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5" stroke-linecap="round">
              <line x1="18" y1="6" x2="6" y2="18"/><line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
          <h2 class="special-price-title">特殊菜品定价</h2>
          <p class="special-price-name">{{ specialPriceProduct?.name }}</p>
          <div class="special-price-input-row">
            <span class="price-symbol">¥</span>
            <input
              type="number"
              v-model.number="specialPriceInput"
              class="special-price-field"
              placeholder="请输入金额"
              min="0"
              step="0.01"
              @keyup.enter="confirmSpecialPrice"
            />
          </div>
          <div class="special-price-actions">
            <button class="modal-submit" @click="confirmSpecialPrice" :disabled="!specialPriceInput || specialPriceInput <= 0">
              确认添加
            </button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE, getImageUrl, IMG_PLACEHOLDER } from '../api.js'

const router = useRouter()

const loadingCategories = ref(true)
const loadingDishes = ref(true)
const loadingSeats = ref(true)
const loadFailed = ref(false)

const categories = ref([])

const products = ref([])

const fetchMenuData = async () => {
  loadingDishes.value = true
  loadFailed.value = false

  try {
    const res = await fetch(`${API_BASE}/menu`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      products.value = json.data.map(d => ({
        id: d.id,
        name: d.name || '未命名菜品',
        description: d.description || d.name || '暂无介绍',
        price: typeof d.price === 'number' && !isNaN(d.price) ? d.price : (Number(d.price) || 0),
        category: d.category || '其他',
        image: d.image || '',
        status: d.status,  // 0=特殊菜品 1=普通菜品
        inventoryQuantity: d.inventoryQuantity != null ? d.inventoryQuantity : -1
      }))
    } else {
      loadFailed.value = true
    }
  } catch (e) {
    loadFailed.value = true
  } finally {
    loadingDishes.value = false
  }
}

const fetchCategories = async () => {
  loadingCategories.value = true
  try {
    const res = await fetch(`${API_BASE}/categories`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      const dbCategories = Array.isArray(json.data) ? json.data : []
      categories.value = [
        { id: 'all', name: '全部' },
        ...dbCategories.map(c => ({ id: c, name: c }))
      ]
    }
  } catch (e) {
    loadFailed.value = true
  } finally {
    loadingCategories.value = false
  }
}

const formatPrice = (price) => {
  const num = Number(price)
  if (isNaN(num)) return '0.00'
  return num.toFixed(2)
}

onMounted(() => {
  fetchCategories()
  fetchMenuData()
  fetchSeats()
})

const activeCategory = ref('all')
const categorySearch = ref('')
const isLoggedIn = ref(sessionStorage.getItem('loggedIn') === 'true')
const selectedSeat = ref(null)
const seatHint = ref(false)
// 特殊菜品定价弹窗状态
const showSpecialPriceModal = ref(false)
const specialPriceProduct = ref(null)
const specialPriceInput = ref(null)
const cart = ref({})
// 特殊菜品自定义价格缓存：普通菜品存单值，特殊菜品存数组（每个副本一个价格）
const cartPrices = ref({})
const dishIdMap = ref({})

// 判断是否为特殊菜品（status=0）
const isSpecialDish = (productId) => {
  const p = products.value.find(p => p.id === productId)
  return p && p.status === 0
}

// 同步菜品到后端，customPrice 为特殊菜品用户输入的价格
// 特殊菜品：每次点单后端创建新行，dishIdMap 存数组；普通菜品：合并到单行，存单个 ID
const syncDishToBackend = async (productId, customPrice) => {
  const product = products.value.find(p => p.id === productId)
  const price = customPrice != null ? customPrice : product.price
  if (!product || !selectedSeat.value) return
  try {
    const res = await fetch(`${API_BASE}/dish/save`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        seatid: selectedSeat.value.id,
        dishid: product.id,
        dishprice: price
      })
    })
    const json = await res.json()
    if (json.code === 200 && json.data) {
      if (isSpecialDish(productId)) {
        if (!Array.isArray(dishIdMap.value[productId])) {
          dishIdMap.value[productId] = []
        }
        dishIdMap.value[productId].push(json.data)
      } else {
        dishIdMap.value[productId] = json.data
      }
    }
    syncRoomStatus()
  } catch (e) {
    // silently fail
  }
}

// 从后端删除：特殊菜品删最后一个 ID，普通菜品删单个 ID
const deleteDishFromBackend = async (productId) => {
  const entry = dishIdMap.value[productId]
  if (!entry) return
  let dishId
  if (isSpecialDish(productId) && Array.isArray(entry)) {
    dishId = entry.pop()
    if (entry.length === 0) {
      delete dishIdMap.value[productId]
    }
  } else {
    dishId = entry
    delete dishIdMap.value[productId]
  }
  if (!dishId) return
  try {
    await fetch(`${API_BASE}/dish/${dishId}`, { method: 'DELETE' })
    syncRoomStatus()
  } catch (e) {
    // silently fail
  }
}

const syncRoomStatus = async () => {
  if (!selectedSeat.value) return
  const hasItems = Object.keys(cart.value).some(id => (cart.value[id] || 0) > 0)
  try {
    await fetch(`${API_BASE}/update-room-status`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({
        id: String(selectedSeat.value.id),
        status: hasItems ? '已占用' : '空闲'
      })
    })
    // 刷新座位列表以实时更新状态
    await fetchSeats()
  } catch (e) {
    // silently fail
  }
}

const loadDishesForSeat = async (seatId) => {
  try {
    if (products.value.length === 0) {
      await fetchMenuData()
    }
    const res = await fetch(`${API_BASE}/dish/seat/${seatId}`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      const newCart = {}
      const newMap = {}
      const newPrices = {}
      json.data.forEach(dish => {
        const pid = dish.dishid
        const product = products.value.find(p => p.id === pid)
        if (!product) return
        const isSpecial = product.status === 0
        newCart[pid] = (newCart[pid] || 0) + (dish.dishsum || 0)
        if (isSpecial) {
          if (!Array.isArray(newMap[pid])) newMap[pid] = []
          for (let i = 0; i < (dish.dishsum || 0); i++) {
            newMap[pid].push(dish.id)
          }
          if (!Array.isArray(newPrices[pid])) newPrices[pid] = []
          for (let i = 0; i < (dish.dishsum || 0); i++) {
            newPrices[pid].push(Number(dish.dishprice) || 0)
          }
        } else {
          newMap[pid] = dish.id
          newPrices[pid] = Number(dish.dishprice) || 0
        }
      })
      cart.value = newCart
      dishIdMap.value = newMap
      cartPrices.value = newPrices
    } else {
      cart.value = {}
      dishIdMap.value = {}
      cartPrices.value = {}
    }
    syncRoomStatus()
  } catch (e) {
    cart.value = {}
    dishIdMap.value = {}
    cartPrices.value = {}
  }
}

const filteredCategories = computed(() => {
  if (!categorySearch.value) return categories.value
  const keyword = categorySearch.value.toLowerCase()
  return categories.value.filter(c =>
    c.id === 'all' || c.name.toLowerCase().includes(keyword)
  )
})

const showCategorySearch = computed(() => {
  return categories.value.length > 10
})

const seats = ref([])

const fetchSeats = async () => {
  loadingSeats.value = true
  try {
    const res = await fetch(`${API_BASE}/seats`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      seats.value = json.data
    }
  } catch (e) {
    loadFailed.value = true
  } finally {
    loadingSeats.value = false
  }
}

const statusClass = (status) => {
  if (status === '空闲') return 'free'
  if (status === '已占用') return 'occupied'
  if (status === '已预订') return 'reserved'
  return ''
}

const filteredProducts = computed(() => {
  if (activeCategory.value === 'all') {
    return products.value
  }
  return products.value.filter(p => p.category === activeCategory.value)
})

const cartItems = computed(() => {
  return Object.keys(cart.value).map(id => {
    const product = products.value.find(p => p.id === parseInt(id))
    if (!product) return null
    const qty = cart.value[id]
    const isSpecial = product.status === 0
    let displayPrice, lineTotal
    if (isSpecial) {
      const prices = Array.isArray(cartPrices.value[id]) ? cartPrices.value[id] : [product.price]
      const relevant = prices.slice(0, qty)
      lineTotal = relevant.reduce((s, p) => s + p, 0)
      displayPrice = relevant.length > 0 ? lineTotal / relevant.length : product.price
    } else {
      displayPrice = cartPrices.value[id] != null ? cartPrices.value[id] : product.price
      lineTotal = displayPrice * qty
    }
    return {
      id: product.id,
      name: product.name,
      description: product.description,
      price: displayPrice,
      lineTotal: lineTotal,
      category: product.category,
      image: product.image,
      quantity: qty,
      isSpecial: isSpecial
    }
  }).filter(item => item !== null && item.quantity > 0)
})

const cartTotal = computed(() => {
  return Object.values(cart.value).reduce((sum, qty) => sum + qty, 0)
})

const totalPrice = computed(() => {
  return cartItems.value.reduce((sum, item) => sum + item.lineTotal, 0)
})

const getQuantity = (productId) => {
  return cart.value[productId] || 0
}

const increaseQuantity = (productId) => {
  if (!selectedSeat.value) {
    seatHint.value = true
    setTimeout(() => { seatHint.value = false }, 1500)
    return
  }
  const product = products.value.find(p => p.id === productId)
  // 特殊菜品：弹窗让用户输入金额
  if (product && product.status === 0) {
    specialPriceProduct.value = product
    specialPriceInput.value = null
    showSpecialPriceModal.value = true
    return
  }
  addProductToCart(productId)
}

// 加入购物车并同步后端
// 特殊菜品：每个 + 对应后端一行，价格缓存到 cartPrices[productId]（数组）
const addProductToCart = (productId, customPrice) => {
  if (!cart.value[productId]) {
    cart.value[productId] = 0
  }
  if (customPrice != null) {
    if (isSpecialDish(productId)) {
      if (!Array.isArray(cartPrices.value[productId])) {
        cartPrices.value[productId] = []
      }
      cartPrices.value[productId].push(customPrice)
    } else {
      cartPrices.value[productId] = customPrice
    }
  }
  cart.value[productId]++
  syncDishToBackend(productId, customPrice)
}

// 确认特殊菜品定价，加入购物车
const confirmSpecialPrice = () => {
  if (!specialPriceInput.value || specialPriceInput.value <= 0) return
  const productId = specialPriceProduct.value.id
  addProductToCart(productId, specialPriceInput.value)
  showSpecialPriceModal.value = false
  specialPriceProduct.value = null
}

const cancelSpecialPrice = () => {
  showSpecialPriceModal.value = false
  specialPriceProduct.value = null
}

const decreaseQuantity = (productId) => {
  if (!cart.value[productId] || cart.value[productId] <= 0) return

  cart.value[productId]--

  if (isSpecialDish(productId)) {
    // 特殊菜品：pop 价格和 dishId
    if (Array.isArray(cartPrices.value[productId]) && cartPrices.value[productId].length > 0) {
      cartPrices.value[productId].pop()
      if (cartPrices.value[productId].length === 0) {
        delete cartPrices.value[productId]
      }
    }
    const entry = dishIdMap.value[productId]
    if (Array.isArray(entry) && entry.length > 0) {
      const dishId = entry.pop()
      if (entry.length === 0) delete dishIdMap.value[productId]
      if (dishId) {
        fetch(`${API_BASE}/dish/${dishId}`, { method: 'DELETE' }).catch(() => {})
      }
    }
  } else {
    // 普通菜品：数量 > 0 更新后端，= 0 删除行
    if (cart.value[productId] > 0) {
      const dishId = dishIdMap.value[productId]
      if (dishId) {
        fetch(`${API_BASE}/dish/${dishId}`, {
          method: 'PUT',
          headers: { 'Content-Type': 'application/json' },
          body: JSON.stringify({ dishsum: cart.value[productId] })
        }).catch(() => {})
      }
    } else {
      delete cartPrices.value[productId]
      deleteDishFromBackend(productId)
    }
  }

  if (cart.value[productId] === 0) {
    delete cart.value[productId]
  }
}

const removeItem = async (productId) => {
  const entry = dishIdMap.value[productId]
  if (isSpecialDish(productId) && Array.isArray(entry)) {
    for (const dishId of entry) {
      try { await fetch(`${API_BASE}/dish/${dishId}`, { method: 'DELETE' }) } catch (e) {}
    }
  } else if (entry) {
    try { await fetch(`${API_BASE}/dish/${entry}`, { method: 'DELETE' }) } catch (e) {}
  }
  delete cartPrices.value[productId]
  delete dishIdMap.value[productId]
  delete cart.value[productId]
  syncRoomStatus()
}

const goBack = () => {
  router.push('/home')
}

const editProduct = (product) => {
  router.push({ path: '/add-dish', query: { edit: product.id } })
}

const deleteProduct = async (product) => {
  try {
    const res = await fetch(`${API_BASE}/menu/${product.id}`, { method: 'DELETE' })
    const json = await res.json()
    if (json.code === 200) {
      products.value = products.value.filter(p => p.id !== product.id)
    }
  } catch (e) {
    // silently fail
  }
}

const editSeat = (seat) => {
  sessionStorage.setItem('editSeat', JSON.stringify(seat))
  router.push('/add-seat')
}

const truncateText = (text, maxLen) => {
  if (!text) return ''
  return text.length > maxLen ? text.slice(0, maxLen) + '…' : text
}

const selectSeat = (seat) => {
  if (selectedSeat.value && selectedSeat.value.id === seat.id) return
  selectedSeat.value = seat
  loadDishesForSeat(seat.id)
  fetchSeats()
}

const backToSeatList = () => {
  selectedSeat.value = null
  cart.value = {}
  cartPrices.value = {}
  dishIdMap.value = {}
  fetchSeats()
}

const transferMode = ref(false)

const filteredTransferSeats = computed(() => {
  if (!selectedSeat.value) return seats.value
  return seats.value.filter(s => s.id !== selectedSeat.value.id)
})

const startTransfer = () => {
  transferMode.value = true
}

const cancelTransfer = () => {
  transferMode.value = false
}

const transferToSeat = async (targetSeat) => {
  if (!selectedSeat.value) return
  const fromId = selectedSeat.value.id
  const toId = targetSeat.id
  try {
    const res = await fetch(`${API_BASE}/transfer-seat`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ fromSeatId: String(fromId), toSeatId: String(toId) })
    })
    const json = await res.json()
    if (json.code === 200) {
      transferMode.value = false
      selectedSeat.value = { ...targetSeat }
      loadDishesForSeat(toId)
      fetchSeats()
    }
  } catch (e) {
    console.error('转台失败', e)
  }
}
</script>

<style scoped>
/* ========================================
   Design Tokens
   ======================================== */
.order-layout {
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
  --radius-lg:       24px;
  --radius-full:     9999px;
  --shadow-sm:       0 1px 3px rgba(0,0,0,.04);
  --shadow-md:       0 4px 16px rgba(0,0,0,.06);
  --shadow-lg:       0 12px 40px rgba(0,0,0,.12);
  --ease-out:        cubic-bezier(.16,1,.3,1);
  --ease-in-out:     cubic-bezier(.65,0,.35,1);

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

.btn-topbar {
  padding: 7px 14px;
  border: 2px solid var(--color-border);
  border-radius: 10px;
  background: var(--color-surface);
  font-size: 14px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-text);
  margin-left: 8px;
  transition: all .2s var(--ease-out);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 5em;
}

.btn-topbar:hover {
  background: var(--color-hover);
  border-color: var(--color-text);
}

.topbar-end {
  display: flex;
  align-items: center;
}

/* ========================================
   Body: sidebar + grid
   ======================================== */
.order-body {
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

.category-search-wrap {
  padding: 0 4px 8px 4px;
}

.category-search-input {
  width: 100%;
  padding: 8px 10px;
  border: 1px solid var(--color-border);
  border-radius: var(--radius-sm);
  background: var(--color-bg);
  font-size: 12px;
  color: var(--color-text);
  outline: none;
  transition: border-color .2s var(--ease-out);
}

.category-search-input::placeholder {
  color: var(--color-secondary);
}

.category-search-input:focus {
  border-color: var(--color-accent);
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

/* ---- Category Skeleton ---- */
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

/* ---- Loading Grid ---- */
.loading-grid {
  flex: 1;
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  align-content: start;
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

/* ---- Empty Category ---- */
.empty-category {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--color-secondary);
  gap: 8px;
}

.empty-category .empty-icon {
  font-size: 48px;
}

.empty-category p {
  font-size: 15px;
  margin: 0;
}

/* ---- Product Grid ---- */
.product-grid {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  align-content: start;
}

/* ========================================
   Product Card
   ======================================== */
.product-card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  box-shadow: var(--shadow-sm);
  transition: transform .3s var(--ease-out), box-shadow .3s var(--ease-out);
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-3px);
  box-shadow: var(--shadow-md);
}

.card-media {
  aspect-ratio: 4 / 3;
  overflow: hidden;
  border-radius: var(--radius-md) var(--radius-md) 0 0;
  flex-shrink: 0;
}

.card-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform .4s var(--ease-out);
}

.product-card:hover .card-image {
  transform: scale(1.04);
}

.card-body {
  padding: 12px;
  flex: 1 0 auto;
  display: flex;
  flex-direction: column;
}

.card-name {
  font-size: 14px;
  font-weight: 600;
  margin: 0 0 4px;
  letter-spacing: -.01em;
  line-height: 1.3;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  flex-shrink: 0;
}

.card-desc {
  font-size: 12px;
  color: var(--color-secondary);
  margin: 0 0 10px;
  line-height: 1.4;
  max-height: 2.8em;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  word-break: break-word;
  flex-shrink: 0;
}

.card-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: auto;
  padding-top: 4px;
  flex-shrink: 0;
}

.card-price {
  font-size: 16px;
  font-weight: 700;
  letter-spacing: -.02em;
}

.card-stock {
  font-size: 11px;
  color: var(--color-secondary);
  margin-top: 6px;
  padding-top: 6px;
  border-top: 1px solid var(--color-border);
}

.card-stock.stock-low {
  color: #e67e22;
  font-weight: 600;
}

/* ========================================
   Stepper (quantity control)
   ======================================== */
.stepper {
  display: flex;
  align-items: center;
  gap: 6px;
}

.stepper-btn {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: var(--color-btn-bg);
  font-size: 15px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-text);
  transition: background .2s var(--ease-out);
}

.stepper-btn:hover {
  background: var(--color-hover);
}

.stepper-plus {
  background: var(--color-accent);
  color: #fff;
}

.stepper-plus:hover {
  background: #3a3a3c;
}

.stepper-value {
  font-size: 13px;
  font-weight: 600;
  min-width: 20px;
  text-align: center;
}

.stepper-sm .stepper-btn {
  width: 24px;
  height: 24px;
  font-size: 13px;
}

.stepper-sm .stepper-value {
  font-size: 12px;
  min-width: 16px;
}

/* ---- Edit Buttons ---- */
.btn-delete-card {
  width: 24px;
  height: 24px;
  border: none;
  border-radius: 50%;
  background: transparent;
  font-size: 13px;
  color: var(--color-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: all .2s;
}

.btn-delete-card:hover {
  background: #fbe9e7;
  color: #bf360c;
}

.btn-edit-card {
  width: 24px;
  height: 24px;
  border: none;
  border-radius: 50%;
  background: transparent;
  font-size: 14px;
  color: var(--color-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: all .2s;
}

.btn-edit-card:hover {
  background: var(--color-hover);
  color: var(--color-accent);
}

/* ---- Seat Row ---- */
.seat-row {
  display: flex;
  align-items: center;
  gap: 2px;
}

.seat-row .seat-item {
  flex: 1;
}

.btn-edit-seat {
  width: 26px;
  height: 26px;
  border: none;
  border-radius: 50%;
  background: transparent;
  font-size: 14px;
  color: var(--color-secondary);
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: all .2s;
}

.btn-edit-seat:hover {
  background: var(--color-hover);
  color: var(--color-accent);
}

.detail-head {
  padding: 16px;
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  flex-shrink: 0;
}

.detail-head-left {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.detail-close {
  width: 28px;
  height: 28px;
  border: none;
  border-radius: 50%;
  background: #f0f0f0;
  font-size: 18px;
  color: var(--color-secondary);
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  transition: all .2s;
}

.detail-close:hover {
  background: #e5dbcf;
  color: var(--color-text);
}

.detail-title {
  font-size: 18px;
  font-weight: 700;
  margin: 0;
}

.detail-category {
  font-size: 12px;
  color: var(--color-secondary);
}

.detail-back {
  font-size: 12px;
  color: var(--color-secondary);
  background: none;
  border: none;
  cursor: pointer;
  padding: 0;
  text-align: left;
  margin-top: 4px;
}

.detail-back:hover {
  color: var(--color-text);
}

.detail-divider {
  height: 1px;
  background: var(--color-border);
  margin: 0 16px;
}

.detail-body {
  flex: 1;
  overflow-y: auto;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.detail-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.detail-item-name {
  font-size: 14px;
  font-weight: 600;
  line-height: 1.3;
}

.detail-item-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.detail-item-price {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-text);
  min-width: 54px;
}

.detail-item-qty {
  font-size: 12px;
  color: var(--color-secondary);
}

.detail-del-btn {
  width: 22px;
  height: 22px;
  border: none;
  border-radius: 50%;
  background: #e0e0e0;
  color: #999;
  font-size: 14px;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all .15s;
  flex-shrink: 0;
}

.detail-del-btn:hover {
  background: #ff453a;
  color: #fff;
}

.detail-empty {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-secondary);
  font-size: 13px;
  padding: 20px;
}

.detail-summary {
  padding: 12px 16px;
  flex-shrink: 0;
}

.detail-summary-row {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  font-size: 13px;
  color: var(--color-secondary);
}

.detail-total-price {
  font-size: 18px;
  font-weight: 700;
  color: var(--color-text);
}

.detail-actions {
  padding: 8px 16px 12px;
  flex-shrink: 0;
}

.btn-transfer {
  width: 100%;
  padding: 10px;
  border: 2px dashed #ff9f0a;
  border-radius: 10px;
  background: #fff8f0;
  color: #e68900;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all .15s;
}

.btn-transfer:hover {
  background: #ff9f0a;
  color: #fff;
  border-color: #ff9f0a;
}

.btn-transfer.cancel {
  border-color: #9b8c7d;
  background: #f0f0f0;
  color: #9b8c7d;
}

.btn-transfer.cancel:hover {
  background: #9b8c7d;
  color: #fff;
}

.seat-item.transfer-target {
  border: 2px dashed #ff9f0a;
  background: #fff8f0;
}

.seat-item.transfer-target:hover {
  background: #fff0d5;
  border-color: #e68900;
}

.transfer-hint-panel {
  padding: 6px 16px;
  font-size: 12px;
  color: #ff9f0a;
  background: #fff8f0;
  text-align: center;
}

/* ========================================
   Seat Panel（右侧固定）
   ======================================== */
.seat-panel-fixed {
  width: 180px;
  flex-shrink: 0;
  background: var(--color-surface);
  border-left: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.seat-panel-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--color-secondary);
  padding: 16px 16px 10px;
  margin: 0;
  flex-shrink: 0;
  position: relative;
}

.seat-hint-toast {
  position: absolute;
  top: 44px;
  left: 50%;
  transform: translateX(-50%);
  background: var(--color-accent);
  color: #fffcf8;
  font-size: 12px;
  font-weight: 500;
  padding: 5px 14px;
  border-radius: 12px;
  white-space: nowrap;
  z-index: 10;
  animation: hintIn .3s var(--ease-out);
  pointer-events: none;
}

@keyframes hintIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-6px); }
  to   { opacity: 1; transform: translateX(-50%) translateY(0); }
}

.seat-panel-fixed.seat-hint {
  box-shadow: inset 0 0 0 2px var(--color-accent);
}

.seat-panel-fixed.transfer-mode {
  box-shadow: inset 0 0 0 2px #ff9f0a;
}

.transfer-hint {
  font-size: 11px;
  color: #ff9f0a;
  font-weight: 500;
  padding: 0 12px 8px;
  flex-shrink: 0;
}

.seat-panel-fixed .seat-skeleton {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0 12px;
}

.seat-panel-fixed .seat-skel-bar {
  height: 44px;
  border-radius: 8px;
  background: linear-gradient(90deg, #e5e5ea 25%, #f0f0f0 50%, #e5e5ea 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s infinite;
}

.seat-panel-fixed .seat-empty {
  text-align: center;
  color: var(--color-secondary);
  font-size: 13px;
  padding: 20px 0;
}

.seat-panel-fixed .seat-list {
  flex: 1;
  overflow-y: auto;
  padding: 4px 8px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.seat-panel-fixed .seat-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border: none;
  border-radius: var(--radius-sm);
  background: transparent;
  cursor: pointer;
  transition: all .2s var(--ease-out);
  text-align: left;
  position: relative;
}

.seat-panel-fixed .seat-item:hover {
  background: var(--color-hover);
}

.seat-panel-fixed .seat-item.occupied {
  opacity: 1;
}

.seat-panel-fixed .seat-item.active {
  background: var(--color-accent);
}

.seat-panel-fixed .seat-item.active .seat-number,
.seat-panel-fixed .seat-item.active .seat-type {
  color: #fff;
}

.seat-panel-fixed .seat-number {
  font-size: 14px;
  font-weight: 600;
  color: var(--color-text);
  flex-shrink: 0;
}

.seat-panel-fixed .seat-type {
  font-size: 11px;
  color: var(--color-secondary);
  flex: 1;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.seat-status-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.seat-status-dot.free {
  background: #30d158;
}

.seat-status-dot.occupied {
  background: #ff453a;
}

.seat-status-dot.reserved {
  background: #ff9f0a;
}

/* ========================================
   Responsive
   ======================================== */
/* 平板及以上：显示侧栏，隐藏移动标签 */
@media (min-width: 768px) {
  .sidebar {
    display: block;
  }

  .category-tabs-mobile {
    display: none;
  }

  .product-grid {
    grid-template-columns: repeat(3, 1fr);
    gap: 16px;
    padding: 20px;
  }
}

/* 宽屏：四列 */
@media (min-width: 1024px) {
  .product-grid {
    grid-template-columns: repeat(4, 1fr);
    gap: 20px;
    padding: 24px;
  }
}

/* 移动端隐藏座位面板 */
@media (max-width: 767px) {
  .seat-panel-fixed {
    display: none;
  }
}
/* ========================================
   弹窗公共样式（Teleport 到 body）
   ======================================== */

.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0,0,0,.4);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 200;
  animation: fadeIn .2s ease;
}

@keyframes fadeIn {
  from { opacity: 0; }
  to   { opacity: 1; }
}

.modal-card {
  position: relative;
  background: #fffcf8;
  border-radius: 24px;
  padding: 32px;
  width: 90%;
  animation: cardIn .35s cubic-bezier(.16,1,.3,1);
}

@keyframes cardIn {
  from { transform: translateY(20px); opacity: 0; }
  to   { transform: translateY(0); opacity: 1; }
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
  color: #3d322b;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background .2s;
}

.modal-close-btn:hover {
  background: #e5dbcf;
}

.modal-submit {
  padding: 14px 28px;
  border: none;
  border-radius: 25px;
  background: #5c3d2e;
  color: #fffcf8;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: transform .2s, box-shadow .2s, opacity .2s;
}

.modal-submit:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(92,61,46,.2);
}

.modal-submit:disabled {
  opacity: .5;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

/* ========================================
   Special Price Modal
   ======================================== */
.special-price-card {
  max-width: 380px;
}

.special-price-title {
  font-size: 18px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #3d322b;
}

.special-price-name {
  font-size: 15px;
  color: #5c3d2e;
  margin-bottom: 20px;
  padding: 8px 12px;
  background: #f8f4ef;
  border-radius: 8px;
}

.special-price-input-row {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 20px;
}

.special-price-field {
  flex: 1;
  padding: 12px 14px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 12px;
  font-size: 18px;
  font-weight: 600;
  color: #3d322b;
  outline: none;
  transition: all .2s;
}

.special-price-field:focus {
  background: #fffcf8;
  border-color: #5c3d2e;
}

.special-price-actions {
  display: flex;
  gap: 12px;
}

.special-price-actions .modal-submit {
  flex: 1;
}
</style>
