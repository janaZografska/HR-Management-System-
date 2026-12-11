<template>
  <PageShell eyebrow="Employees / Employee Details" title="Employee details">
    <template #actions>
      <v-btn
        variant="elevated"
        elevation="2"
        prepend-icon="mdi-arrow-left"
        to="/employees"
      >
        Back
      </v-btn>
    </template>

    <div
      v-if="loading"
      class="detail-state"
    >
      <v-progress-circular
        indeterminate
        color="primary"
        size="32"
      />

      <span>Loading employee...</span>
    </div>

    <div
      v-else-if="!employee"
      class="detail-state"
    >
      <v-icon
        icon="mdi-account-off-outline"
        size="40"
      />

      <span>Employee not found.</span>
    </div>

    <template v-else>
      <div class="employee-detail">
        <EmployeeSummary
          :employee="employee"
          :position-label="positionLabel"
          :municipality-label="municipalityLabel"
          :corporate-email="corporateContact?.email"
          @add-absence="activeTab = 'absences'"
        />

        <v-tabs
          v-model="activeTab"
          class="detail-tabs"
          color="primary"
        >
          <v-tab value="profile">
            Profile
          </v-tab>

          <v-tab value="contracts">
            Contracts
          </v-tab>

          <v-tab value="absences">
            Absences
          </v-tab>

          <v-tab value="vacation">
            Vacation
          </v-tab>
        </v-tabs>

        <v-window
          v-model="activeTab"
          class="detail-window"
        >
          <v-window-item value="profile">
            <div class="employee-profile">
              <div class="employee-profile__left">
                <InfoCard
                  title="Personal Information"
                  icon="mdi-account-outline"
                  :items="[
                    {
                      label: 'Full Name',
                      value: fullName,
                    },
                    {
                      label: 'EMBG (Unique ID)',
                      value:
                        employee.employeeInfo
                          .identificationNumber,
                    },
                    {
                      label: 'Gender',
                      value: genderLabel,
                    },
                    {
                      label: 'Nationality',
                      value: employee.nationality,
                    },
                  ]"
                />

                <InfoCard
                  title="Contact Information"
                  icon="mdi-card-account-phone-outline"
                  :items="[
                    {
                      label: 'Corporate Email',
                      value: corporateContact?.email,
                    },
                    {
                      label: 'Corporate Phone',
                      value:
                        corporateContact?.phoneNumber,
                    },
                    {
                      label: 'Private Email',
                      value: personalContact?.email,
                    },
                    {
                      label: 'Private Phone',
                      value:
                        personalContact?.phoneNumber,
                    },
                  ]"
                />

                <InfoCard
                  title="Address"
                  icon="mdi-map-marker-outline"
                  :items="[
                    {
                      label: 'Street',
                      value:
                        employee.employeeAddress.street,
                    },
                    {
                      label: 'Municipality',
                      value: municipalityLabel,
                    },
                    {
                      label: 'Postal Code',
                      value:
                        employee.employeeAddress
                          .postalCode,
                    },
                  ]"
                />

                <InfoCard
                  title="Financial & Bank Details"
                  icon="mdi-bank-outline"
                  :items="[
                    {
                      label: 'Bank Name',
                      value: bankLabel,
                    },
                    {
                      label: 'Bank Account',
                      value:
                        employee.employeeFinance
                          .bankAccount,
                    },
                  ]"
                />
              </div>

              <div class="employee-profile__right">
                <AppFormSection
                  title="Employment Snapshot"
                  icon="mdi-briefcase-outline"
                >
                  <div class="snapshot-content">
                    <div class="snapshot-row">
                      <span>Years of Service</span>
                      <strong>{{ yearsOfService }}</strong>
                    </div>

                    <div class="snapshot-row">
                      <span>Position</span>
                      <strong>{{ positionLabel }}</strong>
                    </div>

                    <div class="snapshot-row">
                      <span>Employee Type</span>
                      <strong>{{ employeeTypeLabel }}</strong>
                    </div>

                    <div class="snapshot-row">
                      <span>Start Date</span>
                      <strong>
                        {{ employee.employeeInfo.startDate }}
                      </strong>
                    </div>
                  </div>
                </AppFormSection>

                <AppFormSection
                  title="Internal Notes"
                  icon="mdi-note-text-outline"
                >
                  <div
                    v-if="hasInternalNote"
                    class="internal-note"
                  >
                    <div class="internal-note__content">
                      <v-icon
                        class="internal-note__icon"
                        icon="mdi-format-quote-open"
                        size="17"
                      />

                      <p class="internal-note__text">
                        {{ internalNote }}
                      </p>
                    </div>

                    <button
                      v-if="isLongInternalNote"
                      class="internal-note__action"
                      type="button"
                      @click="noteDialog = true"
                    >
                      <span>View full note</span>

                      <v-icon
                        icon="mdi-arrow-right"
                        size="15"
                      />
                    </button>
                  </div>

                  <div
                    v-else
                    class="internal-note-empty"
                  >
                    <div class="internal-note-empty__icon">
                      <v-icon
                        icon="mdi-note-outline"
                        size="18"
                      />
                    </div>

                    <div>
                      <p class="internal-note-empty__title">
                        No internal notes
                      </p>

                      <p class="internal-note-empty__description">
                        There are no notes added for this employee.
                      </p>
                    </div>
                  </div>
                </AppFormSection>

                <AppFormSection
                  title="Recent Absences"
                  icon="mdi-calendar-clock-outline"
                >
                  <template #default>
                    <div class="absence-section">
                      <button
                        class="absence-section__action"
                        type="button"
                        @click="activeTab = 'absences'"
                      >
                        View All
                        <v-icon
                          icon="mdi-arrow-right"
                          size="15"
                        />
                      </button>

                      <div class="absence-list">
                        <div
                          v-for="absence in recentAbsences"
                          :key="absence.id"
                          class="absence-item"
                        >
                          <div class="absence-item__left">
                            <span
                              class="absence-item__dot"
                              :class="[
                                `absence-item__dot--${absence.status}`,
                              ]"
                            />

                            <div class="absence-item__info">
                              <strong>{{ absence.type }}</strong>

                              <span>{{ absence.period }}</span>
                            </div>
                          </div>

                          <span class="absence-item__duration">
                            {{ absence.duration }}
                          </span>
                        </div>
                      </div>
                    </div>
                  </template>
                </AppFormSection>
              </div>
            </div>
          </v-window-item>

          <v-window-item value="contracts">
            <div class="detail-state">
              <v-icon
                icon="mdi-file-document-outline"
                size="40"
              />

              <span>
                Contracts data is not connected yet.
              </span>
            </div>
          </v-window-item>

          <v-window-item value="absences">
            <div class="detail-state">
              <v-icon
                icon="mdi-calendar-remove-outline"
                size="40"
              />

              <span>
                Absences data is not connected yet.
              </span>
            </div>
          </v-window-item>

          <v-window-item value="vacation">
            <div class="detail-state">
              <v-icon
                icon="mdi-beach-outline"
                size="40"
              />

              <span>
                Vacation data is not connected yet.
              </span>
            </div>
          </v-window-item>
        </v-window>
      </div>

      <v-dialog
        v-model="noteDialog"
        max-width="620"
      >
        <v-card class="note-dialog">
          <div class="note-dialog__header">
            <div class="note-dialog__heading">
              <div class="note-dialog__icon">
                <v-icon
                  icon="mdi-note-text-outline"
                  size="20"
                />
              </div>

              <div>
                <h3>
                  Internal Note
                </h3>

                <span>
                  {{ fullName }}
                </span>
              </div>
            </div>

            <v-btn
              icon="mdi-close"
              variant="text"
              density="comfortable"
              @click="noteDialog = false"
            />
          </div>

          <div class="note-dialog__body">
            {{ internalNote }}
          </div>

          <div class="note-dialog__actions">
            <v-btn
              variant="text"
              @click="noteDialog = false"
            >
              Close
            </v-btn>
          </div>
        </v-card>
      </v-dialog>
    </template>
  </PageShell>
