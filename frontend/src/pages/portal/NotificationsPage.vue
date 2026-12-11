<template>
  <PageShell
    eyebrow="My workspace"
    title="Notifications"
    description="Request updates and decisions."
    :contained="false"
    ><template #actions
      ><v-btn variant="outlined" @click="markRead">Mark all read</v-btn
      ><v-btn :loading="loading" @click="load">Refresh</v-btn></template
    ><v-alert v-if="error" type="error" variant="tonal">{{ error }}</v-alert>
    <section class="portal-card">
      <p v-if="!notices.length" class="portal-empty">You’re all caught up.</p>
      <div v-for="n in notices" :key="n.id" class="portal-notice">
        <v-icon
          :icon="n.read ? 'mdi-bell-outline' : 'mdi-bell-badge-outline'"
          color="primary"
        />
        <div>
          {{ n.message
          }}<small>{{ new Date(n.occurredAt).toLocaleString() }}</small>
        </div>
      </div>
    </section></PageShell
  >
</template>
<script setup lang="ts">
import { onMounted, ref } from "vue";
import PageShell from "@/components/PageShell.vue";
import api, { errorMessage } from "@/api/axios";
import type { Notice } from "@/services/portalService";
const notices = ref<Notice[]>([]),
  loading = ref(false),
  error = ref("");
async function load() {
  loading.value = true;
  try {
    notices.value = (await api.get<Notice[]>("/portal/notifications")).data;
  } catch (e) {
    error.value = errorMessage(e);
  } finally {
    loading.value = false;
  }
}
async function markRead() {
  try {
    await api.post("/portal/notifications/read");
    await load();
  } catch (e) {
    error.value = errorMessage(e);
  }
}
onMounted(load);
</script>
