<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import AttachmentPanel from '../components/AttachmentPanel.vue'
import CommentSection from '../components/CommentSection.vue'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const customerId = computed(() => route.params.id)

const customer = ref(null)
const contacts = ref([])
const followUpRecords = ref([])
const followUpPlans = ref([])
const activities = ref([])
const loading = ref(true)
const activeTab = ref('timeline')
const users = ref([])

// Transfer modal
const showTransferModal = ref(false)
const transferUserId = ref(null)

// Follow-up record modal
const showFollowUpModal = ref(false)
const editingFollowUp = ref(null)
const followUpForm = ref({
  subject: '', type: 'CALL', content: '', followUpTime: '', duration: null, result: '', nextStep: '', contactId: null
})

// Follow-up plan modal
const showPlanModal = ref(false)
const editingPlan = ref(null)
const planForm = ref({
  subject: '', description: '', type: 'CALL', plannedTime: '', reminderTime: ''
})

// Tags
const allTags = ref([])
const showTagPopup = ref(false)

const tabs = ['timeline', 'followUps', 'plans', 'contacts', 'activities', 'attachments']

const statusColors = {
  LEAD: '#3b82f6', PROSPECT: '#8b5cf6', OPPORTUNITY: '#f59e0b',
  CUSTOMER: '#10b981', REPEAT: '#06b6d4', INACTIVE: '#6b7280'
}

const followUpTypeIcons = {
  CALL: '📞', EMAIL: '✉️', VISIT: '🚗', MEETING: '🤝', WECHAT: '💬', OTHER: '📋'
}

const planStatusColors = {
  PENDING: '#f59e0b', IN_PROGRESS: '#3b82f6', COMPLETED: '#10b981', CANCELLED: '#6b7280', OVERDUE: '#ef4444'
}

// Timeline: merge follow-up records + activities sorted by time desc
const timeline = computed(() => {
  const items = []
  for (const r of followUpRecords.value) {
    items.push({ ...r, _type: 'followUp', _time: r.followUpTime || r.createdAt })
  }
  for (const a of activities.value) {
    items.push({ ...a, _type: 'activity', _time: a.dueDate || a.createdAt })
  }
  items.sort((a, b) => new Date(b._time) - new Date(a._time))
  return items
})

async function loadAll() {
  loading.value = true
  try {
    const [cRes, ctRes, frRes, fpRes, aRes, tRes, uRes] = await Promise.all([
      api.getCustomer(customerId.value),
      api.getContacts({ customerId: customerId.value, size: 100 }),
      api.getFollowUpRecordsByCustomer(customerId.value),
      api.getFollowUpPlansByCustomer(customerId.value),
      api.getActivities({ customerId: customerId.value, size: 100 }),
      api.getTags(),
      api.getUsers()
    ])
    customer.value = cRes.data
    contacts.value = ctRes.data.content || ctRes.data
    followUpRecords.value = frRes.data
    followUpPlans.value = fpRes.data
    activities.value = aRes.data.content || aRes.data
    allTags.value = tRes.data
    users.value = uRes.data
  } catch (e) {
    console.error('Failed to load customer detail', e)
  } finally {
    loading.value = false
  }
}

// Follow-up Record CRUD
function openNewFollowUp() {
  editingFollowUp.value = null
  const now = new Date()
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset())
  followUpForm.value = {
    subject: '', type: 'CALL', content: '', followUpTime: now.toISOString().slice(0, 16),
    duration: null, result: '', nextStep: '', contactId: null
  }
  showFollowUpModal.value = true
}

function openEditFollowUp(record) {
  editingFollowUp.value = record
  followUpForm.value = {
    subject: record.subject, type: record.type, content: record.content || '',
    followUpTime: record.followUpTime ? record.followUpTime.slice(0, 16) : '',
    duration: record.duration, result: record.result || '', nextStep: record.nextStep || '',
    contactId: record.contact?.id || null
  }
  showFollowUpModal.value = true
}

