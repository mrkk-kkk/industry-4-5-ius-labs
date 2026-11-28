<script setup>
defineProps({
  type: { type: String, default: 'danger' },
  message: { type: String, default: '' },
})
defineEmits(['close'])
</script>

<template>
  <div v-if="message" :class="`alert alert-${type} alert-dismissible`" role="alert">
    {{ message }}
    <button type="button" class="btn-close" aria-label="Закрити" @click="$emit('close')"></button>
  </div>
</template>
