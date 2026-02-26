<script setup>
import { ref, onMounted } from 'vue'
import { useI18n } from 'vue-i18n'
import api from '../api.js'

const { t } = useI18n()
const users = ref([])
const loading = ref(true)
const showForm = ref(false)
const editingUser = ref(null)
const allRoles = ref([])

const form = ref({ username: '', password: '', displayName: '', email: '', enabled: true, roles: [] })

async function load() {
  loading.value = true
  try {
    const [usersRes, rolesRes] = await Promise.all([api.getUsers(), api.getRoles()])
    users.value = usersRes.data
    allRoles.value = rolesRes.data
  } catch (e) {
    console.error('Failed to load users', e)
  } finally {
    loading.value = false
  }
}

function openCreate() {
  editingUser.value = null
  form.value = { username: '', password: '', displayName: '', email: '', enabled: true, roles: ['ROLE_USER'] }
  showForm.value = true
}

function openEdit(user) {
  editingUser.value = user
  form.value = { username: user.username, password: '', displayName: user.displayName, email: user.email, enabled: user.enabled, roles: [...user.roles] }
  showForm.value = true
}

async function save() {
  try {
    if (editingUser.value) {
      const data = { ...form.value }
      if (!data.password) delete data.password
      await api.updateUser(editingUser.value.id, data)
    } else {
      await api.createUser(form.value)
    }
    showForm.value = false
    await load()
  } catch (e) {
    alert(e.response?.data?.error || t('common.saveFailed'))
  }
}

async function remove(id) {
  if (!confirm(t('common.confirmDelete'))) return
  try {
    await api.deleteUser(id)
    await load()
  } catch (e) {
    console.error('Failed to delete', e)
  }
}

function toggleRole(role) {
  const idx = form.value.roles.indexOf(role)
  if (idx >= 0) form.value.roles.splice(idx, 1)
  else form.value.roles.push(role)
}

function formatRole(role) {
  return role.replace('ROLE_', '')
}

onMounted(load)
</script>

<template>
  <div>
    <div class="page-header">
      <h2>{{ $t('users.title') }}</h2>
      <button class="btn btn-primary" @click="openCreate">{{ $t('users.newUser') }}</button>
    </div>

    <div v-if="showForm" class="card" style="margin-bottom: 24px">
      <h3>{{ editingUser ? $t('users.editUser') : $t('users.newUserTitle') }}</h3>
      <form @submit.prevent="save">
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('auth.username') }} *</label>
            <input v-model="form.username" class="form-control" required :disabled="!!editingUser" />
          </div>
          <div class="form-group">
            <label>{{ $t('auth.password') }} {{ editingUser ? '' : '*' }}</label>
            <input v-model="form.password" type="password" class="form-control" :required="!editingUser" :placeholder="editingUser ? $t('users.leaveBlank') : ''" />
          </div>
        </div>
        <div class="form-row">
          <div class="form-group">
            <label>{{ $t('users.displayName') }}</label>
            <input v-model="form.displayName" class="form-control" />
          </div>
          <div class="form-group">
            <label>{{ $t('common.email') }}</label>
            <input v-model="form.email" type="email" class="form-control" />
          </div>
        </div>
        <div class="form-group">
          <label>{{ $t('users.roles') }}</label>
          <div class="role-checkboxes">
            <label v-for="role in allRoles" :key="role" class="role-checkbox">
              <input type="checkbox" :checked="form.roles.includes(role)" @change="toggleRole(role)" />
              {{ formatRole(role) }}
            </label>
          </div>
        </div>
        <div class="form-group">
          <label>
            <input type="checkbox" v-model="form.enabled" /> {{ $t('users.enabled') }}
          </label>
        </div>
        <div class="form-actions">
          <button type="submit" class="btn btn-primary">{{ editingUser ? $t('common.update') : $t('common.create') }}</button>
          <button type="button" class="btn btn-secondary" @click="showForm = false">{{ $t('common.cancel') }}</button>
        </div>
      </form>
    </div>

    <div class="card">
      <table class="data-table" v-if="users.length">
        <thead>
          <tr>
            <th>{{ $t('auth.username') }}</th>
            <th>{{ $t('users.displayName') }}</th>
            <th>{{ $t('common.email') }}</th>
            <th>{{ $t('users.roles') }}</th>
            <th>{{ $t('users.enabled') }}</th>
            <th>{{ $t('common.actions') }}</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="u in users" :key="u.id">
            <td><strong>{{ u.username }}</strong></td>
            <td>{{ u.displayName }}</td>
            <td>{{ u.email }}</td>
            <td>
              <span v-for="r in u.roles" :key="r" class="badge badge-role">{{ formatRole(r) }}</span>
            </td>
            <td>{{ u.enabled ? '✅' : '❌' }}</td>
            <td class="actions">
              <button class="btn btn-secondary btn-sm" @click="openEdit(u)">{{ $t('common.edit') }}</button>
              <button class="btn btn-danger btn-sm" @click="remove(u.id)">{{ $t('common.delete') }}</button>
            </td>
          </tr>
        </tbody>
      </table>
      <div v-else-if="!loading" class="empty-state">
        <p>{{ $t('users.noUsers') }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped>
h3 {
  margin-bottom: 16px;
  font-size: 1.1rem;
  color: #0f172a;
}

.role-checkboxes {
  display: flex;
  gap: 16px;
}

.role-checkbox {
  display: flex;
  align-items: center;
  gap: 6px;
  font-weight: 400;
  cursor: pointer;
}

.badge-role {
  background: #ede9fe;
  color: #5b21b6;
  margin-right: 4px;
}
</style>
