<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const data = ref(null)
const summary = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const [dashRes, sumRes] = await Promise.all([api.getDashboard(), api.getDashboardSummary()])
    data.value = dashRes.data
    summary.value = sumRes.data
  } catch (e) {
    console.error('Failed to load dashboard', e)
  } finally {
    loading.value = false
  }
})

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

function getMaxTrend() {
  if (!summary.value?.revenueTrend) return 1
  return Math.max(...summary.value.revenueTrend.map(m => Number(m.amount) || 0), 1)
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('dashboard.title') }}</h2>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.totalCustomers') }}</div>
          <div class="stat-value">{{ data.totalCustomers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.totalContacts') }}</div>
          <div class="stat-value">{{ data.totalContacts }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.openDeals') }}</div>
          <div class="stat-value">{{ data.openDeals }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.wonDeals') }}</div>
          <div class="stat-value" style="color:#10b981">{{ data.wonDeals }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.totalRevenue') }}</div>
          <div class="stat-value">{{ formatCurrency(data.totalRevenue) }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.pipelineValue') }}</div>
          <div class="stat-value" style="color:#8b5cf6">{{ formatCurrency(data.pipelineValue) }}</div>
        </div>
        <div class="stat-card" v-if="summary">
          <div class="stat-label">{{ $t('dashboard.winRate') }}</div>
          <div class="stat-value" style="color:#3b82f6">{{ summary.winRate }}%</div>
        </div>
        <div class="stat-card" v-if="summary">
          <div class="stat-label">{{ $t('dashboard.monthRevenue') }}</div>
          <div class="stat-value" style="color:#f59e0b">{{ formatCurrency(summary.monthRevenue) }}</div>
        </div>
        <div class="stat-card" v-if="summary">
          <div class="stat-label">{{ $t('dashboard.totalLeads') }}</div>
          <div class="stat-value">{{ summary.totalLeads }}</div>
        </div>
        <div class="stat-card" v-if="summary">
          <div class="stat-label">{{ $t('dashboard.openTickets') }}</div>
          <div class="stat-value" style="color:#f97316">{{ summary.openTickets }}</div>
        </div>
        <div class="stat-card" v-if="summary">
          <div class="stat-label">{{ $t('dashboard.satisfaction') }}</div>
          <div class="stat-value" style="color:#10b981">{{ summary.avgSatisfaction }} ★</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">{{ $t('dashboard.pendingActivities') }}</div>
          <div class="stat-value">{{ data.pendingActivities }}</div>
        </div>
      </div>

      <!-- Revenue Trend -->
      <div v-if="summary?.revenueTrend" class="card" style="margin-bottom:20px">
        <h3>{{ $t('dashboard.revenueTrend') }}</h3>
        <div class="trend-chart">
          <div v-for="m in summary.revenueTrend" :key="m.month" class="trend-col">
            <div class="trend-bar-wrap">
              <div class="trend-bar" :style="{ height: Math.max(5, Number(m.amount) / getMaxTrend() * 100) + '%' }">
                <span class="trend-val">{{ formatCurrency(m.amount) }}</span>
              </div>
            </div>
            <div class="trend-month">{{ m.month.slice(5) }}</div>
            <div class="trend-count">{{ m.count }}{{ $t('ranking.dealsUnit') }}</div>
          </div>
        </div>
      </div>

      <div class="dashboard-grid">
        <div class="card">
          <h3>{{ $t('dashboard.customersByStatus') }}</h3>
          <div class="chart-bars" v-if="data.customersByStatus">
            <div class="bar-item" v-for="(count, status) in data.customersByStatus" :key="status">
              <span class="bar-label">{{ status }}</span>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: Math.max(count * 20, 8) + '%' }" :class="'bar-' + status.toLowerCase()"></div>
              </div>
              <span class="bar-count">{{ count }}</span>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>{{ $t('dashboard.dealsByStage') }}</h3>
          <div class="chart-bars" v-if="data.dealsByStage">
            <div class="bar-item" v-for="(count, stage) in data.dealsByStage" :key="stage">
              <span class="bar-label">{{ stage.replace('_', ' ') }}</span>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: Math.max(count * 20, 8) + '%' }" :class="'bar-' + stage.toLowerCase()"></div>
              </div>
              <span class="bar-count">{{ count }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="card" style="margin-top: 24px">
        <h3>{{ $t('dashboard.recentActivities') }}</h3>
        <table class="data-table" v-if="data.recentActivities?.length">
          <thead>
            <tr>
              <th>{{ $t('dashboard.subject') }}</th>
              <th>{{ $t('common.type') }}</th>
              <th>{{ $t('common.customer') }}</th>
              <th>{{ $t('common.status') }}</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="a in data.recentActivities" :key="a.id">
              <td>{{ a.subject }}</td>
              <td><span class="badge">{{ a.type }}</span></td>
              <td>{{ a.customer?.name || '-' }}</td>
              <td>{{ a.completed ? '✅ ' + $t('common.done') : '⏳ ' + $t('common.pending') }}</td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>{{ $t('dashboard.noActivities') }}</p></div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #f1f5f9;
  margin-bottom: 16px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  width: 100px;
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748b;
  text-transform: capitalize;
}

.bar-track {
  flex: 1;
  height: 24px;
  background: rgba(255,255,255,0.04);
  border-radius: 6px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 6px;
  transition: width 0.5s ease;
}

.bar-count {
  font-weight: 700;
  font-size: 0.9rem;
  color: #f1f5f9;
  width: 30px;
  text-align: right;
}

.bar-lead { background: #3b82f6; }
.bar-prospect { background: #f59e0b; }
.bar-opportunity { background: #8b5cf6; }
.bar-customer { background: #10b981; }
.bar-repeat { background: #22c55e; }
.bar-inactive { background: #94a3b8; }
.bar-qualification { background: #3b82f6; }
.bar-proposal { background: #f59e0b; }
.bar-negotiation { background: #8b5cf6; }
.bar-closed_won { background: #10b981; }
.bar-closed_lost { background: #ef4444; }

.trend-chart { display: flex; gap: 12px; align-items: flex-end; height: 180px; padding-top: 16px; }
.trend-col { flex: 1; display: flex; flex-direction: column; align-items: center; }
.trend-bar-wrap { flex: 1; width: 100%; display: flex; align-items: flex-end; justify-content: center; }
.trend-bar { width: 100%; max-width: 60px; background: linear-gradient(180deg, #3b82f6, #6366f1); border-radius: 6px 6px 0 0; display: flex; align-items: flex-start; justify-content: center; min-height: 8px; transition: height 0.5s ease; }
.trend-val { font-size: 0.62rem; font-weight: 700; color: #fff; padding: 4px 0; white-space: nowrap; }
.trend-month { font-size: 0.78rem; color: #94a3b8; margin-top: 6px; }
.trend-count { font-size: 0.7rem; color: #64748b; }

@media (max-width: 768px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
    gap: 16px;
  }
  .bar-label {
    width: 70px;
    font-size: 0.7rem;
  }
  .bar-track {
    height: 20px;
  }
  .bar-count {
    font-size: 0.8rem;
    width: 24px;
  }
  h3 {
    font-size: 1rem;
  }
}
</style>
