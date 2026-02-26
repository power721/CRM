<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../api.js'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const customers = ref([])

const stages = ['QUALIFICATION', 'PROPOSAL', 'NEGOTIATION', 'CLOSED_WON', 'CLOSED_LOST']

const form = ref({
  title: '',
  amount: null,
  stage: 'QUALIFICATION',
  customer: null,
  expectedCloseDate: '',
  description: ''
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
      const res = await api.getDeal(route.params.id)
      form.value = res.data
    } catch (e) {
      console.error('Failed to load deal', e)
    }
  }
})

function setCustomer(id) {
  form.value.customer = id ? customers.value.find(c => c.id === Number(id)) : null
}

async function save() {
  try {
    if (isEdit.value) {
      await api.updateDeal(route.params.id, form.value)
    } else {
      await api.createDeal(form.value)
    }
    router.push('/deals')
  } catch (e) {
    console.error('Failed to save', e)
    alert('Failed to save deal. Please check all required fields.')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? 'Edit Deal' : 'New Deal' }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>Title *</label>
            <input v-model="form.title" class="form-control" required />
          </div>
          <div class="form-group">
            <label>Amount</label>
            <input v-model.number="form.amount" type="number" step="0.01" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Stage</label>
            <select v-model="form.stage" class="form-control">
              <option v-for="s in stages" :key="s" :value="s">{{ s.replace('_', ' ') }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>Customer</label>
            <select class="form-control" :value="form.customer?.id" @change="setCustomer($event.target.value)">
              <option value="">-- Select Customer --</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>Expected Close Date</label>
          <input v-model="form.expectedCloseDate" type="date" class="form-control" />
        </div>

        <div class="form-group">
          <label>Description</label>
          <textarea v-model="form.description" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? 'Update' : 'Create' }}</button>
          <router-link to="/deals" class="btn btn-secondary">Cancel</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
