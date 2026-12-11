<template>
  <PageShell
    eyebrow="HR / Agreements"
    :title="id ? 'Edit agreement' : 'New agreement'"
    description="Agreements are visible only to the employee, HR, and administrators."
    :contained="false"
    ><template #actions
      ><v-btn to="/contracts" variant="outlined"
        >Back to agreements</v-btn
      ></template
    ><v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert
    ><v-form class="portal-card portal-form" @submit.prevent="save"
      ><v-select
        v-model="form.employeeId"
        :items="employees"
        item-title="name"
        item-value="id"
        label="Employee"
        variant="outlined"
      /><v-text-field
        v-model="form.title"
        label="Agreement title"
        variant="outlined"
        maxlength="200"
      /><v-row
        ><v-col cols="8"
          ><v-text-field
            v-model.number="form.salary"
            label="Salary amount"
            type="number"
            min="0"
            step="0.01"
            variant="outlined" /></v-col
        ><v-col cols="4"
          ><v-text-field
            v-model="form.currency"
            label="Currency"
            maxlength="3"
            variant="outlined" /></v-col
        ><v-col cols="6"
          ><v-text-field
            v-model="form.startDate"
            type="date"
            label="Start date"
            variant="outlined" /></v-col
        ><v-col cols="6"
          ><v-text-field
            v-model="form.endDate"
            type="date"
            label="End date (optional)"
            :min="form.startDate"
            variant="outlined" /></v-col></v-row
      ><v-select
        v-model="templateId"
        :items="templates"
        item-title="name"
        item-value="id"
        label="Use a document template (optional)"
        clearable
        variant="outlined"
      /><v-textarea
        v-model="form.content"
        label="Agreement text"
        variant="outlined"
        rows="12"
        maxlength="50000"
        counter
      /><v-btn
        color="primary"
        type="submit"
        :loading="saving"
        :disabled="
          !form.employeeId ||
          !form.title.trim() ||
          !form.startDate ||
          !form.content.trim() ||
          form.salary < 0 ||
          !/^[A-Z]{3}$/.test(form.currency)
        "
        >Save agreement</v-btn
      ></v-form
    ></PageShell
  >
</template>
<script setup lang="ts">
import { computed, onMounted, reactive, ref, watch } from "vue";
import { useRoute, useRouter } from "vue-router";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import { listEmployees, type EmployeeSummary } from "@/services/portalService";
import { useSnackbarStore } from "@/stores/snackbar";
const route = useRoute(),
  router = useRouter(),
  snackbar = useSnackbarStore(),
  id = computed(() =>
    typeof route.params.id === "string" ? route.params.id : null,
  ),
  employees = ref<EmployeeSummary[]>([]),
  templates = ref<{ id: string; name: string; content: string }[]>([]),
  templateId = ref<string | null>(null),
  error = ref(""),
  saving = ref(false);
const form = reactive({
  employeeId: "",
  title: "Employment agreement",
  salary: 0,
  currency: "MKD",
  startDate: "",
  endDate: "",
  content: "",
});
watch(templateId, (id) => {
  const template = templates.value.find((t) => t.id === id);
  if (template) form.content = template.content;
});
async function save() {
  saving.value = true;
  error.value = "";
  try {
    const body = { ...form, endDate: form.endDate || null };
    if (id.value) await api.put(`/portal/agreements/${id.value}`, body);
    else await api.post("/portal/agreements", body);
    snackbar.showSuccess("Agreement saved.");
    await router.push("/contracts");
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
onMounted(async () => {
  try {
    const [e, t] = await Promise.all([
      listEmployees(),
      api.get<typeof templates.value>("/portal/templates"),
    ]);
    employees.value = e;
    templates.value = t.data;
    if (id.value) {
      const { data } = await api.get<typeof form>(
        `/portal/agreements/${id.value}`,
      );
      Object.assign(form, data, { endDate: data.endDate ?? "" });
    }
  } catch (e) {
    error.value = errorMessage(e);
  }
});
</script>
