<template>
  <AppFormSection
    title="Balance Summary"
    icon="mdi-chart-box-outline"
  >
    <div class="balance-summary">
      <div class="employee-info">
        <div class="employee-avatar">
          {{ employee.initials }}
        </div>

        <div class="employee-details">
          <span class="employee-name">
            {{ employee.name }}
          </span>

          <span class="employee-position">
            {{ employee.position }}
          </span>
        </div>
      </div>

      <div class="balance-list">
        <div class="balance-item">
          <div class="balance-item__header">
            <div class="balance-item__title">
              <span>Previous Year</span>

              <span class="balance-year">
                {{ balance.previousYear.year }}
              </span>
            </div>

            <div class="balance-remaining">
              <strong>
                {{ previousYearRemaining }}
              </strong>

              <span>
                days remaining
              </span>
            </div>
          </div>

          <div class="balance-progress">
            <div
              class="balance-progress__fill"
              :style="{ width: `${previousYearUsedPercentage}%` }"
            />
          </div>

          <div class="balance-item__footer">
            <span>
              {{ balance.previousYear.used }}
              of
              {{ balance.previousYear.total }}
              days used
            </span>

            <span class="balance-validity">
              <v-icon
                icon="mdi-clock-outline"
                size="14"
              />

              Valid until {{ balance.previousYear.validTo }}
            </span>
          </div>
        </div>

        <div class="balance-item">
          <div class="balance-item__header">
            <div class="balance-item__title">
              <span>Current Year</span>

              <span class="balance-year">
                {{ balance.currentYear.year }}
              </span>
            </div>

            <div class="balance-remaining">
              <strong>
                {{ currentYearRemaining }}
              </strong>

              <span>
                days remaining
              </span>
            </div>
          </div>

          <div class="balance-progress">
            <div
              class="balance-progress__fill"
              :style="{ width: `${currentYearUsedPercentage}%` }"
            />
          </div>

          <div class="balance-item__footer">
            <span>
              {{ balance.currentYear.used }}
              of
              {{ balance.currentYear.total }}
              days used
            </span>

            <span class="balance-validity">
              <v-icon
                icon="mdi-calendar-outline"
                size="14"
              />

              Valid until {{ balance.currentYear.validTo }}
            </span>
          </div>
        </div>
      </div>

      <div class="total-balance">
        <div class="total-balance__content">
          <span class="total-balance__label">
            Total available
          </span>

          <span class="total-balance__hint">
            Across available vacation balances
          </span>
        </div>

        <div class="total-balance__value">
          <strong>
            {{ totalRemainingDays }}
          </strong>

          <span>
            days
          </span>
        </div>
      </div>
    </div>
  </AppFormSection>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import AppFormSection from '@/components/AppFormSection.vue'
import type { VacationBalance } from '@/types/vacation'

defineOptions({
  name: 'VacationBalanceSummary',
})

const props = defineProps<{
  vacationBalance?: VacationBalance | null
}>()

const formatDate = (date: string) => {
  if (!date) {
    return '—'
  }

  return new Intl.DateTimeFormat('en-GB', {
    day: '2-digit',
    month: 'short',
    year: 'numeric',
  }).format(new Date(`${date}T00:00:00`))
}

const formatPosition = (position: string) => {
  return position
    .toLowerCase()
    .split('_')
    .map(word => word.charAt(0).toUpperCase() + word.slice(1))
    .join(' ')
}

const employee = computed(() => {
  const fullName = props.vacationBalance?.employeeName ?? ''

  const initials = fullName
    .split(' ')
    .filter(Boolean)
    .map(name => name.charAt(0))
    .join('')
    .slice(0, 2)
    .toUpperCase()

  return {
    initials: initials || '—',
    name: fullName || 'Select an employee',
    position: props.vacationBalance
      ? formatPosition(props.vacationBalance.position)
      : 'No balance selected',
  }
})

const balance = computed(() => {
  const currentYear = new Date().getFullYear()
  const previous = props.vacationBalance?.previousYear
  const current = props.vacationBalance?.currentYear

  return {
    previousYear: {
      year: previous?.year ?? currentYear - 1,
      used: previous?.usedDays ?? 0,
      total: previous?.maxDays ?? 0,
      validTo: previous ? formatDate(previous.validTo) : '—',
    },
    currentYear: {
      year: current?.year ?? currentYear,
      used: current?.usedDays ?? 0,
      total: current?.maxDays ?? 0,
      validTo: current ? formatDate(current.validTo) : '—',
    },
  }
})

