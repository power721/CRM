<script setup>
import { ref, computed, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t, locale } = useI18n()

const deals = ref([])
const loading = ref(true)
const draggingDeal = ref(null)
const dragOverStage = ref(null)

const stages = ['QUALIFICATION', 'PROPOSAL', 'NEGOTIATION', 'CLOSED_WON', 'CLOSED_LOST']

const stageColors = {
  QUALIFICATION: '#3b82f6',
  PROPOSAL: '#8b5cf6',
  NEGOTIATION: '#f59e0b',
  CLOSED_WON: '#10b981',
  CLOSED_LOST: '#ef4444',
}

function dealsByStage(stage) {
  return deals.value.filter(d => d.stage === stage)
}

function stageTotal(stage) {
  return dealsByStage(stage).reduce((sum, d) => sum + (d.amount || 0), 0)
}

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD', maximumFractionDigits: 0 }).format(val || 0)
}

async function load() {
  loading.value = true
  try {
    const res = await api.getDeals()
    deals.value = res.data
  } catch (e) {
    console.error('Failed to load deals', e)
  } finally {
    loading.value = false
  }
}

function onDragStart(deal, event) {
  draggingDeal.value = deal
  event.dataTransfer.effectAllowed = 'move'
  event.dataTransfer.setData('text/plain', deal.id)
}

function onDragOver(stage, event) {
  event.preventDefault()
  event.dataTransfer.dropEffect = 'move'
  dragOverStage.value = stage
}

function onDragLeave(stage) {
  if (dragOverStage.value === stage) {
    dragOverStage.value = null
  }
}

async function onDrop(stage, event) {
  event.preventDefault()
  dragOverStage.value = null
  const deal = draggingDeal.value
  if (!deal || deal.stage === stage) {
    draggingDeal.value = null
    return
  }
  const oldStage = deal.stage
  deal.stage = stage
  try {
    await api.updateDealStage(deal.id, stage)
  } catch (e) {
    deal.stage = oldStage
    console.error('Failed to update stage', e)
  }
  draggingDeal.value = null
}

function onDragEnd() {
  draggingDeal.value = null
  dragOverStage.value = null
}

const totalValue = computed(() => deals.value.reduce((s, d) => s + (d.amount || 0), 0))
const wonValue = computed(() => dealsByStage('CLOSED_WON').reduce((s, d) => s + (d.amount || 0), 0))
const openDeals = computed(() => deals.value.filter(d => !d.stage?.startsWith('CLOSED_')).length)

onMounted(load)
</script>

