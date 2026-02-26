<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()
const tickets = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')
const filterStatus = ref('')
const filterPriority = ref('')
const search = ref('')
const stats = ref(null)

const statuses = ['OPEN', 'IN_PROGRESS', 'PENDING', 'RESOLVED', 'CLOSED']
const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']
const statusColors = { OPEN: '#3b82f6', IN_PROGRESS: '#8b5cf6', PENDING: '#f59e0b', RESOLVED: '#10b981', CLOSED: '#6b7280' }
const priorityColors = { LOW: '#6b7280', MEDIUM: '#3b82f6', HIGH: '#f59e0b', URGENT: '#ef4444' }

// Resolve modal
const showResolveModal = ref(false)
const resolveId = ref(null)
const resolution = ref('')

// Assign modal
const showAssignModal = ref(false)
const assignId = ref(null)
const assigneeId = ref(null)
const users = ref([])

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterPriority.value) params.priority = filterPriority.value
    const res = await api.getTickets(params)
    tickets.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadStats() {
  try { stats.value = (await api.getTicketStats()).data } catch (e) { console.error(e) }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }
function onSearch() { currentPage.value = 0; load() }

async function openAssign(ticket) {
  assignId.value = ticket.id
  assigneeId.value = ticket.assignee?.id || null
  try { users.value = (await api.getUsers()).data } catch (e) { users.value = [] }
  showAssignModal.value = true
}

async function doAssign() {
  try { await api.assignTicket(assignId.value, assigneeId.value); showAssignModal.value = false; await load() } catch (e) { console.error(e) }
}

function openResolve(ticket) { resolveId.value = ticket.id; resolution.value = ''; showResolveModal.value = true }

async function doResolve() {
  try { await api.resolveTicket(resolveId.value, resolution.value); showResolveModal.value = false; await load(); await loadStats() } catch (e) { console.error(e) }
}

async function closeTicket(id) { try { await api.closeTicket(id); await load(); await loadStats() } catch (e) { console.error(e) } }

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteTicket(id); await load(); await loadStats() } catch (e) { console.error(e) }
}

function isOverdue(ticket) {
  if (!ticket.dueDate || ticket.status === 'RESOLVED' || ticket.status === 'CLOSED') return false
  return new Date(ticket.dueDate) < new Date()
}

onMounted(() => { load(); loadStats() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('ticket.title') }}</h2>
      <router-link to="/tickets/new" class="btn btn-primary">{{ $t('ticket.newTicket') }}</router-link>
    </div>

    <div v-if="stats" class="stats-grid">
      <div class="stat-card"><div class="stat-value">{{ stats.total }}</div><div class="stat-label">{{ $t('ticket.total') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ stats.open }}</div><div class="stat-label">{{ $t('ticket.statuses.OPEN') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#8b5cf6">{{ stats.inProgress }}</div><div class="stat-label">{{ $t('ticket.statuses.IN_PROGRESS') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ stats.resolved }}</div><div class="stat-label">{{ $t('ticket.statuses.RESOLVED') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#6b7280">{{ stats.closed }}</div><div class="stat-label">{{ $t('ticket.statuses.CLOSED') }}</div></div>
    </div>

    <div class="filter-bar">
      <input v-model="search" class="form-control search-input" :placeholder="$t('common.search')" @keyup.enter="onSearch" />
      <select v-model="filterStatus" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in statuses" :key="s" :value="s">{{ $t('ticket.statuses.' + s) }}</option>
      </select>
      <select v-model="filterPriority" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('ticket.allPriorities') }}</option>
        <option v-for="p in priorities" :key="p" :value="p">{{ $t('ticket.priorities.' + p) }}</option>
      </select>
      <button class="btn btn-secondary" @click="onSearch">{{ $t('common.search') }}</button>
    </div>

    <div class="card">
      <table class="data-table" v-if="tickets.length">
        <thead>
          <tr>
            <th>#</th>
            <SortableHeader :label="$t('ticket.ticketTitle')" field="title" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('ticket.type') }}</th>
            <th>{{ $t('ticket.priorityLabel') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('ticket.assignee') }}</th>
            <th>{{ $t('ticket.dueDate') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tk in tickets" :key="tk.id" :class="{ 'row-overdue': isOverdue(tk) }">
            <td>{{ tk.id }}</td>
            <td><strong>{{ tk.title }}</strong></td>
            <td>{{ $t('ticket.types.' + tk.type) }}</td>
            <td><span class="priority-badge" :style="{ color: priorityColors[tk.priority] }">{{ $t('ticket.priorities.' + tk.priority) }}</span></td>
            <td><span class="status-badge" :style="{ background: (statusColors[tk.status] || '#6b7280') + '22', color: statusColors[tk.status] }">{{ $t('ticket.statuses.' + tk.status) }}</span></td>
            <td>{{ tk.customer?.name || '-' }}</td>
            <td>{{ tk.assignee?.displayName || '-' }}</td>
            <td :class="{ 'overdue-text': isOverdue(tk) }">{{ tk.dueDate ? new Date(tk.dueDate).toLocaleDateString() : '-' }}</td>
            <td class="actions">
              <router-link :to="`/tickets/${tk.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager()" class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="openAssign(tk)">{{ $t('ticket.assign') }}</button>
              <button v-if="tk.status !== 'RESOLVED' && tk.status !== 'CLOSED'" class="btn btn-sm" style="background:#10b981;color:#fff" @click="openResolve(tk)">{{ $t('ticket.resolve') }}</button>
              <button v-if="tk.status === 'RESOLVED'" class="btn btn-sm" style="background:#6b7280;color:#fff" @click="closeTicket(tk.id)">{{ $t('ticket.close') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(tk.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('ticket.noTickets') }}</p></div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Assign Modal -->
    <div v-if="showAssignModal" class="modal-overlay" @click.self="showAssignModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ $t('ticket.assign') }}</h3><button class="modal-close" @click="showAssignModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="doAssign">
            <div class="form-group">
              <label>{{ $t('ticket.assignee') }}</label>
              <select v-model="assigneeId" class="form-control">
                <option :value="null">{{ $t('common.none') }}</option>
                <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
              </select>
            </div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ $t('ticket.assign') }}</button></div>
          </form>
        </div>
      </div>
    </div>

    <!-- Resolve Modal -->
    <div v-if="showResolveModal" class="modal-overlay" @click.self="showResolveModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ $t('ticket.resolve') }}</h3><button class="modal-close" @click="showResolveModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="doResolve">
            <div class="form-group">
              <label>{{ $t('ticket.resolution') }}</label>
              <textarea v-model="resolution" class="form-control" rows="4"></textarea>
            </div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ $t('ticket.resolve') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(130px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.3rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.search-input { max-width: 240px; }
.filter-input { max-width: 180px; }
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.priority-badge { font-weight: 700; font-size: 0.82rem; }
.row-overdue { background: rgba(239, 68, 68, 0.05); }
.overdue-text { color: #ef4444 !important; font-weight: 600; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 440px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; }
</style>
