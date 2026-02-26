<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const logs = ref([])
const loading = ref(true)

const filters = ref({
  username: '',
  entityType: '',
  action: '',
})

const entityTypes = ['customer', 'contact', 'deal', 'activity', 'product', 'quote', 'email', 'user', 'workflow']
const actionTypes = ['CREATE', 'UPDATE', 'DELETE', 'LOGIN', 'LOGOUT', 'IMPORT', 'EXPORT', 'SEND_EMAIL', 'STAGE_CHANGE']

async function load() {
  loading.value = true
  try {
    const params = {}
    if (filters.value.username) params.username = filters.value.username
    if (filters.value.entityType) params.entityType = filters.value.entityType
    if (filters.value.action) params.action = filters.value.action
    const res = await api.getAuditLogs(params)
    logs.value = res.data
  } catch (e) {
    console.error('Failed to load audit logs', e)
  } finally {
    loading.value = false
  }
}

function clearFilters() {
  filters.value = { username: '', entityType: '', action: '' }
  load()
}

function actionClass(action) {
  if (action === 'CREATE') return 'badge-create'
  if (action === 'UPDATE' || action === 'STAGE_CHANGE') return 'badge-update'
  if (action === 'DELETE') return 'badge-delete'
  if (action === 'LOGIN') return 'badge-login'
  if (action === 'EXPORT') return 'badge-export'
  if (action === 'IMPORT') return 'badge-import'
  if (action === 'SEND_EMAIL') return 'badge-email'
  return ''
}

function formatDate(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleString()
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('audit.title') }}</h2>
    </div>

    <div class="filter-bar">
      <input v-model="filters.username" :placeholder="$t('audit.filterUser')" class="form-control filter-input" @keyup.enter="load" />
      <select v-model="filters.entityType" class="form-control filter-input" @change="load">
        <option value="">{{ $t('audit.allEntities') }}</option>
        <option v-for="e in entityTypes" :key="e" :value="e">{{ e }}</option>
      </select>
      <select v-model="filters.action" class="form-control filter-input" @change="load">
        <option value="">{{ $t('audit.allActions') }}</option>
        <option v-for="a in actionTypes" :key="a" :value="a">{{ $t('audit.actions.' + a, a) }}</option>
      </select>
      <button class="btn btn-secondary btn-sm" @click="load">{{ $t('common.search') }}</button>
      <button class="btn btn-sm" @click="clearFilters">{{ $t('audit.clearFilters') }}</button>
    </div>

    <div v-if="loading" class="loading">Loading...</div>

    <table v-else-if="logs.length" class="data-table">
      <thead>
        <tr>
          <th>{{ $t('audit.time') }}</th>
          <th>{{ $t('audit.user') }}</th>
          <th>{{ $t('audit.action') }}</th>
          <th>{{ $t('audit.entityType') }}</th>
          <th>{{ $t('audit.entityName') }}</th>
          <th>{{ $t('audit.details') }}</th>
          <th>{{ $t('audit.ip') }}</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="log in logs" :key="log.id">
          <td class="nowrap">{{ formatDate(log.createdAt) }}</td>
          <td><strong>{{ log.username }}</strong></td>
          <td><span class="badge" :class="actionClass(log.action)">{{ $t('audit.actions.' + log.action, log.action) }}</span></td>
          <td>{{ log.entityType || '-' }}</td>
          <td>{{ log.entityName || (log.entityId ? '#' + log.entityId : '-') }}</td>
          <td class="details-cell">{{ log.details || '-' }}</td>
          <td class="nowrap">{{ log.ipAddress || '-' }}</td>
        </tr>
      </tbody>
    </table>

    <div v-else class="empty-state">
      <p>{{ $t('audit.noLogs') }}</p>
    </div>
  </div>
</template>

<style scoped>
.filter-bar {
  display: flex;
  gap: 8px;
  margin-bottom: 20px;
  flex-wrap: wrap;
  align-items: center;
}
.filter-input {
  max-width: 180px;
}
.nowrap { white-space: nowrap; }
.details-cell {
  max-width: 250px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.badge-create { background: #d1fae5; color: #065f46; }
.badge-update { background: #dbeafe; color: #1e40af; }
.badge-delete { background: #fee2e2; color: #991b1b; }
.badge-login { background: #e0e7ff; color: #3730a3; }
.badge-export { background: #fef3c7; color: #92400e; }
.badge-import { background: #f3e8ff; color: #6b21a8; }
.badge-email { background: #cffafe; color: #155e75; }
.loading {
  text-align: center;
  color: #94a3b8;
  padding: 48px;
}
</style>
