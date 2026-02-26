<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()
const payments = ref([])
const filterStatus = ref('')
const filterContractId = ref(null)
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')
const summary = ref({ totalPaid: 0, totalReceivable: 0 })

const statuses = ['PENDING', 'PAID', 'OVERDUE', 'CANCELLED']
const methods = ['BANK_TRANSFER', 'CREDIT_CARD', 'CHECK', 'CASH', 'OTHER']

const showMarkPaidModal = ref(false)
const markPaidId = ref(null)
const markPaidForm = ref({ paymentDate: '', method: '', reference: '' })

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterContractId.value) params.contractId = filterContractId.value
    const res = await api.getPayments(params)
    payments.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) } finally { loading.value = false }
}

async function loadSummary() {
  try {
    const res = await api.getPaymentSummary({})
    summary.value = res.data
  } catch (e) { console.error(e) }
}

function openMarkPaid(id) {
  markPaidId.value = id
  markPaidForm.value = { paymentDate: new Date().toISOString().substring(0, 10), method: '', reference: '' }
  showMarkPaidModal.value = true
}

async function doMarkPaid() {
  try {
    await api.markPaymentPaid(markPaidId.value, markPaidForm.value)
    showMarkPaidModal.value = false
    await load()
    await loadSummary()
  } catch (e) { console.error(e) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deletePayment(id); await load(); await loadSummary() } catch (e) { console.error(e) }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }
function formatAmount(v) { return v != null ? Number(v).toLocaleString() : '-' }

onMounted(() => { load(); loadSummary() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('payments.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/payments/new" class="btn btn-primary">{{ $t('payments.newPayment') }}</router-link>
    </div>

    <div class="stats-grid" style="margin-bottom:16px">
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ formatAmount(summary.totalPaid) }}</div><div class="stat-label">{{ $t('payments.totalPaid') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ formatAmount(summary.totalReceivable) }}</div><div class="stat-label">{{ $t('payments.totalReceivable') }}</div></div>
    </div>

    <div class="card">
      <div class="search-bar">
        <select v-model="filterStatus" class="form-control" style="max-width:180px" @change="currentPage=0;load()">
          <option value="">{{ $t('payments.allStatuses') }}</option>
          <option v-for="s in statuses" :key="s" :value="s">{{ $t('payments.status.' + s) }}</option>
        </select>
      </div>

      <table class="data-table" v-if="payments.length">
        <thead>
          <tr>
            <th>{{ $t('payments.contract') }}</th>
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('payments.amount')" field="amount" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('payments.dueDate')" field="dueDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('payments.paymentDate')" field="paymentDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.status')" field="status" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('payments.method') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in payments" :key="p.id">
            <td><strong>{{ p.contract?.contractNumber || '-' }}</strong></td>
            <td>{{ p.contract?.customerName || '-' }}</td>
            <td>{{ formatAmount(p.amount) }}</td>
            <td>{{ p.dueDate || '-' }}</td>
            <td>{{ p.paymentDate || '-' }}</td>
            <td><span class="badge" :class="'badge-' + p.status?.toLowerCase()">{{ p.status ? $t('payments.status.' + p.status) : '-' }}</span></td>
            <td>{{ p.method ? $t('payments.methods.' + p.method) : '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/payments/${p.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager() && (p.status === 'PENDING' || p.status === 'OVERDUE')" class="btn btn-sm" style="background:#10b981;color:#fff" @click="openMarkPaid(p.id)">{{ $t('payments.markPaid') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(p.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('payments.noPayments') }}</p>
        <router-link to="/payments/new" class="btn btn-primary">{{ $t('payments.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Mark Paid Modal -->
    <div v-if="showMarkPaidModal" class="modal-overlay" @click.self="showMarkPaidModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('payments.markPaid') }}</h3>
          <button class="modal-close" @click="showMarkPaidModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="form-group">
            <label>{{ $t('payments.paymentDate') }}</label>
            <input v-model="markPaidForm.paymentDate" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('payments.method') }}</label>
            <select v-model="markPaidForm.method" class="form-control">
              <option value="">{{ $t('common.none') }}</option>
              <option v-for="m in methods" :key="m" :value="m">{{ $t('payments.methods.' + m) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('payments.reference') }}</label>
            <input v-model="markPaidForm.reference" class="form-control" />
          </div>
          <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
            <button class="btn btn-secondary" @click="showMarkPaidModal = false">{{ $t('common.cancel') }}</button>
            <button class="btn btn-primary" @click="doMarkPaid">{{ $t('payments.markPaid') }}</button>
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
.badge-pending { background: #fef3c7; color: #92400e; }
.badge-paid { background: #d1fae5; color: #065f46; }
.badge-overdue { background: #fee2e2; color: #991b1b; }
.badge-cancelled { background: #f1f5f9; color: #64748b; }
</style>
