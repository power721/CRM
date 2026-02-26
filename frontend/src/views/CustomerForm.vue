<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../api.js'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const form = ref({
  name: '',
  email: '',
  phone: '',
  company: '',
  status: 'LEAD',
  industry: '',
  address: '',
  notes: ''
})

const statuses = ['LEAD', 'PROSPECT', 'CUSTOMER', 'INACTIVE']

onMounted(async () => {
  if (isEdit.value) {
    try {
      const res = await api.getCustomer(route.params.id)
      form.value = res.data
    } catch (e) {
      console.error('Failed to load customer', e)
    }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateCustomer(route.params.id, form.value)
    } else {
      await api.createCustomer(form.value)
    }
    router.push('/customers')
  } catch (e) {
    console.error('Failed to save', e)
    alert('Failed to save customer. Please check all required fields.')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? 'Edit Customer' : 'New Customer' }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>Name *</label>
            <input v-model="form.name" class="form-control" required />
          </div>
          <div class="form-group">
            <label>Email</label>
            <input v-model="form.email" type="email" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Phone</label>
            <input v-model="form.phone" class="form-control" />
          </div>
          <div class="form-group">
            <label>Company</label>
            <input v-model="form.company" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>Status</label>
            <select v-model="form.status" class="form-control">
              <option v-for="s in statuses" :key="s" :value="s">{{ s }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>Industry</label>
            <input v-model="form.industry" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>Address</label>
          <input v-model="form.address" class="form-control" />
        </div>

        <div class="form-group">
          <label>Notes</label>
          <textarea v-model="form.notes" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? 'Update' : 'Create' }}</button>
          <router-link to="/customers" class="btn btn-secondary">Cancel</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
