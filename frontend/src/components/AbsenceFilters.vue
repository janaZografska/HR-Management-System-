<template>
  <div class="absence-filters">
    <v-text-field
      :model-value="search"
      prepend-inner-icon="mdi-magnify"
      placeholder="Search by employee name or employee number..."
      variant="outlined"
      density="comfortable"
      hide-details
      clearable
      class="search-field"
      @update:model-value="updateSearch"
    />

    <v-select
      :model-value="year"
      :items="yearOptions"
      prepend-inner-icon="mdi-calendar-blank-outline"
      variant="outlined"
      density="comfortable"
      hide-details
      class="filter-field year-field"
      @update:model-value="updateYear"
    />

    <v-select
      :model-value="type"
      :items="typeOptions"
      item-title="description"
      item-value="code"
      prepend-inner-icon="mdi-tag-outline"
      variant="outlined"
      density="comfortable"
      hide-details
      class="filter-field type-field"
      @update:model-value="updateType"
    />
  </div>
</template>

<script setup lang="ts">
import { absenceTypes } from '@/constants';

interface Props {
  search: string;
  year: number;
  type: string;
}

defineProps<Props>();

const emit = defineEmits<{
  'update:search': [value: string];
  'update:year': [value: number];
  'update:type': [value: string];
}>();

const yearOptions = Array.from(
  { length: 6 },
  (_, index) => new Date().getFullYear() - index,
);

const typeOptions = [
  {
    code: 'ALL',
    description: 'All Types',
  },
  ...absenceTypes.filter(
    absenceType => absenceType.code !== 'VACATION',
  ),
];

const updateSearch = (
  value: string | null,
) => {
  emit('update:search', value ?? '');
};

const updateYear = (
  value: number,
) => {
  emit('update:year', value);
};

const updateType = (
  value: string,
) => {
  emit('update:type', value);
};
</script>

<style scoped>
.absence-filters {
  width: 100%;

  display: flex;
  align-items: center;

  gap: 16px;

  min-width: 0;
}

.search-field {
  flex: 1 1 auto;
  min-width: 260px;
}

.year-field {
  width: 160px;
  flex: 0 0 160px;
}

.type-field {
  width: 190px;
  flex: 0 0 190px;
}

.search-field :deep(.v-field),
.filter-field :deep(.v-field) {
  height: 44px;
  min-height: 44px !important;

  display: flex;
  align-items: center;

  border-radius: 999px;

  background: rgb(var(--v-theme-surface));
}

.search-field :deep(.v-field__outline),
.filter-field :deep(.v-field__outline) {
  --v-field-border-opacity: 1;
  color: rgba(var(--v-theme-on-surface), 0.14);
}

.search-field
  :deep(.v-field:hover .v-field__outline),
.filter-field
  :deep(.v-field:hover .v-field__outline) {
  color: rgba(var(--v-theme-primary), 0.28);
}

.search-field
  :deep(.v-field--focused .v-field__outline),
.filter-field
  :deep(.v-field--focused .v-field__outline) {
  color: rgb(var(--v-theme-primary));
}

.search-field :deep(.v-field__input),
.filter-field :deep(.v-field__input) {
  font-size: 13px;
  color: rgba(var(--v-theme-on-surface), 0.78);
}

.search-field :deep(input::placeholder) {
  opacity: 0.58;
}

.search-field :deep(.v-field__prepend-inner),
.filter-field :deep(.v-field__prepend-inner),
.filter-field :deep(.v-field__append-inner) {
  align-self: center;
  padding-top: 0;
  color: rgba(var(--v-theme-on-surface), 0.52);
}

@media (max-width: 1100px) {
  .absence-filters {
    flex-wrap: wrap;
  }

  .search-field {
    flex-basis: 100%;
  }

  .year-field,
  .type-field {
    flex: 1 1 0;
    width: auto;
  }
}

@media (max-width: 600px) {
  .absence-filters {
    flex-direction: column;
    align-items: stretch;
  }

  .search-field,
  .year-field,
  .type-field {
    width: 100%;
    min-width: 0;
    flex: none;
  }
}
</style>