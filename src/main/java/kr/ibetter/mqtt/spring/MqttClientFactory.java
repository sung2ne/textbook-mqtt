package kr.ibetter.mqtt.spring;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties(MqttProperties.class)
public class MqttClientFactory {

    private static final Logger log = LoggerFactory.getLogger(MqttClientFactory.class);
    private MqttAsyncClient client;
    private final MqttProperties props;

    public MqttClientFactory(MqttProperties props) {
        this.props = props;
    }

    @Bean
    public MqttAsyncClient mqttAsyncClient() throws Exception {
        client = new MqttAsyncClient(props.getUrl(), props.getClientId());
        return client;
    }

    @PostConstruct
    public void connect() throws Exception {
        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setCleanStart(true);
        options.setAutomaticReconnect(true);
        options.setUserName(props.getUsername());
        options.setPassword(props.getPassword().getBytes());

        client.connect(options).waitForCompletion();
        log.info("MQTT connected to {}", props.getUrl());
    }

    @PreDestroy
    public void shutdown() {
        try {
            if (client != null && client.isConnected()) {
                client.disconnect().waitForCompletion();
                client.close();
            }
        } catch (Exception e) {
            log.warn("MQTT shutdown error: {}", e.getMessage());
        }
    }
}
