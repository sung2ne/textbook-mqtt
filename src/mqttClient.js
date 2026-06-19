import mqtt from "mqtt";
import { pool } from "./db.js";

const client = mqtt.connect(process.env.MQTT_URL, {
  username: process.env.MQTT_USER,
  password: process.env.MQTT_PASS,
  clientId: `chat-backend-${Math.random().toString(16).slice(2, 10)}`,
  reconnectPeriod: 3000,
  keepalive: 60,
  protocolVersion: 5,
});

client.on("connect", () => {
  console.log("mqtt connected");
  client.subscribe("chat/rooms/+/messages", { qos: 1 }, (err) => {
    if (err) console.error("subscribe failed", err);
    else console.log("subscribed to chat/rooms/+/messages");
  });
});

client.on("error", (err) => {
  console.error("mqtt error", err);
});

client.on("reconnect", () => {
  console.log("mqtt reconnecting...");
});
