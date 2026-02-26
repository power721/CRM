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
const templates = ref([])

const types = ['EMAIL', 'SMS', 'MIXED']
const channels = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'SOCIAL_MEDIA', 'EXHIBITION', 'COLD_CALL', 'OTHER']

const form = ref({
  name: '', type: 'EMAIL', description: '', startDate: '', endDate: '',
  budget: null, actualCost: null, templateId: null, smsContent: '', ownerId: null, channel: null
})

onMounted(async () => {
  try {
    const [uRes, tRes] = await Promise.all([api.getUsers(), api.getActiveEmailTemplates()])
    users.value = uRes.data
    templates.value = tRes.data
  } catch (e) { console.error(e) }

  if (isEdit.value) {
    try {
      const res = await api.getCampaign(route.params.id)
      const c = res.data
      form.value = {
        name: c.name, type: c.type || 'EMAIL', description: c.description || '',
        startDate: c.startDate || '', endDate: c.endDate || '',
        budget: c.budget, actualCost: c.actualCost,
        templateId: c.emailTemplate?.id || null, smsContent: c.smsContent || '',
        ownerId: c.owner?.id || null, channel: c.channel || null
      }
    } catch (e) { console.error(e) }
  }
})

async function save() {
  try {
    const data = { ...form.value, ownerId: form.value.ownerId || null, templateId: form.value.templateId || null }
    if (isEdit.value) {
      await api.updateCampaign(route.params.id, data)
    } else {
      await api.createCampaign(data)
    }
    router.push('/campaigns')
  } catch (e) {
    console.error(e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('campaign.editCampaign') : $t('campaign.newCampaignTitle') }}</h2>
    </div>
    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.name') }} *</label>
            <input v-model="form.name" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('campaign.type') }}</label>
            <select v-model="form.type" class="form-control">
              <option v-for="tp in types" :key="tp" :value="tp">{{ $t('campaign.types.' + tp) }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('campaign.startDate') }}</label>
            <input v-model="form.startDate" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('campaign.endDate') }}</label>
            <input v-model="form.endDate" type="date" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('campaign.budget') }}</label>
            <input v-model.number="form.budget" type="number" step="0.01" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('campaign.actualCost') }}</label>
            <input v-model.number="form.actualCost" type="number" step="0.01" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('campaign.channel') }}</label>
            <select v-model="form.channel" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="ch in channels" :key="ch" :value="ch">{{ $t('leads.sources.' + ch) }}</option>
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

        <div v-if="form.type === 'EMAIL' || form.type === 'MIXED'" class="form-group">
          <label>{{ $t('campaign.emailTemplate') }}</label>
          <select v-model="form.templateId" class="form-control">
            <option :value="null">{{ $t('common.none') }}</option>
            <option v-for="tpl in templates" :key="tpl.id" :value="tpl.id">{{ tpl.name }}</option>
          </select>
        </div>

        <div v-if="form.type === 'SMS' || form.type === 'MIXED'" class="form-group">
          <label>{{ $t('campaign.smsContent') }}</label>
          <textarea v-model="form.smsContent" class="form-control" rows="3"></textarea>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="3"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/campaigns" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
