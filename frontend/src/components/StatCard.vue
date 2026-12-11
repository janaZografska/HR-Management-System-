<script setup lang="ts">
interface Props {
  label: string;
  value: string | number;
  icon?: string;
  trend?: string;
  trendType?: 'positive' | 'warning' | 'neutral';
  accentColor?: string;
}

withDefaults(defineProps<Props>(), {
  trendType: 'neutral',
  accentColor: 'blue',
});
</script>

<template>
  <div class="stat-card" :class="`stat-card--${accentColor}`">
    <div class="stat-card__header">
      <span class="stat-card__label">{{ label }}</span>
    </div>

    <div class="stat-card__value">{{ value }}</div>

    <div class="stat-card__footer">
      <span
        v-if="trend"
        class="stat-card__trend"
        :class="`stat-card__trend--${trendType}`"
      >
        {{ trend }}
      </span>

      <div v-if="icon" class="stat-card__icon-wrapper">
        <v-icon :icon="icon" size="20" class="stat-card__icon" />
      </div>
    </div>
  </div>
</template>

<style scoped>
.stat-card {
  position: relative;
  background: rgb(var(--v-theme-surface)) !important;  border-radius: 12px;
  padding: 20px 24px;
  border: none;
  box-shadow: 0 3px 3px rgba(0, 0, 0, 0.06), 0 3px 2px rgba(0, 0, 0, 0.04);
  flex: 1;
  min-width: 220px;
  transition: box-shadow 0.2s ease;
}

.stat-card:hover {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

.stat-card__label {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.03em;
  text-transform: uppercase;
}

.stat-card__value {
  font-size: 32px;
  font-weight: 700;
  margin-top: 12px;
}

.stat-card__footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-top: 10px;
}

.stat-card__trend {
  font-size: 13px;
  color: #6b7280;
}

.stat-card--red .stat-card__label {
  color: #dc2626;
}

.stat-card--orange .stat-card__label {
  color: #ea580c;
}

.stat-card--blue .stat-card__label {
  color: #2563eb;
}

.stat-card__icon-wrapper {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border-radius: 10px;
  flex-shrink: 0;
}

.stat-card--red .stat-card__icon-wrapper {
  background: rgba(220, 38, 38, 0.1);
}

.stat-card--orange .stat-card__icon-wrapper {
  background: rgba(234, 88, 12, 0.1);
}

.stat-card--blue .stat-card__icon-wrapper {
  background: rgba(37, 99, 235, 0.1);
}

.stat-card--red .stat-card__icon {
  color: #dc2626;
}

.stat-card--orange .stat-card__icon {
  color: #ea580c;
}

.stat-card--blue .stat-card__icon {
  color: #2563eb;
}
</style>