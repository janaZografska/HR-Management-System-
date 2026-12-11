<template>
  <v-form
    ref="formRef"
    class="absence-form"
    @submit.prevent="handleSave"
  >
    <v-card
      class="absence-form-card"
      elevation="0"
    >
      <div class="card-header">
        <div class="header-icon">
          <v-icon
            icon="mdi-calendar-account-outline"
            size="22"
          />
        </div>

        <div>
          <h3>Absence Details</h3>

          <p>
            Enter the employee and absence period information.
          </p>
        </div>
      </div>

      <div class="form-content">
        <div class="form-field">
          <label class="field-label">
            Employee
            <span class="required">*</span>
          </label>

          <v-select
            :model-value="modelValue.employeeId"
            :items="props.employeeOptions"
            item-title="label"
            item-value="value"
            prepend-inner-icon="mdi-account-search-outline"
            placeholder="Select employee"
            variant="outlined"
            density="comfortable"
            hide-details="auto"
            :rules="[requiredRule]"
            :disabled="editing"
            class="field-control"
            @update:model-value="
              update('employeeId', $event)
            "
          />
        </div>

        <div class="form-field">
          <label class="field-label">
            Absence Type
            <span class="required">*</span>
          </label>

          <div
            class="type-options"
            :class="{
              'type-options--error': typeError,
            }"
          >
            <button
              v-for="type in availableAbsenceTypes"
              :key="type.code"
              type="button"
              class="type-option"
              :disabled="editing"
              :class="{
                'type-option--active':
                  modelValue.type === type.code,
              }"
              :aria-pressed="
                modelValue.type === type.code
              "
              @click="
                update(
                  'type',
                  type.code,
                )
              "
            >
              <div class="type-option__icon">
                <v-icon
                  :icon="
                    getAbsenceTypeIcon(
                      type.code,
                    )
                  "
                  size="18"
                />
              </div>

              <span class="type-option__label">
                {{ type.description }}
              </span>

              <v-icon
                v-if="
                  modelValue.type === type.code
                "
                icon="mdi-check-circle"
                size="16"
                class="type-option__check"
              />
            </button>
          </div>

          <div
            v-if="typeError"
            class="type-error"
          >
            This field is required.
          </div>
        </div>

        <div class="period-section">
          <div class="section-title">
            <v-icon
              icon="mdi-calendar-range-outline"
              size="18"
            />

            <span>
              Absence Period
            </span>
          </div>

          <div class="date-row">
            <div class="form-field">
              <label class="field-label">
                Start Date
                <span class="required">*</span>
              </label>

              <v-date-input
                :model-value="startDateModel"
                prepend-icon=""
                prepend-inner-icon="mdi-calendar-start-outline"
                placeholder="Select start date"
                variant="outlined"
                density="comfortable"
                hide-details="auto"
                :rules="[requiredRule]"
                class="field-control"
                @update:model-value="
                  updateStartDate
                "
              />
            </div>

            <div class="form-field">
              <label class="field-label">
                End Date
              </label>

              <v-date-input
                :model-value="endDateModel"
                prepend-icon=""
                prepend-inner-icon="mdi-calendar-end-outline"
                placeholder="Select end date"
                variant="outlined"
                density="comfortable"
                hide-details
                class="field-control"
                :disabled="modelValue.ongoing"
                @update:model-value="
                  updateEndDate
                "
              />
            </div>
          </div>

          <button
            type="button"
            class="ongoing-card"
            :class="{
              'ongoing-card--active':
                modelValue.ongoing,
            }"
            :aria-pressed="modelValue.ongoing"
            @click="toggleOngoing"
          >
            <div class="ongoing-icon">
              <v-icon
                :icon="
                  modelValue.ongoing
                    ? 'mdi-check-circle-outline'
                    : 'mdi-progress-clock'
                "
                size="21"
              />
            </div>

            <div class="ongoing-content">
              <strong>
                Ongoing absence
              </strong>

              <span>
                No end date yet. The record stays open until the employee returns.
              </span>
            </div>

            <div
              class="ongoing-toggle"
              :class="{
                'ongoing-toggle--active':
                  modelValue.ongoing,
              }"
            >
              <div
                class="ongoing-toggle__thumb"
              />
            </div>
          </button>
        </div>

        <div class="reference-section">
          <div class="form-field">
            <label class="field-label">
              Decision / Reference No.
            </label>

            <v-text-field
              model-value="Generated automatically after save"
              prepend-inner-icon="mdi-file-document-outline"
              variant="outlined"
              density="comfortable"
              hide-details
              readonly
              disabled
              class="field-control reference-field"
            />

            <span class="field-helper">
              The reference number will be generated automatically.
            </span>
          </div>
        </div>
      </div>

      <div class="form-footer">
        <v-btn
          type="button"
          variant="text"
          prepend-icon="mdi-arrow-left"
          class="cancel-button"
          @click="emit('cancel')"
        >
          Cancel
        </v-btn>

        <v-btn
          type="submit"
          color="primary"
          prepend-icon="mdi-content-save-outline"
          class="save-button"
          :loading="saving"
          :disabled="saving"
        >
          {{ editing ? 'Update Absence' : 'Save Absence' }}
        </v-btn>
      </div>
    </v-card>
  </v-form>
