<template>
  <PageShell
    eyebrow="Home / Employees"
    title="Employees"
    description="Manage and view all personnel records across municipalities."
    class="employees-shell"
  >
    <template #actions>
      <v-btn
        color="primary"
        prepend-icon="mdi-account-plus-outline"
        to="/employees/new"
        class="add-employee-button"
      >
        Add Employee
      </v-btn>
    </template>

    <div class="employees-page">
      <EmployeeFilters
        v-model:search="search"
        v-model:status="selectedStatus"
        :total-count="totalElements"
        @advanced="openAdvancedFilters"
      />

      <EmployeesTable
        :employees="employees"
        :loading="loading"
        @view="viewEmployee"
        @edit="editEmployee"
      />
      <Pagination
        :current-page="currentPage + 1"
        :total-pages="totalPages"
        :total-items="totalElements"
        :page-size="pageSize"
        item-label="employees"
        @update:current-page="changePage"
        @update:page-size="changePageSize"
      />
    </div>
  </PageShell>
</template>

<script setup lang="ts">
import { watch, onMounted, ref } from 'vue';
import { useRouter } from 'vue-router';
import PageShell from '@/components/PageShell.vue';
import EmployeeFilters from '@/components/EmployeeFilters.vue';
import type { EmployeeStatusFilter, EmployeeListDto } from '@/types/employee';
import EmployeesTable from '@/components/EmployeesTable.vue';
import { getEmployees } from '@/services/employeeService';
import axios from 'axios';
import {EmployeeStatusEnum} from '@/types/employee';
import Pagination from '@/components/Pagination.vue'

const router = useRouter();

const employees = ref<EmployeeListDto[]>([]);
const loading = ref(false);

const search = ref('');
const selectedStatus = ref<EmployeeStatusFilter>('ALL');

const currentPage = ref(0);
const pageSize = ref(10);
const totalPages = ref(0);
const totalElements = ref(0);

let abortController: AbortController | null = null;

const loadEmployees = async () => {
  abortController?.abort();
  abortController = new AbortController();

  try {
    loading.value = true;

    const response = await getEmployees(
      {
        query: search.value.trim(),
        status: selectedStatus.value,
        page: currentPage.value,
        size: pageSize.value,
      },
      abortController.signal,
    );
    employees.value = response.content;
    totalPages.value = response.totalPages;
    totalElements.value = response.totalElements;
  }  catch (error: unknown) {
    if (!axios.isCancel(error)) {
      console.error('Failed to load employees:', error);
    }
  } finally {
    loading.value = false;
  }
};

const viewEmployee = (employee: EmployeeListDto) => {
  router.push(`/employees/${employee.id}/detail`);
};

const editEmployee = (
  employee: EmployeeListDto,
) => {
  console.log('employee:', employee)
  console.log('employee id:', employee.id)

  router.push(
    `/employees/${employee.id}/edit`,
  )
}

const openAdvancedFilters = () => {
  selectedStatus.value = selectedStatus.value === 'ACTIVE' ? 'ALL' : EmployeeStatusEnum.ACTIVE;
};

let searchTimeout: ReturnType<typeof setTimeout> | null = null;

watch(search, () => {
  if (searchTimeout) clearTimeout(searchTimeout);
  searchTimeout = setTimeout(() => {
    currentPage.value = 0;
    loadEmployees();
  }, 350);
});

watch(selectedStatus, () => {
  currentPage.value = 0;
  loadEmployees();
});

onMounted(() => {
  loadEmployees();
});

const changePage = (page: number) => {
  currentPage.value = page - 1
  loadEmployees()
}

const changePageSize = (size: number) => {
  pageSize.value = size
  currentPage.value = 0
  loadEmployees()
}


</script>

<style scoped>
.add-employee-button {
  margin-top: 20px;
}

.employees-shell :deep(.page-content) {
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

.employees-page {
  display: flex;
  flex: 1;
  flex-direction: column;
  min-height: 0;
  width: 100%;
}
</style>