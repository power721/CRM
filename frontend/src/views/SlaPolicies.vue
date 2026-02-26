<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t } = useI18n()
const policies = ref([])
const loading = ref(true)

const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
const priorityColors = { LOW: '#6b7280', MEDIUM: '#3b82f6', HIGH: '#f59e0b', URGENT: '#ef4444' }

// Modal
const showModal = ref(false)
const editingId = ref(null)
const form = ref({ name: '', description: '', responseTimeHours: 4, resolutionTimeHours: 24, priority: 'MEDIUM', active: true, escalationEnabled: false, escalationAfterHours: 0 })

async function load() {
  loading.value = true
  try { policies.value = (await api.getSlaPolicies()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function openCreate() {
  editingId.value = null
  form.value = { name: '', description: '', responseTimeHours: 4, resolutionTimeHours: 24, priority: 'MEDIUM', active: true, escalationEnabled: false, escalationAfterHours: 0 }
  showModal.value = true
}

function openEdit(p) {
  editingId.value = p.id
  form.value = { name: p.name, description: p.description || '', responseTimeHours: p.responseTimeHours, resolutionTimeHours: p.resolutionTimeHours, priority: p.priority, active: p.active, escalationEnabled: p.escalationEnabled, escalationAfterHours: p.escalationAfterHours }
  showModal.value = true
}

async function save() {
  try {
    if (editingId.value) { await api.updateSlaPolicy(editingId.value, form.value) }
    else { await api.createSlaPolicy(form.value) }
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteSlaPolicy(id); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('sla.title') }}</h2>
      <button v-if="auth.isManager()" class="btn btn-primary" @click="openCreate">{{ $t('sla.newPolicy') }}</button>
    </div>

    <div class="card">
      <table class="data-table" v-if="policies.length">
        <thead><tr><th>{{ $t('common.name') }}</th><th>{{ $t('ticket.priorityLabel') }}</th><th>{{ $t('sla.responseTime') }}</th><th>{{ $t('sla.resolutionTime') }}</th><th>{{ $t('sla.escalation') }}</th><th>{{ $t('common.status') }}</th><th>{{ $t('common.actions') }}</th></tr></thead>
        <tbody>
          <tr v-for="p in policies" :key="p.id">
            <td><strong>{{ p.name }}</strong></td>
            <td><span :style="{ color: priorityColors[p.priority], fontWeight: 700 }">{{ $t('ticket.priorities.' + p.priority) }}</span></td>
            <td>{{ p.responseTimeHours }}h</td>
            <td>{{ p.resolutionTimeHours }}h</td>
            <td>{{ p.escalationEnabled ? p.escalationAfterHours + 'h' : '-' }}</td>
            <td><span class="status-badge" :style="{ background: p.active ? '#10b98122' : '#6b728022', color: p.active ? '#10b981' : '#6b7280' }">{{ p.active ? $t('marketingForm.active') : $t('marketingForm.inactive') }}</span></td>
            <td class="actions">
              <button v-if="auth.isManager()" class="btn btn-secondary btn-sm" @click="openEdit(p)">{{ $t('common.edit') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(p.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('sla.noPolicies') }}</p></div>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ editingId ? $t('sla.editPolicy') : $t('sla.newPolicyTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-group"><label>{{ $t('common.name') }} *</label><input v-model="form.name" class="form-control" required /></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('ticket.priorityLabel') }}</label><select v-model="form.priority" class="form-control"><option v-for="p in priorities" :key="p" :value="p">{{ $t('ticket.priorities.' + p) }}</option></select></div>
              <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.active" /> {{ $t('marketingForm.active') }}</label></div>
            </div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('sla.responseTime') }} (h)</label><input v-model.number="form.responseTimeHours" type="number" min="1" class="form-control" /></div>
              <div class="form-group"><label>{{ $t('sla.resolutionTime') }} (h)</label><input v-model.number="form.resolutionTimeHours" type="number" min="1" class="form-control" /></div>
            </div>
            <div class="form-row">
              <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.escalationEnabled" /> {{ $t('sla.escalation') }}</label></div>
              <div class="form-group" v-if="form.escalationEnabled"><label>{{ $t('sla.escalationAfter') }} (h)</label><input v-model.number="form.escalationAfterHours" type="number" min="1" class="form-control" /></div>
            </div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="form.description" class="form-control" rows="2"></textarea></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; margin-top: 24px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 500px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; }
</style>
