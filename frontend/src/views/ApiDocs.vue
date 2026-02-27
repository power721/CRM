<script setup>
import { ref } from 'vue'
import { useI18n } from 'vue-i18n'

const { t } = useI18n()
const expandedGroup = ref('')

function toggle(g) { expandedGroup.value = expandedGroup.value === g ? '' : g }

const apiGroups = [
  { key: 'auth', label: 'Authentication', endpoints: [
    { method: 'POST', path: '/api/auth/login', desc: 'Login with username/password' },
    { method: 'POST', path: '/api/auth/register', desc: 'Register a new user' },
    { method: 'GET', path: '/api/auth/me', desc: 'Get current user info' },
  ]},
  { key: 'customers', label: 'Customers', endpoints: [
    { method: 'GET', path: '/api/customers', desc: 'List customers (paginated, filterable)' },
    { method: 'GET', path: '/api/customers/{id}', desc: 'Get customer by ID' },
    { method: 'POST', path: '/api/customers', desc: 'Create a new customer' },
    { method: 'PUT', path: '/api/customers/{id}', desc: 'Update customer' },
    { method: 'DELETE', path: '/api/customers/{id}', desc: 'Delete customer' },
  ]},
  { key: 'contacts', label: 'Contacts', endpoints: [
    { method: 'GET', path: '/api/contacts', desc: 'List contacts' },
    { method: 'POST', path: '/api/contacts', desc: 'Create contact' },
    { method: 'PUT', path: '/api/contacts/{id}', desc: 'Update contact' },
    { method: 'DELETE', path: '/api/contacts/{id}', desc: 'Delete contact' },
  ]},
  { key: 'deals', label: 'Deals', endpoints: [
    { method: 'GET', path: '/api/deals', desc: 'List deals (paginated)' },
    { method: 'POST', path: '/api/deals', desc: 'Create deal' },
    { method: 'PUT', path: '/api/deals/{id}', desc: 'Update deal' },
    { method: 'PUT', path: '/api/deals/{id}/stage', desc: 'Change deal stage' },
    { method: 'DELETE', path: '/api/deals/{id}', desc: 'Delete deal' },
  ]},
  { key: 'contracts', label: 'Contracts', endpoints: [
    { method: 'GET', path: '/api/contracts', desc: 'List contracts' },
    { method: 'POST', path: '/api/contracts', desc: 'Create contract' },
    { method: 'PUT', path: '/api/contracts/{id}', desc: 'Update contract' },
    { method: 'DELETE', path: '/api/contracts/{id}', desc: 'Delete contract' },
  ]},
  { key: 'products', label: 'Products', endpoints: [
    { method: 'GET', path: '/api/products', desc: 'List products' },
    { method: 'POST', path: '/api/products', desc: 'Create product' },
    { method: 'PUT', path: '/api/products/{id}', desc: 'Update product' },
    { method: 'DELETE', path: '/api/products/{id}', desc: 'Delete product' },
  ]},
  { key: 'activities', label: 'Activities', endpoints: [
    { method: 'GET', path: '/api/activities', desc: 'List activities' },
    { method: 'POST', path: '/api/activities', desc: 'Create activity' },
    { method: 'PUT', path: '/api/activities/{id}', desc: 'Update activity' },
    { method: 'DELETE', path: '/api/activities/{id}', desc: 'Delete activity' },
  ]},
  { key: 'reports', label: 'Reports & Analytics', endpoints: [
    { method: 'GET', path: '/api/reports/sales-trends', desc: 'Sales trends (params: months)' },
    { method: 'GET', path: '/api/reports/performance', desc: 'Performance report' },
    { method: 'GET', path: '/api/reports/conversion', desc: 'Conversion analysis' },
    { method: 'GET', path: '/api/reports/forecast', desc: 'Sales forecast' },
    { method: 'GET', path: '/api/reports/sales-funnel', desc: 'Sales funnel analysis' },
    { method: 'GET', path: '/api/reports/sales-ranking', desc: 'Sales ranking' },
    { method: 'GET', path: '/api/reports/rfm', desc: 'RFM customer value analysis' },
    { method: 'GET', path: '/api/reports/dashboard-summary', desc: 'Dashboard summary' },
    { method: 'GET', path: '/api/reports/channel-analytics', desc: 'Channel analytics' },
  ]},
  { key: 'tickets', label: 'Tickets & Service', endpoints: [
    { method: 'GET', path: '/api/tickets', desc: 'List tickets' },
    { method: 'POST', path: '/api/tickets', desc: 'Create ticket' },
    { method: 'PUT', path: '/api/tickets/{id}/status', desc: 'Update ticket status' },
    { method: 'GET', path: '/api/complaints', desc: 'List complaints' },
    { method: 'GET', path: '/api/surveys', desc: 'List surveys' },
  ]},
  { key: 'campaigns', label: 'Marketing', endpoints: [
    { method: 'GET', path: '/api/campaigns', desc: 'List campaigns' },
    { method: 'POST', path: '/api/campaigns', desc: 'Create campaign' },
    { method: 'POST', path: '/api/sms/send', desc: 'Send SMS' },
    { method: 'GET', path: '/api/marketing-forms', desc: 'List marketing forms' },
  ]},
  { key: 'system', label: 'System', endpoints: [
    { method: 'GET', path: '/api/roles', desc: 'List roles with permissions' },
    { method: 'PUT', path: '/api/roles/{id}', desc: 'Update role permissions/scope' },
    { method: 'GET', path: '/api/roles/permissions', desc: 'List all permissions' },
    { method: 'POST', path: '/api/roles/permissions/init', desc: 'Initialize default permissions' },
    { method: 'GET', path: '/api/audit-logs', desc: 'List audit/operation logs' },
    { method: 'GET', path: '/api/approval-flows', desc: 'List approval flows' },
    { method: 'POST', path: '/api/approval-flows', desc: 'Create approval flow' },
    { method: 'PUT', path: '/api/approval-flows/{id}/approve', desc: 'Approve flow' },
    { method: 'PUT', path: '/api/approval-flows/{id}/reject', desc: 'Reject flow' },
  ]},
  { key: 'importExport', label: 'Import / Export', endpoints: [
    { method: 'GET', path: '/api/import-export/export/{entity}/csv', desc: 'Export as CSV' },
    { method: 'GET', path: '/api/import-export/export/{entity}/excel', desc: 'Export as Excel' },
    { method: 'POST', path: '/api/import-export/import/{entity}', desc: 'Import from CSV/Excel' },
  ]},
  { key: 'users', label: 'Users', endpoints: [
    { method: 'GET', path: '/api/users', desc: 'List all users' },
    { method: 'POST', path: '/api/users', desc: 'Create user' },
    { method: 'PUT', path: '/api/users/{id}', desc: 'Update user' },
    { method: 'DELETE', path: '/api/users/{id}', desc: 'Delete user' },
  ]},
]

