import { defineStore } from "pinia";
import { computed, ref } from "vue";
import api from "@/api/axios";
export type Role = "GENERAL" | "MANAGER" | "HR" | "ADMIN";
export interface SessionUser {
  id: string;
  username: string;
  name?: string;
  employeeId?: string;
  roles: Role[];
}
export const useAuthStore = defineStore("auth", () => {
  const user = ref<SessionUser | null>(null),
    initialized = ref(false);
  const isAdmin = computed(() => !!user.value?.roles.includes("ADMIN"));
  const isHr = computed(
    () => isAdmin.value || !!user.value?.roles.includes("HR"),
  );
  const canReview = computed(
    () => isHr.value || !!user.value?.roles.includes("MANAGER"),
  );
  async function load() {
    try {
      user.value = (await api.get<SessionUser>("/auth/me")).data;
    } catch {
      user.value = null;
    } finally {
      initialized.value = true;
    }
  }
  async function login(username: string, password: string) {
    user.value = (
      await api.post<SessionUser>("/auth/login", { username, password })
    ).data;
    initialized.value = true;
  }
  async function logout() {
    await api.post("/auth/logout");
    user.value = null;
    initialized.value = true;
  }
  return { user, initialized, isAdmin, isHr, canReview, load, login, logout };
});
