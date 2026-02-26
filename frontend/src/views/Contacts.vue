<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import ImportExportBar from '../components/ImportExportBar.vue'

const { t } = useI18n()

const contacts = ref([])
const search = ref('')
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const params = search.value ? { search: search.value } : {}
    const res = await api.getContacts(params)
    contacts.value = res.data
  } catch (e) {
    console.error('Failed to load contacts', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteContact(id)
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
      <h2>{{ $t('contacts.title') }}</h2>
      <div style="display:flex;gap:8px;align-items:center">
        <ImportExportBar entity="contacts" @imported="load" />
        <router-link v-if="auth.isManager()" to="/contacts/new" class="btn btn-primary">{{ $t('contacts.newContact') }}</router-link>
      </div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="load" :placeholder="$t('contacts.searchPlaceholder')" />
        <button class="btn btn-secondary" @click="load">{{ $t('common.search') }}</button>
      </div>

      <table class="data-table" v-if="contacts.length">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('common.email') }}</th>
            <th>{{ $t('common.phone') }}</th>
            <th>{{ $t('contacts.position') }}</th>
            <th>{{ $t('customers.company') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in contacts" :key="c.id">
            <td><strong>{{ c.name }}</strong></td>
            <td>{{ c.email }}</td>
            <td>{{ c.phone }}</td>
            <td>{{ c.position }}</td>
            <td>{{ c.customer?.name || '-' }}</td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/contacts/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(c.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('contacts.noContacts') }}</p>
        <router-link to="/contacts/new" class="btn btn-primary">{{ $t('contacts.addFirst') }}</router-link>
      </div>
    </div>
  </div>
</template>
