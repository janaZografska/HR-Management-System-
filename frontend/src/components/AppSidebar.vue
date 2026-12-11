<template>
  <v-navigation-drawer
    permanent
    :rail="!isSidebarExpanded"
    :width="254"
    :rail-width="72"
    class="app-sidebar"
  >
    <div class="sidebar">
      <v-list
        nav
        density="comfortable"
      >
        <template
          v-for="group in groups"
          :key="group.title"
        >
          <v-list-item
            v-for="item in group.items"
            :key="item.to"
            :title="item.title"
            :to="item.to"
            rounded="lg"
            color="primary"
          >
            <template #prepend>
              <v-icon>{{ item.icon }}</v-icon>
            </template>

            <v-tooltip
              v-if="!isSidebarExpanded"
              activator="parent"
              location="end"
            >
              {{ item.title }}
            </v-tooltip>
          </v-list-item>
        </template>
      </v-list>

      <div class="bottom">
        <v-divider />

        <v-list
          nav
          density="comfortable"
        >
          <v-list-item
            v-if="auth.isAdmin"
            title="Settings"
            rounded="lg"
            to="/settings/company"
            color="primary"
          >
            <template #prepend>
              <v-icon>mdi-cog-outline</v-icon>
            </template>

            <v-tooltip
              v-if="!isSidebarExpanded"
              activator="parent"
              location="end"
            >
              Settings
            </v-tooltip>
          </v-list-item>

          <v-list-item
            title="Logout"
            role="button"
            tabindex="0"
            @keydown.enter="logout"
            @click="logout"
            rounded="lg"
          >
            <template #prepend>
              <v-icon>mdi-logout</v-icon>
            </template>

            <v-tooltip
              v-if="!isSidebarExpanded"
              activator="parent"
              location="end"
            >
              Logout
            </v-tooltip>
          </v-list-item>
        </v-list>
      </div>
    </div>
  </v-navigation-drawer>
</template>

<script setup lang="ts">
import {useRouter} from 'vue-router'
import {useAuthStore} from '@/stores/auth'
import {useSnackbarStore} from '@/stores/snackbar'
const auth=useAuthStore(),router=useRouter(),snackbar=useSnackbarStore()
async function logout(){try{await auth.logout();await router.push('/login')}catch{snackbar.showError('Sign out failed. Please try again.')}}

interface NavigationItem{
  title: string
  to: string
  icon: string
} 
interface NavigationGroup{
  title: string
  items: NavigationItem[]
} 

interface Props {
  isSidebarExpanded?: boolean
  groups?: NavigationGroup[]
}
defineOptions({
  name: 'AppSidebar'
})

withDefaults(defineProps<Props>(),{
  isSidebarExpanded:true,
  groups:()=> []
})
</script>

<style scoped>
.sidebar {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.sidebar > .v-list { flex: 1; min-height: 0; overflow-y: auto; }

.bottom {
  flex-shrink: 0;
  margin-top: auto;
}

.app-sidebar {
  position: relative !important;
  top: 0 !important;
  height: calc(100vh - var(--app-header-height)) !important;
  flex-shrink: 0;
  overflow: hidden;
  transition: width 0.25s ease;
}

.app-sidebar :deep(.v-navigation-drawer__content) {
  overflow-x: hidden;
}

:deep(.v-list-item) {
  margin: 6px 7px;
}

.app-sidebar :deep(.v-navigation-drawer--rail .v-list-item) {
  padding-inline: 0;
  justify-content: center;
}

.app-sidebar :deep(.v-navigation-drawer--rail .v-list-item__prepend) {
  margin-inline-end: 0;
}
</style>