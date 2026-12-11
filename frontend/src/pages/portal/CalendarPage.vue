<template>
  <PageShell
    eyebrow="Team workspace"
    title="Vacation calendar"
    description="Approved time off within your access scope. Pending edits do not replace approved dates."
    :contained="false"
    ><div class="portal-toolbar">
      <v-text-field
        v-model="month"
        type="month"
        label="Month"
        variant="outlined"
        density="compact"
        hide-details
      /><v-btn variant="outlined" :loading="loading" @click="load"
        >Refresh</v-btn
      >
    </div>
    <v-alert v-if="error" type="error" variant="tonal" class="mb-5">{{
      error
    }}</v-alert>
    <section class="portal-card">
      <div class="calendar-grid">
        <div
          v-for="day in ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun']"
          :key="day"
          class="calendar-label"
        >
          {{ day }}
        </div>
        <div
          v-for="cell in cells"
          :key="cell.key"
          :class="[
            'calendar-cell',
            {
              'calendar-cell--outside': !cell.date,
              'calendar-cell--today': cell.iso === today,
            },
          ]"
        >
          <span class="calendar-date">{{ cell.date }}</span>
          <div
            v-for="entry in cell.entries"
            :key="entry.id"
            class="calendar-entry"
            :title="`${entry.employeeName}: ${entry.fromDate} – ${entry.toDate}`"
          >
            {{ entry.employeeName
            }}<v-icon
              v-if="entry.revisionPending"
              icon="mdi-clock-outline"
              size="12"
            />
          </div>
        </div>
      </div>
      <p v-if="!entries.length && !loading" class="portal-empty">
        No approved vacations in this month.
      </p>
    </section></PageShell
  >
</template>
<script setup lang="ts">
import { computed, onMounted, ref, watch } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import type { CalendarEntry } from "@/services/portalService";
const now = new Date(),
  today = `${now.getFullYear()}-${String(now.getMonth() + 1).padStart(2, "0")}-${String(now.getDate()).padStart(2, "0")}`,
  month = ref(today.slice(0, 7)),
  entries = ref<CalendarEntry[]>([]),
  loading = ref(false),
  error = ref("");
const range = computed(() => {
  const [y, m] = month.value.split("-").map(Number);
  return {
    fromDate: `${month.value}-01`,
    toDate: `${month.value}-${new Date(y!, m!, 0).getDate()}`,
  };
});
const cells = computed(() => {
  const [y, m] = month.value.split("-").map(Number);
  if (!y || !m) return [];
  const offset = (new Date(y, m - 1, 1).getDay() + 6) % 7,
    total = new Date(y, m, 0).getDate();
  return Array.from({ length: Math.ceil((offset + total) / 7) * 7 }, (_, i) => {
    const d = i - offset + 1,
      date = d > 0 && d <= total ? d : null,
      iso = date ? `${month.value}-${String(date).padStart(2, "0")}` : "";
    return {
      key: i,
      date,
      iso,
      entries: date
        ? entries.value.filter((e) => e.fromDate <= iso && e.toDate >= iso)
        : [],
    };
  });
});
let sequence = 0;
async function load() {
  if (!/^\d{4}-\d{2}$/.test(month.value)) return;
  const id = ++sequence;
  loading.value = true;
  error.value = "";
  try {
    const { data } = await api.get<CalendarEntry[]>("/portal/calendar", {
      params: range.value,
    });
    if (id === sequence) entries.value = data;
  } catch (e) {
    if (id === sequence) error.value = errorMessage(e);
  } finally {
    if (id === sequence) loading.value = false;
  }
}
watch(month, load);
onMounted(load);
</script>
<style scoped>
.calendar-grid {
  display: grid;
  grid-template-columns: repeat(7, minmax(100px, 1fr));
  overflow: auto;
}
.calendar-label {
  font-size: 12px;
  color: #78878c;
  padding: 14px;
}
.calendar-cell {
  min-height: 110px;
  border-top: 1px solid var(--app-border-color);
  border-right: 1px solid var(--app-border-color);
  padding: 8px;
  overflow: hidden;
}
.calendar-cell--outside {
  background: rgba(100, 120, 120, 0.035);
}
.calendar-cell--today .calendar-date {
  background: rgb(var(--v-theme-primary));
  color: white;
  border-radius: 50%;
  padding: 4px;
}
.calendar-date {
  font-size: 12px;
}
.calendar-entry {
  font-size: 11px;
  background: rgba(59, 151, 151, 0.12);
  border-left: 2px solid #3b9797;
  padding: 5px;
  margin-top: 6px;
  border-radius: 3px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
</style>
