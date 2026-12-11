<template>
  <PageShell
    eyebrow="Home / Absences"
    title="Absences"
    description="Manage all employee absences."
  >
    <template #actions>
      <v-btn
        color="primary"
        prepend-icon="mdi-plus"
        to="/absences/new"
      >
        Create Absence
      </v-btn>
    </template>

    <div class="placeholder-content">
      List of Absences.
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import PageShell from '@/components/PageShell.vue'
</script>

<style scoped>
.placeholder-content {
  color: rgba(var(--v-theme-on-surface), 0.65);
}
</style>