<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useI18n } from 'vue-i18n'
import { useRouter, useRoute } from 'vue-router'
import auth from './auth.js'
import api from './api.js'
import GlobalSearch from './components/GlobalSearch.vue'

const { t, locale } = useI18n()
const router = useRouter()
const route = useRoute()
const sidebarCollapsed = ref(false)
const mobileMenuOpen = ref(false)
const unreadCount = ref(0)
let pollTimer = null

const isLoginPage = computed(() => route.path === '/login')

const navGroups = [
  {
    labelKey: 'nav.group.overview',
    items: [
      { path: '/', labelKey: 'nav.dashboard', icon: '📊' },
    ],
  },
  {
    labelKey: 'nav.group.crm',
    items: [
      { path: '/leads', labelKey: 'nav.leads', icon: '🎯' },
      { path: '/customers', labelKey: 'nav.customers', icon: '🏢' },
      { path: '/follow-ups', labelKey: 'nav.followUps', icon: '📝' },
      { path: '/pool', labelKey: 'nav.pool', icon: '🌊' },
      { path: '/tags', labelKey: 'nav.tags', icon: '🏷️' },
      { path: '/contacts', labelKey: 'nav.contacts', icon: '👤' },
    ],
  },
  {
    labelKey: 'nav.group.sales',
    items: [
      { path: '/pipeline', labelKey: 'nav.pipeline', icon: '🔀' },
      { path: '/deals', labelKey: 'nav.deals', icon: '💰' },
      { path: '/forecast', labelKey: 'nav.forecast', icon: '📈' },
      { path: '/quotes', labelKey: 'nav.quotes', icon: '📄' },
      { path: '/contracts', labelKey: 'nav.contracts', icon: '📝' },
      { path: '/payments', labelKey: 'nav.payments', icon: '💳' },
      { path: '/products', labelKey: 'nav.products', icon: '📦' },
    ],
  },
  {
    labelKey: 'nav.group.marketing',
    items: [
      { path: '/campaigns', labelKey: 'nav.campaigns', icon: '📢' },
      { path: '/sms', labelKey: 'nav.sms', icon: '📱' },
      { path: '/marketing-forms', labelKey: 'nav.marketingForms', icon: '📋' },
      { path: '/channel-analytics', labelKey: 'nav.channelAnalytics', icon: '📊' },
    ],
  },
  {
    labelKey: 'nav.group.service',
    items: [
      { path: '/tickets', labelKey: 'nav.tickets', icon: '🎫' },
      { path: '/complaints', labelKey: 'nav.complaints', icon: '⚠️' },
      { path: '/sla-policies', labelKey: 'nav.slaPolicies', icon: '⏱️' },
      { path: '/knowledge', labelKey: 'nav.knowledge', icon: '📚' },
      { path: '/surveys', labelKey: 'nav.surveys', icon: '⭐' },
    ],
  },
  {
    labelKey: 'nav.group.operations',
    items: [
      { path: '/activities', labelKey: 'nav.activities', icon: '📋' },
      { path: '/calendar', labelKey: 'nav.calendar', icon: '📅' },
      { path: '/emails', labelKey: 'nav.emails', icon: '✉️' },
    ],
  },
  {
    labelKey: 'nav.group.analytics',
    items: [
      { path: '/sales-funnel', labelKey: 'nav.salesFunnel', icon: '🔻' },
      { path: '/sales-ranking', labelKey: 'nav.salesRanking', icon: '🏆' },
      { path: '/rfm', labelKey: 'nav.rfm', icon: '💎' },
      { path: '/custom-reports', labelKey: 'nav.customReports', icon: '📝' },
      { path: '/reports', labelKey: 'nav.reports', icon: '📈' },
      { path: '/predictive', labelKey: 'nav.predictive', icon: '🔮' },
    ],
  },
  {
    labelKey: 'nav.group.advanced',
    items: [
      { path: '/workflow-designer', labelKey: 'nav.workflowDesigner', icon: '⚡' },
      { path: '/organizations', labelKey: 'nav.organizations', icon: '🏢' },
      { path: '/currencies', labelKey: 'nav.currencies', icon: '💱' },
    ],
  },
  {
    labelKey: 'nav.group.system',
    items: [
      { path: '/role-management', labelKey: 'nav.roleManagement', icon: '🔐' },
      { path: '/approval-flows', labelKey: 'nav.approvalFlows', icon: '✅' },
      { path: '/operation-logs', labelKey: 'nav.operationLogs', icon: '🔍' },
      { path: '/api-docs', labelKey: 'nav.apiDocs', icon: '📡' },
      { path: '/data-import-export', labelKey: 'nav.dataImportExport', icon: '📦' },
    ],
  },
]

