<template>
  <div class="employee-filters">
    <div class="search-section">
      <v-text-field
        :model-value="search"
        prepend-inner-icon="mdi-magnify"
        placeholder="Find by name or personnel number..."
        variant="outlined"
        density="comfortable"
        hide-details
        clearable
        class="search-field"
        @update:model-value="updateSearch"
      />

      <v-btn
        prepend-icon="mdi-filter-variant"
        variant="tonal"
        color="grey-darken-1"
        height="44"
        class="advanced-button"
        @click="emit('advanced')"
      >
        Toggle active
      </v-btn>
    </div>

    <div class="status-toggle">
      <button
        class="status-toggle__btn"
        :class="{ 'is-active': status === 'ALL' }"
        @click="updateStatus('ALL')"
      >
        All
      </button>

      <button
        class="status-toggle__btn"
        :class="{ 'is-active': status === EmployeeStatusEnum.ACTIVE }"
        @click="updateStatus(EmployeeStatusEnum.ACTIVE)"
      >
        Active
      </button>

      <button
        class="status-toggle__btn"
        :class="{ 'is-active': status === EmployeeStatusEnum.ARCHIVED }"
        @click="updateStatus(EmployeeStatusEnum.ARCHIVED)"
      >
        Inactive
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { EmployeeStatusEnum, type EmployeeStatusFilter } from '@/types/employee';

interface Props {
  search: string;
  status: EmployeeStatusFilter;
  totalCount?: number;
}

withDefaults(defineProps<Props>(), {
  totalCount: undefined,
});

const emit = defineEmits<{
  'update:search': [value: string];
  'update:status': [value: EmployeeStatusFilter];
  advanced: [];
}>();

const updateSearch = (value: string | null) => {
  emit('update:search', value ?? '');
};

const updateStatus = (value: EmployeeStatusFilter) => {
  emit('update:status', value);
};
</script>

<style scoped>
.employee-filters {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 20px;
}
.search-section {
  display: flex;
  align-items: center;
  gap: 12px;
  flex: 1;
  max-width: 620px;
  flex-direction: row;
}

.search-field {
  flex: 1;
  max-width: 460px;
  height: 44px;
}

.search-field :deep(.v-field) {
  height: 44px;
  min-height: 44px !important;
  border-radius: 24px;
  background: rgb(var(--v-theme-surface));
  display: flex;
  align-items: center;
}

.search-field :deep(.v-field__outline) {
  --v-field-border-opacity: 1;
  color: rgba(var(--v-theme-on-surface), 0.15);
}

.search-field :deep(.v-field--focused .v-field__outline) {
  color: rgb(var(--v-theme-primary));
}

.search-field :deep(input::placeholder) {
  opacity: 0.6;
  font-size: 14px;
}

.search-field :deep(.v-field__prepend-inner) {
  opacity: 0.55;
  padding-top: 0;
  align-self: center;
}

.advanced-button {
  height: 44px !important;
  padding: 0 16px !important;
  min-width: 120px !important;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.15) !important;
  background: rgb(var(--v-theme-surface)) !important;
  border-radius: 24px !important;
  box-shadow: none !important;
  text-transform: none !important;
  opacity: 1 !important;
}

.advanced-button :deep(.v-btn__content) {
  font-size: 14px;
  font-weight: 500;
  color: rgba(var(--v-theme-on-surface), 0.65);
  letter-spacing: normal;
}

.advanced-button :deep(.v-icon) {
  color: rgba(var(--v-theme-on-surface), 0.55);
}

.status-toggle {
  display: flex;
  gap: 4px;
  padding: 4px;
  margin-left: auto;
  background: rgba(var(--v-theme-on-surface), 0.08);
  border-radius: 24px;
}

.status-toggle__btn {
  border: none;
  background: transparent;
  padding: 8px 18px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: rgba(var(--v-theme-on-surface), 0.65);
  cursor: pointer;
  transition: background 0.15s ease, color 0.15s ease;
}

.status-toggle__btn:hover {
  color: rgba(var(--v-theme-on-surface), 0.9);
}

.status-toggle__btn.is-active {
  background: rgb(var(--v-theme-surface));
  color: rgb(var(--v-theme-primary));
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

@media (max-width: 960px) {
  .employee-filters {
    align-items: stretch;
    flex-direction: column;
  }

  .search-section {
    max-width: none;
  }

  .status-toggle {
    align-self: flex-start;
  }
}

@media (max-width: 600px) {
  .search-section {
    align-items: stretch;
    flex-direction: column;
  }

  .advanced-button {
    width: 100%;
  }

  .status-toggle {
    display: flex;
    width: 100%;
  }

  .status-toggle__btn {
    flex: 1;
  }
}
</style>