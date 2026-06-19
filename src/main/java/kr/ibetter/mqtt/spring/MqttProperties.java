package kr.ibetter.mqtt.spring;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "mqtt")
public class MqttProperties {
    private String url;
    private String clientId;
    private String username;
    private String password;
    private int defaultQos = 1;

    // getter/setter 생략. Lombok 사용 시 @Data 권장.
}
