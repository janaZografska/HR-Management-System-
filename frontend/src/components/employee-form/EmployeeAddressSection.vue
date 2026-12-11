<template>
  <AppFormSection
    title="Address"
    icon="mdi-map-marker-outline"
  >
    <v-row>
      <v-col cols="12">
        <AppInput
          v-model="form.street"
          label="Address"
          placeholder="Enter street address"
          icon="mdi-home-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="8"
      >
        <AppInput
          v-model="form.municipality"
          type="select"
          label="Municipality"
          placeholder="Select municipality"
          :items="municipalityOptions"
          icon="mdi-city"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="4"
      >
        <AppInput
          v-model="form.postalCode"
          label="Postal Code"
          placeholder="1000"
          icon="mdi-mailbox-outline"
          :rules="[requiredRule]"
        />
      </v-col>
    </v-row>
  </AppFormSection>
</template>

<script setup lang="ts">
import AppInput from '@/components/AppInput.vue'
import AppFormSection from '@/components/AppFormSection.vue'

import {
  municipalities,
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

const municipalityOptions =
  mapOptions(municipalities)
</script>