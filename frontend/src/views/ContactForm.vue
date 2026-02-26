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

const form = ref({
  name: '',
  email: '',
  phone: '',
  position: '',
  customerId: null,
  notes: ''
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
      const res = await api.getContact(route.params.id)
      const d = res.data
      form.value = { name: d.name, email: d.email, phone: d.phone, position: d.position, customerId: d.customer?.id || null, notes: d.notes }
    } catch (e) {
      console.error('Failed to load contact', e)
    }
  }
})

function setCustomer(id) {
  form.value.customerId = id ? Number(id) : null
}

async function save() {
  try {
    if (isEdit.value) {
      await api.updateContact(route.params.id, form.value)
    } else {
      await api.createContact(form.value)
    }
    router.push('/contacts')
  } catch (e) {
    console.error('Failed to save', e)
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('contacts.editContact') : $t('contacts.newContactTitle') }}</h2>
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
            <label>{{ $t('contacts.position') }}</label>
            <input v-model="form.position" class="form-control" />
          </div>
        </div>

        <div class="form-group">
          <label>{{ $t('common.customer') }}</label>
          <select class="form-control" :value="form.customerId" @change="setCustomer($event.target.value)">
            <option value="">{{ $t('common.selectCustomer') }}</option>
            <option v-for="c in customers" :key="c.id" :value="c.id">{{ c.name }}</option>
          </select>
        </div>

        <div class="form-group">
          <label>{{ $t('common.notes') }}</label>
          <textarea v-model="form.notes" class="form-control"></textarea>
        </div>

        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/contacts" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
