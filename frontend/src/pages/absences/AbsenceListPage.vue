<template>
  <PageShell
    eyebrow="Home / Absences"
    title="Absence Records"
    description="Manage and view all employee absence records."
    class="absences-shell"
  >
    <template #actions>
      <v-btn
        color="primary"
        prepend-icon="mdi-plus"
        class="record-absence-button"
        to="/absences/new"
      >
        Record Absence
      </v-btn>
    </template>

    <div class="absence-records-page">
      <div class="absence-records-content">
        <div class="absence-toolbar">
          <AbsenceFilters
            v-model:search="search"
            v-model:year="selectedYear"
            v-model:type="selectedType"
          />

          <div class="currently-absent-inline">
            <div class="currently-absent-inline__icon">
              <v-icon
                icon="mdi-account-off-outline"
                size="18"
              />
            </div>

            <span class="currently-absent-inline__label">
              Currently Absent
            </span>

            <span class="currently-absent-inline__divider" />

            <span class="currently-absent-inline__value">
              {{ currentlyAbsent }}
            </span>
          </div>
        </div>

        <AbsencesTable
          :absences="absences"
          :loading="loading"
          @edit="editAbsence"
          @close="closeAbsence"
        />

        <Pagination
          :current-page="currentPage + 1"
          :total-pages="totalPages"
          :total-items="totalElements"
          :page-size="pageSize"
          item-label="absence records"
          @update:current-page="handleGoToPage"
          @update:page-size="handleChangePageSize"
        />
      </div>
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import { onMounted, ref, watch } from 'vue'
import axios from 'axios'

import PageShell from '@/components/PageShell.vue'
import AbsenceFilters from '@/components/AbsenceFilters.vue'
import AbsencesTable from '@/components/AbsencesTable.vue'
import Pagination from '@/components/Pagination.vue'
import {
  getAbsenceRecords,
  getCurrentlyAbsentCount,
  getAbsenceRecordById,
  updateAbsenceRecord,
} from '@/services/absenceService'

import {
  formatDateToIso,
  calculateCalendarDays,
} from '@/utils/dateUtils'

import { useRouter } from 'vue-router'

import { useSnackbarStore } from '@/stores/snackbar'
import type { AbsenceRecord } from '@/types/absence'



const snackbar = useSnackbarStore()
const router = useRouter()

const search = ref('')
const selectedYear = ref(new Date().getFullYear())
const selectedType = ref('ALL')

const absences = ref<AbsenceRecord[]>([])
const loading = ref(false)
const currentlyAbsent = ref(0)

const currentPage = ref(0)
const pageSize = ref(10)
const totalPages = ref(0)
const totalElements = ref(0)

watch([search, selectedYear, selectedType], () => {
  currentPage.value = 0
})

watch(
  [currentPage, pageSize, search, selectedYear, selectedType],
  (_values, _oldValues, onCleanup) => {
    const controller = new AbortController()
    let active = true
    const term = search.value.trim()

    loading.value = true

    const timeout = window.setTimeout(async () => {
      try {
        const response = await getAbsenceRecords(
          {
            search: term || undefined,
            year: selectedYear.value,
            type: selectedType.value === 'ALL'
              ? undefined
              : selectedType.value,
            page: currentPage.value,
            size: pageSize.value,
          },
          controller.signal,
        )

        if (!active) return

        absences.value = response.content
        totalElements.value = response.totalElements
        totalPages.value = response.totalPages
      } catch (error) {
        if (!active || axios.isCancel(error)) return

        absences.value = []
        totalElements.value = 0
        totalPages.value = 0
        snackbar.showError('Failed to load absence records.')
      } finally {
        if (active) loading.value = false
      }
    }, term ? 300 : 0)

    onCleanup(() => {
      active = false
      window.clearTimeout(timeout)
      controller.abort()
    })
  },
  { immediate: true },
)

