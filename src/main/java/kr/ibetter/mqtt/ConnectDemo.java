package kr.ibetter.mqtt;

import kr.ibetter.mqtt.config.MqttConfig;
import org.eclipse.paho.mqttv5.client.IMqttToken;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.client.persist.MemoryPersistence;
import org.eclipse.paho.mqttv5.common.MqttException;

public class ConnectDemo {

    public static void main(String[] args) throws MqttException {
        String clientId = MqttConfig.CLIENT_ID_PREFIX + "-" + System.currentTimeMillis();

        MqttClient client = new MqttClient(
            MqttConfig.BROKER_URL,
            clientId,
            new MemoryPersistence()
        );

        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setKeepAliveInterval(MqttConfig.KEEP_ALIVE_SEC);
        options.setConnectionTimeout(MqttConfig.CONNECTION_TIMEOUT_SEC);
        options.setAutomaticReconnect(true);

        // 익명 접속이 막혀 있다면 주석 해제.
        // options.setUserName("labuser");
        // options.setPassword("labpass".getBytes());

        IMqttToken token = client.connectWithResult(options);
        System.out.println("[connect] reasonCode = " + token.getReasonCodes()[0]);
        System.out.println("[connect] clientId   = " + clientId);
        System.out.println("[connect] serverUri  = " + client.getCurrentServerURI());

        client.disconnect();
        client.close();
    }
}
