<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)
const users = ref([])

const sources = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'IMPORT', 'SOCIAL_MEDIA', 'EXHIBITION', 'COLD_CALL', 'API', 'FORM', 'OTHER']
const statuses = ['NEW', 'CONTACTED', 'QUALIFIED', 'UNQUALIFIED']

const form = ref({
  name: '', email: '', phone: '', company: '', position: '',
  source: 'WEBSITE', status: 'NEW', score: 0, description: '', ownerId: null
})

onMounted(async () => {
  try {
    const res = await api.getUsers()
    users.value = res.data
  } catch (e) { console.error(e) }

  if (isEdit.value) {
    try {
      const res = await api.getLead(route.params.id)
      const l = res.data
      form.value = {
        name: l.name, email: l.email || '', phone: l.phone || '', company: l.company || '',
        position: l.position || '', source: l.source || 'WEBSITE', status: l.status || 'NEW',
        score: l.score || 0, description: l.description || '', ownerId: l.owner?.id || null
      }
    } catch (e) { console.error(e) }
  }
})

function scoreColor(score) {
  if (score >= 80) return '#10b981'
  if (score >= 50) return '#f59e0b'
  if (score >= 20) return '#3b82f6'
  return '#6b7280'
}

async function save() {
  try {
    const data = { ...form.value, ownerId: form.value.ownerId || null }
    if (isEdit.value) {
      await api.updateLead(route.params.id, data)
    } else {
      await api.createLead(data)
    }
    router.push('/leads')
  } catch (e) {
    console.error(e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('leads.editLead') : $t('leads.newLeadTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.name') }} *</label>
            <input v-model="form.name" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('leads.company') }}</label>
            <input v-model="form.company" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.email') }}</label>
            <input v-model="form.email" type="email" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('common.phone') }}</label>
            <input v-model="form.phone" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('leads.position') }}</label>
            <input v-model="form.position" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('leads.source') }}</label>
            <select v-model="form.source" class="form-control">
              <option v-for="s in sources" :key="s" :value="s">{{ $t('leads.sources.' + s) }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.status') }}</label>
            <select v-model="form.status" class="form-control">
              <option v-for="s in statuses" :key="s" :value="s">{{ $t('leads.statuses.' + s) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('customers.owner') }}</label>
            <select v-model="form.ownerId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('leads.score') }}: <span class="score-display" :style="{ color: scoreColor(form.score) }">{{ form.score }}</span></label>
          <input v-model.number="form.score" type="range" min="0" max="100" step="5" class="score-slider" />
          <div class="score-labels">
            <span>0</span><span>25</span><span>50</span><span>75</span><span>100</span>
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="3"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/leads" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.score-display { font-weight: 700; font-size: 1.1rem; }
.score-slider { width: 100%; accent-color: #3b82f6; cursor: pointer; }
.score-labels {
  display: flex; justify-content: space-between; font-size: 0.75rem; color: #64748b;
  margin-top: 2px; padding: 0 2px;
}
</style>
