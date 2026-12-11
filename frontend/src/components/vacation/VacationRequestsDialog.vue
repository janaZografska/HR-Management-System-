<template>
  <v-dialog
    v-model="dialog"
    width="88vw"
    max-width="1200"
  >
    <v-card class="requests-dialog">
      <v-card-title class="dialog-header">
        <div>
          <div class="dialog-title">
            Vacation Requests
          </div>
          <div
            v-if="plan"
            class="dialog-subtitle"
          >
            {{ plan.employeeName }} · {{ plan.year }}
          </div>
        </div>

        <v-btn
          icon="mdi-close"
          variant="text"
          aria-label="Close"
          @click="dialog = false"
        />
      </v-card-title>

      <v-divider />

      <v-card-text class="dialog-content">
        <div
          v-if="loading"
          class="dialog-state"
        >
          <v-progress-circular
            indeterminate
            color="primary"
          />
          <span>Loading vacation requests...</span>
        </div>

        <div
          v-else-if="requests.length === 0"
          class="dialog-state empty-state"
        >
          <v-icon
            icon="mdi-calendar-blank-outline"
            size="42"
          />
          <strong>No vacation requests found</strong>
          <span>This employee does not have requests for this vacation plan.</span>
        </div>

        <AppTable
          v-else
          density="compact"
          class="requests-table"
        >
          <thead>
            <tr>
              <th class="decision-column">
                Decision Number
              </th>
              <th class="period-column">
                Vacation Period
              </th>
              <th class="days-column">
                Days
              </th>
              <th class="status-column">
                Status
              </th>
              <th class="actions-column">
                Actions
              </th>
            </tr>
          </thead>

          <tbody>
            <tr
              v-for="request in requests"
              :key="request.id"
            >
              <td class="decision-column">
                <div class="decision-cell">
                  <strong>{{ request.decisionNumber }}</strong>
                  <span>{{ formatDate(request.decisionDate) }}</span>
                </div>
              </td>

              <td class="period-column">
                {{ formatDate(request.fromDate) }} – {{ formatDate(request.toDate) }}
              </td>

              <td class="days-column">
                {{ request.daysUsed }}
              </td>

              <td class="status-column">
                <v-chip
                  :color="getStatusColor(request.absenceRequestStatus)"
                  size="small"
                  variant="tonal"
                >
                  {{ request.revisionPending ? 'EDIT PENDING' : request.absenceRequestStatus }}
                </v-chip>
              </td>

              <td class="actions-column">
                <v-tooltip v-if="['PENDING','APPROVED'].includes(request.absenceRequestStatus)" text="Edit vacation request">
                  <template #activator="{ props: tooltipProps }">
                    <v-btn
                      v-bind="tooltipProps"
                      icon="mdi-pencil-outline"
                      variant="text"
                      color="primary"
                      size="small"
                      aria-label="Edit vacation request"
                      @click="editRequest(request)"
                    />
                  </template>
                </v-tooltip>
              </td>
            </tr>
          </tbody>
        </AppTable>
      </v-card-text>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
import { computed, ref, watch } from 'vue'
import { getVacationRequestsByAbsenceId } from '@/services/vacationService'
import { useSnackbarStore } from '@/stores/snackbar'
import type { AbsenceRequest, AbsenceRequestStatus, VacationPlan } from '@/types/vacation'
import AppTable from '@/components/AppTable.vue'

const props = defineProps<{
  modelValue: boolean
  plan: VacationPlan | null
}>()

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  edit: [request: AbsenceRequest]
}>()

const snackbar = useSnackbarStore()
const requests = ref<AbsenceRequest[]>([])
const loading = ref(false)

const dialog = computed({
  get: () => props.modelValue,
  set: (value: boolean) => emit('update:modelValue', value),
})

watch(
  [() => props.modelValue, () => props.plan?.absenceId],
  ([isOpen, absenceId], _oldValue, onCleanup) => {
    requests.value = []
    loading.value = false

    if (!isOpen || !absenceId) return

    let active = true

    onCleanup(() => {
      active = false
    })

    loading.value = true

    void (async () => {
      try {
        const result = await getVacationRequestsByAbsenceId(absenceId)

        if (active) {
          requests.value = result
        }
      } catch {
        if (active) {
          requests.value = []
          snackbar.showError('Failed to load vacation requests.')
        }
      } finally {
        if (active) {
          loading.value = false
        }
      }
    })()
  },
)

const editRequest = (request: AbsenceRequest) => {
  dialog.value = false
  emit('edit', request)
}

const formatDate = (date: string) => {
  return new Intl.DateTimeFormat('en-GB').format(new Date(`${date}T00:00:00`))
}

const getStatusColor = (status: AbsenceRequestStatus) => {
  if (status === 'APPROVED') return 'success'
  if (status === 'DENIED') return 'error'
  return 'warning'
}
</script>

<style scoped>
.requests-dialog {
  overflow: hidden;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.08);
  border-radius: 16px;
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 18px 22px;
}

.dialog-title {
  color: rgb(var(--v-theme-on-surface));
  font-size: 19px;
  font-weight: 700;
}

.dialog-subtitle {
  margin-top: 2px;
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 13px;
  font-weight: 400;
}

.dialog-content {
  max-height: 60vh;
  min-height: 0;
  padding: 0;
  overflow-y: auto;
}

.dialog-state {
  min-height: 190px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  color: rgba(var(--v-theme-on-surface), 0.6);
}

.empty-state {
  flex-direction: column;
  padding: 30px;
  text-align: center;
}

.decision-column {
  width: 210px;
}

.period-column {
  width: 230px;
  white-space: nowrap;
}

.days-column {
  width: 70px;
  text-align: center !important;
}

.status-column {
  width: 130px;
  text-align: center !important;
}

.actions-column {
  width: 80px;
  text-align: center !important;
  white-space: nowrap;
}

.decision-cell {
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.decision-cell strong {
  overflow: hidden;
  font-size: 13px;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.decision-cell span {
  color: rgba(var(--v-theme-on-surface), 0.48);
  font-size: 11px;
}

.requests-table :deep(.v-chip) {
  min-width: 88px;
  justify-content: center;
  font-size: 11px;
  font-weight: 600;
}
</style>