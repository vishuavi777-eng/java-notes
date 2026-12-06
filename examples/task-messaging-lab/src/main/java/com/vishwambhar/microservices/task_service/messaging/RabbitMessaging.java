package com.vishwambhar.microservices.task_service.messaging;

import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.springframework.amqp.AmqpRejectAndDontRequeueException;
import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.dao.TransientDataAccessException;

@Configuration(proxyBeanMethods=false)
@Profile("rabbit")
class RabbitMessaging implements BrokerPublisher {
    static final String EXCHANGE="lab.task.events";
    static final String ROUTE="task.assigned";
    static final String QUEUE="lab.notification.tasks";
    static final String DLX="lab.task.dead";
    static final String DLQ="lab.notification.dead";
    private final RabbitTemplate rabbit;
    private final NotificationProcessor consumer;

    RabbitMessaging(RabbitTemplate rabbit, NotificationProcessor consumer) {
        this.rabbit=rabbit;
        this.consumer=consumer;
    }

    @Bean
    Declarables labTopology() {
        var exchange=new DirectExchange(EXCHANGE,true,false);
        var dead=new DirectExchange(DLX,true,false);
        var queue=QueueBuilder.durable(QUEUE).deadLetterExchange(DLX)
            .deadLetterRoutingKey("notification.failed").build();
        var dlq=QueueBuilder.durable(DLQ).build();
        return new Declarables(exchange,dead,queue,dlq,
            BindingBuilder.bind(queue).to(exchange).with(ROUTE),
            BindingBuilder.bind(dlq).to(dead).with("notification.failed"));
    }

    @Override
    public void publish(TaskStore.Pending pending) throws Exception {
        var correlation=new CorrelationData(UUID.randomUUID().toString());
        rabbit.convertAndSend(EXCHANGE,ROUTE,pending.payload(), message -> {
            message.getMessageProperties().setMessageId(pending.eventId());
            message.getMessageProperties().setDeliveryMode(MessageDeliveryMode.PERSISTENT);
            return message;
        },correlation);
        var confirm=correlation.getFuture().get(5,TimeUnit.SECONDS);
        if (!confirm.ack() || correlation.getReturned()!=null)
            throw new IllegalStateException("Publish failed or unroutable");
    }

    @RabbitListener(queues=QUEUE)
    public void receive(String payload) {
        for(int attempt=0;attempt<2;attempt++) {
            try {
                consumer.process(payload);
                return; // AUTO container ACK after successful processing/DB commit
            } catch (NotificationProcessor.InvalidEvent invalid) {
                throw new AmqpRejectAndDontRequeueException("Invalid event",invalid);
            } catch (NotificationProcessor.TemporaryFailure | TransientDataAccessException failure) {
                if (attempt==1) throw new AmqpRejectAndDontRequeueException("Retry exhausted",failure);
                try { Thread.sleep(200); }
                catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new AmqpRejectAndDontRequeueException("Interrupted",interrupted);
                }
            }
        }
    }
}