const savedExpanded = JSON.parse(localStorage.getItem('crm-nav-expanded') || 'null')
const expandedGroups = ref(savedExpanded || { 'nav.group.overview': true })

function toggleGroup(key) {
  expandedGroups.value[key] = !expandedGroups.value[key]
  localStorage.setItem('crm-nav-expanded', JSON.stringify(expandedGroups.value))
}

function isGroupExpanded(key) {
  return !!expandedGroups.value[key]
}

function autoExpandActiveGroup() {
  const path = route.path
  for (const group of navGroups) {
    if (group.items.some(item => path === item.path || (item.path !== '/' && path.startsWith(item.path)))) {
      expandedGroups.value[group.labelKey] = true
    }
  }
  const systemPaths = ['/workflows', '/notifications', '/users']
  if (systemPaths.some(p => path.startsWith(p))) {
    expandedGroups.value['nav.group.system'] = true
  }
  localStorage.setItem('crm-nav-expanded', JSON.stringify(expandedGroups.value))
}

function toggleMobileMenu() {
  mobileMenuOpen.value = !mobileMenuOpen.value
}

function closeMobileMenu() {
  mobileMenuOpen.value = false
}

async function fetchUnreadCount() {
  if (!auth.isLoggedIn) return
  try {
    const res = await api.getUnreadCount()
    unreadCount.value = res.data.count
  } catch (e) { /* ignore */ }
}

onMounted(() => {
  fetchUnreadCount()
  pollTimer = setInterval(fetchUnreadCount, 30000)
  autoExpandActiveGroup()
})

router.afterEach(() => {
  mobileMenuOpen.value = false
  autoExpandActiveGroup()
})

onUnmounted(() => {
  if (pollTimer) clearInterval(pollTimer)
})

const locales = ['en', 'zh', 'zh-TW', 'ja', 'ko']
const localeLabels = { en: 'English', zh: '简体中文', 'zh-TW': '繁體中文', ja: '日本語', ko: '한국어' }

function changeLocale(e) {
  locale.value = e.target.value
  localStorage.setItem('crm-locale', e.target.value)
}

function logout() {
  auth.logout()
  router.push('/login')
}
</script>

