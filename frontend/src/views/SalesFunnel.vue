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

const stageColors = ['#3b82f6', '#8b5cf6', '#f59e0b', '#10b981']

onMounted(async () => {
  try { data.value = (await api.getSalesFunnel()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
})
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('funnel.title') }}</h2></div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card"><div class="stat-value">{{ data.totalDeals }}</div><div class="stat-label">{{ $t('funnel.totalDeals') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ data.totalWon }}</div><div class="stat-label">{{ $t('funnel.won') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ data.totalLost }}</div><div class="stat-label">{{ $t('funnel.lost') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ data.winRate }}%</div><div class="stat-label">{{ $t('funnel.winRate') }}</div></div>
      </div>

      <!-- Funnel Visualization -->
      <div class="card">
        <h3>{{ $t('funnel.funnelChart') }}</h3>
        <div class="funnel-container" v-if="data.stages?.length">
          <div v-for="(stage, i) in data.stages" :key="stage.stage" class="funnel-row">
            <div class="funnel-label">
              <strong>{{ $t('funnel.stages.' + stage.stage) }}</strong>
              <span class="funnel-meta">{{ stage.count }} {{ $t('funnel.deals') }} · {{ formatCurrency(stage.value) }}</span>
            </div>
            <div class="funnel-bar-track">
              <div class="funnel-bar" :style="{ width: stage.percentage + '%', background: stageColors[i] || '#6b7280' }">
                <span class="funnel-pct">{{ stage.percentage }}%</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Conversion Rates -->
      <div class="card-grid">
        <div class="card">
          <h3>{{ $t('funnel.stageConversions') }}</h3>
          <div v-if="data.conversions?.length" class="conversion-list">
            <div v-for="c in data.conversions" :key="c.from" class="conversion-item">
              <div class="conversion-flow">
                <span class="stage-tag">{{ $t('funnel.stages.' + c.from) }}</span>
                <span class="arrow">→</span>
                <span class="stage-tag">{{ $t('funnel.stages.' + c.to) }}</span>
              </div>
              <div class="conversion-rate-bar">
                <div class="conversion-fill" :style="{ width: c.rate + '%' }"></div>
                <span class="conversion-value">{{ c.rate }}%</span>
              </div>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>{{ $t('funnel.avgCycleTime') }}</h3>
          <div v-if="data.avgCycleDays" class="cycle-list">
            <div v-for="(days, stage) in data.avgCycleDays" :key="stage" class="cycle-item">
              <span class="cycle-stage">{{ $t('funnel.stages.' + stage) }}</span>
              <span class="cycle-days">{{ days }} {{ $t('funnel.days') }}</span>
            </div>
          </div>
          <div v-else class="empty-state"><p>{{ $t('common.noData') }}</p></div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.5rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.card-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 16px; }
.funnel-container { display: flex; flex-direction: column; gap: 12px; }
.funnel-row { display: flex; align-items: center; gap: 16px; }
.funnel-label { min-width: 180px; }
.funnel-label strong { display: block; color: #f1f5f9; font-size: 0.88rem; }
.funnel-meta { font-size: 0.75rem; color: #64748b; }
.funnel-bar-track { flex: 1; height: 36px; background: rgba(255,255,255,0.04); border-radius: 6px; overflow: hidden; position: relative; }
.funnel-bar { height: 100%; border-radius: 6px; display: flex; align-items: center; justify-content: flex-end; padding-right: 12px; min-width: 40px; transition: width 0.6s ease; }
.funnel-pct { color: #fff; font-weight: 700; font-size: 0.82rem; }
.conversion-list { display: flex; flex-direction: column; gap: 14px; }
.conversion-item { display: flex; flex-direction: column; gap: 6px; }
.conversion-flow { display: flex; align-items: center; gap: 8px; }
.stage-tag { background: rgba(99, 102, 241, 0.15); color: #818cf8; padding: 2px 10px; border-radius: 10px; font-size: 0.75rem; font-weight: 600; }
.arrow { color: #475569; font-size: 1rem; }
.conversion-rate-bar { height: 22px; background: rgba(255,255,255,0.04); border-radius: 6px; overflow: hidden; position: relative; }
.conversion-fill { height: 100%; background: linear-gradient(90deg, #6366f1, #8b5cf6); border-radius: 6px; }
.conversion-value { position: absolute; right: 8px; top: 2px; font-size: 0.78rem; font-weight: 700; color: #f1f5f9; }
.cycle-list { display: flex; flex-direction: column; gap: 10px; }
.cycle-item { display: flex; justify-content: space-between; padding: 8px 12px; background: rgba(255,255,255,0.03); border-radius: 6px; }
.cycle-stage { font-size: 0.85rem; color: #cbd5e1; }
.cycle-days { font-size: 0.85rem; font-weight: 700; color: #f59e0b; }
@media (max-width: 768px) { .card-grid { grid-template-columns: 1fr; } .funnel-label { min-width: 120px; } }
</style>
