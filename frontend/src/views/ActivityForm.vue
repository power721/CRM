<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const customers = ref([])

const types = ['CALL', 'EMAIL', 'MEETING', 'NOTE', 'TASK']

const form = ref({
  subject: '',
  type: 'NOTE',
  customerId: null,
  description: '',
  dueDate: '',
  completed: false
})

onMounted(async () => {
  try {
    const res = await api.getCustomers()
    customers.value = res.data
  } catch (e) {
    console.error('Failed to load customers', e)
  }

  if (isEdit.value) {
    try {
      const res = await api.getActivity(route.params.id)
      const d = res.data
      form.value = { subject: d.subject, type: d.type, customerId: d.customer?.id || null, description: d.description || '', dueDate: d.dueDate || '', completed: d.completed }
    } catch (e) {
      console.error('Failed to load activity', e)
    }
  }
})

function setCustomer(id) {
  form.value.customerId = id ? Number(id) : null
}

async function save() {
  try {
    if (isEdit.value) {
      await api.updateActivity(route.params.id, form.value)
    } else {
      await api.createActivity(form.value)
    }
    router.push('/activities')
  } catch (e) {
    console.error('Failed to save', e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('activities.editActivity') : $t('activities.newActivityTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('activities.subject') }} *</label>
            <input v-model="form.subject" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('common.type') }}</label>
            <select v-model="form.type" class="form-control">
              <option v-for="tp in types" :key="tp" :value="tp">{{ $t('activities.types.' + tp) }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.customer') }}</label>
            <select class="form-control" :value="form.customerId" @change="setCustomer($event.target.value)">
              <option value="">{{ $t('common.selectCustomer') }}</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('activities.dueDate') }}</label>
            <input v-model="form.dueDate" type="datetime-local" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control"></textarea>
        </div>

        <div class="form-group" v-if="isEdit">
          <label>
            <input type="checkbox" v-model="form.completed" /> {{ $t('common.completed') }}
          </label>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/activities" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
