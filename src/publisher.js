import mqtt from 'mqtt'
import { brokerUrl, clientIdPrefix, defaultOptions } from './config.js'

const client = mqtt.connect(brokerUrl, {
  ...defaultOptions,
  clientId: `${clientIdPrefix}-pub-${Date.now()}`,
})

const sensorId = 'room1'
const topic = `sensors/${sensorId}/temperature`

client.on('connect', () => {
  setInterval(() => {
    const payload = JSON.stringify({
      sensorId,
      value: (20 + Math.random() * 5).toFixed(2),
      ts: Date.now(),
    })
    client.publish(topic, payload, { qos: 1, retain: false })
    console.log('[publish]', topic, payload)
  }, 1000)
})
