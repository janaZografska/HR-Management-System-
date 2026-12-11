<template>
  <section class="app-card request-list-card">
    <div class="request-list-header">
      <div class="request-list-heading">
        <v-icon
          :icon="icon"
          size="22"
          color="primary"
        />

        <h2 class="request-list-title">
          {{ title }}
        </h2>
      </div>

      <router-link
        :to="to"
        class="request-list-link"
      >
        {{ linkText }}

        <v-icon
          icon="mdi-arrow-right"
          size="17"
        />
      </router-link>
    </div>

    <div
      v-if="loading"
      class="request-list-loading"
    >
      <div
        v-for="index in 3"
        :key="index"
        class="request-skeleton-row"
      >
        <v-skeleton-loader
          type="avatar, list-item-two-line"
          class="request-skeleton"
        />
      </div>
    </div>

    <div
      v-else-if="items.length === 0"
      class="request-list-empty"
    >
      <div class="empty-icon">
        <v-icon
          :icon="emptyIcon"
          size="28"
        />
      </div>

      <strong>{{ emptyTitle }}</strong>

      <span>{{ emptyDescription }}</span>
    </div>

    <div
      v-else
      class="request-list"
    >
      <div
        v-for="(item, index) in items"
        :key="item.id"
        class="request-row"
      >
        <div
          class="employee-avatar"
          :class="[
            `avatar-${index % 4}`,
            { 'avatar-dark': isDark },
          ]"
        >
          {{ getInitials(item.employeeName) }}
        </div>

        <div class="employee-info">
          <span class="employee-name">
            {{ item.employeeName }}
          </span>

          <span class="employee-number">
            Personnel no. {{ item.employeeNumber }}
          </span>
        </div>

        <div class="request-period">
          <v-icon
            icon="mdi-calendar-blank-outline"
            size="17"
          />

          <span>
            {{ formatPeriod(item.fromDate, item.toDate) }}
          </span>
        </div>

        <span
          v-if="displayMode === 'days'"
          class="request-days"
        >
          {{ item.days }}
          {{ item.days === 1 ? 'day' : 'days' }}
        </span>

        <span
          v-else
          class="request-status"
          :class="`status-${item.status.toLowerCase()}`"
        >
          {{ formatStatus(item.status) }}
        </span>
      </div>
    </div>
  </section>
</template>

<script setup lang="ts">
import type { DashboardRequestItem } from '@/types/dashboard'
import { computed } from 'vue'
import { useTheme } from 'vuetify'

defineOptions({
  name: 'DashboardRequestList',
})

const theme = useTheme()

const isDark = computed(() => {
  return theme.global.current.value.dark
})

interface Props {
  title: string
  icon: string
  linkText: string
  to: string
  items: DashboardRequestItem[]
  displayMode?: 'days' | 'status'
  loading?: boolean
  emptyIcon?: string
  emptyTitle?: string
  emptyDescription?: string
}

withDefaults(defineProps<Props>(), {
  displayMode: 'days',
  loading: false,
  emptyIcon: 'mdi-calendar-check-outline',
  emptyTitle: 'Nothing to display',
  emptyDescription: 'There are no records available right now.',
})

const getInitials = (name: string) => {
  return name
    .split(' ')
    .filter(Boolean)
    .slice(0, 2)
    .map(part => part[0])
    .join('')
    .toUpperCase()
}

const formatDate = (value: string) => {
  return new Intl.DateTimeFormat('en-GB', {
    day: 'numeric',
    month: 'short',
  }).format(new Date(`${value}T00:00:00`))
}

const formatPeriod = (
  fromDate: string,
  toDate: string,
) => {
  return `${formatDate(fromDate)} – ${formatDate(toDate)}`
}

const formatStatus = (status: string) => {
  return status.charAt(0) + status.slice(1).toLowerCase()
}
</script>

<style scoped>
.request-list-card {
  width: 100%;
  overflow: hidden;
}

.request-list-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 16px;
  min-height: 62px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.08);
}

.request-list-heading,
.request-list-link {
  display: flex;
  align-items: center;
  gap: 8px;
}

.request-list-title {
  margin: 0;
  color: rgb(var(--v-theme-on-surface));
  font-size: 17px;
  font-weight: 700;
}

