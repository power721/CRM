<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter } from 'vue-router'
import api from '../api.js'

const { t, locale } = useI18n()
const router = useRouter()
const notifications = ref([])
const loading = ref(true)
const filter = ref('all')

async function load() {
  loading.value = true
  try {
    const res = await api.getNotifications(filter.value === 'unread')
    notifications.value = res.data
  } catch (e) {
    console.error('Failed to load notifications', e)
  } finally {
    loading.value = false
  }
}

async function markRead(n) {
  if (n.read) return
  try {
    await api.markNotificationRead(n.id)
    n.read = true
  } catch (e) {
    console.error('Failed to mark read', e)
  }
}

async function markAllRead() {
  try {
    await api.markAllNotificationsRead()
    notifications.value.forEach(n => n.read = true)
  } catch (e) {
    console.error('Failed to mark all read', e)
  }
}

async function remove(id) {
  try {
    await api.deleteNotification(id)
    notifications.value = notifications.value.filter(n => n.id !== id)
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function goToLink(n) {
  markRead(n)
  if (n.link) router.push(n.link)
}

function formatDate(dt) {
  if (!dt) return ''
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Date(dt).toLocaleDateString(loc, { month: 'short', day: 'numeric', hour: '2-digit', minute: '2-digit' })
}

function typeIcon(type) {
  const icons = {
    DEAL_CREATED: '💰', DEAL_STAGE_CHANGED: '📊', DEAL_WON: '🎉', DEAL_LOST: '😞',
    ACTIVITY_DUE: '⏰', ACTIVITY_ASSIGNED: '📋', ACTIVITY_COMPLETED: '✅',
    CUSTOMER_CREATED: '🏢', CUSTOMER_STATUS_CHANGED: '🔄', SYSTEM: '⚙️'
  }
  return icons[type] || '🔔'
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('notifications.title') }}</h2>
      <div class="header-actions">
        <select class="filter-select" v-model="filter" @change="load">
          <option value="all">{{ $t('notifications.all') }}</option>
          <option value="unread">{{ $t('notifications.unreadOnly') }}</option>
        </select>
        <button class="btn btn-secondary" @click="markAllRead">{{ $t('notifications.markAllRead') }}</button>
      </div>
    </div>

    <div class="card">
      <div v-if="notifications.length" class="notification-list">
        <div
          v-for="n in notifications"
          :key="n.id"
          class="notification-item"
          :class="{ unread: !n.read }"
          @click="goToLink(n)"
        >
          <div class="notif-icon">{{ typeIcon(n.type) }}</div>
          <div class="notif-body">
            <div class="notif-title">{{ n.title }}</div>
            <div class="notif-message">{{ n.message }}</div>
            <div class="notif-time">{{ formatDate(n.createdAt) }}</div>
          </div>
          <div class="notif-actions" @click.stop>
            <button v-if="!n.read" class="btn-icon" @click="markRead(n)" :title="$t('notifications.markRead')">✓</button>
            <button class="btn-icon btn-icon-danger" @click="remove(n.id)" :title="$t('common.delete')">✕</button>
          </div>
        </div>
      </div>
      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('notifications.noNotifications') }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-actions {
  display: flex;
  gap: 8px;
  align-items: center;
}

.filter-select {
  padding: 8px 12px;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  font-size: 0.9rem;
  background: white;
}

.notification-list {
  display: flex;
  flex-direction: column;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 14px;
  padding: 16px;
  border-bottom: 1px solid #e2e8f0;
  cursor: pointer;
  transition: background 0.15s;
}

.notification-item:last-child {
  border-bottom: none;
}

.notification-item:hover {
  background: #f8fafc;
}

.notification-item.unread {
  background: #eff6ff;
}

.notification-item.unread:hover {
  background: #dbeafe;
}

.notif-icon {
  font-size: 1.5rem;
  flex-shrink: 0;
  margin-top: 2px;
}

.notif-body {
  flex: 1;
  min-width: 0;
}

.notif-title {
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 4px;
}

.notif-message {
  color: #64748b;
  font-size: 0.9rem;
  margin-bottom: 4px;
}

.notif-time {
  color: #94a3b8;
  font-size: 0.8rem;
}

.notif-actions {
  display: flex;
  gap: 4px;
  flex-shrink: 0;
}

.btn-icon {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border: 1px solid #d1d5db;
  border-radius: 6px;
  background: white;
  cursor: pointer;
  font-size: 0.85rem;
  color: #22c55e;
  transition: all 0.15s;
}

.btn-icon:hover {
  background: #f0fdf4;
  border-color: #22c55e;
}

.btn-icon-danger {
  color: #ef4444;
}

.btn-icon-danger:hover {
  background: #fef2f2;
  border-color: #ef4444;
}

@media (max-width: 768px) {
  .header-actions {
    flex-wrap: wrap;
  }
  .notification-item {
    gap: 10px;
    padding: 12px;
  }
  .notif-icon { font-size: 1.2rem; }
  .notif-title { font-size: 0.9rem; }
  .notif-message { font-size: 0.82rem; }
  .notif-time { font-size: 0.75rem; }
}
</style>
