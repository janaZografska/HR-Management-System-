<template>
  <PageShell
    :eyebrow="review ? 'Team workspace' : 'My workspace'"
    :title="review ? 'Vacation approvals' : 'My vacation requests'"
    :description="
      review
        ? 'Review requests from employees in your approval scope.'
        : 'Plan time off and follow the progress of your requests.'
    "
    :contained="false"
    ><template #actions
      ><v-btn
        v-if="!review && auth.user?.employeeId"
        color="primary"
        prepend-icon="mdi-plus"
        @click="openNew"
        >Request vacation</v-btn
      ><v-btn variant="outlined" :loading="loading" @click="load"
        >Refresh</v-btn
      ></template
    >
    <v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <v-alert v-if="!review" type="info" variant="tonal" class="mb-5"
      >Editing an approved vacation submits a proposal. Your existing approval
      stays effective until the edit is approved.</v-alert
    >
    <div class="portal-toolbar">
      <v-text-field
        v-model="search"
        label="Search requests"
        prepend-inner-icon="mdi-magnify"
        density="compact"
        variant="outlined"
        hide-details
      /><v-select
        v-if="!review"
        v-model="status"
        :items="['ALL', 'PENDING', 'APPROVED', 'DENIED', 'CANCELLED']"
        label="Status"
        density="compact"
        variant="outlined"
        hide-details
      />
    </div>
    <v-table class="portal-table requests-table"
      ><thead>
        <tr>
          <th v-if="review">Employee</th>
          <th>Vacation dates</th>
          <th>Days</th>
          <th>Status</th>
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-if="loading">
          <td :colspan="review ? 5 : 4" class="portal-empty">
            Loading requests…
          </td>
        </tr>
        <tr v-else-if="!filtered.length">
          <td :colspan="review ? 5 : 4" class="portal-empty">
            {{
              review
                ? "No requests are waiting for your review."
                : "No vacation requests match these filters."
            }}
          </td>
        </tr>
        <tr v-for="row in filtered" :key="row.request.id">
          <td v-if="review" data-label="Employee">
            <strong>{{ row.employee.name }}</strong
            ><small>{{
              row.employee.team || row.employee.department || "No team assigned"
            }}</small>
          </td>
          <td data-label="Vacation dates">
            <strong
              >{{ format(row.request.fromDate) }} –
              {{ format(row.request.toDate) }}</strong
            ><small>{{ row.request.decisionNumber }}</small>
            <p v-if="row.request.revisionPending" class="portal-edit-warning">
              Proposed: {{ format(row.request.proposedFromDate) }} –
              {{ format(row.request.proposedToDate) }}<br />Original approval
              remains effective.
            </p>
            <small v-if="row.request.decisionComment"
              >Decision note: {{ row.request.decisionComment }}</small
            >
          </td>
          <td data-label="Working days">
            {{ row.requestedDays
            }}<small v-if="row.request.revisionPending">proposed</small>
          </td>
          <td data-label="Status">
            <v-chip :color="color(row.request)" size="small">{{
              row.request.revisionPending
                ? "EDIT PENDING"
                : row.request.absenceRequestStatus
            }}</v-chip>
          </td>
          <td data-label="Actions">
            <div class="portal-actions">
              <template v-if="review"
                ><v-btn
                  color="primary"
                  size="small"
                  variant="tonal"
                  @click="openDecision(row, true)"
                  >Approve</v-btn
                ><v-btn
                  color="error"
                  size="small"
                  variant="text"
                  @click="openDecision(row, false)"
                  >Deny</v-btn
                ></template
              ><template
                v-else-if="
                  ['PENDING', 'APPROVED'].includes(
                    row.request.absenceRequestStatus,
                  )
                "
                ><v-btn size="small" variant="text" @click="openEdit(row)"
                  >Edit</v-btn
                ><v-btn
                  size="small"
                  color="error"
                  variant="text"
                  @click="cancelRow = row"
                  >Cancel vacation</v-btn
                ></template
              >
            </div>
          </td>
        </tr>
      </tbody></v-table
    >
    <v-dialog v-model="formOpen" max-width="570" :persistent="saving"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6">{{
          editing ? "Edit vacation request" : "Request vacation"
        }}</v-card-title
        ><v-card-text
          ><v-alert
            v-if="editing?.request.absenceRequestStatus === 'APPROVED'"
            type="info"
            variant="tonal"
            class="mb-5"
            >These dates will be proposed for approval. Your current dates stay
            approved in the meantime.</v-alert
          ><v-text-field
            v-model="fromDate"
            label="First day"
            type="date"
            variant="outlined"
          /><v-text-field
            v-model="toDate"
            label="Last day"
            type="date"
            :min="fromDate"
            variant="outlined"
          />
          <p class="portal-muted">
            {{ previewBusy ? "Calculating…" : `${previewDays} working days` }} ·
            Weekends and saved company holidays are excluded.
          </p>
          <v-alert v-if="formError" type="error" variant="tonal" class="mt-4">{{
            formError
          }}</v-alert></v-card-text
        ><v-card-actions class="pa-5"
          ><v-spacer /><v-btn :disabled="saving" @click="formOpen = false"
            >Back</v-btn
          ><v-btn
            color="primary"
            variant="flat"
            :loading="saving"
            :disabled="
              previewBusy || previewDays < 1 || !fromDate || toDate < fromDate
            "
            @click="save"
            >{{ editing ? "Submit changes" : "Submit request" }}</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
    <v-dialog
      :model-value="!!decisionRow"
      max-width="520"
      :persistent="saving"
      @update:model-value="!$event && (decisionRow = null)"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6"
          >{{ approving ? "Approve" : "Deny" }}
          {{
            decisionRow?.request.revisionPending
              ? "proposed edit"
              : "vacation request"
          }}?</v-card-title
        ><v-card-text
          ><p class="mb-4">
            {{ decisionRow?.employee.name }} ·
            {{ decisionRow?.requestedDays }} working days
          </p>
          <v-textarea
            v-model="comment"
            label="Decision note (optional)"
            maxlength="1000"
            counter
            variant="outlined"
            rows="3"
          />
          <p v-if="decisionRow?.request.revisionPending" class="portal-muted">
            {{
              approving
                ? "The original deductions will be replaced with the new calculation."
                : "The proposed dates will be discarded. The original vacation stays approved."
            }}
          </p>
          <v-alert v-if="formError" type="error" variant="tonal">{{
            formError
          }}</v-alert></v-card-text
        ><v-card-actions class="pa-5"
          ><v-spacer /><v-btn :disabled="saving" @click="decisionRow = null"
            >Back</v-btn
          ><v-btn
            :color="approving ? 'primary' : 'error'"
            variant="flat"
            :loading="saving"
            @click="decide"
            >Confirm {{ approving ? "approval" : "denial" }}</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
    <v-dialog
      :model-value="!!cancelRow"
      max-width="480"
      :persistent="saving"
      @update:model-value="!$event && (cancelRow = null)"
      ><v-card
        title="Cancel this vacation?"
        text="This cancels the entire request, including any pending edit, and restores its approved deductions."
        ><v-card-text v-if="formError">{{ formError }}</v-card-text
        ><v-card-actions
          ><v-spacer /><v-btn :disabled="saving" @click="cancelRow = null"
            >Keep vacation</v-btn
          ><v-btn color="error" :loading="saving" @click="cancel"
            >Cancel vacation</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
  </PageShell>
