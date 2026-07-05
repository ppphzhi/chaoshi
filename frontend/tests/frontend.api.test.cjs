const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const root = path.resolve(__dirname, '..')
const apiIndex = fs.readFileSync(path.join(root, 'src', 'api', 'index.js'), 'utf8')
const requestSource = fs.readFileSync(path.join(root, 'src', 'api', 'request.js'), 'utf8')

const expectedApiSnippets = [
  "login = data => request.post('/auth/login', data)",
  "register = data => request.post('/auth/register', data)",
  "listCategories = () => request.get('/categories')",
  "listProducts = params => request.get('/products', { params })",
  "productDetail = id => request.get(`/products/${id}`)",
  "createProduct = data => request.post('/products', data)",
  "updateProductStatus = (id, status) => request.put(`/products/${id}/status`, null, { params: { status } })",
  "uploadImage = (data, params = {}) => request.post('/images/upload', data, { params })",
  "signImage = objectName => request.get('/images/sign', { params: { objectName } })",
  "createOrder = id => request.post(`/orders/${id}`)",
  "completeOrder = id => request.put(`/orders/${id}/complete`)",
  "cancelOrder = (id, reason) => request.put(`/orders/${id}/cancel`, null, { params: { reason } })",
  "adminStats = () => request.get('/admin/stats')",
  "adminAuditProduct = (id, pass, reason) => request.put(`/admin/products/${id}/audit`, null, { params: { pass, reason } })"
]

test('frontend request client targets the backend and unwraps RespBean data', () => {
  assert.match(requestSource, /baseURL:\s*'http:\/\/localhost:8088'/)
  assert.match(requestSource, /timeout:\s*10000/)
  assert.match(requestSource, /localStorage\.getItem\('token'\)/)
  assert.match(requestSource, /config\.headers\.Authorization = `Bearer \$\{token\}`/)
  assert.match(requestSource, /body\.status !== 200/)
  assert.match(requestSource, /return body\.data/)
})

test('frontend request client clears auth state on 401', () => {
  assert.match(requestSource, /error\.response && error\.response\.status === 401/)
  assert.match(requestSource, /localStorage\.removeItem\('token'\)/)
  assert.match(requestSource, /localStorage\.removeItem\('user'\)/)
  assert.match(requestSource, /window\.location\.href = '\/#\/login'/)
})

test('frontend API module exposes the critical product, order, image and admin calls', () => {
  for (const snippet of expectedApiSnippets) {
    assert.ok(apiIndex.includes(snippet), `missing API wrapper: ${snippet}`)
  }
})

test('frontend image upload uses the current image endpoint, not the old product upload endpoint', () => {
  assert.match(apiIndex, /request\.post\('\/images\/upload'/)
  assert.doesNotMatch(apiIndex, /request\.post\('\/products\/upload'/)
})
