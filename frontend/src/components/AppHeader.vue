<template>
  <v-app-bar
    height="72"
    elevation="0"
    class="app-header"
  >
    <div class="header-logo">
      <div class="logo-icon" />

      <div class="logo-text">
        <div class="logo-title">
          HR Portal
        </div>

        <div class="logo-subtitle">
          Employee workspace
        </div>
      </div>
    </div>

    
    <v-btn
      icon
      variant="text"
      @click="$emit('toggle-sidebar')"
    >
      <v-icon>
        {{ isSidebarExpanded ? 'mdi-chevron-left' : 'mdi-chevron-right' }}
      </v-icon>
    </v-btn>

    <v-spacer />
    <div class="header-actions">
      <v-btn
        icon
        variant="text"
        @click="toggleTheme"
      >
        <v-icon>
          {{
            theme.global.current.value.dark
              ? 'mdi-white-balance-sunny'
              : 'mdi-weather-night'
          }}
        </v-icon>
      </v-btn>

      <v-btn
        icon
        variant="text"
        to="/notifications"
        aria-label="Notifications"
      >
        <v-icon>
          mdi-bell-outline
        </v-icon>
      </v-btn>
    </div>

    <div class="user-container">
      <div class="user-details">
        <span class="user-name">
          {{ auth.user?.name || auth.user?.username }}
        </span>

        <span class="user-role">
          {{ auth.user?.roles.map(r=>r==='GENERAL'?'Employee':r).join(' · ') }}
        </span>
      </div>

      <v-avatar size="36">
        <v-icon
          icon="mdi-account-circle"
          size="36"
        />
      </v-avatar>
    </div>
  </v-app-bar>
</template>

<script setup lang="ts">

import { useTheme } from 'vuetify'
import {useAuthStore} from '@/stores/auth'
const auth=useAuthStore()

interface Props {
  isSidebarExpanded: boolean
}
defineProps<Props>()

defineEmits<{
  'toggle-sidebar':[]
}>()

const theme = useTheme()

const toggleTheme = () => {
  theme.global.name.value =
    theme.global.current.value.dark
      ? 'light'
      : 'dark'
}
</script>

<style scoped>
@media(max-width:600px){.user-role{display:none}.header-logo{width:auto!important;min-width:0!important}.header-logo .logo-subtitle{display:none}.user-container{padding:0 8px!important}.header-actions{gap:0!important}}


.app-header {
  height: var(--app-header-height);
  border-bottom: 1px solid var(--app-border-color) !important;
  background-color: var(--app-surface-background);
  position: fixed;
  top: 0;
  right: 0;
  z-index: 1000;
  padding: 0;
}

.header-logo {
  width: var(--app-sidebar-width);
  min-width: var(--app-sidebar-width);
  height: 100%;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 0 20px;
}

.logo-icon {
  width: 56px;
  height: 56px;
  border-radius: var(--app-border-radius);
  background-image: url('@/images/logo.png');
  background-size: contain;
  background-position: center;
  background-repeat: no-repeat;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
}

.logo-text {
  display: flex;
  flex-direction: column;
}

.logo-title {
  color: var(--app-primary-color);
  font-size: 15px;
  font-weight: 700;
}

.logo-subtitle {
  color: gray;
  font-size: 10px;
  text-transform: uppercase;
}

.search-container {
  display: flex;
  align-items: center;
  gap: 8px;
  width: 420px;
  max-width: 45%;
  height: 40px;
  margin-left: 12px;
  padding: 0 14px;
  border-radius: var(--app-border-radius);
  background: var(--app-hover-background);
}

.search-container input {
  width: 100%;
  border: none;
  outline: none;
  background: transparent;
  font-size: 14px;
  font-family: inherit;
}

.search-container input::placeholder {
  color: var(--app-text-muted);
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-left: auto;
  padding-right: 16px;
  border-right: 1px solid var(--app-border-color);
}

.user-container {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-right: 16px;
  margin-left: 16px;
}

.user-details {
  display: flex;
  flex-direction: column;
  text-align: right;
}

.user-name {
  font-size: 13px;
  font-weight: 600;
}

.user-role {
  color: rgba(var(--v-theme-on-surface), 0.6);
  font-size: 11px;
}

@media (max-width: 960px) {
  .search-container {
    display: none;
  }
}

@media (max-width: 600px) {
  .user-details {
    display: none;
  }
}
</style>