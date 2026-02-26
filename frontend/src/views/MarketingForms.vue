<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'

const { t } = useI18n()

const forms = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)

// Form editor modal
const showModal = ref(false)
const editingId = ref(null)
const users = ref([])
const campaigns = ref([])
const channels = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'SOCIAL_MEDIA', 'EXHIBITION', 'FORM', 'OTHER']

const defaultFields = [
  { name: 'name', label: 'Name', type: 'text', required: true },
  { name: 'email', label: 'Email', type: 'email', required: true },
  { name: 'phone', label: 'Phone', type: 'tel', required: false },
  { name: 'company', label: 'Company', type: 'text', required: false },
  { name: 'message', label: 'Message', type: 'textarea', required: false },
]

const formData = ref({
  name: '', description: '', fieldsJson: JSON.stringify(defaultFields, null, 2),
  active: true, redirectUrl: '', channel: 'FORM', ownerId: null, campaignId: null
})

const isEditMode = computed(() => editingId.value !== null)

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: 'createdAt,desc' }
    const res = await api.getMarketingForms(params)
    forms.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }

async function openCreate() {
  editingId.value = null
  formData.value = {
    name: '', description: '', fieldsJson: JSON.stringify(defaultFields, null, 2),
    active: true, redirectUrl: '', channel: 'FORM', ownerId: null, campaignId: null
  }
  try {
    const [uRes, cRes] = await Promise.all([api.getUsers(), api.getCampaigns({ size: 100 })])
    users.value = uRes.data
    campaigns.value = cRes.data.content || []
  } catch (e) { console.error(e) }
  showModal.value = true
}

async function openEdit(form) {
  editingId.value = form.id
  formData.value = {
    name: form.name, description: form.description || '',
    fieldsJson: form.fieldsJson || JSON.stringify(defaultFields, null, 2),
    active: form.active, redirectUrl: form.redirectUrl || '',
    channel: form.channel || 'FORM', ownerId: form.owner?.id || null,
    campaignId: form.campaign?.id || null
  }
  try {
    const [uRes, cRes] = await Promise.all([api.getUsers(), api.getCampaigns({ size: 100 })])
    users.value = uRes.data
    campaigns.value = cRes.data.content || []
  } catch (e) { console.error(e) }
  showModal.value = true
}

async function save() {
  try {
    if (isEditMode.value) {
      await api.updateMarketingForm(editingId.value, formData.value)
    } else {
      await api.createMarketingForm(formData.value)
    }
    showModal.value = false
    await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteMarketingForm(id); await load() } catch (e) { console.error(e) }
}

function copyEmbedUrl(id) {
  const url = window.location.origin + '/api/marketing-forms/' + id + '/submit'
  navigator.clipboard.writeText(url).then(() => alert(t('marketingForm.copied')))
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('marketingForm.title') }}</h2>
      <button v-if="auth.isManager()" class="btn btn-primary" @click="openCreate">{{ $t('marketingForm.newForm') }}</button>
    </div>

    <div class="card">
      <table class="data-table" v-if="forms.length">
        <thead>
          <tr>
            <th>{{ $t('common.name') }}</th>
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('marketingForm.submissions') }}</th>
            <th>{{ $t('campaign.channel') }}</th>
            <th>{{ $t('campaign.title') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="f in forms" :key="f.id">
            <td><strong>{{ f.name }}</strong></td>
            <td>
              <span class="status-badge" :style="{ background: f.active ? '#10b98122' : '#6b728022', color: f.active ? '#10b981' : '#6b7280' }">
                {{ f.active ? $t('marketingForm.active') : $t('marketingForm.inactive') }}
              </span>
            </td>
            <td>{{ f.submissionCount }}</td>
            <td>{{ f.channel ? $t('leads.sources.' + f.channel) : '-' }}</td>
            <td>{{ f.campaign?.name || '-' }}</td>
            <td class="actions">
              <button v-if="auth.isManager()" class="btn btn-secondary btn-sm" @click="openEdit(f)">{{ $t('common.edit') }}</button>
              <button class="btn btn-sm" style="background:#8b5cf6;color:#fff" @click="copyEmbedUrl(f.id)">{{ $t('marketingForm.copyUrl') }}</button>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(f.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('marketingForm.noForms') }}</p>
        <button class="btn btn-primary" @click="openCreate">{{ $t('marketingForm.addFirst') }}</button>
      </div>
      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>

    <!-- Form Editor Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header">
          <h3>{{ isEditMode ? $t('marketingForm.editForm') : $t('marketingForm.newFormTitle') }}</h3>
          <button class="modal-close" @click="showModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('common.name') }} *</label>
                <input v-model="formData.name" class="form-control" required />
              </div>
              <div class="form-group">
                <label>{{ $t('campaign.channel') }}</label>
                <select v-model="formData.channel" class="form-control">
                  <option v-for="ch in channels" :key="ch" :value="ch">{{ $t('leads.sources.' + ch) }}</option>
                </select>
              </div>
            </div>
            <div class="form-row">
              <div class="form-group">
                <label>{{ $t('customers.owner') }}</label>
                <select v-model="formData.ownerId" class="form-control">
                  <option :value="null">{{ $t('common.none') }}</option>
                  <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
                </select>
              </div>
              <div class="form-group">
                <label>{{ $t('campaign.title') }}</label>
                <select v-model="formData.campaignId" class="form-control">
                  <option :value="null">{{ $t('common.none') }}</option>
                  <option v-for="c in campaigns" :key="c.id" :value="c.id">{{ c.name }}</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label>{{ $t('marketingForm.redirectUrl') }}</label>
              <input v-model="formData.redirectUrl" class="form-control" placeholder="https://..." />
            </div>
            <div class="form-group">
              <label>{{ $t('marketingForm.fieldsJson') }}</label>
              <textarea v-model="formData.fieldsJson" class="form-control code-textarea" rows="8"></textarea>
            </div>
            <div class="form-group">
              <label>{{ $t('common.description') }}</label>
              <textarea v-model="formData.description" class="form-control" rows="2"></textarea>
            </div>
            <div class="form-group">
              <label class="checkbox-label">
                <input type="checkbox" v-model="formData.active" /> {{ $t('marketingForm.active') }}
              </label>
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ isEditMode ? $t('common.update') : $t('common.create') }}</button>
              <button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.75rem; font-weight: 600; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-wide { width: 640px; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
.code-textarea { font-family: 'Consolas', 'Monaco', monospace; font-size: 0.82rem; }
.checkbox-label { display: flex; align-items: center; gap: 8px; cursor: pointer; }
</style>
