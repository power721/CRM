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

const categories = ['GENERAL', 'FAQ', 'TROUBLESHOOTING', 'HOW_TO', 'PRODUCT', 'POLICY']

const form = ref({ title: '', content: '', category: 'GENERAL', tags: '', authorId: null })

onMounted(async () => {
  try { users.value = (await api.getUsers()).data } catch (e) { console.error(e) }
  if (isEdit.value) {
    try {
      const res = await api.getArticle(route.params.id)
      const a = res.data
      form.value = { title: a.title, content: a.content || '', category: a.category, tags: a.tags || '', authorId: a.author?.id || null }
    } catch (e) { console.error(e) }
  }
})

async function save() {
  try {
    if (isEdit.value) { await api.updateArticle(route.params.id, form.value) }
    else { await api.createArticle(form.value) }
    router.push('/knowledge')
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ isEdit ? $t('knowledge.editArticle') : $t('knowledge.newArticleTitle') }}</h2>
    </div>
    <div class="card">
      <form @submit.prevent="save">
        <div class="form-group"><label>{{ $t('knowledge.articleTitle') }} *</label><input v-model="form.title" class="form-control" required /></div>
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('knowledge.category') }}</label>
            <select v-model="form.category" class="form-control">
              <option v-for="c in categories" :key="c" :value="c">{{ $t('knowledge.categories.' + c) }}</option>
            </select>
          </div>
          <div class="form-group">
            <label>{{ $t('knowledge.author') }}</label>
            <select v-model="form.authorId" class="form-control">
              <option :value="null">{{ $t('common.none') }}</option>
              <option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option>
            </select>
          </div>
        </div>
        <div class="form-group"><label>{{ $t('knowledge.tags') }}</label><input v-model="form.tags" class="form-control" :placeholder="$t('knowledge.tagsHint')" /></div>
        <div class="form-group"><label>{{ $t('knowledge.content') }}</label><textarea v-model="form.content" class="form-control content-editor" rows="15"></textarea></div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ isEdit ? $t('common.update') : $t('common.create') }}</button>
          <router-link to="/knowledge" class="btn btn-secondary">{{ $t('common.cancel') }}</router-link>
        </div>
      </form>
    </div>
  </div>
</template>

<style scoped>
.content-editor { font-family: inherit; line-height: 1.6; }
</style>
