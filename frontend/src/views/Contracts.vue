<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()
const contracts = ref([])
const search = ref('')
const filterStatus = ref('')
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')

const statuses = ['DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'ACTIVE', 'EXPIRED', 'TERMINATED', 'REJECTED']

const showRejectModal = ref(false)
const rejectId = ref(null)
const rejectReason = ref('')

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    if (filterStatus.value) params.status = filterStatus.value
    const res = await api.getContracts(params)
    contracts.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) } finally { loading.value = false }
}

async function submitForApproval(id) {
  try { await api.submitContract(id); await load() } catch (e) { console.error(e) }
}
async function approve(id) {
  try { await api.approveContract(id); await load() } catch (e) { console.error(e) }
}
function openReject(id) { rejectId.value = id; rejectReason.value = ''; showRejectModal.value = true }
async function doReject() {
  try { await api.rejectContract(rejectId.value, rejectReason.value); showRejectModal.value = false; await load() } catch (e) { console.error(e) }
}
async function activate(id) {
  try { await api.activateContract(id); await load() } catch (e) { console.error(e) }
}
async function terminate(id) {
  if (!confirm(t('contracts.confirmTerminate'))) return
  try { await api.terminateContract(id); await load() } catch (e) { console.error(e) }
}
async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteContract(id); await load() } catch (e) { console.error(e) }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

function formatAmount(v) { return v != null ? Number(v).toLocaleString() : '-' }

onMounted(() => load())
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('contracts.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/contracts/new" class="btn btn-primary">{{ $t('contracts.newContract') }}</router-link>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="currentPage = 0; load()" :placeholder="$t('contracts.searchPlaceholder')" />
        <select v-model="filterStatus" class="form-control" style="max-width:180px" @change="currentPage=0;load()">
          <option value="">{{ $t('contracts.allStatuses') }}</option>
          <option v-for="s in statuses" :key="s" :value="s">{{ $t('contracts.status.' + s) }}</option>
        </select>
        <button class="btn btn-secondary" @click="currentPage=0;load()">{{ $t('common.search') }}</button>
      </div>

      <table class="data-table" v-if="contracts.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('contracts.contractNumber')" field="contractNumber" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('contracts.titleField')" field="title" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('contracts.amount')" field="amount" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.status')" field="status" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('contracts.startDate')" field="startDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('contracts.endDate')" field="endDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in contracts" :key="c.id">
            <td><strong>{{ c.contractNumber }}</strong></td>
            <td>{{ c.title }}</td>
            <td>{{ c.customer?.name || '-' }}</td>
            <td>{{ formatAmount(c.amount) }}</td>
            <td><span class="badge" :class="'badge-' + c.status?.toLowerCase().replace('_','-')">{{ c.status ? $t('contracts.status.' + c.status) : '-' }}</span></td>
            <td>{{ c.startDate || '-' }}</td>
            <td>{{ c.endDate || '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/contracts/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager() && c.status === 'DRAFT'" class="btn btn-sm" style="background:#3b82f6;color:#fff" @click="submitForApproval(c.id)">{{ $t('contracts.submit') }}</button>
              <button v-if="auth.isManager() && c.status === 'PENDING_APPROVAL'" class="btn btn-sm" style="background:#10b981;color:#fff" @click="approve(c.id)">{{ $t('contracts.approve') }}</button>
              <button v-if="auth.isManager() && c.status === 'PENDING_APPROVAL'" class="btn btn-sm" style="background:#ef4444;color:#fff" @click="openReject(c.id)">{{ $t('contracts.reject') }}</button>
              <button v-if="auth.isManager() && c.status === 'APPROVED'" class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="activate(c.id)">{{ $t('contracts.activate') }}</button>
              <button v-if="auth.isManager() && c.status === 'ACTIVE'" class="btn btn-sm" style="background:#f59e0b;color:#fff" @click="terminate(c.id)">{{ $t('contracts.terminate') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('contracts.noContracts') }}</p>
        <router-link to="/contracts/new" class="btn btn-primary">{{ $t('contracts.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Reject Modal -->
    <div v-if="showRejectModal" class="modal-overlay" @click.self="showRejectModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('contracts.rejectReason') }}</h3>
          <button class="modal-close" @click="showRejectModal = false">✕</button>
        </div>
        <div class="modal-body">
          <textarea v-model="rejectReason" class="form-control" rows="3" :placeholder="$t('contracts.rejectReasonPlaceholder')"></textarea>
          <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
            <button class="btn btn-secondary" @click="showRejectModal = false">{{ $t('common.cancel') }}</button>
            <button class="btn btn-danger" @click="doReject">{{ $t('contracts.reject') }}</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 420px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px 20px; }
.badge-pending-approval { background: #fef3c7; color: #92400e; }
.badge-approved { background: #d1fae5; color: #065f46; }
.badge-active { background: #dbeafe; color: #1d4ed8; }
.badge-expired { background: #f1f5f9; color: #64748b; }
.badge-terminated { background: #fee2e2; color: #991b1b; }
.badge-rejected { background: #fecaca; color: #b91c1c; }
.badge-draft { background: #e2e8f0; color: #475569; }
</style>
