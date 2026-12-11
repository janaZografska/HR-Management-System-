<template>
  <PageShell
    eyebrow="Dashboard"
    :title="`${greeting}, Admin`"
    :description="currentDate"
  >
    <div class="dashboard-content">
      <p class="dashboard-summary">
        Here’s what’s happening in your team today.
        You have
        <strong>
          {{ dashboard.stats.upcomingVacations }}
        </strong>
        upcoming vacations and
        <strong>
          {{ dashboard.stats.absencesThisMonth }}
        </strong>
        absences recorded this month.
      </p>

      <div
        v-if="errorMessage"
        class="dashboard-retry"
      >
        <v-btn
          variant="text"
          color="primary"
          size="small"
          :disabled="loading"
          @click="loadDashboard"
        >
          Try again
        </v-btn>
      </div>

      <section class="dashboard-stats">
        <DashboardStatCard
          title="Total employees"
          :value="dashboard.stats.totalEmployees"
          subtitle="Across all departments"
          icon="mdi-account-group-outline"
          icon-color="#168C8C"
          icon-background="rgba(22, 140, 140, 0.12)"
          to="/employees"
          :loading="loading"
        />

        <DashboardStatCard
          title="Active employees"
          :value="dashboard.stats.activeEmployees"
          subtitle="Currently employed"
          icon="mdi-account-check-outline"
          icon-color="#16803C"
          icon-background="rgba(34, 197, 94, 0.12)"
          to="/employees"
          :loading="loading"
        />

        <DashboardStatCard
          title="Absences this month"
          :value="dashboard.stats.absencesThisMonth"
          subtitle="Across all absence types"
          icon="mdi-calendar-remove-outline"
          icon-color="#C47A00"
          icon-background="rgba(244, 172, 50, 0.16)"
          to="/absences"
          :loading="loading"
        />

        <DashboardStatCard
          title="Upcoming vacations"
          :value="dashboard.stats.upcomingVacations"
          subtitle="In the next 30 days"
          icon="mdi-calendar-star-outline"
          icon-color="#C43D4B"
          icon-background="rgba(239, 91, 104, 0.12)"
          to="/vacation/plans"
          :loading="loading"
        />
      </section>

      <section class="dashboard-list-grid">
        <DashboardRequestList
          title="Upcoming vacations"
          icon="mdi-calendar-month-outline"
          link-text="View vacation plans"
          to="/vacation/plans"
          :items="dashboard.upcomingVacations"
          display-mode="days"
          :loading="loading"
          empty-icon="mdi-calendar-check-outline"
          empty-title="No upcoming vacations"
          empty-description="There are no approved vacations starting in the next 30 days."
        />

        <DashboardRequestList
          title="Recent vacation requests"
          icon="mdi-history"
          link-text="View requests"
          to="/vacation/plans"
          :items="dashboard.recentVacationRequests"
          display-mode="status"
          :loading="loading"
          empty-icon="mdi-file-check-outline"
          empty-title="No vacation requests"
          empty-description="Vacation requests will appear here after they are created."
        />
      </section>

      <section class="dashboard-bottom-grid">
        <DashboardAbsenceOverview
          :overview="dashboard.absenceOverview"
          :loading="loading"
        />

        <DashboardQuickActions />
      </section>
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import {
  computed,
  onMounted,
  ref,
} from 'vue'

import PageShell from '@/components/PageShell.vue'
import DashboardStatCard from '@/components/DashboardStatCard.vue'
import DashboardRequestList from '@/components/DashboardRequestList.vue'
import DashboardAbsenceOverview from '@/components/DashboardAbsenceOverview.vue'
import DashboardQuickActions from '@/components/DashboardQuickActions.vue'

import { getDashboardData } from '@/services/dashboardService'

import type { DashboardData } from '@/types/dashboard'

import { useSnackbarStore } from '@/stores/snackbar'

defineOptions({
  name: 'HomePage',
})

const snackbar = useSnackbarStore()

const emptyDashboard: DashboardData = {
  stats: {
    totalEmployees: 0,
    activeEmployees: 0,
    absencesThisMonth: 0,
    upcomingVacations: 0,
  },
  upcomingVacations: [],
  recentVacationRequests: [],
  absenceOverview: {
    total: 0,
    categories: [
      {
        label: 'Sick leave',
        value: 0,
        color: '#2CA6A4',
      },
      {
        label: 'Parental leave',
        value: 0,
        color: '#5B9DEF',
      },
      {
        label: 'Medical leave',
        value: 0,
        color: '#F4AC32',
      },
    ],
  },
}

const dashboard = ref<DashboardData>(emptyDashboard)
const loading = ref(false)
const errorMessage = ref('')

const greeting = computed(() => {
  const hour = new Date().getHours()

  if (hour < 12) {
    return 'Good morning'
  }

  if (hour < 18) {
    return 'Good afternoon'
  }

  return 'Good evening'
})

const currentDate = computed(() => {
  return new Intl.DateTimeFormat('en-GB', {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
    year: 'numeric',
  }).format(new Date())
})

let dashboardRequestId = 0

const loadDashboard = async () => {
  const requestId = ++dashboardRequestId

  loading.value = true
  errorMessage.value = ''

  try {
    const data = await getDashboardData()

    if (requestId !== dashboardRequestId) return

    dashboard.value = data
  } catch (error) {
  if (requestId !== dashboardRequestId) return

  console.error(
    'Failed to load dashboard:',
    error,
  )

  errorMessage.value =
    'Dashboard data could not be loaded. Please try again.'

  snackbar.showError(errorMessage.value)
} finally {
    if (requestId === dashboardRequestId) {
      loading.value = false
    }
  }
}

onMounted(loadDashboard)
</script>

<style scoped>
.dashboard-content {
  width: 100%;
  min-height: 0;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding-bottom: 16px;
}

.dashboard-summary {
  margin: 0;
  color: rgba(
    var(--v-theme-on-surface),
    0.65
  );
  font-size: 14px;
  line-height: 1.5;
}

.dashboard-summary strong {
  color: rgb(var(--v-theme-primary));
  font-weight: 700;
}

.dashboard-retry {
  display: flex;
  justify-content: flex-end;
}

.dashboard-stats {
  display: grid;
  grid-template-columns:
    repeat(4, minmax(0, 1fr));
  gap: 16px;
}

.dashboard-list-grid,
.dashboard-bottom-grid {
  display: grid;
  grid-template-columns:
    repeat(2, minmax(0, 1fr));
  gap: 16px;
}

@media (max-width: 1200px) {
  .dashboard-stats {
    grid-template-columns:
      repeat(2, minmax(0, 1fr));
  }

  .dashboard-list-grid,
  .dashboard-bottom-grid {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 600px) {
  .dashboard-stats {
    grid-template-columns: 1fr;
  }
}
</style>