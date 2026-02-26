<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const router = useRouter()
const route = useRoute()
const isEdit = computed(() => !!route.params.id)

const categories = ['GENERAL', 'WELCOME', 'FOLLOW_UP', 'QUOTE', 'DEAL', 'NOTIFICATION']

const form = ref({
  name: '',
  subject: '',
  body: '',
  category: 'GENERAL',
  active: true,
})

onMounted(async () => {
  if (isEdit.value) {
    try {
      const res = await api.getEmailTemplate(route.params.id)
      const d = res.data
      form.value = {
        name: d.name,
        subject: d.subject,
        body: d.body,
        category: d.category || 'GENERAL',
        active: d.active,
      }
    } catch (e) { console.error(e) }
  }
})

async function save() {
  try {
    if (isEdit.value) {
      await api.updateEmailTemplate(route.params.id, form.value)
    } else {
      await api.createEmailTemplate(form.value)
    }
    router.push('/emails')
  } catch (e) {
    alert(t('common.saveFailed'))
  }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('emails.editTemplate') : $t('emails.newTemplateTitle') }}</h2>
    </div>
    <div class="card">
      <form @submit.prevent="save">
        <div class="form-group">
          <label>{{ $t('common.name') }} *</label>
          <input v-model="form.name" class="form-control" required />
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('emails.category') }}</label>
            <select v-model="form.category" class="form-control">
              <option v-for="c in categories" :key="c" :value="c">{{ $t('emails.categories.' + c, c) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>
              <input type="checkbox" v-model="form.active" /> {{ $t('emails.active') }}
            </label>
          </div>
        </div>
        <div class="form-group">
          <label>{{ $t('emails.subject') }} *</label>
          <input v-model="form.subject" class="form-control" required />
          <small class="hint">{{ $t('emails.templateVarHint') }}</small>
        </div>
        <div class="form-group">
          <label>{{ $t('emails.body') }} *</label>
          <textarea v-model="form.body" class="form-control" rows="12" required></textarea>
          <small class="hint">{{ $t('emails.templateVarHint') }}</small>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/emails" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.hint { color: #94a3b8; font-size: 0.8rem; display: block; margin-top: 4px; }
</style>
