<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t } = useI18n()
const router = useRouter()

const leads = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')
const filterStatus = ref('')
const filterSource = ref('')
const search = ref('')

const statuses = ['NEW', 'CONTACTED', 'QUALIFIED', 'UNQUALIFIED', 'CONVERTED']
const sources = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'IMPORT', 'SOCIAL_MEDIA', 'EXHIBITION', 'COLD_CALL', 'API', 'FORM', 'OTHER']

const statusColors = {
  NEW: '#3b82f6', CONTACTED: '#8b5cf6', QUALIFIED: '#10b981', UNQUALIFIED: '#6b7280', CONVERTED: '#f59e0b'
}

// Convert modal
const showConvertModal = ref(false)
const convertLeadId = ref(null)
const convertForm = ref({ dealTitle: '', amount: null })

// Dedup modal
const showDedupModal = ref(false)
const dedupMatches = ref([])
const dedupLeadName = ref('')

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterSource.value) params.source = filterSource.value
    const res = await api.getLeads(params)
    leads.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }
function onSearch() { currentPage.value = 0; load() }

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteLead(id); await load() } catch (e) { console.error(e) }
}

async function checkDuplicate(lead) {
  try {
    const res = await api.checkLeadDuplicate(lead.id)
    dedupLeadName.value = lead.name
    dedupMatches.value = res.data.matches || []
    showDedupModal.value = true
  } catch (e) { console.error(e) }
}

function openConvert(lead) {
  convertLeadId.value = lead.id
  convertForm.value = { dealTitle: 'Deal - ' + lead.name, amount: null }
  showConvertModal.value = true
}

async function doConvert() {
  try {
    await api.convertLead(convertLeadId.value, convertForm.value)
    showConvertModal.value = false
    await load()
  } catch (e) {
    console.error(e)
    alert(t('common.saveFailed'))
  }
}

async function updateScore(lead, delta) {
  const newScore = Math.max(0, Math.min(100, (lead.score || 0) + delta))
  try {
    await api.updateLeadScore(lead.id, newScore)
    lead.score = newScore
  } catch (e) { console.error(e) }
}

function scoreColor(score) {
  if (score >= 80) return '#10b981'
  if (score >= 50) return '#f59e0b'
  if (score >= 20) return '#3b82f6'
  return '#6b7280'
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('leads.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/leads/new" class="btn btn-primary">{{ $t('leads.newLead') }}</router-link>
    </div>

    <div class="filter-bar">
      <input v-model="search" class="form-control search-input" :placeholder="$t('common.search')" @keyup.enter="onSearch" />
      <select v-model="filterStatus" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in statuses" :key="s" :value="s">{{ $t('leads.statuses.' + s) }}</option>
      </select>
      <select v-model="filterSource" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('leads.allSources') }}</option>
        <option v-for="s in sources" :key="s" :value="s">{{ $t('leads.sources.' + s) }}</option>
      </select>
      <button class="btn btn-secondary" @click="onSearch">{{ $t('common.search') }}</button>
    </div>

    <div class="card">
      <table class="data-table" v-if="leads.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('common.name')" field="name" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.email') }}</th>
            <th>{{ $t('common.phone') }}</th>
            <th>{{ $t('leads.company') }}</th>
            <SortableHeader :label="$t('leads.score')" field="score" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('leads.source') }}</th>
            <th>{{ $t('customers.owner') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="l in leads" :key="l.id" :class="{ 'row-duplicate': l.duplicate }">
            <td>
              <strong>{{ l.name }}</strong>
              <span v-if="l.duplicate" class="dup-badge" :title="l.duplicateOf">⚠️</span>
            </td>
            <td>{{ l.email || '-' }}</td>
            <td>{{ l.phone || '-' }}</td>
            <td>{{ l.company || '-' }}</td>
            <td>
              <div class="score-cell">
                <button v-if="auth.isManager()" class="score-btn" @click="updateScore(l, -10)">−</button>
                <span class="score-value" :style="{ color: scoreColor(l.score) }">{{ l.score }}</span>
                <button v-if="auth.isManager()" class="score-btn" @click="updateScore(l, 10)">+</button>
              </div>
            </td>
            <td>
              <span class="status-badge" :style="{ background: (statusColors[l.status] || '#6b7280') + '22', color: statusColors[l.status] || '#6b7280' }">
                {{ $t('leads.statuses.' + l.status) }}
              </span>
            </td>
            <td>{{ l.source ? $t('leads.sources.' + l.source) : '-' }}</td>
            <td>{{ l.owner?.displayName || '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/leads/${l.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager() && l.status !== 'CONVERTED'" class="btn btn-primary btn-sm" @click="openConvert(l)">{{ $t('leads.convert') }}</button>
              <button class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="checkDuplicate(l)">{{ $t('leads.checkDuplicate') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(l.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('leads.noLeads') }}</p>
        <router-link to="/leads/new" class="btn btn-primary">{{ $t('leads.addFirst') }}</router-link>
      </div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Convert Modal -->
    <div v-if="showConvertModal" class="modal-overlay" @click.self="showConvertModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('leads.convertTitle') }}</h3>
          <button class="modal-close" @click="showConvertModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="doConvert">
            <div class="form-group">
              <label>{{ $t('deals.dealTitle') }}</label>
              <input v-model="convertForm.dealTitle" class="form-control" required />
            </div>
            <div class="form-group">
              <label>{{ $t('deals.amount') }}</label>
              <input v-model.number="convertForm.amount" type="number" step="0.01" class="form-control" />
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ $t('leads.convert') }}</button>
              <button type="button" class="btn btn-secondary" @click="showConvertModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Dedup Modal -->
    <div v-if="showDedupModal" class="modal-overlay" @click.self="showDedupModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('leads.dedupResults') }}: {{ dedupLeadName }}</h3>
          <button class="modal-close" @click="showDedupModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div v-if="dedupMatches.length" class="dedup-list">
            <div v-for="(match, i) in dedupMatches" :key="i" class="dedup-item">⚠️ {{ match }}</div>
          </div>
          <p v-else class="empty-hint">{{ $t('leads.noDuplicates') }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.search-input { max-width: 240px; }
.filter-input { max-width: 180px; }

.row-duplicate { background: rgba(245, 158, 11, 0.05); }
.dup-badge { margin-left: 6px; font-size: 0.8rem; cursor: help; }

.score-cell { display: flex; align-items: center; gap: 4px; }
.score-btn {
  width: 22px; height: 22px; border-radius: 50%; border: 1px solid #475569;
  background: transparent; color: #94a3b8; font-size: 0.85rem; cursor: pointer;
  display: flex; align-items: center; justify-content: center; line-height: 1;
  font-family: inherit;
}
.score-btn:hover { border-color: #3b82f6; color: #3b82f6; }
.score-value { font-weight: 700; font-size: 0.95rem; min-width: 28px; text-align: center; }

.status-badge {
  display: inline-block; padding: 2px 10px; border-radius: 12px;
  font-size: 0.75rem; font-weight: 600;
}

.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.6);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: var(--card-bg, #1e293b); border-radius: 12px;
  width: 440px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4);
}
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px 20px; }

.dedup-list { display: flex; flex-direction: column; gap: 8px; }
.dedup-item { padding: 8px 12px; background: rgba(245, 158, 11, 0.1); border-radius: 8px; font-size: 0.88rem; color: #f59e0b; }
.empty-hint { color: #10b981; text-align: center; padding: 16px 0; }
</style>
