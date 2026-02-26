<script setup>
import { ref, onMounted, watch } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'

const { t } = useI18n()
const activeTab = ref('send')
const templates = ref([])
const logs = ref([])
const sending = ref(false)
const preview = ref('')

const sendForm = ref({
  to: '',
  subject: '',
  body: '',
  templateId: null,
  variables: '',
  relatedEntityType: '',
  relatedEntityId: null,
})

const activeTemplates = ref([])

async function loadTemplates() {
  try {
    const [all, active] = await Promise.all([api.getEmailTemplates(), api.getActiveEmailTemplates()])
    templates.value = all.data
    activeTemplates.value = active.data
  } catch (e) { console.error(e) }
}

async function loadLogs() {
  try {
    const res = await api.getEmailLogs()
    logs.value = res.data
  } catch (e) { console.error(e) }
}

onMounted(() => {
  loadTemplates()
  loadLogs()
})

watch(activeTab, (tab) => {
  if (tab === 'logs') loadLogs()
  if (tab === 'templates') loadTemplates()
})

function onTemplateSelect() {
  const tpl = activeTemplates.value.find(t => t.id === sendForm.value.templateId)
  if (tpl) {
    sendForm.value.subject = tpl.subject
    sendForm.value.body = tpl.body
  }
}

async function previewBody() {
  if (!sendForm.value.templateId) return
  try {
    let vars = {}
    if (sendForm.value.variables.trim()) {
      vars = JSON.parse(sendForm.value.variables)
    }
    const res = await api.previewTemplate({ templateId: sendForm.value.templateId, variables: vars })
    preview.value = res.data.preview
  } catch (e) {
    preview.value = t('emails.previewError')
  }
}

async function send() {
  sending.value = true
  try {
    if (sendForm.value.templateId) {
      let vars = {}
      if (sendForm.value.variables.trim()) {
        vars = JSON.parse(sendForm.value.variables)
      }
      await api.sendWithTemplate({
        templateId: sendForm.value.templateId,
        to: sendForm.value.to,
        variables: vars,
        relatedEntityType: sendForm.value.relatedEntityType || null,
        relatedEntityId: sendForm.value.relatedEntityId || null,
      })
    } else {
      await api.sendEmail({
        to: sendForm.value.to,
        subject: sendForm.value.subject,
        body: sendForm.value.body,
        relatedEntityType: sendForm.value.relatedEntityType || null,
        relatedEntityId: sendForm.value.relatedEntityId || null,
      })
    }
    alert(t('emails.sendSuccess'))
    sendForm.value = { to: '', subject: '', body: '', templateId: null, variables: '', relatedEntityType: '', relatedEntityId: null }
    preview.value = ''
    loadLogs()
  } catch (e) {
    alert(t('emails.sendFailed'))
  } finally {
    sending.value = false
  }
}

async function deleteTemplate(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteEmailTemplate(id)
    await loadTemplates()
  } catch (e) { console.error(e) }
}

