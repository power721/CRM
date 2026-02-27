<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const templates = ref([])
const instances = ref([])
const stats = ref({})
const loading = ref(true)
const activeTab = ref('templates')

const triggerTypes = ['MANUAL', 'ON_CREATE', 'ON_UPDATE', 'ON_STAGE_CHANGE', 'SCHEDULED', 'ON_FIELD_CHANGE']
const entityScopes = ['DEAL', 'CUSTOMER', 'CONTACT', 'LEAD', 'CONTRACT', 'TICKET']
const actionTypes = ['SEND_EMAIL', 'SEND_SMS', 'UPDATE_FIELD', 'CREATE_ACTIVITY', 'ASSIGN_USER', 'SEND_NOTIFICATION', 'WEBHOOK', 'WAIT']
const triggerColors = { MANUAL: '#94a3b8', ON_CREATE: '#10b981', ON_UPDATE: '#3b82f6', ON_STAGE_CHANGE: '#f59e0b', SCHEDULED: '#8b5cf6', ON_FIELD_CHANGE: '#06b6d4' }

const showModal = ref(false)
const editingId = ref(null)
const form = ref({ name: '', description: '', triggerType: 'MANUAL', entityScope: 'DEAL', triggerCondition: '', actions: '[]', enabled: true })

async function load() {
  loading.value = true
  try {
    const [tRes, iRes, sRes] = await Promise.all([api.getWorkflowTemplates(), api.getWorkflowInstances(), api.getWorkflowStats()])
    templates.value = tRes.data
    instances.value = iRes.data.content || iRes.data
    stats.value = sRes.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function openCreate() {
  editingId.value = null
  form.value = { name: '', description: '', triggerType: 'MANUAL', entityScope: 'DEAL', triggerCondition: '', actions: '[]', enabled: true }
  showModal.value = true
}

function openEdit(t) {
  editingId.value = t.id
  form.value = { name: t.name, description: t.description || '', triggerType: t.triggerType, entityScope: t.entityScope, triggerCondition: t.triggerCondition || '', actions: t.actions || '[]', enabled: t.enabled }
  showModal.value = true
}

async function save() {
  try {
    if (editingId.value) await api.updateWorkflowTemplate(editingId.value, form.value)
    else await api.createWorkflowTemplate(form.value)
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function toggle(id) { try { await api.toggleWorkflowTemplate(id); await load() } catch (e) { console.error(e) } }
async function remove(id) { if (!confirm(t('common.confirmDelete'))) return; try { await api.deleteWorkflowTemplate(id); await load() } catch (e) { console.error(e) } }

async function runManual(tpl) {
  const entityName = prompt(t('workflow.enterEntityName'))
  if (!entityName) return
  try { await api.runWorkflow(tpl.id, { entityType: tpl.entityScope, entityName }); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('workflow.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('workflow.newTemplate') }}</button>
    </div>

    <div class="stats-grid">
      <div class="stat-card"><div class="stat-value">{{ stats.totalTemplates || 0 }}</div><div class="stat-label">{{ $t('workflow.totalTemplates') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ stats.activeTemplates || 0 }}</div><div class="stat-label">{{ $t('workflow.active') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ stats.totalInstances || 0 }}</div><div class="stat-label">{{ $t('workflow.totalRuns') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ stats.completed || 0 }}</div><div class="stat-label">{{ $t('workflow.completed') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ stats.failed || 0 }}</div><div class="stat-label">{{ $t('workflow.failed') }}</div></div>
    </div>

    <div class="tab-row">
      <button class="tab-btn" :class="{ active: activeTab === 'templates' }" @click="activeTab = 'templates'">{{ $t('workflow.templates') }}</button>
      <button class="tab-btn" :class="{ active: activeTab === 'instances' }" @click="activeTab = 'instances'">{{ $t('workflow.history') }}</button>
    </div>

    <!-- Templates -->
    <div v-if="activeTab === 'templates'">
      <div class="wf-grid" v-if="templates.length">
        <div v-for="tpl in templates" :key="tpl.id" class="wf-card" :class="{ disabled: !tpl.enabled }">
          <div class="wf-header">
            <div class="wf-title">{{ tpl.name }}</div>
            <span class="enable-dot" :style="{ background: tpl.enabled ? '#10b981' : '#64748b' }"></span>
          </div>
          <p v-if="tpl.description" class="wf-desc">{{ tpl.description }}</p>
          <div class="wf-meta">
            <span class="trigger-badge" :style="{ background: (triggerColors[tpl.triggerType] || '#64748b') + '22', color: triggerColors[tpl.triggerType] || '#64748b' }">{{ $t('workflow.triggers.' + tpl.triggerType) }}</span>
            <span class="scope-badge">{{ $t('workflow.scopes.' + tpl.entityScope) }}</span>
            <span class="run-count">{{ tpl.executionCount }} {{ $t('workflow.runs') }}</span>
          </div>
          <div class="wf-actions">
            <button class="btn btn-secondary btn-sm" @click="openEdit(tpl)">{{ $t('common.edit') }}</button>
            <button class="btn btn-secondary btn-sm" @click="toggle(tpl.id)">{{ tpl.enabled ? $t('workflow.disable') : $t('workflow.enable') }}</button>
            <button v-if="tpl.triggerType === 'MANUAL' && tpl.enabled" class="btn btn-primary btn-sm" @click="runManual(tpl)">▶ {{ $t('workflow.run') }}</button>
            <button class="btn btn-danger btn-sm" @click="remove(tpl.id)">{{ $t('common.delete') }}</button>
          </div>
        </div>
      </div>
      <div v-else-if="!loading" class="card empty-state"><p>{{ $t('workflow.noTemplates') }}</p></div>
    </div>

    <!-- Instances -->
    <div v-if="activeTab === 'instances'">
      <table class="data-table" v-if="instances.length">
        <thead><tr>
          <th>{{ $t('workflow.templateName') }}</th>
          <th>{{ $t('common.status') }}</th>
          <th>{{ $t('workflow.entity') }}</th>
          <th>{{ $t('workflow.step') }}</th>
          <th>{{ $t('workflow.startedAt') }}</th>
          <th>{{ $t('workflow.completedAt') }}</th>
        </tr></thead>
        <tbody>
          <tr v-for="inst in instances" :key="inst.id">
            <td><strong>{{ inst.templateName }}</strong></td>
            <td><span class="status-badge" :class="'status-' + inst.status?.toLowerCase()">{{ inst.status }}</span></td>
            <td>{{ inst.entityName || inst.entityType }}</td>
            <td>{{ inst.currentStep }}/{{ inst.totalSteps }}</td>
            <td>{{ inst.startedAt ? new Date(inst.startedAt).toLocaleString() : '-' }}</td>
            <td>{{ inst.completedAt ? new Date(inst.completedAt).toLocaleString() : '-' }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="card empty-state"><p>{{ $t('workflow.noInstances') }}</p></div>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ editingId ? $t('workflow.editTemplate') : $t('workflow.newTemplateTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-group"><label>{{ $t('common.name') }} *</label><input v-model="form.name" class="form-control" required /></div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="form.description" class="form-control" rows="2"></textarea></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('workflow.trigger') }}</label><select v-model="form.triggerType" class="form-control"><option v-for="t in triggerTypes" :key="t" :value="t">{{ $t('workflow.triggers.' + t) }}</option></select></div>
              <div class="form-group"><label>{{ $t('workflow.scope') }}</label><select v-model="form.entityScope" class="form-control"><option v-for="s in entityScopes" :key="s" :value="s">{{ $t('workflow.scopes.' + s) }}</option></select></div>
            </div>
            <div class="form-group"><label>{{ $t('workflow.condition') }} (JSON)</label><textarea v-model="form.triggerCondition" class="form-control code-input" rows="3"></textarea></div>
            <div class="form-group"><label>{{ $t('workflow.actions') }} (JSON)</label><textarea v-model="form.actions" class="form-control code-input" rows="4"></textarea></div>
            <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.enabled" /> {{ $t('workflow.enabled') }}</label></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 12px 16px; }
.stat-value { font-size: 1.4rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.75rem; color: #94a3b8; }
.tab-row { display: flex; gap: 6px; margin-bottom: 16px; }
.tab-btn { padding: 8px 20px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.1); background: transparent; color: #94a3b8; cursor: pointer; font-size: 0.85rem; }
.tab-btn.active { background: rgba(99, 102, 241, 0.2); border-color: #6366f1; color: #c7d2fe; font-weight: 600; }
.wf-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(340px, 1fr)); gap: 14px; }
.wf-card { background: var(--card-bg, #1e293b); border-radius: 10px; padding: 16px 20px; }
.wf-card.disabled { opacity: 0.55; }
.wf-header { display: flex; justify-content: space-between; align-items: center; }
.wf-title { font-size: 1rem; font-weight: 700; color: #f1f5f9; }
.enable-dot { width: 10px; height: 10px; border-radius: 50%; }
.wf-desc { font-size: 0.8rem; color: #94a3b8; margin: 6px 0 10px; }
.wf-meta { display: flex; gap: 8px; flex-wrap: wrap; margin-bottom: 12px; }
.trigger-badge { padding: 2px 8px; border-radius: 6px; font-size: 0.72rem; font-weight: 600; }
.scope-badge { background: rgba(139, 92, 246, 0.12); color: #a78bfa; padding: 2px 8px; border-radius: 6px; font-size: 0.72rem; font-weight: 600; }
.run-count { font-size: 0.75rem; color: #64748b; }
.wf-actions { display: flex; gap: 4px; flex-wrap: wrap; }
.status-badge { padding: 2px 8px; border-radius: 6px; font-size: 0.72rem; font-weight: 600; }
.status-completed { background: rgba(16, 185, 129, 0.15); color: #10b981; }
.status-running { background: rgba(59, 130, 246, 0.15); color: #3b82f6; }
.status-failed { background: rgba(239, 68, 68, 0.15); color: #ef4444; }
.status-cancelled { background: rgba(148, 163, 184, 0.15); color: #94a3b8; }
.status-waiting { background: rgba(245, 158, 11, 0.15); color: #f59e0b; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.code-input { font-family: monospace; font-size: 0.82rem; }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 580px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
