<template>
  <div class="add-dish-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回">
          <span>←</span>
        </button>
        <span class="topbar-title">{{ isEditing ? '修改菜品' : '添加菜品' }}</span>
      </div>
      <div class="topbar-end">
        <button class="btn-save" @click="handleSave" :disabled="uploading">保存</button>
      </div>
    </header>

    <main class="form-body">
      <!-- 图片上传 -->
      <section class="card">
        <h3 class="card-heading">菜品图片</h3>
        <div class="image-upload">
          <div v-if="uploading" class="image-uploading">
            <div class="upload-spinner"></div>
            <span class="upload-status-text">上传中...</span>
          </div>
          <div v-else-if="uploadFailed" class="image-upload-failed" @click="retryUpload">
            <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="#ff453a" stroke-width="1.5">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="8" x2="12" y2="12"/>
              <line x1="12" y1="16" x2="12.01" y2="16"/>
            </svg>
            <span class="upload-status-text error">上传失败，点击重试</span>
          </div>
          <div v-else-if="imagePreview" class="image-preview" @click="triggerUpload">
            <img :src="imagePreview" alt="预览" />
            <div class="image-overlay">
              <span>点击更换</span>
            </div>
          </div>
          <div v-else class="image-placeholder" @click="triggerUpload">
            <svg width="36" height="36" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <polyline points="21 15 16 10 5 21"/>
            </svg>
            <span class="placeholder-text">点击上传图片</span>
            <span class="placeholder-hint">支持 JPG、PNG，自动裁剪为 4:3 比例</span>
          </div>
          <input
            ref="fileInput"
            type="file"
            accept="image/*"
            class="file-input-hidden"
            @change="onFileChange"
          />
        </div>
      </section>

      <!-- 基本信息 -->
      <section class="card">
        <h3 class="card-heading">基本信息</h3>
        <div class="form-fields">
          <div class="form-row">
            <label class="form-label">菜品名称</label>
            <input
              type="text"
              v-model="form.name"
              class="form-input"
              placeholder="请输入菜品名称"
              maxlength="30"
            />
          </div>
          <div class="form-row">
            <label class="form-label">所属品类</label>
            <div class="category-combo" ref="comboRef">
              <div class="combo-input-row">
                <input
                  type="text"
                  v-model="form.category"
                  class="form-input combo-input"
                  placeholder="选择或输入品类名称"
                  maxlength="20"
                  @focus="showCategoryDropdown = true"
                  @input="onCategoryInput"
                />
                <button
                  class="combo-toggle"
                  @click="toggleCategoryDropdown"
                  :class="{ open: showCategoryDropdown }"
                  type="button"
                >
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="6 9 12 15 18 9"/>
                  </svg>
                </button>
              </div>
              <div
                v-if="showCategoryDropdown && filteredCategoryOptions.length > 0"
                class="combo-dropdown"
                @mousedown.prevent
              >
                <div
                  v-for="cat in filteredCategoryOptions"
                  :key="cat"
                  :class="['combo-option', { active: form.category === cat }]"
                  @click="selectCategory(cat)"
                >
                  {{ cat }}
                </div>
              </div>
              <div
                v-else-if="showCategoryDropdown && form.category && !filteredCategoryOptions.length"
                class="combo-dropdown combo-empty"
              >
                <span class="combo-new-hint">按回车或保存以创建新品类 "{{ form.category }}"</span>
              </div>
            </div>
          </div>
          <div class="form-row">
            <label class="form-label">价格</label>
            <div class="price-input-wrapper">
              <span class="price-symbol">¥</span>
              <input
                type="number"
                v-model.number="form.price"
                class="form-input price-input"
                placeholder="0.00"
                step="0.01"
                min="0"
              />
            </div>
          </div>
          <div class="form-row">
            <label class="form-label">库存数量</label>
            <input
              type="number"
              v-model.number="form.inventoryQuantity"
              class="form-input"
              placeholder="-1=无限"
                min="-1"
              step="1"
            />
          </div>
        </div>
      </section>

      <!-- 详细信息 -->
      <section class="card">
        <h3 class="card-heading">详细信息</h3>
        <div class="form-fields">
          <div class="form-row">
            <label class="form-label">描述</label>
            <textarea
              v-model="form.description"
              class="form-textarea"
              placeholder="请输入菜品描述"
              rows="3"
              maxlength="200"
            ></textarea>
            <span class="char-count">{{ form.description.length }}/200</span>
          </div>
          <div class="form-row">
            <!-- 勾选后价格可选填，点餐时弹窗输入金额 -->
            <label class="form-label">特殊菜品</label>
            <label class="checkbox-label">
              <input type="checkbox" v-model="form.special" class="special-checkbox" />
              <span class="checkbox-text">标记为特殊菜品（结账时需逐项确认）</span>
            </label>
          </div>
        </div>
      </section>
    </main>

    <!-- ========== 裁剪弹窗 ========== -->
    <Teleport to="body">
      <div v-if="showCropModal" class="crop-overlay">
        <div class="crop-container" ref="cropContainerRef">
          <div class="crop-header">
            <h3>裁剪图片（4:3 比例，与商品展示一致）</h3>
            <span class="crop-hint">拖拽选取框即可调整裁剪区域</span>
          </div>
          <div
            class="crop-stage"
            ref="cropStageRef"
            @mousedown="onCropMouseDown"
          >
            <img
              :src="cropSourceUrl"
              class="crop-source-img"
              ref="cropImgRef"
              @load="onCropImageLoad"
            />
            <div class="crop-shade"></div>
            <div
              class="crop-box"
              ref="cropBoxRef"
              :style="cropBoxStyle"
            >
              <div class="crop-grid">
                <div class="crop-grid-line h1"></div>
                <div class="crop-grid-line h2"></div>
                <div class="crop-grid-line v1"></div>
                <div class="crop-grid-line v2"></div>
              </div>
              <div class="crop-corner tl"></div>
              <div class="crop-corner tr"></div>
              <div class="crop-corner bl"></div>
              <div class="crop-corner br"></div>
            </div>
          </div>
          <div class="crop-actions">
            <button class="crop-btn cancel" @click="cancelCrop">取消</button>
            <button class="crop-btn confirm" @click="confirmCrop">确认裁剪</button>
          </div>
        </div>
      </div>
    </Teleport>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter, useRoute } from 'vue-router'

