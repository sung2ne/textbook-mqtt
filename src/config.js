export const brokerUrl = process.env.MQTT_URL ?? 'mqtt://localhost:1883'
export const clientIdPrefix = 'node-lab'
export const defaultOptions = {
  protocolVersion: 5,
  clean: true,
  connectTimeout: 10_000,
  reconnectPeriod: 2_000,
}