const previousYearRemaining = computed(() => {
  return props.vacationBalance?.previousYear?.remainingDays ?? 0
})

const currentYearRemaining = computed(() => {
  return props.vacationBalance?.currentYear.remainingDays ?? 0
})

const previousYearUsedPercentage = computed(() => {
  if (!balance.value.previousYear.total) {
    return 0
  }

  return Math.min(
    (balance.value.previousYear.used / balance.value.previousYear.total) * 100,
    100,
  )
})

const currentYearUsedPercentage = computed(() => {
  if (!balance.value.currentYear.total) {
    return 0
  }

  return Math.min(
    (balance.value.currentYear.used / balance.value.currentYear.total) * 100,
    100,
  )
})

const totalRemainingDays = computed(() => {
  return props.vacationBalance?.totalAvailableDays ?? 0
})
</script>

<style scoped>
.balance-summary {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.employee-info {
  display: flex;
  align-items: center;
  gap: 0.75rem;
  padding-bottom: 1rem;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.1);
}

.employee-avatar {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
  padding: 0.8rem;
  border-radius: 0.75rem;
  background: rgba(var(--v-theme-primary), 0.1);
  color: rgb(var(--v-theme-primary));
  font-size: 0.875rem;
  font-weight: 700;
}

.employee-details {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  min-width: 0;
}

.employee-name {
  overflow: hidden;
  color: rgb(var(--v-theme-on-surface));
  font-size: 0.9rem;
  font-weight: 700;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.employee-position {
  overflow: hidden;
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 0.8rem;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.balance-list {
  display: flex;
  flex-direction: column;
  gap: 1.5rem;
}

.balance-item {
  display: flex;
  flex-direction: column;
  gap: 0.75rem;
}

.balance-item__header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 1rem;
}

.balance-item__title {
  display: flex;
  flex-direction: column;
  gap: 0.15rem;
  color: rgb(var(--v-theme-on-surface));
  font-size: 0.875rem;
  font-weight: 600;
}

.balance-year {
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 0.75rem;
  font-weight: 500;
}

.balance-remaining {
  display: flex;
  align-items: baseline;
  gap: 0.3rem;
  white-space: nowrap;
}

.balance-remaining strong {
  color: rgb(var(--v-theme-primary));
  font-size: 1.25rem;
  font-weight: 700;
  line-height: 1;
}

.balance-remaining span {
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 0.75rem;
}

.balance-progress {
  width: 100%;
  overflow: hidden;
  border-radius: 999rem;
  background: rgba(var(--v-theme-on-surface), 0.08);
}

.balance-progress__fill {
  width: 0;
  min-height: 0.45rem;
  border-radius: inherit;
  background: rgb(var(--v-theme-primary));
  transition: width 0.2s ease;
}

.balance-item__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 0.75rem;
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 0.75rem;
}

.balance-validity {
  display: flex;
  align-items: center;
  gap: 0.3rem;
}

.total-balance {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 1rem;
  padding: 1rem;
  border-radius: 0.75rem;
  background: rgba(var(--v-theme-primary), 0.08);
}

.total-balance__content {
  display: flex;
  flex-direction: column;
  gap: 0.2rem;
}

.total-balance__label {
  color: rgb(var(--v-theme-on-surface));
  font-size: 0.875rem;
  font-weight: 600;
}

.total-balance__hint {
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 0.75rem;
}

.total-balance__value {
  display: flex;
  align-items: baseline;
  gap: 0.3rem;
  color: rgb(var(--v-theme-primary));
  white-space: nowrap;
}

.total-balance__value strong {
  font-size: 1.5rem;
  font-weight: 700;
  line-height: 1;
}

.total-balance__value span {
  font-size: 0.8rem;
  font-weight: 500;
}

@media (max-width: 600px) {
  .balance-item__header,
  .balance-item__footer,
  .total-balance {
    align-items: flex-start;
    flex-direction: column;
  }
}
</style>