function statusClass(status) {
  if (status === 'SENT' || status === 'DELIVERED') return 'badge-active'
  if (status === 'FAILED') return 'badge-danger'
  return 'badge-warning'
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('emails.title') }}</h2>
    </div>

    <div class="tab-bar">
      <button :class="{ active: activeTab === 'send' }" @click="activeTab = 'send'">{{ $t('emails.sendEmail') }}</button>
      <button :class="{ active: activeTab === 'templates' }" @click="activeTab = 'templates'">{{ $t('emails.templates') }}</button>
      <button :class="{ active: activeTab === 'logs' }" @click="activeTab = 'logs'">{{ $t('emails.logs') }}</button>
    </div>

    <!-- Send Email Tab -->
    <div v-if="activeTab === 'send'" class="card">
      <form @submit.prevent="send">
        <div class="form-group">
          <label>{{ $t('emails.useTemplate') }}</label>
          <select v-model="sendForm.templateId" class="form-control" @change="onTemplateSelect">
            <option :value="null">{{ $t('emails.noTemplate') }}</option>
            <option v-for="tpl in activeTemplates" :key="tpl.id" :value="tpl.id">{{ tpl.name }} ({{ tpl.category }})</option>
          </select>
        </div>

        <div class="form-group">
          <label>{{ $t('emails.to') }} *</label>
          <input v-model="sendForm.to" type="email" class="form-control" required />
        </div>

        <div v-if="sendForm.templateId" class="form-group">
          <label>{{ $t('emails.variables') }}</label>
          <textarea v-model="sendForm.variables" class="form-control code-input" rows="3" placeholder='{"customerName":"John","companyName":"Acme"}'></textarea>
          <small class="hint">{{ $t('emails.variablesHint') }}</small>
          <button type="button" class="btn btn-sm btn-secondary" style="margin-top:8px" @click="previewBody">{{ $t('emails.preview') }}</button>
        </div>

        <div v-if="preview" class="preview-box">
          <strong>{{ $t('emails.preview') }}:</strong>
          <pre>{{ preview }}</pre>
        </div>

        <div v-if="!sendForm.templateId" class="form-group">
          <label>{{ $t('emails.subject') }} *</label>
          <input v-model="sendForm.subject" class="form-control" :required="!sendForm.templateId" />
        </div>

        <div v-if="!sendForm.templateId" class="form-group">
          <label>{{ $t('emails.body') }} *</label>
          <textarea v-model="sendForm.body" class="form-control" rows="8" :required="!sendForm.templateId"></textarea>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('emails.relatedEntity') }}</label>
            <select v-model="sendForm.relatedEntityType" class="form-control">
              <option value="">{{ $t('common.none') }}</option>
              <option value="customer">{{ $t('common.customer') }}</option>
              <option value="deal">{{ $t('emails.deal') }}</option>
              <option value="quote">{{ $t('emails.quote') }}</option>
            </select>
          </div>
          <div class="form-group" v-if="sendForm.relatedEntityType">
            <label>{{ $t('emails.entityId') }}</label>
            <input v-model.number="sendForm.relatedEntityId" type="number" class="form-control" />
          </div>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary" :disabled="sending">
            {{ sending ? $t('emails.sending') : $t('emails.send') }}
          </button>
        </div>
      </form>
    </div>

    <!-- Templates Tab -->
    <div v-else-if="activeTab === 'templates'" class="card">
      <div style="display:flex;justify-content:flex-end;margin-bottom:16px">
        <router-link v-if="auth.isManager()" to="/emails/templates/new" class="btn btn-primary">{{ $t('emails.newTemplate') }}</router-link>
      </div>
      <table v-if="templates.length" class="table">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('emails.subject') }}</th>
            <th>{{ $t('emails.category') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="tpl in templates" :key="tpl.id">
            <td><strong>{{ tpl.name }}</strong></td>
            <td>{{ tpl.subject }}</td>
            <td><span class="badge badge-category">{{ tpl.category }}</span></td>
            <td>
              <span class="badge" :class="tpl.active ? 'badge-active' : 'badge-inactive'">
                {{ tpl.active ? $t('emails.active') : $t('emails.inactive') }}
              </span>
            </td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/emails/templates/${tpl.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="deleteTemplate(tpl.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state"><p>{{ $t('emails.noTemplates') }}</p></div>
    </div>

    <!-- Logs Tab -->
    <div v-else-if="activeTab === 'logs'" class="card">
      <table v-if="logs.length" class="table">
        <thead>
          <tr>
            <th>{{ $t('emails.to') }}</th>
            <th>{{ $t('emails.subject') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('emails.template') }}</th>
            <th>{{ $t('emails.sentAt') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="log in logs" :key="log.id">
            <td>{{ log.toAddress }}</td>
            <td>{{ log.subject }}</td>
            <td><span class="badge" :class="statusClass(log.status)">{{ log.status }}</span></td>
            <td>{{ log.templateName || '-' }}</td>
            <td>{{ log.sentAt ? new Date(log.sentAt).toLocaleString() : '-' }}</td>
          </tr>
        </tbody>
      </table>
      <div v-else class="empty-state"><p>{{ $t('emails.noLogs') }}</p></div>
    </div>
  </div>
</template>

<style scoped>
.tab-bar {
  display: flex;
  gap: 4px;
  margin-bottom: 24px;
  background: var(--card-bg, #1e293b);
  border-radius: 8px;
  padding: 4px;
  width: fit-content;
}
.tab-bar button {
  padding: 8px 20px;
  border: none;
  background: transparent;
  color: #94a3b8;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.9rem;
  font-weight: 500;
  transition: all 0.2s;
}
.tab-bar button.active { background: #3b82f6; color: #fff; }
.tab-bar button:hover:not(.active) { color: #f1f5f9; }
.code-input { font-family: monospace; font-size: 0.9rem; }
.hint { color: #94a3b8; font-size: 0.8rem; display: block; margin-top: 4px; }
.preview-box {
  background: rgba(59, 130, 246, 0.05);
  border: 1px solid rgba(59, 130, 246, 0.2);
  border-radius: 6px;
  padding: 16px;
  margin-bottom: 16px;
}
.preview-box pre { white-space: pre-wrap; color: #f1f5f9; margin: 8px 0 0; font-size: 0.9rem; }
.badge-category { background: #dbeafe; color: #1e40af; }
.badge-active { background: #d1fae5; color: #065f46; }
.badge-inactive { background: #fee2e2; color: #991b1b; }
.badge-danger { background: #fee2e2; color: #991b1b; }
.badge-warning { background: #fef3c7; color: #92400e; }

@media (max-width: 768px) {
  .tab-bar {
    width: 100%;
    overflow-x: auto;
    -webkit-overflow-scrolling: touch;
  }
  .tab-bar button {
    padding: 8px 14px;
    font-size: 0.82rem;
    white-space: nowrap;
  }
  .preview-box { padding: 10px; }
  .preview-box pre { font-size: 0.8rem; }
}
</style>