async function saveFollowUp() {
  const data = {
    ...followUpForm.value,
    customerId: Number(customerId.value),
    followUpTime: followUpForm.value.followUpTime || null,
    duration: followUpForm.value.duration || null,
    contactId: followUpForm.value.contactId || null
  }
  try {
    if (editingFollowUp.value) {
      await api.updateFollowUpRecord(editingFollowUp.value.id, data)
    } else {
      await api.createFollowUpRecord(data)
    }
    showFollowUpModal.value = false
    await loadAll()
  } catch (e) {
    console.error('Failed to save follow-up', e)
    alert(t('common.saveFailed'))
  }
}

async function deleteFollowUp(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteFollowUpRecord(id)
    await loadAll()
  } catch (e) { console.error(e) }
}

// Follow-up Plan CRUD
function openNewPlan() {
  editingPlan.value = null
  const now = new Date()
  now.setMinutes(now.getMinutes() - now.getTimezoneOffset())
  const reminder = new Date(now.getTime() - 30 * 60000)
  planForm.value = {
    subject: '', description: '', type: 'CALL',
    plannedTime: now.toISOString().slice(0, 16),
    reminderTime: reminder.toISOString().slice(0, 16)
  }
  showPlanModal.value = true
}

function openEditPlan(plan) {
  editingPlan.value = plan
  planForm.value = {
    subject: plan.subject, description: plan.description || '', type: plan.type,
    plannedTime: plan.plannedTime ? plan.plannedTime.slice(0, 16) : '',
    reminderTime: plan.reminderTime ? plan.reminderTime.slice(0, 16) : ''
  }
  showPlanModal.value = true
}

async function savePlan() {
  const data = {
    ...planForm.value,
    customerId: Number(customerId.value),
    plannedTime: planForm.value.plannedTime || null,
    reminderTime: planForm.value.reminderTime || null
  }
  try {
    if (editingPlan.value) {
      await api.updateFollowUpPlan(editingPlan.value.id, data)
    } else {
      await api.createFollowUpPlan(data)
    }
    showPlanModal.value = false
    await loadAll()
  } catch (e) {
    console.error('Failed to save plan', e)
    alert(t('common.saveFailed'))
  }
}

async function completePlan(id) {
  try {
    await api.completeFollowUpPlan(id, {})
    await loadAll()
  } catch (e) { console.error(e) }
}

async function cancelPlan(id) {
  try {
    await api.cancelFollowUpPlan(id)
    await loadAll()
  } catch (e) { console.error(e) }
}

async function deletePlan(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteFollowUpPlan(id)
    await loadAll()
  } catch (e) { console.error(e) }
}

// Customer actions
async function releaseToPool() {
  if (!confirm(t('pool.release') + '?')) return
  try {
    await api.releaseCustomer(customerId.value)
    await loadAll()
  } catch (e) { console.error(e) }
}

async function doTransfer() {
  if (!transferUserId.value) return
  try {
    await api.transferCustomer(customerId.value, transferUserId.value)
    showTransferModal.value = false
    await loadAll()
  } catch (e) { console.error(e) }
}

// Tags
async function assignTag(tagId) {
  try {
    await api.addTagToCustomer(tagId, customerId.value)
    showTagPopup.value = false
    await loadAll()
  } catch (e) { console.error(e) }
}

async function removeTag(tagId) {
  try {
    await api.removeTagFromCustomer(tagId, customerId.value)
    await loadAll()
  } catch (e) { console.error(e) }
}

function formatDateTime(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleString()
}

function formatDate(dt) {
  if (!dt) return '-'
  return new Date(dt).toLocaleDateString()
}

onMounted(loadAll)
</script>

