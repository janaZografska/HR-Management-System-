<template>
  <AppFormSection
    title="Personal & Identification"
    icon="mdi-account-card-outline"
  >
    <EmployeeProfilePhoto
      v-model="profilePhoto"
      :employee-id="employeeId"
    />

    <v-divider class="profile-photo__divider" />

    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.personalId"
          label="Personnel Number"
          placeholder="Enter personnel number"
          icon="mdi-badge-account-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.identificationNumber"
          label="Identification Number"
          placeholder="Enter identification number"
          icon="mdi-card-account-details-outline"
          inputmode="numeric"
          maxlength="100"
          :rules="[requiredRule]"
          @update:model-value="emit('embg-change')"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.firstName"
          label="First Name"
          placeholder="Enter first name"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.lastName"
          label="Last Name"
          placeholder="Enter last name"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <AppInput
          v-model="form.nationality"
          label="Nationality"
          placeholder="Enter nationality"
          icon="mdi-flag-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <AppInput
          v-model="form.dateOfBirth"
          label="Date of Birth"
          icon="mdi-calendar-outline"
          type="date"
          :rules="[requiredRule]"
          hint="May also be derived from a supported identification number"
          persistent-hint
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <v-select v-model="form.gender" :items="genderOptions" label="Gender" variant="outlined" :rules="[requiredRule]" />
      </v-col>
    </v-row>
  </AppFormSection>
</template>

<script setup lang="ts">
import AppInput from '@/components/AppInput.vue'
import {EmployeeGenderEnum} from '@/types/employee'
const genderOptions=Object.values(EmployeeGenderEnum).map(value=>({title:value.charAt(0)+value.slice(1).toLowerCase(),value}))
import AppFormSection from '@/components/AppFormSection.vue'
import EmployeeProfilePhoto from '@/components/EmployeeProfilePhoto.vue'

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

const profilePhoto =
  defineModel<File | null>(
    'profilePhoto',
    {
      default: null,
    },
  )

defineProps<{
  genderText: string
  employeeId?: string
}>()

const emit = defineEmits<{
  (event: 'embg-change'): void
}>()
</script>

<style scoped>
.profile-photo__divider {
  margin: 24px 0;
}
</style>