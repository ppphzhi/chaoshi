const finePointer = window.matchMedia('(pointer: fine)')

const state = {
  cursor: { x: window.innerWidth / 2, y: window.innerHeight / 2 },
  ring: { x: window.innerWidth / 2, y: window.innerHeight / 2 },
  hoverTarget: null,
  nav: null,
  navIndicator: null,
  tabBlobs: new WeakMap(),
  boundInputs: new WeakSet(),
  boundSelects: new WeakSet(),
  boundTabButtons: new WeakSet(),
  boundNavItems: new WeakSet(),
  observer: null,
  mutationObserver: null,
  refreshTimer: 0,
  raf: 0,
  cursorBound: false
}

const clickableSelector = [
  'a',
  'button',
  'input',
  'select',
  'textarea',
  'label',
  '.btn',
  '.link',
  '.product-card',
  '.utility-card',
  '.upload-chip',
  '[role="button"]'
].join(',')

function createLayer (className) {
  let el = document.querySelector(`.${className}`)
  if (!el) {
    el = document.createElement('div')
    el.className = className
    document.body.appendChild(el)
  }
  return el
}

function ensureChrome () {
  createLayer('cursor-dot')
  createLayer('cursor-ring')
  createLayer('hover-spotlight')
}

function nearestClickable (target) {
  return target && target.closest ? target.closest(clickableSelector) : null
}

function onPointerMove (event) {
  state.cursor.x = event.clientX
  state.cursor.y = event.clientY
  document.documentElement.style.setProperty('--cursor-x', `${event.clientX}px`)
  document.documentElement.style.setProperty('--cursor-y', `${event.clientY}px`)

  const target = nearestClickable(event.target)
  if (target !== state.hoverTarget) {
    if (state.hoverTarget) state.hoverTarget.classList.remove('is-magnetic')
    state.hoverTarget = target
    document.body.classList.toggle('is-hovering-interactive', Boolean(target))
    if (target) target.classList.add('is-magnetic')
  }
}

function onPointerDown (event) {
  const button = event.target.closest && event.target.closest('.btn, button')
  if (!button || button.disabled) return

  button.classList.remove('is-pressing')
  void button.offsetWidth
  button.classList.add('is-pressing')

  const rect = button.getBoundingClientRect()
  const ripple = document.createElement('span')
  ripple.className = 'btn-ripple'
  ripple.style.left = `${event.clientX - rect.left}px`
  ripple.style.top = `${event.clientY - rect.top}px`
  button.appendChild(ripple)
  setTimeout(() => ripple.remove(), 640)
  setTimeout(() => button.classList.remove('is-pressing'), 360)

  const deletable = button.classList.contains('motion-delete') || button.dataset.motion === 'delete'
  if (deletable) {
    const item = button.closest('article, tr, .thumb')
    if (item) {
      item.classList.remove('is-deleting')
      void item.offsetWidth
      item.classList.add('is-deleting')
      setTimeout(() => item.classList.remove('is-deleting'), 620)
    }
  }
}

function updateCursor () {
  const dot = document.querySelector('.cursor-dot')
  const ring = document.querySelector('.cursor-ring')
  if (!dot || !ring) return

  let targetX = state.cursor.x
  let targetY = state.cursor.y
  if (state.hoverTarget && state.hoverTarget.isConnected) {
    const rect = state.hoverTarget.getBoundingClientRect()
    const centerX = rect.left + rect.width / 2
    const centerY = rect.top + rect.height / 2
    targetX = state.cursor.x + (centerX - state.cursor.x) * 0.34
    targetY = state.cursor.y + (centerY - state.cursor.y) * 0.34
  }

  state.ring.x += (targetX - state.ring.x) * 0.18
  state.ring.y += (targetY - state.ring.y) * 0.18
  dot.style.transform = `translate3d(${targetX}px, ${targetY}px, 0) translate(-50%, -50%)`
  ring.style.transform = `translate3d(${state.ring.x}px, ${state.ring.y}px, 0) translate(-50%, -50%)`
  state.raf = requestAnimationFrame(updateCursor)
}

function setupCursor () {
  if (!finePointer.matches) return
  ensureChrome()
  if (!state.cursorBound) {
    document.addEventListener('pointermove', onPointerMove, { passive: true })
    document.addEventListener('pointerdown', onPointerDown)
    state.cursorBound = true
  }
  cancelAnimationFrame(state.raf)
  state.raf = requestAnimationFrame(updateCursor)
}

function updateNavIndicator (target) {
  if (!state.nav || !state.navIndicator || !target) return
  const navRect = state.nav.getBoundingClientRect()
  const rect = target.getBoundingClientRect()
  state.navIndicator.style.width = `${rect.width}px`
  state.navIndicator.style.transform = `translate3d(${rect.left - navRect.left}px, 0, 0)`
}

function setupNav () {
  state.nav = document.querySelector('.nav-links')
  if (!state.nav) return
  state.navIndicator = state.nav.querySelector('.nav-indicator')
  if (!state.navIndicator) {
    state.navIndicator = document.createElement('span')
    state.navIndicator.className = 'nav-indicator'
    state.nav.appendChild(state.navIndicator)
  }

  const active = state.nav.querySelector('.router-link-exact-active') || state.nav.querySelector('a, button')
  updateNavIndicator(active)

  state.nav.querySelectorAll('a, button').forEach(item => {
    if (state.boundNavItems.has(item)) return
    item.addEventListener('pointerenter', () => updateNavIndicator(item))
    item.addEventListener('focus', () => updateNavIndicator(item))
    state.boundNavItems.add(item)
  })

  if (!state.nav.dataset.motionBound) {
    state.nav.addEventListener('pointerleave', () => updateNavIndicator(state.nav.querySelector('.router-link-exact-active')))
    state.nav.dataset.motionBound = 'true'
  }
}

