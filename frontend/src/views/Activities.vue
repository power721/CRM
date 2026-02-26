<script setup>
import { ref, onMounted } from 'vue'
import api from '../api.js'

const activities = ref([])
const loading = ref(true)

async function load() {
  loading.value = true
  try {
    const res = await api.getActivities()
    activities.value = res.data
  } catch (e) {
    console.error('Failed to load activities', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm('Delete this activity?')) return
  try {
    await api.deleteActivity(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

async function toggleComplete(activity) {
  try {
    await api.updateActivity(activity.id, { ...activity, completed: !activity.completed })
    await load()
  } catch (e) {
    console.error('Failed to update', e)
  }
}

function formatDate(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleDateString('en-US', { month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>Activities</h2>
      <router-link to="/activities/new" class="btn btn-primary">+ New Activity</router-link>
    </div>

    <div class="card">
      <table class="data-table" v-if="activities.length">
        <thead>
          <tr>
            <th>Subject</th>
            <th>Type</th>
            <th>Customer</th>
            <th>Due Date</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in activities" :key="a.id">
            <td><strong>{{ a.subject }}</strong></td>
            <td><span class="badge">{{ a.type }}</span></td>
            <td>{{ a.customer?.name || '-' }}</td>
            <td>{{ formatDate(a.dueDate) }}</td>
            <td>
              <button class="btn btn-sm" :class="a.completed ? 'btn-success' : 'btn-secondary'" @click="toggleComplete(a)">
                {{ a.completed ? '✅ Done' : '⏳ Pending' }}
              </button>
            </td>
            <td class="actions">
              <router-link :to="`/activities/${a.id}/edit`" class="btn btn-secondary btn-sm">Edit</router-link>
              <button class="btn btn-danger btn-sm" @click="remove(a.id)">Delete</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>No activities found</p>
        <router-link to="/activities/new" class="btn btn-primary">Create your first activity</router-link>
      </div>
    </div>
  </div>
</template>
