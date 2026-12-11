<template>
  <PageShell
    eyebrow="Home / Absences"
    :title="editId ? 'Edit Absence' : 'Record Absence'"
    :description="editId
      ? 'Update the absence period and note.'
      : 'Add a new employee absence record.'"
  >
    <div class="record-absence-page">
      <div class="form-layout">
        <div class="form-main">
          <AbsenceForm
            :model-value="form"
            :employee-options="employeeOptions"
            :saving="saving"
            :editing="editId !== null"
            @update:model-value="updateForm"
            @cancel="cancel"
            @save="saveAbsence"
          />
        </div>

        <div class="form-sidebar">
          <AbsenceSummary
            :form="form"
            :employee-name="selectedEmployeeName"
            :type-label="selectedTypeLabel"
            :days-elapsed="daysElapsed"
            reference-number="Generated after save"
          />

          <v-card
            class="note-card"
            :class="{
              'note-card--disabled':
                !noteConfig.enabled,
            }"
            elevation="0"
          >
            <div class="note-header">
              <div class="note-icon">
                <v-icon
                  icon="mdi-note-text-outline"
                  size="20"
                />
              </div>

              <div class="note-heading">
                <h3>
                  Note / Reason

                  <span
                    v-if="noteConfig.required"
                    class="required"
                  >
                    *
                  </span>
                </h3>

                <p>
                  {{ noteConfig.description }}
                </p>
              </div>
            </div>

            <v-textarea
              :model-value="
                form.reintegrationPlan
              "
              :placeholder="
                noteConfig.placeholder
              "
              variant="outlined"
              rows="5"
              auto-grow
              hide-details="auto"
              class="note-field"
              :disabled="
                !noteConfig.enabled
              "
              :error="noteError"
              :error-messages="
                noteError
                  ? [
                    'This field is required for Medical leave.',
                  ]
                  : []
              "
              @update:model-value="updateNote"
            />

            <div class="note-helper">
              <v-icon
                icon="mdi-information-outline"
                size="15"
              />

              <span>
                {{ noteConfig.helperText }}
              </span>
            </div>
          </v-card>
        </div>
      </div>
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import {
  computed,
  reactive,
  ref,
  onMounted,
} from 'vue';

import {
  useRoute,
  useRouter,
} from 'vue-router';

import PageShell from '@/components/PageShell.vue';
import AbsenceForm from '@/components/AbsenceForm.vue';
import AbsenceSummary from '@/components/AbsenceSummary.vue';
import { getEmployees } from '@/services/employeeService';

import { 
  createAbsenceRecord,
  getAbsenceRecordById,
  updateAbsenceRecord,
 } from '@/services/absenceService';
import { useSnackbarStore } from '@/stores/snackbar';

import type {
  AbsenceFormModel,
  EmployeeOption,
} from '@/types/absence';

import {
  getAbsenceTypeLabel,
} from '@/utils/absenceUtils';

import {
  calculateCalendarDays,
} from '@/utils/dateUtils';

const router = useRouter();

const route = useRoute();

const editId = computed(() =>
  typeof route.params.id === 'string'
    ? route.params.id
    : null,
);

//const isEditing = computed(() => editId.value !== null);

const snackbar = useSnackbarStore();
const saving = ref(false);

const form = reactive<AbsenceFormModel>({
  employeeId: null,
  type: null,
  startDate: '',
  endDate: '',
  ongoing: false,
  reintegrationPlan: '',
});

onMounted(async () => {
  if (!editId.value) return;

  try {
    const record = await getAbsenceRecordById(editId.value);

    form.employeeId = record.employeeId;
    form.type = record.type as AbsenceFormModel['type'];
    form.startDate = record.fromDate;
    form.endDate = record.toDate ?? '';
    form.ongoing = record.toDate === null;
    form.reintegrationPlan = record.note ?? '';
  } catch (error) {
    console.error('Failed to load absence record:', error);
    snackbar.showError('Failed to load absence record.');
    await router.push('/absences');
  }
});

const employeeOptions = ref<EmployeeOption[]>([]);

onMounted(async () => {
  try {
    const firstPage = await getEmployees({ page: 0, size: 100 });

    const otherPages = await Promise.all(
      Array.from(
        { length: firstPage.totalPages - 1 },
        (_, index) => getEmployees({ page: index + 1, size: 100 }),
      ),
    );

    employeeOptions.value = [firstPage, ...otherPages].flatMap(page =>
      page.content.map(employee => ({
        value: employee.id,
        label: `${employee.firstName} ${employee.lastName}`,
      })),
    );
  } catch (error) {
    console.error('Failed to load employees:', error);
  }
});

const noteError = ref(false);

const selectedEmployeeName = computed(
  () =>
    employeeOptions.value.find(
      employee =>
        employee.value ===
        form.employeeId,
    )?.label ?? 'Not selected',
);

const selectedTypeLabel = computed(
  () =>
    form.type
      ? getAbsenceTypeLabel(form.type)
      : 'Not selected',
);