import { API_BASE, getImageUrl, IMG_PLACEHOLDER } from '../api.js'

const router = useRouter()
const route = useRoute()

const isEditing = ref(false)
const editingProductId = ref(null)

const categoryOptions = ref([])
const loadingCategories = ref(false)
const showCategoryDropdown = ref(false)
const comboRef = ref(null)

const filteredCategoryOptions = computed(() => {
  const keyword = form.category.trim().toLowerCase()
  if (!keyword) return categoryOptions.value
  return categoryOptions.value.filter(c => c.toLowerCase().includes(keyword))
})

const fetchCategories = async () => {
  loadingCategories.value = true
  try {
    const res = await fetch(`${API_BASE}/categories`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      categoryOptions.value = Array.isArray(json.data) ? json.data : []
    }
  } catch (e) {
    /* silently fail, user can still type */
  } finally {
    loadingCategories.value = false
  }
}

const fetchProductForEdit = async (productId) => {
  try {
    const res = await fetch(`${API_BASE}/menu/${productId}`)
    const json = await res.json()
    if (json.code === 200 && json.data) {
      const p = json.data
      form.name = p.name || ''
      form.category = p.category || ''
      form.price = p.price != null ? Number(p.price) : null
      form.originalPrice = p.originalPrice != null ? Number(p.originalPrice) : null
      form.inventoryQuantity = p.inventoryQuantity != null ? p.inventoryQuantity : -1
      form.description = p.description || ''
      form.tags = p.tags || []
      form.isHot = p.isHot || false
      form.special = p.status === 0
      if (p.image) {
        uploadedImageUrl.value = p.image
        imagePreview.value = getFullImageUrl(p.image)
      }
      editingProductId.value = p.id
      isEditing.value = true
    }
  } catch (e) {
    console.error('Failed to fetch product for edit', e)
  }
}

const getFullImageUrl = (image) => getImageUrl(image)

const toggleCategoryDropdown = () => {
  showCategoryDropdown.value = !showCategoryDropdown.value
}

