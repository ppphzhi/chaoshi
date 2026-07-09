const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const frontendRoot = path.resolve(__dirname, '..')
const repoRoot = path.resolve(frontendRoot, '..')
const apiSource = fs.readFileSync(path.join(frontendRoot, 'src', 'api', 'index.js'), 'utf8')
const controllersDir = path.join(repoRoot, 'backend', 'src', 'main', 'java', 'com', 'campus', 'market', 'controller')

function normalizePath (value) {
  const replacedParams = value
    .replace(/\$\{[^}]+\}/g, '{param}')
    .replace(/\{[^}]+\}/g, '{param}')
  const withSlash = replacedParams.startsWith('/') ? replacedParams : `/${replacedParams}`
  return withSlash.replace(/\/+/g, '/').replace(/\/$/, '') || '/'
}

function joinPaths (base, child) {
  return normalizePath(`${base || ''}/${child || ''}`)
}

function frontendEndpoints () {
  const endpoints = []
  const callPattern = /request\.(get|post|put|delete)\(\s*([`'"])(.*?)\2/g
  let match

  while ((match = callPattern.exec(apiSource))) {
    endpoints.push({
      method: match[1].toUpperCase(),
      path: normalizePath(match[3])
    })
  }

  return endpoints
}

function controllerEndpoints () {
  const endpoints = []
  const files = fs.readdirSync(controllersDir).filter(file => file.endsWith('Controller.java'))

  for (const file of files) {
    const source = fs.readFileSync(path.join(controllersDir, file), 'utf8')
    const base = (source.match(/@RequestMapping\("([^"]*)"\)/) || [])[1] || ''
    const mappingPattern = /@(Get|Post|Put|Delete)Mapping(?:\(\s*"([^"]*)"\s*\))?/g
    let match

    while ((match = mappingPattern.exec(source))) {
      endpoints.push({
        method: match[1].toUpperCase(),
        path: joinPaths(base, match[2] || ''),
        source: file
      })
    }
  }

  return endpoints
}

test('every frontend API wrapper has a matching backend controller mapping', () => {
  const backend = new Set(controllerEndpoints().map(endpoint => `${endpoint.method} ${endpoint.path}`))
  const missing = frontendEndpoints()
    .map(endpoint => `${endpoint.method} ${endpoint.path}`)
    .filter(endpoint => !backend.has(endpoint))

  assert.deepEqual(missing, [])
})

test('contract includes the image upload/sign endpoints used by the UI', () => {
  const backend = new Set(controllerEndpoints().map(endpoint => `${endpoint.method} ${endpoint.path}`))

  assert.ok(backend.has('POST /images/upload'))
  assert.ok(backend.has('GET /images/sign'))
  assert.ok(frontendEndpoints().some(endpoint => endpoint.method === 'POST' && endpoint.path === '/images/upload'))
  assert.ok(frontendEndpoints().some(endpoint => endpoint.method === 'GET' && endpoint.path === '/images/sign'))
})

test('contract includes authenticated profile, order, report and review flows', () => {
  const frontend = new Set(frontendEndpoints().map(endpoint => `${endpoint.method} ${endpoint.path}`))

  for (const endpoint of [
    'GET /users/me',
    'PUT /users/me',
    'POST /users/verify',
    'POST /orders/{param}',
    'GET /orders/{param}',
    'PUT /orders/{param}/complete',
    'PUT /orders/{param}/cancel',
    'POST /reports',
    'GET /reports/mine',
    'POST /reviews',
    'GET /reviews/mine'
  ]) {
    assert.ok(frontend.has(endpoint), `missing frontend wrapper for ${endpoint}`)
  }
})

test('static showcase assets bypass the backend image redirect', () => {
  const display = fs.readFileSync(path.join(frontendRoot, 'src', 'utils', 'display.js'), 'utf8')

  assert.match(display, /if \(value\.startsWith\('showcase\/'\)\) return `\/\$\{value\}`/)
  assert.match(display, /if \(value\.startsWith\('student\/'\)\) return `\$\{API_ORIGIN\}\/images\/view\?objectName=\$\{encodeURIComponent\(value\)\}`/)
  assert.match(display, /if \(value\.startsWith\('\/uploads\/'\)\) return `\$\{API_ORIGIN\}\/images\/view\?objectName=\$\{encodeURIComponent\(value\.slice\('\/uploads\/'\.length\)\)\}`/)
  assert.match(display, /if \(url\.pathname === '\/images\/view'\) \{\s*const objectName = url\.searchParams\.get\('objectName'\) \|\| ''\s*if \(objectName\.startsWith\('showcase\/'\)\) return `\/\$\{objectName\}`\s*if \(objectName\.startsWith\('student\/'\)\) return `\$\{API_ORIGIN\}\/images\/view\?objectName=\$\{encodeURIComponent\(objectName\)\}`/s)
})
