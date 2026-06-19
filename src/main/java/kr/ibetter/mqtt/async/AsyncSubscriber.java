package kr.ibetter.mqtt.async;

import kr.ibetter.mqtt.config.MqttConfig;
import org.eclipse.paho.mqttv5.client.*;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.MqttSubscription;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;

public class AsyncSubscriber {

    public static void main(String[] args) throws Exception {
        MqttAsyncClient client = new MqttAsyncClient(
            MqttConfig.BROKER_URL,
            MqttConfig.CLIENT_ID_PREFIX + "-async-sub");

        client.setCallback(new MqttCallback() {
            @Override public void messageArrived(String topic, MqttMessage message) {
                System.out.println("[recv] " + topic + " -> " + new String(message.getPayload()));
            }
            @Override public void connectComplete(boolean reconnect, String serverURI) {
                System.out.println("[conn] reconnect=" + reconnect);
                try {
                    MqttSubscription sub = new MqttSubscription("sensors/+/temperature", 1);
                    client.subscribe(new MqttSubscription[]{sub});
                } catch (MqttException e) {
                    e.printStackTrace();
                }
            }
            @Override public void disconnected(MqttDisconnectResponse r) {}
            @Override public void mqttErrorOccurred(MqttException e) {}
            @Override public void deliveryComplete(IMqttToken token) {}
            @Override public void authPacketArrived(int reasonCode, MqttProperties p) {}
        });

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setAutomaticReconnect(true);
        client.connect(options);

        Thread.currentThread().join();
    }
}
