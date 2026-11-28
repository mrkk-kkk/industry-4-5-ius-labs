import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'

const routes = [
  { path: '/', name: 'home', component: HomeView, meta: { title: 'Головна' } },
  { path: '/borrowers', name: 'borrowers', component: () => import('../views/BorrowersView.vue'), meta: { title: 'Позичальники' } },
  { path: '/borrowers/:id', name: 'borrower', component: () => import('../views/BorrowerDetailView.vue'), props: true, meta: { title: 'Позичальник' } },
  { path: '/conclusions', name: 'conclusions', component: () => import('../views/ConclusionsView.vue'), meta: { title: 'Кредитні висновки' } },
  { path: '/conclusions/:id', name: 'conclusion', component: () => import('../views/ConclusionDetailView.vue'), props: true, meta: { title: 'Висновок' } },
  { path: '/about', name: 'about', component: () => import('../views/AboutView.vue'), meta: { title: 'Про проєкт' } },
  { path: '/:pathMatch(.*)*', name: 'not-found', component: () => import('../views/NotFoundView.vue'), meta: { title: 'Сторінку не знайдено' } },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  linkActiveClass: 'active',
  scrollBehavior: () => ({ top: 0 }),
})

router.afterEach((to) => {
  document.title = `${to.meta.title || ''} · Кредитні висновки`
})

export default router
