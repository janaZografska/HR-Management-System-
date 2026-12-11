<template>
  <v-dialog
    v-model="dialog"
    max-width="680"
    :persistent="saving"
  >
    <v-card class="max-days-dialog">
      <div class="dialog-header">
        <div>
          <h2 class="dialog-title">
            Override annual entitlement
          </h2>
          <p
            v-if="plan"
            class="dialog-subtitle"
          >
            {{ plan.employeeName }} · {{ plan.year }}
          </p>
        </div>

        <v-btn
          icon="mdi-close"
          variant="text"
          aria-label="Close"
          :disabled="saving"
          @click="dialog = false"
        />
      </div>

      <v-divider />

      <v-card-text
        v-if="plan"
        class="dialog-content"
      >
        <div class="allowance-row">
          <div class="allowance-item">
            <span class="item-label">Current Max</span>
            <strong class="item-value">{{ plan.maxDays }}</strong>
            <span class="item-unit">days</span>
          </div>

          <div class="allowance-item">
            <span class="item-label">Used Days</span>
            <strong class="item-value">{{ plan.usedDays }}</strong>
            <span class="item-unit">days</span>
          </div>

          <div class="allowance-item input-item">
            <label
              class="item-label"
              for="new-max-days"
            >
              New Max Days
            </label>

            <v-text-field
              id="new-max-days"
              v-model="maxDaysInput"
              type="number"
              min="0"
              step="1"
              variant="outlined"
              density="compact"
              hide-details
              :disabled="saving"
              class="max-days-input"
              @keydown.enter.prevent="save"
            />
          </div>

          <div class="allowance-item">
            <span class="item-label">Remaining</span>
            <strong class="item-value remaining-value">
              {{ remainingPreview ?? '—' }}
            </strong>
            <span class="item-unit">days</span>
          </div>
        </div>

        <p
          v-if="validationError"
          class="validation-message"
        >
          {{ validationError }}
        </p>
        <p
          v-else
          class="helper-message"
        >
          This total replaces the calculated allowance. Future education changes will not overwrite it. Existing approved usage is preserved.
        </p>
        <v-textarea v-model="reason" label="Reason for adjustment" variant="outlined" rows="2" maxlength="1000" counter class="mt-5" />
      </v-card-text>

      <v-divider />

      <v-card-actions class="dialog-actions">
        <v-btn v-if="plan?.manualOverride" variant="text" :disabled="saving" @click="restoreCalculation">Use calculated allowance</v-btn>
        <v-spacer />

        <v-btn
          variant="text"
          :disabled="saving"
          @click="dialog = false"
        >
          Cancel
        </v-btn>

        <v-btn
          color="primary"
          variant="flat"
          :loading="saving"
          :disabled="!canSave"
          @click="save"
        >
          Save Changes
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import api,{errorMessage} from '@/api/axios'
import { useSnackbarStore } from '@/stores/snackbar'
import type { VacationPlan } from '@/types/vacation'

const props = defineProps<{
  modelValue: boolean
  plan: VacationPlan | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  updated: []
}>()

const snackbar = useSnackbarStore()
const maxDaysInput = ref('')
const reason = ref('')
const saving = ref(false)

const dialog = computed({
  get: () => props.modelValue,
  set: (value: boolean) => {
    if (!saving.value) {
      emit('update:modelValue', value)
    }
  },
})

watch(
  [() => props.modelValue, () => props.plan?.absenceId],
  ([isOpen]) => {
    if (isOpen && props.plan) {
      maxDaysInput.value = String(props.plan.maxDays)
      reason.value = ''
    }
  },
)

const newMaxDays = computed(() => {
  const value = String(maxDaysInput.value).trim()

  if (!/^\d+$/.test(value)) return null

  const parsed = Number(value)
  return Number.isSafeInteger(parsed) ? parsed : null
})

const validationError = computed(() => {
  if (!props.plan) return ''

  if (newMaxDays.value === null) {
    return 'Enter a whole number of days (0 or greater).'
  }


  return ''
})

const remainingPreview = computed(() => {
  if (
    !props.plan ||
    validationError.value ||
    newMaxDays.value === null
  ) {
    return null
  }

  return Math.max(0,newMaxDays.value - props.plan.usedDays)
})

const canSave = computed(() =>
  !!props.plan &&
  !saving.value &&
  !validationError.value &&
  newMaxDays.value !== props.plan.maxDays,
)

const restoreCalculation=async()=>{
  if(!props.plan)return;
  saving.value=true;
  try{await api.post(`/portal/plans/${props.plan.absenceId}/calculate`);emit('updated');emit('update:modelValue',false);snackbar.showSuccess('Calculated entitlement restored.')}catch(e){snackbar.showError(errorMessage(e))}finally{saving.value=false}
}

const save = async () => {
  const plan = props.plan
  const maxDays = newMaxDays.value

  if (!plan || maxDays === null || !canSave.value) return

  saving.value = true

  try {
    await api.put(`/portal/plans/${plan.absenceId}/override`, {maxDays,reason:reason.value})

    emit('updated')
    emit('update:modelValue', false)
    snackbar.showSuccess('Vacation max days updated successfully.')
  } catch (e) {
    snackbar.showError(errorMessage(e))
  } finally {
    saving.value = false
  }
}
</script>

<style scoped>
.max-days-dialog {
  border-radius: 16px;
}

.dialog-header {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  padding: 22px 24px 18px;
}

.dialog-title {
  margin: 0;
  font-size: 21px;
  font-weight: 700;
}

.dialog-subtitle {
  margin: 5px 0 0;
  color: rgba(var(--v-theme-on-surface), 0.6);
  font-size: 14px;
}

.dialog-content {
  padding: 30px 28px 22px;
}

.allowance-row {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  align-items: start;
  gap: 24px;
}

.allowance-item {
  display: flex;
  min-height: 82px;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.item-label {
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 12px;
  font-weight: 600;
}

.item-value {
  margin-top: 8px;
  color: rgb(var(--v-theme-on-surface));
  font-size: 28px;
  line-height: 1;
}

.item-unit {
  margin-top: 4px;
  color: rgba(var(--v-theme-on-surface), 0.45);
  font-size: 12px;
}

.input-item {
  justify-content: flex-start;
}

.max-days-input {
  width: 96px;
  margin-top: 4px;
  flex: 0 0 auto;
}

.max-days-input :deep(.v-field) {
  height: 48px;
  min-height: 48px;
  border-radius: 8px;
}

.max-days-input :deep(input) {
  min-height: 48px;
  padding: 0 4px;
  font-size: 28px;
  font-weight: 700;
  line-height: 1;
  text-align: center;
  appearance: textfield;
}

.max-days-input :deep(input::-webkit-inner-spin-button),
.max-days-input :deep(input::-webkit-outer-spin-button) {
  appearance: none;
  margin: 0;
}

.remaining-value {
  color: rgb(var(--v-theme-primary));
}

.validation-message,
.helper-message {
  margin: 18px 0 0;
  font-size: 12px;
}

.validation-message {
  color: rgb(var(--v-theme-error));
}

.helper-message {
  color: rgba(var(--v-theme-on-surface), 0.5);
}

.dialog-actions {
  padding: 12px 20px;
}

@media (max-width: 600px) {
  .allowance-row {
    grid-template-columns: repeat(2, minmax(0, 1fr));
    gap: 20px;
  }

  .dialog-content {
    padding: 24px;
  }
}
</style>