.request-list-link {
  flex-shrink: 0;
  color: rgb(var(--v-theme-primary));
  font-size: 13px;
  font-weight: 600;
  text-decoration: none;
}

.request-list-link:hover {
  text-decoration: underline;
}

.request-row {
  display: grid;
  grid-template-columns:
    auto minmax(130px, 1fr)
    minmax(155px, auto) auto;
  align-items: center;
  gap: 14px;
  min-height: 78px;
  padding: 12px 20px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.06);
  transition: background-color 0.15s ease;
}

.request-row:last-child {
  border-bottom: 0;
}

.request-row:hover {
  background: rgba(var(--v-theme-primary), 0.035);
}

.employee-avatar {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  font-size: 13px;
  font-weight: 700;
}

.avatar-0 {
  color: #2563eb;
  background: #dbeafe;
}

.avatar-1 {
  color: #16803c;
  background: #dcfce7;
}

.avatar-2 {
  color: #6d28d9;
  background: #ede9fe;
}

.avatar-3 {
  color: #c24141;
  background: #fee2e2;
}

.employee-info {
  display: flex;
  flex-direction: column;
  min-width: 0;
  gap: 4px;
}

.employee-name {
  overflow: hidden;
  color: rgb(var(--v-theme-on-surface));
  font-size: 14px;
  font-weight: 650;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.employee-number {
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 12px;
}

.request-period {
  display: flex;
  align-items: center;
  gap: 8px;
  color: rgba(var(--v-theme-on-surface), 0.7);
  font-size: 13px;
  white-space: nowrap;
}

.request-days,
.request-status {
  min-width: 76px;
  padding: 6px 12px;
  border-radius: 999px;
  font-size: 12px;
  font-weight: 650;
  text-align: center;
  white-space: nowrap;
}

.request-days {
  color: #167f7f;
  background: rgba(59, 151, 151, 0.12);
}

.status-approved {
  color: #167f68;
  background: rgba(31, 157, 125, 0.12);
}

.status-pending {
  color: #a66a00;
  background: rgba(244, 172, 50, 0.16);
}

.status-denied {
  color: #bb3e4b;
  background: rgba(219, 84, 97, 0.12);
}

.status-unknown {
  color: rgba(var(--v-theme-on-surface), 0.7);
  background: rgba(var(--v-theme-on-surface), 0.08);
}

.request-list-empty {
  min-height: 230px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-direction: column;
  gap: 8px;
  padding: 24px;
  color: rgba(var(--v-theme-on-surface), 0.55);
  text-align: center;
}

.request-list-empty strong {
  color: rgba(var(--v-theme-on-surface), 0.8);
  font-size: 14px;
}

.request-list-empty span {
  max-width: 280px;
  font-size: 12px;
}

.employee-avatar.avatar-dark.avatar-0 {
  color: #60a5fa;
  background: #182234;
}

.employee-avatar.avatar-dark.avatar-1 {
  color: #4ade80;
  background: #182a21;
}

.employee-avatar.avatar-dark.avatar-2 {
  color: #a78bfa;
  background: #241d35;
}

.employee-avatar.avatar-dark.avatar-3 {
  color: #fb7185;
  background: #321e24;
}

.empty-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  margin-bottom: 4px;
  border-radius: 50%;
  background: rgba(var(--v-theme-primary), 0.1);
  color: rgb(var(--v-theme-primary));
}

.request-skeleton-row {
  min-height: 78px;
  padding: 8px 16px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.06);
}

.request-skeleton-row:last-child {
  border-bottom: 0;
}

.request-skeleton {
  background: transparent;
}

@media (max-width: 700px) {
  .request-list-header {
    padding: 0 16px;
  }

  .request-row {
    grid-template-columns: auto minmax(0, 1fr) auto;
    padding: 12px 16px;
  }

  .request-period {
    grid-column: 2 / -1;
  }
}

@media (max-width: 480px) {
  .request-list-link {
    font-size: 0;
  }

  .request-list-link .v-icon {
    font-size: 18px;
  }

  .request-days,
  .request-status {
    min-width: auto;
  }
}
</style>