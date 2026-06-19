import mqtt from 'mqtt'
import { readFileSync } from 'node:fs'
import { clientIdPrefix, defaultOptions } from './config.js'

const ca = readFileSync('./certs/ca.crt')

const client = mqtt.connect('mqtts://localhost:8883', {
  ...defaultOptions,
  clientId: `${clientIdPrefix}-tls-${Date.now()}`,
  ca,
  rejectUnauthorized: true,
  username: process.env.MQTT_USER,
  password: process.env.MQTT_PASS,
})

client.on('connect', () => {
  console.log('[tls] connected over TLS 8883')
  client.publish('secure/hello', 'hello over tls', { qos: 1 })
})

client.on('error', (err) => {
  console.error('[tls-error]', err.code, err.message)
})
