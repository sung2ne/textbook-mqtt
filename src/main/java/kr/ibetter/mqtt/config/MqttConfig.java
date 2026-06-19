package kr.ibetter.mqtt.config;

public final class MqttConfig {
    public static final String BROKER_URL =
        System.getenv().getOrDefault("MQTT_URL", "tcp://localhost:1883");
    public static final String CLIENT_ID_PREFIX = "java-lab";
    public static final int KEEP_ALIVE_SEC = 30;
    public static final int CONNECTION_TIMEOUT_SEC = 10;
    public static final int DEFAULT_QOS = 1;

    private MqttConfig() {}
}
