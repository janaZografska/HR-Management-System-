<template>
  <AppFormSection
    title="Employment"
    icon="mdi-briefcase-outline"
  >
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.employeeType"
          type="select"
          label="Employee Type"
          placeholder="Select employee type"
          :items="employeeTypeOptions"
          icon="mdi-account-group-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.position"
          type="select"
          label="Position"
          placeholder="Select position"
          :items="positionOptions"
          icon="mdi-briefcase-account-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.startDate"
          type="date"
          label="Start Date"
          icon="mdi-calendar-start"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.endDate"
          type="date"
          label="End Date"
          icon="mdi-calendar-end"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.priorExperienceYears"
          type="number"
          label="Years of Experience"
          placeholder="0"
          min="0"
          step="1"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.priorExperienceMonths"
          type="number"
          label="Months of Experience"
          placeholder="0"
          min="0"
          max="11"
          step="1"
        />
      </v-col>
    </v-row>

    <EmployeeFinancialSection
      v-model="form"
      :bank-name="bankName"
    />
  </AppFormSection>
</template>

<script setup lang="ts">
import AppInput from '@/components/AppInput.vue'
import AppFormSection from '@/components/AppFormSection.vue'
import EmployeeFinancialSection from './EmployeeFinancialSection.vue'

import {
  employeeTypes,
  jobPositions,
} from '@/constants'

import {
  mapOptions,
} from '@/utils/mapOptions'

import {
  requiredRule,
} from '@/utils/employeeValidation'

import type {
  EmployeeFormData,
} from '@/types/employee'

const form =
  defineModel<EmployeeFormData>({
    required: true,
  })

defineProps<{
  bankName: string
}>()

const employeeTypeOptions =
  mapOptions(employeeTypes)

const positionOptions =
  mapOptions(jobPositions)
</script>