<template>
  <div v-if="isLoginPage">
    <router-view />
  </div>
  <div v-else class="app-layout">
    <div class="mobile-overlay" :class="{ visible: mobileMenuOpen }" @click="closeMobileMenu"></div>
    <aside class="sidebar" :class="{ collapsed: sidebarCollapsed, 'mobile-open': mobileMenuOpen }">
      <div class="sidebar-header">
        <h1 v-if="!sidebarCollapsed">CRM</h1>
        <button class="toggle-btn desktop-only" @click="sidebarCollapsed = !sidebarCollapsed">
          {{ sidebarCollapsed ? '→' : '←' }}
        </button>
        <button class="toggle-btn mobile-only" @click="closeMobileMenu">✕</button>
      </div>
      <nav class="sidebar-nav">
        <div v-for="group in navGroups" :key="group.labelKey" class="nav-group">
          <div v-if="!sidebarCollapsed" class="nav-group-label" @click="toggleGroup(group.labelKey)">
            <span>{{ $t(group.labelKey) }}</span>
            <span class="group-arrow" :class="{ expanded: isGroupExpanded(group.labelKey) }">&#9656;</span>
          </div>
          <div class="nav-group-items" :class="{ collapsed: !sidebarCollapsed && !isGroupExpanded(group.labelKey) }">
            <div class="nav-group-inner">
              <router-link
                v-for="item in group.items"
                :key="item.path"
                :to="item.path"
                class="nav-item"
                active-class="active"
                :exact="item.path === '/'"
              >
                <span class="nav-icon">{{ item.icon }}</span>
                <span v-if="!sidebarCollapsed" class="nav-label">{{ $t(item.labelKey) }}</span>
              </router-link>
            </div>
          </div>
        </div>
        <div class="nav-group">
          <div v-if="!sidebarCollapsed" class="nav-group-label" @click="toggleGroup('nav.group.system')">
            <span>{{ $t('nav.group.system') }}</span>
            <span class="group-arrow" :class="{ expanded: isGroupExpanded('nav.group.system') }">&#9656;</span>
          </div>
          <div class="nav-group-items" :class="{ collapsed: !sidebarCollapsed && !isGroupExpanded('nav.group.system') }">
            <div class="nav-group-inner">
              <router-link to="/workflows" class="nav-item" active-class="active">
                <span class="nav-icon">⚡</span>
                <span v-if="!sidebarCollapsed" class="nav-label">{{ $t('nav.workflows') }}</span>
              </router-link>
              <router-link to="/notifications" class="nav-item" active-class="active">
                <span class="nav-icon notif-icon-wrap">🔔<span v-if="unreadCount > 0" class="notif-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span></span>
                <span v-if="!sidebarCollapsed" class="nav-label">{{ $t('nav.notifications') }}</span>
              </router-link>
              <router-link v-if="auth.isAdmin()" to="/users" class="nav-item" active-class="active">
                <span class="nav-icon">👥</span>
                <span v-if="!sidebarCollapsed" class="nav-label">{{ $t('nav.users') }}</span>
              </router-link>
            </div>
          </div>
        </div>
      </nav>
      <div class="sidebar-footer">
        <div class="lang-select-wrapper">
          <span class="nav-icon">🌐</span>
          <select v-if="!sidebarCollapsed" class="lang-select" :value="locale" @change="changeLocale">
            <option v-for="loc in locales" :key="loc" :value="loc">{{ localeLabels[loc] }}</option>
          </select>
        </div>
        <div v-if="auth.isLoggedIn" class="user-info">
          <span class="nav-icon">👤</span>
          <span v-if="!sidebarCollapsed" class="nav-label user-name">{{ auth.user?.displayName }}</span>
        </div>
        <button v-if="auth.isLoggedIn" class="logout-btn" @click="logout">
          <span class="nav-icon">🚪</span>
          <span v-if="!sidebarCollapsed" class="nav-label">{{ $t('auth.logout') }}</span>
        </button>
      </div>
    </aside>
    <main class="main-content">
      <div class="main-header">
        <button class="hamburger-btn mobile-only" @click="toggleMobileMenu">☰</button>
        <GlobalSearch />
      </div>
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.app-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 240px;
  background: #1e293b;
  color: #e2e8f0;
  transition: width 0.3s ease;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar.collapsed {
  width: 64px;
}

.sidebar-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-bottom: 1px solid #334155;
}

.sidebar-header h1 {
  margin: 0;
  font-size: 1.5rem;
  font-weight: 700;
  color: #38bdf8;
}

.toggle-btn {
  background: none;
  border: 1px solid #475569;
  color: #94a3b8;
  cursor: pointer;
  padding: 4px 8px;
  border-radius: 4px;
  font-size: 14px;
}

.toggle-btn:hover {
  background: #334155;
  color: #e2e8f0;
}

.sidebar-nav {
  display: flex;
  flex-direction: column;
  padding: 8px;
  gap: 2px;
  overflow-y: auto;
  flex: 1;
}

.nav-group {
  margin-bottom: 4px;
}

.nav-group-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 16px 4px;
  font-size: 0.7rem;
  font-weight: 600;
  text-transform: uppercase;
  letter-spacing: 0.05em;
  color: #64748b;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  cursor: pointer;
  user-select: none;
  border-radius: 6px;
  transition: color 0.15s;
}

