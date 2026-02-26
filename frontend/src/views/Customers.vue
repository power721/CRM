<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import ImportExportBar from '../components/ImportExportBar.vue'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()
const router = useRouter()
const customers = ref([])
const search = ref('')
const loading = ref(true)
const allTags = ref([])
const filterTagId = ref(null)
const filterStatus = ref('')
const filterIndustry = ref('')
const filterSource = ref('')
const showAdvanced = ref(false)
const tagCustomerId = ref(null)
const showTagPopup = ref(false)
const users = ref([])
const showTransferModal = ref(false)
const transferCustomerId = ref(null)
const transferUserId = ref(null)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    if (filterTagId.value) params.tagId = filterTagId.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterSource.value) params.source = filterSource.value
    const res = await api.getCustomers(params)
    customers.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('Failed to load customers', e)
  } finally {
    loading.value = false
  }
}

async function loadTags() {
  try {
    const res = await api.getTags()
    allTags.value = res.data
  } catch (e) { console.error(e) }
}

async function loadUsers() {
  try {
    const res = await api.getUsers()
    users.value = res.data
  } catch (e) { console.error(e) }
}

function onFilterTag() { currentPage.value = 0; load() }
function clearAllFilters() {
  search.value = ''
  filterTagId.value = null
  filterStatus.value = ''
  filterSource.value = ''
  filterIndustry.value = ''
  currentPage.value = 0
  load()
}
function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

const statuses = ['LEAD', 'PROSPECT', 'OPPORTUNITY', 'CUSTOMER', 'REPEAT', 'INACTIVE']
const sources = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'IMPORT', 'SOCIAL_MEDIA', 'EXHIBITION', 'COLD_CALL', 'OTHER']

async function releaseToPool(id) {
  if (!confirm(t('pool.release') + '?')) return
  try {
    await api.releaseCustomer(id)
    await load()
  } catch (e) { console.error(e) }
}

function openTransfer(id) {
  transferCustomerId.value = id
  transferUserId.value = null
  showTransferModal.value = true
}

async function doTransfer() {
  if (!transferUserId.value) return
  try {
    await api.transferCustomer(transferCustomerId.value, transferUserId.value)
    showTransferModal.value = false
    await load()
  } catch (e) { console.error(e) }
}

function openTagPopup(customerId) {
  tagCustomerId.value = customerId
  showTagPopup.value = true
}

async function assignTag(tagId) {
  try {
    await api.addTagToCustomer(tagId, tagCustomerId.value)
    showTagPopup.value = false
    await load()
  } catch (e) { console.error(e) }
}

