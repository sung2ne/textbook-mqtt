package main

import (
	"fmt"
	"os"
	"os/signal"
	"syscall"
	"time"

	mqtt "github.com/eclipse/paho.mqtt.golang"

	"example.com/mqtt-go-tutorial/internal/broker"
)

func main() {
	opts := mqtt.NewClientOptions().
		AddBroker(broker.URL(broker.DefaultHost, broker.DefaultPort)).
		SetClientID("mqtt-go-subscriber").
		SetConnectTimeout(3 * time.Second)

	client := mqtt.NewClient(opts)
	if token := client.Connect(); token.Wait() && token.Error() != nil {
		fmt.Fprintf(os.Stderr, "connect failed: %v\n", token.Error())
		os.Exit(1)
	}
	defer client.Disconnect(250)

	topic := "sensors/#"
	handler := func(c mqtt.Client, m mqtt.Message) {
		fmt.Printf("[sub] %s -> %s\n", m.Topic(), string(m.Payload()))
	}

	if token := client.Subscribe(topic, 1, handler); token.Wait() && token.Error() != nil {
		fmt.Fprintf(os.Stderr, "subscribe failed: %v\n", token.Error())
		os.Exit(1)
	}
	fmt.Printf("subscribed to %s\n", topic)

	// Ctrl+C 까지 대기한다.
	sig := make(chan os.Signal, 1)
	signal.Notify(sig, os.Interrupt, syscall.SIGTERM)
	<-sig
	fmt.Println("shutting down")
}
