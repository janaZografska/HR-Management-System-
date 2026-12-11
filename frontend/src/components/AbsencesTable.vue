<template>
  <v-card
    class="absences-table-card"
    elevation="0"
  >
    <AppTable
      fixed-header
      fill
      class="absences-table"
    >
      <thead>
        <tr>
          <th class="employee-column">
            Employee
          </th>

          <th class="type-column">
            Absence Type
          </th>

          <th class="date-column">
            Start Date
          </th>

          <th class="date-column">
            End Date
          </th>

          <th class="days-column">
            Days
          </th>

          <th class="status-column">
            Status
          </th>

          <th class="actions-header">
            Actions
          </th>
        </tr>
      </thead>

      <tbody>
        <tr v-if="loading">
          <td colspan="7">
            <div class="table-state">
              <v-progress-circular
                indeterminate
                color="primary"
                size="32"
              />

              <span>
                Loading absence records...
              </span>
            </div>
          </td>
        </tr>

        <tr v-else-if="absences.length === 0">
          <td colspan="7">
            <div class="table-state empty-state">
              <div class="empty-state__icon">
                <v-icon
                  icon="mdi-calendar-search-outline"
                  size="34"
                />
              </div>

              <div>
                <p class="empty-title">
                  No absence records found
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
            v-for="absence in absences"
            :key="absence.id"
            class="absence-row"
          >
            <td>
              <div class="employee-cell">
                <div class="employee-avatar">
                  {{ getInitials(absence.employeeName) }}
                </div>

                <div class="employee-info">
                  <span class="employee-name">
                    {{ absence.employeeName }}
                  </span>

                  <span class="employee-number">
                    Personnel No. {{ absence.employeeNumber }}
                  </span>
                </div>
              </div>
            </td>

            <td>
              <div class="absence-type">
                <div class="absence-type__icon">
                  <v-icon
                    :icon="
                      getAbsenceTypeIcon(
                        absence.type,
                      )
                    "
                    size="15"
                  />
                </div>

                <span>
                  {{
                    getAbsenceTypeLabel(
                      absence.type,
                    )
                  }}
                </span>
              </div>
            </td>

            <td>
              <span class="date-value">
                {{ formatDate(absence.startDate) }}
              </span>
            </td>

            <td>
              <span
                :class="[
                  'date-value',
                  {
                    'empty-value':
                      !absence.endDate,
                  },
                ]"
              >
                {{ absence.endDate ? formatDate(absence.endDate) : '—' }}
              </span>
            </td>

            <td>
              <span
                :class="[
                  'days-value',
                  {
                    'empty-value':
                      absence.days === null,
                  },
                ]"
              >
                {{ absence.days ?? '—' }}
              </span>
            </td>

            <td>
              <span
                :class="[
                  'absence-status',
                  absence.status === 'CLOSED'
                    ? 'closed'
                    : 'ongoing',
                ]"
              >
                <span class="status-dot" />

                {{
                  absence.status === 'CLOSED'
                    ? 'Closed'
                    : 'Ongoing'
                }}
              </span>
            </td>

            <td>
              <div class="action-buttons">
                <v-tooltip text="Edit absence">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-pencil-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="Edit absence"
                      @click="emit('edit', absence)"
                    />
                  </template>
                </v-tooltip>

                <v-tooltip
                  v-if="absence.status === 'ONGOING'"
                  text="Close absence"
                >
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-check-circle-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="Close absence"
                      @click="emit('close', absence)"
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
import type {
  AbsenceRecord,
} from '@/types/absence';

import {
  getAbsenceTypeIcon,
  getAbsenceTypeLabel,
} from '@/utils/absenceUtils';

import AppTable from '@/components/AppTable.vue';
interface Props {
  absences?: AbsenceRecord[];
  loading?: boolean;
}

withDefaults(
  defineProps<Props>(),
  {
    absences: () => [],
    loading: false,
  },
);

const emit = defineEmits<{
  edit: [absence: AbsenceRecord];
  close: [absence: AbsenceRecord];
}>();

const getInitials = (
  name: string,
): string => {
  return name
    .split(' ')
    .filter(Boolean)
    .map(part => part.charAt(0))
    .join('')
    .slice(0, 2)
    .toUpperCase();
};

const formatDate = (date: string): string => {
  const [year, month, day] = date.split('-')
  return `${day}.${month}.${year}`
}
</script>

<style
  src="@/styles/absences-table.css"
  scoped
></style>