package aiproject.message;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.converter.JacksonJsonMessageConverter;
import org.springframework.messaging.converter.MessageConverter;

@Configuration
public class MessagingConfig {

    public static final String EXCHANGE = "orders.exchange";
    public static final String ROUTING_KEY = "orders.created";
    public static final String QUEUE = "orders.created.queue";
    public static final String DLX = "orders.dlx";
    public static final String DLQ = "orders.created.dlq";

    @Bean
    DirectExchange ordersExchange() { return new DirectExchange(EXCHANGE); }

    @Bean
    DirectExchange deadLetterExchange() { return new DirectExchange(DLX); }

    @Bean
    Queue ordersQueue() {
        return QueueBuilder.durable(QUEUE)
                .deadLetterExchange(DLX)            // куда уходят отклонённые сообщения
                .deadLetterRoutingKey(DLQ)
                .build();
    }

    @Bean
    Queue deadLetterQueue() { return QueueBuilder.durable(DLQ).build(); }

    @Bean
    Binding ordersBinding() {
        return BindingBuilder.bind(ordersQueue()).to(ordersExchange()).with(ROUTING_KEY);
    }

    @Bean
    Binding deadLetterBinding() {
        return BindingBuilder.bind(deadLetterQueue()).to(deadLetterExchange()).with(DLQ);
    }

    @Bean
    MessageConverter jsonMessageConverter() {
        return new JacksonJsonMessageConverter();   // JSON вместо Java-сериализации
    }
}