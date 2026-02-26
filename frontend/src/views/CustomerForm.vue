<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import AttachmentPanel from '../components/AttachmentPanel.vue'
import CommentSection from '../components/CommentSection.vue'

const { t } = useI18n()

const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const form = ref({
  name: '',
  email: '',
  phone: '',
  company: '',
  status: 'LEAD',
  source: '',
  ownerId: null,
  industry: '',
  address: '',
  notes: ''
})

const users = ref([])
const statuses = ['LEAD', 'PROSPECT', 'OPPORTUNITY', 'CUSTOMER', 'REPEAT', 'INACTIVE']
const sources = ['WEBSITE', 'ADVERTISING', 'REFERRAL', 'IMPORT', 'SOCIAL_MEDIA', 'EXHIBITION', 'COLD_CALL', 'OTHER']

onMounted(async () => {
  try {
    const uRes = await api.getUsers()
    users.value = uRes.data
  } catch (e) { console.error(e) }
  if (isEdit.value) {
    try {
      const res = await api.getCustomer(route.params.id)
      form.value = { ...res.data, ownerId: res.data.owner?.id || null }
    } catch (e) {
      console.error('Failed to load customer', e)
    }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateCustomer(route.params.id, form.value)
    } else {
      await api.createCustomer(form.value)
    }
    router.push('/customers')
  } catch (e) {
    console.error('Failed to save', e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('customers.editCustomer') : $t('customers.newCustomerTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.name') }} *</label>
            <input v-model="form.name" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('common.email') }}</label>
            <input v-model="form.email" type="email" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.phone') }}</label>
            <input v-model="form.phone" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('customers.company') }}</label>
            <input v-model="form.company" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.status') }}</label>
            <select v-model="form.status" class="form-control">
              <option v-for="s in statuses" :key="s" :value="s">{{ $t('customers.status.' + s) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('customers.source') }}</label>
            <select v-model="form.source" class="form-control">
              <option value="">{{ $t('common.none') }}</option>
              <option v-for="s in sources" :key="s" :value="s">{{ $t('customers.sources.' + s) }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('customers.owner') }}</label>
            <select v-model="form.ownerId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('customers.industry') }}</label>
            <input v-model="form.industry" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('customers.address') }}</label>
          <input v-model="form.address" class="form-control" />
        </div>

        <div class="form-group">
          <label>{{ $t('common.notes') }}</label>
          <textarea v-model="form.notes" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/customers" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>

      <AttachmentPanel entityType="customer" :entityId="route.params.id" />
      <CommentSection entityType="customer" :entityId="route.params.id" />
    </div>
  </div>
</template>
