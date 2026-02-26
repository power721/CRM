<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t } = useI18n()
const tags = ref([])
const showForm = ref(false)
const editing = ref(null)
const form = ref({ name: '', color: '#3b82f6' })

const presetColors = ['#3b82f6', '#ef4444', '#10b981', '#f59e0b', '#8b5cf6', '#ec4899', '#06b6d4', '#f97316', '#64748b', '#14b8a6']

async function loadTags() {
  try {
    const res = await api.getTags()
    tags.value = res.data
  } catch (e) { console.error(e) }
}

function openCreate() {
  editing.value = null
  form.value = { name: '', color: '#3b82f6' }
  showForm.value = true
}

function openEdit(tag) {
  editing.value = tag.id
  form.value = { name: tag.name, color: tag.color || '#3b82f6' }
  showForm.value = true
}

async function save() {
  try {
    if (editing.value) {
      await api.updateTag(editing.value, form.value)
    } else {
      await api.createTag(form.value)
    }
    showForm.value = false
    await loadTags()
  } catch (e) {
    alert(t('common.saveFailed'))
  }
}

async function deleteTag(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteTag(id)
    await loadTags()
  } catch (e) { console.error(e) }
}

onMounted(loadTags)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('tags.title') }}</h2>
      <button v-if="auth.isManager()" class="btn btn-primary" @click="openCreate">{{ $t('tags.newTag') }}</button>
    </div>

    <!-- Tag Form Modal -->
    <div v-if="showForm" class="modal-overlay" @click.self="showForm = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ editing ? $t('tags.editTag') : $t('tags.newTag') }}</h3>
          <button class="modal-close" @click="showForm = false">✕</button>
        </div>
        <form @submit.prevent="save">
          <div class="modal-body">
            <div class="form-group">
              <label>{{ $t('common.name') }} *</label>
              <input v-model="form.name" class="form-control" required />
            </div>
            <div class="form-group">
              <label>{{ $t('tags.color') }}</label>
              <div class="color-picker">
                <div
                  v-for="c in presetColors" :key="c"
                  class="color-swatch"
                  :class="{ selected: form.color === c }"
                  :style="{ background: c }"
                  @click="form.color = c"
                ></div>
                <input type="color" v-model="form.color" class="color-input" />
              </div>
            </div>
            <div class="form-group">
              <label>{{ $t('tags.preview') }}</label>
              <span class="tag-badge" :style="{ background: form.color + '22', color: form.color, border: '1px solid ' + form.color }">{{ form.name || 'Tag' }}</span>
            </div>
          </div>
          <div class="modal-footer">
            <button type="submit" class="btn btn-primary btn-sm">{{ editing ? $t('common.update') : $t('common.create') }}</button>
            <button type="button" class="btn btn-secondary btn-sm" @click="showForm = false">{{ $t('common.cancel') }}</button>
          </div>
        </form>
      </div>
    </div>

    <!-- Tags Grid -->
    <div v-if="tags.length" class="tags-grid">
      <div v-for="tag in tags" :key="tag.id" class="tag-card">
        <div class="tag-card-header">
          <span class="tag-badge" :style="{ background: (tag.color || '#3b82f6') + '22', color: tag.color || '#3b82f6', border: '1px solid ' + (tag.color || '#3b82f6') }">{{ tag.name }}</span>
        </div>
        <div class="tag-card-actions">
          <button v-if="auth.isManager()" class="btn btn-secondary btn-sm" @click="openEdit(tag)">{{ $t('common.edit') }}</button>
          <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="deleteTag(tag.id)">{{ $t('common.delete') }}</button>
        </div>
      </div>
    </div>
    <div v-else class="empty-state"><p>{{ $t('tags.noTags') }}</p></div>
  </div>
</template>

<style scoped>
.tags-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}
.tag-card {
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.tag-card-header { display: flex; align-items: center; }
.tag-card-actions { display: flex; gap: 8px; }
.tag-badge {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 16px;
  font-size: 0.85rem;
  font-weight: 500;
}
.color-picker {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
  align-items: center;
  margin-top: 4px;
}
.color-swatch {
  width: 28px;
  height: 28px;
  border-radius: 6px;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.15s;
}
.color-swatch.selected {
  border-color: #fff;
  transform: scale(1.15);
}
.color-swatch:hover { transform: scale(1.1); }
.color-input {
  width: 32px;
  height: 28px;
  border: none;
  background: transparent;
  cursor: pointer;
  padding: 0;
}
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}
.modal-card {
  background: var(--card-bg, #1e293b);
  border-radius: 12px;
  width: 400px;
  max-width: 90vw;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
}
.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px 12px;
}
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px; }
.modal-footer { padding: 12px 24px 20px; display: flex; gap: 8px; justify-content: flex-end; }
</style>
