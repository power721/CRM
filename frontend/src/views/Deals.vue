<script setup>
import { ref, onMounted } from 'vue'
import api from '../api.js'

const deals = ref([])
const loading = ref(true)

function formatCurrency(val) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(val || 0)
}

async function load() {
  loading.value = true
  try {
    const res = await api.getDeals()
    deals.value = res.data
  } catch (e) {
    console.error('Failed to load deals', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm('Delete this deal?')) return
  try {
    await api.deleteDeal(id)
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
      <h2>Deals</h2>
      <router-link to="/deals/new" class="btn btn-primary">+ New Deal</router-link>
    </div>

    <div class="card">
      <table class="data-table" v-if="deals.length">
        <thead>
          <tr>
            <th>Title</th>
            <th>Amount</th>
            <th>Stage</th>
            <th>Customer</th>
            <th>Close Date</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="d in deals" :key="d.id">
            <td><strong>{{ d.title }}</strong></td>
            <td>{{ formatCurrency(d.amount) }}</td>
            <td><span class="badge" :class="'badge-' + d.stage?.toLowerCase()">{{ d.stage?.replace('_', ' ') }}</span></td>
            <td>{{ d.customer?.name || '-' }}</td>
            <td>{{ d.expectedCloseDate || '-' }}</td>
            <td class="actions">
              <router-link :to="`/deals/${d.id}/edit`" class="btn btn-secondary btn-sm">Edit</router-link>
              <button class="btn btn-danger btn-sm" @click="remove(d.id)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>No deals found</p>
        <router-link to="/deals/new" class="btn btn-primary">Create your first deal</router-link>
      </div>
    </div>
  </div>
</template>
