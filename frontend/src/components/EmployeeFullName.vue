<template>
  <div class="employee-name">
    <v-avatar
      size="36"
      color="primary"
      variant="tonal"
    >
      <v-img
        v-if="avatar"
        :src="avatar"
        :alt="fullName"
        cover
      />

      <span
        v-else
        class="employee-initials"
      >
        {{ initials }}
      </span>
    </v-avatar>

    <div class="employee-details">
      <span class="employee-full-name">
        {{ fullName }}
      </span>

      <span
        v-if="subtitle"
        class="employee-subtitle"
      >
        {{ subtitle }}
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

interface Props {
  firstName: string;
  lastName: string;
  avatar?: string | null;
  subtitle?: string;
}

const props = withDefaults(defineProps<Props>(), {
  avatar: null,
  subtitle: '',
});

const fullName = computed(() => {
  return `${props.firstName} ${props.lastName}`;
});

const initials = computed(() => {
  const firstInitial = props.firstName?.charAt(0) ?? '';
  const lastInitial = props.lastName?.charAt(0) ?? '';

  return `${firstInitial}${lastInitial}`.toUpperCase();
});
</script>

<style scoped>
.employee-name {
  display: flex;
  align-items: center;
  gap: 12px;
}

.employee-initials {
  font-size: 12px;
  font-weight: 700;
  letter-spacing: 0.03em;
}

.employee-details {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.employee-full-name {
  color: rgb(var(--v-theme-on-surface));
  font-size: 14px;
  /* font-weight: 600; */
  line-height: 1.3;
}

.employee-subtitle {
  color: rgba(var(--v-theme-on-surface), 0.55);
  font-size: 12px;
}
</style>