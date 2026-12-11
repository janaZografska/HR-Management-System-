<template>
  <section class="app-card quick-actions-card">
    <div class="quick-actions-header">
      <v-icon
        icon="mdi-lightning-bolt-outline"
        size="23"
        color="primary"
      />

      <h2 class="quick-actions-title">
        Quick actions
      </h2>
    </div>

    <div class="quick-actions-grid">
      <router-link
        v-for="action in actions"
        :key="action.title"
        :to="action.to"
        class="quick-action"
      >
        <div
          class="quick-action__icon"
          :style="{
            color: action.color,
            backgroundColor: action.background,
          }"
        >
          <v-icon
            :icon="action.icon"
            size="26"
          />
        </div>

        <span class="quick-action__title">
          {{ action.title }}
        </span>

        <span class="quick-action__description">
          {{ action.description }}
        </span>
      </router-link>
    </div>
  </section>
</template>

<script setup lang="ts">
defineOptions({
  name: 'DashboardQuickActions',
})

interface QuickAction {
  title: string
  description: string
  icon: string
  to: string
  color: string
  background: string
}

const actions: QuickAction[] = [
  {
    title: 'Add employee',
    description: 'Create a new employee profile',
    icon: 'mdi-account-plus-outline',
    to: '/employees/new',
    color: '#168C72',
    background: 'rgba(38, 166, 139, 0.12)',
  },
  {
    title: 'New vacation request',
    description: 'Submit a vacation request',
    icon: 'mdi-calendar-plus-outline',
    to: '/vacation/usage/new',
    color: '#2563EB',
    background: 'rgba(59, 130, 246, 0.12)',
  },
  {
    title: 'Create document',
    description: 'Use a document template',
    icon: 'mdi-file-document-plus-outline',
    to: '/settings/templates',
    color: '#6D28D9',
    background: 'rgba(139, 92, 246, 0.12)',
  },
  {
    title: 'Record absence',
    description: 'Add an employee absence',
    icon: 'mdi-calendar-remove-outline',
    to: '/absences/new',
    color: '#C43D4B',
    background: 'rgba(239, 91, 104, 0.12)',
  },
]
</script>

<style scoped>


.quick-actions-card {
  width: 100%;
  overflow: hidden;
}
.quick-actions-header {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 62px;
  padding: 0 20px;
  border-bottom: 1px solid rgba(var(--v-theme-on-surface), 0.08);
}

.quick-actions-title {
  margin: 0;
  color: rgb(var(--v-theme-on-surface));
  font-size: 17px;
  font-weight: 700;
}

.quick-actions-grid {
  display: grid;
  grid-template-columns: repeat(4, minmax(0, 1fr));
  gap: 12px;
  padding: 18px 20px 20px;
}

.quick-action {
  display: flex;
  align-items: center;
  min-width: 0;
  padding: 12px;
  flex-direction: column;
  border: 1px solid transparent;
  border-radius: 13px;
  color: inherit;
  text-align: center;
  text-decoration: none;
  transition:
    transform 0.18s ease,
    border-color 0.18s ease,
    background-color 0.18s ease;
}

.quick-action:hover {
  transform: translateY(-2px);
  border-color: rgba(var(--v-theme-primary), 0.18);
  background: rgba(var(--v-theme-primary), 0.025);
}

.quick-action__icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 54px;
  height: 54px;
  margin-bottom: 10px;
  border-radius: 13px;
}

.quick-action__title {
  color: rgb(var(--v-theme-on-surface));
  font-size: 13px;
  font-weight: 700;
  line-height: 1.35;
}

.quick-action__description {
  margin-top: 4px;
  color: rgba(var(--v-theme-on-surface), 0.5);
  font-size: 11px;
  line-height: 1.4;
}

@media (max-width: 800px) {
  .quick-actions-grid {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}

@media (max-width: 450px) {
  .quick-actions-header {
    padding-inline: 16px;
  }

  .quick-actions-grid {
    grid-template-columns: 1fr;
    padding: 16px;
  }

  .quick-action {
    display: grid;
    grid-template-columns: auto minmax(0, 1fr);
    column-gap: 12px;
    text-align: left;
  }

  .quick-action__icon {
    grid-row: 1 / 3;
    margin-bottom: 0;
  }
}
</style>