package kr.ibetter.mqtt.async;

import kr.ibetter.mqtt.config.MqttConfig;
import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttActionListener;
import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;

import java.nio.charset.StandardCharsets;

public class AsyncPublisher {

    public static void main(String[] args) throws Exception {
        String clientId = MqttConfig.CLIENT_ID_PREFIX + "-async-pub";
        MqttAsyncClient client = new MqttAsyncClient(MqttConfig.BROKER_URL, clientId);

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setAutomaticReconnect(true);

        client.connect(options, null, new MqttActionListener() {
            @Override
            public void onSuccess(IMqttToken token) {
                System.out.println("[async-pub] connected, publishing...");
                publishBurst(client);
            }

            @Override
            public void onFailure(IMqttToken token, Throwable e) {
                System.err.println("[async-pub] connect failed: " + e.getMessage());
            }
        });

        Thread.currentThread().join();
    }

    private static void publishBurst(MqttAsyncClient client) {
        String topic = "sensors/room1/temperature";
        try {
            for (int i = 0; i < 100; i++) {
                String payload = "{\"i\":" + i + "}";
                MqttMessage msg = new MqttMessage(payload.getBytes(StandardCharsets.UTF_8));
                msg.setQos(1);
                client.publish(topic, msg);
            }
            System.out.println("[async-pub] dispatched 100 messages");
        } catch (MqttException e) {
            System.err.println("[async-pub] publish error: " + e.getMessage());
        }
    }
}
