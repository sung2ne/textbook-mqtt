package main

import (
	"encoding/json"
	"fmt"
	"os"
	"os/signal"
	"syscall"
	"time"

	mqtt "github.com/eclipse/paho.mqtt.golang"

	"example.com/mqtt-go-tutorial/internal/broker"
)

type Reading struct {
	Topic string
	Value float64
	Unit  string
	Time  time.Time
}

func main() {
	readings := make(chan Reading, 128)

	opts := mqtt.NewClientOptions().
		AddBroker(broker.URL(broker.DefaultHost, broker.DefaultPort)).
		SetClientID("mqtt-go-worker").
		SetConnectTimeout(3 * time.Second)

	client := mqtt.NewClient(opts)
	if token := client.Connect(); token.Wait() && token.Error() != nil {
		fmt.Fprintf(os.Stderr, "connect failed: %v\n", token.Error())
		os.Exit(1)
	}
	defer client.Disconnect(250)

	handler := func(c mqtt.Client, m mqtt.Message) {
		var body struct {
			Value float64 `json:"value"`
			Unit  string  `json:"unit"`
		}
		if err := json.Unmarshal(m.Payload(), &body); err != nil {
			fmt.Fprintf(os.Stderr, "decode error: %v\n", err)
			return
		}
		// 채널이 가득 차도 블로킹하지 않도록 select + default 로 보호한다.
		select {
		case readings <- Reading{m.Topic(), body.Value, body.Unit, time.Now()}:
		default:
			fmt.Fprintln(os.Stderr, "queue full, dropping")
		}
	}

	client.Subscribe("sensors/#", 1, handler)

	// 워커 고루틴. 메시지를 하나씩 꺼내 처리한다.
	go func() {
		for r := range readings {
			fmt.Printf("[worker] %s=%.2f%s @ %s\n",
				r.Topic, r.Value, r.Unit, r.Time.Format(time.RFC3339))
		}
	}()

	sig := make(chan os.Signal, 1)
	signal.Notify(sig, os.Interrupt, syscall.SIGTERM)
	<-sig
	close(readings)
}
