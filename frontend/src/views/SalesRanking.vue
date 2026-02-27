<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const data = ref(null)
const loading = ref(true)

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  return new Intl.NumberFormat(locMap[locale.value] || 'en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

const medalColors = ['#fbbf24', '#94a3b8', '#cd7f32']

onMounted(async () => {
  try { data.value = (await api.getSalesRanking()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('ranking.title') }}</h2></div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card"><div class="stat-value">{{ formatCurrency(data.totalWonAmount) }}</div><div class="stat-label">{{ $t('ranking.totalWon') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ data.totalWonDeals }}</div><div class="stat-label">{{ $t('ranking.totalDeals') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ data.rankings?.length || 0 }}</div><div class="stat-label">{{ $t('ranking.salespeople') }}</div></div>
      </div>

      <!-- Ranking Table -->
      <div class="card">
        <h3>{{ $t('ranking.performanceRanking') }}</h3>
        <table class="data-table" v-if="data.rankings?.length">
          <thead><tr>
            <th>{{ $t('ranking.rank') }}</th>
            <th>{{ $t('ranking.salesperson') }}</th>
            <th>{{ $t('ranking.totalAmount') }}</th>
            <th>{{ $t('ranking.dealCount') }}</th>
            <th>{{ $t('ranking.avgDeal') }}</th>
            <th>{{ $t('ranking.winRate') }}</th>
            <th>{{ $t('ranking.share') }}</th>
          </tr></thead>
          <tbody>
            <tr v-for="r in data.rankings" :key="r.ownerId">
              <td>
                <span v-if="r.rank <= 3" class="medal" :style="{ color: medalColors[r.rank - 1] }">{{ r.rank === 1 ? '🥇' : r.rank === 2 ? '🥈' : '🥉' }}</span>
                <span v-else class="rank-num">{{ r.rank }}</span>
              </td>
              <td><strong>{{ r.ownerName }}</strong></td>
              <td>{{ formatCurrency(r.totalAmount) }}</td>
              <td>{{ r.dealCount }}</td>
              <td>{{ formatCurrency(r.avgDealSize) }}</td>
              <td><span class="rate-badge">{{ r.winRate }}%</span></td>
              <td>
                <div class="share-bar">
                  <div class="share-fill" :style="{ width: (data.totalWonAmount > 0 ? r.totalAmount / data.totalWonAmount * 100 : 0) + '%' }"></div>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>{{ $t('ranking.noData') }}</p></div>
      </div>

      <!-- Monthly Trend -->
      <div class="card" style="margin-top:16px">
        <h3>{{ $t('ranking.monthlyTrend') }}</h3>
        <div v-if="data.monthlyTotals?.length" class="monthly-bars">
          <div v-for="m in data.monthlyTotals" :key="m.month" class="month-col">
            <div class="month-bar-wrap">
              <div class="month-bar" :style="{ height: getBarHeight(m.amount) + '%' }">
                <span class="month-val">{{ formatCurrency(m.amount) }}</span>
              </div>
            </div>
            <div class="month-label">{{ m.month.slice(5) }}</div>
            <div class="month-count">{{ m.count }}{{ $t('ranking.dealsUnit') }}</div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<script>
export default {
  methods: {
    getBarHeight(amount) {
      if (!this.data?.monthlyTotals) return 0
      const max = Math.max(...this.data.monthlyTotals.map(m => Number(m.amount) || 0))
      return max > 0 ? Math.max(5, (Number(amount) / max) * 100) : 5
    }
  }
}
</script>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.3rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.medal { font-size: 1.2rem; }
.rank-num { font-weight: 700; color: #64748b; }
.rate-badge { background: rgba(16, 185, 129, 0.15); color: #10b981; padding: 2px 8px; border-radius: 10px; font-size: 0.78rem; font-weight: 600; }
.share-bar { height: 16px; background: rgba(255,255,255,0.04); border-radius: 4px; overflow: hidden; min-width: 80px; }
.share-fill { height: 100%; background: linear-gradient(90deg, #3b82f6, #6366f1); border-radius: 4px; }
.monthly-bars { display: flex; gap: 12px; align-items: flex-end; height: 200px; padding-top: 20px; }
.month-col { flex: 1; display: flex; flex-direction: column; align-items: center; }
.month-bar-wrap { flex: 1; width: 100%; display: flex; align-items: flex-end; justify-content: center; }
.month-bar { width: 100%; max-width: 60px; background: linear-gradient(180deg, #3b82f6, #6366f1); border-radius: 6px 6px 0 0; display: flex; align-items: flex-start; justify-content: center; min-height: 8px; transition: height 0.5s ease; }
.month-val { font-size: 0.65rem; font-weight: 700; color: #fff; padding: 4px 0; white-space: nowrap; }
.month-label { font-size: 0.78rem; color: #94a3b8; margin-top: 6px; }
.month-count { font-size: 0.7rem; color: #64748b; }
</style>
