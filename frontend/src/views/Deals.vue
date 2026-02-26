<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import ImportExportBar from '../components/ImportExportBar.vue'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t, locale } = useI18n()

const deals = ref([])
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
    const res = await api.getDeals({ page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value })
    deals.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('Failed to load deals', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteDeal(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('deals.title') }}</h2>
      <div style="display:flex;gap:8px;align-items:center">
        <ImportExportBar entity="deals" @imported="load" />
        <router-link v-if="auth.isManager()" to="/deals/new" class="btn btn-primary">{{ $t('deals.newDeal') }}</router-link>
      </div>
    </div>

    <div class="card">
      <table class="data-table" v-if="deals.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('deals.dealTitle')" field="title" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('deals.amount')" field="amount" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('deals.stage')" field="stage" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('deals.closeDate')" field="expectedCloseDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="d in deals" :key="d.id">
            <td><strong>{{ d.title }}</strong></td>
            <td>{{ formatCurrency(d.amount) }}</td>
            <td><span class="badge" :class="'badge-' + d.stage?.toLowerCase()">{{ d.stage ? $t('deals.stages.' + d.stage) : '' }}</span></td>
            <td>{{ d.customer?.name || '-' }}</td>
            <td>{{ d.expectedCloseDate || '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/deals/${d.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(d.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('deals.noDeals') }}</p>
        <router-link to="/deals/new" class="btn btn-primary">{{ $t('deals.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>
  </div>
</template>
