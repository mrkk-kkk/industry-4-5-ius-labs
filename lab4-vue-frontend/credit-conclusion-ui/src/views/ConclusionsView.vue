<script setup>
import { ref, onMounted } from 'vue'
import { conclusionsApi } from '../api'
import { errorMessage } from '../api/http'
import { STATUSES } from '../utils/format'
import ItemCard from '../components/ItemCard.vue'
import AlertMessage from '../components/AlertMessage.vue'
import LoadingSpinner from '../components/LoadingSpinner.vue'

const conclusions = ref([])
const loading = ref(true)
const error = ref('')
const status = ref('')

const filters = [{ value: '', label: 'Усі' }, ...Object.entries(STATUSES).map(([value, s]) => ({ value, label: s.label }))]

function load() {
  loading.value = true
  error.value = ''
  conclusionsApi.list(status.value)
    .then((res) => { conclusions.value = res.data })
    .catch((e) => { error.value = errorMessage(e) })
    .finally(() => { loading.value = false })
}

function setFilter(value) {
  status.value = value
  load()
}

onMounted(load)
</script>

<template>
  <div class="d-flex flex-wrap justify-content-between align-items-center gap-2 mb-3">
    <h1 class="h3 mb-0">Кредитні висновки</h1>
    <div class="btn-group flex-wrap" role="group">
      <button v-for="f in filters" :key="f.value" type="button"
              :class="['btn btn-sm', status === f.value ? 'btn-primary' : 'btn-outline-primary']"
              @click="setFilter(f.value)">
        {{ f.label }}
      </button>
    </div>
  </div>

  <AlertMessage :message="error" @close="error = ''" />
  <LoadingSpinner v-if="loading" />

  <div v-else-if="conclusions.length" class="row g-3">
    <div v-for="c in conclusions" :key="c.id" class="col-md-6 col-lg-4">
      <ItemCard :conclusion="c" />
    </div>
  </div>
  <p v-else-if="!error" class="text-secondary">Висновків з таким статусом немає.</p>
</template>
