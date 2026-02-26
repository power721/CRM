<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'
import auth from '../auth.js'
import ImportExportBar from '../components/ImportExportBar.vue'
import Pagination from '../components/Pagination.vue'
import SortableHeader from '../components/SortableHeader.vue'

const { t, locale } = useI18n()
const products = ref([])
const search = ref('')
const loading = ref(true)
const currentPage = ref(0)
const totalPages = ref(0)
const totalElements = ref(0)
const pageSize = ref(20)
const sortField = ref('createdAt')
const sortDir = ref('desc')

function formatCurrency(val) {
  const locMap = { en: 'en-US', zh: 'zh-CN', 'zh-TW': 'zh-TW', ja: 'ja-JP', ko: 'ko-KR' }
  const loc = locMap[locale.value] || 'en-US'
  return new Intl.NumberFormat(loc, { style: 'currency', currency: 'USD' }).format(val || 0)
}

async function load() {
  loading.value = true
  try {
    const params = { page: currentPage.value, size: pageSize.value, sort: sortField.value + ',' + sortDir.value }
    if (search.value) params.search = search.value
    const res = await api.getProducts(params)
    products.value = res.data.content
    totalPages.value = res.data.totalPages
    totalElements.value = res.data.totalElements
  } catch (e) {
    console.error('Failed to load products', e)
  } finally {
    loading.value = false
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteProduct(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function onPageChange(p) { currentPage.value = p; load() }
function onPageSizeChange(s) { pageSize.value = s; currentPage.value = 0; load() }
function onSort(field, dir) { sortField.value = field; sortDir.value = dir; currentPage.value = 0; load() }

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('products.title') }}</h2>
      <div style="display:flex;gap:8px;align-items:center">
        <ImportExportBar entity="products" @imported="load" />
        <router-link v-if="auth.isManager()" to="/products/new" class="btn btn-primary">{{ $t('products.newProduct') }}</router-link>
      </div>
    </div>

    <div class="card">
      <div class="search-bar">
        <input v-model="search" @keyup.enter="currentPage = 0; load()" :placeholder="$t('products.searchPlaceholder')" />
        <button class="btn btn-secondary" @click="load">{{ $t('common.search') }}</button>
      </div>

      <table class="data-table" v-if="products.length">
        <thead>
          <tr>
            <SortableHeader :label="$t('products.sku')" field="sku" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('common.name')" field="name" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('products.category')" field="category" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <SortableHeader :label="$t('products.price')" field="price" :currentSort="sortField" :currentDirection="sortDir" @sort="onSort" />
            <th>{{ $t('common.status') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="p in products" :key="p.id">
            <td><code>{{ p.sku }}</code></td>
            <td><strong>{{ p.name }}</strong></td>
            <td>{{ p.category }}</td>
            <td>{{ formatCurrency(p.price) }}</td>
            <td>
              <span class="badge" :class="p.active ? 'badge-active' : 'badge-inactive'">
                {{ p.active ? $t('products.active') : $t('products.inactive') }}
              </span>
            </td>
            <td class="actions">
              <router-link v-if="auth.isManager()" :to="`/products/${p.id}/edit`" class="btn btn-secondary btn-sm">{{ $t('common.edit') }}</router-link>
              <button v-if="auth.isAdmin()" class="btn btn-danger btn-sm" @click="remove(p.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('products.noProducts') }}</p>
        <router-link v-if="auth.isManager()" to="/products/new" class="btn btn-primary">{{ $t('products.addFirst') }}</router-link>
      </div>

      <Pagination :page="currentPage" :totalPages="totalPages" :totalElements="totalElements" :pageSize="pageSize" @update:page="onPageChange" @update:pageSize="onPageSizeChange" />
    </div>
  </div>
</template>

<style scoped>
.badge-active { background: #dcfce7; color: #166534; }
.badge-inactive { background: #fee2e2; color: #991b1b; }
code { background: #f1f5f9; padding: 2px 6px; border-radius: 4px; font-size: 0.85rem; }
</style>
