<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const triggerTypes = [
  'CUSTOMER_CREATED', 'CUSTOMER_STATUS_CHANGED',
  'DEAL_CREATED', 'DEAL_STAGE_CHANGED',
  'ACTIVITY_COMPLETED', 'ACTIVITY_OVERDUE',
  'QUOTE_CREATED', 'QUOTE_EXPIRED'
]

const actionTypes = [
  'SEND_NOTIFICATION', 'ASSIGN_TO_USER',
  'CREATE_ACTIVITY', 'CHANGE_STATUS', 'SEND_EMAIL'
]

const form = ref({
  name: '',
  description: '',
  triggerType: 'CUSTOMER_CREATED',
  conditionConfig: '',
  actionType: 'SEND_NOTIFICATION',
  actionConfig: '',
  enabled: true,
})

onMounted(async () => {
  if (isEdit.value) {
    try {
      const res = await api.getWorkflowRule(route.params.id)
      const d = res.data
      form.value = {
        name: d.name,
        description: d.description || '',
        triggerType: d.triggerType,
        conditionConfig: d.conditionConfig || '',
        actionType: d.actionType,
        actionConfig: d.actionConfig || '',
        enabled: d.enabled,
      }
    } catch (e) {
      console.error('Failed to load rule', e)
    }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateWorkflowRule(route.params.id, form.value)
    } else {
      await api.createWorkflowRule(form.value)
    }
    router.push('/workflows')
  } catch (e) {
    console.error('Failed to save', e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('workflows.editRule') : $t('workflows.newRuleTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-group">
          <label>{{ $t('common.name') }} *</label>
          <input v-model="form.name" class="form-control" required />
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="2"></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('workflows.trigger') }} *</label>
            <select v-model="form.triggerType" class="form-control" required>
              <option v-for="tt in triggerTypes" :key="tt" :value="tt">{{ $t('workflows.triggers.' + tt, tt) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('workflows.action') }} *</label>
            <select v-model="form.actionType" class="form-control" required>
              <option v-for="at in actionTypes" :key="at" :value="at">{{ $t('workflows.actions.' + at, at) }}</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('workflows.conditionConfig') }}</label>
          <textarea v-model="form.conditionConfig" class="form-control code-input" rows="3" :placeholder='`{"field":"newStage","operator":"equals","value":"CLOSED_WON"}`'></textarea>
          <small class="hint">{{ $t('workflows.conditionHint') }}</small>
        </div>

        <div class="form-group">
          <label>{{ $t('workflows.actionConfig') }} *</label>
          <textarea v-model="form.actionConfig" class="form-control code-input" rows="4" required :placeholder='`{"title":"...", "message":"...", "target":"all_managers"}`'></textarea>
          <small class="hint">{{ $t('workflows.actionHint') }}</small>
        </div>

        <div class="form-group">
          <label>
            <input type="checkbox" v-model="form.enabled" /> {{ $t('workflows.enabled') }}
          </label>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/workflows" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.code-input {
  font-family: monospace;
  font-size: 0.9rem;
}

.hint {
  color: #94a3b8;
  font-size: 0.8rem;
  margin-top: 4px;
  display: block;
}
</style>
