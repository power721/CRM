<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import api from '../api.js'

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const customers = ref([])

const form = ref({
  name: '',
  email: '',
  phone: '',
  position: '',
  customer: null,
  notes: ''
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
      const res = await api.getContact(route.params.id)
      form.value = res.data
    } catch (e) {
      console.error('Failed to load contact', e)
    }
  }
})

function setCustomer(id) {
  form.value.customer = id ? customers.value.find(c => c.id === Number(id)) : null
}

async function save() {
  try {
    if (isEdit.value) {
      await api.updateContact(route.params.id, form.value)
    } else {
      await api.createContact(form.value)
    }
    router.push('/contacts')
  } catch (e) {
    console.error('Failed to save', e)
    alert('Failed to save contact. Please check all required fields.')
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? 'Edit Contact' : 'New Contact' }}</h2>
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
            <label>Position</label>
            <input v-model="form.position" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>Customer</label>
          <select class="form-control" :value="form.customer?.id" @change="setCustomer($event.target.value)">
            <option value="">-- Select Customer --</option>
            <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>

        <div class="form-group">
          <label>Notes</label>
          <textarea v-model="form.notes" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? 'Update' : 'Create' }}</button>
          <router-link to="/contacts" class="btn btn-secondary">Cancel</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
