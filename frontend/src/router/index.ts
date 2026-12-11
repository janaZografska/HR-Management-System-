import { createRouter, createWebHistory } from "vue-router";
import type { RouteRecordRaw } from "vue-router";
import { useAuthStore } from "@/stores/auth";
const routes: RouteRecordRaw[] = [
  {
    path: "/hr/dashboard",
    name: "Dashboard",
    component: () => import("@/pages/HomePage.vue"),
    meta: { title: "HR dashboard" },
  },
  {
    path: "/employees",
    name: "EmployeeList",
    component: () => import("@/pages/employees/EmployeeListPage.vue"),
    meta: { title: "Employees" },
  },
  {
    path: "/employees/new",
    name: "EmployeeNew",
    component: () => import("@/pages/employees/EmployeeFormPage.vue"),
    meta: { title: "New employee" },
  },
  {
    path: "/employees/:id/detail",
    name: "EmployeeDetail",
    component: () => import("@/pages/employees/EmployeeDetail.vue"),
    meta: { title: "Employee details" },
  },
  {
    path: "/employees/:id/edit",
    name: "EmployeeEdit",
    component: () => import("@/pages/employees/EmployeeFormPage.vue"),
    meta: { title: "Edit employee" },
  },
  {
    path: "/contracts",
    name: "ContractList",
    component: () => import("@/pages/contracts/ContractListPage.vue"),
    meta: { title: "Contracts" },
  },
  {
    path: "/contracts/new",
    name: "ContractNew",
    component: () => import("@/pages/contracts/ContractFormPage.vue"),
    meta: { title: "New contract" },
  },
  {
    path: "/contracts/:id",
    name: "ContractEdit",
    component: () => import("@/pages/contracts/ContractFormPage.vue"),
    meta: { title: "Edit contract" },
  },
  {
    path: "/absences",
    name: "Absences",
    component: () => import("@/pages/absences/AbsenceListPage.vue"),
    meta: { title: "Absence Records" },
  },
  {
    path: "/absences/new",
    name: "RecordAbsence",
    component: () => import("@/pages/absences/RecordAbsencePage.vue"),
    meta: { title: "Record Absence" },
  },
  {
    path: "/absences/:id/edit",
    name: "EditAbsence",
    component: () => import("@/pages/absences/RecordAbsencePage.vue"),
    meta: { title: "Edit Absence" },
  },
  {
    path: "/absences/paid/new",
    name: "PaidLeaveNew",
    redirect: "/absences/new",
    meta: { title: "Paid leave" },
  },
  {
    path: "/absences/sick/new",
    name: "SickLeaveNew",
    redirect: "/absences/new",
    meta: { title: "Sick leave" },
  },
  {
    path: "/vacation/plans",
    name: "VacationPlans",
    component: () => import("@/pages/vacation/VacationPlanListPage.vue"),
    meta: { title: "Vacation plans" },
  },
  {
    path: "/vacation/usage/new",
    name: "VacationUsageNew",
    component: () => import("@/pages/vacation/VacationUsageFormPage.vue"),
    meta: { title: "Vacation usage" },
  },
  {
    path: "/vacation/usage/:requestId/edit",
    name: "VacationUsageEdit",
    component: () => import("@/pages/vacation/VacationUsageFormPage.vue"),
    meta: { title: "Edit vacation usage" },
  },
  {
    path: "/portal/me",
    name: "MyProfile",
    component: () => import("@/pages/portal/MyProfilePage.vue"),
    meta: { title: "My profile" },
  },
  {
    path: "/settings/templates",
    name: "Templates",
    component: () => import("@/pages/settings/TemplateListPage.vue"),
    meta: { title: "Templates" },
  },
];

routes.forEach((route) => {
  route.meta = { ...route.meta, roles: ["ADMIN", "HR"] };
});
routes.push(
  {
    path: "/reports",
    name: "Reports",
    component: () => import("@/pages/portal/ReportsPage.vue"),
    meta: { roles: ["ADMIN", "HR"] },
  },
  {
    path: "/login",
    name: "Login",
    component: () => import("@/pages/portal/LoginPage.vue"),
    meta: { public: true },
  },
  {
    path: "/",
    name: "Workspace",
    component: () => import("@/pages/portal/WorkspacePage.vue"),
  },
  {
    path: "/my/requests",
    name: "MyRequests",
    component: () => import("@/pages/portal/RequestsPage.vue"),
  },
  {
    path: "/approvals",
    name: "Approvals",
    component: () => import("@/pages/portal/RequestsPage.vue"),
    meta: { roles: ["ADMIN", "HR", "MANAGER"] },
  },
  {
    path: "/calendar",
    name: "Calendar",
    component: () => import("@/pages/portal/CalendarPage.vue"),
  },
  {
    path: "/notifications",
    name: "Notifications",
    component: () => import("@/pages/portal/NotificationsPage.vue"),
  },
  {
    path: "/settings/company",
    name: "CompanySettings",
    component: () => import("@/pages/portal/SettingsPage.vue"),
    meta: { roles: ["ADMIN"] },
  },
  { path: "/:pathMatch(.*)*", redirect: "/" },
);
const agreements = routes.find((r) => r.name === "ContractList");
if (agreements) agreements.meta = { title: "Agreements" };
const profile = routes.find((r) => r.name === "MyProfile");
if (profile) profile.meta = { title: "My profile" };
const router = createRouter({
  history: createWebHistory(),
  routes,
});
router.beforeEach(async (to) => {
  const auth = useAuthStore();
  if (!auth.initialized) await auth.load();
  if (to.meta.public) {
    if (auth.user && to.path === "/login") return "/";
    return true;
  }
  if (!auth.user) return { path: "/login", query: { redirect: to.fullPath } };
  const allowed = to.meta.roles as string[] | undefined;
  if (allowed && !auth.user.roles.some((role) => allowed.includes(role)))
    return "/";
  return true;
});
export default router;