</template>

<script setup lang="ts">
import {
  computed,
  onMounted,
  ref,
} from 'vue'

import {
  useRoute,
} from 'vue-router'

import PageShell
  from '@/components/PageShell.vue'

import EmployeeSummary
  from '@/components/EmployeeSummary.vue'

import AppFormSection
  from '@/components/AppFormSection.vue'

import InfoCard
  from '@/components/InfoCard.vue'

import {
  getEmployeeById,
} from '@/services/employeeService'

import {
  getBankByAccount,
} from '@/utils/employeeValidation'

import {
  getOptionLabel,
} from '@/utils/mapOptions'

import {
  employeeTypes,
  gender,
  jobPositions,
  municipalities,
} from '@/constants'

import {
  EmployeeContactTypeEnum,
} from '@/types/employee'

import type {
  EmployeeDetails,
} from '@/types/employee'

const route = useRoute()

const employeeId = computed(
  () => route.params.id as string,
)

const employee =
  ref<EmployeeDetails | null>(null)

const loading = ref(true)

const activeTab = ref('profile')

const noteDialog = ref(false)

const recentAbsences = [
  {
    id: 1,
    type: 'Sick Leave',
    period: 'Oct 12 - Oct 14',
    duration: '3 Days',
    status: 'sick',
  },
  {
    id: 2,
    type: 'Annual Leave',
    period: 'Aug 01 - Aug 10',
    duration: '7 Days',
    status: 'annual',
  },
]

