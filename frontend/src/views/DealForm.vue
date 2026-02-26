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
const customers = ref([])

const stages = ['QUALIFICATION', 'PROPOSAL', 'NEGOTIATION', 'CLOSED_WON', 'CLOSED_LOST']

const form = ref({
  title: '',
  amount: null,
  stage: 'QUALIFICATION',
  customerId: null,
  expectedCloseDate: '',
  probability: null,
  description: ''
})

onMounted(async () => {
  try {
    const res = await api.getCustomers()
    customers.value = res.data
  } catch (e) {
    console.error('Failed to load customers', e)
  }

  if (isEdit.value) {
    try {
      const res = await api.getDeal(route.params.id)
      const d = res.data
      form.value = { title: d.title, amount: d.amount, stage: d.stage, customerId: d.customer?.id || null, expectedCloseDate: d.expectedCloseDate || '', probability: d.probability, description: d.description || '' }
    } catch (e) {
      console.error('Failed to load deal', e)
    }
  }
})

function setCustomer(id) {
  form.value.customerId = id ? Number(id) : null
}

async function save() {
  try {
    if (isEdit.value) {
      await api.updateDeal(route.params.id, form.value)
    } else {
      await api.createDeal(form.value)
    }
    router.push('/deals')
  } catch (e) {
    console.error('Failed to save', e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('deals.editDeal') : $t('deals.newDealTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('deals.dealTitle') }} *</label>
            <input v-model="form.title" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('deals.amount') }}</label>
            <input v-model.number="form.amount" type="number" step="0.01" class="form-control" />
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('deals.stage') }}</label>
            <select v-model="form.stage" class="form-control">
              <option v-for="s in stages" :key="s" :value="s">{{ $t('deals.stages.' + s) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('common.customer') }}</label>
            <select class="form-control" :value="form.customerId" @change="setCustomer($event.target.value)">
              <option value="">{{ $t('common.selectCustomer') }}</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
        </div>

        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('deals.expectedCloseDate') }}</label>
            <input v-model="form.expectedCloseDate" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('deals.probability') }} (%)</label>
            <input v-model.number="form.probability" type="number" min="0" max="100" step="5" class="form-control" :placeholder="$t('deals.probabilityHint')" />
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/deals" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>

      <AttachmentPanel entityType="deal" :entityId="route.params.id" />
      <CommentSection entityType="deal" :entityId="route.params.id" />
    </div>
  </div>
</template>