</template>
<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import { useRoute } from "vue-router";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import {
  listRequests,
  type RequestRow,
  type PortalRequest,
} from "@/services/portalService";
import { useAuthStore } from "@/stores/auth";
import { useSnackbarStore } from "@/stores/snackbar";
import { formatIsoDateForDisplay as format } from "@/utils/dateUtils";
const route = useRoute(),
  auth = useAuthStore(),
  snackbar = useSnackbarStore(),
  review = computed(() => route.path === "/approvals");
const rows = ref<RequestRow[]>([]),
  search = ref(""),
  status = ref("ALL"),
  loading = ref(false),
  error = ref(""),
  saving = ref(false),
  formError = ref("");
const filtered = computed(() =>
  rows.value.filter(
    (row) =>
      (status.value === "ALL" ||
        review.value ||
        (status.value === "PENDING" && row.request.revisionPending) ||
        row.request.absenceRequestStatus === status.value) &&
      `${row.employee.name} ${row.request.decisionNumber}`
        .toLowerCase()
        .includes(search.value.toLowerCase()),
  ),
);
async function load() {
  loading.value = true;
  error.value = "";
  try {
    rows.value = await listRequests(review.value);
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
function color(r: PortalRequest) {
  return r.revisionPending || r.absenceRequestStatus === "PENDING"
    ? "warning"
    : r.absenceRequestStatus === "APPROVED"
      ? "success"
      : r.absenceRequestStatus === "DENIED"
        ? "error"
        : "default";
}
const formOpen = ref(false),
  editing = ref<RequestRow | null>(null),
  fromDate = ref(""),
  toDate = ref(""),
  previewDays = ref(0),
  previewBusy = ref(false);
function openNew() {
  editing.value = null;
  fromDate.value = "";
  toDate.value = "";
  formError.value = "";
  formOpen.value = true;
}
function openEdit(row: RequestRow) {
  editing.value = row;
  fromDate.value = row.request.proposedFromDate ?? row.request.fromDate;
  toDate.value = row.request.proposedToDate ?? row.request.toDate;
  formError.value = "";
  formOpen.value = true;
}
watch([fromDate, toDate], async (_v, _o, onCleanup) => {
  previewDays.value = 0;
  previewBusy.value = false;
  if (!fromDate.value || !toDate.value || toDate.value < fromDate.value) return;
  let active = true;
  onCleanup(() => {
    active = false;
  });
  previewBusy.value = true;
  try {
    const { data } = await api.get<{ days: number }>("/portal/preview", {
      params: { fromDate: fromDate.value, toDate: toDate.value },
    });
    if (active) previewDays.value = data.days;
  } catch (e) {
    if (active) formError.value = errorMessage(e);
  } finally {
    if (active) previewBusy.value = false;
  }
});
async function save() {
  saving.value = true;
  formError.value = "";
  try {
    const dates = { fromDate: fromDate.value, toDate: toDate.value };
    if (editing.value)
      await api.put(`/portal/requests/${editing.value.request.id}`, dates);
    else await api.post("/portal/requests", dates);
    formOpen.value = false;
    snackbar.showSuccess("Your request was submitted for approval.");
    await load();
  } catch (e) {
    formError.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
const decisionRow = ref<RequestRow | null>(null),
  approving = ref(true),
  comment = ref(""),
  cancelRow = ref<RequestRow | null>(null);
function openDecision(row: RequestRow, approve: boolean) {
  decisionRow.value = row;
  approving.value = approve;
  comment.value = "";
  formError.value = "";
}
async function decide() {
  if (!decisionRow.value) return;
  saving.value = true;
  formError.value = "";
  try {
    await api.post(
      `/portal/requests/${decisionRow.value.request.id}/${approving.value ? "approve" : "deny"}`,
      { comment: comment.value },
    );
    decisionRow.value = null;
    snackbar.showSuccess("Decision saved.");
    await load();
  } catch (e) {
    formError.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
async function cancel() {
  if (!cancelRow.value) return;
  saving.value = true;
  formError.value = "";
  try {
    await api.delete(`/portal/requests/${cancelRow.value.request.id}`);
    cancelRow.value = null;
    snackbar.showSuccess("Vacation cancelled.");
    await load();
  } catch (e) {
    formError.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
watch(review, () => {
  status.value = "ALL";
  rows.value = [];
  void load();
});
onMounted(load);
</script>

<style scoped>
@media (max-width: 800px) {
  .requests-table :deep(thead) { display: none; }
  .requests-table :deep(table), .requests-table :deep(tbody), .requests-table :deep(tr), .requests-table :deep(td) { display: block; width: 100%; }
  .requests-table :deep(tr) { padding: 14px 0; border-bottom: 1px solid var(--app-border-color); }
  .requests-table.v-table :deep(.v-table__wrapper > table > tbody > tr > td) { height: auto !important; border: 0 !important; padding: 8px 20px !important; }
  .requests-table td[data-label]::before { content: attr(data-label); display: block; font-size: 10px; letter-spacing: .8px; text-transform: uppercase; color: rgba(var(--v-theme-on-surface),.55); margin-bottom: 5px; }
}
</style>
