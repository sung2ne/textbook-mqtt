import mqtt from 'mqtt'

export function connectAsync(url, options) {
  return new Promise((resolve, reject) => {
    const client = mqtt.connect(url, options)
    const onError = (err) => {
      client.end(true)
      reject(err)
    }
    client.once('connect', () => {
      client.off('error', onError)
      resolve(client)
    })
    client.once('error', onError)
  })
}

export function subscribeAsync(client, topic, options = { qos: 1 }) {
  return new Promise((resolve, reject) => {
    client.subscribe(topic, options, (err, granted) => {
      if (err) return reject(err)
      resolve(granted)
    })
  })
}

export function publishAsync(client, topic, payload, options = { qos: 1 }) {
  return new Promise((resolve, reject) => {
    client.publish(topic, payload, options, (err) => {
      if (err) return reject(err)
      resolve()
    })
  })
}

export function endAsync(client, force = false) {
  return new Promise((resolve) => {
    client.end(force, {}, resolve)
  })
}
