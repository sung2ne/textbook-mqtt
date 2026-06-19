package main

import (
	"crypto/tls"
	"crypto/x509"
	"fmt"
	"os"
	"time"

	mqtt "github.com/eclipse/paho.mqtt.golang"
)

func loadTLSConfig(caFile string) (*tls.Config, error) {
	caPem, err := os.ReadFile(caFile)
	if err != nil {
		return nil, fmt.Errorf("read ca: %w", err)
	}
	pool := x509.NewCertPool()
	if !pool.AppendCertsFromPEM(caPem) {
		return nil, fmt.Errorf("invalid ca pem")
	}
	return &tls.Config{
		RootCAs:    pool,
		MinVersion: tls.VersionTLS12,
	}, nil
}

func main() {
	tlsCfg, err := loadTLSConfig("certs/ca.crt")
	if err != nil {
		fmt.Fprintf(os.Stderr, "tls setup: %v\n", err)
		os.Exit(1)
	}

	opts := mqtt.NewClientOptions().
		AddBroker("ssl://broker.example.com:8883").
		SetClientID("mqtt-go-tls").
		SetUsername("testuser").
		SetPassword("testpass").
		SetTLSConfig(tlsCfg).
		SetConnectTimeout(5 * time.Second)

	client := mqtt.NewClient(opts)
	if token := client.Connect(); token.Wait() && token.Error() != nil {
		fmt.Fprintf(os.Stderr, "connect failed: %v\n", token.Error())
		os.Exit(1)
	}
	defer client.Disconnect(250)
	fmt.Println("[ok] tls connected")
}
