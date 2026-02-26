<script setup>
import { ref, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const query = ref('')
const results = ref([])
const showResults = ref(false)
const loading = ref(false)
let debounceTimer = null

const typeIcons = {
  customer: '🏢',
  contact: '👤',
  deal: '💰',
  activity: '📋',
  product: '📦',
}

watch(query, (val) => {
  clearTimeout(debounceTimer)
  if (!val || val.length < 2) {
    results.value = []
    showResults.value = false
    return
  }
  debounceTimer = setTimeout(() => doSearch(val), 300)
})

async function doSearch(q) {
  loading.value = true
  try {
    const res = await api.globalSearch(q)
    results.value = res.data.results || []
    showResults.value = true
  } catch (e) {
    console.error(e)
    results.value = []
  } finally {
    loading.value = false
  }
}

function go(item) {
  query.value = ''
  results.value = []
  showResults.value = false
  router.push(item.link)
}

function onBlur() {
  setTimeout(() => { showResults.value = false }, 200)
}

function onFocus() {
  if (results.value.length && query.value.length >= 2) {
    showResults.value = true
  }
}
</script>

<template>
  <div class="global-search">
    <div class="search-input-wrap">
      <span class="search-icon">🔍</span>
      <input
        v-model="query"
        class="search-input"
        :placeholder="$t('globalSearch.placeholder')"
        @focus="onFocus"
        @blur="onBlur"
      />
      <span v-if="loading" class="search-spinner">⏳</span>
    </div>

    <div v-if="showResults" class="search-dropdown">
      <div v-if="results.length === 0 && !loading" class="search-empty">
        {{ $t('globalSearch.noResults') }}
      </div>
      <div v-for="item in results" :key="item.type + '-' + item.id" class="search-item" @mousedown="go(item)">
        <span class="item-icon">{{ typeIcons[item.type] || '📄' }}</span>
        <div class="item-info">
          <span class="item-title">{{ item.title }}</span>
          <span class="item-meta">
            <span class="item-type">{{ $t('globalSearch.types.' + item.type, item.type) }}</span>
            <span v-if="item.subtitle" class="item-subtitle">· {{ item.subtitle }}</span>
          </span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.global-search {
  position: relative;
  width: 320px;
}
.search-input-wrap {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 0 12px;
  transition: all 0.2s;
}
.search-input-wrap:focus-within {
  border-color: #3b82f6;
  background: rgba(255, 255, 255, 0.08);
}
.search-icon {
  font-size: 0.85rem;
  margin-right: 8px;
  opacity: 0.5;
}
.search-input {
  flex: 1;
  background: transparent;
  border: none;
  color: #f1f5f9;
  font-size: 0.85rem;
  padding: 8px 0;
  outline: none;
}
.search-input::placeholder { color: #64748b; }
.search-spinner { font-size: 0.8rem; }

.search-dropdown {
  position: absolute;
  top: calc(100% + 6px);
  left: 0;
  right: 0;
  background: #1e293b;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  box-shadow: 0 16px 48px rgba(0, 0, 0, 0.5);
  max-height: 400px;
  overflow-y: auto;
  z-index: 1000;
  padding: 6px;
}
.search-empty {
  padding: 20px;
  text-align: center;
  color: #64748b;
  font-size: 0.85rem;
}
.search-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.12s;
}
.search-item:hover { background: rgba(255, 255, 255, 0.06); }
.item-icon { font-size: 1.1rem; flex-shrink: 0; }
.item-info { display: flex; flex-direction: column; gap: 2px; min-width: 0; }
.item-title {
  color: #f1f5f9;
  font-size: 0.88rem;
  font-weight: 500;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
.item-meta {
  display: flex;
  gap: 4px;
  font-size: 0.75rem;
  color: #64748b;
}
.item-type {
  background: rgba(59, 130, 246, 0.15);
  color: #60a5fa;
  padding: 1px 6px;
  border-radius: 4px;
  font-size: 0.7rem;
}
.item-subtitle {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}
</style>