const methodColors = { GET: '#10b981', POST: '#3b82f6', PUT: '#f59e0b', DELETE: '#ef4444' }
</script>

<template>
  <div>
    <div class="page-header"><h2>{{ $t('apiDocs.title') }}</h2></div>
    <p class="subtitle">{{ $t('apiDocs.subtitle') }}</p>

    <div class="api-groups">
      <div v-for="g in apiGroups" :key="g.key" class="api-group">
        <div class="group-header" @click="toggle(g.key)">
          <h3>{{ g.label }} <span class="ep-count">({{ g.endpoints.length }})</span></h3>
          <span class="chevron" :class="{ open: expandedGroup === g.key }">▸</span>
        </div>
        <div v-if="expandedGroup === g.key" class="group-body">
          <div v-for="ep in g.endpoints" :key="ep.path + ep.method" class="endpoint-row">
            <span class="method-badge" :style="{ background: methodColors[ep.method] + '22', color: methodColors[ep.method] }">{{ ep.method }}</span>
            <code class="path-text">{{ ep.path }}</code>
            <span class="ep-desc">{{ ep.desc }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.subtitle { color: #94a3b8; font-size: 0.88rem; margin: -8px 0 20px; }
.api-groups { display: flex; flex-direction: column; gap: 4px; }
.api-group { background: var(--card-bg, #1e293b); border-radius: 8px; overflow: hidden; }
.group-header { display: flex; justify-content: space-between; align-items: center; padding: 14px 20px; cursor: pointer; transition: background 0.15s; }
.group-header:hover { background: rgba(255,255,255,0.03); }
.group-header h3 { margin: 0; font-size: 0.95rem; color: #f1f5f9; }
.ep-count { color: #64748b; font-weight: 400; }
.chevron { color: #64748b; transition: transform 0.2s; font-size: 0.9rem; }
.chevron.open { transform: rotate(90deg); }
.group-body { padding: 0 20px 16px; }
.endpoint-row { display: flex; align-items: center; gap: 12px; padding: 8px 0; border-bottom: 1px solid rgba(255,255,255,0.04); }
.endpoint-row:last-child { border: none; }
.method-badge { display: inline-block; padding: 2px 8px; border-radius: 4px; font-size: 0.72rem; font-weight: 700; min-width: 52px; text-align: center; font-family: monospace; }
.path-text { font-size: 0.82rem; color: #e2e8f0; min-width: 280px; }
.ep-desc { font-size: 0.8rem; color: #94a3b8; }
</style>
