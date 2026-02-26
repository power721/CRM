<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const route = useRoute()
const router = useRouter()
const id = route.params.id
const isEdit = computed(() => !!id)

const form = ref({
  name: '',
  description: '',
  price: 0,
  category: '',
  sku: '',
  active: true,
})

onMounted(async () => {
  if (id) {
    try {
      const res = await api.getProduct(id)
      Object.assign(form.value, res.data)
    } catch (e) {
      console.error('Failed to load product', e)
    }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateProduct(id, form.value)
    } else {
      await api.createProduct(form.value)
    }
    router.push('/products')
  } catch (e) {
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('products.editProduct') : $t('products.newProductTitle') }}</h2>
    </div>

    <div class="card">
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('common.name') }} *</label>
            <input v-model="form.name" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('products.sku') }}</label>
            <input v-model="form.sku" class="form-control" />
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('products.price') }} *</label>
            <input v-model.number="form.price" type="number" step="0.01" min="0" class="form-control" required />
          </div>
          <div class="form-group">
            <label>{{ $t('products.category') }}</label>
            <input v-model="form.category" class="form-control" />
          </div>
        </div>
        <div class="form-group">
          <label>{{ $t('common.description') }}</label>
          <textarea v-model="form.description" class="form-control" rows="3"></textarea>
        </div>
        <div class="form-group">
          <label>
            <input type="checkbox" v-model="form.active" /> {{ $t('products.active') }}
          </label>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/products" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>
