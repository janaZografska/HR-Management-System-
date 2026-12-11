<template>
  <v-card
    class="app-card dashboard-stat-card"
    :class="{ 'is-clickable': Boolean(to) }"
    :to="to"
    elevation="0"
  >
    <div
      class="stat-icon"
      :style="{
        color: iconColor,
        backgroundColor: iconBackground,
      }"
    >
      <v-icon
        :icon="icon"
        size="26"
      />
    </div>

    <div class="stat-content">
      <template v-if="loading">
        <v-skeleton-loader
          type="text"
          class="stat-skeleton"
        />
      </template>

      <template v-else>
        <p class="stat-title">
          {{ title }}
        </p>

        <p class="stat-value">
          {{ value }}
        </p>

        <p
          v-if="subtitle"
          class="stat-subtitle"
        >
          {{ subtitle }}
        </p>
      </template>
    </div>

    <v-icon
      v-if="to && !loading"
      icon="mdi-chevron-right"
      size="20"
      class="stat-arrow"
    />
  </v-card>
</template>

<script setup lang="ts">
defineOptions({
  name: 'DashboardStatCard',
})

interface Props {
  title: string
  value: number
  subtitle?: string
  icon: string
  iconColor: string
  iconBackground?: string
  to?: string
  loading?: boolean
}

withDefaults(defineProps<Props>(), {
  subtitle: '',
  iconBackground: 'rgba(var(--v-theme-primary), 0.1)',
  to: undefined,
  loading: false,
})
</script>

<style scoped>
.dashboard-stat-card {
  display: grid;
  grid-template-columns: auto minmax(0, 1fr) auto;
  align-items: center;
  gap: 16px;
  width: 100%;
  min-height: 128px;
  padding: 20px 22px;
  transition:
    transform 0.2s ease,
    border-color 0.2s ease,
    box-shadow 0.2s ease;
}

.dashboard-stat-card.is-clickable:hover {
  transform: translateY(-2px);
  border-color: rgba(var(--v-theme-primary), 0.25);
  box-shadow: 0 8px 24px rgba(31, 50, 70, 0.08);
}

.stat-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  width: 58px;
  height: 58px;
  border-radius: 14px;
}

.stat-content {
  min-width: 0;
}

.stat-title {
  margin: 0 0 4px;
  color: rgba(var(--v-theme-on-surface), 0.72);
  font-size: 14px;
  font-weight: 600;
  line-height: 1.3;
}

.stat-value {
  margin: 0;
  color: rgb(var(--v-theme-on-surface));
  font-size: 30px;
  font-weight: 750;
  line-height: 1.1;
}

.stat-subtitle {
  margin: 5px 0 0;
  color: rgba(var(--v-theme-on-surface), 0.52);
  font-size: 12px;
  line-height: 1.35;
}

.stat-arrow {
  color: rgba(var(--v-theme-on-surface), 0.4);
}

.stat-skeleton {
  max-width: 130px;
  background: transparent;
}

@media (max-width: 600px) {
  .dashboard-stat-card {
    min-height: 108px;
    padding: 16px;
  }

  .stat-icon {
    width: 50px;
    height: 50px;
  }

  .stat-value {
    font-size: 26px;
  }
}
</style>