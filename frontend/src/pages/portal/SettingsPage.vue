<template>
  <PageShell
    eyebrow="Administration"
    title="Company settings"
    description="Configure your organization, accounts, and leave policy."
    :contained="false"
    ><v-tabs v-model="tab" color="primary" class="mb-6"
      ><v-tab value="policy">Leave policy</v-tab
      ><v-tab value="accounts">Accounts</v-tab
      ><v-tab value="organization">Organization</v-tab
      ><v-tab value="holidays">Public holidays</v-tab></v-tabs
    ><v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert
    ><v-progress-linear v-if="loading" indeterminate color="primary" />
    <section
      v-if="tab === 'policy' && settings"
      class="portal-card portal-form"
    >
      <h2 class="mb-6">Leave policy</h2>
      <v-form @submit.prevent="saveSettings"
        ><v-text-field
          v-model="settings.companyName"
          label="Company name"
          variant="outlined"
          maxlength="150"
        /><v-select
          v-model="settings.approvalPolicy"
          :items="policies"
          label="Who can approve vacation?"
          variant="outlined"
        />
        <p class="portal-muted mb-6">
          One decision is sufficient. Nobody can approve their own request.
          Managers can only approve requests from their assigned employees.
        </p>
        <v-row
          ><v-col cols="12" sm="6"
            ><v-text-field
              v-model.number="settings.baseDays"
              label="Base days per year"
              type="number"
              min="0"
              max="366"
              variant="outlined" /></v-col
          ><v-col cols="12" sm="6"
            ><v-text-field
              v-model.number="settings.experienceYears"
              label="Completed years per experience day"
              type="number"
              min="1"
              max="100"
              variant="outlined" /></v-col
          ><v-col cols="6"
            ><v-text-field
              v-model.number="settings.carryoverMonth"
              label="Carryover expiry month"
              type="number"
              min="1"
              max="12"
              variant="outlined" /></v-col
          ><v-col cols="6"
            ><v-text-field
              v-model.number="settings.carryoverDay"
              label="Carryover expiry day"
              type="number"
              min="1"
              max="31"
              variant="outlined" /></v-col></v-row
        ><v-text-field
          v-model="settings.countryCode"
          label="Holiday country code"
          hint="Two uppercase letters, e.g. MK"
          maxlength="2"
          variant="outlined"
        /><v-alert type="info" variant="tonal" class="mb-5"
          >Policy changes apply when entitlements are generated or recalculated.
          Manual annual overrides remain protected. Education contributes one
          day per completed level, up to three.</v-alert
        ><v-btn color="primary" type="submit" :loading="saving"
          >Save policy</v-btn
        ></v-form
      ><v-divider class="my-6" />
      <h2 class="mb-4">Generate annual entitlements</h2>
      <p class="portal-muted mb-4">
        Creates missing plans for active employees without replacing existing
        plans or overrides. Plans are also created automatically when needed.
      </p>
      <div class="portal-toolbar">
        <v-text-field
          v-model.number="planYear"
          label="Year"
          type="number"
          variant="outlined"
          density="compact"
          hide-details
        /><v-btn variant="tonal" :loading="saving" @click="generatePlans"
          >Generate missing plans</v-btn
        >
      </div>
    </section>
    <section v-if="tab === 'accounts'" class="portal-card">
      <div class="portal-section-heading">
        <div>
          <h2>User accounts</h2>
          <p class="portal-muted">
            Everyone is an employee. Roles add responsibilities.
          </p>
        </div>
        <v-btn color="primary" prepend-icon="mdi-plus" @click="openAccount()"
          >Create account</v-btn
        >
      </div>
      <v-table class="portal-table"
        ><thead>
          <tr>
            <th>Username</th>
            <th>Employee</th>
            <th>Roles</th>
            <th>Status</th>
            <th>Actions</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="account in accounts" :key="account.id">
            <td>{{ account.username }}</td>
            <td>
              {{
                employees.find((e) => e.id === account.employeeId)?.name ||
                "Not linked"
              }}
            </td>
            <td>
              <v-chip
                v-for="role in account.roles"
                :key="role"
                size="small"
                class="ma-1"
                >{{ role === "GENERAL" ? "Employee" : role }}</v-chip
              >
            </td>
            <td>{{ account.status }}</td>
            <td>
              <v-btn size="small" variant="text" @click="openAccount(account)"
                >Edit</v-btn
              ><v-btn
                v-if="
                  account.id !== auth.user?.id && account.status === 'ACTIVE'
                "
                size="small"
                color="error"
                variant="text"
                @click="disableTarget = account"
                >Disable</v-btn
              >
            </td>
          </tr>
          <tr v-if="!accounts.length">
            <td colspan="5" class="portal-empty">No accounts found.</td>
          </tr>
        </tbody></v-table
      >
    </section>
    <section v-if="tab === 'organization'" class="portal-card">
      <h2 class="mb-3">Teams and approval assignments</h2>
      <p class="portal-muted mb-6">
        Assign each employee to a department, team, and designated manager. Team
        and department names are configurable.
      </p>
      <v-table class="portal-table"
        ><thead>
          <tr>
            <th>Employee</th>
            <th>Department</th>
            <th>Team</th>
            <th>Designated approver</th>
            <th />
          </tr>
        </thead>
        <tbody>
          <tr v-for="employee in employees" :key="employee.id">
            <td>{{ employee.name }}</td>
            <td>{{ employee.department || "—" }}</td>
            <td>{{ employee.team || "—" }}</td>
            <td>
              {{
                employees.find((e) => e.id === employee.approverId)?.name ||
                "Not assigned"
              }}
            </td>
            <td>
              <v-btn
                variant="text"
                size="small"
                @click="openOrganization(employee)"
                >Edit</v-btn
              >
            </td>
          </tr>
        </tbody></v-table
      >
    </section>
    <section v-if="tab === 'holidays'" class="portal-card">
      <div class="portal-section-heading">
        <div>
          <h2>Public holidays</h2>
          <p class="portal-muted">
            Vacation calculations exclude saved holidays for
            {{ settings?.countryCode }}.
          </p>
        </div>
        <v-btn color="primary" @click="holidayOpen = true">Add holiday</v-btn>
      </div>
      <div class="portal-toolbar">
        <v-text-field
          v-model.number="holidayYear"
          label="Year"
          type="number"
          variant="outlined"
          density="compact"
          hide-details
        /><v-btn @click="loadHolidays">Load holidays</v-btn
        ><v-btn variant="tonal" :loading="saving" @click="syncHolidays"
          >Import national public holidays</v-btn
        >
      </div>
      <v-table class="portal-table"
        ><thead>
          <tr>
            <th>Date</th>
            <th>Holiday</th>
            <th>Source</th>
            <th />
          </tr>
        </thead>
        <tbody>
          <tr v-for="h in holidays" :key="h.uuid">
            <td>{{ h.date }}</td>
            <td>{{ h.name }}</td>
            <td>{{ h.source }}</td>
            <td>
              <v-btn
                v-if="h.source === 'MANUAL'"
                color="error"
                size="small"
                variant="text"
                @click="removeHoliday(h.uuid)"
                >Remove</v-btn
              >
            </td>
          </tr>
          <tr v-if="!holidays.length">
            <td colspan="4" class="portal-empty">
              No holidays saved for this year. Add your company’s non-working
              holidays.
            </td>
          </tr>
        </tbody></v-table
      >
    </section>
    <v-dialog v-model="accountOpen" max-width="580" :persistent="saving"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6">{{
          editingAccount ? "Edit account" : "Create account"
        }}</v-card-title
        ><v-card-text
          ><v-text-field
            v-model="accountForm.username"
            label="Username"
            autocomplete="off"
            variant="outlined"
          /><v-select
            v-model="accountForm.employeeId"
            :items="availableEmployees"
            item-title="name"
            item-value="id"
            label="Employee"
            variant="outlined"
          /><v-select
            v-model="accountForm.roles"
            :items="roles"
            label="Roles"
            multiple
            chips
            variant="outlined"
          /><v-text-field
            v-model="accountForm.password"
            :label="
              editingAccount
                ? 'New password (leave blank to keep)'
                : 'Initial password'
            "
            type="password"
            autocomplete="new-password"
            hint="At least 12 characters"
            persistent-hint
            variant="outlined"
          /><v-alert v-if="dialogError" type="error" variant="tonal">{{
            dialogError
          }}</v-alert></v-card-text
        ><v-card-actions class="pa-5"
          ><v-spacer /><v-btn :disabled="saving" @click="accountOpen = false"
            >Cancel</v-btn
          ><v-btn
            color="primary"
            variant="flat"
            :loading="saving"
            :disabled="
              !accountForm.username.trim() ||
              !accountForm.employeeId ||
              !accountForm.roles.length ||
              (!editingAccount && accountForm.password.length < 12) ||
              (!!accountForm.password && accountForm.password.length < 12)
            "
            @click="saveAccount"
            >Save account</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
    <v-dialog v-model="organizationOpen" max-width="580" :persistent="saving"
      ><v-card rounded="xl"
        ><v-card-title class="pa-6">{{ editingEmployee?.name }}</v-card-title
        ><v-card-text
          ><v-text-field
            v-model="organizationForm.department"
            label="Department"
            variant="outlined"
            maxlength="120"
          /><v-text-field
            v-model="organizationForm.team"
            label="Team"
            variant="outlined"
            maxlength="120"
          /><v-select
            v-model="organizationForm.approverId"
            :items="managerEmployees"
            item-title="name"
            item-value="id"
            label="Designated approver"
            clearable
            variant="outlined"
            hint="Only employees with an active manager role can be assigned."
            persistent-hint
          /><v-alert v-if="dialogError" type="error" variant="tonal">{{
            dialogError
          }}</v-alert></v-card-text
        ><v-card-actions class="pa-5"
          ><v-spacer /><v-btn
            :disabled="saving"
            @click="organizationOpen = false"
            >Cancel</v-btn
          ><v-btn
            color="primary"
            variant="flat"
            :loading="saving"
            @click="saveOrganization"
            >Save assignment</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
    <v-dialog v-model="holidayOpen" max-width="480" :persistent="saving"
      ><v-card title="Add public holiday"
        ><v-card-text
          ><v-text-field
            v-model="holidayName"
            label="Holiday name"
            variant="outlined"
            maxlength="200"
          /><v-text-field
            v-model="holidayDate"
            type="date"
            label="Date"
            variant="outlined"
          /><v-alert v-if="dialogError" type="error" variant="tonal">{{
            dialogError
          }}</v-alert></v-card-text
        ><v-card-actions
          ><v-spacer /><v-btn @click="holidayOpen = false">Cancel</v-btn
          ><v-btn
            color="primary"
            :loading="saving"
            :disabled="!holidayName.trim() || !holidayDate"
            @click="addHoliday"
            >Save holiday</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
    <v-dialog
      :model-value="!!disableTarget"
      max-width="440"
      @update:model-value="!$event && (disableTarget = null)"
      ><v-card
        title="Disable this account?"
        :text="`${disableTarget?.username} will no longer be able to sign in.`"
        ><v-card-actions
          ><v-spacer /><v-btn @click="disableTarget = null">Keep active</v-btn
          ><v-btn color="error" :loading="saving" @click="disableAccount"
            >Disable account</v-btn
          ></v-card-actions
        ></v-card
      ></v-dialog
    >
  </PageShell>
