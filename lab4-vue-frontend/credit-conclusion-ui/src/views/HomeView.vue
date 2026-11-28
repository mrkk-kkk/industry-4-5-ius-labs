<script setup>
import { ref, computed, onMounted } from 'vue'
import { borrowersApi, conclusionsApi } from '../api'
import { errorMessage } from '../api/http'
import ItemCard from '../components/ItemCard.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'
import AlertMessage from '../components/AlertMessage.vue'

const borrowers = ref([])
const conclusions = ref([])
const loading = ref(true)
const error = ref('')
const online = ref(null)

const count = (status) => conclusions.value.filter((c) => c.status === status).length
const recent = computed(() => conclusions.value.slice(0, 3))

const stats = computed(() => [
  { label: 'Позичальники', value: borrowers.value.length, color: 'primary' },
  { label: 'Висновки всього', value: conclusions.value.length, color: 'dark' },
  { label: 'Чернетки', value: count('DRAFT'), color: 'secondary' },
  { label: 'Затверджено', value: count('APPROVED'), color: 'success' },
])

function load() {
  loading.value = true
  error.value = ''
  Promise.all([borrowersApi.list(), conclusionsApi.list()])
    .then(([b, c]) => {
      borrowers.value = b.data
      conclusions.value = c.data
      online.value = true
    })
    .catch((e) => {
      online.value = false
      error.value = errorMessage(e)
    })
    .finally(() => { loading.value = false })
}

onMounted(load)
</script>

<template>
  <section class="p-4 p-md-5 mb-4 bg-white rounded-3 shadow-sm">
    <div class="row align-items-center g-4">
      <div class="col-lg-8">
        <h1 class="h2 fw-bold">Формування проєктів кредитних висновків</h1>
        <p class="lead text-secondary mb-3">
          Система збирає фінансову звітність позичальників, автоматично розраховує показники
          й клас позичальника та формує текст проєкту кредитного висновку для перевірки аналітиком.
        </p>
        <div class="d-flex flex-wrap gap-2">
          <RouterLink to="/borrowers" class="btn btn-primary">Позичальники</RouterLink>
          <RouterLink to="/conclusions" class="btn btn-outline-primary">Кредитні висновки</RouterLink>
        </div>
      </div>
      <div class="col-lg-4">
        <div class="border rounded-3 p-3 small">
          <div class="fw-semibold mb-1">Стан сервера</div>
          <span v-if="online === null" class="text-secondary">перевірка…</span>
          <span v-else-if="online" class="text-success">● Spring Boot API доступний</span>
          <span v-else class="text-danger">● Немає зв’язку з API</span>
          <button class="btn btn-sm btn-link px-0 d-block" @click="load">Оновити</button>
        </div>
      </div>
    </div>
  </section>

  <AlertMessage :message="error" @close="error = ''" />
  <LoadingSpinner v-if="loading" />

  <template v-else-if="online">
    <div class="row g-3 mb-4">
      <div v-for="s in stats" :key="s.label" class="col-6 col-md-3">
        <div class="card shadow-sm h-100">
          <div class="card-body">
            <div :class="`stat-value text-${s.color}`">{{ s.value }}</div>
            <div class="text-secondary small">{{ s.label }}</div>
          </div>
        </div>
      </div>
    </div>

    <div class="d-flex justify-content-between align-items-center mb-3">
      <h2 class="h5 mb-0">Останні висновки</h2>
      <RouterLink to="/conclusions" class="small">Усі висновки</RouterLink>
    </div>
    <div v-if="recent.length" class="row g-3">
      <div v-for="c in recent" :key="c.id" class="col-md-6 col-lg-4">
        <ItemCard :conclusion="c" />
      </div>
    </div>
    <p v-else class="text-secondary">Висновків ще немає. Сформуйте перший на сторінці позичальника.</p>
  </template>
</template>