const selectCategory = (cat) => {
  form.category = cat
  showCategoryDropdown.value = false
}

const onCategoryInput = () => {
  showCategoryDropdown.value = true
}

const handleClickOutside = (e) => {
  if (comboRef.value && !comboRef.value.contains(e.target)) {
    showCategoryDropdown.value = false
  }
}

onMounted(() => {
  fetchCategories()
  document.addEventListener('click', handleClickOutside)
  const editId = route.query.edit
  if (editId) {
    fetchProductForEdit(Number(editId))
  }
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
  document.removeEventListener('mousemove', onCropMouseMove)
  document.removeEventListener('mouseup', onCropMouseUp)
})

const fileInput = ref(null)
const imagePreview = ref(null)
const uploadedImageUrl = ref('')
const uploading = ref(false)
const uploadFailed = ref(false)
const pendingFile = ref(null)
const tagInput = ref('')

const form = reactive({
  name: '',
  category: '',
  price: null,
  originalPrice: null,
  inventoryQuantity: -1,
  description: '',
  tags: [],
  isHot: false,
  special: false
})

const triggerUpload = () => {
  fileInput.value.click()
}

const onFileChange = (e) => {
  const file = e.target.files[0]
  if (!file) return
  pendingFile.value = file
  uploadFailed.value = false

  const reader = new FileReader()
  reader.onload = (ev) => {
    cropSourceUrl.value = ev.target.result
    showCropModal.value = true
  }
  reader.readAsDataURL(file)
  e.target.value = ''
}

const retryUpload = () => {
  if (!pendingFile.value) return
  doUpload(pendingFile.value)
}

const showCropModal = ref(false)
const cropSourceUrl = ref('')
const cropImgRef = ref(null)
const cropStageRef = ref(null)
const cropBoxRef = ref(null)
const cropContainerRef = ref(null)
const cropBoxStyle = ref({})
const cropImageSize = ref({ w: 0, h: 0 })
const cropPos = ref({ x: 0, y: 0 })
const cropSize = ref({ w: 200, h: 150 })
let dragStart = null

const onCropImageLoad = () => {
  const img = cropImgRef.value
  if (!img) return
  const naturalW = img.naturalWidth
  const naturalH = img.naturalHeight
  const stage = cropStageRef.value
  if (!stage) return
  const stageW = stage.clientWidth
  const scale = Math.min(stageW / naturalW, 1)
  const displayW = naturalW * scale
  const displayH = naturalH * scale
  cropImageSize.value = { w: displayW, h: displayH }

  const boxH = Math.min(displayH * 0.85, 300)
  const boxW = boxH * (4 / 3)
  const bw = Math.min(boxW, displayW * 0.95)
  const bh = bw * (3 / 4)
  cropSize.value = { w: bw, h: bh }
  cropPos.value = {
    x: (displayW - bw) / 2,
    y: (displayH - bh) / 2
  }
  applyCropBoxStyle()
}

const applyCropBoxStyle = () => {
  cropBoxStyle.value = {
    left: cropPos.value.x + 'px',
    top: cropPos.value.y + 'px',
    width: cropSize.value.w + 'px',
    height: cropSize.value.h + 'px'
  }
}

const clampCropPos = () => {
  const maxX = cropImageSize.value.w - cropSize.value.w
  const maxY = cropImageSize.value.h - cropSize.value.h
  cropPos.value.x = Math.max(0, Math.min(cropPos.value.x, maxX))
  cropPos.value.y = Math.max(0, Math.min(cropPos.value.y, maxY))
}

const onCropMouseDown = (e) => {
  if (!cropBoxRef.value) return
  const rect = cropBoxRef.value.getBoundingClientRect()
  const stageRect = cropStageRef.value.getBoundingClientRect()
  const clickX = e.clientX - stageRect.left
  const clickY = e.clientY - stageRect.top
  const boxLeft = rect.left - stageRect.left
  const boxTop = rect.top - stageRect.top
  const boxRight = boxLeft + rect.width
  const boxBottom = boxTop + rect.height
  const margin = 8
  if (clickX < boxLeft - margin || clickX > boxRight + margin ||
      clickY < boxTop - margin || clickY > boxBottom + margin) {
    return
  }
  dragStart = {
    mouseX: e.clientX,
    mouseY: e.clientY,
    boxX: cropPos.value.x,
    boxY: cropPos.value.y
  }
  e.preventDefault()
  document.addEventListener('mousemove', onCropMouseMove)
  document.addEventListener('mouseup', onCropMouseUp)
}

