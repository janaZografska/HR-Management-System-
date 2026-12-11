<template>
  <v-card
    class="employees-table-card"
    elevation="0"
  >
    <AppTable
      fixed-header
      fill
      class="employees-table"
    >
      <thead>
        <tr>
          <th class="personnel-column">
            Personnel No.
          </th>
          <th>Full Name</th>
          <th>Email</th>
          <th>Municipality</th>
          <th>Status</th>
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
              <span>Loading employees...</span>
            </div>
          </td>
        </tr>

        <tr v-else-if="employees.length === 0">
          <td colspan="6">
            <div class="table-state empty-state">
              <v-icon
                icon="mdi-account-search-outline"
                size="40"
              />
              <div>
                <p class="empty-title">
                  No employees found
                </p>
                <p class="empty-description">
                  Try changing your search or status filter.
                </p>
              </div>
            </div>
          </td>
        </tr>
        <template v-else>
          <tr
            v-for="employee in employees"
            :key="employee.id"
            class="employee-row"
          >
            <td>
              <span class="employee-number">{{ employee.employeeNumber }}</span>
            </td>

            <td>
              <div class="name-cell">
                <EmployeeFullName
                  :first-name="employee.firstName"
                  :last-name="employee.lastName"
                  :avatar="null"
                />
              </div>
            </td>

            <td>
              <span class="employee-email">{{ employee.email }}</span>
            </td>

            <td>
              {{ getOptionLabel(
                municipalities,
                employee.municipality,
              ) }}
            </td>

            <td>
              <span
                :class="[
                  'employee-status',
                  employee.status === EmployeeStatusEnum.ACTIVE ? 'active' : 'inactive',
                ]"
              >
                {{ getStatusLabel(employee.status) }}
              </span>
            </td>

            <td>
              <div class="action-buttons">
                <v-tooltip text="View employee">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-eye-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="View employee"
                      @click="emit('view', employee)"
                    />
                  </template>
                </v-tooltip>

                <v-tooltip text="Edit employee">
                  <template #activator="{ props }">
                    <v-btn
                      v-bind="props"
                      icon="mdi-pencil-outline"
                      variant="text"
                      color="grey-darken-1"
                      size="28"
                      aria-label="Edit employee"
                      @click="$emit('edit', employee)"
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
import EmployeeFullName from './EmployeeFullName.vue';
import type { EmployeeListDto } from '@/types/employee';
import { EmployeeStatusEnum } from '@/types/employee';
import { municipalities } from '@/constants'
import { getOptionLabel } from '@/utils/mapOptions'
import AppTable from '@/components/AppTable.vue'


interface Props {
  employees?: EmployeeListDto[];
  loading?: boolean;
}

withDefaults(defineProps<Props>(), {
  employees: () => [],
  loading: false,
});

const emit = defineEmits<{
  view: [employee: EmployeeListDto];
  edit: [employee: EmployeeListDto];
}>();

const getStatusLabel = (status: EmployeeStatusEnum) => {
  return status === EmployeeStatusEnum.ACTIVE ? 'Active' : 'Inactive';
};
</script>

<style scoped>

.employees-table-card {
  flex: 1 1 auto;
  min-height: 0;
  overflow: hidden;
  background: rgb(var(--v-theme-surface));
  border: 1px solid rgba(var(--v-theme-on-surface), 0.06);
  border-radius: 18px;
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.04);
}

.employees-table :deep(thead th),
.employees-table :deep(tbody td) {
  text-align: left !important;
}

.employees-table :deep(thead th:nth-child(5)),
.employees-table :deep(tbody td:nth-child(5)),
.employees-table :deep(thead th:nth-child(6)),
.employees-table :deep(tbody td:nth-child(6)) {
  text-align: center !important;
}

.personnel-column {
  width: 150px;
}

.actions-header {
  width: 120px;
  white-space: nowrap;
}

.name-cell {
  display: flex;
  align-items: center;
}

.employee-number {
  color: rgba(var(--v-theme-on-surface), 0.85);
  font-size: 13px;
  font-weight: 500;
}

.employee-email {
  color: rgba(var(--v-theme-on-surface), 0.6);
  font-size: 13px;
}

.employee-status {
  display: inline-block;
  padding: 4px 12px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 600;
}

.employee-status.active {
  color: rgb(var(--v-theme-success));
  background: rgba(var(--v-theme-success), 0.1);
}

.employee-status.inactive {
  color: rgba(var(--v-theme-on-surface), 0.5);
  background: rgba(var(--v-theme-on-surface), 0.06);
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