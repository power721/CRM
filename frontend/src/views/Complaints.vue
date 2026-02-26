<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'

const { t } = useI18n()
const complaints = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const filterStatus = ref('')
const filterSeverity = ref('')
const search = ref('')

const statuses = ['RECEIVED', 'INVESTIGATING', 'RESOLVED', 'CLOSED', 'REJECTED']
const severities = ['LOW', 'MEDIUM', 'HIGH', 'CRITICAL']
const statusColors = { RECEIVED: '#3b82f6', INVESTIGATING: '#8b5cf6', RESOLVED: '#10b981', CLOSED: '#6b7280', REJECTED: '#ef4444' }
const sevColors = { LOW: '#6b7280', MEDIUM: '#3b82f6', HIGH: '#f59e0b', CRITICAL: '#ef4444' }

// Create/Edit modal
const showModal = ref(false)
const editingId = ref(null)
const customers = ref([])
const users = ref([])
const formData = ref({ title: '', description: '', severity: 'MEDIUM', customerId: null, handlerId: null, ticketId: null, rootCause: '', resolution: '', preventionMeasures: '' })

// Resolve modal
const showResolveModal = ref(false)
const resolveId = ref(null)
const resolveForm = ref({ rootCause: '', resolution: '', preventionMeasures: '' })

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: 'createdAt,desc' }
    if (search.value) params.search = search.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterSeverity.value) params.severity = filterSeverity.value
    const res = await api.getComplaints(params)
    complaints.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSearch() { currentPage.value = 0; load() }

async function openCreate() {
  editingId.value = null
  formData.value = { title: '', description: '', severity: 'MEDIUM', customerId: null, handlerId: null, ticketId: null, rootCause: '', resolution: '', preventionMeasures: '' }
  try { const [cRes, uRes] = await Promise.all([api.getCustomers(), api.getUsers()]); customers.value = cRes.data?.content || cRes.data || []; users.value = uRes.data } catch (e) { console.error(e) }
  showModal.value = true
}

async function openEdit(c) {
  editingId.value = c.id
  formData.value = { title: c.title, description: c.description || '', severity: c.severity, customerId: c.customer?.id || null, handlerId: c.handler?.id || null, ticketId: c.ticket?.id || null, rootCause: c.rootCause || '', resolution: c.resolution || '', preventionMeasures: c.preventionMeasures || '' }
  try { const [cRes, uRes] = await Promise.all([api.getCustomers(), api.getUsers()]); customers.value = cRes.data?.content || cRes.data || []; users.value = uRes.data } catch (e) { console.error(e) }
  showModal.value = true
}

