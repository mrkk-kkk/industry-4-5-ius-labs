<script setup>
defineProps({ text: { type: String, default: 'Завантаження…' } })
</script>

<template>
  <div class="d-flex align-items-center text-secondary py-4">
    <div class="spinner-border spinner-border-sm me-2" role="status"></div>
    {{ text }}
  </div>
</template>
