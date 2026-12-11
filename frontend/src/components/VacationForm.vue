<template>
  <div class="vacation-form">
    <div class="employee-search">
      <AppInput
        v-model="selectedEmployee"
        type="select"
        variant="solo"
        label="Search Employee"
        placeholder="Search by employee name"
        icon="mdi-account-search-outline"
        :items="employeeItems"
        :disabled="editMode"
        hide-details="auto"
      />
    </div>

    <AppFormSection
      title="Vacation Request Details"
      icon="mdi-calendar-check-outline"
    >
      <template #actions>
        <span class="new-record-badge">
          {{ editMode ? 'EDIT RECORD' : 'NEW RECORD' }}
        </span>
      </template>

      <div class="form-body">
        <div class="form-row">
          <AppInput
            :model-value="decisionNumber || 'Generated automatically'"
            label="Decision Number"
            icon="mdi-file-document-outline"
            readonly
            :disabled="editMode"
          />

          <AppInput
            v-model="decisionDate"
            type="date"
            label="Decision Date"
            icon="mdi-calendar-outline"
            readonly
          />
        </div>

        <div class="period-section">
          <div class="period-section__header">
            <v-icon
              icon="mdi-calendar-range-outline"
              size="18"
              color="primary"
            />

            <span>Vacation Period</span>
          </div>

          <div class="form-row">
            <AppInput
              v-model="fromDate"
              type="date"
              label="From Date"
              icon="mdi-calendar-start-outline"
            />

            <AppInput
              v-model="toDate"
              type="date"
              label="To Date"
              icon="mdi-calendar-end-outline"
              :min="minimumToDate"
            />
          </div>
          <div class="calculated-days">
            <span class="calculated-days__label">
              Calculated vacation days
            </span>

            <div class="calculated-days__result">
              <strong class="calculated-days__value">
                {{ calculatedDays }}
              </strong>

              <span class="calculated-days__unit">
                {{ calculatedDays === 1 ? 'day' : 'days' }}
              </span>
            </div>
          </div>
        </div>

        <div class="form-actions">
          <v-btn
            color="primary"
            variant="flat"
            prepend-icon="mdi-content-save-outline"
            class="save-button"
            :loading="saving"
            :disabled="!canSave || saving"
            @click="handleSave"
          >
            {{ editMode ? 'Update Request' : 'Save Request' }}
          </v-btn>

          <v-btn
            variant="text"
            class="cancel-button"
            :disabled="saving"
            @click="emit('cancel')"
          >
            Cancel
          </v-btn>
        </div>
      </div>
    </AppFormSection>
  </div>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import api from '@/api/axios'
import AppInput from '@/components/AppInput.vue'
import AppFormSection from '@/components/AppFormSection.vue'
import type { VacationUsageFormData } from '@/types/vacation'

defineOptions({
  name: 'VacationForm',
})

interface EmployeeOption {
  id: string
  name: string
}

interface Props {
  employees: EmployeeOption[]
  initialEmployeeId?: string | null
  saving?: boolean
  initialData?: VacationUsageFormData | null
  decisionNumber?: string | null
  editMode?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  initialEmployeeId: null,
  initialData: null,
  decisionNumber: null,
  editMode: false, 
  saving: false,
})

const emit = defineEmits<{
  save: [data: VacationUsageFormData]
  cancel: []
  employeeChange: [employeeId: string | null]
}>()

const selectedEmployee = ref<string | null>(props.initialEmployeeId)
const decisionDate = ref<Date | null>(new Date())
const fromDate = ref<Date | null>(null)
const toDate = ref<Date | null>(null)

const parseDate = (value: string) => {
  const [year, month, day] = value.split('-').map(Number)
  return new Date(year, month - 1, day)
}  

watch(() => props.initialEmployeeId, (value) => {
  selectedEmployee.value = value
})

watch(() => props.initialData, (value) => {
  if (!value) return

  selectedEmployee.value = value.employeeId
  decisionDate.value = parseDate(value.decisionDate)
  fromDate.value = parseDate(value.fromDate)
  toDate.value = parseDate(value.toDate)
}, { immediate: true })

watch(selectedEmployee, (value) => {
  emit('employeeChange', value)
})

const employeeItems = computed(() =>
  props.employees.map(employee => ({
    title: employee.name,
    value: employee.id,
  })),
)

const minimumToDate = computed(() => {
  if (!fromDate.value) {
    return undefined
  }

  return formatDate(fromDate.value)
})

