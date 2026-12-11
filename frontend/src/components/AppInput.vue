<template>
  <v-text-field
    v-if="
      type === 'text' ||
      type === 'number' ||
      type === 'email' ||
      type === 'tel'
    "
    :model-value="modelValue"
    :label="label"
    :type="readonly && type === 'number' ? 'text' : type"
    :placeholder="placeholder"
    :variant="variant"
    :density="density"
    :readonly="readonly"
    :disabled="disabled"
    :hide-details="hideDetails"
    :prepend-inner-icon="icon"
    :rules="rules"
    :hint="hint"
    :persistent-hint="persistentHint"
    :maxlength="maxlength"
    :inputmode="inputmode"
    :min="min"
    :max="max"
    :step="step"
    @update:model-value="emit('update:modelValue', $event)"
  />

  <v-autocomplete
    v-else-if="type === 'select'"
    :model-value="modelValue"
    :label="label"
    :items="items"
    item-title="title"
    item-value="value"
    :placeholder="placeholder"
    :variant="variant"
    :density="density"
    :readonly="readonly"
    :disabled="disabled"
    :hide-details="hideDetails"
    :prepend-inner-icon="icon"
    :rules="rules"
    @update:model-value="emit('update:modelValue', $event)"
  />

  <v-date-input
    v-else-if="type === 'date'"
    :model-value="modelValue"
    :label="label"
    :placeholder="placeholder || 'Select date'"
    :variant="variant"
    :density="density"
    :readonly="readonly"
    :disabled="disabled"
    :hide-details="hideDetails"
    :rules="rules"
    :hint="hint"
    :persistent-hint="persistentHint"
    :min="min"
    :max="max"
    prepend-icon=""
    :prepend-inner-icon="icon"
    @update:model-value="emit('update:modelValue', $event)"
  />
</template>

<script setup lang="ts">
type Rule = (value: unknown) => true | string

interface SelectItem {
  title: string
  value: string | number
}

withDefaults(
  defineProps<{
    modelValue?: string | number | Date | null
    label?: string
    type?: 'text' | 'number' | 'email' | 'tel' | 'select' | 'date'
    placeholder?: string
    items?: SelectItem[]
    variant?: 'outlined' | 'filled' | 'solo'
    density?: 'default' | 'comfortable' | 'compact'
    readonly?: boolean
    disabled?: boolean
    hideDetails?: boolean | 'auto'
    icon?: string
    rules?: Rule[]
    hint?: string
    persistentHint?: boolean
    maxlength?: string | number
    inputmode?: string
    min?: string | number
    max?: string | number
    step?: string | number
  }>(),
  {
    type: 'text',
    items: () => [],
    variant: 'outlined',
    density: 'comfortable',
    readonly: false,
    disabled: false,
    hideDetails: false,
    persistentHint: false,
  },
)

const emit = defineEmits<{
  'update:modelValue': [
    value: string | number | Date | null
  ]
}>()
</script>