const fullName = computed(() => {
  if (!employee.value) {
    return ''
  }

  return `${employee.value.firstName} ${employee.value.lastName}`
})

const corporateContact = computed(() => {
  return employee.value?.employeeContacts.find(
    contact =>
      contact.contactType ===
      EmployeeContactTypeEnum.CORPORATE,
  )
})

const personalContact = computed(() => {
  return employee.value?.employeeContacts.find(
    contact =>
      contact.contactType ===
      EmployeeContactTypeEnum.PERSONAL,
  )
})

const genderLabel = computed(() => {
  if (!employee.value) {
    return ''
  }

  return getOptionLabel(
    gender,
    employee.value.gender,
  )
})

const municipalityLabel = computed(() => {
  if (!employee.value) {
    return ''
  }

  return getOptionLabel(
    municipalities,
    employee.value.employeeAddress.municipality,
  )
})

const employeeTypeLabel = computed(() => {
  if (!employee.value) {
    return ''
  }

  return getOptionLabel(
    employeeTypes,
    employee.value.employeeInfo.employeeType,
  )
})

const positionLabel = computed(() => {
  if (!employee.value) {
    return ''
  }

  return getOptionLabel(
    jobPositions,
    employee.value.employeeInfo.position,
  )
})

const bankLabel = computed(() => {
  if (!employee.value) {
    return ''
  }

  return (
    getBankByAccount(
      String(
        employee.value.employeeFinance.bankAccount,
      ),
    )?.description ?? ''
  )
})

const internalNote = computed(() => {
  return (
    employee.value?.employeeReport
      ?.internalNote?.trim()
    ?? ''
  )
})

const hasInternalNote = computed(() => {
  return internalNote.value.length > 0
})

const isLongInternalNote = computed(() => {
  return internalNote.value.length > 120
})

const yearsOfService = computed(() => {
  if (
    !employee.value?.employeeInfo.startDate
  ) {
    return '—'
  }

  const startDate = new Date(
    employee.value.employeeInfo.startDate,
  )

  const endDate =
    employee.value.employeeInfo.endDate
      ? new Date(
          employee.value.employeeInfo.endDate,
        )
      : new Date()

  const millisecondsPerYear =
    1000 * 60 * 60 * 24 * 365.25

  const years =
    (
      endDate.getTime()
      - startDate.getTime()
    ) / millisecondsPerYear

  return `${years.toFixed(1)} Years`
})

onMounted(async () => {
  try {
    employee.value =
      await getEmployeeById(
        employeeId.value,
      )
  } catch (error) {
    console.error(
      'Failed to load employee details:',
      error,
    )
  } finally {
    loading.value = false
  }
})
</script>
<style
  scoped
  src="@/styles/employee-detail.css"
></style>