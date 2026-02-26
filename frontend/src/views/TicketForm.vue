<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const customers = ref([])
const users = ref([])
const slaPolicies = ref([])

const types = ['QUESTION', 'BUG', 'FEATURE_REQUEST', 'COMPLAINT', 'TASK']
const priorities = ['LOW', 'MEDIUM', 'HIGH', 'URGENT']

const form = ref({
  title: '', description: '', type: 'QUESTION', priority: 'MEDIUM',
  customerId: null, assigneeId: null, slaPolicyId: null, resolution: ''
})

onMounted(async () => {
  try {
    const [cRes, uRes, sRes] = await Promise.all([api.getCustomers(), api.getUsers(), api.getActiveSlaPolicies()])
    customers.value = cRes.data?.content || cRes.data || []
    users.value = uRes.data
    slaPolicies.value = sRes.data
  } catch (e) { console.error(e) }

  if (isEdit.value) {
    try {
      const res = await api.getTicket(route.params.id)
      const tk = res.data
      form.value = {
        title: tk.title, description: tk.description || '', type: tk.type, priority: tk.priority,
        customerId: tk.customer?.id || null, assigneeId: tk.assignee?.id || null,
        slaPolicyId: tk.slaPolicy?.id || null, resolution: tk.resolution || ''
      }
    } catch (e) { console.error(e) }
  }
})

async function save() {
  try {
    if (isEdit.value) { await api.updateTicket(route.params.id, form.value) }
    else { await api.createTicket(form.value) }
    router.push('/tickets')
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('ticket.editTicket') : $t('ticket.newTicketTitle') }}</h2>
    </div>
    <div class="card">
      <form @submit.prevent="save">
        <div class="form-group">
          <label>{{ $t('ticket.ticketTitle') }} *</label>
          <input v-model="form.title" class="form-control" required />
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('ticket.type') }}</label>
            <select v-model="form.type" class="form-control">
              <option v-for="tp in types" :key="tp" :value="tp">{{ $t('ticket.types.' + tp) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('ticket.priorityLabel') }}</label>
            <select v-model="form.priority" class="form-control">
              <option v-for="p in priorities" :key="p" :value="p">{{ $t('ticket.priorities.' + p) }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.customer') }}</label>
            <select v-model="form.customerId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('ticket.assignee') }}</label>
            <select v-model="form.assigneeId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('ticket.slaPolicy') }}</label>
          <select v-model="form.slaPolicyId" class="form-control">
            <option :value="null">{{ $t('ticket.autoSla') }}</option>
            <option v-for="s in slaPolicies" :key="s.id" :value="s.id">{{ s.name }} ({{ s.resolutionTimeHours }}h)</option>
          </select>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="4"></textarea>
        </div>

        <div v-if="isEdit" class="form-group">
          <label>{{ $t('ticket.resolution') }}</label>
          <textarea v-model="form.resolution" class="form-control" rows="3"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/tickets" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