const calculatedDays=ref(0)
const calculating=ref(false)
let previewSequence=0
watch([fromDate,toDate],async()=>{
  const sequence=++previewSequence;calculatedDays.value=0;calculating.value=false;
  if(!fromDate.value||!toDate.value||fromDate.value>toDate.value)return;
  calculating.value=true;
  try {const {data}=await api.get<{days:number}>('/portal/preview',{params:{fromDate:formatDate(fromDate.value),toDate:formatDate(toDate.value)}});if(sequence===previewSequence)calculatedDays.value=data.days}
  catch {if(sequence===previewSequence)calculatedDays.value=0}
  finally {if(sequence===previewSequence)calculating.value=false}
})

const canSave = computed(() => {
  return Boolean(
    selectedEmployee.value &&
    decisionDate.value &&
    fromDate.value &&
    toDate.value &&
    !calculating.value && calculatedDays.value > 0,
  )
})

const formatDate = (date: Date) => {
  const year = date.getFullYear()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')

  return `${year}-${month}-${day}`
}

const handleSave = () => {
  if (
    !selectedEmployee.value ||
    !decisionDate.value ||
    !fromDate.value ||
    !toDate.value
  ) {
    return
  }

  emit('save', {
    employeeId: selectedEmployee.value,
    decisionDate: formatDate(decisionDate.value),
    fromDate: formatDate(fromDate.value),
    toDate: formatDate(toDate.value),
  })
}
</script>

<style scoped>
.employee-search {
  display: flex;
  flex-direction: column;
  gap: 0.5rem;
}

.employee-search__label {
  color: rgba(var(--v-theme-on-surface), 0.75);
  font-size: 0.8rem;
  font-weight: 600;
}

.employee-search :deep(.v-field) {
  border: 1px solid rgba(var(--v-theme-on-surface), 0.12);
  border-radius: 0.75rem;
  box-shadow: none;
  background: rgb(var(--v-theme-surface));
}

.employee-search :deep(.v-field:hover) {
  border-color: rgba(var(--v-theme-primary), 0.45);
}

.employee-search :deep(.v-field--focused) {
  border-color: rgb(var(--v-theme-primary));
}

.employee-search :deep(.v-field__prepend-inner) {
  color: rgba(var(--v-theme-on-surface), 0.5);
}

.vacation-form {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  min-width: 0;
}

.form-body {
  display: flex;
  flex-direction: column;
  gap: 1.25rem;
}

.form-row {
  display: flex;
  gap: 1rem;
}

.form-row > * {
  flex: 1;
  min-width: 0;
}

.period-section {
  display: flex;
  flex-direction: column;
  gap: 1rem;
}

.period-section__header {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  color: rgba(var(--v-theme-on-surface), 0.9);
  font-size: 0.875rem;
  font-weight: 600;
}

.calculated-days {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 0.35rem;
  padding: 1rem;
  border: 1px solid rgba(var(--v-theme-primary), 0.15);
  border-radius: 0.75rem;
  background: rgba(var(--v-theme-primary), 0.05);
  text-align: center;
}

.calculated-days__label {
  color: rgba(var(--v-theme-on-surface), 0.6);
  font-size: 0.8rem;
  font-weight: 500;
}

.calculated-days__result {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 0.4rem;
}

.calculated-days__value {
  color: rgb(var(--v-theme-primary));
  font-size: 1.75rem;
  font-weight: 700;
  line-height: 1;
}

.calculated-days__unit {
  color: rgba(var(--v-theme-on-surface), 0.65);
  font-size: 0.875rem;
  font-weight: 500;
}

.new-record-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  padding: 0.3rem 0.65rem;
  border-radius: 999rem;
  background: rgba(var(--v-theme-primary), 0.1);
  color: rgb(var(--v-theme-primary));
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.05em;
  white-space: nowrap;
}

.form-actions {
  display: flex;
  align-items: center;
  gap: 0.5rem;
  padding-top: 1rem;
  border-top: 1px solid rgba(var(--v-theme-on-surface), 0.12);
}

.save-button,
.cancel-button {
  text-transform: none;
}

.save-button {
  font-size: 0.875rem;
  font-weight: 600;
}

.cancel-button {
  font-size: 0.875rem;
  font-weight: 500;
}

@media (max-width: 600px) {
  .form-row {
    flex-direction: column;
  }

  .form-actions {
    flex-wrap: wrap;
  }
}
</style>