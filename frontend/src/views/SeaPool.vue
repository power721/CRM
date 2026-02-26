<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()

const customers = ref([])
const search = ref('')
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('poolReleasedAt')
const sortDir = ref('desc')
const users = ref([])
const showAssignModal = ref(false)
const assignCustomerId = ref(null)
const assignUserId = ref(null)

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    const res = await api.getCustomerPool(params)
    customers.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('Failed to load pool', e)
  } finally {
    loading.value = false
  }
}

async function loadUsers() {
  try {
    const res = await api.getUsers()
    users.value = res.data
  } catch (e) { console.error(e) }
}

async function claim(id) {
  try {
    await api.claimCustomer(id, auth.user?.id)
    await load()
  } catch (e) {
    console.error('Failed to claim', e)
    alert(e.response?.data?.message || t('common.error'))
  }
}

function openAssign(id) {
  assignCustomerId.value = id
  assignUserId.value = null
  showAssignModal.value = true
}

async function doAssign() {
  if (!assignUserId.value) return
  try {
    await api.assignCustomer(assignCustomerId.value, assignUserId.value)
    showAssignModal.value = false
    await load()
  } catch (e) {
    console.error('Failed to assign', e)
  }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

onMounted(() => { load(); loadUsers() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('pool.title') }}</h2>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="currentPage = 0; load()" :placeholder="$t('customers.searchPlaceholder')" />
        <button class="btn btn-secondary" @click="load">{{ $t('common.search') }}</button>
      </div>

      <table class="data-table" v-if="customers.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('common.name')" field="name" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.email')" field="email" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.phone') }}</th>
            <SortableHeader :label="$t('customers.company')" field="company" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('customers.source')" field="source" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('pool.releasedAt')" field="poolReleasedAt" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in customers" :key="c.id">
            <td><strong>{{ c.name }}</strong></td>
            <td>{{ c.email }}</td>
            <td>{{ c.phone }}</td>
            <td>{{ c.company }}</td>
            <td>{{ c.source ? $t('customers.sources.' + c.source) : '-' }}</td>
            <td>{{ c.poolReleasedAt ? new Date(c.poolReleasedAt).toLocaleDateString() : '-' }}</td>
            <td class="actions">
              <button class="btn btn-primary btn-sm" @click="claim(c.id)">{{ $t('pool.claim') }}</button>
              <button v-if="auth.isManager()" class="btn btn-secondary btn-sm" @click="openAssign(c.id)">{{ $t('pool.assign') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('pool.empty') }}</p>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Assign Modal -->
    <div v-if="showAssignModal" class="modal-overlay" @click.self="showAssignModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('pool.assignTo') }}</h3>
          <button class="modal-close" @click="showAssignModal = false">✕</button>
        </div>
        <div class="modal-body">
          <select v-model="assignUserId" class="form-control">
            <option :value="null" disabled>{{ $t('pool.selectUser') }}</option>
            <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
          </select>
          <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
            <button class="btn btn-secondary" @click="showAssignModal = false">{{ $t('common.cancel') }}</button>
            <button class="btn btn-primary" :disabled="!assignUserId" @click="doAssign">{{ $t('pool.assign') }}</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.6);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: var(--card-bg, #1e293b); border-radius: 12px;
  width: 400px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4);
}
.modal-header {
  display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px;
}
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px 20px; }
</style>
