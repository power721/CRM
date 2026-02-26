<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import api from '../api.js'

const router = useRouter()
const customers = ref([])
const search = ref('')
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const params = search.value ? { search: search.value } : {}
    const res = await api.getCustomers(params)
    customers.value = res.data
  } catch (e) {
    console.error('Failed to load customers', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm('Delete this customer?')) return
  try {
    await api.deleteCustomer(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>Customers</h2>
      <router-link to="/customers/new" class="btn btn-primary">+ New Customer</router-link>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="load" placeholder="Search customers..." />
        <button class="btn btn-secondary" @click="load">Search</button>
      </div>

      <table class="data-table" v-if="customers.length">
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Company</th>
            <th>Status</th>
            <th>Industry</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in customers" :key="c.id">
            <td><strong>{{ c.name }}</strong></td>
            <td>{{ c.email }}</td>
            <td>{{ c.phone }}</td>
            <td>{{ c.company }}</td>
            <td><span class="badge" :class="'badge-' + c.status?.toLowerCase()">{{ c.status }}</span></td>
            <td>{{ c.industry }}</td>
            <td class="actions">
              <router-link :to="`/customers/${c.id}/edit`" class="btn btn-secondary btn-sm">Edit</router-link>
              <button class="btn btn-danger btn-sm" @click="remove(c.id)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>No customers found</p>
        <router-link to="/customers/new" class="btn btn-primary">Add your first customer</router-link>
      </div>
    </div>
  </div>
</template>
