<script setup>
import { ref, onMounted } from 'vue'
import api from '../api.js'

const data = ref(null)
const loading = ref(true)

onMounted(async () => {
  try {
    const res = await api.getDashboard()
    data.value = res.data
  } catch (e) {
    console.error('Failed to load dashboard', e)
  } finally {
    loading.value = false
  }
})

function formatCurrency(val) {
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(val || 0)
}
</script>

<template>
  <div>
    <div class="page-header">
      <h2>Dashboard</h2>
    </div>

    <div v-if="loading" class="card">Loading...</div>

    <template v-if="data">
      <div class="stats-grid">
        <div class="stat-card">
          <div class="stat-label">Total Customers</div>
          <div class="stat-value">{{ data.totalCustomers }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Total Contacts</div>
          <div class="stat-value">{{ data.totalContacts }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Open Deals</div>
          <div class="stat-value">{{ data.openDeals }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Won Deals</div>
          <div class="stat-value">{{ data.wonDeals }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Total Revenue</div>
          <div class="stat-value">{{ formatCurrency(data.totalRevenue) }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Pipeline Value</div>
          <div class="stat-value">{{ formatCurrency(data.pipelineValue) }}</div>
        </div>
        <div class="stat-card">
          <div class="stat-label">Pending Activities</div>
          <div class="stat-value">{{ data.pendingActivities }}</div>
        </div>
      </div>

      <div class="dashboard-grid">
        <div class="card">
          <h3>Customers by Status</h3>
          <div class="chart-bars" v-if="data.customersByStatus">
            <div class="bar-item" v-for="(count, status) in data.customersByStatus" :key="status">
              <span class="bar-label">{{ status }}</span>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: Math.max(count * 20, 8) + '%' }" :class="'bar-' + status.toLowerCase()"></div>
              </div>
              <span class="bar-count">{{ count }}</span>
            </div>
          </div>
        </div>

        <div class="card">
          <h3>Deals by Stage</h3>
          <div class="chart-bars" v-if="data.dealsByStage">
            <div class="bar-item" v-for="(count, stage) in data.dealsByStage" :key="stage">
              <span class="bar-label">{{ stage.replace('_', ' ') }}</span>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: Math.max(count * 20, 8) + '%' }" :class="'bar-' + stage.toLowerCase()"></div>
              </div>
              <span class="bar-count">{{ count }}</span>
            </div>
          </div>
        </div>
      </div>

      <div class="card" style="margin-top: 24px">
        <h3>Recent Activities</h3>
        <table class="data-table" v-if="data.recentActivities?.length">
          <thead>
            <tr>
              <th>Subject</th>
              <th>Type</th>
              <th>Customer</th>
              <th>Status</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="a in data.recentActivities" :key="a.id">
              <td>{{ a.subject }}</td>
              <td><span class="badge">{{ a.type }}</span></td>
              <td>{{ a.customer?.name || '-' }}</td>
              <td>{{ a.completed ? '✅ Done' : '⏳ Pending' }}</td>
            </tr>
          </tbody>
        </table>
        <div v-else class="empty-state"><p>No activities yet</p></div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.dashboard-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

h3 {
  font-size: 1.1rem;
  font-weight: 600;
  color: #0f172a;
  margin-bottom: 16px;
}

.chart-bars {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.bar-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-label {
  width: 100px;
  font-size: 0.8rem;
  font-weight: 600;
  color: #64748b;
  text-transform: capitalize;
}

.bar-track {
  flex: 1;
  height: 24px;
  background: #f1f5f9;
  border-radius: 6px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 6px;
  transition: width 0.5s ease;
}

.bar-count {
  font-weight: 700;
  font-size: 0.9rem;
  color: #0f172a;
  width: 30px;
  text-align: right;
}

.bar-lead { background: #3b82f6; }
.bar-prospect { background: #f59e0b; }
.bar-customer { background: #10b981; }
.bar-inactive { background: #94a3b8; }
.bar-qualification { background: #3b82f6; }
.bar-proposal { background: #f59e0b; }
.bar-negotiation { background: #8b5cf6; }
.bar-closed_won { background: #10b981; }
.bar-closed_lost { background: #ef4444; }

@media (max-width: 768px) {
  .dashboard-grid {
    grid-template-columns: 1fr;
  }
}
</style>
