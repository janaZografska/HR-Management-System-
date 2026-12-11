<template>
  <PageShell
    eyebrow="My workspace"
    title="My profile"
    description="Your personal and employment information."
    :contained="false"
    ><v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <div v-if="profile" class="portal-grid">
      <section class="portal-card">
        <h2 class="mb-6">{{ profile.firstName }} {{ profile.lastName }}</h2>
        <dl class="portal-definition">
          <div v-for="field in fields" :key="field.label">
            <dt>{{ field.label }}</dt>
            <dd>{{ field.value || "—" }}</dd>
          </div>
        </dl>
        <p class="portal-muted mt-6">
          Contact HR if any of your personal or employment details need to be
          corrected.
        </p>
      </section>
      <section class="portal-card">
        <h2 class="mb-6">Education</h2>
        <p class="portal-muted mb-4">
          Each completed degree level contributes one extra vacation day, up to
          three.
        </p>
        <div v-for="level in degrees" :key="level.name" class="portal-list-row">
          <span>{{ level.name }}</span
          ><v-chip
            :color="level.completed ? 'success' : 'default'"
            size="small"
            >{{
              level.completed ? "Completed · +1 day" : "Not recorded"
            }}</v-chip
          >
        </div>
      </section>
    </div>
    <section class="portal-card portal-form mt-6">
      <h2 class="mb-6">Change password</h2>
      <v-form @submit.prevent="changePassword"
        ><v-text-field
          v-model="currentPassword"
          label="Current password"
          type="password"
          autocomplete="current-password"
          variant="outlined"
        /><v-text-field
          v-model="newPassword"
          label="New password"
          type="password"
          autocomplete="new-password"
          hint="At least 12 characters"
          persistent-hint
          variant="outlined"
        /><v-btn
          color="primary"
          type="submit"
          :loading="saving"
          :disabled="!currentPassword || newPassword.length < 12"
          >Update password</v-btn
        ></v-form
      >
    </section></PageShell
  >
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import type { EmployeeDetails } from "@/types/employee";
import { useSnackbarStore } from "@/stores/snackbar";
const profile = ref<EmployeeDetails | null>(null),
  error = ref(""),
  currentPassword = ref(""),
  newPassword = ref(""),
  saving = ref(false),
  snackbar = useSnackbarStore();
const fields = computed(() => {
  const p = profile.value;
  if (!p) return [];
  return [
    { label: "Employee number", value: String(p.employeeNumber) },
    { label: "Nationality", value: p.nationality },
    { label: "Date of birth", value: p.employeeInfo.dateOfBirth },
    { label: "Employment type", value: p.employeeInfo.employeeType },
    { label: "Start date", value: p.employeeInfo.startDate },
    { label: "Position", value: p.employeeInfo.position },
    {
      label: "Address",
      value: `${p.employeeAddress.street}, ${p.employeeAddress.municipality}`,
    },
    { label: "Bank account", value: String(p.employeeFinance.bankAccount) },
    ...p.employeeContacts.map((c) => ({
      label: `${c.contactType === "CORPORATE" ? "Work" : "Personal"} contact`,
      value: `${c.email} · ${c.phoneNumber}`,
    })),
  ];
});
const degrees = computed(() => [
  {
    name: "Bachelor’s",
    completed: profile.value?.employeeInfo.bachelorCompleted,
  },
  { name: "Master’s", completed: profile.value?.employeeInfo.masterCompleted },
  { name: "PhD", completed: profile.value?.employeeInfo.phdCompleted },
]);
async function changePassword() {
  saving.value = true;
  try {
    await api.put("/portal/password", {
      currentPassword: currentPassword.value,
      newPassword: newPassword.value,
    });
    currentPassword.value = "";
    newPassword.value = "";
    snackbar.showSuccess("Password updated.");
  } catch (e) {
    snackbar.showError(errorMessage(e));
  } finally {
    saving.value = false;
  }
}
onMounted(async () => {
  try {
    profile.value = (await api.get<EmployeeDetails>("/portal/profile")).data;
  } catch (e) {
    error.value = errorMessage(e);
  }
});
</script>
