<template>
  <v-card
    variant="outlined"
    class="form-section"
  >
    <div class="form-section__header">
      <div class="form-section__header-main">
        <v-icon
          v-if="icon"
          :icon="icon"
          size="19"
          color="primary"
        />

        <span>
          {{ title }}
        </span>
      </div>

      <div
        v-if="$slots.actions"
        class="form-section__header-actions"
      >
        <slot name="actions" />
      </div>
    </div>

    <div class="form-section__content">
      <slot />
    </div>
  </v-card>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  icon?: string
}>()
</script>

<style scoped>
.form-section {
  border-radius: 12px;
  border-color: rgba(var(--v-theme-on-surface), 0.12);
  background: rgb(var(--v-theme-surface));
}

.form-section__header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  padding: 18px 20px 0;
  font-size: 14px;
  font-weight: 600;
  color: rgba(var(--v-theme-on-surface), 0.9);
}

.form-section__header-main {
  display: flex;
  align-items: center;
  gap: 8px;
}

.form-section__header-actions {
  display: flex;
  align-items: center;
}

.form-section__content {
  padding: 20px;
}
</style>