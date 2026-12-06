package com.vishwambhar.microservices.task_service.messaging;

import java.util.concurrent.TimeUnit;
import org.apache.kafka.clients.admin.NewTopic;
import org.apache.kafka.common.TopicPartition;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.listener.CommonErrorHandler;
import org.springframework.kafka.listener.DeadLetterPublishingRecoverer;
import org.springframework.kafka.listener.DefaultErrorHandler;
import org.springframework.util.backoff.FixedBackOff;

@Configuration(proxyBeanMethods=false)
@Profile("kafka")
class KafkaMessaging implements BrokerPublisher {
    static final String TOPIC="lab.task.events";
    static final String DLT="lab.task.events.DLT";
    private final KafkaTemplate<String,String> kafka;
    private final NotificationProcessor processor;
    KafkaMessaging(KafkaTemplate<String,String> kafka,NotificationProcessor processor) {
        this.kafka=kafka;
        this.processor=processor;
    }

    @Bean
    NewTopic taskEvents() { return new NewTopic(TOPIC,2,(short)1); }
    @Bean
    NewTopic deadEvents() { return new NewTopic(DLT,2,(short)1); }

    @Bean
    CommonErrorHandler notificationErrorHandler() {
        var recoverer=new DeadLetterPublishingRecoverer(kafka,
            (record, ex) -> new TopicPartition(DLT,record.partition()));
        recoverer.setFailIfSendResultIsError(true);
        var handler=new DefaultErrorHandler(recoverer,new FixedBackOff(200L,1L));
        handler.addNotRetryableExceptions(NotificationProcessor.InvalidEvent.class);
        return handler;
    }

    @Override
    public void publish(TaskStore.Pending pending) throws Exception {
        kafka.send(TOPIC,pending.taskId(),pending.payload()).get(7,TimeUnit.SECONDS);
    }

    @KafkaListener(topics=TOPIC,groupId="lab-notification-v1")
    public void receive(String json) {
        processor.process(json); // RECORD ack mode commits after successful return
    }
}
