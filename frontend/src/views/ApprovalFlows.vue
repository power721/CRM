<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const flows = ref([])
const stats = ref({})
const loading = ref(true)
const filterStatus = ref('')
const filterType = ref('')

const flowTypes = ['CONTRACT', 'DEAL', 'DISCOUNT', 'REFUND', 'EXPENSE', 'OTHER']
const statusColors = { PENDING: '#f59e0b', IN_PROGRESS: '#3b82f6', APPROVED: '#10b981', REJECTED: '#ef4444', CANCELLED: '#94a3b8' }

// Create modal
const showCreate = ref(false)
const form = ref({ title: '', type: 'CONTRACT', description: '', entityType: '', entityId: null, requesterId: null, approverId: null, approvalChain: '', totalSteps: 1 })
const users = ref([])

// Comment modal
const showComment = ref(false)
const commentAction = ref('')
const commentFlowId = ref(null)
const commentText = ref('')

async function load() {
  loading.value = true
  try {
    const params = {}
    if (filterStatus.value) params.status = filterStatus.value
    if (filterType.value) params.type = filterType.value
    const [flowsRes, statsRes] = await Promise.all([api.getApprovalFlows(params), api.getApprovalStats()])
    flows.value = flowsRes.data.content || flowsRes.data
    stats.value = statsRes.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadUsers() {
  try { users.value = (await api.getUsers()).data } catch (e) { console.error(e) }
}

function openCreate() {
  form.value = { title: '', type: 'CONTRACT', description: '', entityType: '', entityId: null, requesterId: null, approverId: null, approvalChain: '', totalSteps: 1 }
  showCreate.value = true
  if (!users.value.length) loadUsers()
}

async function create() {
  try { await api.createApprovalFlow(form.value); showCreate.value = false; await load() }
  catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

function openAction(id, action) {
  commentFlowId.value = id
  commentAction.value = action
  commentText.value = ''
  showComment.value = true
}

async function submitAction() {
  try {
    if (commentAction.value === 'approve') await api.approveFlow(commentFlowId.value, { comment: commentText.value })
    else await api.rejectFlow(commentFlowId.value, { comment: commentText.value })
    showComment.value = false
    await load()
  } catch (e) { console.error(e) }
}

async function cancelFlow(id) {
  if (!confirm(t('approval.confirmCancel'))) return
  try { await api.cancelFlow(id); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('approval.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('approval.newFlow') }}</button>
    </div>

    <!-- Stats -->
    <div class="stats-grid" v-if="stats">
      <div class="stat-card"><div class="stat-value" style="color:#f59e0b">{{ stats.pending || 0 }}</div><div class="stat-label">{{ $t('approval.statuses.PENDING') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#3b82f6">{{ stats.inProgress || 0 }}</div><div class="stat-label">{{ $t('approval.statuses.IN_PROGRESS') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#10b981">{{ stats.approved || 0 }}</div><div class="stat-label">{{ $t('approval.statuses.APPROVED') }}</div></div>
      <div class="stat-card"><div class="stat-value" style="color:#ef4444">{{ stats.rejected || 0 }}</div><div class="stat-label">{{ $t('approval.statuses.REJECTED') }}</div></div>
    </div>

    <!-- Filters -->
    <div class="filter-row">
      <select v-model="filterStatus" @change="load" class="form-control filter-input">
        <option value="">{{ $t('approval.allStatuses') }}</option>
        <option v-for="s in ['PENDING','IN_PROGRESS','APPROVED','REJECTED','CANCELLED']" :key="s" :value="s">{{ $t('approval.statuses.' + s) }}</option>
      </select>
      <select v-model="filterType" @change="load" class="form-control filter-input">
        <option value="">{{ $t('approval.allTypes') }}</option>
        <option v-for="tp in flowTypes" :key="tp" :value="tp">{{ $t('approval.types.' + tp) }}</option>
      </select>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <table class="data-table" v-if="flows.length">
      <thead><tr>
        <th>{{ $t('approval.flowTitle') }}</th>
        <th>{{ $t('common.type') }}</th>
        <th>{{ $t('common.status') }}</th>
        <th>{{ $t('approval.requester') }}</th>
        <th>{{ $t('approval.currentApprover') }}</th>
        <th>{{ $t('approval.step') }}</th>
        <th>{{ $t('common.actions') }}</th>
      </tr></thead>
      <tbody>
        <tr v-for="f in flows" :key="f.id">
          <td><strong>{{ f.title }}</strong><div v-if="f.description" class="desc-text">{{ f.description }}</div></td>
          <td><span class="type-badge">{{ $t('approval.types.' + f.type) }}</span></td>
          <td><span class="status-dot" :style="{ background: statusColors[f.status] }"></span> {{ $t('approval.statuses.' + f.status) }}</td>
          <td>{{ f.requester?.displayName || '-' }}</td>
          <td>{{ f.currentApprover?.displayName || '-' }}</td>
          <td>{{ f.currentStep }}/{{ f.totalSteps }}</td>
          <td class="action-btns">
            <template v-if="f.status === 'PENDING' || f.status === 'IN_PROGRESS'">
              <button class="btn btn-primary btn-sm" @click="openAction(f.id, 'approve')">{{ $t('approval.approve') }}</button>
              <button class="btn btn-danger btn-sm" @click="openAction(f.id, 'reject')">{{ $t('approval.reject') }}</button>
              <button class="btn btn-secondary btn-sm" @click="cancelFlow(f.id)">{{ $t('common.cancel') }}</button>
            </template>
            <span v-if="f.comment" class="comment-text" :title="f.comment">💬 {{ f.comment }}</span>
          </td>
        </tr>
      </tbody>
    </table>
    <div v-else-if="!loading" class="card empty-state"><p>{{ $t('approval.noFlows') }}</p></div>

    <!-- Create Modal -->
    <div v-if="showCreate" class="modal-overlay" @click.self="showCreate = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ $t('approval.newFlowTitle') }}</h3><button class="modal-close" @click="showCreate = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="create">
            <div class="form-group"><label>{{ $t('approval.flowTitle') }} *</label><input v-model="form.title" class="form-control" required /></div>
            <div class="form-group"><label>{{ $t('common.type') }}</label>
              <select v-model="form.type" class="form-control"><option v-for="tp in flowTypes" :key="tp" :value="tp">{{ $t('approval.types.' + tp) }}</option></select>
            </div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="form.description" class="form-control" rows="2"></textarea></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('approval.entityType') }}</label><input v-model="form.entityType" class="form-control" placeholder="Contract, Deal..." /></div>
              <div class="form-group"><label>{{ $t('approval.entityId') }}</label><input v-model.number="form.entityId" class="form-control" type="number" /></div>
            </div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('approval.approver') }}</label>
                <select v-model="form.approverId" class="form-control"><option :value="null">--</option><option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option></select>
              </div>
              <div class="form-group"><label>{{ $t('approval.totalSteps') }}</label><input v-model.number="form.totalSteps" class="form-control" type="number" min="1" /></div>
            </div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showCreate = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>

    <!-- Comment Modal -->
    <div v-if="showComment" class="modal-overlay" @click.self="showComment = false">
      <div class="modal-card modal-sm">
        <div class="modal-header"><h3>{{ commentAction === 'approve' ? $t('approval.approve') : $t('approval.reject') }}</h3><button class="modal-close" @click="showComment = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="submitAction">
            <div class="form-group"><label>{{ $t('approval.comment') }}</label><textarea v-model="commentText" class="form-control" rows="3"></textarea></div>
            <div class="form-actions">
              <button type="submit" class="btn" :class="commentAction === 'approve' ? 'btn-primary' : 'btn-danger'">{{ commentAction === 'approve' ? $t('approval.approve') : $t('approval.reject') }}</button>
              <button type="button" class="btn btn-secondary" @click="showComment = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.stats-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(140px, 1fr)); gap: 10px; margin-bottom: 16px; }
.stat-card { background: var(--card-bg, #1e293b); border-radius: 8px; padding: 14px 18px; }
.stat-value { font-size: 1.5rem; font-weight: 700; }
.stat-label { font-size: 0.78rem; color: #94a3b8; margin-top: 2px; }
.filter-row { display: flex; gap: 10px; margin-bottom: 16px; }
.filter-input { max-width: 180px; }
.type-badge { background: rgba(99, 102, 241, 0.15); color: #818cf8; padding: 2px 8px; border-radius: 8px; font-size: 0.72rem; font-weight: 600; }
.status-dot { display: inline-block; width: 8px; height: 8px; border-radius: 50%; margin-right: 4px; }
.desc-text { font-size: 0.75rem; color: #64748b; margin-top: 2px; }
.action-btns { display: flex; gap: 4px; flex-wrap: wrap; align-items: center; }
.comment-text { font-size: 0.72rem; color: #94a3b8; max-width: 120px; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 560px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-sm { width: 400px; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