function setupReveal () {
  if (state.observer) state.observer.disconnect()
  const items = document.querySelectorAll('.tile, .product-card, .utility-card, .table-wrap, .empty, .form, .hero-visual, .product-visual, .login-panel, .login-device, .upload-chip, .thumb')
  state.observer = new IntersectionObserver(entries => {
    entries.forEach(entry => {
      if (entry.isIntersecting) entry.target.classList.add('is-visible')
    })
  }, { threshold: 0.16, rootMargin: '0px 0px -8% 0px' })
  items.forEach(item => {
    item.classList.add('reveal-on-scroll')
    state.observer.observe(item)
  })
}

function progressFor (el) {
  const rect = el.getBoundingClientRect()
  const range = window.innerHeight + rect.height
  return Math.min(1, Math.max(0, (window.innerHeight - rect.top) / range))
}

function updateScrollEffects () {
  document.querySelectorAll('.tile').forEach(tile => {
    const rect = tile.getBoundingClientRect()
    tile.style.setProperty('--parallax-back', `${rect.top * -0.03}px`)
    tile.style.setProperty('--parallax-front', `${rect.top * 0.08}px`)
  })
  document.querySelectorAll('.hero-title, .page-title, .section-title').forEach(title => {
    title.classList.add('liquid-title')
    title.style.setProperty('--fill', `${Math.round(progressFor(title) * 100)}%`)
  })
}

function setupInputs () {
  document.querySelectorAll('input, select, textarea').forEach(field => {
    if (state.boundInputs.has(field)) return
    field.addEventListener('input', () => {
      field.classList.remove('input-error', 'input-valid')
      field.classList.add('input-active')
      if (field.value && field.checkValidity()) field.classList.add('input-valid')
    })
    field.addEventListener('blur', () => {
      field.classList.remove('input-active')
      if (field.value && !field.checkValidity()) field.classList.add('input-error')
    })
    state.boundInputs.add(field)
  })
}

function updateTabBlob (tabs, active) {
  const blob = state.tabBlobs.get(tabs)
  if (!blob || !active) return
  const tabsRect = tabs.getBoundingClientRect()
  const rect = active.getBoundingClientRect()
  const previous = Number(blob.dataset.x || 0)
  const next = rect.left - tabsRect.left
  blob.style.width = `${rect.width}px`
  blob.style.height = `${rect.height}px`
  blob.style.transform = `translate3d(${next}px, ${rect.top - tabsRect.top}px, 0)`
  blob.dataset.x = String(next)
  tabs.classList.remove('slide-left', 'slide-right')
  tabs.classList.add(next >= previous ? 'slide-right' : 'slide-left')
  setTimeout(() => tabs.classList.remove('slide-left', 'slide-right'), 360)
}

function setupTabs () {
  document.querySelectorAll('.tabs, .login-tabs').forEach(tabs => {
    if (!state.tabBlobs.has(tabs)) {
      const blob = document.createElement('span')
      blob.className = 'tab-blob'
      tabs.prepend(blob)
      state.tabBlobs.set(tabs, blob)
    }
    const active = tabs.querySelector('.btn:not(.secondary)') || tabs.querySelector('.btn')
    updateTabBlob(tabs, active)
    tabs.querySelectorAll('.btn').forEach(btn => {
      if (state.boundTabButtons.has(btn)) return
      btn.addEventListener('click', () => setTimeout(() => updateTabBlob(tabs, tabs.querySelector('.btn:not(.secondary)') || btn), 0))
      state.boundTabButtons.add(btn)
    })
  })
}

function setupSelects () {
  document.querySelectorAll('select').forEach(select => {
    if (state.boundSelects.has(select)) return
    select.addEventListener('pointerdown', () => {
      select.classList.remove('select-opening')
      void select.offsetWidth
      select.classList.add('select-opening')
      setTimeout(() => select.classList.remove('select-opening'), 520)
    })
    state.boundSelects.add(select)
  })
}

function refresh () {
  clearTimeout(state.refreshTimer)
  state.refreshTimer = setTimeout(() => {
    setupNav()
    setupReveal()
    setupInputs()
    setupTabs()
    setupSelects()
    updateScrollEffects()
  }, 40)
}

function setupMutationRefresh () {
  const app = document.querySelector('#app')
  if (!app || state.mutationObserver) return
  state.mutationObserver = new MutationObserver(entries => {
    if (entries.some(entry => entry.addedNodes.length || entry.removedNodes.length)) refresh()
  })
  state.mutationObserver.observe(app, { childList: true, subtree: true })
}

function initialRefresh () {
  setTimeout(() => {
    setupMutationRefresh()
    setupNav()
    setupReveal()
    setupInputs()
    setupTabs()
    setupSelects()
    updateScrollEffects()
  }, 0)
}

export default function installInteractions (router) {
  setupCursor()
  initialRefresh()
  window.addEventListener('resize', refresh, { passive: true })
  window.addEventListener('scroll', updateScrollEffects, { passive: true })
  if (router) router.afterEach(refresh)
}
