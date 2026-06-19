package main

import (
	"fmt"
	"os"
	"time"

	mqtt "github.com/eclipse/paho.mqtt.golang"

	"example.com/mqtt-go-tutorial/internal/broker"
)

func main() {
	opts := mqtt.NewClientOptions().
		AddBroker(broker.URL(broker.DefaultHost, broker.DefaultPort)).
		SetClientID("mqtt-go-publisher").
		SetConnectTimeout(3 * time.Second)

	client := mqtt.NewClient(opts)
	if token := client.Connect(); token.Wait() && token.Error() != nil {
		fmt.Fprintf(os.Stderr, "connect failed: %v\n", token.Error())
		os.Exit(1)
	}
	defer client.Disconnect(250)

	topic := "sensors/temperature"
	for i := 0; i < 5; i++ {
		payload := fmt.Sprintf(`{"value": %d, "unit": "C"}`, 20+i)
		token := client.Publish(topic, 1, false, payload)
		token.Wait()
		if err := token.Error(); err != nil {
			fmt.Fprintf(os.Stderr, "publish failed: %v\n", err)
			continue
		}
		fmt.Printf("[pub] %s -> %s\n", topic, payload)
		time.Sleep(500 * time.Millisecond)
	}
}
