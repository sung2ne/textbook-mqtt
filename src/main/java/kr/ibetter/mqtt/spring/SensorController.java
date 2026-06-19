package kr.ibetter.mqtt.spring;

import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/api/sensors")
public class SensorController {

    private final MqttAsyncClient client;
    private final MqttProperties props;

    public SensorController(MqttAsyncClient client, MqttProperties props) {
        this.client = client;
        this.props = props;
    }

    @PostMapping("/{sensorId}/temperature")
    public ResponseEntity<String> publish(
            @PathVariable String sensorId,
            @RequestBody String json) throws Exception {

        String topic = "sensors/" + sensorId + "/temperature";
        MqttMessage msg = new MqttMessage(json.getBytes(StandardCharsets.UTF_8));
        msg.setQos(props.getDefaultQos());
        client.publish(topic, msg);
        return ResponseEntity.ok("published to " + topic);
    }
}
