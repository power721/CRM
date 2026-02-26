<script setup>
import { ref, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const props = defineProps({
  entityType: { type: String, required: true },
  entityId: { type: [Number, String], default: null },
})

const { t } = useI18n()
const attachments = ref([])
const uploading = ref(false)
const fileInput = ref(null)

async function load() {
  if (!props.entityId) return
  try {
    const res = await api.getAttachments(props.entityType, props.entityId)
    attachments.value = res.data
  } catch (e) {
    console.error('Failed to load attachments', e)
  }
}

async function onFileSelect(e) {
  const files = e.target.files
  if (!files.length || !props.entityId) return
  uploading.value = true
  try {
    for (const file of files) {
      await api.uploadAttachment(file, props.entityType, props.entityId)
    }
    await load()
  } catch (e) {
    console.error('Failed to upload', e)
  } finally {
    uploading.value = false
    if (fileInput.value) fileInput.value.value = ''
  }
}

async function download(att) {
  try {
    const res = await api.downloadAttachment(att.id)
    const url = window.URL.createObjectURL(new Blob([res.data]))
    const link = document.createElement('a')
    link.href = url
    link.setAttribute('download', att.originalName)
    document.body.appendChild(link)
    link.click()
    link.remove()
    window.URL.revokeObjectURL(url)
  } catch (e) {
    console.error('Failed to download', e)
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteAttachment(id)
    attachments.value = attachments.value.filter(a => a.id !== id)
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function formatSize(bytes) {
  if (bytes < 1024) return bytes + ' B'
  if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
  return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
}

function fileIcon(contentType) {
  if (!contentType) return '📎'
  if (contentType.startsWith('image/')) return '🖼️'
  if (contentType.includes('pdf')) return '📕'
  if (contentType.includes('word') || contentType.includes('document')) return '📘'
  if (contentType.includes('sheet') || contentType.includes('excel')) return '📗'
  if (contentType.includes('presentation') || contentType.includes('powerpoint')) return '📙'
  if (contentType.includes('zip') || contentType.includes('rar') || contentType.includes('archive')) return '🗜️'
  return '📄'
}

watch(() => props.entityId, (newVal) => {
  if (newVal) load()
})

onMounted(() => {
  if (props.entityId) load()
})
</script>

<template>
  <div class="attachment-panel">
    <div class="attachment-header">
      <h4>{{ $t('attachments.title') }}</h4>
      <label v-if="auth.isManager() && props.entityId" class="btn btn-secondary btn-sm upload-btn">
        {{ uploading ? $t('attachments.uploading') : $t('attachments.upload') }}
        <input ref="fileInput" type="file" multiple hidden @change="onFileSelect" :disabled="uploading" />
      </label>
    </div>

    <div v-if="!props.entityId" class="attachment-hint">
      {{ $t('attachments.saveFirst') }}
    </div>

    <div v-else-if="attachments.length" class="attachment-list">
      <div v-for="att in attachments" :key="att.id" class="attachment-item">
        <span class="att-icon">{{ fileIcon(att.contentType) }}</span>
        <div class="att-info">
          <span class="att-name" @click="download(att)">{{ att.originalName }}</span>
          <span class="att-meta">{{ formatSize(att.fileSize) }} · {{ att.uploadedBy }}</span>
        </div>
        <div class="att-actions">
          <button class="btn-icon" @click="download(att)" :title="$t('attachments.download')">⬇</button>
          <button v-if="auth.isAdmin()" class="btn-icon btn-icon-danger" @click="remove(att.id)" :title="$t('common.delete')">✕</button>
        </div>
      </div>
    </div>

    <div v-else class="attachment-empty">
      {{ $t('attachments.noAttachments') }}
    </div>
  </div>
</template>

<style scoped>
.attachment-panel {
  margin-top: 24px;
  border-top: 1px solid #e2e8f0;
  padding-top: 16px;
}

.attachment-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.attachment-header h4 {
  margin: 0;
  font-size: 1rem;
  color: #0f172a;
}

.upload-btn {
  cursor: pointer;
}

.attachment-hint {
  color: #94a3b8;
  font-size: 0.9rem;
  text-align: center;
  padding: 16px;
  border: 1px dashed #d1d5db;
  border-radius: 8px;
}

.attachment-list {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.attachment-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  background: #f8fafc;
  border-radius: 6px;
  border: 1px solid #e2e8f0;
}

.att-icon {
  font-size: 1.3rem;
  flex-shrink: 0;
}

.att-info {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.att-name {
  font-weight: 500;
  color: #2563eb;
  cursor: pointer;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.att-name:hover {
  text-decoration: underline;
}

.att-meta {
  font-size: 0.8rem;
  color: #94a3b8;
}

.att-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.btn-icon {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: white;
  cursor: pointer;
  font-size: 0.8rem;
  color: #2563eb;
  transition: all 0.15s;
}

.btn-icon:hover {
  background: #eff6ff;
  border-color: #2563eb;
}

.btn-icon-danger {
  color: #ef4444;
}

.btn-icon-danger:hover {
  background: #fef2f2;
  border-color: #ef4444;
}

.attachment-empty {
  color: #94a3b8;
  font-size: 0.9rem;
  text-align: center;
  padding: 16px;
}
</style>
