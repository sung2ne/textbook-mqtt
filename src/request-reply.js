import { connectAsync, subscribeAsync, publishAsync, endAsync }
  from './mqtt-async.js'
import { brokerUrl, defaultOptions } from './config.js'

function waitMessage(client, topic) {
  return new Promise((resolve) => {
    const handler = (t, payload) => {
      if (t === topic) {
        client.off('message', handler)
        resolve(payload.toString())
      }
    }
    client.on('message', handler)
  })
}

async function main() {
  const client = await connectAsync(brokerUrl, {
    ...defaultOptions,
    clientId: 'req-reply-' + Date.now(),
  })

  await subscribeAsync(client, 'lab/reply', { qos: 1 })
  await publishAsync(client, 'lab/request', 'ping', { qos: 1 })

  const reply = await Promise.race([
    waitMessage(client, 'lab/reply'),
    new Promise((_, reject) =>
      setTimeout(() => reject(new Error('timeout')), 5000)),
  ])

  console.log('[reply]', reply)
  await endAsync(client)
}

main().catch((err) => {
  console.error('[fatal]', err.message)
  process.exit(1)
})
