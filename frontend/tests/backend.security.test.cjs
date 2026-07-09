const assert = require('node:assert/strict')
const fs = require('node:fs')
const path = require('node:path')
const test = require('node:test')

const backendRoot = path.resolve(__dirname, '..', '..', 'backend')
const securitySource = fs.readFileSync(
  path.join(backendRoot, 'src', 'main', 'java', 'com', 'campus', 'market', 'config', 'SecurityConfig.java'),
  'utf8'
)

test('backend security allows anonymous reads for public product browsing', () => {
  assert.match(securitySource, /HttpMethod\.GET/)
  assert.match(securitySource, /antMatchers\("\/auth\/\*\*", "\/home\/\*\*"\)\.permitAll\(\)/)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.GET,\s*"\/categories"/)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.GET,[^)]*"\/products"/s)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.GET,\s*"\/uploads\/\*\*"\)\.permitAll\(\)/)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.HEAD,\s*"\/uploads\/\*\*"\)\.permitAll\(\)/)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.GET,[^)]*"\/images\/view"/s)
  assert.match(securitySource, /antMatchers\(\s*HttpMethod\.GET,[^)]*"\/images\/sign"/s)
})

test('backend security still protects product mutations and checkout flows', () => {
  assert.match(securitySource, /antMatchers\("\/admin\/\*\*"\)\.authenticated\(\)/)
  assert.match(securitySource, /anyRequest\(\)\.authenticated\(\)/)
})
