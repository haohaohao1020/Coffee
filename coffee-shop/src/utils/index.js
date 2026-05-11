import dayjs from 'dayjs'

export function formatDate(date, format = 'YYYY-MM-DD HH:mm:ss') {
  if (!date) return ''
  return dayjs(date).format(format)
}

export function formatMoney(value) {
  if (value === null || value === undefined) return '¥0.00'
  return `¥${Number(value).toFixed(2)}`
}

export function generateOrderNo() {
  const now = new Date()
  const year = now.getFullYear()
  const month = String(now.getMonth() + 1).padStart(2, '0')
  const day = String(now.getDate()).padStart(2, '0')
  const random = Math.random().toString(36).substr(2, 8).toUpperCase()
  return `${year}${month}${day}${random}`
}

export function parseSpecs(specs) {
  if (!specs) return {}
  try {
    return typeof specs === 'string' ? JSON.parse(specs) : specs
  } catch (e) {
    return {}
  }
}

export function stringifySpecs(specs) {
  if (!specs) return '{}'
  return JSON.stringify(specs)
}

export function debounce(fn, delay = 300) {
  let timer = null
  return function(...args) {
    if (timer) clearTimeout(timer)
    timer = setTimeout(() => {
      fn.apply(this, args)
    }, delay)
  }
}

export function throttle(fn, delay = 300) {
  let last = 0
  return function(...args) {
    const now = Date.now()
    if (now - last > delay) {
      last = now
      fn.apply(this, args)
    }
  }
}

export function downloadFile(url, filename) {
  const link = document.createElement('a')
  link.href = url
  link.download = filename
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
}

export default {
  formatDate,
  formatMoney,
  generateOrderNo,
  parseSpecs,
  stringifySpecs,
  debounce,
  throttle,
  downloadFile
}
