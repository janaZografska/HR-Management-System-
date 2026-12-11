<template>
  <v-card
    class="vacation-plans-table-card"
    elevation="0"
  >
    <AppTable
      fixed-header
      fill
      class="vacation-plans-table"
    >
      <thead>
        <tr>
          <th>Employee Name</th>
          <th>Year</th>
          <th>Max Days</th>
          <th>Used Days</th>
          <th>Remaining Days</th>
          <th class="actions-header">
            Actions
          </th>
        </tr>
      </thead>

      <tbody>
        <tr v-if="loading">
          <td colspan="6">
            <div class="table-state">
              <v-progress-circular
                indeterminate
                color="primary"
                size="32"
              />
              <span>Loading vacation plans...</span>
            </div>
          </td>
        </tr>

        <tr v-else-if="plans.length === 0">
          <td colspan="6">
            <div class="table-state empty-state">
              <v-icon
                icon="mdi-calendar-blank-outline"
                size="40"
              />

              <div>
                <p class="empty-title">
                  No vacation plans found
                </p>
                <p class="empty-description">
                  Try changing your search or filters.
                </p>
              </div>
            </div>
          </td>
        </tr>
        <template v-else>
          <tr
            v-for="plan in plans"
            :key="plan.absenceId"
            class="vacation-plan-row"
          >
            <td>
              <div class="employee-cell">
                <span class="employee-name">
                  {{ plan.employeeName }}
                </span>

                <span class="employee-number">
                  #{{ plan.employeeNumber }}
                </span>
              </div>
            </td>

            <td>
              <span class="year">
                {{ plan.year }}
              </span>
            </td>

            <td>
              <span class="days-value">
                {{ plan.maxDays }}
              </span>
            </td>

            <td>
              <span class="days-value">
                {{ plan.usedDays }}
              </span>
            </td>

            <td>
              <span
                :class="[
                  'remaining-days',
                  getRemainingDaysClass(plan),
                ]"
              >
                {{ getRemainingDays(plan) }} Days
              </span>
            </td>

            <td>
              <div class="action-buttons">
                <v-tooltip v-if="auth.isAdmin" text="Edit annual entitlement">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-pencil-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="Edit max days"
                      @click="emit('edit-max-days', plan)"
                    />
                  </template>
                </v-tooltip>

                <v-tooltip text="View vacation requests">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-format-list-bulleted"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="View vacation requests"
                      @click="emit('requests', plan)"
                    />
                  </template>
                </v-tooltip>

                <v-tooltip text="Add vacation request">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-calendar-plus-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="Add vacation request"
                      @click="emit('usage', plan)"
                    />
                  </template>
                </v-tooltip>
              </div>
            </td>
          </tr>
        </template>
      </tbody>
    </AppTable>
  </v-card>
</template>

<script setup lang="ts">
import type { VacationPlan } from '@/types/vacation'
import AppTable from '@/components/AppTable.vue'
import {useAuthStore} from '@/stores/auth'
const auth=useAuthStore()

interface Props {
  plans: VacationPlan[]
  loading?: boolean
}

withDefaults(defineProps<Props>(), {
  loading: false,
})

const emit = defineEmits<{
  'edit-max-days': [plan: VacationPlan]
  requests: [plan: VacationPlan]
  usage: [plan: VacationPlan]
}>()

const getRemainingDays = (plan: VacationPlan) => {
  return plan.remainingDays
}

const getRemainingDaysClass = (plan: VacationPlan) => {
  const remainingDays = getRemainingDays(plan)

  if (remainingDays <= 5) {
    return 'low'
  }

  if (remainingDays <= 11) {
    return 'medium'
  }

  return 'good'
}
</script>

<style scoped>
.vacation-plans-table-card {
  flex: 1 1 auto;
  min-height: 0;
  overflow: hidden;
  background: rgb(var(--v-theme-surface));
  border: 1px solid rgba(var(--v-theme-on-surface), 0.06);
  border-radius: 18px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.vacation-plans-table :deep(thead th),
.vacation-plans-table :deep(tbody td) {
  text-align: left !important;
}

.vacation-plans-table :deep(thead th:nth-child(2)),
.vacation-plans-table :deep(tbody td:nth-child(2)),
.vacation-plans-table :deep(thead th:nth-child(3)),
.vacation-plans-table :deep(tbody td:nth-child(3)),
.vacation-plans-table :deep(thead th:nth-child(4)),
.vacation-plans-table :deep(tbody td:nth-child(4)),
.vacation-plans-table :deep(thead th:nth-child(5)),
.vacation-plans-table :deep(tbody td:nth-child(5)),
.vacation-plans-table :deep(thead th:nth-child(6)),
.vacation-plans-table :deep(tbody td:nth-child(6)) {
  text-align: center !important;
}

.vacation-plan-row {
  transition: background 0.2s ease;
}

.employee-cell {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.employee-name {
  color: rgba(var(--v-theme-on-surface), 0.9);
  font-size: 14px;
  font-weight: 600;
}

.employee-number {
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 11px;
}

.year {
  font-weight: 500;
}

.days-value {
  font-weight: 600;
}

.remaining-days {
  display: inline-block;
  min-width: 80px;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.remaining-days.good {
  color: rgb(var(--v-theme-success));
  background: rgba(var(--v-theme-success), 0.1);
}

.remaining-days.medium {
  color: rgb(var(--v-theme-warning));
  background: rgba(var(--v-theme-warning), 0.1);
}

.remaining-days.low {
  color: rgb(var(--v-theme-error));
  background: rgba(var(--v-theme-error), 0.1);
}

.actions-header {
  width: 140px;
}

.action-buttons {
  display: flex;
  justify-content: center;
  gap: 4px;
}

.action-buttons :deep(.v-btn) {
  width: 28px;
  height: 28px;
  min-width: 28px;
  border-radius: 8px;
}

.table-state {
  min-height: 300px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 14px;
  color: rgba(var(--v-theme-on-surface), 0.55);
}

.empty-state {
  flex-direction: column;
  text-align: center;
}

.empty-title {
  margin: 12px 0 6px;
  font-size: 16px;
  font-weight: 700;
}

.empty-description {
  margin: 0;
  font-size: 13px;
  color: rgba(var(--v-theme-on-surface), 0.55);
}
</style>