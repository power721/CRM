<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const props = defineProps({ entity: String })
const emit = defineEmits(['imported'])
const fileInput = ref(null)
const importing = ref(false)

function downloadBlob(blob, filename) {
  const url = URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = filename
  a.click()
  URL.revokeObjectURL(url)
}

async function exportCsv() {
  try {
    const res = await api.exportCsv(props.entity)
    downloadBlob(new Blob([res.data]), `${props.entity}.csv`)
  } catch (e) {
    console.error('Export CSV failed', e)
  }
}

async function exportExcel() {
  try {
    const res = await api.exportExcel(props.entity)
    downloadBlob(new Blob([res.data]), `${props.entity}.xlsx`)
  } catch (e) {
    console.error('Export Excel failed', e)
  }
}

function triggerImport() {
  fileInput.value.click()
}

async function handleImport(event) {
  const file = event.target.files[0]
  if (!file) return
  importing.value = true
  try {
    const res = await api.importData(props.entity, file)
    alert(t('importExport.importSuccess', { count: res.data.imported }))
    emit('imported')
  } catch (e) {
    alert(t('importExport.importFailed'))
    console.error('Import failed', e)
  } finally {
    importing.value = false
    fileInput.value.value = ''
  }
}
</script>

<template>
  <div class="import-export-bar">
    <button class="btn btn-sm btn-secondary" @click="exportCsv">📥 {{ $t('importExport.exportCsv') }}</button>
    <button class="btn btn-sm btn-secondary" @click="exportExcel">📥 {{ $t('importExport.exportExcel') }}</button>
    <button class="btn btn-sm btn-secondary" @click="triggerImport" :disabled="importing">
      📤 {{ importing ? $t('importExport.importing') : $t('importExport.import') }}
    </button>
    <input ref="fileInput" type="file" accept=".csv,.xlsx,.xls" style="display:none" @change="handleImport" />
  </div>
</template>

<style scoped>
.import-export-bar {
  display: flex;
  gap: 8px;
  align-items: center;
}
</style>
