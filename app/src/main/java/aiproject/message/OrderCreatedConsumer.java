package aiproject.message;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class OrderCreatedConsumer {

    private static final Logger log = LoggerFactory.getLogger(OrderCreatedConsumer.class);
    private final JdbcTemplate jdbc;

    public OrderCreatedConsumer(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @RabbitListener(queues = MessagingConfig.QUEUE)
    @Transactional
    public void handle(OrderCreatedEvent event) {
        // 1. «Метка обработки»: вставка срабатывает только для нового eventId
        int inserted = jdbc.update(
                "INSERT INTO processed_event (event_id) VALUES (?) ON CONFLICT (event_id) DO NOTHING",
                event.eventId());
        if (inserted == 0) {
            log.info("Duplicate event {} skipped", event.eventId());
            return;                                   // сообщение подтверждается, эффекта нет
        }

        // 2. Имитация сбоя для проверки DLQ
        if (event.customerEmail().toLowerCase().contains("fail")) {
            throw new IllegalStateException("Simulated failure for order " + event.orderId());
        }

        // 3. Полезная работа (здесь «отправка уведомления»)
        jdbc.update("INSERT INTO order_notification (order_id, email) VALUES (?, ?)",
                event.orderId(), event.customerEmail());
        log.info("Notification created for order {}", event.orderId());
    }
}