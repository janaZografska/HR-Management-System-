<template>
  <div class="pagination">
    <span class="pagination__info">
      Showing {{ startItem }} to {{ endItem }} of {{ totalItems }} {{ itemLabel }}
    </span>

    <div class="pagination__controls">
      <button
        class="pagination__square pagination__arrow"
        :disabled="currentPage === 1"
        @click="$emit('update:currentPage', currentPage - 1)"
      >
        <v-icon
          icon="mdi-chevron-left"
          size="18"
        />
      </button>

      <button
        v-for="(page, index) in visiblePages"
        :key="`${page}-${index}`"
        class="pagination__square"
        :class="{ 'is-active': page === currentPage, 'is-ellipsis': page === '...' }"
        :disabled="page === '...'"
        @click="typeof page === 'number' && $emit('update:currentPage', page)"
      >
        {{ page }}
      </button>
      <button
        class="pagination__square pagination__arrow"
        :disabled="totalPages === 0 || currentPage >= totalPages"
        @click="$emit('update:currentPage', currentPage + 1)"
      >
        <v-icon
          icon="mdi-chevron-right"
          size="18"
        />
      </button>
    </div>

    <div class="pagination__size-wrapper">
      <span class="pagination__size-label">Rows per page:</span>
      <v-select
        :model-value="pageSize"
        :items="pageSizeOptions"
        variant="outlined"
        density="compact"
        hide-details
        class="pagination__size"
        @update:model-value="$emit('update:pageSize', $event)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

defineOptions({
  name: 'AppPagination'
})

const props = withDefaults(defineProps<{
  currentPage: number
  totalPages: number
  totalItems: number
  pageSize: number
  itemLabel?: string
    pageSizeOptions?: number[]
}>(), {
    itemLabel: 'records',
    pageSizeOptions: () => [10, 25, 50],
})

defineEmits<{
    'update:currentPage': [page: number]
    'update:pageSize': [size: number]
}>()

const startItem = computed(() =>
  props.totalItems === 0 ? 0 : (props.currentPage - 1) * props.pageSize + 1
)

const endItem = computed(() =>
  Math.min(props.currentPage * props.pageSize, props.totalItems)
)
const visiblePages = computed(() => {
  const total = props.totalPages
  const current = props.currentPage
  const pages: (number | string)[] = []

  if (total <= 5) {
    for (let i = 1; i <= total; i++) pages.push(i)
    return pages
  }

  pages.push(1)
  if (current > 3) pages.push('...')

  const start = Math.max(2, current - 1)
  const end = Math.min(total - 1, current + 1)
  for (let i = start; i <= end; i++) pages.push(i)

  if (current < total - 2) pages.push('...')
  pages.push(total)

  return pages
})
</script>

<style scoped>
.pagination {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 20px;
}

.pagination__info {
  font-size: 13px;
  color: rgba(var(--v-theme-on-surface), 0.6);
}

.pagination__controls {
  display: flex;
  align-items: center;
  gap: 6px;
}

.pagination__square {
  min-width: 30px;
  height: 30px;
  padding: 0 6px;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.15);
  background: rgb(var(--v-theme-surface));
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  color: rgba(var(--v-theme-on-surface), 0.7);
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background 0.15s ease, color 0.15s ease, border-color 0.15s ease;
}

.pagination__square:hover:not(:disabled):not(.is-active) {
  border-color: rgb(var(--v-theme-primary));
  color: rgb(var(--v-theme-primary));
}

.pagination__square.is-active {
  background: rgb(var(--v-theme-primary));
  border-color: rgb(var(--v-theme-primary));
  color: white;
}

.pagination__square.is-ellipsis {
  border: none;
  background: transparent;
  cursor: default;
}

.pagination__square:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.pagination__size-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
}

.pagination__size-label {
  font-size: 13px;
  color: rgba(var(--v-theme-on-surface), 0.6);
  white-space: nowrap;
}

.pagination__size {
  max-width: 90px;
}

.pagination__size :deep(.v-field) {
  border-radius: 6px;
}
</style>