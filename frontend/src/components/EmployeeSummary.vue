<template>
  <v-card
    variant="outlined"
    class="employee-summary"
  >
    <div class="employee-summary__left">
      <div class="employee-avatar-wrapper">
        <div class="employee-avatar">
          {{ initials }}
        </div>

        <span
          :class="[
            'employee-status',
            employee.status === EmployeeStatusEnum.ACTIVE
              ? 'active'
              : 'inactive',
          ]"
        >
          {{ employee.status }}
        </span>
      </div>

      <div class="employee-info">
        <div class="employee-name-row">
          <h1>
            {{ employee.firstName }}
            {{ employee.lastName }}
          </h1>

          <span class="personnel-number">
            #{{ employee.employeeNumber }}
          </span>
        </div>

        <div class="employee-position">
          {{ positionLabel }}
        </div>

        <div class="employee-contact">
          <span>
            <v-icon
              icon="mdi-map-marker-outline"
              size="15"
            />

            {{ municipalityLabel }}
          </span>

          <span v-if="corporateEmail">
            <v-icon
              icon="mdi-email-outline"
              size="15"
            />

            {{ corporateEmail }}
          </span>
        </div>
      </div>
    </div>

    <div class="employee-summary__actions">
      <v-btn
        color="primary"
        prepend-icon="mdi-pencil-outline"
        :to="`/employees/${employee.id}/edit`"
      >
        Edit Profile
      </v-btn>

      <v-btn
        variant="elevated"
        elevation="2"
        prepend-icon="mdi-calendar-plus-outline"
        @click="$emit('add-absence')"
      >
        Add Absence
      </v-btn>
    </div>
  </v-card>
</template>

<script setup lang="ts">
import { computed } from 'vue'

import {
  EmployeeStatusEnum,
} from '@/types/employee'

import type {
  EmployeeDetails,
} from '@/types/employee'

const props = defineProps<{
  employee: EmployeeDetails
  positionLabel: string
  municipalityLabel: string
  corporateEmail?: string
}>()

defineEmits<{
  'add-absence': []
}>()

const initials = computed(() => {
  const first =
    props.employee.firstName?.charAt(0) ?? ''

  const last =
    props.employee.lastName?.charAt(0) ?? ''

  return `${first}${last}`.toUpperCase()
})
</script>

<style scoped>
.employee-summary {
  width: 100%;
  min-height: 112px;

  display: flex;
  align-items: center;
  justify-content: space-between;

  padding: 20px;

  border-radius: 12px;
  border-color:
    rgba(
      var(--v-theme-on-surface),
      0.12
    );

  background:
    rgb(var(--v-theme-surface));

  gap: 24px;
}

.employee-summary__left {
  display: flex;
  align-items: center;
  gap: 18px;
  min-width: 0;
}

.employee-avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.employee-avatar {
  width: 64px;
  height: 64px;

  display: flex;
  align-items: center;
  justify-content: center;

  background:
    rgba(
      var(--v-theme-on-surface),
      0.06
    );

  border:
    1px solid
    rgba(
      var(--v-theme-on-surface),
      0.12
    );

  border-radius: 10px;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.85
    );

  font-size: 20px;
  font-weight: 600;
}

.employee-status {
  position: absolute;
  right: -8px;
  bottom: -6px;

  padding: 3px 8px;

  border:
    2px solid
    rgb(var(--v-theme-surface));

  border-radius: 12px;

  font-size: 9px;
  font-weight: 700;
  line-height: 12px;
}

.employee-status.active {
  color: white;
  background: rgb(var(--v-theme-success));


}

.employee-status.inactive {
  color:
    rgba(
      var(--v-theme-on-surface),
      0.55
    );

  background:
    rgb(var(--v-theme-surface));
}

.employee-info {
  min-width: 0;
}

.employee-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
}

.employee-name-row h1 {
  margin: 0;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.92
    );

  font-size: 20px;
  font-weight: 600;
  line-height: 1.3;
}

.personnel-number {
  padding: 3px 8px;

  background:
    rgba(
      var(--v-theme-on-surface),
      0.06
    );

  border-radius: 6px;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.6
    );

  font-size: 11px;
  font-weight: 500;
}

.employee-position {
  margin-top: 4px;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.65
    );

  font-size: 13px;
}

.employee-contact {
  display: flex;
  align-items: center;
  gap: 16px;

  margin-top: 8px;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.6
    );

  font-size: 12px;
}

.employee-contact span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.employee-summary__actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-shrink: 0;
}

.employee-summary__actions :deep(.v-btn) {
  text-transform: none;
  letter-spacing: normal;
}

@media (max-width: 850px) {
  .employee-summary {
    flex-direction: column;
    align-items: flex-start;
  }

  .employee-summary__actions {
    width: 100%;
  }
}
</style>