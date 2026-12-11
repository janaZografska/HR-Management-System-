<template>
  <PageShell
    eyebrow="Home / Vacation"
    title="Vacation Plans"
    description="Manage all vacation plans."
    class="vacation-shell"
  >
    <template #actions>
      <v-btn
        color="primary"
        prepend-icon="mdi-calendar-plus"
        class="create-vacation-button"
        to="/vacation/usage/new"
      >
        Add Vacation Request
      </v-btn>
    </template>

    <div class="vacation-page">
      <div class="vacation-filters">
        <v-text-field
          v-model="search"
          placeholder="Search employees by name or personnel number..."
          prepend-inner-icon="mdi-magnify"
          variant="outlined"
          density="comfortable"
          hide-details
          clearable
          class="search-field"
        />

        <div class="year-filter">
          <span class="year-filter__label">Year:</span>
          <v-select
            v-model="selectedYear"
            :items="yearOptions"
            variant="plain"
            density="compact"
            hide-details
            class="year-select"
          />
        </div>

        <v-btn to="/approvals" variant="tonal" color="primary">Pending approvals</v-btn>
      </div>
      

      <VacationPlansTable
        :plans="vacationPlans"
        :loading="loading"
        @edit-max-days="handleEditMaxDays"
        @requests="handleRequests"
        @usage="handleUsage"
      />

      <Pagination
        :current-page="currentPage"
        :total-pages="totalPages"
        :total-items="totalItems"
        :page-size="pageSize"
        item-label="records"
        @update:current-page="goToPage"
        @update:page-size="changePageSize"
      />

      <VacationRequestsDialog
        v-model="requestsDialogOpen"
        :plan="selectedVacationPlan"
        @edit="handleRequestEdit"
      />
      <VacationMaxDaysDialog
        v-model="maxDaysDialogOpen"
        :plan="selectedMaxDaysPlan"
        @updated="refreshPlans++"
      />
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import axios from 'axios'
import { useRouter } from 'vue-router'
import PageShell from '@/components/PageShell.vue'
import VacationPlansTable from '@/components/vacation/VacationPlansTable.vue'
import VacationRequestsDialog from '@/components/vacation/VacationRequestsDialog.vue'
import Pagination from '@/components/Pagination.vue'
import { usePagination } from '@/composables/usePagination'
import { getVacationPlans } from '@/services/vacationService'
import { useSnackbarStore } from '@/stores/snackbar'
import type { AbsenceRequest, VacationPlan } from '@/types/vacation'
import VacationMaxDaysDialog from '@/components/vacation/VacationMaxDaysDialog.vue'

const router = useRouter()
const snackbar = useSnackbarStore()

const vacationPlans = ref<VacationPlan[]>([])
const loading = ref(false)
const requestsDialogOpen = ref(false)
const selectedVacationPlan = ref<VacationPlan | null>(null)
const maxDaysDialogOpen = ref(false)
const selectedMaxDaysPlan = ref<VacationPlan | null>(null)
const refreshPlans = ref(0)

const search = ref<string | null>('')
const selectedYear = ref<number | 'All'>('All')

const {
  currentPage,
  pageSize,
  totalItems,
  totalPages,
  setTotalItems,
  goToPage,
  changePageSize,
} = usePagination(10)

const currentYear = new Date().getFullYear()
const yearOptions = [
  'All',
  ...Array.from({ length: 10 }, (_, index) => currentYear + 1 - index),
]

watch([search, selectedYear], () => {
  goToPage(1)
})

watch(
  [currentPage, pageSize, search, selectedYear,refreshPlans],
  (_values, _oldValues, onCleanup) => {
    const controller = new AbortController()
    let active = true
    const term = (search.value ?? '').trim()

    loading.value = true

    const timeout = window.setTimeout(async () => {
      try {
        const response = await getVacationPlans(
          {
            page: currentPage.value - 1,
            size: pageSize.value,
            year: selectedYear.value === 'All'
              ? undefined
              : selectedYear.value,
            ...(term
              ? /^\d+$/.test(term)
                ? { employeeNumber: term }
                : { employeeName: term }
              : {}),
          },
          controller.signal,
        )

        if (!active) return

        vacationPlans.value = response.content
        setTotalItems(response.totalElements)
      } catch (error) {
        if (!active || axios.isCancel(error)) return

        vacationPlans.value = []
        setTotalItems(0)
        snackbar.showError('Failed to load vacation plans.')
      } finally {
        if (active) loading.value = false
      }
    }, term ? 300 : 0)

    onCleanup(() => {
      active = false
      window.clearTimeout(timeout)
      controller.abort()
    })
  },
  { immediate: true },
)

