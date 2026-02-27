<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const tree = ref([])
const flatList = ref([])
const loading = ref(true)
const viewMode = ref('tree')
const orgTypes = ['COMPANY', 'BRANCH', 'DEPARTMENT', 'TEAM', 'DIVISION']
const typeIcons = { COMPANY: '🏢', BRANCH: '🏬', DEPARTMENT: '📂', TEAM: '👥', DIVISION: '🏛️' }

const showModal = ref(false)
const editingId = ref(null)
const form = ref({ name: '', code: '', type: 'DEPARTMENT', parentId: null, address: '', phone: '', email: '', managerId: null, sortOrder: 0, enabled: true, description: '' })
const users = ref([])

async function load() {
  loading.value = true
  try {
    const [treeRes, listRes] = await Promise.all([api.getOrgTree(), api.getOrganizations()])
    tree.value = treeRes.data
    flatList.value = listRes.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

async function loadUsers() {
  if (!users.value.length) try { users.value = (await api.getUsers()).data } catch (e) { console.error(e) }
}

function openCreate(parentId = null) {
  editingId.value = null
  form.value = { name: '', code: '', type: 'DEPARTMENT', parentId, address: '', phone: '', email: '', managerId: null, sortOrder: 0, enabled: true, description: '' }
  showModal.value = true
  loadUsers()
}

function openEdit(org) {
  editingId.value = org.id
  form.value = { name: org.name, code: org.code || '', type: org.type, parentId: org.parentId, address: org.address || '', phone: org.phone || '', email: org.email || '', managerId: org.manager?.id || null, sortOrder: org.sortOrder || 0, enabled: org.enabled, description: org.description || '' }
  showModal.value = true
  loadUsers()
}

async function save() {
  try {
    if (editingId.value) await api.updateOrganization(editingId.value, form.value)
    else await api.createOrganization(form.value)
    showModal.value = false; await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try { await api.deleteOrganization(id); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('org.title') }}</h2>
      <div class="header-actions">
        <button class="btn btn-secondary btn-sm" @click="viewMode = viewMode === 'tree' ? 'list' : 'tree'">{{ viewMode === 'tree' ? $t('org.listView') : $t('org.treeView') }}</button>
        <button class="btn btn-primary" @click="openCreate()">{{ $t('org.newOrg') }}</button>
      </div>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <!-- Tree View -->
    <div v-if="viewMode === 'tree' && tree.length" class="card">
      <div v-for="node in tree" :key="node.id">
        <component :is="'div'" class="tree-node" :style="{ paddingLeft: (node.level || 0) * 24 + 'px' }">
          <div class="node-row">
            <span class="node-icon">{{ typeIcons[node.type] || '📂' }}</span>
            <strong>{{ node.name }}</strong>
            <span v-if="node.code" class="node-code">[{{ node.code }}]</span>
            <span class="type-badge">{{ $t('org.types.' + node.type) }}</span>
            <span v-if="node.manager" class="manager-text">👤 {{ node.manager.displayName }}</span>
            <span class="node-actions">
              <button class="btn btn-secondary btn-xs" @click="openCreate(node.id)">+</button>
              <button class="btn btn-secondary btn-xs" @click="openEdit(node)">{{ $t('common.edit') }}</button>
              <button class="btn btn-danger btn-xs" @click="remove(node.id)">✕</button>
            </span>
          </div>
        </component>
        <template v-if="node.children?.length">
          <div v-for="child in node.children" :key="child.id" class="tree-node" :style="{ paddingLeft: ((child.level || 1)) * 24 + 'px' }">
            <div class="node-row">
              <span class="node-icon">{{ typeIcons[child.type] || '📂' }}</span>
              <strong>{{ child.name }}</strong>
              <span v-if="child.code" class="node-code">[{{ child.code }}]</span>
              <span class="type-badge">{{ $t('org.types.' + child.type) }}</span>
              <span v-if="child.manager" class="manager-text">👤 {{ child.manager.displayName }}</span>
              <span class="node-actions">
                <button class="btn btn-secondary btn-xs" @click="openCreate(child.id)">+</button>
                <button class="btn btn-secondary btn-xs" @click="openEdit(child)">{{ $t('common.edit') }}</button>
                <button class="btn btn-danger btn-xs" @click="remove(child.id)">✕</button>
              </span>
            </div>
            <template v-if="child.children?.length">
              <div v-for="gc in child.children" :key="gc.id" class="tree-node" :style="{ paddingLeft: ((gc.level || 2)) * 24 + 'px' }">
                <div class="node-row">
                  <span class="node-icon">{{ typeIcons[gc.type] || '📂' }}</span>
                  <span>{{ gc.name }}</span>
                  <span class="type-badge">{{ $t('org.types.' + gc.type) }}</span>
                  <span class="node-actions">
                    <button class="btn btn-secondary btn-xs" @click="openEdit(gc)">{{ $t('common.edit') }}</button>
                    <button class="btn btn-danger btn-xs" @click="remove(gc.id)">✕</button>
                  </span>
                </div>
              </div>
            </template>
          </div>
        </template>
      </div>
    </div>

    <!-- List View -->
    <table v-if="viewMode === 'list' && flatList.length" class="data-table">
      <thead><tr>
        <th>{{ $t('common.name') }}</th>
        <th>{{ $t('org.code') }}</th>
        <th>{{ $t('common.type') }}</th>
        <th>{{ $t('org.parent') }}</th>
        <th>{{ $t('org.manager') }}</th>
        <th>{{ $t('common.actions') }}</th>
      </tr></thead>
      <tbody>
        <tr v-for="o in flatList" :key="o.id">
          <td><span style="margin-left:0" :style="{ paddingLeft: (o.level || 0) * 16 + 'px' }">{{ typeIcons[o.type] || '📂' }} <strong>{{ o.name }}</strong></span></td>
          <td class="mono">{{ o.code || '-' }}</td>
          <td><span class="type-badge">{{ $t('org.types.' + o.type) }}</span></td>
          <td>{{ o.parentName || '-' }}</td>
          <td>{{ o.manager?.displayName || '-' }}</td>
          <td><button class="btn btn-secondary btn-sm" @click="openEdit(o)">{{ $t('common.edit') }}</button> <button class="btn btn-danger btn-sm" @click="remove(o.id)">{{ $t('common.delete') }}</button></td>
        </tr>
      </tbody>
    </table>

    <div v-if="!loading && !tree.length && !flatList.length" class="card empty-state"><p>{{ $t('org.noOrgs') }}</p></div>

    <!-- Modal -->
    <div v-if="showModal" class="modal-overlay" @click.self="showModal = false">
      <div class="modal-card">
        <div class="modal-header"><h3>{{ editingId ? $t('org.editOrg') : $t('org.newOrgTitle') }}</h3><button class="modal-close" @click="showModal = false">✕</button></div>
        <div class="modal-body">
          <form @submit.prevent="save">
            <div class="form-row">
              <div class="form-group"><label>{{ $t('common.name') }} *</label><input v-model="form.name" class="form-control" required /></div>
              <div class="form-group"><label>{{ $t('org.code') }}</label><input v-model="form.code" class="form-control" /></div>
            </div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('common.type') }}</label><select v-model="form.type" class="form-control"><option v-for="tp in orgTypes" :key="tp" :value="tp">{{ typeIcons[tp] }} {{ $t('org.types.' + tp) }}</option></select></div>
              <div class="form-group"><label>{{ $t('org.parent') }}</label><select v-model="form.parentId" class="form-control"><option :value="null">-- {{ $t('org.noParent') }} --</option><option v-for="o in flatList" :key="o.id" :value="o.id">{{ '  '.repeat(o.level || 0) }}{{ o.name }}</option></select></div>
            </div>
            <div class="form-group"><label>{{ $t('org.manager') }}</label><select v-model="form.managerId" class="form-control"><option :value="null">--</option><option v-for="u in users" :key="u.id" :value="u.id">{{ u.displayName || u.username }}</option></select></div>
            <div class="form-row">
              <div class="form-group"><label>{{ $t('org.phone') }}</label><input v-model="form.phone" class="form-control" /></div>
              <div class="form-group"><label>{{ $t('org.email') }}</label><input v-model="form.email" class="form-control" type="email" /></div>
            </div>
            <div class="form-group"><label>{{ $t('org.address') }}</label><input v-model="form.address" class="form-control" /></div>
            <div class="form-group"><label>{{ $t('common.description') }}</label><textarea v-model="form.description" class="form-control" rows="2"></textarea></div>
            <div class="form-actions"><button type="submit" class="btn btn-primary">{{ editingId ? $t('common.update') : $t('common.create') }}</button><button type="button" class="btn btn-secondary" @click="showModal = false">{{ $t('common.cancel') }}</button></div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.header-actions { display: flex; gap: 8px; }
.tree-node { padding: 6px 0; }
.node-row { display: flex; align-items: center; gap: 8px; padding: 6px 12px; border-radius: 6px; transition: background 0.15s; }
.node-row:hover { background: rgba(255,255,255,0.03); }
.node-icon { font-size: 1.1rem; }
.node-code { font-size: 0.75rem; color: #64748b; font-family: monospace; }
.type-badge { background: rgba(99, 102, 241, 0.12); color: #818cf8; padding: 2px 8px; border-radius: 6px; font-size: 0.7rem; font-weight: 600; }
.manager-text { font-size: 0.78rem; color: #94a3b8; }
.node-actions { margin-left: auto; display: flex; gap: 4px; }
.btn-xs { padding: 2px 8px; font-size: 0.7rem; }
.mono { font-family: monospace; font-size: 0.82rem; color: #94a3b8; }
.form-row { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; width: 560px; max-width: 90vw; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
