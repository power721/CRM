<script setup>
import { computed } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()

const props = defineProps({
  page: { type: Number, default: 0 },
  totalPages: { type: Number, default: 0 },
  totalElements: { type: Number, default: 0 },
  pageSize: { type: Number, default: 20 },
})

const emit = defineEmits(['update:page', 'update:pageSize'])

const pageSizes = [10, 20, 50, 100]

function onSizeChange(e) {
  emit('update:pageSize', Number(e.target.value))
}

const pages = computed(() => {
  const total = props.totalPages
  const current = props.page
  const items = []
  const maxVisible = 5
  let start = Math.max(0, current - Math.floor(maxVisible / 2))
  let end = Math.min(total - 1, start + maxVisible - 1)
  if (end - start < maxVisible - 1) {
    start = Math.max(0, end - maxVisible + 1)
  }
  for (let i = start; i <= end; i++) items.push(i)
  return items
})

function goTo(p) {
  if (p >= 0 && p < props.totalPages && p !== props.page) {
    emit('update:page', p)
  }
}
</script>

<template>
  <div v-if="totalElements > 0" class="pagination">
    <span class="page-info">{{ $t('pagination.total', { count: totalElements }) }}</span>
    <div class="page-controls">
      <select class="size-select" :value="pageSize" @change="onSizeChange">
        <option v-for="s in pageSizes" :key="s" :value="s">{{ s }} {{ $t('pagination.perPage') }}</option>
      </select>
      <div class="page-buttons">
      <button class="page-btn" :disabled="page === 0" @click="goTo(0)">«</button>
      <button class="page-btn" :disabled="page === 0" @click="goTo(page - 1)">‹</button>
      <button
        v-for="p in pages" :key="p"
        class="page-btn"
        :class="{ active: p === page }"
        @click="goTo(p)"
      >{{ p + 1 }}</button>
      <button class="page-btn" :disabled="page >= totalPages - 1" @click="goTo(page + 1)">›</button>
      <button class="page-btn" :disabled="page >= totalPages - 1" @click="goTo(totalPages - 1)">»</button>
      </div>
    </div>
  </div>
</template>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 16px;
  flex-wrap: wrap;
  gap: 8px;
}
.page-info {
  color: #64748b;
  font-size: 0.85rem;
}
.page-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}
.size-select {
  height: 32px;
  padding: 0 8px;
  border: 1px solid #334155;
  background: #1e293b;
  color: #94a3b8;
  border-radius: 6px;
  font-size: 0.85rem;
  cursor: pointer;
}
.size-select:hover {
  background: #334155;
  color: #f1f5f9;
}
.page-buttons {
  display: flex;
  gap: 4px;
}
.page-btn {
  min-width: 32px;
  height: 32px;
  border: 1px solid #334155;
  background: #1e293b;
  color: #94a3b8;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.85rem;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.15s;
}
.page-btn:hover:not(:disabled) {
  background: #334155;
  color: #f1f5f9;
}
.page-btn.active {
  background: #3b82f6;
  border-color: #3b82f6;
  color: #fff;
}
.page-btn:disabled {
  opacity: 0.3;
  cursor: not-allowed;
}

@media (max-width: 768px) {
  .pagination {
    flex-direction: column;
    align-items: stretch;
    gap: 10px;
  }
  .page-info {
    text-align: center;
  }
  .page-controls {
    justify-content: center;
    flex-wrap: wrap;
    gap: 8px;
  }
  .page-btn {
    min-width: 28px;
    height: 28px;
    font-size: 0.8rem;
  }
  .size-select {
    height: 28px;
    font-size: 0.8rem;
  }
}
</style>
