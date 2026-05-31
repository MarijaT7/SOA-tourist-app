package saga

import (
	"encoding/json"
	"log"

	amqp "github.com/rabbitmq/amqp091-go"
)

type RabbitMQ struct {
	conn    *amqp.Connection
	channel *amqp.Channel
}

type RegistrationRollbackEvent struct {
	Username string `json:"username"`
}

func NewRabbitMQ(url string) (*RabbitMQ, error) {
	conn, err := amqp.Dial(url)
	if err != nil {
		return nil, err
	}

	ch, err := conn.Channel()
	if err != nil {
		conn.Close()
		return nil, err
	}

	_, err = ch.QueueDeclare("user.registration.rollback", true, false, false, false, nil)
	if err != nil {
		return nil, err
	}

	return &RabbitMQ{conn: conn, channel: ch}, nil
}

func (r *RabbitMQ) PublishRollback(username string) error {
	event := RegistrationRollbackEvent{Username: username}
	body, err := json.Marshal(event)
	if err != nil {
		return err
	}

	return r.channel.Publish("", "user.registration.rollback", false, false, amqp.Publishing{
		ContentType: "application/json",
		Body:        body,
	})
}

func (r *RabbitMQ) ConsumeRollbacks(handler func(username string)) error {
	msgs, err := r.channel.Consume("user.registration.rollback", "", false, false, false, false, nil)
	if err != nil {
		return err
	}

	go func() {
		for msg := range msgs {
			var event RegistrationRollbackEvent
			if err := json.Unmarshal(msg.Body, &event); err != nil {
				log.Printf("Failed to unmarshal rollback event: %v", err)
				msg.Nack(false, false)
				continue
			}
			handler(event.Username)
			msg.Ack(false)
		}
	}()

	return nil
}

func (r *RabbitMQ) Close() {
	r.channel.Close()
	r.conn.Close()
}