async function save() {
  try {
    if (editingId.value) { await api.updateComplaint(editingId.value, formData.value) }
    else { await api.createComplaint(formData.value) }
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function investigate(id) { try { await api.investigateComplaint(id); await load() } catch (e) { console.error(e) } }
function openResolve(c) { resolveId.value = c.id; resolveForm.value = { rootCause: c.rootCause || '', resolution: c.resolution || '', preventionMeasures: c.preventionMeasures || '' }; showResolveModal.value = true }
async function doResolve() { try { await api.resolveComplaint(resolveId.value, resolveForm.value); showResolveModal.value = false; await load() } catch (e) { console.error(e) } }
async function closeComplaint(id) { try { await api.closeComplaint(id); await load() } catch (e) { console.error(e) } }
async function remove(id) { if (!confirm(t('common.confirmDelete'))) return; try { await api.deleteComplaint(id); await load() } catch (e) { console.error(e) } }

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('complaint.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('complaint.newComplaint') }}</button>
    </div>

    <div class="filter-bar">
      <input v-model="search" class="form-control search-input" :placeholder="$t('common.search')" @keyup.enter="onSearch" />
      <select v-model="filterStatus" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in statuses" :key="s" :value="s">{{ $t('complaint.statuses.' + s) }}</option>
      </select>
      <select v-model="filterSeverity" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('complaint.allSeverities') }}</option>
        <option v-for="s in severities" :key="s" :value="s">{{ $t('complaint.severities.' + s) }}</option>
      </select>
    </div>

    <div class="card">
      <table class="data-table" v-if="complaints.length">
        <thead><tr><th>#</th><th>{{ $t('ticket.ticketTitle') }}</th><th>{{ $t('complaint.severity') }}</th><th>{{ $t('common.status') }}</th><th>{{ $t('common.customer') }}</th><th>{{ $t('complaint.handler') }}</th><th>{{ $t('common.actions') }}</th></tr></thead>
        <tbody>
          <tr v-for="c in complaints" :key="c.id">
            <td>{{ c.id }}</td>
            <td><strong>{{ c.title }}</strong></td>
            <td><span class="priority-badge" :style="{ color: sevColors[c.severity] }">{{ $t('complaint.severities.' + c.severity) }}</span></td>
            <td><span class="status-badge" :style="{ background: (statusColors[c.status] || '#6b7280') + '22', color: statusColors[c.status] }">{{ $t('complaint.statuses.' + c.status) }}</span></td>
            <td>{{ c.customer?.name || '-' }}</td>
            <td>{{ c.handler?.displayName || '-' }}</td>
            <td class="actions">
              <button class="btn btn-secondary btn-sm" @click="openEdit(c)">{{ $t('common.edit') }}</button>
              <button v-if="c.status === 'RECEIVED'" class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="investigate(c.id)">{{ $t('complaint.investigate') }}</button>
              <button v-if="c.status !== 'RESOLVED' && c.status !== 'CLOSED'" class="btn btn-sm" style="background:#10b981;color:#fff" @click="openResolve(c)">{{ $t('ticket.resolve') }}</button>
              <button v-if="c.status === 'RESOLVED'" class="btn btn-sm" style="background:#6b7280;color:#fff" @click="closeComplaint(c.id)">{{ $t('ticket.close') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('complaint.noComplaints') }}</p></div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Create/Edit Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header"><h3>{{ editingId ? $t('complaint.editComplaint') : $t('complaint.newComplaintTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-group"><label>{{ $t('ticket.ticketTitle') }} *</label><input v-model="formData.title" class="form-control" required /></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('complaint.severity') }}</label><select v-model="formData.severity" class="form-control"><option v-for="s in severities" :key="s" :value="s">{{ $t('complaint.severities.' + s) }}</option></select></div>
              <div class="form-group"><label>{{ $t('common.customer') }}</label><select v-model="formData.customerId" class="form-control"><option :value="null">{{ $t('common.none') }}</option><option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option></select></div>
            </div>
            <div class="form-group"><label>{{ $t('complaint.handler') }}</label><select v-model="formData.handlerId" class="form-control"><option :value="null">{{ $t('common.none') }}</option><option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option></select></div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="formData.description" class="form-control" rows="3"></textarea></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>

    <!-- Resolve Modal -->
    <div v-if="showResolveModal" class="modal-overlay" @click.self="showResolveModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header"><h3>{{ $t('complaint.resolveComplaint') }}</h3><button class="modal-close" @click="showResolveModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="doResolve">
            <div class="form-group"><label>{{ $t('complaint.rootCause') }}</label><textarea v-model="resolveForm.rootCause" class="form-control" rows="2"></textarea></div>
            <div class="form-group"><label>{{ $t('ticket.resolution') }}</label><textarea v-model="resolveForm.resolution" class="form-control" rows="2"></textarea></div>
            <div class="form-group"><label>{{ $t('complaint.prevention') }}</label><textarea v-model="resolveForm.preventionMeasures" class="form-control" rows="2"></textarea></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ $t('ticket.resolve') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.search-input { max-width: 240px; }
.filter-input { max-width: 180px; }
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.priority-badge { font-weight: 700; font-size: 0.82rem; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-wide { width: 560px; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
