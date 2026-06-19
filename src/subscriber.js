import mqtt from 'mqtt'
import { brokerUrl, clientIdPrefix, defaultOptions } from './config.js'

const client = mqtt.connect(brokerUrl, {
  ...defaultOptions,
  clientId: `${clientIdPrefix}-sub-${Date.now()}`,
})

const topic = 'sensors/+/temperature'

client.on('connect', () => {
  client.subscribe(topic, { qos: 1 }, (err, granted) => {
    if (err) return console.error('[subscribe]', err.message)
    console.log('[subscribed]', granted)
  })
})

client.on('message', (topic, payload, packet) => {
  const text = payload.toString()
  console.log(`[message] ${topic} qos=${packet.qos} -> ${text}`)
})
