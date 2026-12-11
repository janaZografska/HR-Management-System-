import { ref, computed } from 'vue';

export function usePagination(initialPageSize = 10) {
    const currentPage = ref(1);
    const pageSize = ref(initialPageSize);
    const totalItems = ref(0);

    const totalPages = computed(() =>
  Math.ceil(totalItems.value / pageSize.value)
)

    const springParams = computed(() => ({
        page: currentPage.value -1,
        size: pageSize.value,
    }))

    const setTotalItems = (total: number) => {
        totalItems.value = total;
    }

    const goToPage = (page: number) => {
        currentPage.value = Math.min(Math.max(1, page), totalPages.value);
    }

    const changePageSize = (size: number) => {
        pageSize.value = size;
        currentPage.value = 1;
    }

    return{
        currentPage,
        pageSize,
        totalItems,
        totalPages,
        springParams,
        setTotalItems,
        goToPage,
        changePageSize,
    }
}