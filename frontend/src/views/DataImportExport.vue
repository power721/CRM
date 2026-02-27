<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const entities = ['customers', 'contacts', 'deals', 'products']
const selectedEntity = ref('customers')
const importFile = ref(null)
const importing = ref(false)
const importResult = ref(null)
const exportLoading = ref('')

async function exportCsv() {
  exportLoading.value = 'csv'
  try {
    const res = await api.exportCsv(selectedEntity.value)
    downloadBlob(res.data, selectedEntity.value + '.csv', 'text/csv')
  } catch (e) { console.error(e); alert(t('importExport.exportFailed')) }
  finally { exportLoading.value = '' }
}

async function exportExcel() {
  exportLoading.value = 'excel'
  try {
    const res = await api.exportExcel(selectedEntity.value)
    downloadBlob(res.data, selectedEntity.value + '.xlsx', 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet')
  } catch (e) { console.error(e); alert(t('importExport.exportFailed')) }
  finally { exportLoading.value = '' }
}

function downloadBlob(data, filename, type) {
  const blob = new Blob([data], { type })
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url; a.download = filename; a.click()
  URL.revokeObjectURL(url)
}

function onFileChange(e) {
  importFile.value = e.target.files[0]
  importResult.value = null
}

async function doImport() {
  if (!importFile.value) return
  importing.value = true; importResult.value = null
  try {
    const res = await api.importData(selectedEntity.value, importFile.value)
    importResult.value = { success: true, count: res.data.imported }
  } catch (e) {
    importResult.value = { success: false, error: e.response?.data?.error || e.message }
  } finally { importing.value = false }
}
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('importExport.title') }}</h2></div>

    <!-- Entity Selector -->
    <div class="card">
      <div class="form-group">
        <label>{{ $t('importExport.selectEntity') }}</label>
        <div class="entity-buttons">
          <button v-for="e in entities" :key="e" class="entity-btn" :class="{ active: selectedEntity === e }" @click="selectedEntity = e; importResult = null">
            {{ $t('importExport.entities.' + e) }}
          </button>
        </div>
      </div>
    </div>

    <div class="ie-grid">
      <!-- Export -->
      <div class="card">
        <h3>📤 {{ $t('importExport.export') }}</h3>
        <p class="hint">{{ $t('importExport.exportHint', { entity: $t('importExport.entities.' + selectedEntity) }) }}</p>
        <div class="export-buttons">
          <button class="btn btn-primary" @click="exportCsv" :disabled="exportLoading === 'csv'">
            {{ exportLoading === 'csv' ? $t('importExport.exporting') : $t('importExport.exportCsv') }}
          </button>
          <button class="btn btn-primary" @click="exportExcel" :disabled="exportLoading === 'excel'">
            {{ exportLoading === 'excel' ? $t('importExport.exporting') : $t('importExport.exportExcel') }}
          </button>
        </div>
      </div>

      <!-- Import -->
      <div class="card">
        <h3>📥 {{ $t('importExport.import') }}</h3>
        <p class="hint">{{ $t('importExport.importHint') }}</p>
        <div class="import-area">
          <input type="file" accept=".csv,.xlsx,.xls" @change="onFileChange" class="file-input" />
          <div v-if="importFile" class="file-info">
            <span>📄 {{ importFile.name }}</span>
            <span class="file-size">{{ (importFile.size / 1024).toFixed(1) }} KB</span>
          </div>
          <button class="btn btn-primary" @click="doImport" :disabled="!importFile || importing">
            {{ importing ? $t('importExport.importing') : $t('importExport.importBtn') }}
          </button>
        </div>
        <div v-if="importResult" class="import-result" :class="{ success: importResult.success, error: !importResult.success }">
          <template v-if="importResult.success">✅ {{ $t('importExport.importSuccess', { count: importResult.count }) }}</template>
          <template v-else>❌ {{ importResult.error }}</template>
        </div>
      </div>
    </div>

    <!-- Format Guide -->
    <div class="card" style="margin-top:16px">
      <h3>{{ $t('importExport.formatGuide') }}</h3>
      <div class="format-grid">
        <div class="format-item">
          <strong>CSV</strong>
          <p>{{ $t('importExport.csvDesc') }}</p>
        </div>
        <div class="format-item">
          <strong>Excel (.xlsx)</strong>
          <p>{{ $t('importExport.excelDesc') }}</p>
        </div>
      </div>
      <div class="tip">💡 {{ $t('importExport.tip') }}</div>
    </div>
  </div>
</template>

<style scoped>
.entity-buttons { display: flex; gap: 8px; flex-wrap: wrap; }
.entity-btn { padding: 8px 18px; border-radius: 8px; border: 1px solid rgba(255,255,255,0.1); background: transparent; color: #94a3b8; cursor: pointer; font-size: 0.88rem; transition: all 0.15s; }
.entity-btn:hover { border-color: #6366f1; color: #c7d2fe; }
.entity-btn.active { background: rgba(99, 102, 241, 0.2); border-color: #6366f1; color: #c7d2fe; font-weight: 600; }
.ie-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; margin-top: 16px; }
h3 { font-size: 1.05rem; color: #f1f5f9; margin-bottom: 10px; }
.hint { color: #94a3b8; font-size: 0.82rem; margin-bottom: 14px; }
.export-buttons { display: flex; gap: 10px; }
.import-area { display: flex; flex-direction: column; gap: 10px; }
.file-input { font-size: 0.85rem; }
.file-info { display: flex; gap: 10px; align-items: center; color: #cbd5e1; font-size: 0.85rem; }
.file-size { color: #64748b; font-size: 0.78rem; }
.import-result { margin-top: 10px; padding: 10px 14px; border-radius: 6px; font-size: 0.85rem; }
.import-result.success { background: rgba(16, 185, 129, 0.12); color: #10b981; }
.import-result.error { background: rgba(239, 68, 68, 0.12); color: #ef4444; }
.format-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 14px; }
.format-item { background: rgba(255,255,255,0.03); border-radius: 6px; padding: 12px 16px; }
.format-item strong { color: #f1f5f9; }
.format-item p { color: #94a3b8; font-size: 0.82rem; margin: 4px 0 0; }
.tip { margin-top: 14px; padding: 10px 14px; background: rgba(245, 158, 11, 0.08); border-radius: 6px; font-size: 0.82rem; color: #fbbf24; }
@media (max-width: 768px) { .ie-grid { grid-template-columns: 1fr; } .format-grid { grid-template-columns: 1fr; } }
</style>
