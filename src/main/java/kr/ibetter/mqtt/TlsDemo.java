package kr.ibetter.mqtt;

import kr.ibetter.mqtt.config.TlsFactory;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttMessage;

public class TlsDemo {
    public static void main(String[] args) throws Exception {
        MqttClient client = new MqttClient("ssl://localhost:8883", "java-lab-tls");

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setSocketFactory(TlsFactory.trustOnly("certs/ca.crt"));
        options.setUserName(System.getenv("MQTT_USER"));
        options.setPassword(System.getenv("MQTT_PASS").getBytes());

        client.connect(options);
        System.out.println("[tls] connected over " + client.getCurrentServerURI());

        MqttMessage msg = new MqttMessage("hello over tls".getBytes());
        msg.setQos(1);
        client.publish("secure/hello", msg);

        client.disconnect();
        client.close();
    }
}
