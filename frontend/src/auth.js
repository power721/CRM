import { reactive } from 'vue'

const state = reactive({
  user: JSON.parse(localStorage.getItem('crm-user') || 'null'),
  token: localStorage.getItem('crm-token') || null,
})

export default {
  state,

  get isLoggedIn() {
    return !!state.token
  },

  get user() {
    return state.user
  },

  get roles() {
    return state.user?.roles || []
  },

  hasRole(role) {
    return this.roles.includes(role)
  },

  isAdmin() {
    return this.hasRole('ROLE_ADMIN')
  },

  isManager() {
    return this.hasRole('ROLE_MANAGER') || this.hasRole('ROLE_ADMIN')
  },

  login(userData) {
    state.token = userData.token
    state.user = { id: userData.id, username: userData.username, displayName: userData.displayName, email: userData.email, roles: userData.roles }
    localStorage.setItem('crm-token', userData.token)
    localStorage.setItem('crm-user', JSON.stringify(state.user))
  },

  logout() {
    state.token = null
    state.user = null
    localStorage.removeItem('crm-token')
    localStorage.removeItem('crm-user')
  },

  updateUser(userData) {
    state.user = { ...state.user, ...userData }
    localStorage.setItem('crm-user', JSON.stringify(state.user))
  },
}
