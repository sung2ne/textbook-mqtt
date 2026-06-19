package kr.ibetter.mqtt.sync;

import kr.ibetter.mqtt.config.MqttConfig;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;

import java.nio.charset.StandardCharsets;
import java.util.Random;

public class SyncPublisher {

    public static void main(String[] args) throws Exception {
        String clientId = MqttConfig.CLIENT_ID_PREFIX + "-sync-pub";
        MqttClient client = new MqttClient(MqttConfig.BROKER_URL, clientId);

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setAutomaticReconnect(true);
        options.setKeepAliveInterval(MqttConfig.KEEP_ALIVE_SEC);

        client.connect(options);
        System.out.println("[sync-pub] connected");

        String topic = "sensors/room1/temperature";
        Random rnd = new Random();

        try {
            for (int i = 0; i < 10; i++) {
                double value = 20.0 + rnd.nextDouble() * 5.0;
                String json = String.format(
                    "{\"sensorId\":\"room1\",\"value\":%.2f,\"ts\":%d}",
                    value, System.currentTimeMillis());

                MqttMessage msg = new MqttMessage(json.getBytes(StandardCharsets.UTF_8));
                msg.setQos(MqttConfig.DEFAULT_QOS);
                msg.setRetained(false);

                client.publish(topic, msg);
                System.out.println("[publish] " + topic + " -> " + json);

                Thread.sleep(1000);
            }
        } finally {
            client.disconnect();
            client.close();
        }
    }
}
