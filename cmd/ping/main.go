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
		SetClientID("mqtt-go-ping").
		SetConnectTimeout(3 * time.Second).
		SetOnConnectHandler(func(c mqtt.Client) {
			fmt.Println("[ok] connected")
		}).
		SetConnectionLostHandler(func(c mqtt.Client, err error) {
			fmt.Fprintf(os.Stderr, "[warn] connection lost: %v\n", err)
		})

	client := mqtt.NewClient(opts)
	token := client.Connect()

	if !token.WaitTimeout(5 * time.Second) {
		fmt.Fprintln(os.Stderr, "[error] connect timeout")
		os.Exit(1)
	}
	if err := token.Error(); err != nil {
		fmt.Fprintf(os.Stderr, "[error] connect failed: %v\n", err)
		os.Exit(1)
	}

	// 연결 성공 후 즉시 종료. 실전에서는 여기서 Subscribe / Publish 를 호출한다.
	client.Disconnect(250)
	fmt.Println("[ok] disconnected")
}
