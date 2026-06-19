import mqtt from 'mqtt'
import { brokerUrl, defaultOptions } from './config.js'

const client = mqtt.connect(brokerUrl, { ...defaultOptions, clientId: 'bench' })
const N = 1000

client.on('connect', async () => {
  const start = Date.now()
  for (let i = 0; i < N; i++) {
    await new Promise((resolve) => {
      client.publish('bench/topic', String(i), { qos: 2 }, resolve)
    })
  }
  console.log(`elapsed = ${Date.now() - start} ms for ${N} msgs`)
  client.end()
})
