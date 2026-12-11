<template>
  <PageShell
    eyebrow="HR management"
    title="Reports & history"
    description="Vacation activity and a record of administrative changes."
    :contained="false"
    ><template #actions
      ><v-btn variant="outlined" :disabled="!report" @click="exportCsv"
        >Export vacation CSV</v-btn
      ></template
    >
    <div class="portal-toolbar">
      <v-text-field
        v-model.number="year"
        type="number"
        label="Year"
        variant="outlined"
        density="compact"
        hide-details
      /><v-btn color="primary" :loading="loading" @click="load"
        >Load report</v-btn
      >
    </div>
    <v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <div v-if="report" class="portal-stats">
      <div class="portal-card portal-stat">
        <span>Total employees</span><strong>{{ report.totalEmployees }}</strong
        ><small>{{ report.activeEmployees }} active employees</small>
      </div>
      <div class="portal-card portal-stat">
        <span>Vacation requests</span
        ><strong>{{ report.requests.length }}</strong
        ><small>Periods overlapping {{ year }}</small>
      </div>
      <div class="portal-card portal-stat">
        <span>Awaiting review</span
        ><strong>{{
          report.requests.filter((r) =>
            ["PENDING", "EDIT_PENDING"].includes(r.status),
          ).length
        }}</strong
        ><small>New requests and proposed edits</small>
      </div>
    </div>
    <section v-if="report" class="portal-card mb-6">
      <h2 class="mb-5">Vacation requests</h2>
      <v-table class="portal-table"
        ><thead>
          <tr>
            <th>Employee</th>
            <th>Reference</th>
            <th>Period</th>
            <th>Allocated days</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="r in report.requests" :key="r.reference">
            <td>{{ r.employeeName }}</td>
            <td>{{ r.reference }}</td>
            <td>{{ r.fromDate }} – {{ r.toDate }}</td>
            <td>{{ r.days }}</td>
            <td>{{ r.status }}</td>
          </tr>
          <tr v-if="!report.requests.length">
            <td colspan="5" class="portal-empty">No requests in this year.</td>
          </tr>
        </tbody></v-table
      >
    </section>
    <section class="portal-card">
      <h2 class="mb-3">Audit history</h2>
      <p class="portal-muted mb-5">
        Latest 200 recorded changes. Original and proposed vacation dates are
        retained in the history.
      </p>
      <v-text-field
        v-model="search"
        label="Search history"
        variant="outlined"
        density="compact"
        class="mb-4"
      /><v-table class="portal-table"
        ><thead>
          <tr>
            <th>When</th>
            <th>Who</th>
            <th>Action</th>
            <th>Details</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="a in filtered" :key="a.id">
            <td>{{ new Date(a.occurredAt).toLocaleString() }}</td>
            <td>{{ a.actor }}</td>
            <td>{{ a.action.replaceAll("_", " ") }}</td>
            <td style="max-width: 480px; white-space: normal">
              {{ a.details }}
            </td>
          </tr>
          <tr v-if="!filtered.length">
            <td colspan="4" class="portal-empty">No recorded changes match.</td>
          </tr>
        </tbody></v-table
      >
    </section></PageShell
  >
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import type { Audit } from "@/services/portalService";
import { downloadCsv } from "@/utils/download";
interface Report {
  totalEmployees: number;
  activeEmployees: number;
  requests: {
    employeeName: string;
    reference: string;
    fromDate: string;
    toDate: string;
    days: number;
    status: string;
  }[];
}
const year = ref(new Date().getFullYear()),
  loading = ref(false),
  error = ref(""),
  report = ref<Report | null>(null),
  history = ref<Audit[]>([]),
  search = ref("");
const filtered = computed(() =>
  history.value.filter((a) =>
    `${a.actor} ${a.action} ${a.details}`
      .toLowerCase()
      .includes(search.value.toLowerCase()),
  ),
);
async function load() {
  loading.value = true;
  error.value = "";
  try {
    const [r, a] = await Promise.all([
      api.get<Report>("/portal/reports", { params: { year: year.value } }),
      api.get<Audit[]>("/portal/audit"),
    ]);
    report.value = r.data;
    history.value = a.data;
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
function exportCsv() {
  if (!report.value) return;
  downloadCsv(
    [
      ["Employee", "Reference", "From", "To", "Allocated days", "Status"],
      ...report.value.requests.map((r) => [
        r.employeeName,
        r.reference,
        r.fromDate,
        r.toDate,
        r.days,
        r.status,
      ]),
    ],
    `vacation-report-${year.value}.csv`,
  );
}
onMounted(load);
</script>