const noteConfig = computed(() => {
  if (form.type === 'MEDICAL_LEAVE') {
    return {
      enabled: true,
      required: true,
      description:
        'Add reintegration or return-to-work information.',
      placeholder:
        'Enter reintegration or return-to-work notes...',
      helperText:
        'This field is required for Medical leave.',
    };
  }

  if (form.type === 'OTHER') {
    return {
      enabled: true,
      required: false,
      description:
        'Describe the reason for this absence.',
      placeholder:
        'Describe the absence reason...',
      helperText:
        'Optional for Other absence.',
    };
  }

  return {
    enabled: false,
    required: false,
    description:
      'Available for Medical leave and Other.',
    placeholder:
      'Select Medical leave or Other to add a note.',
    helperText:
      'This field is not required for the selected absence type.',
  };
});

const daysElapsed = computed(() => {
  if (form.ongoing) {
    return null;
  }

  return calculateCalendarDays(
    form.startDate,
    form.endDate,
  );
});

const updateForm = (
  updatedForm: AbsenceFormModel,
) => {
  Object.assign(
    form,
    updatedForm,
  );

  if (!noteConfig.value.enabled) {
    form.reintegrationPlan = '';
  }

  noteError.value = false;
};

const updateNote = (
  value: string | null,
) => {
  form.reintegrationPlan =
    value ?? '';

  if (
    form.reintegrationPlan.trim()
  ) {
    noteError.value = false;
  }
};

const cancel = () => {
  router.push('/absences');
};

const saveAbsence = async () => {
  if (saving.value) return;

  if (
    !form.employeeId ||
    !form.type ||
    form.type === 'VACATION' ||
    !form.startDate
  ) {
    return;
  }

  if (
    noteConfig.value.required &&
    !form.reintegrationPlan.trim()
  ) {
    noteError.value = true;
    return;
  }

  if (
    !form.ongoing &&
    form.endDate &&
    form.endDate < form.startDate
  ) {
    snackbar.showError('End date must be on or after start date.');
    return;
  }

  saving.value = true;

try {
  const note = noteConfig.value.enabled
    ? form.reintegrationPlan.trim() || null
    : null;

  if (editId.value) {
    await updateAbsenceRecord(editId.value, {
      fromDate: form.startDate,
      toDate: form.ongoing ? null : form.endDate || null,
      note,
    });

    snackbar.showSuccess('Absence record updated.');
  } else {
    await createAbsenceRecord({
      employeeId: form.employeeId,
      type: form.type,
      fromDate: form.startDate,
      toDate: form.ongoing ? null : form.endDate || null,
      note,
    });

    snackbar.showSuccess('Absence record created.');
  }

  await router.push('/absences');
}catch (error) {
    console.error('Failed to save absence record:', error);
    snackbar.showError('Failed to save absence record.');
  } finally {
    saving.value = false;
  }
};
</script>

<style scoped>
.record-absence-page {
  width: 100%;

  min-width: 0;
}

.form-layout {
  width: 100%;

  display: grid;

  grid-template-columns:
    minmax(0, 2fr)
    minmax(280px, 1fr);

  gap: 20px;

  align-items: stretch;
}

.form-main,
.form-sidebar {
  min-width: 0;
}

.form-main {
  display: flex;
}

.form-main > * {
  width: 100%;
}

.form-sidebar {
  display: flex;
  flex-direction: column;

  gap: 16px;
}

.note-card {
  display: flex;
  flex-direction: column;

  gap: 16px;

  flex: 1;

  padding: 18px;

  border:
    1px solid
    rgba(
      var(--v-theme-on-surface),
      0.08
    );

  border-radius: 16px;

  background:
    rgb(var(--v-theme-surface));

  box-shadow:
    0 2px 10px
    rgba(0, 0, 0, 0.025);

  transition:
    background 0.2s ease,
    border-color 0.2s ease;
}

.note-card--disabled {
  background:
    rgba(
      var(--v-theme-on-surface),
      0.012
    );
}

.note-header {
  display: flex;
  align-items: center;

  gap: 10px;
}

.note-icon {
  width: 36px;
  height: 36px;

  display: flex;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  border-radius: 10px;

  color:
    rgb(var(--v-theme-primary));

  background:
    rgba(
      var(--v-theme-primary),
      0.07
    );
}

.note-heading {
  min-width: 0;
}

.note-heading h3 {
  margin: 0;

  font-size: 13px;
  font-weight: 700;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.85
    );
}

.note-heading p {
  margin: 2px 0 0;

  font-size: 10.5px;
  line-height: 1.4;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.45
    );
}

.required {
  color:
    rgb(var(--v-theme-error));
}
.note-field {
  flex: 1;
}

.note-field :deep(.v-field) {
  height: 100%;

  border-radius: 11px;

  background:
    rgb(var(--v-theme-surface));
}

.note-field :deep(.v-field__outline) {
  --v-field-border-opacity: 1;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.13
    );
}

.note-field
  :deep(
    .v-field--focused
      .v-field__outline
  ) {
  color:
    rgb(var(--v-theme-primary));
}

.note-field
  :deep(
    .v-field--disabled
  ) {
  opacity: 0.65;
}

.note-helper {
  display: flex;
  align-items: center;

  gap: 6px;

  min-height: 18px;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.42
    );
}

.note-helper span {
  font-size: 10px;
  line-height: 1.4;
}

@media (max-width: 1000px) {
  .form-layout {
    grid-template-columns: 1fr;
  }

  .form-sidebar {
    width: 100%;
  }
}

@media (max-width: 600px) {
  .note-card {
    padding: 16px;
  }
}
</style>