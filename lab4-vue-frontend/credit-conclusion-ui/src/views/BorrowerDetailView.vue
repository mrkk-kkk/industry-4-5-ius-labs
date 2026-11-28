<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { borrowersApi, conclusionsApi } from '../api'
import { errorMessage } from '../api/http'
import { money, date, periodLabel } from '../utils/format'
import ItemCard from '../components/ItemCard.vue'
import AlertMessage from '../components/AlertMessage.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const props = defineProps({ id: { type: String, required: true } })
const router = useRouter()

const borrower = ref(null)
const statements = ref([])
const conclusions = ref([])
const loading = ref(true)
const generating = ref(false)
const error = ref('')
const analystName = ref('Тарабан М. А.')

function load() {
  loading.value = true
  error.value = ''
  Promise.all([
    borrowersApi.get(props.id),
    borrowersApi.statements(props.id),
    borrowersApi.conclusions(props.id),
  ])
    .then(([b, s, c]) => {
      borrower.value = b.data
      statements.value = s.data
      conclusions.value = c.data
    })
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { loading.value = false })
}

// Автоматичне формування проєкту висновку на сервері
function generate() {
  generating.value = true
  error.value = ''
  conclusionsApi.generate(Number(props.id), analystName.value)
    .then((res) => router.push(`/conclusions/${res.data.id}`))
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { generating.value = false })
}

onMounted(load)
watch(() => props.id, load)
</script>

<template>
  <nav aria-label="breadcrumb">
    <ol class="breadcrumb">
      <li class="breadcrumb-item"><RouterLink to="/borrowers">Позичальники</RouterLink></li>
      <li class="breadcrumb-item active">{{ borrower ? borrower.name : '…' }}</li>
    </ol>
  </nav>

  <AlertMessage :message="error" @close="error = ''" />
  <LoadingSpinner v-if="loading" />

  <template v-else-if="borrower">
    <div class="row g-4 mb-4">
      <div class="col-lg-7">
        <div class="card shadow-sm h-100">
          <div class="card-body">
            <h1 class="h4">{{ borrower.legalForm }} {{ borrower.name }}</h1>
            <dl class="row mb-0">
              <dt class="col-sm-4">Код ЄДРПОУ</dt><dd class="col-sm-8 font-monospace">{{ borrower.edrpou }}</dd>
              <dt class="col-sm-4">КВЕД</dt><dd class="col-sm-8">{{ borrower.kved || '—' }}</dd>
              <dt class="col-sm-4">Резидент</dt><dd class="col-sm-8">{{ borrower.resident ? 'так' : 'ні' }}</dd>
              <dt class="col-sm-4">Звітність</dt><dd class="col-sm-8">{{ borrower.statementCount }} період(и)</dd>
            </dl>
          </div>
        </div>
      </div>
      <div class="col-lg-5">
        <div class="card shadow-sm h-100 border-primary">
          <div class="card-body">
            <h2 class="h6">Сформувати проєкт висновку</h2>
            <p class="small text-secondary">
              Сервер візьме останню звітність, розрахує показники, клас позичальника, перевірить
              строки подання звітності та сформує текст висновку.
            </p>
            <div class="input-group">
              <input v-model="analystName" class="form-control" placeholder="Аналітик" />
              <button class="btn btn-primary" :disabled="generating" @click="generate">
                <span v-if="generating" class="spinner-border spinner-border-sm me-1"></span>
                Сформувати
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <h2 class="h5">Фінансова звітність</h2>
    <div class="card shadow-sm mb-4">
      <div class="table-responsive">
        <table class="table table-sm mb-0">
          <thead class="table-light">
            <tr>
              <th>Дата</th><th>Тип</th>
              <th class="text-end">Чистий дохід</th>
              <th class="text-end">EBITDA</th>
              <th class="text-end">Чистий результат</th>
              <th class="text-end d-none d-lg-table-cell">Активи</th>
              <th class="text-end d-none d-lg-table-cell">Фін. борг</th>
              <th class="text-end d-none d-lg-table-cell">Власний капітал</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="s in statements" :key="s.id">
              <td>{{ date(s.periodEnd) }}</td>
              <td>{{ periodLabel(s.periodType) }}</td>
              <td class="text-end">{{ money(s.revenue) }}</td>
              <td class="text-end">{{ money(s.ebitda) }}</td>
              <td class="text-end">{{ money(s.netProfit) }}</td>
              <td class="text-end d-none d-lg-table-cell">{{ money(s.totalAssets) }}</td>
              <td class="text-end d-none d-lg-table-cell">{{ money(s.totalDebt) }}</td>
              <td class="text-end d-none d-lg-table-cell">{{ money(s.equity) }}</td>
            </tr>
            <tr v-if="!statements.length">
              <td colspan="8" class="text-center text-secondary py-3">Звітності немає</td>
            </tr>
          </tbody>
        </table>
      </div>
    </div>

    <h2 class="h5">Кредитні висновки</h2>
    <div v-if="conclusions.length" class="row g-3">
      <div v-for="c in conclusions" :key="c.id" class="col-md-6 col-lg-4">
        <ItemCard :conclusion="c" />
      </div>
    </div>
    <p v-else class="text-secondary">Висновків ще немає.</p>
  </template>
</template>
