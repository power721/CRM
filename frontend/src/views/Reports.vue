<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import { Chart as ChartJS, CategoryScale, LinearScale, BarElement, LineElement, PointElement, ArcElement, Title, Tooltip, Legend, Filler } from 'chart.js'
import { Bar, Line, Doughnut } from 'vue-chartjs'
import api from '../api.js'

ChartJS.register(CategoryScale, LinearScale, BarElement, LineElement, PointElement, ArcElement, Title, Tooltip, Legend, Filler)

const { t, locale } = useI18n()

const trends = ref(null)
const performance = ref(null)
const conversion = ref(null)
const loading = ref(true)
const activeTab = ref('trends')

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

onMounted(async () => {
  try {
    const [t1, t2, t3] = await Promise.all([
      api.getSalesTrends(12),
      api.getPerformanceReport(),
      api.getConversionAnalysis(),
    ])
    trends.value = t1.data
    performance.value = t2.data
    conversion.value = t3.data
  } catch (e) {
    console.error('Failed to load reports', e)
  } finally {
    loading.value = false
  }
})

const trendChartData = computed(() => {
  if (!trends.value) return null
  return {
    labels: trends.value.labels,
    datasets: [
      {
        label: t('reports.wonAmount'),
        data: trends.value.wonAmounts,
        backgroundColor: 'rgba(16, 185, 129, 0.7)',
        borderColor: '#10b981',
        borderWidth: 2,
        borderRadius: 4,
        order: 2,
      },
      {
        label: t('reports.createdAmount'),
        data: trends.value.createdAmounts,
        backgroundColor: 'rgba(59, 130, 246, 0.5)',
        borderColor: '#3b82f6',
        borderWidth: 2,
        borderRadius: 4,
        order: 1,
      },
    ],
  }
})

const trendCountData = computed(() => {
  if (!trends.value) return null
  return {
    labels: trends.value.labels,
    datasets: [
      {
        label: t('reports.wonDeals'),
        data: trends.value.wonCounts,
        borderColor: '#10b981',
        backgroundColor: 'rgba(16, 185, 129, 0.1)',
        fill: true,
        tension: 0.4,
        pointRadius: 4,
      },
      {
        label: t('reports.createdDeals'),
        data: trends.value.createdCounts,
        borderColor: '#3b82f6',
        backgroundColor: 'rgba(59, 130, 246, 0.1)',
        fill: true,
        tension: 0.4,
        pointRadius: 4,
      },
    ],
  }
})

const stageDistData = computed(() => {
  if (!performance.value) return null
  const dist = performance.value.stageDistribution
  const stageColors = {
    QUALIFICATION: '#3b82f6',
    PROPOSAL: '#8b5cf6',
    NEGOTIATION: '#f59e0b',
    CLOSED_WON: '#10b981',
    CLOSED_LOST: '#ef4444',
  }
  return {
    labels: Object.keys(dist).map(s => t('deals.stages.' + s, s)),
    datasets: [{
      data: Object.values(dist),
      backgroundColor: Object.keys(dist).map(s => stageColors[s] || '#64748b'),
      borderWidth: 0,
    }],
  }
})

const customerDistData = computed(() => {
  if (!performance.value) return null
  const dist = performance.value.customerStatusDistribution
  const colors = { LEAD: '#3b82f6', PROSPECT: '#f59e0b', CUSTOMER: '#10b981', INACTIVE: '#64748b', CHURNED: '#ef4444' }
  return {
    labels: Object.keys(dist).map(s => t('customers.statuses.' + s, s)),
    datasets: [{
      data: Object.values(dist),
      backgroundColor: Object.keys(dist).map(s => colors[s] || '#64748b'),
      borderWidth: 0,
    }],
  }
})

const funnelStages = computed(() => conversion.value?.stages || [])
const stageConversions = computed(() => conversion.value?.stageConversions || [])

const barOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { labels: { color: '#94a3b8' } } },
  scales: {
    x: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } },
    y: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } },
  },
}

const lineOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { labels: { color: '#94a3b8' } } },
  scales: {
    x: { ticks: { color: '#64748b' }, grid: { color: 'rgba(255,255,255,0.04)' } },
    y: { ticks: { color: '#64748b', stepSize: 1 }, grid: { color: 'rgba(255,255,255,0.04)' }, beginAtZero: true },
  },
}

const doughnutOptions = {
  responsive: true,
  maintainAspectRatio: false,
  plugins: { legend: { position: 'bottom', labels: { color: '#94a3b8', padding: 16 } } },
}
</script>