async function removeTag(tagId, customerId) {
  try {
    await api.removeTagFromCustomer(tagId, customerId)
    await load()
  } catch (e) { console.error(e) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteCustomer(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

onMounted(() => { load(); loadTags(); loadUsers() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('customers.title') }}</h2>
      <div style="display:flex;gap:8px;align-items:center">
        <ImportExportBar entity="customers" @imported="load" />
        <router-link v-if="auth.isManager()" to="/customers/new" class="btn btn-primary">{{ $t('customers.newCustomer') }}</router-link>
      </div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="currentPage = 0; load()" :placeholder="$t('customers.searchPlaceholder')" />
        <button class="btn btn-secondary" @click="load">{{ $t('common.search') }}</button>
        <button class="btn btn-sm" @click="showAdvanced = !showAdvanced">{{ $t('globalSearch.advancedFilter') }}</button>
        <button v-if="search || filterTagId || filterStatus || filterSource" class="btn btn-sm" @click="clearAllFilters">{{ $t('globalSearch.clearAll') }}</button>
      </div>
      <div v-if="showAdvanced" class="advanced-filters">
        <select v-model="filterStatus" class="form-control filter-input" @change="load">
          <option value="">{{ $t('globalSearch.allStatuses') }}</option>
          <option v-for="s in statuses" :key="s" :value="s">{{ $t('customers.status.' + s) }}</option>
        </select>
        <select v-model="filterSource" class="form-control filter-input" @change="load">
          <option value="">{{ $t('customers.source') }}</option>
          <option v-for="s in sources" :key="s" :value="s">{{ $t('customers.sources.' + s) }}</option>
        </select>
        <select v-model="filterTagId" class="form-control filter-input" @change="onFilterTag">
          <option :value="null">{{ $t('tags.allTags') }}</option>
          <option v-for="tag in allTags" :key="tag.id" :value="tag.id">{{ tag.name }}</option>
        </select>
      </div>

      <table class="data-table" v-if="customers.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('common.name')" field="name" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.email')" field="email" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.phone') }}</th>
            <SortableHeader :label="$t('customers.company')" field="company" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.status')" field="status" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('customers.source')" field="source" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('customers.owner') }}</th>
            <th>{{ $t('tags.tags') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in customers" :key="c.id">
            <td><router-link :to="`/customers/${c.id}/detail`" class="customer-link"><strong>{{ c.name }}</strong></router-link></td>
            <td>{{ c.email }}</td>
            <td>{{ c.phone }}</td>
            <td>{{ c.company }}</td>
            <td><span class="badge" :class="'badge-' + c.status?.toLowerCase()">{{ c.status ? $t('customers.status.' + c.status) : '-' }}</span></td>
            <td>{{ c.source ? $t('customers.sources.' + c.source) : '-' }}</td>
            <td>{{ c.owner?.displayName || '-' }}</td>
            <td class="tags-cell">
              <span v-for="tag in c.tags" :key="tag.id" class="tag-badge" :style="{ background: (tag.color || '#3b82f6') + '22', color: tag.color || '#3b82f6', border: '1px solid ' + (tag.color || '#3b82f6') }">
                {{ tag.name }}
                <button v-if="auth.isManager()" class="tag-remove" :style="{ color: tag.color || '#3b82f6' }" @click="removeTag(tag.id, c.id)" :title="$t('tags.removeTag')">✕</button>
              </span>
              <button v-if="auth.isManager()" class="tag-add-btn" @click="openTagPopup(c.id)" :title="$t('tags.addTag')">+</button>
            </td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/customers/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager() && !c.inPool" class="btn btn-sm" style="background:#f59e0b;color:#fff" @click="releaseToPool(c.id)">{{ $t('pool.release') }}</button>
              <button v-if="auth.isManager()" class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="openTransfer(c.id)">{{ $t('pool.transfer') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('customers.noCustomers') }}</p>
        <router-link to="/customers/new" class="btn btn-primary">{{ $t('customers.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Tag Assign Popup -->
    <div v-if="showTagPopup" class="modal-overlay" @click.self="showTagPopup = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('tags.addTag') }}</h3>
          <button class="modal-close" @click="showTagPopup = false">✕</button>
        </div>
        <div class="modal-body">
          <div v-if="allTags.length" class="tag-list">
            <button v-for="tag in allTags" :key="tag.id" class="tag-option" :style="{ background: (tag.color || '#3b82f6') + '22', color: tag.color || '#3b82f6', border: '1px solid ' + (tag.color || '#3b82f6') }" @click="assignTag(tag.id)">{{ tag.name }}</button>
          </div>
          <p v-else class="empty-hint">{{ $t('tags.noTags') }} <router-link to="/tags">{{ $t('tags.manageTags') }}</router-link></p>
        </div>
      </div>
    </div>

    <!-- Transfer Modal -->
    <div v-if="showTransferModal" class="modal-overlay" @click.self="showTransferModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('pool.transfer') }}</h3>
          <button class="modal-close" @click="showTransferModal = false">✕</button>
        </div>
        <div class="modal-body">
          <select v-model="transferUserId" class="form-control">
            <option :value="null" disabled>{{ $t('pool.selectUser') }}</option>
            <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
          </select>
          <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
            <button class="btn btn-secondary" @click="showTransferModal = false">{{ $t('common.cancel') }}</button>
            <button class="btn btn-primary" :disabled="!transferUserId" @click="doTransfer">{{ $t('pool.transfer') }}</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.advanced-filters {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}
.filter-input { max-width: 180px; }
.tags-cell { display: flex; flex-wrap: wrap; gap: 4px; align-items: center; }
.tag-badge {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 2px 8px;
  border-radius: 12px;
  font-size: 0.75rem;
  font-weight: 500;
  white-space: nowrap;
}
.tag-remove {
  background: none;
  border: none;
  cursor: pointer;
  font-size: 0.7rem;
  padding: 0;
  line-height: 1;
  opacity: 0.6;
}
.tag-remove:hover { opacity: 1; }
.tag-add-btn {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 1px dashed #64748b;
  background: transparent;
  color: #64748b;
  font-size: 0.85rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
}
.tag-add-btn:hover { border-color: #3b82f6; color: #3b82f6; }
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.6);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: var(--card-bg, #1e293b); border-radius: 12px;
  width: 360px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4);
}
.modal-header {
  display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px;
}
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px 20px; }
.tag-list { display: flex; flex-wrap: wrap; gap: 8px; }
.tag-option {
  padding: 6px 14px; border-radius: 16px; cursor: pointer;
  font-size: 0.85rem; font-weight: 500; transition: all 0.15s;
}
.tag-option:hover { transform: scale(1.05); }
.empty-hint { color: #94a3b8; font-size: 0.9rem; }
.customer-link { color: inherit; text-decoration: none; }
.customer-link:hover { color: #38bdf8; }
</style>
