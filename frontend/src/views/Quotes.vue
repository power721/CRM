<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t, locale } = useI18n()
const quotes = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD' }).format(val || 0)
}

async function load() {
  loading.value = true
  try {
    const res = await api.getQuotes({ page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value })
    quotes.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('Failed to load quotes', e)
  } finally {
    loading.value = false
  }
}

async function updateStatus(q, status) {
  try {
    await api.updateQuoteStatus(q.id, { status })
    q.status = status
  } catch (e) {
    console.error('Failed to update status', e)
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteQuote(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function statusClass(status) {
  const map = { DRAFT: 'badge-draft', SENT: 'badge-sent', ACCEPTED: 'badge-accepted', REJECTED: 'badge-rejected', EXPIRED: 'badge-expired' }
  return map[status] || ''
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('quotes.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/quotes/new" class="btn btn-primary">{{ $t('quotes.newQuote') }}</router-link>
    </div>

    <div class="card">
      <table class="data-table" v-if="quotes.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('quotes.quoteNumber')" field="quoteNumber" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('quotes.total')" field="total" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.status')" field="status" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('quotes.validUntil')" field="validUntil" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="q in quotes" :key="q.id">
            <td><strong>{{ q.quoteNumber }}</strong></td>
            <td>{{ q.customer?.name || '-' }}</td>
            <td>{{ formatCurrency(q.total) }}</td>
            <td>
              <span class="badge" :class="statusClass(q.status)">{{ $t('quotes.statuses.' + q.status) }}</span>
            </td>
            <td>{{ q.validUntil || '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/quotes/${q.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <select v-if="auth.isManager()" class="status-select" :value="q.status" @change="updateStatus(q, $event.target.value)">
                <option value="DRAFT">{{ $t('quotes.statuses.DRAFT') }}</option>
                <option value="SENT">{{ $t('quotes.statuses.SENT') }}</option>
                <option value="ACCEPTED">{{ $t('quotes.statuses.ACCEPTED') }}</option>
                <option value="REJECTED">{{ $t('quotes.statuses.REJECTED') }}</option>
                <option value="EXPIRED">{{ $t('quotes.statuses.EXPIRED') }}</option>
              </select>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(q.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('quotes.noQuotes') }}</p>
        <router-link v-if="auth.isManager()" to="/quotes/new" class="btn btn-primary">{{ $t('quotes.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>
  </div>
</template>

<style scoped>
.badge-draft { background: #e2e8f0; color: #475569; }
.badge-sent { background: #dbeafe; color: #1e40af; }
.badge-accepted { background: #dcfce7; color: #166534; }
.badge-rejected { background: #fee2e2; color: #991b1b; }
.badge-expired { background: #fef3c7; color: #92400e; }
.status-select {
  padding: 4px 8px;
  border: 1px solid #d1d5db;
  border-radius: 4px;
  font-size: 0.8rem;
  background: white;
}
</style>
