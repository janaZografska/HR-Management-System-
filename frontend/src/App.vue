<template>
  <v-app>
    <AppHeader
      v-if="auth.user"
      :is-sidebar-expanded="isSidebarExpanded"
      @toggle-sidebar="isSidebarExpanded = !isSidebarExpanded"
    />
    <div v-if="auth.user" class="app-layout">
      <AppSidebar
        :is-sidebar-expanded="isSidebarExpanded"
        :groups="navigationGroups"
      />

      <main class="main-content">
        <router-view />
        <AppSnackbar />
      </main>
    </div>
    <router-view v-else />
  </v-app>
</template>

<script setup lang="ts">
import { computed, ref } from "vue";
import { useAuthStore } from "@/stores/auth";
const auth = useAuthStore();
import AppHeader from "./components/AppHeader.vue";
import AppSidebar from "./components/AppSidebar.vue";
import AppSnackbar from "@/components/AppSnackbar.vue";

defineOptions({ name: "App" });

const isSidebarExpanded = ref(window.innerWidth >= 960);

interface NavigationItem {
  title: string;
  to: string;
  icon: string;
}

interface NavigationGroup {
  title: string;
  items: NavigationItem[];
}

const navigationGroups = computed<NavigationGroup[]>(() => [
  {
    title: "My workspace",
    items: [
      { title: "Overview", to: "/", icon: "mdi-view-dashboard-outline" },
      { title: "My profile", to: "/portal/me", icon: "mdi-account-outline" },
      {
        title: "My agreements",
        to: "/contracts",
        icon: "mdi-file-document-outline",
      },
      {
        title: "My vacation",
        to: "/my/requests",
        icon: "mdi-calendar-check-outline",
      },
      {
        title: "Calendar",
        to: "/calendar",
        icon: "mdi-calendar-month-outline",
      },
      {
        title: "Notifications",
        to: "/notifications",
        icon: "mdi-bell-outline",
      },
    ],
  },
  ...(auth.canReview
    ? [
        {
          title: "Team",
          items: [
            {
              title: "Approvals",
              to: "/approvals",
              icon: "mdi-check-decagram-outline",
            },
          ],
        },
      ]
    : []),
  ...(auth.isHr
    ? [
        {
          title: "HR management",
          items: [
            {
              title: "HR dashboard",
              to: "/hr/dashboard",
              icon: "mdi-chart-box-outline",
            },
            {
              title: "Employees",
              to: "/employees",
              icon: "mdi-account-group-outline",
            },
            {
              title: "Absence records",
              to: "/absences",
              icon: "mdi-calendar-blank-outline",
            },
            {
              title: "Entitlements",
              to: "/vacation/plans",
              icon: "mdi-calendar-account-outline",
            },
            {
              title: "Reports & history",
              to: "/reports",
              icon: "mdi-chart-timeline-variant",
            },
          ],
        },
      ]
    : []),
  ...(auth.isAdmin
    ? [
        {
          title: "Administration",
          items: [
            {
              title: "Company settings",
              to: "/settings/company",
              icon: "mdi-cog-outline",
            },
            {
              title: "Document templates",
              to: "/settings/templates",
              icon: "mdi-file-account-outline",
            },
          ],
        },
      ]
    : []),
]);
</script>

<style scoped>
.app-layout {
  display: flex;
  width: 100%;
  height: calc(100vh - var(--app-header-height));
  margin-top: var(--app-header-height);
  overflow: hidden;
}

.main-content {
  flex: 1;
  min-width: 0;
  min-height: 0;
  padding: 0;
  overflow-x: hidden;
  overflow-y: auto;
}
</style>
