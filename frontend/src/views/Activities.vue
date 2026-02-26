<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t, locale } = useI18n()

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
  if (!confirm(t('common.confirmDelete'))) return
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
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Date(dt).toLocaleDateString(loc, { month: 'short', day: 'numeric', year: 'numeric', hour: '2-digit', minute: '2-digit' })
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('activities.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/activities/new" class="btn btn-primary">{{ $t('activities.newActivity') }}</router-link>
    </div>

    <div class="card">
      <table class="data-table" v-if="activities.length">
        <thead>
          <tr>
            <th>{{ $t('activities.subject') }}</th>
            <th>{{ $t('common.type') }}</th>
            <th>{{ $t('common.customer') }}</th>
            <th>{{ $t('activities.dueDate') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in activities" :key="a.id">
            <td><strong>{{ a.subject }}</strong></td>
            <td><span class="badge">{{ $t('activities.types.' + a.type) }}</span></td>
            <td>{{ a.customer?.name || '-' }}</td>
            <td>{{ formatDate(a.dueDate) }}</td>
            <td>
              <button class="btn btn-sm" :class="a.completed ? 'btn-success' : 'btn-secondary'" @click="toggleComplete(a)">
                {{ a.completed ? '✅ ' + $t('common.done') : '⏳ ' + $t('common.pending') }}
              </button>
            </td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/activities/${a.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(a.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('activities.noActivities') }}</p>
        <router-link to="/activities/new" class="btn btn-primary">{{ $t('activities.addFirst') }}</router-link>
      </div>
    </div>
  </div>
</template>
