<template>
  <v-table
    class="app-table"
    :class="{
      'app-table--compact': density === 'compact',
      'app-table--fill': fill,
    }"
    :fixed-header="fixedHeader"
  >
    <slot />
  </v-table>
</template>

<script setup lang="ts">
withDefaults(defineProps<{
  density?: 'regular' | 'compact'
  fixedHeader?: boolean
  fill?: boolean
}>(), {
  density: 'regular',
  fixedHeader: false,
  fill: false,
})
</script>

<style scoped>
.app-table {
  --table-header-height: 54px;
  --table-row-height: 92px;
  --table-header-padding: 0 22px;
  --table-cell-padding: 22px;

  width: 100%;
  background: transparent;
}

.app-table--compact {
  --table-header-height: 46px;
  --table-row-height: 68px;
  --table-header-padding: 0 16px;
  --table-cell-padding: 10px 16px;
}

.app-table--fill {
  height: 100%;
  min-height: 0;
}
.app-table--fill :deep(.v-table__wrapper) {
  height: 100%;
  overflow-y: auto;
}

.app-table :deep(table) {
  width: 100%;
  table-layout: fixed;
}

.app-table.v-table :deep(.v-table__wrapper > table > thead > tr > th) {
  height: var(--table-header-height) !important;
  padding: var(--table-header-padding) !important;
  background: color-mix(
    in srgb,
    rgb(var(--v-theme-primary)) 11%,
    rgb(var(--v-theme-surface)) 89%
  ) !important;
  color: rgb(var(--v-theme-primary)) !important;
  font-size: 11px !important;
  font-weight: 700 !important;
  letter-spacing: 0.05em;
  text-transform: uppercase;
  border-bottom: 1px solid rgba(var(--v-theme-primary), 0.2) !important;
}

.app-table.v-table :deep(.v-table__wrapper > table > tbody > tr > td) {
  height: var(--table-row-height) !important;
  padding: var(--table-cell-padding) !important;
  color: rgba(var(--v-theme-on-surface), 0.82);
  font-size: 14px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.05) !important;
}

.app-table :deep(tbody tr:hover) {
  background: rgba(var(--v-theme-primary), 0.035);
}

.app-table :deep(tbody tr:last-child td) {
  border-bottom: none !important;
}

.app-table.v-table
  :deep(.v-table__wrapper > table > tbody > tr > td:first-child) {
  padding-left: 24px !important;
}

.app-table--compact.app-table.v-table
  :deep(.v-table__wrapper > table > tbody > tr > td:first-child) {
  padding-left: 16px !important;
}
</style>