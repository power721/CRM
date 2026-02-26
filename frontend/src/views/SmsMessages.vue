<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'

const { t } = useI18n()

const messages = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const filterStatus = ref('')
const stats = ref(null)

const smsStatuses = ['PENDING', 'SENT', 'DELIVERED', 'FAILED']
const statusColors = { PENDING: '#f59e0b', SENT: '#3b82f6', DELIVERED: '#10b981', FAILED: '#ef4444' }

// Send modal
const showSendModal = ref(false)
const sendForm = ref({ content: '', phoneNumbers: '', campaignId: null })
const campaigns = ref([])

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: 'createdAt,desc' }
    if (filterStatus.value) params.status = filterStatus.value
    const res = await api.getSmsMessages(params)
    messages.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadStats() {
  try { stats.value = (await api.getSmsStats()).data } catch (e) { console.error(e) }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }

async function openSendModal() {
  sendForm.value = { content: '', phoneNumbers: '', campaignId: null }
  try { campaigns.value = (await api.getCampaigns({ size: 100 })).data.content || [] } catch (e) { campaigns.value = [] }
  showSendModal.value = true
}

async function doSend() {
  const phones = sendForm.value.phoneNumbers.split(/[\n,;]+/).map(p => p.trim()).filter(Boolean)
  if (!phones.length || !sendForm.value.content) { alert(t('sms.fillRequired')); return }
  try {
    await api.sendSmsBulk({ content: sendForm.value.content, phoneNumbers: phones, campaignId: sendForm.value.campaignId })
    showSendModal.value = false
    await load()
    await loadStats()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteSmsMessage(id); await load(); await loadStats() } catch (e) { console.error(e) }
}

function formatDateTime(dt) { return dt ? new Date(dt).toLocaleString() : '-' }

onMounted(() => { load(); loadStats() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('sms.title') }}</h2>
      <button v-if="auth.isManager()" class="btn btn-primary" @click="openSendModal">{{ $t('sms.sendBulk') }}</button>
    </div>

    <!-- Stats -->
    <div v-if="stats" class="stats-grid">
      <div class="stat-card"><div class="stat-value">{{ stats.total }}</div><div class="stat-label">{{ $t('sms.totalMessages') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ stats.sent }}</div><div class="stat-label">{{ $t('sms.sent') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ stats.delivered }}</div><div class="stat-label">{{ $t('sms.delivered') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ stats.failed }}</div><div class="stat-label">{{ $t('sms.failed') }}</div></div>
    </div>

    <div class="filter-bar">
      <select v-model="filterStatus" class="form-control filter-input" @change="currentPage = 0; load()">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in smsStatuses" :key="s" :value="s">{{ $t('sms.statuses.' + s) }}</option>
      </select>
    </div>

    <div class="card">
      <table class="data-table" v-if="messages.length">
        <thead>
          <tr>
            <th>{{ $t('sms.phone') }}</th>
            <th>{{ $t('sms.content') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('campaign.title') }}</th>
            <th>{{ $t('sms.sentAt') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="m in messages" :key="m.id">
            <td><strong>{{ m.phoneNumber }}</strong></td>
            <td class="content-cell">{{ m.content }}</td>
            <td>
              <span class="status-badge" :style="{ background: (statusColors[m.status] || '#6b7280') + '22', color: statusColors[m.status] }">
                {{ $t('sms.statuses.' + m.status) }}
              </span>
            </td>
            <td>{{ m.campaign?.name || '-' }}</td>
            <td>{{ formatDateTime(m.sentAt) }}</td>
            <td class="actions">
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(m.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('sms.noMessages') }}</p></div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Send Modal -->
    <div v-if="showSendModal" class="modal-overlay" @click.self="showSendModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('sms.sendBulk') }}</h3>
          <button class="modal-close" @click="showSendModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="doSend">
            <div class="form-group">
              <label>{{ $t('sms.phoneNumbers') }}</label>
              <textarea v-model="sendForm.phoneNumbers" class="form-control" rows="4" :placeholder="$t('sms.phoneHint')" required></textarea>
            </div>
            <div class="form-group">
              <label>{{ $t('sms.content') }} *</label>
              <textarea v-model="sendForm.content" class="form-control" rows="3" required></textarea>
            </div>
            <div class="form-group">
              <label>{{ $t('campaign.title') }}</label>
              <select v-model="sendForm.campaignId" class="form-control">
                <option :value="null">{{ $t('common.none') }}</option>
                <option v-for="c in campaigns" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ $t('sms.send') }}</button>
              <button type="button" class="btn btn-secondary" @click="showSendModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.3rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; }
.filter-input { max-width: 180px; }
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.content-cell { max-width: 280px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 500px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; }
</style>
