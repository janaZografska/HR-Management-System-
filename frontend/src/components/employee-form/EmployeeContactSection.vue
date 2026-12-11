<template>
  <AppFormSection
    title="Contact Information"
    icon="mdi-phone-outline"
  >
    <v-row>
      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.corporateEmail"
          label="Corporate Email"
          placeholder="employee@company.com"
          type="email"
          icon="mdi-email-outline"
          :rules="[requiredRule, emailRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.privateEmail"
          label="Private Email"
          placeholder="Enter private email"
          type="email"
          icon="mdi-email-lock-outline"
          :rules="[requiredRule, emailRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.corporatePhone"
          label="Corporate Phone Number"
          placeholder="+389 ..."
          type="tel"
          icon="mdi-phone-outline"
          :rules="[requiredRule]"
        />
      </v-col>

      <v-col
        cols="12"
        md="6"
      >
        <AppInput
          v-model="form.privatePhone"
          label="Private Phone Number"
          placeholder="+389 ..."
          type="tel"
          icon="mdi-cellphone"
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
  emailRule,
  requiredRule,
} from '@/utils/employeeValidation'

import type {
  EmployeeFormData,
} from '@/types/employee'

const form =
  defineModel<EmployeeFormData>({
    required: true,
  })
</script>