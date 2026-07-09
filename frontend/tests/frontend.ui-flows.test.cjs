const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const root = path.resolve(__dirname, '..')
const src = (...parts) => path.join(root, 'src', ...parts)

function readSrc (...parts) {
  return fs.readFileSync(src(...parts), 'utf8')
}

test('market page exposes favorite toggle and report form fields', () => {
  const market = readSrc('views', 'Market.vue')

  assert.match(market, /{{ detail\.isFavorite \? '取消收藏' : '收藏' }}/)
  assert.match(market, /reportTypes: \['违规商品', '虚假信息', '价格异常', '联系骚扰', '其他问题'\]/)
  assert.match(market, /v-model="reportForm\.type"/)
  assert.match(market, /v-model\.trim="reportForm\.content"/)
  assert.match(market, /createReport\(\{\s*targetId: this\.reporting\.id,/)
})

test('mine page keeps cancel and unfavorite actions as regular buttons', () => {
  const mine = readSrc('views', 'Mine.vue')

  assert.match(mine, /@click="unfav\(item\.id\)"/)
  assert.match(mine, /@click="cancel\(o\.id\)"/)
  assert.doesNotMatch(mine, /motion-delete/)
  assert.match(mine, /try \{\s*const url = await signImage\(key\)/s)
  assert.match(mine, /catch \(error\) \{\s*this\.\$set\(this\.signedImages, key, ''\)\s*\}/s)
})

test('mine page submits review to the counterparty of the current order', () => {
  const mine = readSrc('views', 'Mine.vue')

  assert.match(mine, /reviewTargetUserId \(order\)/)
  assert.match(mine, /String\(this\.profile\.id\) === String\(order\.buyerId\)/)
  assert.match(mine, /toUserId: targetUserId/)
})

test('admin report page requires an explicit handling result', () => {
  const admin = readSrc('views', 'Admin.vue')

  assert.match(admin, /v-model="r\.reportResult"/)
  assert.match(admin, /value="OFF_SALE"/)
  assert.match(admin, /value="IGNORE"/)
  assert.match(admin, /提交结果/)
  assert.match(admin, /举报不成立，不予处理/)
  assert.match(admin, /已核实，举报商品下架处理/)
})


test('admin product management exposes pagination controls and handlers', () => {
  const admin = readSrc('views', 'Admin.vue')

  assert.match(admin, /import PaginationBar from '\.\.\/components\/PaginationBar\.vue'/)
  assert.match(admin, /components: \{ PaginationBar \}/)
  assert.match(admin, /<PaginationBar/)
  assert.match(admin, /:page="query\.page"/)
  assert.match(admin, /:size="query\.size"/)
  assert.match(admin, /:total="total"/)
  assert.match(admin, /@request-page="changeProductsPage"/)
  assert.match(admin, /@change-size="changeProductsSize"/)
  assert.match(admin, /async changeProductsPage \(page\)/)
  assert.match(admin, /async changeProductsSize \(size\)/)
})

test('public market page skips favorites loading until a user is logged in', () => {
  const market = readSrc('views', 'Market.vue')

  assert.match(market, /if \(this\.loggedIn\) \{\s*await this\.loadFavoriteIds\(\)\s*\} else \{\s*this\.favoriteIds = \[\]\s*\}/s)
  assert.match(market, /if \(!this\.loggedIn\) \{\s*this\.notice\('请先登录后再收藏', 'error'\)\s*return\s*\}/s)
})

test('image urls are loaded through the signed link flow', () => {
  const display = readSrc('utils', 'display.js')
  const market = readSrc('views', 'Market.vue')
  const home = readSrc('views', 'Home.vue')
  const publish = readSrc('views', 'Publish.vue')
  const admin = readSrc('views', 'Admin.vue')
  const mine = readSrc('views', 'Mine.vue')

  assert.match(display, /if \(value\.startsWith\('student\/'\)\) return `\$\{API_ORIGIN\}\/images\/view\?objectName=\$\{encodeURIComponent\(value\)\}`/)
  assert.match(display, /if \(value\.startsWith\('\/uploads\/'\)\) return `\$\{API_ORIGIN\}\/images\/view\?objectName=\$\{encodeURIComponent\(value\.slice\('\/uploads\/'\.length\)\)\}`/)
  for (const file of [market, home, publish, admin, mine]) {
    assert.doesNotMatch(file, /API_ORIGIN\}\/uploads/)
  }
})
