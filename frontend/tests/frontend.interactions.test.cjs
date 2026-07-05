const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const root = path.resolve(__dirname, '..')
const src = (...parts) => path.join(root, 'src', ...parts)

function readSrc (...parts) {
  return fs.readFileSync(src(...parts), 'utf8')
}

test('custom interaction module is installed globally', () => {
  const main = readSrc('main.js')

  assert.match(main, /import installInteractions from '\.\/interactions'/)
  assert.match(main, /installInteractions\(router\)/)
})

test('interaction module guards dynamic DOM bindings from duplicate listeners', () => {
  const interactions = readSrc('interactions.js')

  assert.match(interactions, /boundInputs: new WeakSet\(\)/)
  assert.match(interactions, /boundSelects: new WeakSet\(\)/)
  assert.match(interactions, /boundTabButtons: new WeakSet\(\)/)
  assert.match(interactions, /boundNavItems: new WeakSet\(\)/)
  assert.match(interactions, /MutationObserver/)
  assert.match(interactions, /router\.afterEach\(refresh\)/)
})

test('interaction module uses explicit delete markers instead of translated text', () => {
  const interactions = readSrc('interactions.js')

  assert.match(interactions, /classList\.contains\('motion-delete'\)/)
  assert.match(interactions, /dataset\.motion === 'delete'/)
  assert.doesNotMatch(interactions, /textContent\s*&&/)
})

test('global styles include the requested motion primitives and accessibility fallback', () => {
  const styles = readSrc('styles.css')
  const expectedSelectors = [
    '.cursor-dot',
    '.cursor-ring',
    '.hover-spotlight',
    '.nav-indicator',
    '.liquid-title',
    '.btn-ripple',
    '.tab-blob',
    '.reveal-on-scroll',
    '.is-deleting'
  ]

  for (const selector of expectedSelectors) {
    assert.ok(styles.includes(selector), `missing ${selector}`)
  }

  assert.match(styles, /@media \(prefers-reduced-motion: reduce\)/)
  assert.match(styles, /mask-image:\s*radial-gradient/)
  assert.match(styles, /repeating-linear-gradient/)
})

test('responsive layout prevents decorative lines and stretched controls from overlapping content', () => {
  const styles = readSrc('styles.css')

  assert.match(styles, /\.tile-inner\s*\{[\s\S]*z-index:\s*1/)
  assert.match(styles, /@media \(max-width: 833px\)[\s\S]*\.search-panel > input:first-child\s*\{[\s\S]*grid-column:\s*span 1/)
  assert.match(styles, /@media \(max-width: 833px\)[\s\S]*\.tile::before,[\s\S]*\.tile::after\s*\{[\s\S]*opacity:\s*\.08/)
  assert.match(styles, /@media \(max-width: 640px\)[\s\S]*\.tab-blob\s*\{[\s\S]*display:\s*none/)
})

test('delete-capable UI controls opt into delete animation explicitly', () => {
  const files = ['Admin.vue', 'Mine.vue', 'Publish.vue']
  const combined = files.map(file => readSrc('views', file)).join('\n')

  assert.match(combined, /class="link motion-delete"/)
  assert.equal((combined.match(/motion-delete/g) || []).length, 5)
})
