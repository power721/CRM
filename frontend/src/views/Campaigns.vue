<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t, locale } = useI18n()

const campaigns = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')
const filterStatus = ref('')
const filterType = ref('')

const statuses = ['DRAFT', 'SCHEDULED', 'RUNNING', 'PAUSED', 'COMPLETED', 'CANCELLED']
const types = ['EMAIL', 'SMS', 'MIXED']
const statusColors = {
  DRAFT: '#6b7280', SCHEDULED: '#8b5cf6', RUNNING: '#10b981',
  PAUSED: '#f59e0b', COMPLETED: '#3b82f6', CANCELLED: '#ef4444'
}
const typeIcons = { EMAIL: '✉️', SMS: '📱', MIXED: '📢' }

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterType.value) params.type = filterType.value
    const res = await api.getCampaigns(params)
    campaigns.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

async function startCampaign(id) { try { await api.startCampaign(id); await load() } catch(e) { console.error(e) } }
async function pauseCampaign(id) { try { await api.pauseCampaign(id); await load() } catch(e) { console.error(e) } }
async function completeCampaign(id) { try { await api.completeCampaign(id); await load() } catch(e) { console.error(e) } }
async function cancelCampaign(id) { try { await api.cancelCampaign(id); await load() } catch(e) { console.error(e) } }
async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteCampaign(id); await load() } catch(e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('campaign.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/campaigns/new" class="btn btn-primary">{{ $t('campaign.newCampaign') }}</router-link>
    </div>

    <div class="filter-bar">
      <select v-model="filterStatus" class="form-control filter-input" @change="currentPage = 0; load()">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in statuses" :key="s" :value="s">{{ $t('campaign.statuses.' + s) }}</option>
      </select>
      <select v-model="filterType" class="form-control filter-input" @change="currentPage = 0; load()">
        <option value="">{{ $t('campaign.allTypes') }}</option>
        <option v-for="t in types" :key="t" :value="t">{{ $t('campaign.types.' + t) }}</option>
      </select>
    </div>

    <div class="card">
      <table class="data-table" v-if="campaigns.length">
        <thead>
          <tr>
            <th>{{ $t('campaign.type') }}</th>
            <SortableHeader :label="$t('common.name')" field="name" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('campaign.sent') }}</th>
            <th>{{ $t('campaign.opens') }}</th>
            <th>{{ $t('campaign.clicks') }}</th>
            <th>{{ $t('campaign.converts') }}</th>
            <th>{{ $t('campaign.budget') }}</th>
            <th>{{ $t('campaign.dates') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in campaigns" :key="c.id">
            <td><span class="type-icon">{{ typeIcons[c.type] || '📢' }}</span></td>
            <td><strong>{{ c.name }}</strong></td>
            <td>
              <span class="status-badge" :style="{ background: (statusColors[c.status] || '#6b7280') + '22', color: statusColors[c.status] }">
                {{ $t('campaign.statuses.' + c.status) }}
              </span>
            </td>
            <td>{{ c.sentCount }}<span class="sub-count" v-if="c.targetCount"> / {{ c.targetCount }}</span></td>
            <td>{{ c.openCount }}</td>
            <td>{{ c.clickCount }}</td>
            <td>{{ c.convertCount }}</td>
            <td>{{ c.budget ? formatCurrency(c.budget) : '-' }}</td>
            <td class="date-cell">
              <span v-if="c.startDate">{{ c.startDate }}</span>
              <span v-if="c.startDate && c.endDate"> ~ </span>
              <span v-if="c.endDate">{{ c.endDate }}</span>
              <span v-if="!c.startDate && !c.endDate">-</span>
            </td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/campaigns/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isManager() && (c.status === 'DRAFT' || c.status === 'PAUSED')" class="btn btn-primary btn-sm" @click="startCampaign(c.id)">{{ $t('campaign.start') }}</button>
              <button v-if="auth.isManager() && c.status === 'RUNNING'" class="btn btn-sm" style="background:#f59e0b;color:#fff" @click="pauseCampaign(c.id)">{{ $t('campaign.pause') }}</button>
              <button v-if="auth.isManager() && c.status === 'RUNNING'" class="btn btn-sm" style="background:#3b82f6;color:#fff" @click="completeCampaign(c.id)">{{ $t('campaign.complete') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('campaign.noCampaigns') }}</p>
        <router-link to="/campaigns/new" class="btn btn-primary">{{ $t('campaign.addFirst') }}</router-link>
      </div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>
  </div>
</template>

<style scoped>
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.filter-input { max-width: 180px; }
.type-icon { font-size: 1.1rem; }
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.sub-count { color: #64748b; font-size: 0.8rem; }
.date-cell { font-size: 0.82rem; color: #94a3b8; white-space: nowrap; }
</style>
