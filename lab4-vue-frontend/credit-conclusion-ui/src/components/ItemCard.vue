<script setup>
import { statusLabel, statusColor, riskLabel, riskColor, date, dateTime } from '../utils/format'

/** Картка проєкту кредитного висновку для списків. */
defineProps({
  conclusion: { type: Object, required: true },
})
</script>

<template>
  <div class="card h-100 shadow-sm">
    <div class="card-header d-flex justify-content-between align-items-center">
      <span class="fw-semibold text-truncate me-2">{{ conclusion.borrowerName }}</span>
      <span :class="`badge text-bg-${statusColor(conclusion.status)}`">{{ statusLabel(conclusion.status) }}</span>
    </div>
    <div class="card-body">
      <div class="d-flex align-items-baseline mb-2">
        <span :class="`badge text-bg-${riskColor(conclusion.riskClass)} fs-6 me-2`">Клас {{ conclusion.riskClass }}</span>
        <span class="text-secondary small">{{ riskLabel(conclusion.riskClass) }}</span>
      </div>
      <p class="mb-1 small">Бали: <strong>{{ conclusion.scoreTotal }}</strong> з {{ conclusion.maxScore }}</p>
      <p class="mb-1 small">Звітність станом на {{ date(conclusion.statementPeriodEnd) }}</p>
      <p v-if="conclusion.missingAnnualStatement" class="mb-0 small text-danger">
        Відсутня річна звітність ({{ conclusion.overdueDays }} дн. прострочення)
      </p>
    </div>
    <div class="card-footer bg-transparent d-flex justify-content-between align-items-center">
      <span class="text-secondary small">{{ dateTime(conclusion.createdAt) }}</span>
      <RouterLink :to="`/conclusions/${conclusion.id}`" class="btn btn-sm btn-outline-primary">Відкрити</RouterLink>
    </div>
  </div>
</template>
