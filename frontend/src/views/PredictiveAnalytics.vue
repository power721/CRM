<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const data = ref(null)
const loading = ref(true)
const activeTab = ref('deals')

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  return new Intl.NumberFormat(locMap[locale.value] || 'en-US', { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

const riskColors = { LOW: '#10b981', MEDIUM: '#f59e0b', HIGH: '#ef4444' }

function getMaxForecast() {
  if (!data.value?.revenueForecast) return 1
  return Math.max(...data.value.revenueForecast.map(m => Number(m.optimistic) || 0), 1)
}

onMounted(async () => {
  try { data.value = (await api.getPredictiveAnalytics()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('predict.title') }}</h2></div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card"><div class="stat-value">{{ data.openDeals }}</div><div class="stat-label">{{ $t('predict.openDeals') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ data.highRiskDeals }}</div><div class="stat-label">{{ $t('predict.highRiskDeals') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#f59e0b">{{ data.churnRiskCustomers }}</div><div class="stat-label">{{ $t('predict.churnRisk') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ formatCurrency(data.weightedPipelineValue) }}</div><div class="stat-label">{{ $t('predict.weightedPipeline') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ formatCurrency(data.avgMonthlyRevenue) }}</div><div class="stat-label">{{ $t('predict.avgMonthly') }}</div></div>
      </div>

      <div class="tab-row">
        <button class="tab-btn" :class="{ active: activeTab === 'deals' }" @click="activeTab = 'deals'">{{ $t('predict.dealPredictions') }}</button>
        <button class="tab-btn" :class="{ active: activeTab === 'churn' }" @click="activeTab = 'churn'">{{ $t('predict.churnAnalysis') }}</button>
        <button class="tab-btn" :class="{ active: activeTab === 'forecast' }" @click="activeTab = 'forecast'">{{ $t('predict.revenueForecast') }}</button>
      </div>

      <!-- Deal Predictions -->
      <div v-if="activeTab === 'deals'" class="card">
        <h3>{{ $t('predict.dealWinProbability') }}</h3>
        <table class="data-table" v-if="data.dealPredictions?.length">
          <thead><tr>
            <th>{{ $t('predict.deal') }}</th>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('predict.amount') }}</th>
            <th>{{ $t('predict.stage') }}</th>
            <th>{{ $t('predict.winProb') }}</th>
            <th>{{ $t('predict.risk') }}</th>
          </tr></thead>
          <tbody>
            <tr v-for="d in data.dealPredictions" :key="d.dealId">
              <td><strong>{{ d.title }}</strong></td>
              <td>{{ d.customer || '-' }}</td>
              <td>{{ formatCurrency(d.amount) }}</td>
              <td><span class="stage-badge">{{ d.stage }}</span></td>
              <td>
                <div class="prob-bar-wrap">
                  <div class="prob-bar" :style="{ width: d.winProbability + '%', background: riskColors[d.riskLevel] }"></div>
                </div>
                <span class="prob-text">{{ d.winProbability }}%</span>
              </td>
              <td><span class="risk-badge" :style="{ background: riskColors[d.riskLevel] + '22', color: riskColors[d.riskLevel] }">{{ $t('predict.risks.' + d.riskLevel) }}</span></td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>{{ $t('predict.noData') }}</p></div>
      </div>

      <!-- Churn Risk -->
      <div v-if="activeTab === 'churn'" class="card">
        <h3>{{ $t('predict.customerChurnRisk') }}</h3>
        <table class="data-table" v-if="data.churnRisks?.length">
          <thead><tr>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('predict.company') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('predict.churnScore') }}</th>
            <th>{{ $t('predict.daysSince') }}</th>
            <th>{{ $t('predict.recentDeals') }}</th>
            <th>{{ $t('predict.risk') }}</th>
          </tr></thead>
          <tbody>
            <tr v-for="c in data.churnRisks" :key="c.customerId">
              <td><strong>{{ c.name }}</strong></td>
              <td>{{ c.company || '-' }}</td>
              <td>{{ c.status }}</td>
              <td>
                <div class="prob-bar-wrap">
                  <div class="prob-bar" :style="{ width: c.churnScore + '%', background: riskColors[c.riskLevel] }"></div>
                </div>
                <span class="prob-text">{{ c.churnScore }}</span>
              </td>
              <td>{{ c.daysSinceActivity }}{{ $t('predict.days') }}</td>
              <td>{{ c.recentDeals }}</td>
              <td><span class="risk-badge" :style="{ background: riskColors[c.riskLevel] + '22', color: riskColors[c.riskLevel] }">{{ $t('predict.risks.' + c.riskLevel) }}</span></td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>{{ $t('predict.noChurnData') }}</p></div>
      </div>

      <!-- Revenue Forecast -->
      <div v-if="activeTab === 'forecast'" class="card">
        <h3>{{ $t('predict.revenueForecast6m') }}</h3>
        <div class="forecast-chart" v-if="data.revenueForecast?.length">
          <div v-for="m in data.revenueForecast" :key="m.month" class="fc-col">
            <div class="fc-bars">
              <div class="fc-bar optimistic" :style="{ height: (Number(m.optimistic) / getMaxForecast() * 100) + '%' }" :title="$t('predict.optimistic') + ': ' + formatCurrency(m.optimistic)"></div>
              <div class="fc-bar forecast" :style="{ height: (Number(m.forecast) / getMaxForecast() * 100) + '%' }" :title="$t('predict.forecast') + ': ' + formatCurrency(m.forecast)"></div>
              <div class="fc-bar pessimistic" :style="{ height: (Number(m.pessimistic) / getMaxForecast() * 100) + '%' }" :title="$t('predict.pessimistic') + ': ' + formatCurrency(m.pessimistic)"></div>
            </div>
            <div class="fc-amount">{{ formatCurrency(m.forecast) }}</div>
            <div class="fc-month">{{ m.month.slice(5) }}</div>
          </div>
        </div>
        <div class="fc-legend">
          <span class="legend-item"><span class="legend-dot" style="background:#10b981"></span>{{ $t('predict.optimistic') }}</span>
          <span class="legend-item"><span class="legend-dot" style="background:#3b82f6"></span>{{ $t('predict.forecast') }}</span>
          <span class="legend-item"><span class="legend-dot" style="background:#f59e0b"></span>{{ $t('predict.pessimistic') }}</span>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 12px 16px; }
