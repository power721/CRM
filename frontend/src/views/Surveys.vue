<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'

const { t } = useI18n()
const surveys = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const filterRating = ref('')
const stats = ref(null)

const ratingColors = ['', '#ef4444', '#f97316', '#f59e0b', '#3b82f6', '#10b981']

// Create modal
const showModal = ref(false)
const customers = ref([])
const tickets = ref([])
const form = ref({ customerId: null, ticketId: null, rating: 5, feedback: '', channel: 'SYSTEM', anonymous: false })

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: 'createdAt,desc' }
    if (filterRating.value) params.rating = filterRating.value
    const res = await api.getSurveys(params)
    surveys.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadStats() {
  try { stats.value = (await api.getSurveyStats()).data } catch (e) { console.error(e) }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }

async function openCreate() {
  form.value = { customerId: null, ticketId: null, rating: 5, feedback: '', channel: 'SYSTEM', anonymous: false }
  try {
    const [cRes, tRes] = await Promise.all([api.getCustomers(), api.getTickets({ size: 100, sort: 'createdAt,desc' })])
    customers.value = cRes.data?.content || cRes.data || []
    tickets.value = tRes.data?.content || []
  } catch (e) { console.error(e) }
  showModal.value = true
}

async function save() {
  try {
    await api.createSurvey(form.value)
    showModal.value = false
    await load(); await loadStats()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteSurvey(id); await load(); await loadStats() } catch (e) { console.error(e) }
}

function stars(n) { return '★'.repeat(n) + '☆'.repeat(5 - n) }

function ratingPercent(r) {
  if (!stats.value || stats.value.total === 0) return 0
  return Math.round((stats.value['rating' + r] || 0) / stats.value.total * 100)
}

onMounted(() => { load(); loadStats() })
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('survey.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('survey.newSurvey') }}</button>
    </div>

    <!-- Stats -->
    <div v-if="stats" class="survey-stats">
      <div class="avg-card">
        <div class="avg-value">{{ stats.averageRating }}</div>
        <div class="avg-stars" :style="{ color: ratingColors[Math.round(stats.averageRating)] }">{{ stars(Math.round(stats.averageRating)) }}</div>
        <div class="avg-label">{{ $t('survey.averageRating') }} ({{ stats.total }} {{ $t('survey.responses') }})</div>
      </div>
      <div class="rating-bars">
        <div v-for="r in [5,4,3,2,1]" :key="r" class="rating-bar-row">
          <span class="rating-label" :style="{ color: ratingColors[r] }">{{ r }} ★</span>
          <div class="rating-bar-track">
            <div class="rating-bar-fill" :style="{ width: ratingPercent(r) + '%', background: ratingColors[r] }"></div>
          </div>
          <span class="rating-count">{{ stats['rating' + r] || 0 }}</span>
        </div>
      </div>
    </div>

    <div class="filter-bar">
      <select v-model="filterRating" class="form-control filter-input" @change="currentPage = 0; load()">
        <option value="">{{ $t('survey.allRatings') }}</option>
        <option v-for="r in [5,4,3,2,1]" :key="r" :value="r">{{ r }} ★</option>
      </select>
    </div>

    <div class="card">
      <table class="data-table" v-if="surveys.length">
        <thead><tr><th>{{ $t('survey.rating') }}</th><th>{{ $t('survey.feedback') }}</th><th>{{ $t('common.customer') }}</th><th>{{ $t('ticket.title') }}</th><th>{{ $t('survey.channel') }}</th><th>{{ $t('common.createdAt') }}</th><th>{{ $t('common.actions') }}</th></tr></thead>
        <tbody>
          <tr v-for="s in surveys" :key="s.id">
            <td><span class="rating-display" :style="{ color: ratingColors[s.rating] }">{{ stars(s.rating) }}</span></td>
            <td class="feedback-cell">{{ s.feedback || '-' }}</td>
            <td>{{ s.anonymous ? $t('survey.anonymous') : (s.customer?.name || '-') }}</td>
            <td>{{ s.ticket?.title || '-' }}</td>
            <td>{{ $t('survey.channels.' + s.channel) }}</td>
            <td>{{ s.createdAt ? new Date(s.createdAt).toLocaleDateString() : '-' }}</td>
            <td class="actions">
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(s.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state"><p>{{ $t('survey.noSurveys') }}</p></div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Create Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ $t('survey.newSurveyTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-group">
              <label>{{ $t('survey.rating') }} *</label>
              <div class="star-picker">
                <button v-for="r in [1,2,3,4,5]" :key="r" type="button" class="star-btn" :class="{ active: form.rating >= r }" :style="{ color: form.rating >= r ? ratingColors[r] : '#475569' }" @click="form.rating = r">★</button>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('common.customer') }}</label>
                <select v-model="form.customerId" class="form-control"><option :value="null">{{ $t('common.none') }}</option><option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option></select>
              </div>
              <div class="form-group">
                <label>{{ $t('ticket.title') }}</label>
                <select v-model="form.ticketId" class="form-control"><option :value="null">{{ $t('common.none') }}</option><option v-for="tk in tickets" :key="tk.id" :value="tk.id">#{{ tk.id }} {{ tk.title }}</option></select>
              </div>
            </div>
            <div class="form-group"><label>{{ $t('survey.feedback') }}</label><textarea v-model="form.feedback" class="form-control" rows="3"></textarea></div>
            <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.anonymous" /> {{ $t('survey.anonymous') }}</label></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.survey-stats { display: flex; gap: 20px; margin-bottom: 20px; flex-wrap: wrap; }
.avg-card { background: var(--card-bg, #1e293b); border-radius: 10px; padding: 20px 28px; text-align: center; min-width: 160px; }
.avg-value { font-size: 2.4rem; font-weight: 800; color: #f1f5f9; }
.avg-stars { font-size: 1.2rem; margin: 4px 0; }
.avg-label { font-size: 0.78rem; color: #94a3b8; }
.rating-bars { flex: 1; background: var(--card-bg, #1e293b); border-radius: 10px; padding: 16px 20px; display: flex; flex-direction: column; gap: 6px; min-width: 240px; }
.rating-bar-row { display: flex; align-items: center; gap: 8px; }
.rating-label { min-width: 36px; font-size: 0.82rem; font-weight: 600; }
.rating-bar-track { flex: 1; height: 14px; background: rgba(255,255,255,0.05); border-radius: 7px; overflow: hidden; }
.rating-bar-fill { height: 100%; border-radius: 7px; transition: width 0.5s ease; }
.rating-count { min-width: 28px; text-align: right; font-size: 0.82rem; color: #94a3b8; }
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; }
.filter-input { max-width: 180px; }
.rating-display { font-size: 0.9rem; letter-spacing: 1px; }
.feedback-cell { max-width: 300px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.star-picker { display: flex; gap: 4px; }
.star-btn { background: none; border: none; font-size: 1.8rem; cursor: pointer; transition: transform 0.1s; }
.star-btn:hover { transform: scale(1.2); }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 500px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; }
</style>
