<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import Pagination from '../components/Pagination.vue'

const { t } = useI18n()
const articles = ref([])
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const filterStatus = ref('')
const filterCategory = ref('')
const search = ref('')

const statuses = ['DRAFT', 'PUBLISHED', 'ARCHIVED']
const categories = ['GENERAL', 'FAQ', 'TROUBLESHOOTING', 'HOW_TO', 'PRODUCT', 'POLICY']
const statusColors = { DRAFT: '#f59e0b', PUBLISHED: '#10b981', ARCHIVED: '#6b7280' }
const catIcons = { GENERAL: '📄', FAQ: '❓', TROUBLESHOOTING: '🔧', HOW_TO: '📖', PRODUCT: '📦', POLICY: '📋' }

// Detail modal
const showDetail = ref(false)
const detailArticle = ref(null)

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: 'createdAt,desc' }
    if (search.value) params.search = search.value
    if (filterStatus.value) params.status = filterStatus.value
    if (filterCategory.value) params.category = filterCategory.value
    const res = await api.getArticles(params)
    articles.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSearch() { currentPage.value = 0; load() }

async function viewArticle(article) {
  try {
    const res = await api.getArticle(article.id)
    detailArticle.value = res.data
    showDetail.value = true
  } catch (e) { console.error(e) }
}

async function markHelpful() {
  if (!detailArticle.value) return
  try {
    const res = await api.markArticleHelpful(detailArticle.value.id)
    detailArticle.value = res.data
    await load()
  } catch (e) { console.error(e) }
}

async function publish(id) { try { await api.publishArticle(id); await load() } catch (e) { console.error(e) } }
async function archive(id) { try { await api.archiveArticle(id); await load() } catch (e) { console.error(e) } }
async function remove(id) { if (!confirm(t('common.confirmDelete'))) return; try { await api.deleteArticle(id); await load() } catch (e) { console.error(e) } }

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('knowledge.title') }}</h2>
      <router-link v-if="auth.isManager()" to="/knowledge/new" class="btn btn-primary">{{ $t('knowledge.newArticle') }}</router-link>
    </div>

    <div class="filter-bar">
      <input v-model="search" class="form-control search-input" :placeholder="$t('common.search')" @keyup.enter="onSearch" />
      <select v-model="filterStatus" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('globalSearch.allStatuses') }}</option>
        <option v-for="s in statuses" :key="s" :value="s">{{ $t('knowledge.statuses.' + s) }}</option>
      </select>
      <select v-model="filterCategory" class="form-control filter-input" @change="onSearch">
        <option value="">{{ $t('knowledge.allCategories') }}</option>
        <option v-for="c in categories" :key="c" :value="c">{{ $t('knowledge.categories.' + c) }}</option>
      </select>
      <button class="btn btn-secondary" @click="onSearch">{{ $t('common.search') }}</button>
    </div>

    <div class="articles-grid" v-if="articles.length">
      <div v-for="a in articles" :key="a.id" class="article-card" @click="viewArticle(a)">
        <div class="article-header">
          <span class="cat-icon">{{ catIcons[a.category] || '📄' }}</span>
          <span class="status-badge" :style="{ background: (statusColors[a.status] || '#6b7280') + '22', color: statusColors[a.status] }">{{ $t('knowledge.statuses.' + a.status) }}</span>
        </div>
        <h4 class="article-title">{{ a.title }}</h4>
        <div class="article-meta">
          <span>{{ $t('knowledge.categories.' + a.category) }}</span>
          <span>👁 {{ a.viewCount }}</span>
          <span>👍 {{ a.helpfulCount }}</span>
        </div>
        <div class="article-author" v-if="a.author">{{ a.author.displayName }}</div>
        <div class="article-actions" @click.stop>
          <router-link v-if="auth.isManager()" :to="`/knowledge/${a.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
          <button v-if="auth.isManager() && a.status === 'DRAFT'" class="btn btn-sm" style="background:#10b981;color:#fff" @click.stop="publish(a.id)">{{ $t('knowledge.publish') }}</button>
          <button v-if="auth.isManager() && a.status === 'PUBLISHED'" class="btn btn-sm" style="background:#6b7280;color:#fff" @click.stop="archive(a.id)">{{ $t('knowledge.archive') }}</button>
          <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click.stop="remove(a.id)">{{ $t('common.delete') }}</button>
        </div>
      </div>
    </div>
    <div v-else-if="!loading" class="card empty-state"><p>{{ $t('knowledge.noArticles') }}</p></div>
    <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />

    <!-- Detail Modal -->
    <div v-if="showDetail && detailArticle" class="modal-overlay" @click.self="showDetail = false">
      <div class="modal-card modal-wide">
        <div class="modal-header">
          <h3>{{ detailArticle.title }}</h3>
          <button class="modal-close" @click="showDetail = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="detail-meta">
            <span class="status-badge" :style="{ background: (statusColors[detailArticle.status] || '#6b7280') + '22', color: statusColors[detailArticle.status] }">{{ $t('knowledge.statuses.' + detailArticle.status) }}</span>
            <span>{{ $t('knowledge.categories.' + detailArticle.category) }}</span>
            <span>👁 {{ detailArticle.viewCount }}</span>
            <span>👍 {{ detailArticle.helpfulCount }}</span>
            <span v-if="detailArticle.author">{{ detailArticle.author.displayName }}</span>
          </div>
          <div class="detail-content" v-html="detailArticle.content || $t('knowledge.noContent')"></div>
          <div v-if="detailArticle.tags" class="detail-tags"><strong>{{ $t('knowledge.tags') }}:</strong> {{ detailArticle.tags }}</div>
          <div class="form-actions" style="margin-top:16px">
            <button class="btn btn-primary" @click="markHelpful">👍 {{ $t('knowledge.helpful') }}</button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.filter-bar { display: flex; gap: 8px; margin-bottom: 16px; flex-wrap: wrap; }
.search-input { max-width: 240px; }
.filter-input { max-width: 180px; }
.articles-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 14px; margin-bottom: 16px; }
.article-card { background: var(--card-bg, #1e293b); border-radius: 10px; padding: 16px 20px; cursor: pointer; transition: transform 0.15s; border: 1px solid transparent; }
.article-card:hover { border-color: #334155; transform: translateY(-1px); }
.article-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.cat-icon { font-size: 1.2rem; }
.status-badge { display: inline-block; padding: 2px 10px; border-radius: 12px; font-size: 0.72rem; font-weight: 600; }
.article-title { margin: 0 0 8px; font-size: 1rem; color: #f1f5f9; line-height: 1.3; }
.article-meta { display: flex; gap: 12px; font-size: 0.78rem; color: #64748b; margin-bottom: 6px; }
.article-author { font-size: 0.78rem; color: #94a3b8; }
.article-actions { margin-top: 10px; display: flex; gap: 6px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-wide { width: 700px; }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
.detail-meta { display: flex; gap: 12px; align-items: center; font-size: 0.82rem; color: #94a3b8; margin-bottom: 16px; flex-wrap: wrap; }
.detail-content { line-height: 1.7; color: #cbd5e1; white-space: pre-wrap; }
.detail-tags { margin-top: 12px; font-size: 0.82rem; color: #64748b; }
</style>