</template>
<script setup lang="ts">
import { computed, onMounted, reactive, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import {
  getSettings,
  listEmployees,
  roles,
  type Account,
  type CompanySettings,
  type EmployeeSummary,
} from "@/services/portalService";
import { useAuthStore, type Role } from "@/stores/auth";
import { useSnackbarStore } from "@/stores/snackbar";
const auth = useAuthStore(),
  snackbar = useSnackbarStore(),
  tab = ref("policy"),
  settings = ref<CompanySettings | null>(null),
  accounts = ref<Account[]>([]),
  employees = ref<EmployeeSummary[]>([]),
  loading = ref(false),
  saving = ref(false),
  error = ref(""),
  dialogError = ref("");
const policies = [
  { title: "Assigned manager or HR (one decision)", value: "MANAGER_OR_HR" },
  { title: "HR only", value: "HR_ONLY" },
  { title: "Assigned manager only", value: "MANAGER_ONLY" },
];
async function load() {
  loading.value = true;
  error.value = "";
  try {
    const [p, a, e] = await Promise.all([
      getSettings(),
      api.get<Account[]>("/portal/accounts"),
      listEmployees(),
    ]);
    settings.value = p;
    accounts.value = a.data;
    employees.value = e;
    await loadHolidays();
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function perform(action: () => Promise<void>, dialog = false) {
  saving.value = true;
  dialogError.value = "";
  error.value = "";
  try {
    await action();
    snackbar.showSuccess("Changes saved.");
  } catch (e) {
    if (dialog) dialogError.value = errorMessage(e);
    else error.value = errorMessage(e);
  } finally {
    saving.value = false;
  }
}
async function saveSettings() {
  await perform(async () => {
    settings.value = (
      await api.put<CompanySettings>("/portal/settings", settings.value)
    ).data;
  });
}
const planYear = ref(new Date().getFullYear());
async function generatePlans() {
  await perform(async () => {
    await api.post("/portal/plans/generate", null, {
      params: { year: planYear.value },
    });
  });
}
const editingAccount = ref<Account | null>(null),
  accountOpen = ref(false),
  accountForm = reactive({
    username: "",
    password: "",
    employeeId: null as string | null,
    roles: ["GENERAL"] as Role[],
  });
const availableEmployees = computed(() =>
  employees.value.filter(
    (e) => !e.userId || e.userId === editingAccount.value?.id,
  ),
);
function openAccount(account?: Account) {
  editingAccount.value = account ?? null;
  Object.assign(accountForm, {
    username: account?.username ?? "",
    password: "",
    employeeId: account?.employeeId ?? null,
    roles: account ? [...account.roles] : ["GENERAL"],
  });
  dialogError.value = "";
  accountOpen.value = true;
}
async function saveAccount() {
  await perform(async () => {
    const body = { ...accountForm, password: accountForm.password || null };
    if (editingAccount.value)
      await api.put(`/portal/accounts/${editingAccount.value.id}`, body);
    else await api.post("/portal/accounts", body);
    accountOpen.value = false;
    await load();
    await auth.load();
  }, true);
}
const disableTarget = ref<Account | null>(null);
async function disableAccount() {
  if (!disableTarget.value) return;
  await perform(async () => {
    await api.delete(`/portal/accounts/${disableTarget.value!.id}`);
    disableTarget.value = null;
    await load();
  });
}
const editingEmployee = ref<EmployeeSummary | null>(null),
  organizationOpen = ref(false),
  organizationForm = reactive({
    department: "",
    team: "",
    approverId: null as string | null,
  });
const managerEmployees = computed(() =>
  employees.value.filter(
    (e) =>
      e.id !== editingEmployee.value?.id &&
      accounts.value.some(
        (a) =>
          a.employeeId === e.id &&
          a.status === "ACTIVE" &&
          a.roles.includes("MANAGER"),
      ),
  ),
);
function openOrganization(e: EmployeeSummary) {
  editingEmployee.value = e;
  Object.assign(organizationForm, {
    department: e.department ?? "",
    team: e.team ?? "",
    approverId: e.approverId,
  });
  dialogError.value = "";
  organizationOpen.value = true;
}
async function saveOrganization() {
  await perform(async () => {
    await api.put(
      `/portal/employees/${editingEmployee.value!.id}/organization`,
      organizationForm,
    );
    organizationOpen.value = false;
    await load();
  }, true);
}
interface Holiday {
  uuid: string;
  name: string;
  date: string;
  source: string;
}
const holidays = ref<Holiday[]>([]),
  holidayYear = ref(new Date().getFullYear()),
  holidayOpen = ref(false),
  holidayName = ref(""),
  holidayDate = ref("");
async function loadHolidays() {
  try {
    holidays.value = (
      await api.get<Holiday[]>("/portal/holidays", {
        params: { year: holidayYear.value },
      })
    ).data;
  } catch (e) {
    error.value = errorMessage(e);
  }
}
async function syncHolidays() {
  await perform(async () => {
    await api.post("/portal/holidays/sync", null, {
      params: { year: holidayYear.value },
    });
    await loadHolidays();
  });
}
async function addHoliday() {
  await perform(async () => {
    await api.post("/portal/holidays", {
      name: holidayName.value,
      date: holidayDate.value,
    });
    holidayOpen.value = false;
    holidayName.value = "";
    holidayDate.value = "";
    await loadHolidays();
  }, true);
}
async function removeHoliday(id: string) {
  await perform(async () => {
    await api.delete(`/portal/holidays/${id}`);
    await loadHolidays();
  });
}
onMounted(load);
</script>
