<script setup>
const stack = [
  { layer: 'Клієнт', items: 'Vue 3 (Composition API), Vite, vue-router, axios, Bootstrap 5' },
  { layer: 'Сервер', items: 'Java 21, Spring Boot 4 (Web MVC, Data JPA, Validation), Lombok' },
  { layer: 'База даних', items: 'PostgreSQL 17, схема створюється Hibernate автоматично' },
  { layer: 'Генерація тексту', items: 'LLM через OpenAI-compatible API або шаблонний генератор' },
]

const flow = [
  'Користувач відкриває Vue-інтерфейс у браузері.',
  'Клієнт надсилає HTTP-запит через axios до Spring Boot REST API.',
  'Spring Boot звертається до PostgreSQL через Spring Data JPA.',
  'Дані повертаються у форматі JSON і динамічно відображаються на сторінці.',
]
</script>

<template>
  <h1 class="h3 mb-3">Про проєкт</h1>

  <div class="row g-4">
    <div class="col-lg-7">
      <div class="card shadow-sm mb-4">
        <div class="card-body">
          <h2 class="h5">Призначення</h2>
          <p>
            Застосунок є прототипом інформаційної системи формування проєктів кредитних висновків
            щодо юридичних осіб із застосуванням великих мовних моделей. Система збирає фінансову
            звітність позичальників, автоматично розраховує фінансові показники, бальну оцінку та клас
            позичальника, контролює строки подання річної звітності й формує текст висновку, який
            кредитний аналітик перевіряє, редагує та затверджує.
          </p>
          <h2 class="h5">Індустрія 4.0</h2>
          <ul class="mb-0">
            <li><strong>Збір та обробка даних:</strong> фінансова звітність надходить через API і зберігається в БД.</li>
            <li><strong>Автоматизація:</strong> розрахунок показників, класу та формування тексту висновку без участі людини.</li>
            <li><strong>Цифровізація послуги:</strong> кредитний аналіз із цифровим життєвим циклом документа.</li>
          </ul>
        </div>
      </div>

      <div class="card shadow-sm">
        <div class="card-body">
          <h2 class="h5">Взаємодія клієнт-сервер</h2>
          <ol class="mb-0">
            <li v-for="s in flow" :key="s">{{ s }}</li>
          </ol>
        </div>
      </div>
    </div>

    <div class="col-lg-5">
      <div class="card shadow-sm mb-4">
        <div class="card-header fw-semibold">Технологічний стек</div>
        <table class="table mb-0">
          <tbody>
            <tr v-for="s in stack" :key="s.layer">
              <th class="text-nowrap">{{ s.layer }}</th>
              <td>{{ s.items }}</td>
            </tr>
          </tbody>
        </table>
      </div>
      <div class="card shadow-sm">
        <div class="card-body small">
          <div><strong>Автор:</strong> Тарабан Марк Антонович, група ІУС-601</div>
          <div><strong>Дисципліна:</strong> Технології Індустрії 4.0, 5.0 в інформаційних управляючих системах</div>
          <div><strong>КНЕУ ім. Вадима Гетьмана</strong>, 2026</div>
        </div>
      </div>
    </div>
  </div>
</template>
