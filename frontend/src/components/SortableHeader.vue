<script setup>
const props = defineProps({
  label: { type: String, required: true },
  field: { type: String, required: true },
  currentSort: { type: String, default: '' },
  currentDirection: { type: String, default: 'desc' },
})

const emit = defineEmits(['sort'])

function onClick() {
  if (props.currentSort === props.field) {
    emit('sort', props.field, props.currentDirection === 'asc' ? 'desc' : 'asc')
  } else {
    emit('sort', props.field, 'asc')
  }
}
</script>

<template>
  <th class="sortable-header" @click="onClick">
    <span>{{ label }}</span>
    <span class="sort-icon">
      <template v-if="currentSort === field">
        {{ currentDirection === 'asc' ? '▲' : '▼' }}
      </template>
      <template v-else>⇅</template>
    </span>
  </th>
</template>

<style scoped>
.sortable-header {
  cursor: pointer;
  user-select: none;
  white-space: nowrap;
}
.sortable-header:hover { color: #3b82f6; }
.sort-icon {
  margin-left: 4px;
  font-size: 0.7rem;
  opacity: 0.5;
}
.sortable-header:hover .sort-icon { opacity: 1; }
</style>
