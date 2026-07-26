<template>
  <div class="comments-layout">
    <header class="topbar">
      <div class="topbar-start">
        <button class="btn-icon" @click="goBack" aria-label="返回"><span>←</span></button>
        <span class="topbar-title">备注列表</span>
      </div>
      <span class="topbar-count" v-if="commentList.length > 0">共 {{ commentList.length }} 条</span>
    </header>
    <div class="comments-body">
      <div v-if="loading" class="loading-state">加载中...</div>
      <div v-else-if="commentList.length === 0" class="empty-state"><p>暂无备注</p></div>
      <div v-else class="comments-list">
        <div v-for="c in commentList" :key="c.id" class="comment-card">
          <div class="comment-body">
            <p class="comment-text">{{ c.comment }}</p>
            <span class="comment-date">{{ formatDate(c.date) }}</span>
          </div>
          <button class="comment-delete-btn" @click="handleDelete(c.id)" :disabled="deleting === c.id">
            {{ deleting === c.id ? '删除中...' : '删除' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { API_BASE } from '../api.js'
const router = useRouter()
const commentList = ref([])
const loading = ref(true)
const deleting = ref(null)
const goBack = () => { router.push('/home') }
const formatDate = (dateStr) => { if (!dateStr) return ''; return dateStr.replace('T', ' ').substring(0, 19) }
const fetchComments = async () => {
  loading.value = true
  try {
    const res = await fetch(`${API_BASE}/comment/list`)
    const json = await res.json()
    if (json.code === 200 && json.data) commentList.value = json.data
  } catch (e) {}
  loading.value = false
}
const handleDelete = async (id) => {
  if (!confirm('确定要删除这条备注吗？')) return
  deleting.value = id
  try {
    const res = await fetch(`${API_BASE}/comment/${id}`, { method: 'DELETE' })
    const json = await res.json()
    if (json.code === 200) commentList.value = commentList.value.filter(c => c.id !== id)
  } catch (e) {}
  deleting.value = null
}
onMounted(() => { fetchComments() })
</script>
<style scoped>
.comments-layout{min-height:100vh;display:flex;flex-direction:column;background:#f5f0e8}
.topbar{display:flex;align-items:center;justify-content:space-between;padding:14px 20px;background:#fff;border-bottom:1px solid #e8e0d5;flex-shrink:0}
.topbar-start{display:flex;align-items:center;gap:12px}
.btn-icon{width:36px;height:36px;border:none;border-radius:50%;background:#f0e8db;font-size:18px;color:#5c3d2e;cursor:pointer;display:flex;align-items:center;justify-content:center;transition:background .15s}
.btn-icon:hover{background:#e0d5c2}
.topbar-title{font-size:18px;font-weight:700;color:#3d322b}
.topbar-count{font-size:13px;color:#9b8c7d}
.comments-body{flex:1;overflow-y:auto;padding:16px 20px}
.loading-state,.empty-state{text-align:center;padding:60px 20px;color:#9b8c7d;font-size:14px}
.empty-state p{margin:0}
.comments-list{display:flex;flex-direction:column;gap:10px}
.comment-card{display:flex;align-items:center;justify-content:space-between;padding:14px 16px;background:#fff;border-radius:12px;transition:box-shadow .15s}
.comment-card:hover{box-shadow:0 2px 8px rgba(0,0,0,.06)}
.comment-body{flex:1;min-width:0}
.comment-text{margin:0 0 6px;font-size:15px;color:#3d322b;word-break:break-all;line-height:1.5}
.comment-date{font-size:12px;color:#9b8c7d}
.comment-delete-btn{flex-shrink:0;margin-left:16px;padding:7px 18px;border:1px solid #e0d5c2;border-radius:20px;background:#fffcf8;color:#c62828;font-size:13px;cursor:pointer;transition:all .15s}
.comment-delete-btn:hover{background:#fff0f0;border-color:#e8c0c0}
.comment-delete-btn:disabled{opacity:.6;cursor:not-allowed}
</style>
