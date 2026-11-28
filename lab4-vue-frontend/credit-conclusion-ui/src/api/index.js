import http from './http'

/** Позичальники: повний CRUD */
export const borrowersApi = {
  list: (q) => http.get('/borrowers', { params: q ? { q } : {} }),
  get: (id) => http.get(`/borrowers/${id}`),
  statements: (id) => http.get(`/borrowers/${id}/statements`),
  conclusions: (id) => http.get(`/borrowers/${id}/conclusions`),
  create: (data) => http.post('/borrowers', data),
  update: (id, data) => http.put(`/borrowers/${id}`, data),
  remove: (id) => http.delete(`/borrowers/${id}`),
}

/** Проєкти кредитних висновків */
export const conclusionsApi = {
  list: (status) => http.get('/conclusions', { params: status ? { status } : {} }),
  get: (id) => http.get(`/conclusions/${id}`),
  generate: (borrowerId, analystName) => http.post('/conclusions', { borrowerId, analystName }),
  update: (id, data) => http.put(`/conclusions/${id}`, data),
  remove: (id) => http.delete(`/conclusions/${id}`),
}