const onCropMouseMove = (e) => {
  if (!dragStart) return
  const dx = e.clientX - dragStart.mouseX
  const dy = e.clientY - dragStart.mouseY
  cropPos.value.x = dragStart.boxX + dx
  cropPos.value.y = dragStart.boxY + dy
  clampCropPos()
  applyCropBoxStyle()
}

const onCropMouseUp = () => {
  dragStart = null
  document.removeEventListener('mousemove', onCropMouseMove)
  document.removeEventListener('mouseup', onCropMouseUp)
}

const cancelCrop = () => {
  showCropModal.value = false
  cropSourceUrl.value = ''
  pendingFile.value = null
}

const confirmCrop = async () => {
  const img = cropImgRef.value
  if (!img) return
  const naturalW = img.naturalWidth
  const naturalH = img.naturalHeight
  const displayW = cropImageSize.value.w
  const displayH = cropImageSize.value.h
  const scaleX = naturalW / displayW
  const scaleY = naturalH / displayH
  const sx = cropPos.value.x * scaleX
  const sy = cropPos.value.y * scaleY
  const sw = cropSize.value.w * scaleX
  const sh = cropSize.value.h * scaleY

  const canvas = document.createElement('canvas')
  canvas.width = 400
  canvas.height = 300
  const ctx = canvas.getContext('2d')
  ctx.drawImage(img, sx, sy, sw, sh, 0, 0, 400, 300)

  showCropModal.value = false
  cropSourceUrl.value = ''

  canvas.toBlob(async (blob) => {
    if (!blob) {
      alert('裁剪失败')
      return
    }
    imagePreview.value = URL.createObjectURL(blob)
    const croppedFile = new File([blob], pendingFile.value.name, { type: blob.type || 'image/jpeg' })
    await doUpload(croppedFile)
  }, 'image/jpeg', 0.9)
}

const doUpload = async (file) => {
  uploading.value = true
  uploadFailed.value = false

  const reader = new FileReader()
  reader.onload = (ev) => {
    imagePreview.value = ev.target.result
  }
  reader.readAsDataURL(file)

  const formData = new FormData()
  formData.append('file', file)
  try {
    const res = await fetch(`${API_BASE}/upload`, {
      method: 'POST',
      body: formData
    })
    const json = await res.json()
    if (json.code === 200) {
      uploadedImageUrl.value = json.data
      uploadFailed.value = false
    } else {
      uploadFailed.value = true
      alert('图片上传失败: ' + (json.message || '未知错误'))
    }
  } catch (err) {
    uploadFailed.value = true
    alert('图片上传网络错误，请检查后端服务是否启动')
  } finally {
    uploading.value = false
  }
}

const addTag = () => {
  const tag = tagInput.value.trim()
  if (!tag || form.tags.includes(tag)) return
  form.tags.push(tag)
  tagInput.value = ''
}

const removeTag = (index) => {
  form.tags.splice(index, 1)
}

const handleSave = async () => {
    // 校验必填项：特殊菜品可不填价格（点餐时手动输入）
  if (!form.name || !form.category || (!form.special && !form.price)) {
    alert('请填写必填项：名称、品类、价格（特殊菜品可不填价格）')
    return
  }
  const category = form.category.trim()

  if (!categoryOptions.value.includes(category)) {
    try {
      const catRes = await fetch(`${API_BASE}/categories`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name: category })
      })
      const catJson = await catRes.json()
      if (catJson.code === 200 || catJson.code === 409) {
        if (!categoryOptions.value.includes(category)) {
          categoryOptions.value.push(category)
        }
      } else {
        alert('品类创建失败: ' + (catJson.message || '未知错误'))
        return
      }
    } catch (e) {
      alert('品类创建网络错误')
      return
    }
  }

  const payload = {
    name: form.name,
    category: category,
    price: form.price,
    description: form.description || '',
    image: uploadedImageUrl.value || '',
    inventoryQuantity: form.inventoryQuantity != null ? form.inventoryQuantity : -1,
    // 特殊菜品 status=0，普通菜品 status=1
    status: form.special ? 0 : 1
  }
  if (isEditing.value && editingProductId.value) {
    payload.id = editingProductId.value
  }

  const url = isEditing.value ? `${API_BASE}/menu/update` : `${API_BASE}/menu/add`
  try {
    const response = await fetch(url, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(payload)
    })
    const result = await response.json()
    if (result.code === 200) {
      router.back()
    } else {
      console.error('保存失败:', result.message)
    }
  } catch (error) {
    console.error('网络错误:', error)
  }
}

