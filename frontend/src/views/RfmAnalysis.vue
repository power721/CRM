<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const data = ref(null)
const loading = ref(true)
const filterSegment = ref('')

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  return new Intl.NumberFormat(locMap[locale.value] || 'en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

const segmentColors = {
  CHAMPION: '#10b981', LOYAL: '#3b82f6', POTENTIAL_LOYALIST: '#8b5cf6',
  NEW_CUSTOMER: '#06b6d4', NEED_ATTENTION: '#f59e0b', AT_RISK: '#f97316', LOST: '#ef4444'
}

const filteredCustomers = computed(() => {
  if (!data.value?.customers) return []
  if (!filterSegment.value) return data.value.customers
  return data.value.customers.filter(c => c.segment === filterSegment.value)
})

onMounted(async () => {
  try { data.value = (await api.getRfmAnalysis()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('rfm.title') }}</h2></div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card"><div class="stat-value">{{ data.totalAnalyzed }}</div><div class="stat-label">{{ $t('rfm.analyzedCustomers') }}</div></div>
      </div>

      <!-- Segment Distribution -->
      <div class="card">
        <h3>{{ $t('rfm.segmentDistribution') }}</h3>
        <div class="segment-grid" v-if="data.segments">
          <div v-for="(count, seg) in data.segments" :key="seg" class="segment-card" :style="{ borderLeft: '4px solid ' + (segmentColors[seg] || '#6b7280') }" @click="filterSegment = filterSegment === seg ? '' : seg" :class="{ active: filterSegment === seg }">
            <div class="seg-count" :style="{ color: segmentColors[seg] || '#6b7280' }">{{ count }}</div>
            <div class="seg-name">{{ $t('rfm.segments.' + seg) }}</div>
          </div>
        </div>
      </div>

      <!-- Customer RFM Table -->
      <div class="card" style="margin-top:16px">
        <div class="table-header">
          <h3>{{ $t('rfm.customerList') }}</h3>
          <select v-model="filterSegment" class="form-control filter-input">
            <option value="">{{ $t('rfm.allSegments') }}</option>
            <option v-for="(count, seg) in data.segments" :key="seg" :value="seg">{{ $t('rfm.segments.' + seg) }} ({{ count }})</option>
          </select>
        </div>
        <table class="data-table" v-if="filteredCustomers.length">
          <thead><tr>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('rfm.company') }}</th>
            <th>{{ $t('rfm.recency') }}</th>
            <th>{{ $t('rfm.frequency') }}</th>
            <th>{{ $t('rfm.monetary') }}</th>
            <th>R</th><th>F</th><th>M</th>
            <th>{{ $t('rfm.total') }}</th>
            <th>{{ $t('rfm.segment') }}</th>
          </tr></thead>
          <tbody>
            <tr v-for="c in filteredCustomers" :key="c.customerId">
              <td><strong>{{ c.customerName }}</strong></td>
              <td>{{ c.company || '-' }}</td>
              <td>{{ c.recencyDays }}{{ $t('rfm.daysAgo') }}</td>
              <td>{{ c.frequency }}{{ $t('rfm.times') }}</td>
              <td>{{ formatCurrency(c.monetary) }}</td>
              <td><span class="score-badge" :class="'score-' + c.rScore">{{ c.rScore }}</span></td>
              <td><span class="score-badge" :class="'score-' + c.fScore">{{ c.fScore }}</span></td>
              <td><span class="score-badge" :class="'score-' + c.mScore">{{ c.mScore }}</span></td>
              <td><strong>{{ c.totalScore }}</strong></td>
              <td><span class="segment-badge" :style="{ background: (segmentColors[c.segment] || '#6b7280') + '22', color: segmentColors[c.segment] || '#6b7280' }">{{ $t('rfm.segments.' + c.segment) }}</span></td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>{{ $t('rfm.noData') }}</p></div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.5rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.segment-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 10px; }
.segment-card { background: rgba(255,255,255,0.03); border-radius: 8px; padding: 12px 16px; cursor: pointer; transition: background 0.15s; }
.segment-card:hover, .segment-card.active { background: rgba(255,255,255,0.08); }
.seg-count { font-size: 1.4rem; font-weight: 800; }
.seg-name { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.table-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.table-header h3 { margin: 0; }
.filter-input { max-width: 200px; }
.score-badge { display: inline-block; width: 24px; height: 24px; border-radius: 50%; text-align: center; line-height: 24px; font-size: 0.75rem; font-weight: 700; color: #fff; }
.score-1 { background: #ef4444; }
.score-2 { background: #f97316; }
.score-3 { background: #f59e0b; }
.score-4 { background: #3b82f6; }
.score-5 { background: #10b981; }
.segment-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.72rem; font-weight: 600; white-space: nowrap; }
</style>
