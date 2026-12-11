<template>
  <PageShell
    eyebrow="Documents"
    :title="auth.isHr ? 'Employee agreements' : 'My agreements'"
    description="Employment agreements and confidential salary information."
    :contained="false"
    ><template #actions
      ><v-btn
        v-if="auth.isHr"
        color="primary"
        to="/contracts/new"
        prepend-icon="mdi-plus"
        >New agreement</v-btn
      ><v-btn :loading="loading" @click="load">Refresh</v-btn></template
    ><v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <div class="portal-toolbar">
      <v-text-field
        v-model="search"
        label="Search agreements"
        variant="outlined"
        density="compact"
        hide-details
      />
    </div>
    <v-table class="portal-table"
      ><thead>
        <tr>
          <th v-if="auth.isHr">Employee</th>
          <th>Agreement</th>
          <th>Salary</th>
          <th>Period</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="a in filtered" :key="a.id">
          <td v-if="auth.isHr">{{ a.employeeName }}</td>
          <td>
            <strong>{{ a.title }}</strong>
          </td>
          <td>
            {{
              Number(a.salary).toLocaleString(undefined, {
                minimumFractionDigits: 2,
              })
            }}
            {{ a.currency }}
          </td>
          <td>
            {{ a.startDate }}<small>{{ a.endDate || "Ongoing" }}</small>
          </td>
          <td>
            <div class="portal-actions">
              <v-btn variant="text" size="small" @click="selected = a"
                >View</v-btn
              ><v-btn
                v-if="auth.isHr"
                variant="text"
                size="small"
                :to="`/contracts/${a.id}`"
                >Edit</v-btn
              ><v-btn variant="text" size="small" @click="download(a)"
                >Download</v-btn
              >
            </div>
          </td>
        </tr>
        <tr v-if="!filtered.length">
          <td :colspan="auth.isHr ? 5 : 4" class="portal-empty">
            {{ loading ? "Loading agreements…" : "No agreements found." }}
          </td>
        </tr>
      </tbody></v-table
    ><v-dialog
      :model-value="!!selected"
      max-width="760"
      @update:model-value="!$event && (selected = null)"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6">{{ selected?.title }}</v-card-title
        ><v-card-text v-if="selected"
          ><p class="mb-4">
            {{ selected.employeeName }} · {{ selected.salary }}
            {{ selected.currency }}<br />{{ selected.startDate }} –
            {{ selected.endDate || "Ongoing" }}
          </p>
          <p style="white-space: pre-wrap; line-height: 1.8">
            {{ renderedContent }}
          </p></v-card-text
        ><v-card-actions
          ><v-spacer /><v-btn @click="selected = null">Close</v-btn
          ><v-btn v-if="selected" color="primary" @click="download(selected)"
            >Download document</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    ></PageShell
  >
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import { useAuthStore } from "@/stores/auth";
import { downloadBlob } from "@/utils/download";
interface Agreement {
  id: string;
  employeeId: string;
  employeeName: string;
  title: string;
  salary: number;
  currency: string;
  startDate: string;
  endDate: string | null;
  content: string;
}
const auth = useAuthStore(),
  items = ref<Agreement[]>([]),
  search = ref(""),
  loading = ref(false),
  error = ref(""),
  selected = ref<Agreement | null>(null);
const filtered = computed(() =>
  items.value.filter((a) =>
    `${a.title} ${a.employeeName}`
      .toLowerCase()
      .includes(search.value.toLowerCase()),
  ),
);
const renderedContent = computed(() => {
  const a = selected.value;
  return a
    ? a.content
        .replaceAll("{{employeeName}}", a.employeeName)
        .replaceAll("{{salary}}", String(a.salary))
        .replaceAll("{{currency}}", a.currency)
        .replaceAll("{{startDate}}", a.startDate)
    : "";
});
async function load() {
  loading.value = true;
  try {
    items.value = (await api.get<Agreement[]>("/portal/agreements")).data;
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function download(a: Agreement) {
  try {
    const { data } = await api.get<Blob>(
      `/portal/agreements/${a.id}/document`,
      { responseType: "blob" },
    );
    downloadBlob(data, `agreement-${a.id}.txt`);
  } catch (e) {
    error.value = errorMessage(e);
  }
}
onMounted(load);
</script>