<template>
  <div class="reports-page">
    <div class="page-header">
      <h2>{{ $t('reports.title') }}</h2>
    </div>

    <div class="tab-bar">
      <button :class="{ active: activeTab === 'trends' }" @click="activeTab = 'trends'">{{ $t('reports.salesTrends') }}</button>
      <button :class="{ active: activeTab === 'performance' }" @click="activeTab = 'performance'">{{ $t('reports.performance') }}</button>
      <button :class="{ active: activeTab === 'conversion' }" @click="activeTab = 'conversion'">{{ $t('reports.conversion') }}</button>
    </div>

    <div v-if="loading" class="loading">Loading...</div>

    <!-- Sales Trends Tab -->
    <div v-else-if="activeTab === 'trends'" class="tab-content">
      <div class="chart-row">
        <div class="chart-card">
          <h3>{{ $t('reports.monthlyAmount') }}</h3>
          <div class="chart-wrap">
            <Bar v-if="trendChartData" :data="trendChartData" :options="barOptions" />
          </div>
        </div>
        <div class="chart-card">
          <h3>{{ $t('reports.monthlyCount') }}</h3>
          <div class="chart-wrap">
            <Line v-if="trendCountData" :data="trendCountData" :options="lineOptions" />
          </div>
        </div>
      </div>
    </div>

    <!-- Performance Tab -->
    <div v-else-if="activeTab === 'performance' && performance" class="tab-content">
      <div class="kpi-grid">
        <div class="kpi-card">
          <div class="kpi-value">{{ performance.totalDeals }}</div>
          <div class="kpi-label">{{ $t('reports.totalDeals') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-green">{{ performance.wonDeals }}</div>
          <div class="kpi-label">{{ $t('reports.wonDeals') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-red">{{ performance.lostDeals }}</div>
          <div class="kpi-label">{{ $t('reports.lostDeals') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">{{ performance.openDeals }}</div>
          <div class="kpi-label">{{ $t('reports.openDeals') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-green">{{ formatCurrency(performance.totalWonAmount) }}</div>
          <div class="kpi-label">{{ $t('reports.totalWon') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-blue">{{ formatCurrency(performance.totalPipelineAmount) }}</div>
          <div class="kpi-label">{{ $t('reports.pipelineValue') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">{{ formatCurrency(performance.avgDealSize) }}</div>
          <div class="kpi-label">{{ $t('reports.avgDealSize') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value">{{ performance.totalCustomers }}</div>
          <div class="kpi-label">{{ $t('reports.totalCustomers') }}</div>
        </div>
      </div>

      <div class="chart-row">
        <div class="chart-card">
          <h3>{{ $t('reports.stageDistribution') }}</h3>
          <div class="chart-wrap chart-small">
            <Doughnut v-if="stageDistData" :data="stageDistData" :options="doughnutOptions" />
          </div>
        </div>
        <div class="chart-card">
          <h3>{{ $t('reports.customerDistribution') }}</h3>
          <div class="chart-wrap chart-small">
            <Doughnut v-if="customerDistData" :data="customerDistData" :options="doughnutOptions" />
          </div>
        </div>
      </div>

      <div class="card stage-table-card">
        <h3>{{ $t('reports.stageBreakdown') }}</h3>
        <table class="data-table">
          <thead>
            <tr>
              <th>{{ $t('reports.stage') }}</th>
              <th>{{ $t('reports.dealCount') }}</th>
              <th>{{ $t('reports.value') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(count, stage) in performance.stageDistribution" :key="stage">
              <td>{{ $t('deals.stages.' + stage, stage) }}</td>
              <td>{{ count }}</td>
              <td>{{ formatCurrency(performance.stageValues[stage]) }}</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <!-- Conversion Tab -->
    <div v-else-if="activeTab === 'conversion' && conversion" class="tab-content">
      <div class="kpi-grid kpi-grid-3">
        <div class="kpi-card">
          <div class="kpi-value kpi-green">{{ conversion.winRate }}%</div>
          <div class="kpi-label">{{ $t('reports.winRate') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-blue">{{ conversion.overallWinRate }}%</div>
          <div class="kpi-label">{{ $t('reports.overallWinRate') }}</div>
        </div>
        <div class="kpi-card">
          <div class="kpi-value kpi-red">{{ conversion.lossRate }}%</div>
          <div class="kpi-label">{{ $t('reports.lossRate') }}</div>
        </div>
      </div>

      <div class="card funnel-card">
        <h3>{{ $t('reports.salesFunnel') }}</h3>
        <div class="funnel">
          <div v-for="s in funnelStages" :key="s.stage" class="funnel-stage">
            <div class="funnel-bar-wrap">
              <div class="funnel-bar" :style="{ width: s.percentage + '%', background: stageColor(s.stage) }">
                <span class="funnel-label">{{ $t('deals.stages.' + s.stage, s.stage) }}</span>
              </div>
              <span class="funnel-stats">{{ s.count }} ({{ s.percentage }}%)</span>
            </div>
          </div>
        </div>
      </div>

      <div class="card">
        <h3>{{ $t('reports.stageConversion') }}</h3>
        <table class="data-table">
          <thead>
            <tr>
              <th>{{ $t('reports.fromStage') }}</th>
              <th>→</th>
              <th>{{ $t('reports.toStage') }}</th>
              <th>{{ $t('reports.conversionRate') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="c in stageConversions" :key="c.from + c.to">
              <td>{{ $t('deals.stages.' + c.from, c.from) }}</td>
              <td>→</td>
              <td>{{ c.to === 'CLOSED' ? $t('reports.closed') : $t('deals.stages.' + c.to, c.to) }}</td>
              <td>
                <div class="rate-bar-wrap">
                  <div class="rate-bar" :style="{ width: c.rate + '%' }"></div>
                  <span>{{ c.rate }}%</span>
                </div>
              </td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>
  </div>
</template>

<script>
export default {
  methods: {
    stageColor(stage) {
      const colors = { QUALIFICATION: '#3b82f6', PROPOSAL: '#8b5cf6', NEGOTIATION: '#f59e0b', CLOSED_WON: '#10b981', CLOSED_LOST: '#ef4444' }
      return colors[stage] || '#64748b'
    }
  }
}
</script>

<style scoped>
.tab-bar {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 4px;
  width: fit-content;
}

.tab-bar button {
  padding: 8px 20px;
  border: none;
  background: transparent;
  color: #94a3b8;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s;
}

.tab-bar button.active {
  background: #3b82f6;
  color: #fff;
}

.tab-bar button:hover:not(.active) {
  color: #f1f5f9;
}

.kpi-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  margin-bottom: 24px;
}

.kpi-grid-3 {
  grid-template-columns: repeat(3, 1fr);
}

.kpi-card {
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 20px;
  text-align: center;
}

.kpi-value {
  font-size: 1.8rem;
  font-weight: 700;
  color: #f1f5f9;
}

.kpi-green { color: #10b981; }
.kpi-red { color: #ef4444; }
.kpi-blue { color: #3b82f6; }

.kpi-label {
  font-size: 0.85rem;
  color: #94a3b8;
  margin-top: 4px;
}

.chart-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
  margin-bottom: 24px;
}

.chart-card {
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 20px;
}

.chart-card h3 {
  margin: 0 0 16px;
  font-size: 1rem;
  color: #f1f5f9;
}

.chart-wrap {
  height: 300px;
  position: relative;
}

.chart-small {
  height: 260px;
}

.stage-table-card {
  padding: 20px;
}

.stage-table-card h3 {
  margin: 0 0 16px;
  font-size: 1rem;
  color: #f1f5f9;
}

.funnel-card {
  padding: 20px;
  margin-bottom: 24px;
}

.funnel-card h3 {
  margin: 0 0 16px;
  font-size: 1rem;
  color: #f1f5f9;
}

.funnel {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.funnel-bar-wrap {
  display: flex;
  align-items: center;
  gap: 12px;
}

.funnel-bar {
  height: 36px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  padding: 0 12px;
  min-width: 120px;
  transition: width 0.6s ease;
}

.funnel-label {
  color: #fff;
  font-size: 0.85rem;
  font-weight: 600;
  white-space: nowrap;
}

.funnel-stats {
  color: #94a3b8;
  font-size: 0.85rem;
  white-space: nowrap;
}

.rate-bar-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
}

.rate-bar {
  height: 8px;
  background: #3b82f6;
  border-radius: 4px;
  min-width: 4px;
  max-width: 200px;
  transition: width 0.4s ease;
}

.rate-bar-wrap span {
  font-weight: 600;
  color: #f1f5f9;
  font-size: 0.9rem;
}

.loading {
  text-align: center;
  color: #94a3b8;
  padding: 48px;
}

@media (max-width: 768px) {
  .kpi-grid { grid-template-columns: repeat(2, 1fr); }
  .kpi-grid-3 { grid-template-columns: 1fr; }
  .chart-row { grid-template-columns: 1fr; }
}
</style>
