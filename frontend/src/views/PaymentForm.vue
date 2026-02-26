<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const form = ref({
  contractId: null,
  amount: '',
  dueDate: '',
  paymentDate: '',
  status: 'PENDING',
  method: '',
  reference: '',
  notes: ''
})

const contracts = ref([])
const statuses = ['PENDING', 'PAID', 'OVERDUE', 'CANCELLED']
const methods = ['BANK_TRANSFER', 'CREDIT_CARD', 'CHECK', 'CASH', 'OTHER']

onMounted(async () => {
  try {
    const res = await api.getContracts({ size: 1000 })
    contracts.value = res.data.content || res.data
  } catch (e) { console.error(e) }

  if (isEdit.value) {
    try {
      const res = await api.getPayment(route.params.id)
      const d = res.data
      form.value = {
        contractId: d.contract?.id || null,
        amount: d.amount || '',
        dueDate: d.dueDate || '',
        paymentDate: d.paymentDate || '',
        status: d.status || 'PENDING',
        method: d.method || '',
        reference: d.reference || '',
        notes: d.notes || ''
      }
    } catch (e) { console.error(e) }
  }

  if (route.query.contractId) {
    form.value.contractId = Number(route.query.contractId)
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updatePayment(route.params.id, form.value)
    } else {
      await api.createPayment(form.value)
    }
    router.push('/payments')
  } catch (e) {
    console.error(e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('payments.editPayment') : $t('payments.newPaymentTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('payments.contract') }} *</label>
            <select v-model="form.contractId" class="form-control" required>
              <option :value="null" disabled>{{ $t('payments.selectContract') }}</option>
              <option v-for="c in contracts" :key="c.id" :value="c.id">{{ c.contractNumber }} - {{ c.title }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('payments.amount') }} *</label>
            <input v-model="form.amount" type="number" step="0.01" class="form-control" required />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('payments.dueDate') }}</label>
            <input v-model="form.dueDate" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('payments.paymentDate') }}</label>
            <input v-model="form.paymentDate" type="date" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.status') }}</label>
            <select v-model="form.status" class="form-control">
              <option v-for="s in statuses" :key="s" :value="s">{{ $t('payments.status.' + s) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('payments.method') }}</label>
            <select v-model="form.method" class="form-control">
              <option value="">{{ $t('common.none') }}</option>
              <option v-for="m in methods" :key="m" :value="m">{{ $t('payments.methods.' + m) }}</option>
            </select>
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('payments.reference') }}</label>
          <input v-model="form.reference" class="form-control" />
        </div>

        <div class="form-group">
          <label>{{ $t('common.notes') }}</label>
          <textarea v-model="form.notes" class="form-control" rows="2"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/payments" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
