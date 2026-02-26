<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../api.js'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const customers = ref([])

const types = ['CALL', 'EMAIL', 'MEETING', 'NOTE', 'TASK']

const form = ref({
  subject: '',
  type: 'NOTE',
  customer: null,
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
      form.value = res.data
    } catch (e) {
      console.error('Failed to load activity', e)
    }
  }
})

function setCustomer(id) {
  form.value.customer = id ? customers.value.find(c => c.id === Number(id)) : null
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
    alert('Failed to save activity. Please check all required fields.')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? 'Edit Activity' : 'New Activity' }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>Subject *</label>
            <input v-model="form.subject" class="form-control" required />
          </div>
          <div class="form-group">
            <label>Type</label>
            <select v-model="form.type" class="form-control">
              <option v-for="t in types" :key="t" :value="t">{{ t }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Customer</label>
            <select class="form-control" :value="form.customer?.id" @change="setCustomer($event.target.value)">
              <option value="">-- Select Customer --</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>Due Date</label>
            <input v-model="form.dueDate" type="datetime-local" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>Description</label>
          <textarea v-model="form.description" class="form-control"></textarea>
        </div>

        <div class="form-group" v-if="isEdit">
          <label>
            <input type="checkbox" v-model="form.completed" /> Completed
          </label>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? 'Update' : 'Create' }}</button>
          <router-link to="/activities" class="btn btn-secondary">Cancel</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
