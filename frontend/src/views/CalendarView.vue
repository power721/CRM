<script setup>
import { ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import FullCalendar from '@fullcalendar/vue3'
import dayGridPlugin from '@fullcalendar/daygrid'
import timeGridPlugin from '@fullcalendar/timegrid'
import interactionPlugin from '@fullcalendar/interaction'
import api from '../api.js'
import auth from '../auth.js'

const { t, locale } = useI18n()
const router = useRouter()
const calendarRef = ref(null)
const selectedEvent = ref(null)
const showDetail = ref(false)

const typeColors = {
  CALL: '#3b82f6',
  EMAIL: '#8b5cf6',
  MEETING: '#f59e0b',
  NOTE: '#64748b',
  TASK: '#10b981',
}

const localeMap = { en: 'en', zh: 'zh-cn', 'zh-TW': 'zh-tw', ja: 'ja', ko: 'ko' }

const calendarOptions = computed(() => ({
  plugins: [dayGridPlugin, timeGridPlugin, interactionPlugin],
  initialView: 'dayGridMonth',
  locale: localeMap[locale.value] || 'en',
  headerToolbar: {
    left: 'prev,next today',
    center: 'title',
    right: 'dayGridMonth,timeGridWeek,timeGridDay',
  },
  buttonText: {
    today: t('calendar.today'),
    month: t('calendar.month'),
    week: t('calendar.week'),
    day: t('calendar.day'),
  },
  events: fetchEvents,
  eventClick: handleEventClick,
  dateClick: handleDateClick,
  editable: false,
  selectable: true,
  dayMaxEvents: 3,
  height: 'auto',
  eventDisplay: 'block',
  eventTimeFormat: {
    hour: '2-digit',
    minute: '2-digit',
    hour12: false,
  },
}))

async function fetchEvents(info, successCallback, failureCallback) {
  try {
    const start = info.startStr.substring(0, 19)
    const end = info.endStr.substring(0, 19)
    const res = await api.getCalendarActivities(start, end)
    const events = res.data.map(a => ({
      id: String(a.id),
      title: a.subject,
      start: a.dueDate,
      backgroundColor: typeColors[a.type] || '#64748b',
      borderColor: typeColors[a.type] || '#64748b',
      textColor: '#fff',
      extendedProps: {
        type: a.type,
        completed: a.completed,
        description: a.description,
        customer: a.customer,
        activityId: a.id,
      },
      classNames: a.completed ? ['event-completed'] : [],
    }))
    successCallback(events)
  } catch (e) {
    console.error('Failed to load calendar events', e)
    failureCallback(e)
  }
}

function handleEventClick(info) {
  const props = info.event.extendedProps
  selectedEvent.value = {
    id: props.activityId,
    title: info.event.title,
    start: info.event.start,
    type: props.type,
    completed: props.completed,
    description: props.description,
    customer: props.customer,
  }
  showDetail.value = true
}

function handleDateClick(info) {
  if (auth.isManager()) {
    router.push('/activities/new')
  }
}

function closeDetail() {
  showDetail.value = false
  selectedEvent.value = null
}

function editActivity() {
  if (selectedEvent.value) {
    router.push(`/activities/${selectedEvent.value.id}/edit`)
  }
}

function formatDateTime(date) {
  if (!date) return '-'
  return new Date(date).toLocaleString()
}
</script>

<template>
  <div class="calendar-page">
    <div class="page-header">
      <h2>{{ $t('calendar.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/activities/new" class="btn btn-primary">{{ $t('calendar.newActivity') }}</router-link>
    </div>

    <div class="calendar-legend">
      <span class="legend-item"><span class="legend-dot" style="background:#3b82f6"></span>{{ $t('activities.types.CALL') }}</span>
      <span class="legend-item"><span class="legend-dot" style="background:#8b5cf6"></span>{{ $t('activities.types.EMAIL') }}</span>
      <span class="legend-item"><span class="legend-dot" style="background:#f59e0b"></span>{{ $t('activities.types.MEETING') }}</span>
      <span class="legend-item"><span class="legend-dot" style="background:#64748b"></span>{{ $t('activities.types.NOTE') }}</span>
      <span class="legend-item"><span class="legend-dot" style="background:#10b981"></span>{{ $t('activities.types.TASK') }}</span>
    </div>

    <div class="calendar-wrap">
      <FullCalendar ref="calendarRef" :options="calendarOptions" />
    </div>

    <!-- Event Detail Modal -->
    <div v-if="showDetail && selectedEvent" class="modal-overlay" @click.self="closeDetail">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ selectedEvent.title }}</h3>
          <button class="modal-close" @click="closeDetail">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-row">
            <span class="detail-label">{{ $t('calendar.type') }}:</span>
            <span class="badge" :style="{ background: typeColors[selectedEvent.type] }">{{ $t('activities.types.' + selectedEvent.type) }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">{{ $t('calendar.dateTime') }}:</span>
            <span>{{ formatDateTime(selectedEvent.start) }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">{{ $t('common.status') }}:</span>
            <span class="badge" :class="selectedEvent.completed ? 'badge-completed' : 'badge-pending'">
              {{ selectedEvent.completed ? $t('calendar.completed') : $t('calendar.pending') }}
            </span>
          </div>
          <div v-if="selectedEvent.customer" class="detail-row">
            <span class="detail-label">{{ $t('common.customer') }}:</span>
            <span>{{ selectedEvent.customer.name }}</span>
          </div>
          <div v-if="selectedEvent.description" class="detail-row">
            <span class="detail-label">{{ $t('common.description') }}:</span>
            <p class="detail-desc">{{ selectedEvent.description }}</p>
          </div>
        </div>
        <div class="modal-footer">
          <button v-if="auth.isManager()" class="btn btn-primary btn-sm" @click="editActivity">{{ $t('common.edit') }}</button>
          <button class="btn btn-secondary btn-sm" @click="closeDetail">{{ $t('common.close') }}</button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.calendar-page {
  max-width: 100%;
}

.calendar-legend {
  display: flex;
  gap: 16px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.legend-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 0.85rem;
  color: #94a3b8;
}

.legend-dot {
  width: 12px;
  height: 12px;
  border-radius: 3px;
  display: inline-block;
}

.calendar-wrap {
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 16px;
}

.calendar-wrap :deep(.fc) {
  --fc-border-color: rgba(255, 255, 255, 0.08);
  --fc-page-bg-color: transparent;
  --fc-neutral-bg-color: rgba(255, 255, 255, 0.02);
  --fc-today-bg-color: rgba(59, 130, 246, 0.08);
  --fc-event-border-color: transparent;
  color: #f1f5f9;
}

.calendar-wrap :deep(.fc .fc-button) {
  background: rgba(255, 255, 255, 0.08);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #f1f5f9;
  font-size: 0.85rem;
  padding: 4px 12px;
  text-transform: capitalize;
}

.calendar-wrap :deep(.fc .fc-button:hover) {
  background: rgba(255, 255, 255, 0.15);
}

.calendar-wrap :deep(.fc .fc-button-active),
.calendar-wrap :deep(.fc .fc-button.fc-button-active) {
  background: #3b82f6 !important;
  border-color: #3b82f6 !important;
}

.calendar-wrap :deep(.fc .fc-toolbar-title) {
  font-size: 1.2rem;
  font-weight: 600;
}

.calendar-wrap :deep(.fc .fc-col-header-cell) {
  padding: 8px 0;
  font-weight: 600;
  font-size: 0.85rem;
  color: #94a3b8;
}

.calendar-wrap :deep(.fc .fc-daygrid-day-number) {
  color: #94a3b8;
  font-size: 0.85rem;
  padding: 4px 8px;
}

.calendar-wrap :deep(.fc .fc-daygrid-day.fc-day-today .fc-daygrid-day-number) {
  color: #3b82f6;
  font-weight: 700;
}

.calendar-wrap :deep(.fc .fc-event) {
  border-radius: 4px;
  padding: 2px 6px;
  font-size: 0.8rem;
  cursor: pointer;
}

.calendar-wrap :deep(.fc .fc-event.event-completed) {
  opacity: 0.5;
  text-decoration: line-through;
}

.calendar-wrap :deep(.fc .fc-daygrid-more-link) {
  color: #3b82f6;
  font-size: 0.8rem;
}

.calendar-wrap :deep(.fc .fc-timegrid-slot) {
  height: 40px;
}

.calendar-wrap :deep(.fc .fc-timegrid-slot-label) {
  color: #64748b;
  font-size: 0.75rem;
}

/* Modal */
.modal-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.modal-card {
  background: var(--card-bg, #1e293b);
  border-radius: 12px;
  width: 420px;
  max-width: 90vw;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.4);
}

.modal-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px 12px;
}

.modal-header h3 {
  margin: 0;
  font-size: 1.1rem;
  color: #f1f5f9;
}

.modal-close {
  background: none;
  border: none;
  color: #94a3b8;
  font-size: 1.2rem;
  cursor: pointer;
  padding: 4px;
}

.modal-close:hover { color: #f1f5f9; }

.modal-body {
  padding: 12px 24px 20px;
}

.detail-row {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 12px;
}

.detail-label {
  color: #64748b;
  font-size: 0.85rem;
  min-width: 80px;
  flex-shrink: 0;
}

.detail-desc {
  margin: 0;
  color: #cbd5e1;
  font-size: 0.9rem;
  white-space: pre-wrap;
}

.badge-completed { background: #d1fae5; color: #065f46; }
.badge-pending { background: #fef3c7; color: #92400e; }

.modal-footer {
  padding: 12px 24px 20px;
  display: flex;
  gap: 8px;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .calendar-wrap { padding: 8px; }
  .calendar-wrap :deep(.fc .fc-toolbar) {
    flex-direction: column;
    gap: 8px;
    align-items: stretch;
  }
  .calendar-wrap :deep(.fc .fc-toolbar-title) {
    font-size: 1rem;
    text-align: center;
  }
  .calendar-wrap :deep(.fc .fc-button) {
    font-size: 0.75rem;
    padding: 4px 8px;
  }
  .calendar-wrap :deep(.fc .fc-col-header-cell) {
    font-size: 0.7rem;
  }
  .calendar-wrap :deep(.fc .fc-daygrid-day-number) {
    font-size: 0.75rem;
    padding: 2px 4px;
  }
  .calendar-wrap :deep(.fc .fc-event) {
    font-size: 0.7rem;
    padding: 1px 4px;
  }
  .calendar-legend { gap: 8px; }
  .legend-item { font-size: 0.75rem; }
  .legend-dot { width: 10px; height: 10px; }

  .modal-card { width: 100%; }
  .modal-header { padding: 14px 16px 8px; }
  .modal-body { padding: 8px 16px 14px; }
  .detail-label { min-width: 60px; font-size: 0.8rem; }
}
</style>
