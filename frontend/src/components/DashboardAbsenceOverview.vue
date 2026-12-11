<template>
  <section class="app-card absence-overview-card">
    <div class="overview-header">
      <div class="overview-heading">
        <v-icon
          icon="mdi-chart-bar"
          size="22"
          color="primary"
        />

        <h2 class="overview-title">
          Absence overview
        </h2>
      </div>

      <span class="overview-period">
        This month
      </span>
    </div>

    <div
      v-if="loading"
      class="overview-loading"
    >
      <v-skeleton-loader
        type="heading, text, text"
        class="overview-skeleton"
      />
    </div>

    <div
      v-else
      class="overview-content"
    >
      <div class="overview-total">
        <strong>{{ overview.total }}</strong>
        <span>Total absences</span>
      </div>

      <div
        class="overview-bar"
        :class="{ 'is-empty': overview.total === 0 }"
      >
        <template v-if="overview.total > 0">
          <div
            v-for="category in categoriesWithPercentage"
            :key="category.label"
            class="overview-bar__segment"
            :style="{
              width: `${category.percentage}%`,
              backgroundColor: category.color,
            }"
          />
        </template>
      </div>

      <div class="overview-categories">
        <div
          v-for="category in overview.categories"
          :key="category.label"
          class="overview-category"
        >
          <div class="category-label">
            <span
              class="category-dot"
              :style="{ backgroundColor: category.color }"
            />

            <span>{{ category.label }}</span>
          </div>

          <strong class="category-value">
            {{ category.value }}
          </strong>
        </div>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import type {
  DashboardAbsenceOverview as DashboardAbsenceOverviewData,
} from '@/types/dashboard'

defineOptions({
  name: 'DashboardAbsenceOverview',
})

interface Props {
  overview: DashboardAbsenceOverviewData
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  loading: false,
})

const categoriesWithPercentage = computed(() => {
  if (props.overview.total === 0) {
    return props.overview.categories.map(category => ({
      ...category,
      percentage: 0,
    }))
  }

  return props.overview.categories.map(category => ({
    ...category,
    percentage:
      (category.value / props.overview.total) * 100,
  }))
})
</script>

<style scoped>
.absence-overview-card {
  width: 100%;
  overflow: hidden;
}
.overview-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 62px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.08);
}

.overview-heading {
  display: flex;
  align-items: center;
  gap: 8px;
}

.overview-title {
  margin: 0;
  color: rgb(var(--v-theme-on-surface));
  font-size: 17px;
  font-weight: 700;
}

.overview-period {
  padding: 6px 12px;
  border: 1px solid rgba(var(--v-theme-on-surface), 0.12);
  border-radius: 8px;
  color: rgba(var(--v-theme-on-surface), 0.65);
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.overview-content {
  padding: 18px 20px 20px;
}

.overview-total {
  display: flex;
  align-items: baseline;
  gap: 10px;
  margin-bottom: 12px;
}

.overview-total strong {
  color: rgb(var(--v-theme-on-surface));
  font-size: 30px;
  font-weight: 750;
  line-height: 1;
}

.overview-total span {
  color: rgba(var(--v-theme-on-surface), 0.58);
  font-size: 13px;
}

.overview-bar {
  display: flex;
  width: 100%;
  height: 16px;
  overflow: hidden;
  border-radius: 999px;
  background: rgba(var(--v-theme-on-surface), 0.06);
}

.overview-bar.is-empty {
  background: rgba(var(--v-theme-on-surface), 0.08);
}

.overview-bar__segment {
  min-width: 0;
  height: 100%;
  border-right: 2px solid rgb(var(--v-theme-surface));
  transition: width 0.3s ease;
}

.overview-bar__segment:last-child {
  border-right: 0;
}

.overview-categories {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-top: 14px;
}

.overview-category {
  min-width: 0;
}

.category-label {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(var(--v-theme-on-surface), 0.58);
  font-size: 12px;
}

.category-label span:last-child {
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.category-dot {
  flex-shrink: 0;
  width: 10px;
  height: 10px;
  border-radius: 50%;
}

.category-value {
  display: block;
  margin-top: 4px;
  padding-left: 18px;
  color: rgb(var(--v-theme-on-surface));
  font-size: 18px;
  font-weight: 700;
}

.overview-loading {
  min-height: 160px;
  padding: 18px 20px;
}

.overview-skeleton {
  background: transparent;
}

@media (max-width: 600px) {
  .overview-header,
  .overview-content {
    padding-inline: 16px;
  }

  .overview-categories {
    grid-template-columns: 1fr;
    gap: 12px;
  }

  .overview-category {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .category-value {
    margin-top: 0;
    padding-left: 0;
  }
}
</style>