<template>
  <v-dialog
    v-model="dialog"
    max-width="460"
  >
    <v-card class="archive-dialog">
      <v-card-title class="archive-dialog-title">
        Archive Employee?
      </v-card-title>

      <v-card-text class="archive-dialog-content">
        <p class="archive-question">
          Are you sure?
        </p>

        <p class="archive-description">
          This will archive the employee and remove them
          from active records.
        </p>
      </v-card-text>

      <v-card-actions class="archive-dialog-actions">
        <v-spacer />

        <v-btn
          class="archive-no-btn"
          variant="text"
          @click="dialog = false"
        >
          No
        </v-btn>

        <v-btn
          class="archive-confirm-btn"
          variant="flat"
          @click="handleConfirm"
        >
          Yes
        </v-btn>
      </v-card-actions>
    </v-card>
  </v-dialog>
</template>

<script setup lang="ts">
const dialog =
  defineModel<boolean>({
    default: false,
  })

const emit = defineEmits<{
  (event: 'confirm'): void
}>()

const handleConfirm = () => {
  emit('confirm')
}
</script>

<style scoped>
.archive-dialog {
  border-radius: 8px !important;
}

.archive-dialog-title {
  padding: 22px 24px 8px;
  font-size: 18px;
  font-weight: 600;
}

.archive-dialog-content {
  padding: 12px 24px 20px !important;
}

.archive-question {
  margin: 0 0 6px;
  font-size: 15px;
  font-weight: 600;
}

.archive-description {
  margin: 0;
  font-size: 14px;
  line-height: 1.5;
  color: rgba(var(--v-theme-on-surface), 0.65);
}

.archive-dialog-actions {
  padding: 8px 16px 16px;
  gap: 8px;
}

.archive-no-btn,
.archive-confirm-btn {
  border-radius: 6px !important;
}

.archive-confirm-btn {
  min-width: 72px;
  color: #fff !important;
  background-color: var(--app-primary-color) !important;
}
</style>