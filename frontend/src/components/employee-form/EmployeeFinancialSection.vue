<template>
  <v-divider class="section-divider" />

  <div class="section-header">
    <v-icon
      icon="mdi-bank-outline"
      color="primary"
      size="18"
    />

    <span>Financial</span>
  </div>

  <v-row>
    <v-col cols="12">
      <AppInput
        v-model="form.bankAccount"
        label="Bank Account Number"
        placeholder="Enter bank account number"
        icon="mdi-credit-card-outline"
        inputmode="numeric"
        :rules="[requiredRule, bankAccountRule]"
      />
    </v-col>

    <v-col cols="12">
      <AppInput
        :model-value="bankName"
        label="Bank"
        placeholder="Automatically derived from account number"
        icon="mdi-bank"
        readonly
        hide-details
      />
    </v-col>
  </v-row>
</template>

<script setup lang="ts">
import AppInput from '@/components/AppInput.vue'

import {
  bankAccountRule,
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
</script>

<style scoped>
.section-header {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 16px;
  font-size: 14px;
  font-weight: 600;
  color: rgb(var(--v-theme-on-surface));
}

.section-divider {
  margin: 24px 0;
}
</style>