<script setup>
import { ref, onMounted, computed } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const roles = ref([])
const permissions = ref([])
const loading = ref(true)

const showEditModal = ref(false)
const editingRole = ref(null)
const editForm = ref({ description: '', dataScope: 'ALL', permissionIds: [] })

const dataScopeOptions = ['ALL', 'DEPARTMENT', 'SELF']

const permissionsByModule = computed(() => {
  const map = {}
  permissions.value.forEach(p => {
    if (!map[p.module]) map[p.module] = []
    map[p.module].push(p)
  })
  return map
})

async function load() {
  loading.value = true
  try {
    const [rolesRes, permsRes] = await Promise.all([api.getRolesDetailed(), api.getPermissions()])
    roles.value = rolesRes.data
    permissions.value = permsRes.data
  } catch (e) { console.error(e) }
  finally { loading.value = false }
}

function openEdit(role) {
  editingRole.value = role
  editForm.value = {
    description: role.description || '',
    dataScope: role.dataScope || 'ALL',
    permissionIds: role.permissions?.map(p => p.id) || []
  }
  showEditModal.value = true
}

function togglePerm(id) {
  const idx = editForm.value.permissionIds.indexOf(id)
  if (idx >= 0) editForm.value.permissionIds.splice(idx, 1)
  else editForm.value.permissionIds.push(id)
}

async function saveRole() {
  try {
    await api.updateRole(editingRole.value.id, editForm.value)
    showEditModal.value = false
    await load()
  } catch (e) { console.error(e); alert(t('common.saveFailed')) }
}

async function initPerms() {
  try { await api.initPermissions(); await load() } catch (e) { console.error(e) }
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('rbac.title') }}</h2>
      <button class="btn btn-secondary" @click="initPerms">{{ $t('rbac.initPermissions') }}</button>
    </div>

    <div v-if="loading" class="card">{{ $t('common.loading') }}</div>

    <!-- Roles Table -->
    <div class="card" v-if="roles.length">
      <h3>{{ $t('rbac.roles') }}</h3>
      <table class="data-table">
        <thead><tr>
          <th>{{ $t('rbac.roleName') }}</th>
          <th>{{ $t('rbac.description') }}</th>
          <th>{{ $t('rbac.dataScope') }}</th>
          <th>{{ $t('rbac.permissionCount') }}</th>
          <th>{{ $t('common.actions') }}</th>
        </tr></thead>
        <tbody>
          <tr v-for="r in roles" :key="r.id">
            <td><span class="role-badge" :class="'role-' + r.name.replace('ROLE_', '').toLowerCase()">{{ $t('rbac.roleNames.' + r.name) }}</span></td>
            <td>{{ r.description || '-' }}</td>
            <td><span class="scope-badge">{{ $t('rbac.scopes.' + r.dataScope) }}</span></td>
            <td>{{ r.permissions?.length || 0 }}</td>
            <td><button class="btn btn-secondary btn-sm" @click="openEdit(r)">{{ $t('common.edit') }}</button></td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- Permissions Overview -->
    <div class="card" style="margin-top:16px" v-if="permissions.length">
      <h3>{{ $t('rbac.permissions') }} ({{ permissions.length }})</h3>
      <div class="perm-modules">
        <div v-for="(perms, mod) in permissionsByModule" :key="mod" class="perm-module">
          <h4>{{ mod }}</h4>
          <div class="perm-list">
            <span v-for="p in perms" :key="p.id" class="perm-tag">{{ p.code }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Edit Role Modal -->
    <div v-if="showEditModal" class="modal-overlay" @click.self="showEditModal = false">
      <div class="modal-card modal-wide">
        <div class="modal-header">
          <h3>{{ $t('rbac.editRole') }}: {{ editingRole?.name }}</h3>
          <button class="modal-close" @click="showEditModal = false">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="saveRole">
            <div class="form-group">
              <label>{{ $t('rbac.description') }}</label>
              <input v-model="editForm.description" class="form-control" />
            </div>
            <div class="form-group">
              <label>{{ $t('rbac.dataScope') }}</label>
              <select v-model="editForm.dataScope" class="form-control">
                <option v-for="s in dataScopeOptions" :key="s" :value="s">{{ $t('rbac.scopes.' + s) }}</option>
              </select>
            </div>
            <div class="form-group">
              <label>{{ $t('rbac.permissions') }}</label>
              <div class="perm-modules-edit">
                <div v-for="(perms, mod) in permissionsByModule" :key="mod" class="perm-module-edit">
                  <strong>{{ mod }}</strong>
                  <div class="perm-checks">
                    <label v-for="p in perms" :key="p.id" class="perm-check">
                      <input type="checkbox" :checked="editForm.permissionIds.includes(p.id)" @change="togglePerm(p.id)" />
                      <span>{{ p.name }} <small>({{ p.code }})</small></span>
                    </label>
                  </div>
                </div>
              </div>
            </div>
            <div class="form-actions">
              <button type="submit" class="btn btn-primary">{{ $t('common.save') }}</button>
              <button type="button" class="btn btn-secondary" @click="showEditModal = false">{{ $t('common.cancel') }}</button>
            </div>
          </form>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.role-badge { display: inline-block; padding: 3px 12px; border-radius: 12px; font-size: 0.78rem; font-weight: 700; }
.role-role_admin { background: rgba(239, 68, 68, 0.15); color: #ef4444; }
.role-role_manager { background: rgba(59, 130, 246, 0.15); color: #3b82f6; }
.role-role_user { background: rgba(16, 185, 129, 0.15); color: #10b981; }
.scope-badge { background: rgba(139, 92, 246, 0.12); color: #a78bfa; padding: 2px 8px; border-radius: 8px; font-size: 0.75rem; font-weight: 600; }
.perm-modules { display: grid; grid-template-columns: repeat(auto-fill, minmax(260px, 1fr)); gap: 14px; }
.perm-module { background: rgba(255,255,255,0.03); border-radius: 8px; padding: 12px 16px; }
.perm-module h4 { margin: 0 0 8px; font-size: 0.88rem; color: #f59e0b; text-transform: capitalize; }
.perm-list { display: flex; flex-wrap: wrap; gap: 6px; }
.perm-tag { background: rgba(99, 102, 241, 0.12); color: #818cf8; padding: 2px 8px; border-radius: 6px; font-size: 0.72rem; font-family: monospace; }
.perm-modules-edit { display: flex; flex-direction: column; gap: 14px; max-height: 300px; overflow-y: auto; }
.perm-module-edit strong { display: block; margin-bottom: 6px; color: #f59e0b; text-transform: capitalize; }
.perm-checks { display: flex; flex-wrap: wrap; gap: 8px; }
.perm-check { display: flex; align-items: center; gap: 6px; cursor: pointer; font-size: 0.82rem; color: #cbd5e1; }
.perm-check small { color: #64748b; }
.modal-wide { width: 640px; max-width: 90vw; }
.modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); display: flex; align-items: center; justify-content: center; z-index: 1000; }
.modal-card { background: var(--card-bg, #1e293b); border-radius: 12px; box-shadow: 0 20px 60px rgba(0,0,0,0.4); }
.modal-header { display: flex; justify-content: space-between; align-items: center; padding: 20px 24px 12px; }
.modal-header h3 { margin: 0; font-size: 1.1rem; color: #f1f5f9; }
.modal-close { background: none; border: none; color: #94a3b8; font-size: 1.2rem; cursor: pointer; }
.modal-body { padding: 12px 24px 20px; max-height: 70vh; overflow-y: auto; }
</style>
