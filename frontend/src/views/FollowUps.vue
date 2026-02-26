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

const activeTab = ref('records')
const loading = ref(true)

// Records
const records = ref([])
const recordPage = ref(0)
const recordTotalPages = ref(0)
const recordTotalElements = ref(0)
const recordPageSize = ref(20)
const recordSortField = ref('followUpTime')
const recordSortDir = ref('desc')

// Plans
const plans = ref([])
const planPage = ref(0)
const planTotalPages = ref(0)
const planTotalElements = ref(0)
const planPageSize = ref(20)
const planFilterStatus = ref('')

const followUpTypeIcons = {
  CALL: '📞', EMAIL: '✉️', VISIT: '🚗', MEETING: '🤝', WECHAT: '💬', OTHER: '📋'
}
const planStatusColors = {
  PENDING: '#f59e0b', IN_PROGRESS: '#3b82f6', COMPLETED: '#10b981', CANCELLED: '#6b7280', OVERDUE: '#ef4444'
}
const planStatuses = ['PENDING', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED', 'OVERDUE']

async function loadRecords() {
  loading.value = true
  try {
    const params = {
      page: recordPage.value, size: recordPageSize.value,
      sort: recordSortField.value + ',' + recordSortDir.value
    }
    const res = await api.getFollowUpRecords(params)
    records.value = res.data.content
    recordTotalPages.value = res.data.totalPages
    recordTotalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadPlans() {
  loading.value = true
  try {
    const params = { page: planPage.value, size: planPageSize.value, sort: 'plannedTime,asc' }
    if (planFilterStatus.value) params.status = planFilterStatus.value
    const res = await api.getFollowUpPlans(params)
    plans.value = res.data.content
    planTotalPages.value = res.data.totalPages
    planTotalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onRecordPageChange(p) { recordPage.value = p; loadRecords() }
function onRecordPageSizeChange(s) { recordPageSize.value = s; recordPage.value = 0; loadRecords() }
function onRecordSort(field, dir) { recordSortField.value = field; recordSortDir.value = dir; recordPage.value = 0; loadRecords() }

function onPlanPageChange(p) { planPage.value = p; loadPlans() }
function onPlanPageSizeChange(s) { planPageSize.value = s; planPage.value = 0; loadPlans() }

async function completePlan(id) {
  try { await api.completeFollowUpPlan(id, {}); await loadPlans() } catch (e) { console.error(e) }
}
async function cancelPlan(id) {
  try { await api.cancelFollowUpPlan(id); await loadPlans() } catch (e) { console.error(e) }
}
async function deleteRecord(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteFollowUpRecord(id); await loadRecords() } catch (e) { console.error(e) }
}
async function deletePlan(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteFollowUpPlan(id); await loadPlans() } catch (e) { console.error(e) }
}

function goToCustomer(customerId) {
  if (customerId) router.push(`/customers/${customerId}/detail`)
}

function formatDateTime(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleString()
}

function switchTab(tab) {
  activeTab.value = tab
  if (tab === 'records') loadRecords()
  else loadPlans()
}

onMounted(() => { loadRecords(); loadPlans() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('followUp.records') }}</h2>
    </div>

    <div class="tab-bar">
      <button class="tab-btn" :class="{ active: activeTab === 'records' }" @click="switchTab('records')">
        {{ $t('customerDetail.tabs.followUps') }}
      </button>
      <button class="tab-btn" :class="{ active: activeTab === 'plans' }" @click="switchTab('plans')">
        {{ $t('customerDetail.tabs.plans') }}
      </button>
    </div>

    <!-- Records Tab -->
    <div v-if="activeTab === 'records'" class="card">
      <table class="data-table" v-if="records.length">
        <thead>
          <tr>
            <th>{{ $t('followUp.type') }}</th>
            <SortableHeader :label="$t('followUp.subject')" field="subject" :currentSort="recordSortField" :currentDirection="recordSortDir" @sort="onRecordSort" />
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('followUp.time')" field="followUpTime" :currentSort="recordSortField" :currentDirection="recordSortDir" @sort="onRecordSort" />
            <th>{{ $t('followUp.duration') }}</th>
            <th>{{ $t('followUp.contact') }}</th>
            <th>{{ $t('followUp.result') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in records" :key="r.id">
            <td><span class="type-icon">{{ followUpTypeIcons[r.type] || '📋' }}</span> {{ $t('followUp.types.' + r.type) }}</td>
            <td><strong>{{ r.subject }}</strong></td>
            <td>
              <a v-if="r.customer" class="link" @click="goToCustomer(r.customer.id)">{{ r.customer.name }}</a>
              <span v-else>-</span>
            </td>
            <td>{{ formatDateTime(r.followUpTime) }}</td>
            <td>{{ r.duration ? r.duration + ' min' : '-' }}</td>
            <td>{{ r.contact?.name || '-' }}</td>
            <td>{{ r.result || '-' }}</td>
            <td class="actions">
              <a v-if="r.customer" class="btn btn-secondary btn-sm" @click="goToCustomer(r.customer.id)">{{ $t('common.edit') }}</a>
              <button v-if="auth.isManager()" class="btn btn-danger btn-sm" @click="deleteRecord(r.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('followUp.noRecords') }}</p></div>
      <Pagination :page="recordPage" :totalPages="recordTotalPages" :totalElements="recordTotalElements" :pageSize="recordPageSize" @update:page="onRecordPageChange" @update:pageSize="onRecordPageSizeChange" />
    </div>

    <!-- Plans Tab -->
    <div v-if="activeTab === 'plans'" class="card">
      <div class="filter-bar">
        <select v-model="planFilterStatus" class="form-control filter-input" @change="planPage = 0; loadPlans()">
          <option value="">{{ $t('globalSearch.allStatuses') }}</option>
          <option v-for="s in planStatuses" :key="s" :value="s">{{ $t('followUp.planStatus.' + s) }}</option>
        </select>
      </div>

      <table class="data-table" v-if="plans.length">
        <thead>
          <tr>
            <th>{{ $t('followUp.type') }}</th>
            <th>{{ $t('followUp.subject') }}</th>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('followUp.plannedTime') }}</th>
            <th>{{ $t('followUp.reminderTime') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in plans" :key="p.id">
            <td><span class="type-icon">{{ followUpTypeIcons[p.type] || '📋' }}</span> {{ $t('followUp.types.' + p.type) }}</td>
            <td><strong>{{ p.subject }}</strong></td>
            <td>
              <a v-if="p.customer" class="link" @click="goToCustomer(p.customer.id)">{{ p.customer.name }}</a>
              <span v-else>-</span>
            </td>
            <td>{{ formatDateTime(p.plannedTime) }}</td>
            <td>{{ formatDateTime(p.reminderTime) }}</td>
            <td>
              <span class="plan-status-badge" :style="{ background: (planStatusColors[p.status] || '#6b7280') + '22', color: planStatusColors[p.status] || '#6b7280' }">
                {{ $t('followUp.planStatus.' + p.status) }}
              </span>
            </td>
            <td class="actions">
              <button v-if="p.status === 'PENDING' || p.status === 'OVERDUE'" class="btn btn-primary btn-sm" @click="completePlan(p.id)">{{ $t('followUp.complete') }}</button>
              <button v-if="p.status === 'PENDING'" class="btn btn-sm" style="background:#6b7280;color:#fff" @click="cancelPlan(p.id)">{{ $t('common.cancel') }}</button>
              <button v-if="auth.isManager()" class="btn btn-danger btn-sm" @click="deletePlan(p.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('followUp.noPlans') }}</p></div>
      <Pagination :page="planPage" :totalPages="planTotalPages" :totalElements="planTotalElements" :pageSize="planPageSize" @update:page="onPlanPageChange" @update:pageSize="onPlanPageSizeChange" />
    </div>
  </div>
</template>

<style scoped>
.tab-bar {
  display: flex; gap: 0; border-bottom: 2px solid #334155;
  margin-bottom: 16px; overflow-x: auto;
}
.tab-btn {
  padding: 10px 20px; border: none; background: transparent;
  color: #94a3b8; font-size: 0.9rem; font-weight: 500; cursor: pointer;
  border-bottom: 2px solid transparent; margin-bottom: -2px;
  white-space: nowrap; font-family: inherit;
}
.tab-btn:hover { color: #e2e8f0; }
.tab-btn.active { color: #38bdf8; border-bottom-color: #38bdf8; }

.filter-bar { margin-bottom: 16px; display: flex; gap: 8px; }
.filter-input { max-width: 200px; }

.type-icon { font-size: 1rem; }

.plan-status-badge {
  display: inline-block; padding: 2px 10px; border-radius: 12px;
  font-size: 0.75rem; font-weight: 600;
}

.link { color: #38bdf8; cursor: pointer; text-decoration: none; }
.link:hover { text-decoration: underline; }
</style>