.stat-value { font-size: 1.3rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.75rem; color: #94a3b8; }
.tab-row { display: flex; gap: 6px; margin-bottom: 16px; }
.tab-btn { padding: 8px 20px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.1); background: transparent; color: #94a3b8; cursor: pointer; font-size: 0.85rem; }
.tab-btn.active { background: rgba(99, 102, 241, 0.2); border-color: #6366f1; color: #c7d2fe; font-weight: 600; }
.stage-badge { background: rgba(139, 92, 246, 0.12); color: #a78bfa; padding: 2px 8px; border-radius: 6px; font-size: 0.72rem; font-weight: 600; }
.prob-bar-wrap { display: inline-block; width: 80px; height: 8px; background: rgba(255,255,255,0.06); border-radius: 4px; overflow: hidden; vertical-align: middle; margin-right: 6px; }
.prob-bar { height: 100%; border-radius: 4px; transition: width 0.5s; }
.prob-text { font-size: 0.8rem; font-weight: 700; }
.risk-badge { padding: 2px 10px; border-radius: 10px; font-size: 0.72rem; font-weight: 600; white-space: nowrap; }
.forecast-chart { display: flex; gap: 16px; align-items: flex-end; height: 200px; padding-top: 16px; }
.fc-col { flex: 1; display: flex; flex-direction: column; align-items: center; }
.fc-bars { flex: 1; width: 100%; display: flex; gap: 3px; align-items: flex-end; justify-content: center; }
.fc-bar { width: 16px; border-radius: 4px 4px 0 0; min-height: 4px; transition: height 0.5s; }
.fc-bar.optimistic { background: #10b981; opacity: 0.5; }
.fc-bar.forecast { background: #3b82f6; }
.fc-bar.pessimistic { background: #f59e0b; opacity: 0.5; }
.fc-amount { font-size: 0.68rem; font-weight: 700; color: #e2e8f0; margin-top: 6px; white-space: nowrap; }
.fc-month { font-size: 0.78rem; color: #94a3b8; }
.fc-legend { display: flex; gap: 20px; margin-top: 16px; justify-content: center; }
.legend-item { display: flex; align-items: center; gap: 6px; font-size: 0.78rem; color: #94a3b8; }
.legend-dot { width: 10px; height: 10px; border-radius: 3px; }
</style>