.nav-group-label:hover {
  color: #94a3b8;
}

.group-arrow {
  font-size: 0.65rem;
  transition: transform 0.2s ease;
  flex-shrink: 0;
}

.group-arrow.expanded {
  transform: rotate(90deg);
}

.nav-group-items {
  display: grid;
  grid-template-rows: 1fr;
  transition: grid-template-rows 0.25s ease, opacity 0.2s ease;
  opacity: 1;
  overflow: hidden;
}

.nav-group-items.collapsed {
  grid-template-rows: 0fr;
  opacity: 0;
}

.nav-group-inner {
  min-height: 0;
  overflow: hidden;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  border-radius: 8px;
  color: #94a3b8;
  text-decoration: none;
  transition: all 0.2s;
  font-size: 0.95rem;
}

.nav-item:hover {
  background: #334155;
  color: #e2e8f0;
}

.nav-item.active {
  background: #0f172a;
  color: #38bdf8;
}

.nav-icon {
  font-size: 1.2rem;
  flex-shrink: 0;
}

.notif-icon-wrap {
  position: relative;
}

.notif-badge {
  position: absolute;
  top: -6px;
  right: -10px;
  background: #ef4444;
  color: white;
  font-size: 0.6rem;
  font-weight: 700;
  padding: 1px 4px;
  border-radius: 10px;
  min-width: 16px;
  text-align: center;
  line-height: 1.2;
}

.main-content {
  flex: 1;
  background: #f1f5f9;
  padding: 24px;
  overflow-y: auto;
}

.main-header {
  display: flex;
  justify-content: flex-end;
  margin-bottom: 16px;
}

.sidebar-footer {
  margin-top: auto;
  padding: 8px;
  border-top: 1px solid #334155;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
  color: #94a3b8;
  font-size: 0.9rem;
}

.user-name {
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.logout-btn {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 10px 16px;
  border-radius: 8px;
  background: none;
  border: none;
  color: #f87171;
  cursor: pointer;
  font-size: 0.9rem;
  font-family: inherit;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: #334155;
  color: #fca5a5;
}

.lang-select-wrapper {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 8px 16px;
}

.lang-select {
  flex: 1;
  background: #334155;
  color: #e2e8f0;
  border: 1px solid #475569;
  border-radius: 6px;
  padding: 8px 10px;
  font-size: 0.9rem;
  font-family: inherit;
  cursor: pointer;
  outline: none;
  transition: border-color 0.2s;
  appearance: auto;
}

.lang-select:hover {
  border-color: #64748b;
}

.lang-select:focus {
  border-color: #38bdf8;
}

.lang-select option {
  background: #1e293b;
  color: #e2e8f0;
}

/* Mobile / Desktop visibility */
.mobile-only { display: none; }
.desktop-only { display: inline-flex; }

.mobile-overlay {
  display: none;
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: 998;
  opacity: 0;
  transition: opacity 0.3s;
}

.hamburger-btn {
  background: none;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 1.4rem;
  padding: 6px 10px;
  cursor: pointer;
  color: #475569;
  line-height: 1;
}
.hamburger-btn:hover { background: #e2e8f0; }

@media (max-width: 768px) {
  .mobile-only { display: inline-flex; }
  .desktop-only { display: none; }

  .sidebar {
    position: fixed;
    left: 0;
    top: 0;
    bottom: 0;
    z-index: 999;
    width: 260px;
    transform: translateX(-100%);
    transition: transform 0.3s ease;
  }
  .sidebar.collapsed { width: 260px; transform: translateX(-100%); }
  .sidebar.mobile-open { transform: translateX(0); }

  .mobile-overlay { display: block; }
  .mobile-overlay.visible { opacity: 1; pointer-events: auto; }

  .main-content { padding: 12px; }

  .main-header {
    justify-content: flex-start;
    gap: 12px;
  }

  .sidebar-header h1 { display: block !important; }
  .nav-group-label { display: block !important; }
  .nav-label { display: inline !important; }
}
</style>
