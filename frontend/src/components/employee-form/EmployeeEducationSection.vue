<template>
  <AppFormSection
    title="Education"
    icon="mdi-school-outline"
  >
    <p class="portal-muted mb-3">Record each completed level. Each adds one vacation day, up to three. Existing manual annual overrides are preserved.</p>
    <v-row>
      <v-col
        cols="12"
        md="4"
      >
        <v-checkbox
          v-model="form.hasBachelorDegree"
          label="Bachelor's Degree"
          color="primary"
          hide-details
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <v-checkbox
          v-model="form.hasMasterDegree"
          label="Master's Degree"
          color="primary"
          hide-details
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <v-checkbox
          v-model="form.hasPhdDegree"
          label="PhD Degree"
          color="primary"
          hide-details
        />
      </v-col>
    </v-row>
  </AppFormSection>
</template>

<script setup lang="ts">
import AppFormSection from '@/components/AppFormSection.vue'

import type {
  EmployeeFormData,
} from '@/types/employee'

const form =
  defineModel<EmployeeFormData>({
    required: true,
  })
</script>

<style scoped>
.v-row {
  row-gap: 4px;
}

.v-checkbox {
  margin: 0;
}

:deep(.v-label) {
  font-size: 14px;
  font-weight: 500;
  color: rgba(var(--v-theme-on-surface), 0.85);
}

:deep(.v-selection-control) {
  min-height: 44px;
}

:deep(.v-selection-control__wrapper) {
  margin-right: 4px;
}

:deep(.v-checkbox .v-icon) {
  transition: transform 0.15s ease;
}

:deep(.v-checkbox:hover .v-icon) {
  transform: scale(1.05);
}
</style>