onMounted(async () => {
  try {
    currentlyAbsent.value = await getCurrentlyAbsentCount()
  } catch {
    snackbar.showError('Failed to load currently absent count.')
  }
})

const handleGoToPage = (page: number) => {
  currentPage.value = page - 1
}

const handleChangePageSize = (size: number) => {
  pageSize.value = size
  currentPage.value = 0
}

const editAbsence = (absence: AbsenceRecord) => {
  router.push(`/absences/${absence.id}/edit`)
}

const closeAbsence = async (absence: AbsenceRecord) => {
  if (absence.status !== 'ONGOING') return

  const today = formatDateToIso(new Date())

  if (absence.startDate > today) {
    snackbar.showError('Cannot close an absence before its start date.')
    return
  }

  try {
    const details = await getAbsenceRecordById(absence.id)

    await updateAbsenceRecord(absence.id, {
      fromDate: details.fromDate,
      toDate: today,
      note: details.note,
    })

    absences.value = absences.value.map(record =>
      record.id === absence.id
        ? {
            ...record,
            endDate: today,
            days: calculateCalendarDays(record.startDate, today),
            status: 'CLOSED',
          }
        : record,
    )

    currentlyAbsent.value = await getCurrentlyAbsentCount()
    snackbar.showSuccess('Absence record closed.')
  } catch (error) {
    console.error('Failed to close absence:', error)
    snackbar.showError('Failed to close absence record.')
  }
}
</script>

<style scoped>
.absences-shell :deep(.page-content) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.absence-records-page {
  width: 100%;
flex: 1 1 auto;
  display: flex;
  flex-direction: column;

  min-height: 0;
}

.absence-records-content {
  width: 100%;
  flex: 1 1 auto;
  min-height: 0;

  display: flex;
  flex-direction: column;

  gap: 16px;

  min-width: 0;
}
.absence-toolbar,
.absence-records-content :deep(.pagination) {
  flex-shrink: 0;
}

.record-absence-button {
  margin-top: 20px;
}


.absence-toolbar {
  width: 100%;

  display: flex;
  align-items: center;

  gap: 16px;

  min-width: 0;
}

.absence-toolbar > :first-child {
  flex: 1 1 auto;
  min-width: 0;
}

.currently-absent-inline {
  height: 44px;

  display: inline-flex;
  align-items: center;

  gap: 10px;

  padding: 0 16px;

  flex: 0 0 auto;

  border:
    1px solid
    rgba(
      var(--v-theme-on-surface),
      0.1
    );

  border-radius: 999px;

  background:
    rgba(
      var(--v-theme-on-surface),
      0.025
    );

  white-space: nowrap;
}

.currently-absent-inline__icon {
  display: flex;
  align-items: center;
  justify-content: center;

  flex-shrink: 0;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.55
    );
}

.currently-absent-inline__label {
  font-size: 11px;
  font-weight: 600;

  letter-spacing: 0.04em;

  text-transform: uppercase;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.52
    );
}

.currently-absent-inline__divider {
  width: 1px;
  height: 18px;

  flex-shrink: 0;

  background:
    rgba(
      var(--v-theme-on-surface),
      0.12
    );
}

.currently-absent-inline__value {
  min-width: 16px;

  font-size: 17px;
  font-weight: 700;
  line-height: 1;

  text-align: center;

  color:
    rgba(
      var(--v-theme-on-surface),
      0.82
    );
}


@media (max-width: 1100px) {
  .absence-toolbar {
    flex-wrap: wrap;
  }

  .absence-toolbar > :first-child {
    flex-basis: 100%;
  }

  .currently-absent-inline {
    margin-left: auto;
  }
}

@media (max-width: 600px) {
  .absence-records-content {
    gap: 12px;
  }

  .absence-toolbar {
    gap: 12px;
  }

  .currently-absent-inline {
    width: 100%;

    justify-content: center;

    margin-left: 0;
  }
}
</style>