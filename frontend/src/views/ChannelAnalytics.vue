<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t, locale } = useI18n()
const data = ref(null)
const loading = ref(true)

const channelColors = {
  WEBSITE: '#3b82f6', ADVERTISING: '#8b5cf6', REFERRAL: '#10b981',
  IMPORT: '#f59e0b', SOCIAL_MEDIA: '#ec4899', EXHIBITION: '#06b6d4',
  COLD_CALL: '#f97316', API: '#6366f1', FORM: '#14b8a6', OTHER: '#6b7280'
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

function maxVal(obj) {
  if (!obj) return 1
  const vals = Object.values(obj)
  return vals.length ? Math.max(...vals, 1) : 1
}

async function load() {
  loading.value = true
  try { data.value = (await api.getChannelAnalytics()).data } catch (e) { console.error(e) }
  finally { loading.value = false }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('channelAnalytics.title') }}</h2>
    </div>

    <div v-if="loading" class="loading">Loading...</div>

    <div v-else-if="data">
      <!-- Campaign Summary -->
      <div class="stats-grid">
        <div class="stat-card"><div class="stat-value">{{ data.totalCampaigns }}</div><div class="stat-label">{{ $t('channelAnalytics.totalCampaigns') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ data.activeCampaigns }}</div><div class="stat-label">{{ $t('channelAnalytics.activeCampaigns') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ data.totalSent }}</div><div class="stat-label">{{ $t('channelAnalytics.totalSent') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ data.openRate }}%</div><div class="stat-label">{{ $t('channelAnalytics.openRate') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ data.clickRate }}%</div><div class="stat-label">{{ $t('channelAnalytics.clickRate') }}</div></div>
        <div class="stat-card"><div class="stat-value" style="color:#f59e0b">{{ data.convertRate }}%</div><div class="stat-label">{{ $t('channelAnalytics.convertRate') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ formatCurrency(data.totalBudget) }}</div><div class="stat-label">{{ $t('channelAnalytics.totalBudget') }}</div></div>
        <div class="stat-card"><div class="stat-value">{{ formatCurrency(data.totalCost) }}</div><div class="stat-label">{{ $t('channelAnalytics.totalCost') }}</div></div>
      </div>

      <!-- Leads by Channel -->
      <div class="section-card">
        <h3>{{ $t('channelAnalytics.leadsByChannel') }} ({{ data.totalLeads }})</h3>
        <div class="channel-list">
          <div v-for="(count, ch) in data.leadsByChannel" :key="ch" class="channel-row">
            <div class="channel-info">
              <span class="channel-dot" :style="{ background: channelColors[ch] || '#6b7280' }"></span>
              <span class="channel-name">{{ $t('leads.sources.' + ch) }}</span>
            </div>
            <div class="bar-area">
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: barWidth(count, maxVal(data.leadsByChannel)), background: channelColors[ch] || '#6b7280' }"></div>
              </div>
              <span class="bar-value">{{ count }}</span>
            </div>
            <div class="converted-info">
              <span class="conv-label">{{ $t('channelAnalytics.converted') }}:</span>
              <span class="conv-value">{{ data.convertedByChannel[ch] || 0 }}</span>
              <span class="conv-rate" v-if="count > 0">({{ ((data.convertedByChannel[ch] || 0) / count * 100).toFixed(1) }}%)</span>
            </div>
          </div>
          <div v-if="!Object.keys(data.leadsByChannel || {}).length" class="empty-hint">{{ $t('channelAnalytics.noData') }}</div>
        </div>
      </div>

      <!-- Customers by Source -->
      <div class="section-card">
        <h3>{{ $t('channelAnalytics.customersBySource') }} ({{ data.totalCustomers }})</h3>
        <div class="channel-list">
          <div v-for="(count, src) in data.customersBySource" :key="src" class="channel-row">
            <div class="channel-info">
              <span class="channel-dot" :style="{ background: channelColors[src] || '#6b7280' }"></span>
              <span class="channel-name">{{ $t('leads.sources.' + src) }}</span>
            </div>
            <div class="bar-area">
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: barWidth(count, maxVal(data.customersBySource)), background: channelColors[src] || '#6b7280' }"></div>
              </div>
              <span class="bar-value">{{ count }}</span>
            </div>
          </div>
          <div v-if="!Object.keys(data.customersBySource || {}).length" class="empty-hint">{{ $t('channelAnalytics.noData') }}</div>
        </div>
      </div>

      <!-- Campaigns by Type -->
      <div class="section-card" v-if="Object.keys(data.campaignsByType || {}).length">
        <h3>{{ $t('channelAnalytics.campaignsByType') }}</h3>
        <div class="type-chips">
          <div v-for="(count, tp) in data.campaignsByType" :key="tp" class="type-chip">
            <span class="type-icon">{{ tp === 'EMAIL' ? '✉️' : tp === 'SMS' ? '📱' : '📢' }}</span>
            {{ $t('campaign.types.' + tp) }}: <strong>{{ count }}</strong>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.loading { text-align: center; color: #94a3b8; padding: 48px; }

.stats-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(160px, 1fr));
  gap: 10px; margin-bottom: 20px;
}
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.3rem; font-weight: 700; color: #f1f5f9; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }

.section-card {
  background: var(--card-bg, #1e293b); border-radius: 10px; padding: 20px 24px; margin-bottom: 16px;
}
.section-card h3 { margin: 0 0 14px; font-size: 1rem; color: #e2e8f0; }

.channel-list { display: flex; flex-direction: column; gap: 10px; }
.channel-row { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; }
.channel-info { min-width: 130px; display: flex; align-items: center; gap: 8px; }
.channel-dot { width: 10px; height: 10px; border-radius: 50%; flex-shrink: 0; }
.channel-name { font-weight: 500; color: #e2e8f0; font-size: 0.88rem; }
.bar-area { flex: 1; display: flex; align-items: center; gap: 8px; min-width: 150px; }
.bar-track { flex: 1; height: 16px; background: rgba(255,255,255,0.05); border-radius: 8px; overflow: hidden; }
.bar-fill { height: 100%; border-radius: 8px; transition: width 0.5s ease; min-width: 2px; }
.bar-value { min-width: 36px; text-align: right; font-weight: 700; color: #e2e8f0; font-size: 0.9rem; }
.converted-info { display: flex; align-items: center; gap: 4px; font-size: 0.8rem; min-width: 120px; }
.conv-label { color: #64748b; }
.conv-value { color: #10b981; font-weight: 600; }
.conv-rate { color: #64748b; }
.empty-hint { color: #475569; text-align: center; padding: 16px; }

.type-chips { display: flex; gap: 12px; flex-wrap: wrap; }
.type-chip {
  background: rgba(255,255,255,0.05); border: 1px solid #334155;
  border-radius: 8px; padding: 10px 16px; font-size: 0.9rem; color: #e2e8f0;
}
.type-icon { margin-right: 4px; }

@media (max-width: 768px) {
  .channel-row { flex-direction: column; align-items: flex-start; gap: 4px; }
  .channel-info { min-width: unset; }
  .bar-area { min-width: unset; width: 100%; }
  .converted-info { min-width: unset; }
}
</style>
