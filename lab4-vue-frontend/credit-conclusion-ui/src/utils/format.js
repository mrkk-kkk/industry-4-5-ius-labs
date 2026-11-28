const num2 = new Intl.NumberFormat('uk-UA', { minimumFractionDigits: 2, maximumFractionDigits: 2 })

export const money = (v) => (v == null ? '—' : num2.format(v) + ' грн')
export const ratio = (v) => (v == null ? 'н/д' : num2.format(v))
export const percent = (v) => (v == null ? 'н/д' : num2.format(v * 100) + ' %')

export function date(v) {
  if (!v) return '—'
  const d = new Date(v)
  return d.toLocaleDateString('uk-UA')
}

export function dateTime(v) {
  if (!v) return '—'
  const d = new Date(v)
  return d.toLocaleString('uk-UA', { dateStyle: 'short', timeStyle: 'short' })
}

export const STATUSES = {
  DRAFT: { label: 'Чернетка', color: 'secondary' },
  UNDER_REVIEW: { label: 'На перевірці', color: 'warning' },
  APPROVED: { label: 'Затверджено', color: 'success' },
  REJECTED: { label: 'Відхилено', color: 'danger' },
}

export const statusLabel = (s) => STATUSES[s]?.label || s
export const statusColor = (s) => STATUSES[s]?.color || 'secondary'

const RISK = {
  1: { label: 'мінімальний ризик', color: 'success' },
  2: { label: 'низький ризик', color: 'primary' },
  3: { label: 'помірний ризик', color: 'info' },
  4: { label: 'підвищений ризик', color: 'warning' },
  5: { label: 'високий ризик', color: 'danger' },
}

export const riskLabel = (c) => RISK[c]?.label || ''
export const riskColor = (c) => RISK[c]?.color || 'secondary'

export const periodLabel = (t) => (t === 'ANNUAL' ? 'Річна' : 'Проміжна')
