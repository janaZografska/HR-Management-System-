<template>
  <div class="page-shell">
    <div class="page-header">
      <div class="page-heading">
        <p
          v-if="eyebrow"
          class="page-eyebrow"
        >
          {{ eyebrow }}
        </p>

        <h1
          v-if="title"
          class="page-title"
        >
          {{ title }}
        </h1>

        <p
          v-if="description"
          class="page-description"
        >
          {{ description }}
        </p>
      </div>

      <div
        v-if="$slots.actions"
        class="page-actions"
      >
        <slot name="actions" />
      </div>
    </div>

    <v-card
      v-if="contained"
      class="page-content"
      elevation="0"
      rounded="lg"
      color="transparent"
    >
      <slot />
    </v-card>
    <div v-else>
      <slot />
    </div>
  </div>
</template>

<script setup lang ="ts">
defineOptions({
  name: 'PageShell'
})

interface Props {
  title: string
  description?: string
  eyebrow?: string
  contained?: boolean
}
withDefaults(defineProps<Props>(),{
  description: '',
  eyebrow: '',
  contained: true
})
</script>

<style scoped>
.page-shell {
  box-sizing: border-box;
  width: 100%;
  height: 100%;
  padding: 24px 32px 40px;
  display:flex;
  flex-direction: column;
}

.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24px;
  margin-bottom: 24px;
}

.page-heading {
  min-width: 0;
}

.page-eyebrow {
  margin: 0 0 8px;
  font-size: 12px;
  font-weight: 600;
  letter-spacing: 0.08em;
  text-transform: uppercase;
  color: rgba(var(--v-theme-on-surface), 0.55);
}

.page-title {
  margin: 0;
  font-size: 28px;
  font-weight: 700;
  line-height: 1.2;
  color: rgb(var(--v-theme-on-surface));
}

.page-description {
  margin: 6px 0 0;
  font-size: 14px;
  line-height: 1.5;
  color: rgba(var(--v-theme-on-surface), 0.65);
}

.page-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.page-content {
  width: 100%;
  flex: 1 1 auto;
  min-height: 0;
  padding: 0;
  box-sizing: border-box;
  overflow: visible;
  background: var(--app-surface-background);
}

@media (max-width: 960px) {
  .page-shell {
    padding: 20px;
  }

  .page-header {
    flex-direction: column;
  }

  .page-actions {
    width: 100%;
  }
}

@media (max-width: 600px) {
  .page-shell {
    padding: 16px;
  }

  .page-content {
    padding: 16px;
  }
}

</style>