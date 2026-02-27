<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const logs = ref([])
const loading = ref(true)
const filterUser = ref('')
const filterAction = ref('')
const filterEntity = ref('')
const filterStart = ref('')
const filterEnd = ref('')

const actions = ['CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT', 'IMPORT', 'EXPORT', 'SEND_EMAIL', 'STAGE_CHANGE']
const actionColors = {
  CREATE: '#10b981', UPDATE: '#3b82f6', DELETE: '#ef4444',
  LOGIN: '#8b5cf6', LOGOUT: '#94a3b8', IMPORT: '#06b6d4',
  EXPORT: '#f59e0b', SEND_EMAIL: '#ec4899', STAGE_CHANGE: '#f97316'
}

const filteredLogs = computed(() => {
  let result = logs.value
  if (filterUser.value) result = result.filter(l => l.username?.toLowerCase().includes(filterUser.value.toLowerCase()))
  if (filterAction.value) result = result.filter(l => l.action === filterAction.value)
  if (filterEntity.value) result = result.filter(l => l.entityType?.toLowerCase().includes(filterEntity.value.toLowerCase()))
  return result
})

const logStats = computed(() => {
  const stats = {}
  logs.value.forEach(l => { stats[l.action] = (stats[l.action] || 0) + 1 })
  return stats
})

async function load() {
  loading.value = true
  try {
    const params = {}
    if (filterStart.value && filterEnd.value) {
      params.start = filterStart.value + 'T00:00:00'
      params.end = filterEnd.value + 'T23:59:59'
    }
    logs.value = (await api.getAuditLogs(params)).data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function formatDate(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleString()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('opLog.title') }}</h2></div>

    <!-- Stats -->
    <div class="stats-grid">
      <div class="stat-card"><div class="stat-value">{{ logs.length }}</div><div class="stat-label">{{ $t('opLog.totalLogs') }}</div></div>
      <div v-for="(count, action) in logStats" :key="action" class="stat-card">
        <div class="stat-value" :style="{ color: actionColors[action] || '#64748b' }">{{ count }}</div>
        <div class="stat-label">{{ $t('opLog.actions.' + action) }}</div>
      </div>
    </div>

    <!-- Filters -->
    <div class="filter-row">
      <input v-model="filterUser" class="form-control filter-input" :placeholder="$t('opLog.filterUser')" />
      <select v-model="filterAction" class="form-control filter-input">
        <option value="">{{ $t('opLog.allActions') }}</option>
        <option v-for="a in actions" :key="a" :value="a">{{ $t('opLog.actions.' + a) }}</option>
      </select>
      <input v-model="filterEntity" class="form-control filter-input" :placeholder="$t('opLog.filterEntity')" />
      <input v-model="filterStart" type="date" class="form-control filter-input" />
      <input v-model="filterEnd" type="date" class="form-control filter-input" />
      <button class="btn btn-secondary btn-sm" @click="load">{{ $t('common.search') }}</button>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <table class="data-table" v-if="filteredLogs.length">
      <thead><tr>
        <th>{{ $t('opLog.time') }}</th>
        <th>{{ $t('opLog.user') }}</th>
        <th>{{ $t('opLog.action') }}</th>
        <th>{{ $t('opLog.entityType') }}</th>
        <th>{{ $t('opLog.entityName') }}</th>
        <th>{{ $t('opLog.details') }}</th>
        <th>{{ $t('opLog.ip') }}</th>
      </tr></thead>
      <tbody>
        <tr v-for="l in filteredLogs" :key="l.id">
          <td class="nowrap">{{ formatDate(l.createdAt) }}</td>
          <td><strong>{{ l.username }}</strong></td>
          <td><span class="action-badge" :style="{ background: (actionColors[l.action] || '#64748b') + '22', color: actionColors[l.action] || '#64748b' }">{{ $t('opLog.actions.' + l.action) }}</span></td>
          <td>{{ l.entityType || '-' }}</td>
          <td>{{ l.entityName || '-' }}</td>
          <td class="details-cell" :title="l.details">{{ l.details || '-' }}</td>
          <td class="mono">{{ l.ipAddress || '-' }}</td>
        </tr>
      </tbody>
    </table>
    <div v-else-if="!loading" class="card empty-state"><p>{{ $t('opLog.noLogs') }}</p></div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(120px, 1fr)); gap: 8px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 10px 14px; }
.stat-value { font-size: 1.2rem; font-weight: 700; }
.stat-label { font-size: 0.72rem; color: #94a3b8; margin-top: 2px; }
.filter-row { display: flex; gap: 8px; margin-bottom: 14px; flex-wrap: wrap; }
.filter-input { max-width: 160px; }
.action-badge { display: inline-block; padding: 2px 8px; border-radius: 8px; font-size: 0.72rem; font-weight: 600; white-space: nowrap; }
.details-cell { max-width: 200px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; font-size: 0.78rem; color: #94a3b8; }
.mono { font-family: monospace; font-size: 0.78rem; color: #64748b; }
.nowrap { white-space: nowrap; font-size: 0.82rem; }
</style>
