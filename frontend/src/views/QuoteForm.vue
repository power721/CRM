<script setup>
import { ref, onMounted, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import AttachmentPanel from '../components/AttachmentPanel.vue'

const { t, locale } = useI18n()
const route = useRoute()
const router = useRouter()
const id = route.params.id
const isEdit = computed(() => !!id)

const customers = ref([])
const products = ref([])
const form = ref({
  customerId: null,
  status: 'DRAFT',
  notes: '',
  validUntil: '',
  discountPercent: 0,
  items: [],
})

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD' }).format(val || 0)
}

const subtotal = computed(() =>
  form.value.items.reduce((sum, item) => sum + (item.unitPrice || 0) * (item.quantity || 0), 0)
)

const discountAmount = computed(() => subtotal.value * (form.value.discountPercent || 0) / 100)
const total = computed(() => subtotal.value - discountAmount.value)

onMounted(async () => {
  try {
    const [custRes, prodRes] = await Promise.all([
      api.getCustomers(),
      api.getProducts({ activeOnly: true })
    ])
    customers.value = custRes.data
    products.value = prodRes.data
  } catch (e) {
    console.error('Failed to load data', e)
  }

  if (id) {
    try {
      const res = await api.getQuote(id)
      const q = res.data
      form.value.customerId = q.customer?.id || null
      form.value.status = q.status
      form.value.notes = q.notes || ''
      form.value.validUntil = q.validUntil || ''
      form.value.discountPercent = q.discountPercent || 0
      form.value.items = (q.items || []).map(item => ({
        productId: item.productId || null,
        productName: item.productName || '',
        unitPrice: item.unitPrice || 0,
        quantity: item.quantity || 1,
      }))
    } catch (e) {
      console.error('Failed to load quote', e)
    }
  }
})

function addItem() {
  form.value.items.push({ productId: null, productName: '', unitPrice: 0, quantity: 1 })
}

function removeItem(index) {
  form.value.items.splice(index, 1)
}

function onProductSelect(item, productId) {
  const product = products.value.find(p => p.id === Number(productId))
  if (product) {
    item.productId = product.id
    item.productName = product.name
    item.unitPrice = product.price
  }
}

async function save() {
  try {
    const payload = {
      customerId: form.value.customerId,
      status: form.value.status,
      notes: form.value.notes,
      validUntil: form.value.validUntil || null,
      discountPercent: form.value.discountPercent,
      items: form.value.items.map(item => ({
        productId: item.productId,
        productName: item.productName,
        unitPrice: item.unitPrice,
        quantity: item.quantity,
      })),
    }
    if (isEdit.value) {
      await api.updateQuote(id, payload)
    } else {
      await api.createQuote(payload)
    }
    router.push('/quotes')
  } catch (e) {
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('quotes.editQuote') : $t('quotes.newQuoteTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.customer') }} *</label>
            <select v-model="form.customerId" class="form-control" required>
              <option :value="null" disabled>{{ $t('common.selectCustomer') }}</option>
              <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('common.status') }}</label>
            <select v-model="form.status" class="form-control">
              <option value="DRAFT">{{ $t('quotes.statuses.DRAFT') }}</option>
              <option value="SENT">{{ $t('quotes.statuses.SENT') }}</option>
              <option value="ACCEPTED">{{ $t('quotes.statuses.ACCEPTED') }}</option>
              <option value="REJECTED">{{ $t('quotes.statuses.REJECTED') }}</option>
            </select>
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('quotes.validUntil') }}</label>
            <input v-model="form.validUntil" type="date" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('quotes.discount') }} (%)</label>
            <input v-model.number="form.discountPercent" type="number" step="0.01" min="0" max="100" class="form-control" />
          </div>
        </div>

        <div class="items-section">
          <div class="items-header">
            <h3>{{ $t('quotes.lineItems') }}</h3>
            <button type="button" class="btn btn-secondary btn-sm" @click="addItem">+ {{ $t('quotes.addItem') }}</button>
          </div>

          <table class="data-table" v-if="form.items.length">
            <thead>
              <tr>
                <th>{{ $t('quotes.product') }}</th>
                <th>{{ $t('products.price') }}</th>
                <th>{{ $t('quotes.quantity') }}</th>
                <th>{{ $t('quotes.lineTotal') }}</th>
                <th></th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, idx) in form.items" :key="idx">
                <td>
                  <select class="form-control" :value="item.productId" @change="onProductSelect(item, $event.target.value)">
                    <option :value="null">{{ $t('quotes.selectProduct') }}</option>
                    <option v-for="p in products" :key="p.id" :value="p.id">{{ p.name }} ({{ formatCurrency(p.price) }})</option>
                  </select>
                </td>
                <td><input v-model.number="item.unitPrice" type="number" step="0.01" min="0" class="form-control input-sm" /></td>
                <td><input v-model.number="item.quantity" type="number" min="1" class="form-control input-sm" style="width:80px" /></td>
                <td>{{ formatCurrency(item.unitPrice * item.quantity) }}</td>
                <td><button type="button" class="btn btn-danger btn-sm" @click="removeItem(idx)">✕</button></td>
              </tr>
            </tbody>
          </table>
          <div v-else class="empty-items">{{ $t('quotes.noItems') }}</div>
        </div>

        <div class="totals">
          <div class="total-row"><span>{{ $t('quotes.subtotal') }}:</span><span>{{ formatCurrency(subtotal) }}</span></div>
          <div class="total-row" v-if="form.discountPercent > 0"><span>{{ $t('quotes.discount') }} ({{ form.discountPercent }}%):</span><span>-{{ formatCurrency(discountAmount) }}</span></div>
          <div class="total-row total-final"><span>{{ $t('quotes.total') }}:</span><span>{{ formatCurrency(total) }}</span></div>
        </div>

        <div class="form-group">
          <label>{{ $t('common.notes') }}</label>
          <textarea v-model="form.notes" class="form-control" rows="3"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/quotes" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>

      <AttachmentPanel entityType="quote" :entityId="id" />
    </div>
  </div>
</template>

<style scoped>
.items-section {
  margin: 24px 0;
}

.items-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 12px;
}

.items-header h3 {
  margin: 0;
  font-size: 1.05rem;
  color: #0f172a;
}

.empty-items {
  text-align: center;
  padding: 24px;
  color: #94a3b8;
  border: 1px dashed #d1d5db;
  border-radius: 8px;
}

.input-sm {
  padding: 6px 8px;
  font-size: 0.9rem;
}

.totals {
  border-top: 2px solid #e2e8f0;
  padding-top: 16px;
  margin-bottom: 20px;
  max-width: 300px;
  margin-left: auto;
}

.total-row {
  display: flex;
  justify-content: space-between;
  padding: 4px 0;
  font-size: 0.95rem;
  color: #475569;
}

.total-final {
  font-weight: 700;
  font-size: 1.1rem;
  color: #0f172a;
  border-top: 1px solid #e2e8f0;
  padding-top: 8px;
  margin-top: 4px;
}
</style>
