<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const currencies = ref([])
const loading = ref(true)

const showModal = ref(false)
const editingId = ref(null)
const form = ref({ code: '', name: '', symbol: '', rateToBase: 1, baseCurrency: false, enabled: true, sortOrder: 0 })

// Converter
const convertFrom = ref('')
const convertTo = ref('')
const convertAmount = ref(100)
const convertResult = ref(null)

const enabledCurrencies = computed(() => currencies.value.filter(c => c.enabled))
const baseCurrency = computed(() => currencies.value.find(c => c.baseCurrency))

async function load() {
  loading.value = true
  try { currencies.value = (await api.getAllCurrencies()).data } catch (e) {
    try { currencies.value = (await api.getCurrencies()).data } catch (e2) { console.error(e2) }
  }
  finally { loading.value = false }
}

function openCreate() {
  editingId.value = null
  form.value = { code: '', name: '', symbol: '', rateToBase: 1, baseCurrency: false, enabled: true, sortOrder: 0 }
  showModal.value = true
}

function openEdit(c) {
  editingId.value = c.id
  form.value = { code: c.code, name: c.name, symbol: c.symbol, rateToBase: c.rateToBase, baseCurrency: c.baseCurrency, enabled: c.enabled, sortOrder: c.sortOrder }
  showModal.value = true
}

async function save() {
  try {
    if (editingId.value) await api.updateCurrency(editingId.value, form.value)
    else await api.createCurrency(form.value)
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteCurrency(id); await load() } catch (e) { console.error(e) }
}

async function initCurrencies() {
  try { await api.initCurrencies(); await load() } catch (e) { console.error(e) }
}

async function doConvert() {
  if (!convertFrom.value || !convertTo.value || !convertAmount.value) return
  try { convertResult.value = (await api.convertCurrency(convertFrom.value, convertTo.value, convertAmount.value)).data }
  catch (e) { console.error(e); convertResult.value = null }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('currency.title') }}</h2>
      <div class="header-actions">
        <button class="btn btn-secondary" @click="initCurrencies">{{ $t('currency.initCurrencies') }}</button>
        <button class="btn btn-primary" @click="openCreate">{{ $t('currency.newCurrency') }}</button>
      </div>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <!-- Converter -->
    <div class="card converter-card" v-if="enabledCurrencies.length >= 2">
      <h3>{{ $t('currency.converter') }}</h3>
      <div class="convert-row">
        <input v-model.number="convertAmount" type="number" class="form-control convert-input" />
        <select v-model="convertFrom" class="form-control convert-select">
          <option v-for="c in enabledCurrencies" :key="c.code" :value="c.code">{{ c.symbol }} {{ c.code }}</option>
        </select>
        <span class="convert-arrow">→</span>
        <select v-model="convertTo" class="form-control convert-select">
          <option v-for="c in enabledCurrencies" :key="c.code" :value="c.code">{{ c.symbol }} {{ c.code }}</option>
        </select>
        <button class="btn btn-primary" @click="doConvert">{{ $t('currency.convert') }}</button>
      </div>
      <div v-if="convertResult" class="convert-result">
        <span class="result-amount">{{ convertResult.converted }}</span>
        <span class="result-info">{{ convertResult.from }} → {{ convertResult.to }} | {{ $t('currency.rate') }}: {{ convertResult.rate }}</span>
      </div>
    </div>

    <!-- Currency Table -->
    <div class="card" style="margin-top:16px" v-if="currencies.length">
      <h3>{{ $t('currency.currencies') }} ({{ currencies.length }})</h3>
      <table class="data-table">
        <thead><tr>
          <th>{{ $t('currency.code') }}</th>
          <th>{{ $t('common.name') }}</th>
          <th>{{ $t('currency.symbol') }}</th>
          <th>{{ $t('currency.rateToBase') }}</th>
          <th>{{ $t('currency.base') }}</th>
          <th>{{ $t('common.status') }}</th>
          <th>{{ $t('common.actions') }}</th>
        </tr></thead>
        <tbody>
          <tr v-for="c in currencies" :key="c.id" :class="{ 'row-disabled': !c.enabled }">
            <td><strong class="mono">{{ c.code }}</strong></td>
            <td>{{ c.name }}</td>
            <td class="symbol-cell">{{ c.symbol }}</td>
            <td class="mono">{{ c.rateToBase }}</td>
            <td><span v-if="c.baseCurrency" class="base-badge">★ {{ $t('currency.baseCurrency') }}</span></td>
            <td><span class="enable-dot" :style="{ background: c.enabled ? '#10b981' : '#64748b' }"></span> {{ c.enabled ? $t('common.enabled') : $t('common.disabled') }}</td>
            <td>
              <button class="btn btn-secondary btn-sm" @click="openEdit(c)">{{ $t('common.edit') }}</button>
              <button class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ editingId ? $t('currency.editCurrency') : $t('currency.newCurrencyTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-row">
              <div class="form-group"><label>{{ $t('currency.code') }} * (ISO 4217)</label><input v-model="form.code" class="form-control" maxlength="3" required :disabled="!!editingId" /></div>
              <div class="form-group"><label>{{ $t('currency.symbol') }}</label><input v-model="form.symbol" class="form-control" /></div>
            </div>
            <div class="form-group"><label>{{ $t('common.name') }}</label><input v-model="form.name" class="form-control" /></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('currency.rateToBase') }}</label><input v-model.number="form.rateToBase" class="form-control" type="number" step="0.000001" /></div>
              <div class="form-group"><label>{{ $t('currency.sortOrder') }}</label><input v-model.number="form.sortOrder" class="form-control" type="number" /></div>
            </div>
            <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.baseCurrency" /> {{ $t('currency.setAsBase') }}</label></div>
            <div class="form-group"><label class="checkbox-label"><input type="checkbox" v-model="form.enabled" /> {{ $t('common.enabled') }}</label></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-actions { display: flex; gap: 8px; }
.converter-card h3 { margin-bottom: 12px; }
.convert-row { display: flex; gap: 10px; align-items: center; flex-wrap: wrap; }
.convert-input { max-width: 120px; }
.convert-select { max-width: 130px; }
.convert-arrow { font-size: 1.2rem; color: #64748b; }
.convert-result { margin-top: 14px; padding: 12px 16px; background: rgba(16, 185, 129, 0.08); border-radius: 8px; }
.result-amount { font-size: 1.4rem; font-weight: 800; color: #10b981; margin-right: 12px; }
.result-info { font-size: 0.82rem; color: #94a3b8; }
.mono { font-family: monospace; }
.symbol-cell { font-size: 1.1rem; }
.base-badge { background: rgba(245, 158, 11, 0.15); color: #f59e0b; padding: 2px 10px; border-radius: 8px; font-size: 0.75rem; font-weight: 700; }
.enable-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; margin-right: 4px; }
.row-disabled { opacity: 0.5; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 500px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
