<template>
  <AppFormSection
    class="additional-notes-section"
    title="Additional Notes"
    icon="mdi-note-text-outline"
  >
    <v-textarea
      v-model="form.internalNote"
      class="notes-textarea"
      label="Additional Notes"
      placeholder="Enter any relevant notes about the employee"
      variant="outlined"
      density="comfortable"
      maxlength="1000"
      counter="1000"
      :rules="[internalNoteRule]"
    />
  </AppFormSection>
</template>

<script setup lang="ts">
import AppFormSection from '@/components/AppFormSection.vue'

import {
  internalNoteRule,
} from '@/utils/employeeValidation'

import type {
  EmployeeFormData,
} from '@/types/employee'

const form =
  defineModel<EmployeeFormData>({
    required: true,
  })
</script>

<style scoped>
.additional-notes-section {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.additional-notes-section :deep(.form-section) {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.additional-notes-section :deep(.form-section__content) {
  flex: 1;
  display: flex;
  height: 100%;
}

.notes-textarea {
  flex: 1;
}

.notes-textarea :deep(.v-input),
.notes-textarea :deep(.v-field) {
  height: 100%;
}

.notes-textarea :deep(textarea) {
  height: 100% !important;
  resize: none;
}

@media (max-width: 960px) {
  .additional-notes-section {
    flex: initial;
  }
}
</style>