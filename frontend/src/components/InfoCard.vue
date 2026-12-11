<template>
  <AppFormSection
    :title="title"
    :icon="icon"
  >
    <div class="info-card__body">
      <div
        v-for="(item, index) in items"
        :key="index"
        class="info-item"
        :class="{
          'info-item--full':
            item.fullWidth,
        }"
      >
        <div class="info-item__label">
          {{ item.label }}
        </div>

        <div class="info-item__value">
          <span>
            {{ displayValue(item.value) }}
          </span>

          <v-icon
            v-if="item.verified"
            icon="mdi-check-circle"
            size="15"
            class="verified-icon"
          />
        </div>
      </div>
    </div>
  </AppFormSection>
</template>

<script setup lang="ts">
import AppFormSection
  from '@/components/AppFormSection.vue'

export interface InfoCardItem {
  label: string
  value?: string | number | null
  verified?: boolean
  fullWidth?: boolean
}

defineProps<{
  title: string
  icon?: string
  items: InfoCardItem[]
}>()

const displayValue = (
  value?: string | number | null,
) => {
  if (
    value === null
    || value === undefined
    || value === ''
  ) {
    return '—'
  }

  return value
}
</script>

<style scoped>
.info-card__body {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  column-gap: 48px;
  row-gap: 20px;
  width: 100%;
}

.info-item {
  min-width: 0;
}

.info-item--full {
  grid-column: 1 / -1;
}

.info-item__label {
  margin-bottom: 6px;
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 11px;
  font-weight: 600;
  line-height: 1.4;
  text-transform: uppercase;
  letter-spacing: 0.04em;
}

.info-item__value {
  display: flex;
  align-items: center;
  gap: 6px;
  min-width: 0;
  color: rgba(var(--v-theme-on-surface), 0.9);
  font-size: 14px;
  font-weight: 500;
  line-height: 1.5;
}

.info-item__value span {
  min-width: 0;
  overflow-wrap: anywhere;
}

.verified-icon {
  flex-shrink: 0;
  color: rgb(var(--v-theme-success));
}

@media (max-width: 700px) {
  .info-card__body {
    grid-template-columns: 1fr;
  }

  .info-item--full {
    grid-column: auto;
  }
}
</style>