import time
import paho.mqtt.client as mqtt
from config import MQTT_HOST, MQTT_PORT, MQTT_USERNAME, MQTT_PASSWORD


def on_connect(client, userdata, flags, reason_code, properties):
    if reason_code == 0:
        print(f"연결 성공 - {MQTT_HOST}:{MQTT_PORT}")
    else:
        print(f"연결 실패 - reason_code={reason_code}")


def main():
    client = mqtt.Client(
        callback_api_version=mqtt.CallbackAPIVersion.VERSION2,
        protocol=mqtt.MQTTv5,
        client_id="connect-test",
    )
    client.on_connect = on_connect

    if MQTT_USERNAME:
        client.username_pw_set(MQTT_USERNAME, MQTT_PASSWORD)

    client.connect(MQTT_HOST, MQTT_PORT, keepalive=60)
    client.loop_start()

    time.sleep(2)

    client.loop_stop()
    client.disconnect()


if __name__ == "__main__":
    main()
