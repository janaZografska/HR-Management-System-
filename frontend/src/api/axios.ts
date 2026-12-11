import axios from "axios";
const api = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL,
  withCredentials: true,
  headers: { "Content-Type": "application/json" },
});
api.interceptors.request.use(async (config) => {
  if (!["get", "head", "options"].includes(config.method ?? "get")) {
    const { data } = await api.get<{ token: string }>("/auth/csrf");
    config.headers.set("X-XSRF-TOKEN", data.token);
  }
  return config;
});
api.interceptors.response.use(
  (response) => response,
  (error) => {
    if (
      error.response?.status === 401 &&
      !error.config?.url?.startsWith("/auth/") &&
      window.location.pathname !== "/login"
    )
      window.location.assign("/login");
    return Promise.reject(error);
  },
);
export const errorMessage = (error: unknown): string =>
  axios.isAxiosError(error)
    ? error.response?.data?.message ||
      (error.response?.status === 403
        ? "You do not have permission for this action."
        : "The request could not be completed. Please try again.")
    : "The request could not be completed.";
export default api;
