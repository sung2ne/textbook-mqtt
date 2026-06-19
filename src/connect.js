import mqtt from 'mqtt'
import { brokerUrl, clientIdPrefix, defaultOptions } from './config.js'

const clientId = `${clientIdPrefix}-${Math.random().toString(16).slice(2, 10)}`

const client = mqtt.connect(brokerUrl, {
  ...defaultOptions,
  clientId,
})

client.on('connect', (packet) => {
  console.log('[connect] CONNACK reasonCode =', packet.reasonCode ?? 0)
  console.log('[connect] clientId =', clientId)
})

client.on('error', (err) => {
  console.error('[error]', err.message)
})

client.on('close', () => {
  console.log('[close] disconnected')
})
