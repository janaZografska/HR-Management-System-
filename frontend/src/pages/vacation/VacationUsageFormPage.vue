<template>
  <PageShell
    eyebrow="Vacation"
    :title="isEditMode ? 'Edit Vacation Request' : 'New Vacation Request'"
    :description="isEditMode
      ? 'Update the vacation period for this request.'
      : 'Record vacation days from an employee available balance.'"
    :contained="false"
  >
    <div class="vacation-page-layout">
      <VacationForm
        :employees="employees"
        :initial-employee-id="selectedEmployeeId"
        :initial-data="initialFormData"
        :decision-number="editingRequest?.decisionNumber"
        :edit-mode="isEditMode"
        :saving="saving"
        @employee-change="handleEmployeeChange"
        @save="handleSave"
        @cancel="handleCancel"
      />

      <aside class="vacation-sidebar">
        <VacationBalanceSummary
          :vacation-balance="vacationBalance"
        />

        <div class="vacation-info-card">
          <div class="vacation-info-card__icon">
            <v-icon
              icon="mdi-file-document-check-outline"
              color="primary"
            />
          </div>

          <div class="vacation-info-card__content">
            <span class="vacation-info-card__title">
              Vacation usage tracking
            </span>

            <p class="vacation-info-card__text">
              Vacation days are deducted only after approval, from the
              previous-year balance first, followed by the current-year balance.
            </p>
          </div>
        </div>
      </aside>
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import { computed,onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import PageShell from '@/components/PageShell.vue'
import VacationForm from '@/components/VacationForm.vue'
import VacationBalanceSummary from '@/components/VacationBalanceSummary.vue'
import { getAllEmployees } from '@/services/employeeService'
import {
  createAbsenceRequest,
  getAbsenceRequestById,
  getVacationBalance,
  updateVacationRequest,
} from '@/services/vacationService'
import { useSnackbarStore } from '@/stores/snackbar'
import type {
  AbsenceRequest,
  VacationBalance,
  VacationUsageFormData,
} from '@/types/vacation'

defineOptions({
  name: 'VacationUsageFormPage',
})

interface EmployeeOption {
  id: string
  name: string
}

const route = useRoute()
const router = useRouter()
const snackbar = useSnackbarStore()

const employees = ref<EmployeeOption[]>([])
const vacationBalance = ref<VacationBalance | null>(null)
const saving = ref(false)
const editingRequest = ref<AbsenceRequest | null>(null)

const requestId = computed(() => {
  return typeof route.params.requestId === 'string'
    ? route.params.requestId
    : null
})

const isEditMode = computed(() => Boolean(requestId.value))

const selectedEmployeeId = ref<string | null>(
  typeof route.query.employeeId === 'string'
    ? route.query.employeeId
    : null,
)

const selectedYear =
  typeof route.query.year === 'string'
    ? Number(route.query.year)
    : new Date().getFullYear()

const initialFormData = computed<VacationUsageFormData | null>(() => {
  if (!editingRequest.value || !selectedEmployeeId.value) {
    return null
  }

  return {
    employeeId: selectedEmployeeId.value,
    decisionDate: editingRequest.value.decisionDate,
    fromDate: editingRequest.value.proposedFromDate ?? editingRequest.value.fromDate,
    toDate: editingRequest.value.proposedToDate ?? editingRequest.value.toDate,
  }
})

const loadEmployees = async () => {
  try {
    const response = await getAllEmployees()

    employees.value = response.map(employee => ({
      id: employee.id,
      name: `${employee.firstName} ${employee.lastName}`,
    }))
  } catch {
    snackbar.showError('Failed to load employees.')
  }
}

const loadRequest = async () => {
  if (!requestId.value) return

  try {
    editingRequest.value = await getAbsenceRequestById(requestId.value)
  } catch {
    snackbar.showError('Vacation request could not be loaded.')
    await router.push({ name: 'VacationPlans' })
  }
}

let balanceRequestId = 0

const loadBalance = async (employeeId: string) => {
  const requestId = ++balanceRequestId
  vacationBalance.value = null

  try {
    const balance = await getVacationBalance(employeeId, selectedYear)

    if (
      requestId !== balanceRequestId ||
      selectedEmployeeId.value !== employeeId
    ) return

    vacationBalance.value = balance
  } catch {
    if (
      requestId !== balanceRequestId ||
      selectedEmployeeId.value !== employeeId
    ) return

    snackbar.showError('Vacation balance could not be loaded.')
  }
}
const handleEmployeeChange = async (employeeId: string | null) => {
  selectedEmployeeId.value = employeeId
  vacationBalance.value = null

  if (!employeeId) {
    ++balanceRequestId
    return
  }

  await loadBalance(employeeId)
}

const handleSave = async (form: VacationUsageFormData) => {

  saving.value = true

  try {
    if (isEditMode.value) {
      if (!requestId.value) {
        snackbar.showError('Vacation request could not be identified.')
        return
      }

      await updateVacationRequest(requestId.value, {
        fromDate: form.fromDate,
        toDate: form.toDate,
      })

      snackbar.showSuccess('Changes submitted for approval.')
    } else {
        if (!vacationBalance.value ||
          vacationBalance.value.employeeId !== form.employeeId ||
         selectedEmployeeId.value !== form.employeeId) {
        snackbar.showError('Select an employee with an active vacation plan.')
      return
      }

      await createAbsenceRequest({
        fromDate: form.fromDate,
        toDate: form.toDate,
        type: 'VACATION',
        absenceId: vacationBalance.value.currentYear.absenceId,
      })

      snackbar.showSuccess('Vacation request submitted for approval.')
    }

    await router.push({ name: 'VacationPlans' })
  } catch {
    snackbar.showError(
      isEditMode.value
        ? 'Vacation request could not be updated.'
        : 'Vacation request could not be created.',
    )
  } finally {
    saving.value = false
  }
}

const handleCancel = () => {
  router.push({ name: 'VacationPlans' })
}

onMounted(async () => {
  await loadEmployees()

  if (isEditMode.value) {
    await loadRequest()
  }

  if (selectedEmployeeId.value) {
    await loadBalance(selectedEmployeeId.value)
  }
})
</script>

<style scoped>
.vacation-page-layout {
  display: grid;
  grid-template-columns: minmax(0, 1.35fr) minmax(320px, 0.85fr);
  align-items: start;
  gap: 20px;
  width: 100%;
}

.vacation-sidebar {
  display: flex;
  flex-direction: column;
  gap: 1rem;
  min-width: 0;
}
.vacation-info-card {
  display: flex;
  align-items: center;
  gap: 1rem;
  padding: 1.5rem;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.1);
  border-radius: 0.75rem;
  background: rgba(var(--v-theme-primary), 0.03);
}

.vacation-info-card__icon {
  display: flex;
  flex-shrink: 0;
  align-items: center;
  justify-content: center;
  aspect-ratio: 1;
  padding: 0.75rem;
  border-radius: 50%;
  background: rgba(var(--v-theme-primary), 0.1);
}

.vacation-info-card__content {
  display: flex;
  flex: 1;
  flex-direction: column;
  gap: 0.3rem;
  min-width: 0;
}

.vacation-info-card__title {
  color: rgb(var(--v-theme-on-surface));
  font-size: 0.875rem;
  font-weight: 600;
}

.vacation-info-card__text {
  margin: 0;
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 0.8rem;
  line-height: 1.5;
}

@media (max-width: 960px) {
  .vacation-page-layout {
    grid-template-columns: 1fr;
  }
}

.vacation-page-layout > * {
  min-width: 0;
}


</style>