<template>
  <div v-if="loading" class="loading-state">{{ $t('common.loading') }}</div>
  <div v-else-if="!customer" class="empty-state"><p>Customer not found</p></div>
  <div v-else>
    <!-- Header -->
    <div class="detail-header">
      <div class="header-left">
        <router-link to="/customers" class="back-link">← {{ $t('customers.title') }}</router-link>
        <h2>{{ customer.name }}</h2>
        <span class="status-badge" :style="{ background: (statusColors[customer.status] || '#6b7280') + '22', color: statusColors[customer.status] || '#6b7280', border: '1px solid ' + (statusColors[customer.status] || '#6b7280') }">
          {{ customer.status ? $t('customers.status.' + customer.status) : '-' }}
        </span>
      </div>
      <div class="header-actions">
        <router-link :to="`/customers/${customer.id}/edit`" class="btn btn-secondary">{{ $t('common.edit') }}</router-link>
        <button v-if="auth.isManager() && !customer.inPool" class="btn" style="background:#f59e0b;color:#fff" @click="releaseToPool">{{ $t('pool.release') }}</button>
        <button v-if="auth.isManager()" class="btn" style="background:#8b5cf6;color:#fff" @click="showTransferModal = true">{{ $t('pool.transfer') }}</button>
      </div>
    </div>

    <!-- Info Cards -->
    <div class="info-grid">
      <div class="info-card">
        <div class="info-label">{{ $t('customers.company') }}</div>
        <div class="info-value">{{ customer.company || '-' }}</div>
      </div>
      <div class="info-card">
        <div class="info-label">{{ $t('common.email') }}</div>
        <div class="info-value">{{ customer.email || '-' }}</div>
      </div>
      <div class="info-card">
        <div class="info-label">{{ $t('common.phone') }}</div>
        <div class="info-value">{{ customer.phone || '-' }}</div>
      </div>
      <div class="info-card">
        <div class="info-label">{{ $t('customers.source') }}</div>
        <div class="info-value">{{ customer.source ? $t('customers.sources.' + customer.source) : '-' }}</div>
      </div>
      <div class="info-card">
        <div class="info-label">{{ $t('customers.owner') }}</div>
        <div class="info-value">{{ customer.owner?.displayName || '-' }}</div>
      </div>
      <div class="info-card">
        <div class="info-label">{{ $t('customers.industry') }}</div>
        <div class="info-value">{{ customer.industry || '-' }}</div>
      </div>
    </div>

    <!-- Tags -->
    <div class="tags-section">
      <span class="section-label">{{ $t('tags.tags') }}:</span>
      <span v-for="tag in customer.tags" :key="tag.id" class="tag-badge" :style="{ background: (tag.color || '#3b82f6') + '22', color: tag.color || '#3b82f6', border: '1px solid ' + (tag.color || '#3b82f6') }">
        {{ tag.name }}
        <button v-if="auth.isManager()" class="tag-remove" :style="{ color: tag.color || '#3b82f6' }" @click="removeTag(tag.id)">✕</button>
      </span>
      <button v-if="auth.isManager()" class="tag-add-btn" @click="showTagPopup = true" :title="$t('tags.addTag')">+</button>
    </div>

    <!-- Notes -->
    <div v-if="customer.notes" class="notes-section card">
      <strong>{{ $t('common.notes') }}:</strong>
      <p>{{ customer.notes }}</p>
    </div>

    <!-- Tabs -->
    <div class="tab-bar">
      <button v-for="tab in tabs" :key="tab" class="tab-btn" :class="{ active: activeTab === tab }" @click="activeTab = tab">
        {{ $t('customerDetail.tabs.' + tab) }}
      </button>
    </div>

    <!-- Timeline Tab -->
    <div v-if="activeTab === 'timeline'" class="tab-content">
      <div class="timeline-header">
        <h3>{{ $t('customerDetail.timeline') }}</h3>
        <button class="btn btn-primary btn-sm" @click="openNewFollowUp">{{ $t('followUp.newRecord') }}</button>
      </div>
      <div v-if="timeline.length" class="timeline">
        <div v-for="item in timeline" :key="item._type + '-' + item.id" class="timeline-item">
          <div class="timeline-dot" :class="item._type"></div>
          <div class="timeline-card">
            <div class="timeline-meta">
              <span class="timeline-type-icon">{{ item._type === 'followUp' ? (followUpTypeIcons[item.type] || '📋') : '📌' }}</span>
              <span class="timeline-type">{{ item._type === 'followUp' ? $t('followUp.types.' + item.type) : $t('activities.types.' + item.type) }}</span>
              <span class="timeline-time">{{ formatDateTime(item._time) }}</span>
              <span v-if="item._type === 'followUp' && item.user" class="timeline-user">{{ item.user.displayName }}</span>
            </div>
            <div class="timeline-subject"><strong>{{ item.subject }}</strong></div>
            <div v-if="item._type === 'followUp' && item.content" class="timeline-content">{{ item.content }}</div>
            <div v-if="item._type === 'followUp' && item.result" class="timeline-result">
              <span class="result-label">{{ $t('followUp.result') }}:</span> {{ item.result }}
            </div>
            <div v-if="item._type === 'followUp' && item.nextStep" class="timeline-next">
              <span class="result-label">{{ $t('followUp.nextStep') }}:</span> {{ item.nextStep }}
            </div>
            <div v-if="item._type === 'activity' && item.description" class="timeline-content">{{ item.description }}</div>
            <div v-if="item._type === 'followUp'" class="timeline-actions">
              <button class="btn btn-secondary btn-xs" @click="openEditFollowUp(item)">{{ $t('common.edit') }}</button>
              <button class="btn btn-danger btn-xs" @click="deleteFollowUp(item.id)">{{ $t('common.delete') }}</button>
            </div>
          </div>
        </div>
      </div>
      <div v-else class="empty-hint">{{ $t('customerDetail.noTimeline') }}</div>
    </div>

    <!-- Follow-ups Tab -->
    <div v-if="activeTab === 'followUps'" class="tab-content">
      <div class="tab-header">
        <h3>{{ $t('followUp.records') }}</h3>
        <button class="btn btn-primary btn-sm" @click="openNewFollowUp">{{ $t('followUp.newRecord') }}</button>
      </div>
      <table class="data-table" v-if="followUpRecords.length">
        <thead>
          <tr>
            <th>{{ $t('followUp.type') }}</th>
            <th>{{ $t('followUp.subject') }}</th>
            <th>{{ $t('followUp.time') }}</th>
            <th>{{ $t('followUp.duration') }}</th>
            <th>{{ $t('followUp.contact') }}</th>
            <th>{{ $t('followUp.result') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in followUpRecords" :key="r.id">
            <td><span class="type-icon">{{ followUpTypeIcons[r.type] || '📋' }}</span> {{ $t('followUp.types.' + r.type) }}</td>
            <td><strong>{{ r.subject }}</strong></td>
            <td>{{ formatDateTime(r.followUpTime) }}</td>
            <td>{{ r.duration ? r.duration + ' min' : '-' }}</td>
            <td>{{ r.contact?.name || '-' }}</td>
            <td>{{ r.result || '-' }}</td>
            <td class="actions">
              <button class="btn btn-secondary btn-sm" @click="openEditFollowUp(r)">{{ $t('common.edit') }}</button>
              <button class="btn btn-danger btn-sm" @click="deleteFollowUp(r.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-hint">{{ $t('followUp.noRecords') }}</div>
    </div>

    <!-- Plans Tab -->
    <div v-if="activeTab === 'plans'" class="tab-content">
      <div class="tab-header">
        <h3>{{ $t('followUp.plans') }}</h3>
        <button class="btn btn-primary btn-sm" @click="openNewPlan">{{ $t('followUp.newPlan') }}</button>
      </div>
      <div v-if="followUpPlans.length" class="plan-list">
        <div v-for="p in followUpPlans" :key="p.id" class="plan-card" :class="'plan-' + p.status.toLowerCase()">
          <div class="plan-header">
            <span class="plan-type-icon">{{ followUpTypeIcons[p.type] || '📋' }}</span>
            <strong>{{ p.subject }}</strong>
            <span class="plan-status-badge" :style="{ background: (planStatusColors[p.status] || '#6b7280') + '22', color: planStatusColors[p.status] || '#6b7280' }">
              {{ $t('followUp.planStatus.' + p.status) }}
            </span>
          </div>
          <div v-if="p.description" class="plan-desc">{{ p.description }}</div>
          <div class="plan-meta">
            <span>📅 {{ $t('followUp.plannedTime') }}: {{ formatDateTime(p.plannedTime) }}</span>
            <span v-if="p.reminderTime">🔔 {{ $t('followUp.reminderTime') }}: {{ formatDateTime(p.reminderTime) }}</span>
            <span v-if="p.user">👤 {{ p.user.displayName }}</span>
          </div>
          <div v-if="p.completedAt" class="plan-completed">
            ✅ {{ $t('followUp.completedAt') }}: {{ formatDateTime(p.completedAt) }}
            <span v-if="p.completionNotes"> - {{ p.completionNotes }}</span>
          </div>
          <div class="plan-actions">
            <button v-if="p.status === 'PENDING' || p.status === 'OVERDUE'" class="btn btn-primary btn-xs" @click="completePlan(p.id)">{{ $t('followUp.complete') }}</button>
            <button v-if="p.status === 'PENDING'" class="btn btn-secondary btn-xs" @click="openEditPlan(p)">{{ $t('common.edit') }}</button>
            <button v-if="p.status === 'PENDING'" class="btn btn-xs" style="background:#6b7280;color:#fff" @click="cancelPlan(p.id)">{{ $t('common.cancel') }}</button>
            <button class="btn btn-danger btn-xs" @click="deletePlan(p.id)">{{ $t('common.delete') }}</button>
          </div>
        </div>
      </div>
      <div v-else class="empty-hint">{{ $t('followUp.noPlans') }}</div>
    </div>

    <!-- Contacts Tab -->
    <div v-if="activeTab === 'contacts'" class="tab-content">
      <div class="tab-header">
        <h3>{{ $t('contacts.title') }}</h3>
        <router-link :to="`/contacts/new?customerId=${customerId}`" class="btn btn-primary btn-sm">{{ $t('contacts.newContact') }}</router-link>
      </div>
      <table class="data-table" v-if="contacts.length">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('common.email') }}</th>
            <th>{{ $t('common.phone') }}</th>
            <th>{{ $t('contacts.position') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="c in contacts" :key="c.id">
            <td><strong>{{ c.name }}</strong></td>
            <td>{{ c.email || '-' }}</td>
            <td>{{ c.phone || '-' }}</td>
            <td>{{ c.position || '-' }}</td>
            <td class="actions">
              <router-link :to="`/contacts/${c.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-hint">{{ $t('contacts.noContacts') }}</div>
    </div>

    <!-- Activities Tab -->
    <div v-if="activeTab === 'activities'" class="tab-content">
      <div class="tab-header">
        <h3>{{ $t('activities.title') }}</h3>
        <router-link :to="`/activities/new?customerId=${customerId}`" class="btn btn-primary btn-sm">{{ $t('activities.newActivity') }}</router-link>
      </div>
      <table class="data-table" v-if="activities.length">
        <thead>
          <tr>
            <th>{{ $t('common.type') }}</th>
            <th>{{ $t('activities.subject') }}</th>
            <th>{{ $t('activities.dueDate') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in activities" :key="a.id">
            <td>{{ $t('activities.types.' + a.type) }}</td>
            <td><strong>{{ a.subject }}</strong></td>
            <td>{{ formatDateTime(a.dueDate) }}</td>
            <td><span :class="a.completed ? 'badge-completed' : 'badge-pending'">{{ a.completed ? $t('common.completed') : $t('common.pending') }}</span></td>
            <td class="actions">
              <router-link :to="`/activities/${a.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-hint">{{ $t('activities.noActivities') }}</div>
    </div>

    <!-- Attachments Tab -->
    <div v-if="activeTab === 'attachments'" class="tab-content">
      <AttachmentPanel entityType="customer" :entityId="customerId" />
      <CommentSection entityType="customer" :entityId="customerId" />
    </div>

    <!-- Follow-up Record Modal -->
    <div v-if="showFollowUpModal" class="modal-overlay" @click.self="showFollowUpModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header">
          <h3>{{ editingFollowUp ? $t('followUp.editRecord') : $t('followUp.newRecord') }}</h3>
          <button class="modal-close" @click="showFollowUpModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveFollowUp">
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('followUp.subject') }} *</label>
                <input v-model="followUpForm.subject" class="form-control" required />
              </div>
              <div class="form-group">
                <label>{{ $t('followUp.type') }}</label>
                <select v-model="followUpForm.type" class="form-control">
                  <option v-for="ft in ['CALL','EMAIL','VISIT','MEETING','WECHAT','OTHER']" :key="ft" :value="ft">{{ $t('followUp.types.' + ft) }}</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('followUp.time') }}</label>
                <input v-model="followUpForm.followUpTime" type="datetime-local" class="form-control" />
              </div>
              <div class="form-group">
                <label>{{ $t('followUp.duration') }} (min)</label>
                <input v-model.number="followUpForm.duration" type="number" class="form-control" min="0" />
              </div>
            </div>
            <div class="form-group">
              <label>{{ $t('followUp.contact') }}</label>
              <select v-model="followUpForm.contactId" class="form-control">
                <option :value="null">{{ $t('common.none') }}</option>
                <option v-for="c in contacts" :key="c.id" :value="c.id">{{ c.name }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>{{ $t('followUp.content') }}</label>
              <textarea v-model="followUpForm.content" class="form-control" rows="3"></textarea>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('followUp.result') }}</label>
                <input v-model="followUpForm.result" class="form-control" />
              </div>
              <div class="form-group">
                <label>{{ $t('followUp.nextStep') }}</label>
                <input v-model="followUpForm.nextStep" class="form-control" />
              </div>
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ $t('common.save') }}</button>
              <button type="button" class="btn btn-secondary" @click="showFollowUpModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Follow-up Plan Modal -->
    <div v-if="showPlanModal" class="modal-overlay" @click.self="showPlanModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header">
          <h3>{{ editingPlan ? $t('followUp.editPlan') : $t('followUp.newPlan') }}</h3>
          <button class="modal-close" @click="showPlanModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="savePlan">
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('followUp.subject') }} *</label>
                <input v-model="planForm.subject" class="form-control" required />
              </div>
              <div class="form-group">
                <label>{{ $t('followUp.type') }}</label>
                <select v-model="planForm.type" class="form-control">
                  <option v-for="ft in ['CALL','EMAIL','VISIT','MEETING','WECHAT','OTHER']" :key="ft" :value="ft">{{ $t('followUp.types.' + ft) }}</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('followUp.plannedTime') }} *</label>
                <input v-model="planForm.plannedTime" type="datetime-local" class="form-control" required />
              </div>
              <div class="form-group">
                <label>{{ $t('followUp.reminderTime') }}</label>
                <input v-model="planForm.reminderTime" type="datetime-local" class="form-control" />
              </div>
            </div>
            <div class="form-group">
              <label>{{ $t('common.description') }}</label>
              <textarea v-model="planForm.description" class="form-control" rows="3"></textarea>
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ $t('common.save') }}</button>
              <button type="button" class="btn btn-secondary" @click="showPlanModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- Transfer Modal -->
    <div v-if="showTransferModal" class="modal-overlay" @click.self="showTransferModal = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('pool.transfer') }}</h3>
          <button class="modal-close" @click="showTransferModal = false">✕</button>
        </div>
        <div class="modal-body">
          <select v-model="transferUserId" class="form-control">
            <option :value="null" disabled>{{ $t('pool.selectUser') }}</option>
            <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
          </select>
          <div style="margin-top:12px;display:flex;gap:8px;justify-content:flex-end">
            <button class="btn btn-secondary" @click="showTransferModal = false">{{ $t('common.cancel') }}</button>
            <button class="btn btn-primary" :disabled="!transferUserId" @click="doTransfer">{{ $t('pool.transfer') }}</button>
          </div>
        </div>
      </div>
    </div>

    <!-- Tag Popup -->
    <div v-if="showTagPopup" class="modal-overlay" @click.self="showTagPopup = false">
      <div class="modal-card">
        <div class="modal-header">
          <h3>{{ $t('tags.addTag') }}</h3>
          <button class="modal-close" @click="showTagPopup = false">✕</button>
        </div>
        <div class="modal-body">
          <div v-if="allTags.length" class="tag-list">
            <button v-for="tag in allTags" :key="tag.id" class="tag-option" :style="{ background: (tag.color || '#3b82f6') + '22', color: tag.color || '#3b82f6', border: '1px solid ' + (tag.color || '#3b82f6') }" @click="assignTag(tag.id)">{{ tag.name }}</button>
          </div>
          <p v-else class="empty-hint">{{ $t('tags.noTags') }}</p>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.loading-state { padding: 40px; text-align: center; color: #94a3b8; }

.detail-header {
  display: flex; justify-content: space-between; align-items: flex-start;
  margin-bottom: 20px; flex-wrap: wrap; gap: 12px;
}
.header-left { display: flex; flex-direction: column; gap: 6px; }
.header-left h2 { margin: 0; font-size: 1.5rem; display: flex; align-items: center; gap: 12px; }
.back-link { color: #64748b; text-decoration: none; font-size: 0.85rem; }
.back-link:hover { color: #3b82f6; }
.header-actions { display: flex; gap: 8px; flex-wrap: wrap; }

.status-badge {
  display: inline-block; padding: 3px 12px; border-radius: 16px;
  font-size: 0.78rem; font-weight: 600;
}

.info-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 12px; margin-bottom: 16px;
}
.info-card {
  background: var(--card-bg, #1e293b); padding: 14px 18px;
  border-radius: 10px; border: 1px solid #334155;
}
.info-label { font-size: 0.75rem; color: #64748b; text-transform: uppercase; letter-spacing: 0.05em; margin-bottom: 4px; }
.info-value { font-size: 0.95rem; color: #e2e8f0; font-weight: 500; }

.tags-section {
  display: flex; align-items: center; gap: 8px; flex-wrap: wrap;
  margin-bottom: 16px; padding: 8px 0;
}
.section-label { color: #94a3b8; font-size: 0.85rem; font-weight: 600; }
.tag-badge {
  display: inline-flex; align-items: center; gap: 4px;
  padding: 2px 10px; border-radius: 12px; font-size: 0.78rem; font-weight: 500;
}
.tag-remove { background: none; border: none; cursor: pointer; font-size: 0.7rem; padding: 0; line-height: 1; opacity: 0.6; }
.tag-remove:hover { opacity: 1; }
.tag-add-btn {
  width: 24px; height: 24px; border-radius: 50%; border: 1px dashed #64748b;
  background: transparent; color: #64748b; font-size: 0.9rem; cursor: pointer;
  display: flex; align-items: center; justify-content: center;
}
.tag-add-btn:hover { border-color: #3b82f6; color: #3b82f6; }

.notes-section { margin-bottom: 16px; padding: 14px 18px; }
.notes-section p { margin: 6px 0 0; color: #cbd5e1; white-space: pre-wrap; }

.tab-bar {
  display: flex; gap: 0; border-bottom: 2px solid #334155;
  margin-bottom: 16px; overflow-x: auto;
}
.tab-btn {
  padding: 10px 20px; border: none; background: transparent;
  color: #94a3b8; font-size: 0.9rem; font-weight: 500; cursor: pointer;
  border-bottom: 2px solid transparent; margin-bottom: -2px;
  white-space: nowrap; font-family: inherit;
}
.tab-btn:hover { color: #e2e8f0; }
.tab-btn.active { color: #38bdf8; border-bottom-color: #38bdf8; }

.tab-content { min-height: 200px; }
.tab-header, .timeline-header {
  display: flex; justify-content: space-between; align-items: center;
  margin-bottom: 16px;
}
.tab-header h3, .timeline-header h3 { margin: 0; font-size: 1.1rem; color: #e2e8f0; }

/* Timeline */
.timeline { position: relative; padding-left: 28px; }
.timeline::before {
  content: ''; position: absolute; left: 10px; top: 0; bottom: 0;
  width: 2px; background: #334155;
}
.timeline-item { position: relative; margin-bottom: 20px; }
.timeline-dot {
  position: absolute; left: -24px; top: 8px;
  width: 12px; height: 12px; border-radius: 50%; border: 2px solid #334155;
}
.timeline-dot.followUp { background: #3b82f6; border-color: #3b82f6; }
.timeline-dot.activity { background: #f59e0b; border-color: #f59e0b; }
.timeline-card {
  background: var(--card-bg, #1e293b); border: 1px solid #334155;
  border-radius: 10px; padding: 14px 18px;
}
.timeline-meta {
  display: flex; align-items: center; gap: 10px; flex-wrap: wrap;
  font-size: 0.8rem; color: #64748b; margin-bottom: 6px;
}
.timeline-type-icon { font-size: 1rem; }
.timeline-type { font-weight: 600; color: #94a3b8; }
.timeline-time { color: #64748b; }
.timeline-user { color: #8b5cf6; }
.timeline-subject { color: #e2e8f0; margin-bottom: 4px; }
.timeline-content { color: #94a3b8; font-size: 0.88rem; margin-bottom: 4px; white-space: pre-wrap; }
.timeline-result, .timeline-next { font-size: 0.83rem; color: #cbd5e1; margin-bottom: 2px; }
.result-label { color: #64748b; font-weight: 600; }
.timeline-actions { display: flex; gap: 6px; margin-top: 8px; }

/* Plans */
.plan-list { display: flex; flex-direction: column; gap: 12px; }
.plan-card {
  background: var(--card-bg, #1e293b); border: 1px solid #334155;
  border-radius: 10px; padding: 14px 18px; border-left: 3px solid #334155;
}
.plan-card.plan-pending { border-left-color: #f59e0b; }
.plan-card.plan-in_progress { border-left-color: #3b82f6; }
.plan-card.plan-completed { border-left-color: #10b981; }
.plan-card.plan-cancelled { border-left-color: #6b7280; }
.plan-card.plan-overdue { border-left-color: #ef4444; }
.plan-header { display: flex; align-items: center; gap: 10px; margin-bottom: 6px; color: #e2e8f0; }
.plan-type-icon { font-size: 1rem; }
.plan-status-badge { padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.plan-desc { color: #94a3b8; font-size: 0.88rem; margin-bottom: 6px; }
.plan-meta { display: flex; gap: 16px; flex-wrap: wrap; font-size: 0.82rem; color: #64748b; margin-bottom: 6px; }
.plan-completed { font-size: 0.82rem; color: #10b981; margin-bottom: 6px; }
.plan-actions { display: flex; gap: 6px; }

.badge-completed { color: #10b981; font-weight: 600; }
.badge-pending { color: #f59e0b; font-weight: 600; }

.empty-hint { color: #64748b; font-size: 0.9rem; text-align: center; padding: 32px 0; }

/* Buttons */
.btn-xs { padding: 3px 10px; font-size: 0.75rem; border-radius: 6px; }

/* Modals */
.modal-overlay {
  position: fixed; inset: 0; background: rgba(0,0,0,0.6);
  display: flex; align-items: center; justify-content: center; z-index: 1000;
}
.modal-card {
  background: var(--card-bg, #1e293b); border-radius: 12px;
  width: 400px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4);
}
.modal-wide { width: 560px; }
.modal-header {
  display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px;
}
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-close:hover { color: #f1f5f9; }
.modal-body { padding: 12px 24px 20px; }

.tag-list { display: flex; flex-wrap: wrap; gap: 8px; }
.tag-option {
  padding: 6px 14px; border-radius: 16px; cursor: pointer;
  font-size: 0.85rem; font-weight: 500; transition: all 0.15s;
}
.tag-option:hover { transform: scale(1.05); }

.type-icon { font-size: 1rem; }

@media (max-width: 768px) {
  .info-grid { grid-template-columns: 1fr 1fr; }
  .detail-header { flex-direction: column; }
}
</style>
