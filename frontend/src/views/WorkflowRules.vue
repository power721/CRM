<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t } = useI18n()
const rules = ref([])

onMounted(async () => {
  try {
    const res = await api.getWorkflowRules()
    rules.value = res.data
  } catch (e) {
    console.error('Failed to load workflow rules', e)
  }
})

async function toggle(rule) {
  try {
    const res = await api.toggleWorkflowRule(rule.id)
    const idx = rules.value.findIndex(r => r.id === rule.id)
    if (idx !== -1) rules.value[idx] = res.data
  } catch (e) {
    console.error('Failed to toggle rule', e)
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteWorkflowRule(id)
    rules.value = rules.value.filter(r => r.id !== id)
  } catch (e) {
    console.error('Failed to delete rule', e)
  }
}

function triggerLabel(type) {
  return t('workflows.triggers.' + type, type)
}

function actionLabel(type) {
  return t('workflows.actions.' + type, type)
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('workflows.title') }}</h2>
      <router-link v-if="auth.isAdmin()" to="/workflows/new" class="btn btn-primary">{{ $t('workflows.newRule') }}</router-link>
    </div>

    <div class="card">
      <table v-if="rules.length" class="table">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('workflows.trigger') }}</th>
            <th>{{ $t('workflows.action') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in rules" :key="r.id">
            <td>
              <strong>{{ r.name }}</strong>
              <div v-if="r.description" class="text-muted">{{ r.description }}</div>
            </td>
            <td><span class="badge badge-trigger">{{ triggerLabel(r.triggerType) }}</span></td>
            <td><span class="badge badge-action">{{ actionLabel(r.actionType) }}</span></td>
            <td>
              <span class="badge" :class="r.enabled ? 'badge-active' : 'badge-inactive'">
                {{ r.enabled ? $t('workflows.enabled') : $t('workflows.disabled') }}
              </span>
            </td>
            <td class="actions">
              <button v-if="auth.isAdmin()" class="btn btn-sm" :class="r.enabled ? 'btn-secondary' : 'btn-primary'" @click="toggle(r)">
                {{ r.enabled ? $t('workflows.disable') : $t('workflows.enable') }}
              </button>
              <router-link v-if="auth.isAdmin()" :to="`/workflows/${r.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(r.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state">
        <p>{{ $t('workflows.noRules') }}</p>
        <router-link v-if="auth.isAdmin()" to="/workflows/new" class="btn btn-primary">{{ $t('workflows.addFirst') }}</router-link>
      </div>
    </div>
  </div>
</template>

<style scoped>
.text-muted {
  font-size: 0.85rem;
  color: #94a3b8;
}

.badge-trigger {
  background: #dbeafe;
  color: #1e40af;
}

.badge-action {
  background: #fef3c7;
  color: #92400e;
}

.badge-active {
  background: #d1fae5;
  color: #065f46;
}

.badge-inactive {
  background: #fee2e2;
  color: #991b1b;
}
</style>
