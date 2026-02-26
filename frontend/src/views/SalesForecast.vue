<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const forecast = ref(null)
const loading = ref(true)

const stageColors = {
  QUALIFICATION: '#3b82f6',
  PROPOSAL: '#8b5cf6',
  NEGOTIATION: '#f59e0b',
}

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

function barWidth(val, max) {
  if (!max || max === 0) return '0%'
  return Math.min(100, (val / max) * 100) + '%'
}

async function load() {
  loading.value = true
  try {
    const res = await api.getSalesForecast()
    forecast.value = res.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('forecast.title') }}</h2>
    </div>

    <div v-if="loading" class="loading">Loading...</div>

    <div v-else-if="forecast">
      <!-- Summary Stats -->
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-value">{{ formatCurrency(forecast.totalPipeline) }}</div>
          <div class="stat-label">{{ $t('forecast.totalPipeline') }}</div>
        </div>
        <div class="stat-card stat-highlight">
          <div class="stat-value">{{ formatCurrency(forecast.weightedPipeline) }}</div>
          <div class="stat-label">{{ $t('forecast.weightedPipeline') }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ forecast.openDeals }}</div>
          <div class="stat-label">{{ $t('forecast.openDeals') }}</div>
        </div>
        <div class="stat-card stat-won">
          <div class="stat-value">{{ forecast.historicalWinRate }}%</div>
          <div class="stat-label">{{ $t('forecast.winRate') }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ formatCurrency(forecast.totalWon) }}</div>
          <div class="stat-label">{{ $t('forecast.totalWon') }} ({{ forecast.wonCount }})</div>
        </div>
      </div>

      <!-- Forecast by Stage -->
      <div class="section-card">
        <h3>{{ $t('forecast.byStage') }}</h3>
        <div class="stage-list">
          <div v-for="stage in ['QUALIFICATION', 'PROPOSAL', 'NEGOTIATION']" :key="stage" class="stage-row">
            <div class="stage-info">
              <span class="stage-dot" :style="{ background: stageColors[stage] }"></span>
              <span class="stage-name">{{ $t('deals.stages.' + stage) }}</span>
              <span class="stage-count">({{ forecast.countByStage[stage] || 0 }})</span>
            </div>
            <div class="stage-bars">
              <div class="bar-row">
                <span class="bar-label">{{ $t('forecast.pipeline') }}</span>
                <div class="bar-track">
                  <div class="bar-fill" :style="{ width: barWidth(forecast.forecastByStage[stage], forecast.totalPipeline), background: stageColors[stage] }"></div>
                </div>
                <span class="bar-value">{{ formatCurrency(forecast.forecastByStage[stage]) }}</span>
              </div>
              <div class="bar-row">
                <span class="bar-label">{{ $t('forecast.weighted') }}</span>
                <div class="bar-track">
                  <div class="bar-fill" :style="{ width: barWidth(forecast.weightedByStage[stage], forecast.weightedPipeline), background: stageColors[stage], opacity: 0.6 }"></div>
                </div>
                <span class="bar-value">{{ formatCurrency(forecast.weightedByStage[stage]) }}</span>
              </div>
            </div>
          </div>
        </div>
      </div>

      <!-- Monthly Forecast -->
      <div class="section-card">
        <h3>{{ $t('forecast.monthlyForecast') }}</h3>
        <div class="monthly-grid">
          <div v-for="(amount, month) in forecast.monthlyForecast" :key="month" class="month-card">
            <div class="month-label">{{ month }}</div>
            <div class="month-pipeline">
              <span class="month-key">{{ $t('forecast.pipeline') }}:</span>
              {{ formatCurrency(amount) }}
            </div>
            <div class="month-weighted">
              <span class="month-key">{{ $t('forecast.weighted') }}:</span>
              {{ formatCurrency(forecast.monthlyWeighted[month]) }}
            </div>
            <div class="month-bar-track">
              <div class="month-bar-fill" :style="{ width: barWidth(forecast.monthlyWeighted[month], forecast.weightedPipeline) }"></div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.loading { text-align: center; color: #94a3b8; padding: 48px; }

.stats-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr));
  gap: 12px; margin-bottom: 24px;
}
.stat-card {
  background: var(--card-bg, #1e293b); border-radius: 10px; padding: 18px 22px;
}
.stat-value { font-size: 1.4rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.82rem; color: #94a3b8; margin-top: 4px; }
.stat-highlight .stat-value { color: #38bdf8; }
.stat-won .stat-value { color: #10b981; }

.section-card {
  background: var(--card-bg, #1e293b); border-radius: 10px; padding: 20px 24px; margin-bottom: 20px;
}
.section-card h3 { margin: 0 0 16px; font-size: 1.05rem; color: #e2e8f0; }

.stage-list { display: flex; flex-direction: column; gap: 16px; }
.stage-row { display: flex; gap: 16px; align-items: flex-start; }
.stage-info { min-width: 160px; display: flex; align-items: center; gap: 8px; }
.stage-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.stage-name { font-weight: 600; color: #e2e8f0; font-size: 0.9rem; }
.stage-count { color: #64748b; font-size: 0.8rem; }
.stage-bars { flex: 1; display: flex; flex-direction: column; gap: 6px; }
.bar-row { display: flex; align-items: center; gap: 10px; }
.bar-label { min-width: 70px; font-size: 0.78rem; color: #64748b; }
.bar-track { flex: 1; height: 14px; background: rgba(255,255,255,0.05); border-radius: 7px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 7px; transition: width 0.5s ease; min-width: 2px; }
.bar-value { min-width: 100px; text-align: right; font-size: 0.85rem; color: #e2e8f0; font-weight: 600; }

.monthly-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px;
}
.month-card {
  background: rgba(255,255,255,0.03); border: 1px solid #334155;
  border-radius: 8px; padding: 14px 16px;
}
.month-label { font-weight: 700; color: #e2e8f0; font-size: 0.95rem; margin-bottom: 8px; }
.month-pipeline { font-size: 0.85rem; color: #94a3b8; margin-bottom: 2px; }
.month-weighted { font-size: 0.85rem; color: #38bdf8; margin-bottom: 6px; }
.month-key { color: #64748b; }
.month-bar-track { height: 6px; background: rgba(255,255,255,0.06); border-radius: 3px; overflow: hidden; }
.month-bar-fill { height: 100%; background: #38bdf8; border-radius: 3px; transition: width 0.5s ease; }

@media (max-width: 768px) {
  .stage-row { flex-direction: column; gap: 8px; }
  .stage-info { min-width: unset; }
  .bar-value { min-width: 80px; font-size: 0.78rem; }
}
</style>
