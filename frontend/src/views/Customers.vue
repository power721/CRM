<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import ImportExportBar from '../components/ImportExportBar.vue'

const { t } = useI18n()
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
  if (!confirm(t('common.confirmDelete'))) return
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
      <h2>{{ $t('customers.title') }}</h2>
      <div style="display:flex;gap:8px;align-items:center">
        <ImportExportBar entity="customers" @imported="load" />
        <router-link v-if="auth.isManager()" to="/customers/new" class="btn btn-primary">{{ $t('customers.newCustomer') }}</router-link>
      </div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="load" :placeholder="$t('customers.searchPlaceholder')" />
        <button class="btn btn-secondary" @click="load">{{ $t('common.search') }}</button>
      </div>

      <table class="data-table" v-if="customers.length">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('common.email') }}</th>
            <th>{{ $t('common.phone') }}</th>
            <th>{{ $t('customers.company') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('customers.industry') }}</th>
            <th>{{ $t('common.actions') }}</th>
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
              <router-link v-if="auth.isManager()" :to="`/customers/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('customers.noCustomers') }}</p>
        <router-link to="/customers/new" class="btn btn-primary">{{ $t('customers.addFirst') }}</router-link>
      </div>
    </div>
  </div>
</template>
