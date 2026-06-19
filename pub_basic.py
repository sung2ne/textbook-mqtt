import json
import random
import time
import paho.mqtt.client as mqtt
from config import MQTT_HOST, MQTT_PORT, MQTT_USERNAME, MQTT_PASSWORD

TOPIC = "sensors/room1/temp"


def on_connect(client, userdata, flags, reason_code, properties):
    if reason_code == 0:
        print(f"연결 성공 - {MQTT_HOST}:{MQTT_PORT}")
    else:
        print(f"연결 실패 - {reason_code}")


def on_publish(client, userdata, mid, reason_code, properties):
    print(f"발행 완료 - mid={mid}")


def main():
    client = mqtt.Client(
        callback_api_version=mqtt.CallbackAPIVersion.VERSION2,
        protocol=mqtt.MQTTv5,
        client_id="pub-basic",
    )
    client.on_connect = on_connect
    client.on_publish = on_publish

    if MQTT_USERNAME:
        client.username_pw_set(MQTT_USERNAME, MQTT_PASSWORD)

    client.connect(MQTT_HOST, MQTT_PORT, keepalive=60)
    client.loop_start()

    try:
        while True:
            payload = json.dumps({
                "device": "room1",
                "temperature": round(20 + random.random() * 10, 1),
                "timestamp": int(time.time()),
            })
            client.publish(TOPIC, payload, qos=1)
            print(f"보냄 - {payload}")
            time.sleep(1)
    except KeyboardInterrupt:
        print("종료")
    finally:
        client.loop_stop()
        client.disconnect()


if __name__ == "__main__":
    main()
