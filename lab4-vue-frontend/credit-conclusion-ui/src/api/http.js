import axios from 'axios'

/** Єдиний axios-клієнт для звернень до Spring Boot REST API. */
const http = axios.create({
  baseURL: import.meta.env.VITE_API_URL || 'http://localhost:8080/api',
  timeout: 15000,
  headers: { 'Content-Type': 'application/json' },
})

/**
 * Перетворює помилку axios на зрозуміле повідомлення.
 * Без response означає, що сервер недоступний (не запущений, CORS або мережа).
 */
export function errorMessage(error) {
  if (!error.response) {
    return 'Немає зв’язку з сервером. Перевірте, чи запущено Spring Boot застосунок на http://localhost:8080.'
  }
  const data = error.response.data || {}
  const fieldErrors = data.errors || (data.properties && data.properties.errors)
  if (fieldErrors && Object.keys(fieldErrors).length) {
    return 'Помилка валідації: ' + Object.entries(fieldErrors).map(([f, m]) => `${f} ${m}`).join('; ')
  }
  return data.detail || `Помилка сервера (код ${error.response.status})`
}

export default http
