const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const root = path.resolve(__dirname, '..')

function readSrc (...parts) {
  return fs.readFileSync(path.join(root, 'src', ...parts), 'utf8')
}

test('home page stays public and protected routes bounce to the landing page', () => {
  const router = readSrc('router', 'index.js')

  assert.match(router, /const Home = \(\) => import\('\.\.\/views\/Home\.vue'\)/)
  assert.match(router, /const Market = \(\) => import\('\.\.\/views\/Market\.vue'\)/)
  assert.match(router, /\{ path: '\/', component: Home \}/)
  assert.match(router, /\{ path: '\/login', component: Login, meta: \{ publicPage: true \} \}/)
  assert.match(router, /\{ path: '\/market', component: Market, meta: \{ publicPage: true \} \}/)
  assert.match(router, /\{ path: '\/messages', component: MessageCenter \}/)
  assert.match(router, /\{ path: '\/orders\/:id', component: OrderDetail \}/)
  assert.match(router, /\{ path: '\/reviews', component: ReviewCenter \}/)
  assert.match(router, /if \(to\.path === '\/login' && token\)/)
  assert.match(router, /if \(to\.meta\.publicPage \|\| to\.path === '\/' \|\| to\.path === '\/market'\)/)
  assert.match(router, /if \(!token\) \{\s*next\('\/'\)/s)
})

test('global navigation exposes logged-in actions and hides admin only entry for non-admins', () => {
  const app = readSrc('App.vue')

  assert.match(app, /<router-link to="\/">/)
  assert.match(app, /v-if="!user" to="\/login"/)
  assert.match(app, /<router-link to="\/market">/)
  assert.match(app, /to="\/messages"/)
  assert.match(app, /to="\/reviews"/)
  assert.match(app, /to="\/publish"/)
  assert.match(app, /v-if="isAdmin" to="\/admin"/)
  assert.match(app, /this\.user\.role === 'ROLE_ADMIN' \|\| this\.user\.role === 'ROLE_SUPER_ADMIN'/)
})

test('global navigation refreshes user state after login route changes', () => {
  const app = readSrc('App.vue')

  assert.match(app, /currentUser: null/)
  assert.match(app, /created \(\) \{\s*this\.loadUser\(\)/s)
  assert.match(app, /'\$route\.path' \(\) \{[\s\S]*this\.loadUser\(\)/)
  assert.match(app, /loadUser \(\) \{[\s\S]*JSON\.parse\(raw\)/)
  assert.match(app, /this\.currentUser = null/)
})

test('logout does not push the current home route again', () => {
  const app = readSrc('App.vue')

  assert.match(app, /if \(this\.\$route\.path !== '\/'\) \{\s*this\.\$router\.push\('\/'\)/s)
})

test('home page explains the public landing state and login prompts', () => {
  const home = readSrc('views', 'Home.vue')

  assert.match(home, /home-showcase/)
  assert.match(home, /gallery-badge/)
  assert.ok(home.includes('精选推荐'))
  assert.ok(home.includes('登录/注册'))
})

test('login page keeps username, separate password toggles, and phone validation', () => {
  const login = readSrc('views', 'Login.vue')

  assert.match(login, /showPassword/)
  assert.match(login, /showConfirmPassword/)
  assert.match(login, /toggle-btn/)
  assert.match(login, /pattern="\[0-9\]\{11\}"/)
  assert.match(login, /this\.\$router\.push\('\/market'\)/)
})

test('admin page exposes homepage showcase assignment controls', () => {
  const admin = readSrc('views', 'Admin.vue')

  assert.match(admin, /setHomeShowcase/)
  assert.match(admin, /homeShowcaseAlerts/)
  assert.match(admin, /showcase-picker/)
})

test('publish page returns to market instead of the landing page', () => {
  const publish = readSrc('views', 'Publish.vue')

  assert.match(publish, /<router-link class="btn secondary" to="\/market">/)
})

test('market page tolerates a failed category request during init', () => {
  const market = readSrc('views', 'Market.vue')

  assert.match(market, /async init \(\) \{[\s\S]*try \{[\s\S]*this\.categories = await listCategories\(\)[\s\S]*catch \(e\) \{[\s\S]*this\.categories = \[\]/)
  assert.match(market, /this\.notice\([^)]*, 'error'\)/)
  assert.match(market, /await this\.load\(\)/)
})

test('pagination bar exposes guarded paging controls', () => {
  const pager = readSrc('components', 'PaginationBar.vue')

  assert.match(pager, /name: 'PaginationBar'/)
  assert.match(pager, /pageTotal \(\)/)
  assert.match(pager, /emitSizeChange \(event\)/)
  assert.match(pager, /requestPage \(nextPage\)/)
  assert.match(pager, /submitJump \(shouldSelect\)/)
  assert.match(pager, /this\.\$emit\('request-page', normalized\)/)
  assert.match(pager, /this\.\$emit\('invalid-page',/)
})

test('admin route is explicitly guarded in the router', () => {
  const router = readSrc('router', 'index.js')

  assert.match(router, /\{ path: '\/admin', component: Admin, meta: \{ adminOnly: true \} \}/)
  assert.match(router, /function isAdminUser \(user\) \{[\s\S]*user\.role === 'ROLE_ADMIN' \|\| user\.role === 'ROLE_SUPER_ADMIN'/)
  assert.match(router, /if \(to\.meta\.adminOnly\) \{[\s\S]*if \(!token\) \{[\s\S]*next\('\/'\)/s)
  assert.match(router, /if \(!isAdminUser\(currentUser\)\) \{[\s\S]*next\('\/market'\)/s)
})