const handleRequests = (plan: VacationPlan) => {
  selectedVacationPlan.value = plan
  requestsDialogOpen.value = true
}

const handleRequestEdit = (request: AbsenceRequest) => {
  if (!selectedVacationPlan.value) return

  router.push({
    name: 'VacationUsageEdit',
    params: { requestId: request.id },
    query: {
      employeeId: selectedVacationPlan.value.employeeId,
      year: String(selectedVacationPlan.value.year),
    },
  })
}

const handleUsage = (plan: VacationPlan) => {
  router.push({
    name: 'VacationUsageNew',
    query: {
      employeeId: plan.employeeId,
      year: String(plan.year),
    },
  })
}
const handleEditMaxDays = (plan: VacationPlan) => {
  selectedMaxDaysPlan.value = plan
  maxDaysDialogOpen.value = true
}
</script>

<style scoped>
.vacation-shell :deep(.page-content) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.vacation-page {
  width: 100%;
flex: 1 1 auto;
  display: flex;
  flex-direction: column;
  gap: 16px;
  min-height: 0;
}

.vacation-filters {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-field {
  flex: 1;
  max-width: 460px;
  height: 44px;
}

.search-field :deep(.v-field) {
  height: 44px;
  min-height: 44px !important;
  border-radius: 24px;
  background: rgb(var(--v-theme-surface));
  display: flex;
  align-items: center;
}

.search-field :deep(.v-field__outline) {
  --v-field-border-opacity: 1;
  color: rgba(var(--v-theme-on-surface), 0.15);
}

.search-field :deep(.v-field--focused .v-field__outline) {
  color: rgb(var(--v-theme-primary));
}

.search-field :deep(input::placeholder) {
  opacity: 0.6;
  font-size: 14px;
}

.search-field :deep(.v-field__prepend-inner) {
  opacity: 0.55;
  padding-top: 0;
  align-self: center;
}

.year-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 0 14px;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.15);
  border-radius: 24px;
  background: rgb(var(--v-theme-surface));
  height: 44px;
  box-sizing: border-box;
}

.year-filter__label {
  font-size: 14px;
  color: rgba(var(--v-theme-on-surface), 0.65);
  white-space: nowrap;
  line-height: 1;
  display: flex;
  align-items: center;
}

.year-select {
  min-width: 50px;
  width: max-content;
  display: flex;
  align-items: center;
}

.year-select :deep(.v-field) {
  display: flex;
  align-items: center;
  background: transparent;
  box-shadow: none;
  height: 100%;
}

.year-select :deep(.v-field__input) {
  min-height: unset;
  padding: 0;
  margin: 0;
  line-height: 1;
  font-weight: 600;
  font-size: 14px;
  align-self: center;
  color: rgb(var(--v-theme-on-surface));
}

.year-select :deep(.v-field__outline) {
  display: none;
}

.status-toggle {
  display: flex;
  gap: 4px;
  padding: 4px;
  margin-left: auto;
  background: rgba(var(--v-theme-on-surface), 0.08);
  border-radius: 24px;
}

.status-toggle__btn {
  border: none;
  background: transparent;
  padding: 8px 18px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: rgba(var(--v-theme-on-surface), 0.65);
  cursor: pointer;
  transition:
    background 0.15s ease,
    color 0.15s ease;
}

.status-toggle__btn:hover {
  color: rgba(var(--v-theme-on-surface), 0.9);
}

.status-toggle__btn.is-active {
  background: rgb(var(--v-theme-surface));
  color: rgb(var(--v-theme-primary));
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}
.vacation-filters,
.vacation-page :deep(.pagination) {
  flex-shrink: 0;
}

@media (max-width: 960px) {
  .vacation-filters {
    align-items: stretch;
    flex-direction: column;
  }

  .search-field {
    width: 100%;
    max-width: none;
  }

  .year-filter {
    align-self: flex-start;
  }

  .status-toggle {
    align-self: flex-start;
    margin-left: 0;
  }
}

@media (max-width: 600px) {
  .year-filter {
    width: 100%;
  }

  .year-select {
    flex: 1;
    width: auto;
  }

  .status-toggle {
    width: 100%;
  }

  .status-toggle__btn {
    flex: 1;
  }

  .create-vacation-button {
    width: 100%;
  }
}
</style>