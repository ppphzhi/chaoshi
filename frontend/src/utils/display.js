import { API_ORIGIN } from '../api/request'

const DEFAULT_PREVIEW_OBJECT = 'showcase/book-stack.png'

export const PRODUCT_IMAGE_FALLBACK = `/${DEFAULT_PREVIEW_OBJECT}`
export const PREVIEW_IMAGE_FALLBACK = PRODUCT_IMAGE_FALLBACK

export function normalizeImageKey (value) {
  if (!value || value.startsWith('http')) return ''
  if (value.startsWith('/uploads/')) return value.slice('/uploads/'.length)
  if (value.startsWith('/')) return value.slice(1)
  return value
}

export function resolveImageUrl (value, fallback = PRODUCT_IMAGE_FALLBACK) {
  if (!value) return fallback
  if (value.startsWith('http')) {
    try {
      const url = new URL(value)
      if (url.pathname === '/images/view') {
        const objectName = url.searchParams.get('objectName') || ''
        if (objectName.startsWith('showcase/')) return `/${objectName}`
        if (objectName.startsWith('student/')) return `${API_ORIGIN}/images/view?objectName=${encodeURIComponent(objectName)}`
      }
    } catch (error) {
      return value
    }
    return value
  }
  if (value.startsWith('showcase/')) return `/${value}`
  if (value.startsWith('student/')) return `${API_ORIGIN}/images/view?objectName=${encodeURIComponent(value)}`
  if (value.startsWith('/uploads/')) return `${API_ORIGIN}/images/view?objectName=${encodeURIComponent(value.slice('/uploads/'.length))}`
  if (value.startsWith('/images/')) return `${API_ORIGIN}${value}`
  if (value.startsWith('/')) return `${API_ORIGIN}/images/view?objectName=${encodeURIComponent(value.slice(1))}`
  return `${API_ORIGIN}/images/view?objectName=${encodeURIComponent(value)}`
}

export function applyImageFallback (event, fallback = PRODUCT_IMAGE_FALLBACK) {
  const img = event && event.target
  if (!img || img.dataset.fallbackApplied === '1') return
  img.dataset.fallbackApplied = '1'
  img.src = fallback
}

export function formatMoney (value) {
  const amount = Number(value ?? 0)
  if (Number.isNaN(amount)) {
    return '¥0.00'
  }
  return `¥${amount.toFixed(2)}`
}

export function formatTextMap (map, value, fallback = '-') {
  return Object.prototype.hasOwnProperty.call(map, value) ? map[value] : fallback
}
