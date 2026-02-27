<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t } = useI18n()
const reports = ref([])
const loading = ref(true)

const reportTypes = ['TABLE', 'BAR_CHART', 'LINE_CHART', 'PIE_CHART', 'FUNNEL', 'KPI']
const typeIcons = { TABLE: '📊', BAR_CHART: '📶', LINE_CHART: '📈', PIE_CHART: '🥧', FUNNEL: '🔻', KPI: '🎯' }

// Modal
const showModal = ref(false)
const editingId = ref(null)
const form = ref({ name: '', description: '', type: 'TABLE', config: '{}', ownerId: null, shared: false })

async function load() {
  loading.value = true
  try { reports.value = (await api.getCustomReports()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function openCreate() {
  editingId.value = null
  form.value = { name: '', description: '', type: 'TABLE', config: '{}', ownerId: null, shared: false }
  showModal.value = true
}

function openEdit(r) {
  editingId.value = r.id
  form.value = { name: r.name, description: r.description || '', type: r.type, config: r.config || '{}', ownerId: r.owner?.id || null, shared: r.shared }
  showModal.value = true
}

async function save() {
  try {
    if (editingId.value) { await api.updateCustomReport(editingId.value, form.value) }
    else { await api.createCustomReport(form.value) }
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteCustomReport(id); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('customReport.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('customReport.newReport') }}</button>
    </div>

    <div class="reports-grid" v-if="reports.length">
      <div v-for="r in reports" :key="r.id" class="report-card">
        <div class="report-icon">{{ typeIcons[r.type] || '📊' }}</div>
        <div class="report-info">
          <h4>{{ r.name }}</h4>
          <p v-if="r.description">{{ r.description }}</p>
          <div class="report-meta">
            <span class="type-badge">{{ $t('customReport.types.' + r.type) }}</span>
            <span v-if="r.shared" class="shared-badge">{{ $t('customReport.shared') }}</span>
            <span v-if="r.owner" class="owner-text">{{ r.owner.displayName }}</span>
          </div>
        </div>
        <div class="report-actions">
          <button class="btn btn-secondary btn-sm" @click="openEdit(r)">{{ $t('common.edit') }}</button>
          <button class="btn btn-danger btn-sm" @click="remove(r.id)">{{ $t('common.delete') }}</button>
        </div>
      </div>
    </div>
    <div v-else-if="!loading" class="card empty-state">
      <p>{{ $t('customReport.noReports') }}</p>
      <p>{{ $t('customReport.addFirst') }}</p>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ editingId ? $t('customReport.editReport') : $t('customReport.newReportTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-group"><label>{{ $t('common.name') }} *</label><input v-model="form.name" class="form-control" required /></div>
            <div class="form-group">
              <label>{{ $t('customReport.reportType') }}</label>
              <select v-model="form.type" class="form-control">
                <option v-for="tp in reportTypes" :key="tp" :value="tp">{{ typeIcons[tp] }} {{ $t('customReport.types.' + tp) }}</option>
              </select>
            </div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="form.description" class="form-control" rows="2"></textarea></div>
            <div class="form-group"><label>{{ $t('customReport.config') }} (JSON)</label><textarea v-model="form.config" class="form-control code-input" rows="6"></textarea></div>
            <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.shared" /> {{ $t('customReport.shared') }}</label></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.reports-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 14px; }
.report-card { background: var(--card-bg, #1e293b); border-radius: 10px; padding: 16px 20px; display: flex; gap: 14px; align-items: flex-start; }
.report-icon { font-size: 1.8rem; }
.report-info { flex: 1; }
.report-info h4 { margin: 0 0 4px; font-size: 1rem; color: #f1f5f9; }
.report-info p { margin: 0 0 8px; font-size: 0.8rem; color: #94a3b8; }
.report-meta { display: flex; gap: 8px; align-items: center; flex-wrap: wrap; }
.type-badge { background: rgba(99, 102, 241, 0.15); color: #818cf8; padding: 2px 8px; border-radius: 8px; font-size: 0.7rem; font-weight: 600; }
.shared-badge { background: rgba(16, 185, 129, 0.15); color: #10b981; padding: 2px 8px; border-radius: 8px; font-size: 0.7rem; font-weight: 600; }
.owner-text { font-size: 0.75rem; color: #64748b; }
.report-actions { display: flex; flex-direction: column; gap: 4px; }
.code-input { font-family: monospace; font-size: 0.82rem; }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 520px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
