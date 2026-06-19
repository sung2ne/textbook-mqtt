package kr.ibetter.mqtt.sync;

import kr.ibetter.mqtt.config.MqttConfig;
import org.eclipse.paho.mqttv5.client.MqttCallback;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.MqttDisconnectResponse;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

public class SyncSubscriber {

    public static void main(String[] args) throws Exception {
        MqttClient client = new MqttClient(
            MqttConfig.BROKER_URL,
            MqttConfig.CLIENT_ID_PREFIX + "-sync-sub");

        client.setCallback(new MqttCallback() {
            @Override
            public void messageArrived(String topic, MqttMessage message) {
                System.out.println("[message] " + topic + " -> " + new String(message.getPayload()));
            }

            @Override
            public void disconnected(MqttDisconnectResponse response) {
                System.out.println("[disconnected] " + response.getReasonString());
            }

            @Override
            public void mqttErrorOccurred(MqttException exception) {
                System.err.println("[error] " + exception.getMessage());
            }

            @Override
            public void deliveryComplete(org.eclipse.paho.mqttv5.client.IMqttToken token) {}

            @Override
            public void connectComplete(boolean reconnect, String serverURI) {
                System.out.println("[connected] reconnect=" + reconnect + " uri=" + serverURI);
            }

            @Override
            public void authPacketArrived(int reasonCode, MqttProperties properties) {}
        });

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setAutomaticReconnect(true);

        client.connect(options);
        client.subscribe("sensors/+/temperature", MqttConfig.DEFAULT_QOS);
        System.out.println("[sync-sub] subscribed");

        // 메시지를 계속 받기 위해 메인 스레드를 종료하지 않고 대기.
        Thread.currentThread().join();
    }
}
