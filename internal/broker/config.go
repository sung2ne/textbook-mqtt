package broker

import "fmt"

// Default 값은 로컬 Mosquitto 기본 포트를 가정한다.
const (
	DefaultHost = "localhost"
	DefaultPort = 1883
)

// URL 은 tcp:// 스킴으로 브로커 주소를 조합한다.
func URL(host string, port int) string {
	return fmt.Sprintf("tcp://%s:%d", host, port)
}
