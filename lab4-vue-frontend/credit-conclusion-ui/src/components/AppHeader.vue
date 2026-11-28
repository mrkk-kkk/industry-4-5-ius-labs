<script setup>
const links = [
  { to: '/', label: 'Головна' },
  { to: '/borrowers', label: 'Позичальники' },
  { to: '/conclusions', label: 'Кредитні висновки' },
  { to: '/about', label: 'Про проєкт' },
]
</script>

<template>
  <header>
    <nav class="navbar navbar-expand-lg navbar-dark bg-primary shadow-sm">
      <div class="container">
        <RouterLink class="navbar-brand fw-semibold" to="/">
          <img src="/favicon.svg" alt="" width="26" height="26" class="me-2 align-text-bottom" />
          Кредитні висновки
        </RouterLink>
        <button class="navbar-toggler" type="button" data-bs-toggle="collapse" data-bs-target="#mainNav"
                aria-controls="mainNav" aria-expanded="false" aria-label="Меню">
          <span class="navbar-toggler-icon"></span>
        </button>
        <div id="mainNav" class="collapse navbar-collapse">
          <ul class="navbar-nav ms-auto">
            <li v-for="l in links" :key="l.to" class="nav-item">
              <RouterLink class="nav-link" :to="l.to">{{ l.label }}</RouterLink>
            </li>
          </ul>
        </div>
      </div>
    </nav>
  </header>
</template>
