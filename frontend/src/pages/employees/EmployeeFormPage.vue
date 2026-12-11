<template>
  <PageShell
    :eyebrow="
      isEditMode
        ? 'Employees / Edit Employee'
        : 'Employees / New Employee'
    "
    :title="
      isEditMode
        ? 'Edit Employee'
        : 'New Employee'
    "
    :description="
      isEditMode
        ? 'Update employee information.'
        : 'Create a new employee record.'
    "
  >
    <template #actions>
      <v-btn
        variant="elevated"
        elevation="2"
        to="/employees"
      >
        Cancel
      </v-btn>

      <v-btn
        v-if="isEditMode"
        color="delete"
        type="button"
        @click="archiveDialog = true"
      >
        Archive
      </v-btn>

      <v-btn
        color="primary"
        type="button"
        @click="handleSave"
      >
        {{ isEditMode ? 'Save Changes' : 'Save Employee' }}
      </v-btn>
    </template>

    <v-form
      id="employee-form"
      ref="employeeForm"
      validate-on="submit"
      @submit.prevent="handleSave"
    >
      <div class="employee-form-layout">
        <div class="employee-form-layout__main">
          <EmployeePersonalSection
            v-model="form"
            v-model:profile-photo="profilePhoto"
            :gender-text="genderText"
            :employee-id="employeeId"
            @embg-change="handleEmbgChange"
          />

          <EmployeeContactSection
            v-model="form"
          />

          <EmployeeAddressSection
            v-model="form"
          />
        </div>

      
        <div class="employee-form-layout__sidebar">
          <EmployeeEmploymentSection
            v-model="form"
            :bank-name="bankName"
          />

          <EmployeeEducationSection
            v-model="form"
          />

          <EmployeeNotesSection
            v-model="form"
          />
        </div>
      </div>
    </v-form>

    <EmployeeArchiveDialog
      v-model="archiveDialog"
      @confirm="handleArchive"
    />
  </PageShell>
</template>
<script setup lang="ts">

import PageShell from '@/components/PageShell.vue'
import {saveProfilePhoto} from '@/services/photoService'

import EmployeePersonalSection
  from '@/components/employee-form/EmployeePersonalSection.vue'

import EmployeeContactSection
  from '@/components/employee-form/EmployeeContactSection.vue'

import EmployeeAddressSection
  from '@/components/employee-form/EmployeeAddressSection.vue'

import EmployeeEmploymentSection
  from '@/components/employee-form/EmployeeEmploymentSection.vue'

import EmployeeNotesSection
  from '@/components/employee-form/EmployeeNotesSection.vue'

import EmployeeArchiveDialog
  from '@/components/employee-form/EmployeeArchiveDialog.vue'


import { computed,onMounted, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'

import { gender } from '@/constants'

import { 
  createEmployee,
  getEmployeeById,
  updateEmployee,
deleteEmployee} from '@/services/employeeService'

import type {
  EmployeeDetails,
  EmployeeFormData,
} from '@/types/employee'

import {
  createEmptyEmployeeForm,
  mapEmployeeToForm,
  mapFormToCreateRequest,
  mapFormToUpdateRequest,

} from '@/utils/employeeMapper'

import {
  getBankByAccount,
} from '@/utils/employeeValidation'

import {
  deriveDataFromEmbg,
} from '@/utils/employeeEmbg'

import { useSnackbarStore } from '@/stores/snackbar'

import EmployeeEducationSection
  from '@/components/employee-form/EmployeeEducationSection.vue'

const router = useRouter()
const route = useRoute()
const snackbar = useSnackbarStore()

const employeeId = computed(() => route.params.id as string | undefined)
const isEditMode = computed(() => !!employeeId.value)

const employeeForm = ref()
const profilePhoto = ref<File | null>(null)

const loadedEmployee = ref<EmployeeDetails | null>(null)
const archiveDialog = ref(false)

const form = ref<EmployeeFormData>(
  createEmptyEmployeeForm(),
)

const handleArchive = async () => {
  if (!employeeId.value) {
    return
  }

  try {
    await deleteEmployee(employeeId.value)
    snackbar.showSuccess(
      'Employee archived successfully.',
    )
    archiveDialog.value = false
    await router.push('/employees')
  } catch (error) {
    console.error(
      'Failed to archive employee:',
      error,
    )
    
    archiveDialog.value = false

    snackbar.showError(
      'Failed to archive employee. Please try again.',
    )
  }
}

const handleEmbgChange = () => {
  const data = deriveDataFromEmbg(
    form.value.identificationNumber,
  )

  if (!data) {
    return
  }

  form.value.dateOfBirth = data.dateOfBirth
  form.value.gender = data.gender
}

const genderText = computed(() => {
  return (
    gender.find(
      (item) =>
        item.code === form.value.gender,
    )?.description ?? ''
  )
})

const bankName = computed(() => {
  return (
    getBankByAccount(
      form.value.bankAccount,
    )?.description ?? ''
  )
})

const handleSave = async () => {
  if (!employeeForm.value) {
    return
  }

  const { valid } =
    await employeeForm.value.validate()

  if (!valid) {
    return
  }

  try {
    if (
      isEditMode.value
      && employeeId.value
    ) {
      if (!loadedEmployee.value) {
        return
      }

      const payload =
        mapFormToUpdateRequest(
          form.value,
          loadedEmployee.value,
        )

      if (!payload) {
        return
      }
      await updateEmployee(
        employeeId.value,
        payload,
      )
      try{await saveProfilePhoto(employeeId.value,profilePhoto.value)}catch{snackbar.showWarning('Employee saved, but the photo could not be uploaded.')}
      snackbar.showSuccess(
        'Employee updated successfully.',
      )

      await router.push('/employees')
      return
    }

    const payload = mapFormToCreateRequest(form.value)

    if (!payload) {
      return
    }

    const created=await createEmployee(payload)
    try{await saveProfilePhoto(created.id,profilePhoto.value)}catch{snackbar.showWarning('Employee created, but the photo could not be uploaded.')}
    snackbar.showSuccess(
  'Employee created successfully.',
)
    await router.push('/employees')
  } catch (error) {
    console.error(
      isEditMode.value
        ? 'Failed to update employee:'
        : 'Failed to create employee:',
      error,
    )
     snackbar.showError(
    isEditMode.value
      ? 'Failed to update employee. Please try again.'
      : 'Failed to create employee. Please try again.',
  )
  }
}

onMounted(async () => {
  if (
    !isEditMode.value
    || !employeeId.value
  ) {
    return
  }

  try {
   const employee = await getEmployeeById(
      employeeId.value,
    )

    loadedEmployee.value = employee

    form.value = mapEmployeeToForm(employee)
  } catch (error) {
    console.error(
      'Failed to load employee:',
      error,
    )
  }
})
</script>

<style
  scoped
  src="@/styles/employee-form.css"
></style>