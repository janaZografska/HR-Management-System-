<template>
  <v-card
    class="summary-card"
    elevation="0"
  >
    <div class="summary-header">
      <div class="summary-header__left">
        <div class="summary-icon">
          <v-icon
            icon="mdi-clipboard-text-outline"
            size="20"
          />
        </div>

        <div>
          <h3>Absence Summary</h3>

          <p>
            Preview of the current record.
          </p>
        </div>
      </div>

      <span
        class="status-badge"
        :class="{
          'status-badge--ongoing':
            form.ongoing,
        }"
      >
        <v-icon
          :icon="
            form.ongoing
              ? 'mdi-progress-clock'
              : 'mdi-pencil-outline'
          "
          size="13"
        />

        {{
          form.ongoing
            ? 'Ongoing'
            : 'Draft'
        }}
      </span>
    </div>

    <div class="summary-details">
      <div class="summary-item">
        <div class="summary-item__icon">
          <v-icon
            icon="mdi-account-outline"
            size="18"
          />
        </div>

        <div class="summary-item__content">
          <span class="summary-label">
            Employee
          </span>

          <strong class="summary-value">
            {{ displayValue(employeeName) }}
          </strong>
        </div>
      </div>

      <div class="summary-item">
        <div class="summary-item__icon">
          <v-icon
            icon="mdi-tag-outline"
            size="18"
          />
        </div>

        <div class="summary-item__content">
          <span class="summary-label">
            Absence Type
          </span>

          <strong class="summary-value">
            {{ displayValue(typeLabel) }}
          </strong>
        </div>
      </div>

      <div class="summary-item">
        <div class="summary-item__icon">
          <v-icon
            icon="mdi-calendar-start-outline"
            size="18"
          />
        </div>

        <div class="summary-item__content">
          <span class="summary-label">
            Start Date
          </span>

          <strong class="summary-value">
            {{
              formatIsoDateForDisplay(
                form.startDate,
              )
            }}
          </strong>
        </div>
      </div>

      <div class="summary-item">
        <div class="summary-item__icon">
          <v-icon
            :icon="
              form.ongoing
                ? 'mdi-progress-clock'
                : 'mdi-calendar-end-outline'
            "
            size="18"
          />
        </div>

        <div class="summary-item__content">
          <span class="summary-label">
            End Date
          </span>

          <strong
            class="summary-value"
            :class="{
              'summary-value--ongoing':
                form.ongoing,
            }"
          >
            {{
              form.ongoing
                ? 'Ongoing'
                : formatIsoDateForDisplay(
                  form.endDate,
                )
            }}
          </strong>
        </div>
      </div>

      <div class="summary-item">
        <div class="summary-item__icon">
          <v-icon
            icon="mdi-file-document-outline"
            size="18"
          />
        </div>

        <div class="summary-item__content">
          <span class="summary-label">
            Decision / Reference No.
          </span>

          <strong
            class="summary-value summary-value--muted"
          >
            {{ referenceNumber }}
          </strong>
        </div>
      </div>
    </div>

    <div class="duration-card">
      <div class="duration-icon">
        <v-icon
          :icon="
            form.ongoing
              ? 'mdi-infinity'
              : 'mdi-clock-outline'
          "
          size="22"
        />
      </div>

      <div class="duration-content">
        <span>
          Days Elapsed
        </span>

        <div class="duration-value">
          <strong>
            {{
              form.ongoing
                ? '—'
                : daysElapsed ?? '—'
            }}
          </strong>

          <small
            v-if="
              !form.ongoing &&
                daysElapsed !== null
            "
          >
            {{
              daysElapsed === 1
                ? 'calendar day'
                : 'calendar days'
            }}
          </small>

          <small
            v-else-if="form.ongoing"
          >
            open record
          </small>
        </div>
      </div>
    </div>

    <div class="summary-note">
      <v-icon
        icon="mdi-information-outline"
        size="16"
      />

      <span>
        Days are calculated using calendar days, including weekends.
      </span>
    </div>
  </v-card>
</template>

<script setup lang="ts">
import type {
  AbsenceFormModel,
} from '@/types/absence';

import {
  formatIsoDateForDisplay,
} from '@/utils/dateUtils';

defineProps<{
  form: Pick<
    AbsenceFormModel,
    'startDate' | 'endDate' | 'ongoing'
  >;
  employeeName: string;
  typeLabel: string;
  daysElapsed: number | null;
  referenceNumber: string;
}>();

const displayValue = (
  value: string,
): string => {
  return (
    !value ||
    value === 'Not selected'
  )
    ? '—'
    : value;
};
</script>

<style
  src="@/styles/absence-summary.css"
  scoped
></style>