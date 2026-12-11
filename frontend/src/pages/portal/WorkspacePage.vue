<template>
  <PageShell
    eyebrow="Your workspace"
    :title="`Hello, ${auth.user?.name?.split(' ')[0] || auth.user?.username}`"
    description="Your time off and updates, together."
    :contained="false"
  >
    <v-alert
      v-if="!auth.user?.employeeId"
      type="info"
      variant="tonal"
      class="mb-6"
      >Link your account to an employee in Settings → Accounts to activate your
      personal workspace.<v-btn
        v-if="auth.isAdmin"
        to="/settings/company"
        variant="text"
        >Open settings</v-btn
      ></v-alert
    >
    <v-alert v-if="error" type="error" variant="tonal" class="mb-5"
      >{{ error }}<v-btn variant="text" @click="load">Retry</v-btn></v-alert
    >
    <div class="portal-stats">
      <div
        v-for="stat in stats"
        :key="stat.label"
        class="portal-card portal-stat"
      >
        <span>{{ stat.label }}</span
        ><strong>{{ loading ? "—" : stat.value }}</strong
        ><small>{{ stat.hint }}</small>
      </div>
    </div>
    <p v-if="balance" class="portal-muted mb-5">
      {{
        balance.currentYear.manualOverride
          ? `Administrator override: ${balance.currentYear.maxDays} days. ${balance.currentYear.adjustmentReason || ""}`
          : `Annual entitlement: ${balance.currentYear.baseDays ?? "—"} base + ${balance.currentYear.educationBonus ?? 0} education + ${balance.currentYear.experienceBonus ?? 0} experience days.`
      }}
    </p>
    <div class="portal-grid">
      <section class="portal-card">
        <div class="portal-section-heading">
          <h2>My vacation requests</h2>
          <v-btn color="primary" to="/my/requests" variant="tonal"
            >Manage requests</v-btn
          >
        </div>
        <p v-if="!requests.length" class="portal-empty">
          Your vacation requests will appear here.
        </p>
        <div
          v-for="row in requests.slice(0, 5)"
          :key="row.request.id"
          class="portal-list-row"
        >
          <div>
            <strong
              >{{ format(row.request.fromDate) }} –
              {{ format(row.request.toDate) }}</strong
            ><small>{{ row.request.decisionNumber }}</small>
          </div>
          <v-chip
            size="small"
            :color="
              row.request.revisionPending
                ? 'warning'
                : row.request.absenceRequestStatus === 'APPROVED'
                  ? 'success'
                  : 'primary'
            "
            >{{
              row.request.revisionPending
                ? "Edit awaiting approval"
                : row.request.absenceRequestStatus
            }}</v-chip
          >
        </div>
      </section>
      <section class="portal-card">
        <div class="portal-section-heading">
          <h2>Latest updates</h2>
          <v-btn to="/notifications" variant="text">View all</v-btn>
        </div>
        <p v-if="!notices.length" class="portal-empty">You’re all caught up.</p>
        <div
          v-for="notice in notices.slice(0, 5)"
          :key="notice.id"
          class="portal-notice"
        >
          <v-icon icon="mdi-bell-outline" color="primary" />
          <div>
            {{ notice.message
            }}<small>{{ new Date(notice.occurredAt).toLocaleString() }}</small>
          </div>
        </div>
      </section>
    </div>
    <section v-if="auth.canReview" class="portal-card mt-6">
      <div class="portal-section-heading">
        <div>
          <h2>Ready to review</h2>
          <p class="portal-muted">
            {{ pending }} requests are waiting for your decision.
          </p>
        </div>
        <v-btn color="primary" to="/approvals">Open approvals</v-btn>
      </div>
    </section>
  </PageShell>
</template>
<script setup lang="ts">
import { computed, onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import { useAuthStore } from "@/stores/auth";
import {
  listRequests,
  type RequestRow,
  type Notice,
} from "@/services/portalService";
import type { VacationBalance } from "@/types/vacation";
import { formatIsoDateForDisplay as format } from "@/utils/dateUtils";
const auth = useAuthStore(),
  requests = ref<RequestRow[]>([]),
  notices = ref<Notice[]>([]),
  balance = ref<VacationBalance | null>(null),
  pending = ref(0),
  loading = ref(false),
  error = ref("");
const stats = computed(() => [
  {
    label: "Available days",
    value: balance.value?.totalAvailableDays ?? "—",
    hint: "Current entitlement + valid carryover",
  },
  {
    label: "Approved days",
    value: balance.value?.currentYear.usedDays ?? "—",
    hint: "Allocated from this year’s entitlement",
  },
  {
    label: "Awaiting a decision",
    value: requests.value.filter(
      (r) =>
        r.request.absenceRequestStatus === "PENDING" ||
        r.request.revisionPending,
    ).length,
    hint: "Your requests and proposed edits",
  },
]);
async function load() {
  loading.value = true;
  error.value = "";
  try {
    const jobs: Promise<void>[] = [
      api.get<Notice[]>("/portal/notifications").then((r) => {
        notices.value = r.data;
      }),
    ];
    if (auth.user?.employeeId) {
      jobs.push(
        listRequests().then((r) => {
          requests.value = r;
        }),
        api.get<VacationBalance>("/portal/balance").then((r) => {
          balance.value = r.data;
        }),
      );
    }
    if (auth.canReview)
      jobs.push(
        listRequests(true).then((r) => {
          pending.value = r.length;
        }),
      );
    await Promise.all(jobs);
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
onMounted(load);
</script>
