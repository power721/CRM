<script setup>
import { ref, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const props = defineProps({
  entityType: { type: String, required: true },
  entityId: { type: [String, Number], default: null },
})

const { t } = useI18n()
const comments = ref([])
const newComment = ref('')
const editingId = ref(null)
const editContent = ref('')
const loading = ref(false)

async function load() {
  if (!props.entityId) return
  loading.value = true
  try {
    const res = await api.getComments(props.entityType, props.entityId)
    comments.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function addComment() {
  if (!newComment.value.trim() || !props.entityId) return
  try {
    await api.createComment({
      content: newComment.value.trim(),
      entityType: props.entityType,
      entityId: Number(props.entityId),
    })
    newComment.value = ''
    await load()
  } catch (e) { console.error(e) }
}

function startEdit(comment) {
  editingId.value = comment.id
  editContent.value = comment.content
}

function cancelEdit() {
  editingId.value = null
  editContent.value = ''
}

async function saveEdit(id) {
  if (!editContent.value.trim()) return
  try {
    await api.updateComment(id, { content: editContent.value.trim() })
    editingId.value = null
    editContent.value = ''
    await load()
  } catch (e) { console.error(e) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteComment(id)
    await load()
  } catch (e) { console.error(e) }
}

function formatDate(dt) {
  if (!dt) return ''
  return new Date(dt).toLocaleString()
}

onMounted(load)
watch(() => props.entityId, load)
</script>

<template>
  <div v-if="props.entityId" class="comment-section">
    <h4 class="section-title">{{ $t('comments.title') }}</h4>

    <div class="comment-input">
      <textarea v-model="newComment" class="form-control" rows="2" :placeholder="$t('comments.placeholder')"></textarea>
      <button class="btn btn-primary btn-sm" @click="addComment" :disabled="!newComment.trim()">{{ $t('comments.add') }}</button>
    </div>

    <div v-if="loading" class="comment-loading">{{ $t('common.loading') }}</div>

    <div v-else-if="comments.length" class="comment-list">
      <div v-for="c in comments" :key="c.id" class="comment-item">
        <div class="comment-header">
          <span class="comment-author">{{ c.author }}</span>
          <span class="comment-time">{{ formatDate(c.createdAt) }}</span>
        </div>

        <div v-if="editingId === c.id" class="comment-edit">
          <textarea v-model="editContent" class="form-control" rows="2"></textarea>
          <div class="comment-edit-actions">
            <button class="btn btn-primary btn-sm" @click="saveEdit(c.id)">{{ $t('common.save') }}</button>
            <button class="btn btn-secondary btn-sm" @click="cancelEdit">{{ $t('common.cancel') }}</button>
          </div>
        </div>

        <div v-else>
          <p class="comment-content">{{ c.content }}</p>
          <div v-if="auth.isManager()" class="comment-actions">
            <button class="btn-link" @click="startEdit(c)">{{ $t('common.edit') }}</button>
            <button class="btn-link danger" @click="remove(c.id)">{{ $t('common.delete') }}</button>
          </div>
        </div>
      </div>
    </div>

    <div v-else class="comment-empty">{{ $t('comments.noComments') }}</div>
  </div>
</template>

<style scoped>
.comment-section {
  margin-top: 24px;
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}
.section-title {
  font-size: 1rem;
  font-weight: 600;
  color: #f1f5f9;
  margin: 0 0 16px;
}
.comment-input {
  display: flex;
  gap: 8px;
  align-items: flex-end;
  margin-bottom: 20px;
}
.comment-input textarea { flex: 1; }
.comment-list { display: flex; flex-direction: column; gap: 12px; }
.comment-item {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  padding: 12px 16px;
}
.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}
.comment-author {
  font-weight: 600;
  color: #3b82f6;
  font-size: 0.85rem;
}
.comment-time {
  color: #64748b;
  font-size: 0.75rem;
}
.comment-content {
  margin: 0;
  color: #cbd5e1;
  font-size: 0.9rem;
  white-space: pre-wrap;
  line-height: 1.5;
}
.comment-actions {
  display: flex;
  gap: 12px;
  margin-top: 6px;
}
.btn-link {
  background: none;
  border: none;
  color: #94a3b8;
  font-size: 0.8rem;
  cursor: pointer;
  padding: 0;
}
.btn-link:hover { color: #3b82f6; }
.btn-link.danger:hover { color: #ef4444; }
.comment-edit { display: flex; flex-direction: column; gap: 8px; }
.comment-edit-actions { display: flex; gap: 8px; }
.comment-empty { color: #64748b; font-size: 0.9rem; }
.comment-loading { color: #94a3b8; font-size: 0.9rem; }
</style>
