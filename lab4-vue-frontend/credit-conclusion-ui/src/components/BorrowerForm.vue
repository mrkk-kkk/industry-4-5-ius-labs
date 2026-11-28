<script setup>
import { reactive, computed, watch } from 'vue'

/** Форма додавання / редагування позичальника. */
const props = defineProps({
  borrower: { type: Object, default: null },
  saving: { type: Boolean, default: false },
})
const emit = defineEmits(['save', 'cancel'])

const empty = { edrpou: '', name: '', legalForm: 'ТОВ', kved: '', resident: true }
const form = reactive({ ...empty })

watch(() => props.borrower, (b) => {
  Object.assign(form, b ? {
    edrpou: b.edrpou, name: b.name, legalForm: b.legalForm || '', kved: b.kved || '', resident: b.resident,
  } : empty)
}, { immediate: true })

const edrpouValid = computed(() => /^(\d{8}|\d{10})$/.test(form.edrpou))
const nameValid = computed(() => form.name.trim().length > 0)
const valid = computed(() => edrpouValid.value && nameValid.value)

function submit() {
  if (!valid.value) return
  emit('save', { ...form, name: form.name.trim() })
}
</script>

<template>
  <div class="card shadow-sm mb-4">
    <div class="card-header fw-semibold">
      {{ borrower ? 'Редагування позичальника' : 'Новий позичальник' }}
    </div>
    <div class="card-body">
      <form class="row g-3" @submit.prevent="submit" novalidate>
        <div class="col-md-3">
          <label class="form-label">Код ЄДРПОУ</label>
          <input v-model="form.edrpou" class="form-control" :class="{ 'is-invalid': form.edrpou && !edrpouValid }"
                 maxlength="10" placeholder="8 або 10 цифр" />
          <div class="invalid-feedback">Має містити 8 або 10 цифр</div>
        </div>
        <div class="col-md-5">
          <label class="form-label">Назва</label>
          <input v-model="form.name" class="form-control" maxlength="200" placeholder="«Назва підприємства»" />
        </div>
        <div class="col-md-2">
          <label class="form-label">Форма</label>
          <select v-model="form.legalForm" class="form-select">
            <option>ТОВ</option>
            <option>ПП</option>
            <option>АТ</option>
            <option>ПрАТ</option>
            <option>ФГ</option>
          </select>
        </div>
        <div class="col-md-2">
          <label class="form-label">КВЕД</label>
          <input v-model="form.kved" class="form-control" maxlength="10" placeholder="01.11" />
        </div>
        <div class="col-12">
          <div class="form-check form-switch">
            <input id="resident" v-model="form.resident" class="form-check-input" type="checkbox" />
            <label for="resident" class="form-check-label">Резидент України</label>
          </div>
        </div>
        <div class="col-12 d-flex gap-2">
          <button type="submit" class="btn btn-primary" :disabled="!valid || saving">
            <span v-if="saving" class="spinner-border spinner-border-sm me-1"></span>
            Зберегти
          </button>
          <button type="button" class="btn btn-outline-secondary" @click="emit('cancel')">Скасувати</button>
        </div>
      </form>
    </div>
  </div>
</template>
