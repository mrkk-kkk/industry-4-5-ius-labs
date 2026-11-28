<script setup>
import { ref, onMounted } from 'vue'
import { borrowersApi } from '../api'
import { errorMessage } from '../api/http'
import BorrowerForm from '../components/BorrowerForm.vue'
import AlertMessage from '../components/AlertMessage.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'

// Сторінка CRUD-операцій для сутності «Позичальник»
const borrowers = ref([])
const loading = ref(true)
const saving = ref(false)
const error = ref('')
const success = ref('')
const query = ref('')

const formOpen = ref(false)
const editing = ref(null) // null означає режим додавання

function load() {
  loading.value = true
  borrowersApi.list(query.value.trim())
    .then((res) => { borrowers.value = res.data })
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { loading.value = false })
}

function openCreate() {
  editing.value = null
  formOpen.value = true
  success.value = ''
}

function openEdit(b) {
  editing.value = b
  formOpen.value = true
  success.value = ''
}

function closeForm() {
  formOpen.value = false
  editing.value = null
}

function save(data) {
  saving.value = true
  error.value = ''
  const request = editing.value
    ? borrowersApi.update(editing.value.id, data)
    : borrowersApi.create(data)

  request
    .then((res) => {
      success.value = editing.value
        ? `Позичальника ${res.data.name} оновлено.`
        : `Позичальника ${res.data.name} додано (id ${res.data.id}).`
      closeForm()
      load()
    })
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { saving.value = false })
}

function remove(b) {
  if (!window.confirm(`Видалити позичальника ${b.name} разом зі звітністю та висновками?`)) return
  error.value = ''
  borrowersApi.remove(b.id)
    .then(() => {
      success.value = `Позичальника ${b.name} видалено.`
      load()
    })
    .catch((e) => { error.value = errorMessage(e) })
}

onMounted(load)
</script>

<template>
  <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0">Позичальники</h1>
    <button v-if="!formOpen" class="btn btn-primary" @click="openCreate">+ Додати позичальника</button>
  </div>

  <AlertMessage :message="error" @close="error = ''" />
  <AlertMessage type="success" :message="success" @close="success = ''" />

  <BorrowerForm v-if="formOpen" :borrower="editing" :saving="saving" @save="save" @cancel="closeForm" />

  <form class="row g-2 mb-3" @submit.prevent="load">
    <div class="col-sm-8 col-md-6">
      <input v-model="query" class="form-control" placeholder="Пошук за назвою або ЄДРПОУ" />
    </div>
    <div class="col-auto">
      <button class="btn btn-outline-primary" type="submit">Знайти</button>
    </div>
  </form>

  <LoadingSpinner v-if="loading" />
  <div v-else class="card shadow-sm">
    <div class="table-responsive">
      <table class="table table-hover mb-0">
        <thead class="table-light">
          <tr>
            <th>ЄДРПОУ</th>
            <th>Назва</th>
            <th class="d-none d-md-table-cell">КВЕД</th>
            <th class="d-none d-md-table-cell">Резидент</th>
            <th class="text-center">Звітність</th>
            <th class="text-end">Дії</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="b in borrowers" :key="b.id">
            <td class="font-monospace">{{ b.edrpou }}</td>
            <td>
              <RouterLink :to="`/borrowers/${b.id}`">{{ b.legalForm }} {{ b.name }}</RouterLink>
            </td>
            <td class="d-none d-md-table-cell">{{ b.kved || '—' }}</td>
            <td class="d-none d-md-table-cell">{{ b.resident ? 'так' : 'ні' }}</td>
            <td class="text-center">{{ b.statementCount }}</td>
            <td class="text-end text-nowrap">
              <button class="btn btn-sm btn-outline-secondary me-1" @click="openEdit(b)">Редагувати</button>
              <button class="btn btn-sm btn-outline-danger" @click="remove(b)">Видалити</button>
            </td>
          </tr>
          <tr v-if="!borrowers.length">
            <td colspan="6" class="text-center text-secondary py-4">Позичальників не знайдено</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>