const goBack = () => {
  router.back()
}
</script>

<style scoped>
.add-dish-layout {
  --color-bg:        #faf7f2;
  --color-surface:   #fffcf8;
  --color-text:      #3d322b;
  --color-secondary: #9b8c7d;
  --color-accent:    #5c3d2e;
  --color-border:    #e8e0d5;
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

.btn-icon:hover { background: #e0e0e0; }

.btn-save {
  padding: 7px 18px;
  background: var(--color-accent);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: background .2s;
}

.btn-save:hover { background: #4a3024; }

.btn-save:disabled {
  background: #a0a0a8;
  cursor: not-allowed;
}

/* ---- Body ---- */
.form-body {
  max-width: 560px;
  margin: 0 auto;
  padding: 16px;
}

/* ---- Card ---- */
.card {
  background: var(--color-surface);
  border-radius: var(--radius-md);
  padding: 20px;
  margin-bottom: 12px;
}

.card-heading {
  font-size: 15px;
  font-weight: 600;
  margin: 0 0 16px;
}

/* ---- Image Upload ---- */
.image-upload {
  display: flex;
  justify-content: center;
}

.image-placeholder {
  width: 160px;
  height: 160px;
  border: 2px dashed #d5cdc4;
  border-radius: var(--radius-md);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all .2s;
  color: var(--color-secondary);
  gap: 8px;
}

.image-placeholder:hover {
  border-color: var(--color-accent);
  color: var(--color-accent);
  background: #fafafa;
}

.image-uploading {
  width: 160px;
  height: 160px;
  border: 2px solid var(--color-border);
  border-radius: var(--radius-md);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: var(--color-secondary);
  background: #fafafa;
}

.upload-spinner {
  width: 28px;
  height: 28px;
  border: 3px solid var(--color-border);
  border-top-color: var(--color-accent);
  border-radius: 50%;
  animation: spin .7s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.image-upload-failed {
  width: 160px;
  height: 160px;
  border: 2px dashed #ff453a;
  border-radius: var(--radius-md);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  gap: 8px;
  background: #fff5f5;
  transition: all .2s;
}

.image-upload-failed:hover {
  border-color: #d63031;
  background: #ffebeb;
}

.upload-status-text {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-secondary);
}

.upload-status-text.error {
  color: #ff453a;
}

.placeholder-text {
  font-size: 14px;
  font-weight: 500;
}

.placeholder-hint {
  font-size: 11px;
  color: #b8a99c;
}

.image-preview {
  width: 160px;
  height: 160px;
  border-radius: var(--radius-md);
  overflow: hidden;
  position: relative;
  cursor: pointer;
}

.image-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0,0,0,.35);
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  opacity: 0;
  transition: opacity .2s;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.file-input-hidden {
  display: none;
}

/* ---- Form Fields ---- */
.form-fields {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 500;
  color: var(--color-secondary);
}

.form-input {
  width: 100%;
  padding: 11px 14px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 10px;
  font-size: 15px;
  color: var(--color-text);
  outline: none;
  transition: all .2s;
  box-sizing: border-box;
}

.form-input:focus {
  background: #fff;
  border-color: var(--color-accent);
}

.form-input::placeholder {
  color: #b8a99c;
}

/* ---- Category Combobox ---- */
.category-combo {
  position: relative;
}

.combo-input-row {
  position: relative;
  display: flex;
  align-items: center;
}

.combo-input {
  width: 100%;
  padding-right: 40px;
}

.combo-toggle {
  position: absolute;
  right: 4px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 8px;
  background: transparent;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--color-secondary);
  transition: all .2s;
}

.combo-toggle:hover {
  background: #e5dbcf;
}

.combo-toggle.open {
  transform: translateY(-50%) rotate(180deg);
}

.combo-dropdown {
  position: absolute;
  top: 100%;
  left: 0;
  right: 0;
  margin-top: 4px;
  background: #fff;
  border: 1px solid var(--color-border);
  border-radius: 10px;
  box-shadow: 0 8px 24px rgba(0,0,0,.08);
  z-index: 100;
  max-height: 200px;
  overflow-y: auto;
}

.combo-option {
  padding: 10px 14px;
  font-size: 14px;
  cursor: pointer;
  color: var(--color-text);
  transition: background .15s;
}

.combo-option:first-child {
  border-radius: 10px 10px 0 0;
}

.combo-option:last-child {
  border-radius: 0 0 10px 10px;
}

.combo-option:hover {
  background: #f0f0f5;
}

.combo-option.active {
  background: var(--color-accent);
  color: #fff;
}

.combo-empty {
  padding: 14px;
  text-align: center;
}

.combo-new-hint {
  font-size: 13px;
  color: var(--color-secondary);
}

/* ---- Price ---- */
.price-input-wrapper {
  position: relative;
}

.price-symbol {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 15px;
  color: var(--color-secondary);
  font-weight: 500;
}

.price-input {
  padding-left: 30px;
}

/* ---- Textarea ---- */
.form-textarea {
  width: 100%;
  padding: 11px 14px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 10px;
  font-size: 15px;
  color: var(--color-text);
  outline: none;
  resize: vertical;
  font-family: inherit;
  transition: all .2s;
  box-sizing: border-box;
}

.form-textarea:focus {
  background: #fff;
  border-color: var(--color-accent);
}

.form-textarea::placeholder {
  color: #b8a99c;
}

.char-count {
  font-size: 12px;
  color: #b8a99c;
  text-align: right;
}

.checkbox-label {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.special-checkbox {
  width: 18px;
  height: 18px;
  accent-color: #5c3d2e;
  cursor: pointer;
  margin: 0;
}

.checkbox-text {
  font-size: 14px;
  color: #5c3d2e;
}

/* ---- Tags ---- */
.tags-wrapper {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tags-list {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.tag-item {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: var(--color-accent);
  color: #fff;
  border-radius: 14px;
  font-size: 12px;
  font-weight: 500;
}

.tag-remove {
  border: none;
  background: none;
  color: inherit;
  font-size: 14px;
  cursor: pointer;
  padding: 0;
  line-height: 1;
  opacity: .7;
}

.tag-remove:hover { opacity: 1; }

.tag-input-row {
  display: flex;
  gap: 8px;
}

.tag-input {
  flex: 1;
  padding: 9px 12px;
  background: #f8f4ef;
  border: 2px solid transparent;
  border-radius: 10px;
  font-size: 14px;
  color: var(--color-text);
  outline: none;
  transition: all .2s;
}

.tag-input:focus {
  background: #fff;
  border-color: var(--color-accent);
}

.tag-input::placeholder {
  color: #b8a99c;
}

.tag-add-btn {
  width: 36px;
  height: 36px;
  border: none;
  border-radius: 10px;
  background: var(--color-accent);
  color: #fff;
  font-size: 18px;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: background .2s;
  flex-shrink: 0;
}

.tag-add-btn:hover { background: #4a3024; }

.tag-add-btn:disabled {
  background: #d5cdc4;
  cursor: not-allowed;
}

/* ---- Toggle Row ---- */
.toggle-row {
  flex-direction: row;
  justify-content: space-between;
  align-items: center;
}

.toggle-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.toggle-desc {
  font-size: 12px;
  color: #b8a99c;
}

/* ---- Switch ---- */
.switch {
  position: relative;
  display: inline-block;
  width: 48px;
  height: 28px;
  flex-shrink: 0;
}

.switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.switch-slider {
  position: absolute;
  inset: 0;
  background: #e5e5ea;
  border-radius: 28px;
  cursor: pointer;
  transition: background .25s var(--ease-out);
}

.switch-slider::before {
  content: '';
  position: absolute;
  height: 24px;
  width: 24px;
  left: 2px;
  bottom: 2px;
  background: #fff;
  border-radius: 50%;
  transition: transform .25s var(--ease-out);
  box-shadow: 0 1px 4px rgba(0,0,0,.15);
}

.switch input:checked + .switch-slider {
  background: var(--color-accent);
}

.switch input:checked + .switch-slider::before {
  transform: translateX(20px);
}
</style>

<style>
/* ========================================
   Crop Modal (Teleported to body, non-scoped)
   ======================================== */
.crop-overlay {
  position: fixed;
  inset: 0;
  z-index: 1000;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  animation: cropOverlayIn .25s ease;
}

@keyframes cropOverlayIn {
  from { opacity: 0; }
  to   { opacity: 1; }
}

.crop-container {
  background: #fff;
  border-radius: 20px;
  width: 90vw;
  max-width: 520px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  animation: cropContainerIn .3s cubic-bezier(.16,1,.3,1);
}

@keyframes cropContainerIn {
  from { transform: translateY(20px) scale(.96); opacity: 0; }
  to   { transform: translateY(0) scale(1); opacity: 1; }
}

.crop-header {
  padding: 20px 20px 8px;
  text-align: center;
}

.crop-header h3 {
  font-size: 17px;
  font-weight: 600;
  color: #1d1d1f;
  margin: 0 0 4px;
}

.crop-hint {
  font-size: 12px;
  color: #86868b;
}

.crop-stage {
  position: relative;
  margin: 12px 20px;
  background: #1d1d1f;
  border-radius: 12px;
  overflow: hidden;
  min-height: 260px;
  max-height: 50vh;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: grab;
  user-select: none;
}

.crop-stage:active {
  cursor: grabbing;
}

.crop-source-img {
  display: block;
  max-width: 100%;
  max-height: 50vh;
  object-fit: contain;
  pointer-events: none;
}

.crop-shade {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.45);
  pointer-events: none;
  border-radius: 12px;
}

.crop-box {
  position: absolute;
  border-radius: 4px;
  box-shadow: 0 0 0 9999px rgba(0, 0, 0, 0.45);
  cursor: move;
  z-index: 10;
}

.crop-grid {
  position: absolute;
  inset: 0;
}

.crop-grid-line {
  position: absolute;
  background: rgba(255, 255, 255, 0.35);
}

.crop-grid-line.h1 {
  top: 33.33%;
  left: 0;
  right: 0;
  height: 1px;
}

.crop-grid-line.h2 {
  top: 66.66%;
  left: 0;
  right: 0;
  height: 1px;
}

.crop-grid-line.v1 {
  left: 33.33%;
  top: 0;
  bottom: 0;
  width: 1px;
}

.crop-grid-line.v2 {
  left: 66.66%;
  top: 0;
  bottom: 0;
  width: 1px;
}

.crop-corner {
  position: absolute;
  width: 12px;
  height: 12px;
  border-color: #fff;
  border-style: solid;
}

.crop-corner.tl {
  top: -2px;
  left: -2px;
  border-width: 3px 0 0 3px;
  border-radius: 3px 0 0 0;
}

.crop-corner.tr {
  top: -2px;
  right: -2px;
  border-width: 3px 3px 0 0;
  border-radius: 0 3px 0 0;
}

.crop-corner.bl {
  bottom: -2px;
  left: -2px;
  border-width: 0 0 3px 3px;
  border-radius: 0 0 0 3px;
}

.crop-corner.br {
  bottom: -2px;
  right: -2px;
  border-width: 0 3px 3px 0;
  border-radius: 0 0 3px 0;
}

.crop-actions {
  display: flex;
  gap: 12px;
  padding: 16px 20px 20px;
}

.crop-btn {
  flex: 1;
  padding: 13px;
  border: none;
  border-radius: 12px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all .2s;
}

.crop-btn.cancel {
  background: #f0f0f0;
  color: #1d1d1f;
}

.crop-btn.cancel:hover {
  background: #e0e0e0;
}

.crop-btn.confirm {
  background: #1d1d1f;
  color: #fff;
}

.crop-btn.confirm:hover {
  background: #3a3a3c;
}
</style>