<template>
  <div class="pipeline-page">
    <div class="page-header">
      <h2>{{ $t('pipeline.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/deals/new" class="btn btn-primary">{{ $t('deals.newDeal') }}</router-link>
    </div>

    <div class="pipeline-stats">
      <div class="stat-card">
        <div class="stat-value">{{ deals.length }}</div>
        <div class="stat-label">{{ $t('pipeline.totalDeals') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ openDeals }}</div>
        <div class="stat-label">{{ $t('pipeline.openDeals') }}</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">{{ formatCurrency(totalValue) }}</div>
        <div class="stat-label">{{ $t('pipeline.totalValue') }}</div>
      </div>
      <div class="stat-card stat-won">
        <div class="stat-value">{{ formatCurrency(wonValue) }}</div>
        <div class="stat-label">{{ $t('pipeline.wonValue') }}</div>
      </div>
    </div>

    <div v-if="loading" class="loading">Loading...</div>

    <div v-else class="kanban-board">
      <div
        v-for="stage in stages"
        :key="stage"
        class="kanban-column"
        :class="{ 'drag-over': dragOverStage === stage }"
        @dragover="onDragOver(stage, $event)"
        @dragleave="onDragLeave(stage)"
        @drop="onDrop(stage, $event)"
      >
        <div class="column-header" :style="{ borderTopColor: stageColors[stage] }">
          <span class="column-title">{{ $t('deals.stages.' + stage) }}</span>
          <span class="column-count">{{ dealsByStage(stage).length }}</span>
        </div>
        <div class="column-total">{{ formatCurrency(stageTotal(stage)) }}</div>
        <div class="column-body">
          <div
            v-for="deal in dealsByStage(stage)"
            :key="deal.id"
            class="kanban-card"
            :class="{ dragging: draggingDeal?.id === deal.id }"
            draggable="true"
            @dragstart="onDragStart(deal, $event)"
            @dragend="onDragEnd"
          >
            <div class="card-title">{{ deal.title }}</div>
            <div class="card-amount">{{ formatCurrency(deal.amount) }}</div>
            <div class="card-prob" v-if="deal.probability != null"><span class="prob-bar" :style="{ width: deal.probability + '%' }"></span>{{ deal.probability }}%</div>
            <div class="card-customer" v-if="deal.customer">{{ deal.customer.name }}</div>
            <div class="card-date" v-if="deal.expectedCloseDate">{{ deal.expectedCloseDate }}</div>
            <div class="card-actions">
              <router-link :to="`/deals/${deal.id}/edit`" class="card-link">{{ $t('common.edit') }}</router-link>
            </div>
          </div>
          <div v-if="!dealsByStage(stage).length" class="column-empty">
            {{ $t('pipeline.empty') }}
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pipeline-page {
  max-width: 100%;
  overflow-x: auto;
}

.pipeline-stats {
  display: flex;
  gap: 16px;
  margin-bottom: 24px;
  flex-wrap: wrap;
}

.stat-card {
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 16px 24px;
  min-width: 150px;
  flex: 1;
}

.stat-value {
  font-size: 1.5rem;
  font-weight: 700;
  color: #f1f5f9;
}

.stat-label {
  font-size: 0.85rem;
  color: #94a3b8;
  margin-top: 4px;
}

.stat-won .stat-value {
  color: #10b981;
}

.kanban-board {
  display: flex;
  gap: 16px;
  min-height: 500px;
  padding-bottom: 16px;
}

.kanban-column {
  flex: 1;
  min-width: 220px;
  max-width: 300px;
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  display: flex;
  flex-direction: column;
  transition: box-shadow 0.2s, background 0.2s;
}

.kanban-column.drag-over {
  box-shadow: 0 0 0 2px #3b82f6;
  background: rgba(59, 130, 246, 0.05);
}

.column-header {
  padding: 12px 16px 8px;
  border-top: 3px solid #3b82f6;
  border-radius: 8px 8px 0 0;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.column-title {
  font-weight: 600;
  font-size: 0.9rem;
  color: #f1f5f9;
}

.column-count {
  background: rgba(255, 255, 255, 0.1);
  color: #94a3b8;
  font-size: 0.75rem;
  padding: 2px 8px;
  border-radius: 10px;
  font-weight: 600;
}

.column-total {
  padding: 0 16px 8px;
  font-size: 0.8rem;
  color: #64748b;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.column-body {
  flex: 1;
  padding: 8px;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.kanban-card {
  background: var(--bg, #0f172a);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 6px;
  padding: 12px;
  cursor: grab;
  transition: transform 0.15s, box-shadow 0.15s, opacity 0.15s;
}

.kanban-card:hover {
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.3);
  transform: translateY(-1px);
}

.kanban-card.dragging {
  opacity: 0.4;
  transform: rotate(2deg);
}

.kanban-card:active {
  cursor: grabbing;
}

.card-title {
  font-weight: 600;
  font-size: 0.9rem;
  color: #f1f5f9;
  margin-bottom: 4px;
}

.card-amount {
  font-size: 1rem;
  font-weight: 700;
  color: #3b82f6;
  margin-bottom: 4px;
}

.card-customer {
  font-size: 0.8rem;
  color: #94a3b8;
}

.card-prob {
  font-size: 0.75rem;
  color: #94a3b8;
  margin-bottom: 4px;
  position: relative;
  background: rgba(255,255,255,0.06);
  border-radius: 4px;
  padding: 2px 6px;
  overflow: hidden;
}
.prob-bar {
  position: absolute; left: 0; top: 0; bottom: 0;
  background: rgba(59, 130, 246, 0.15);
  border-radius: 4px;
}

.card-date {
  font-size: 0.75rem;
  color: #64748b;
  margin-top: 4px;
}

.card-actions {
  margin-top: 8px;
  display: flex;
  gap: 8px;
}

.card-link {
  font-size: 0.75rem;
  color: #3b82f6;
  text-decoration: none;
}

.card-link:hover {
  text-decoration: underline;
}

.column-empty {
  color: #475569;
  font-size: 0.8rem;
  text-align: center;
  padding: 24px 8px;
}

.loading {
  text-align: center;
  color: #94a3b8;
  padding: 48px;
}

@media (max-width: 768px) {
  .pipeline-stats {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 10px;
  }
  .stat-card {
    min-width: 0;
    padding: 12px 14px;
  }
  .stat-value { font-size: 1.15rem; }
  .stat-label { font-size: 0.75rem; }

  .kanban-board {
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
    padding-bottom: 12px;
    min-height: 400px;
  }
  .kanban-column {
    min-width: 200px;
    max-width: 240px;
    flex-shrink: 0;
  }
  .card-title { font-size: 0.82rem; }
  .card-amount { font-size: 0.9rem; }
  .column-title { font-size: 0.82rem; }
}
</style>
