<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { conclusionsApi } from '../api'
import { errorMessage } from '../api/http'
import { ratio, percent, date, dateTime, statusLabel, statusColor, riskLabel, riskColor, STATUSES } from '../utils/format'
import AlertMessage from '../components/AlertMessage.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const props = defineProps({ id: { type: String, required: true } })
const router = useRouter()

const c = ref(null)
const loading = ref(true)
const saving = ref(false)
const error = ref('')
const success = ref('')
const form = reactive({ text: '', status: 'DRAFT', analystName: '', analystComment: '' })

const locked = computed(() => c.value?.status === 'APPROVED')

const indicators = computed(() => {
  const i = c.value?.indicators || {}
  return [
    { label: 'Коефіцієнт поточної ліквідності', value: ratio(i.currentRatio) },
    { label: 'Фінансовий борг / EBITDA', value: ratio(i.debtToEbitda) },
    { label: 'Коефіцієнт автономії', value: ratio(i.equityRatio) },
    { label: 'Рентабельність активів', value: percent(i.roa) },
    { label: 'Чиста рентабельність продажів', value: percent(i.netMargin) },
    { label: 'Динаміка виручки', value: percent(i.revenueGrowth) },
  ]
})

function fill(data) {
  c.value = data
  Object.assign(form, {
    text: data.text,
    status: data.status,
    analystName: data.analystName || '',
    analystComment: data.analystComment || '',
  })
}

function load() {
  loading.value = true
  conclusionsApi.get(props.id)
    .then((res) => fill(res.data))
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { loading.value = false })
}

function save() {
  saving.value = true
  error.value = ''
  success.value = ''
  conclusionsApi.update(props.id, { ...form })
    .then((res) => {
      fill(res.data)
      success.value = `Висновок збережено, статус: ${statusLabel(res.data.status)}.`
    })
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { saving.value = false })
}

function remove() {
  if (!window.confirm('Видалити цей проєкт висновку?')) return
  conclusionsApi.remove(props.id)
    .then(() => router.push('/conclusions'))
    .catch((e) => { error.value = errorMessage(e) })
}

onMounted(load)
</script>

<template>
  <nav aria-label="breadcrumb">
    <ol class="breadcrumb">
      <li class="breadcrumb-item"><RouterLink to="/conclusions">Кредитні висновки</RouterLink></li>
      <li class="breadcrumb-item active">Висновок № {{ id }}</li>
    </ol>
  </nav>

  <AlertMessage :message="error" @close="error = ''" />
  <AlertMessage type="success" :message="success" @close="success = ''" />
  <LoadingSpinner v-if="loading" />

  <template v-else-if="c">
    <div class="d-flex flex-wrap align-items-center gap-2 mb-3">
      <h1 class="h4 mb-0 me-2">
        <RouterLink :to="`/borrowers/${c.borrowerId}`" class="text-decoration-none">{{ c.borrowerName }}</RouterLink>
      </h1>
      <span :class="`badge text-bg-${statusColor(c.status)}`">{{ statusLabel(c.status) }}</span>
      <span class="badge text-bg-light border">{{ c.source === 'LLM' ? `LLM: ${c.llmModel}` : 'Шаблон' }}</span>
    </div>

    <div class="row g-4">
      <div class="col-lg-4">
        <div class="card shadow-sm mb-3">
          <div class="card-body text-center">
            <div :class="`display-5 fw-bold text-${riskColor(c.riskClass)}`">{{ c.riskClass }}</div>
            <div class="fw-semibold">клас позичальника</div>
            <div class="text-secondary small mb-2">{{ riskLabel(c.riskClass) }}</div>
            <div class="small">Бальна оцінка: <strong>{{ c.scoreTotal }}</strong> з {{ c.maxScore }}</div>
            <div class="progress mt-2" role="progressbar" :aria-valuenow="c.scoreTotal" aria-valuemin="0" :aria-valuemax="c.maxScore">
              <div :class="`progress-bar bg-${riskColor(c.riskClass)}`" :style="{ width: (c.scoreTotal / c.maxScore * 100) + '%' }"></div>
            </div>
          </div>
        </div>

        <div v-if="c.missingAnnualStatement" class="alert alert-danger small">
          Ознака «Відсутність фінансової звітності»: прострочення {{ c.overdueDays }} дн. Клас погіршено на один рівень.
        </div>

        <div class="card shadow-sm">
          <div class="card-header small fw-semibold">Показники (звітність на {{ date(c.statementPeriodEnd) }})</div>
          <ul class="list-group list-group-flush small">
            <li v-for="i in indicators" :key="i.label" class="list-group-item d-flex justify-content-between">
              <span>{{ i.label }}</span><strong>{{ i.value }}</strong>
            </li>
          </ul>
        </div>
      </div>

      <div class="col-lg-8">
        <div class="card shadow-sm">
          <div class="card-header d-flex justify-content-between small">
            <span class="fw-semibold">Текст проєкту висновку</span>
            <span class="text-secondary">створено {{ dateTime(c.createdAt) }}</span>
          </div>
          <div class="card-body">
            <form @submit.prevent="save">
              <textarea v-model="form.text" class="form-control mb-3" rows="12" :disabled="locked"></textarea>
              <div class="row g-3 mb-3">
                <div class="col-md-4">
                  <label class="form-label small">Статус</label>
                  <select v-model="form.status" class="form-select" :disabled="locked">
                    <option v-for="(s, key) in STATUSES" :key="key" :value="key">{{ s.label }}</option>
                  </select>
                </div>
                <div class="col-md-8">
                  <label class="form-label small">Аналітик</label>
                  <input v-model="form.analystName" class="form-control" :disabled="locked" />
                </div>
                <div class="col-12">
                  <label class="form-label small">Коментар аналітика</label>
                  <input v-model="form.analystComment" class="form-control" :disabled="locked" />
                </div>
              </div>
              <p v-if="locked" class="small text-success mb-0">Висновок затверджено, редагування та видалення заблоковано.</p>
              <div v-else class="d-flex gap-2">
                <button type="submit" class="btn btn-primary" :disabled="saving || !form.text.trim()">
                  <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
                  Зберегти
                </button>
                <button type="button" class="btn btn-outline-danger ms-auto" @click="remove">Видалити</button>
              </div>
            </form>
          </div>
        </div>
      </div>
    </div>
  </template>
</template>