</template>

<script setup lang="ts">
import {
  computed,
  ref,
} from 'vue';

import type {
  AbsenceFormModel,
  EmployeeOption,
} from '@/types/absence';

import {
  getAbsenceTypeIcon,
  getAbsenceTypeOptions,
} from '@/utils/absenceUtils';

import {
  requiredRule,
} from '@/utils/formValidation';

import {
  formatDateToIso,
  parseIsoDate,
} from '@/utils/dateUtils';

interface FormRef {
  validate: () => Promise<{
    valid: boolean;
  }>;
}

const props = defineProps<{
  modelValue: AbsenceFormModel;
  employeeOptions: EmployeeOption[];
  saving?: boolean;
  editing?: boolean;
}>();

const emit = defineEmits<{
  'update:modelValue': [
    value: AbsenceFormModel,
  ];
  cancel: [];
  save: [];
}>();

const availableAbsenceTypes =
  getAbsenceTypeOptions().filter(
    type =>
      type.code !== 'VACATION',
  );

const formRef =
  ref<FormRef | null>(null);

const saveAttempted = ref(false);

const typeError = computed(
  () =>
    saveAttempted.value &&
    !props.modelValue.type,
);

const startDateModel = computed(
  () =>
    parseIsoDate(
      props.modelValue.startDate,
    ),
);

const endDateModel = computed(
  () =>
    parseIsoDate(
      props.modelValue.endDate,
    ),
);

const update = <
  K extends keyof AbsenceFormModel,
>(
  key: K,
  value: AbsenceFormModel[K],
) => {
  emit('update:modelValue', {
    ...props.modelValue,
    [key]: value,
  });
};

const updateStartDate = (
  value: Date | null,
) => {
  update(
    'startDate',
    formatDateToIso(value) ?? '',
  );
};

const updateEndDate = (
  value: Date | null,
) => {
  update(
    'endDate',
    formatDateToIso(value) ?? '',
  );
};

const toggleOngoing = () => {
  const ongoing =
    !props.modelValue.ongoing;

  emit('update:modelValue', {
    ...props.modelValue,
    ongoing,
    endDate: ongoing
      ? ''
      : props.modelValue.endDate,
  });
};

const handleSave = async () => {
  saveAttempted.value = true;

  const result =
    await formRef.value?.validate();

  if (
    !result?.valid ||
    !props.modelValue.type
  ) {
    return;
  }

  emit('save');
};
</script>

<style
  src="@/styles/absence-form.css"
  scoped
></style>