import api from "@/api/axios";
import type { Role } from "@/stores/auth";
export interface PortalRequest {
  id: string;
  decisionNumber: string;
  decisionDate: string;
  fromDate: string;
  toDate: string;
  daysUsed: number;
  absenceRequestStatus: "PENDING" | "APPROVED" | "DENIED" | "CANCELLED";
  revisionPending: boolean;
  proposedFromDate: string | null;
  proposedToDate: string | null;
  decisionComment: string | null;
}
export interface EmployeeSummary {
  id: string;
  name: string;
  employeeNumber: number;
  department: string | null;
  team: string | null;
  approverId: string | null;
  userId: string | null;
}
export interface RequestRow {
  request: PortalRequest;
  employee: EmployeeSummary;
  requestedDays: number;
}
export interface CompanySettings {
  id: number;
  companyName: string;
  approvalPolicy: "HR_ONLY" | "MANAGER_ONLY" | "MANAGER_OR_HR";
  baseDays: number;
  experienceYears: number;
  carryoverMonth: number;
  carryoverDay: number;
  countryCode: string;
}
export interface Account {
  id: string;
  username: string;
  roles: Role[];
  status: "ACTIVE" | "ARCHIVED";
  employeeId: string | null;
}
export interface Notice {
  id: string;
  message: string;
  read: boolean;
  occurredAt: string;
}
export interface Audit {
  id: string;
  actor: string;
  action: string;
  details: string;
  occurredAt: string;
  employeeUuid: string | null;
}
export interface CalendarEntry {
  id: string;
  employeeName: string;
  fromDate: string;
  toDate: string;
  revisionPending: boolean;
}
export const listRequests = async (review = false): Promise<RequestRow[]> =>
  (await api.get(review ? "/portal/approvals" : "/portal/requests")).data;
export const listEmployees = async (): Promise<EmployeeSummary[]> =>
  (await api.get("/portal/employees")).data;
export const getSettings = async (): Promise<CompanySettings> =>
  (await api.get("/portal/settings")).data;
export const roles = [
  { title: "Employee", value: "GENERAL" },
  { title: "Manager / team lead", value: "MANAGER" },
  { title: "HR", value: "HR" },
  { title: "Administrator", value: "ADMIN" },
];
