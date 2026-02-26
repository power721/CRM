<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t, locale } = useI18n()

const activities = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')

async function load() {
  loading.value = true
  try {
    const res = await api.getActivities({ page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value })
    activities.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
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

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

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
            <SortableHeader :label="$t('activities.subject')" field="subject" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.type')" field="type" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.customer') }}</th>
            <SortableHeader :label="$t('activities.dueDate')" field="dueDate" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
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

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>
  </div>
</template>
