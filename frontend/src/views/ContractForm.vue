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
  title: '',
  customerId: null,
  dealId: null,
  amount: '',
  status: 'DRAFT',
  startDate: '',
  endDate: '',
  terms: '',
  description: ''
})

const customers = ref([])
const deals = ref([])
const statuses = ['DRAFT', 'PENDING_APPROVAL', 'APPROVED', 'ACTIVE', 'EXPIRED', 'TERMINATED', 'REJECTED']

onMounted(async () => {
  try {
    const [cRes, dRes] = await Promise.all([
      api.getCustomers({ size: 1000 }),
      api.getDeals({ size: 1000 })
    ])
    customers.value = cRes.data.content || cRes.data
    deals.value = dRes.data.content || dRes.data
  } catch (e) { console.error(e) }

  if (isEdit.value) {
    try {
      const res = await api.getContract(route.params.id)
      const d = res.data
      form.value = {
        title: d.title,
        customerId: d.customer?.id || null,
        dealId: d.deal?.id || null,
        amount: d.amount || '',
        status: d.status || 'DRAFT',
        startDate: d.startDate || '',
        endDate: d.endDate || '',
        terms: d.terms || '',
        description: d.description || ''
      }
    } catch (e) { console.error(e) }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateContract(route.params.id, form.value)
    } else {
      await api.createContract(form.value)
    }
    router.push('/contracts')
  } catch (e) {
    console.error(e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('contracts.editContract') : $t('contracts.newContractTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('contracts.titleField') }} *</label>
            <input v-model="form.title" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('contracts.amount') }}</label>
            <input v-model="form.amount" type="number" step="0.01" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.customer') }}</label>
            <select v-model="form.customerId" class="form-control">
              <option :value="null">{{ $t('common.selectCustomer') }}</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('contracts.deal') }}</label>
            <select v-model="form.dealId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="d in deals" :key="d.id" :value="d.id">{{ d.title }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('contracts.startDate') }}</label>
            <input v-model="form.startDate" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('contracts.endDate') }}</label>
            <input v-model="form.endDate" type="date" class="form-control" />
          </div>
        </div>

        <div class="form-group" v-if="isEdit">
          <label>{{ $t('common.status') }}</label>
          <select v-model="form.status" class="form-control">
            <option v-for="s in statuses" :key="s" :value="s">{{ $t('contracts.status.' + s) }}</option>
          </select>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="2"></textarea>
        </div>

        <div class="form-group">
          <label>{{ $t('contracts.terms') }}</label>
          <textarea v-model="form.terms" class="form-control" rows="4"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/contracts" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>

      <AttachmentPanel v-if="isEdit" entityType="contract" :entityId="route.params.id" />
      <CommentSection v-if="isEdit" entityType="contract" :entityId="route.params.id" />
    </div>
  </div>
</template>
