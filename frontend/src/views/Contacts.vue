<script setup>
import { ref, onMounted } from 'vue'
import api from '../api.js'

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
  if (!confirm('Delete this contact?')) return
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
      <h2>Contacts</h2>
      <router-link to="/contacts/new" class="btn btn-primary">+ New Contact</router-link>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="load" placeholder="Search contacts..." />
        <button class="btn btn-secondary" @click="load">Search</button>
      </div>

      <table class="data-table" v-if="contacts.length">
        <thead>
          <tr>
            <th>Name</th>
            <th>Email</th>
            <th>Phone</th>
            <th>Position</th>
            <th>Company</th>
            <th>Actions</th>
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
              <router-link :to="`/contacts/${c.id}/edit`" class="btn btn-secondary btn-sm">Edit</router-link>
              <button class="btn btn-danger btn-sm" @click="remove(c.id)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>No contacts found</p>
        <router-link to="/contacts/new" class="btn btn-primary">Add your first contact</router-link>
      </div>
    </div>
  </div>
</template>
