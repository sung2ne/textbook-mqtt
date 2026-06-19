import paho.mqtt.client as mqtt
from config import MQTT_HOST, MQTT_PORT, MQTT_USERNAME, MQTT_PASSWORD

TOPIC = "sensors/room1/temp"


def on_connect(client, userdata, flags, reason_code, properties):
    if reason_code == 0:
        print(f"연결 성공 - 구독 시작 {TOPIC}")
        client.subscribe(TOPIC, qos=1)
    else:
        print(f"연결 실패 - {reason_code}")


def on_message(client, userdata, msg):
    payload = msg.payload.decode()
    print(f"받음 - {msg.topic} q{msg.qos} {payload}")


def main():
    client = mqtt.Client(
        callback_api_version=mqtt.CallbackAPIVersion.VERSION2,
        protocol=mqtt.MQTTv5,
        client_id="sub-basic",
    )
    client.on_connect = on_connect
    client.on_message = on_message

    if MQTT_USERNAME:
        client.username_pw_set(MQTT_USERNAME, MQTT_PASSWORD)

    client.connect(MQTT_HOST, MQTT_PORT, keepalive=60)

    try:
        client.loop_forever()
    except KeyboardInterrupt:
        print("종료")
        client.disconnect()


if __name__ == "__main__":
    main()
