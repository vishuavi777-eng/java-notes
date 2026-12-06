# RabbitMQ and Kafka — Hands-on Tutorial

[Canonical lessons](../../messaging/index.md) · [Quick revision](../../quick-revision/messaging.md) · [Spring Task/Notification lab](../../messaging/task-notification-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Comparison diagram](diagrams.md)

Use the Employee Task example from the extracted messaging conversation. With RabbitMQ, send a task assignment to the notification queue. With Kafka, store task events in a topic so notifications and audit can each read them. The examples use the Java clients directly so you can see where the broker confirms a publish and where the consumer acknowledges or commits progress. [Original conversation](https://chatgpt.com/share/6b105c5f-8df8-83ec-b24a-abc444df7bf1)

## 1. Create the Maven project

Use Java 17 or later and Maven. Save this `pom.xml` in a new directory. Run all Maven commands from that directory.

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <groupId>example</groupId>
    <artifactId>task-messaging-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <maven.compiler.release>17</maven.compiler.release>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
    </properties>
    <dependencies>
        <dependency>
            <groupId>com.rabbitmq</groupId>
            <artifactId>amqp-client</artifactId>
            <version>5.30.0</version>
        </dependency>
        <dependency>
            <groupId>org.apache.kafka</groupId>
            <artifactId>kafka-clients</artifactId>
            <version>4.3.0</version>
        </dependency>
        <dependency>
            <groupId>org.slf4j</groupId>
            <artifactId>slf4j-nop</artifactId>
            <version>1.7.36</version>
            <scope>runtime</scope>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.14.1</version>
            </plugin>
            <plugin>
                <groupId>org.codehaus.mojo</groupId>
                <artifactId>exec-maven-plugin</artifactId>
                <version>3.5.0</version>
            </plugin>
        </plugins>
    </build>
</project>
~~~

## 2. RabbitMQ — route, confirm, and acknowledge

Start a local RabbitMQ broker and keep the terminal open. If you already have a local development broker on port 5672, you can use it. The lab's connection uses the default local `guest` account. [RabbitMQ installation](https://www.rabbitmq.com/docs/download)

~~~bash
rabbitmq-server
~~~

Save this as `src/main/java/example/messaging/RabbitFlow.java`. Each run creates uniquely named exchanges and two temporary queues. One queue receives task notifications. The other receives messages that the consumer rejects without requeueing.

~~~java
package example.messaging;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.BuiltinExchangeType;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.GetResponse;
import com.rabbitmq.client.Return;

import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class RabbitFlow {
    public static void main(String[] args) throws Exception {
        var factory = new ConnectionFactory();
        factory.setHost("127.0.0.1");
        factory.setPort(Integer.parseInt(args.length == 0 ? "5672" : args[0]));

        try (var connection = factory.newConnection(); var channel = connection.createChannel()) {
            String runId = UUID.randomUUID().toString();
            String events = "task.lab.events." + runId;
            String deadLetters = "task.lab.dead." + runId;
            channel.exchangeDeclare(events, BuiltinExchangeType.DIRECT, false, true, null);
            channel.exchangeDeclare(deadLetters, BuiltinExchangeType.DIRECT, false, true, null);
            String failedQueue = channel.queueDeclare("", false, true, true, null).getQueue();
            channel.queueBind(failedQueue, deadLetters, "notification.failed");

            String queue = channel.queueDeclare("", false, true, true, Map.of(
                    "x-dead-letter-exchange", deadLetters,
                    "x-dead-letter-routing-key", "notification.failed"
            )).getQueue();
            channel.queueBind(queue, events, "task.assigned");

            var returns = new LinkedBlockingQueue<Return>();
            channel.addReturnListener(returns::add);
            channel.confirmSelect();

            publish(channel, events, "task.assigned", "evt-1");
            var first = awaitDelivery(channel, queue);
            channel.basicAck(first.getEnvelope().getDeliveryTag(), false);
            System.out.println("Notification acknowledged " + first.getProps().getMessageId());

            publish(channel, events, "task.unknown", "evt-2");
            var returned = returns.poll(5, TimeUnit.SECONDS);
            if (returned == null || !"evt-2".equals(returned.getProperties().getMessageId())) {
                throw new IllegalStateException("Expected the broker to return evt-2");
            }
            System.out.println("Unroutable " + returned.getProperties().getMessageId());

            publish(channel, events, "task.assigned", "evt-3");
            var failed = awaitDelivery(channel, queue);
            channel.basicReject(failed.getEnvelope().getDeliveryTag(), true);
            var retried = awaitDelivery(channel, queue);
            if (!retried.getEnvelope().isRedeliver()) {
                throw new IllegalStateException("Expected a redelivery");
            }
            System.out.println("Redelivered " + retried.getProps().getMessageId());
            channel.basicReject(retried.getEnvelope().getDeliveryTag(), false);

            var deadLetter = awaitDelivery(channel, failedQueue);
            System.out.println("Read from dead-letter queue " + deadLetter.getProps().getMessageId());
            channel.basicAck(deadLetter.getEnvelope().getDeliveryTag(), false);
        }
    }

    private static void publish(Channel channel, String exchange, String key, String id) throws Exception {
        var properties = new AMQP.BasicProperties.Builder()
                .messageId(id)
                .contentType("application/json")
                .build();
        byte[] payload = """
                {"type":"TaskAssigned","taskId":42,"employeeId":7}
                """.getBytes(StandardCharsets.UTF_8);

        channel.basicPublish(exchange, key, true, properties, payload);
        channel.waitForConfirmsOrDie(5_000);
        System.out.println("Broker confirmed " + id);
    }

    private static GetResponse awaitDelivery(Channel channel, String queue) throws Exception {
        long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(5);
        while (System.nanoTime() < deadline) {
            GetResponse delivery = channel.basicGet(queue, false);
            if (delivery != null) {
                return delivery;
            }
            Thread.sleep(50);
        }
        throw new IllegalStateException("No RabbitMQ delivery arrived");
    }
}
~~~

Run the program. If your local broker uses another port, pass it with `-Dexec.args=5673`.

~~~bash
mvn -q compile exec:java -Dexec.mainClass=example.messaging.RabbitFlow
~~~

~~~text
Broker confirmed evt-1
Notification acknowledged evt-1
Broker confirmed evt-2
Unroutable evt-2
Broker confirmed evt-3
Redelivered evt-3
Read from dead-letter queue evt-3
~~~

The direct exchange matches `task.assigned`. The `true` argument to `basicPublish` sets **mandatory**, so the broker returns `evt-2` when its routing key matches no queue. The broker also confirms `evt-2` because it processed the publish. A consumer acknowledgement uses the delivery tag on that consumer's channel. When it rejects with requeue enabled, the message comes back. The second rejection turns requeue off, and the queue's dead-letter configuration routes the message to the failure queue. [Publisher confirms and consumer acknowledgements](https://www.rabbitmq.com/docs/confirms) · [Dead lettering](https://www.rabbitmq.com/docs/dlx)

The lab uses `basicGet` to examine one delivery at a time. A service normally subscribes to a queue and receives deliveries as they arrive. In production, choose durable queues, persistent messages, and the right replication and retry policies for your requirements.

## 3. Kafka — start a local broker and create a topic

Download and extract Apache Kafka 4.3.0. From the extracted Kafka directory, run the following in a separate terminal. Each run creates a new data directory. The node serves clients on port 9092 and runs the KRaft controller on port 9093. [Kafka quickstart](https://kafka.apache.org/43/getting-started/quickstart/) · [Kafka 4.3.0 archive](https://archive.apache.org/dist/kafka/4.3.0/)

~~~bash
kafka_lab=$(mktemp -d)
cat > "$kafka_lab/server.properties" <<EOF
process.roles=broker,controller
node.id=1
controller.quorum.bootstrap.servers=127.0.0.1:9093
controller.listener.names=CONTROLLER
listeners=PLAINTEXT://127.0.0.1:9092,CONTROLLER://127.0.0.1:9093
advertised.listeners=PLAINTEXT://127.0.0.1:9092
listener.security.protocol.map=PLAINTEXT:PLAINTEXT,CONTROLLER:PLAINTEXT
inter.broker.listener.name=PLAINTEXT
log.dirs=$kafka_lab/data
offsets.topic.replication.factor=1
EOF

cluster_id=$(bin/kafka-storage.sh random-uuid)
bin/kafka-storage.sh format --standalone -t "$cluster_id" -c "$kafka_lab/server.properties"
bin/kafka-server-start.sh "$kafka_lab/server.properties"
~~~

Once it starts, open another terminal in the Kafka directory and create the topic.

~~~bash
bin/kafka-topics.sh --bootstrap-server 127.0.0.1:9092 \
  --create --topic task-events --partitions 2 --replication-factor 1
~~~

This single node makes the steps easy to reproduce. Replication factor 1 means one copy of each partition in this setup.

## 4. Kafka — commit progress and replay with another group

Save this as `src/main/java/example/messaging/KafkaFlow.java` in your Maven project. Each record has a task ID as its key. The producer waits for and prints the broker's result. The consumer prints one record per poll and commits after printing. In a service, printing would be replaced by processing that must succeed before committing.

~~~java
package example.messaging;

import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.clients.producer.KafkaProducer;
import org.apache.kafka.clients.producer.ProducerConfig;
import org.apache.kafka.clients.producer.ProducerRecord;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.apache.kafka.common.serialization.StringSerializer;

import java.time.Duration;
import java.util.List;
import java.util.Properties;
import java.util.concurrent.TimeUnit;

public class KafkaFlow {
    private static final String SERVER = "127.0.0.1:9092";
    private static final String TOPIC = "task-events";

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("publish")) {
            publish();
        } else if (args.length == 3 && args[0].equals("read")) {
            read(args[1], Integer.parseInt(args[2]));
        } else {
            throw new IllegalArgumentException("Use publish or read <group> <count>");
        }
    }

    private static void publish() throws Exception {
        var config = new Properties();
        config.put(ProducerConfig.BOOTSTRAP_SERVERS_CONFIG, SERVER);
        config.put(ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG, StringSerializer.class);
        config.put(ProducerConfig.ACKS_CONFIG, "all");
        config.put(ProducerConfig.ENABLE_IDEMPOTENCE_CONFIG, true);

        try (var producer = new KafkaProducer<String, String>(config)) {
            send(producer, "task-42", "evt-1 TaskAssigned");
            send(producer, "task-77", "evt-2 TaskAssigned");
            send(producer, "task-42", "evt-3 TaskCompleted");
        }
    }

    private static void send(KafkaProducer<String, String> producer, String key, String event)
            throws Exception {
        var result = producer.send(new ProducerRecord<>(TOPIC, key, event)).get(10, TimeUnit.SECONDS);
        System.out.printf("Published %s partition=%d offset=%d%n", event, result.partition(), result.offset());
    }

    private static void read(String group, int count) {
        var config = new Properties();
        config.put(ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, SERVER);
        config.put(ConsumerConfig.GROUP_ID_CONFIG, group);
        config.put(ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class);
        config.put(ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG, false);
        config.put(ConsumerConfig.AUTO_OFFSET_RESET_CONFIG, "earliest");
        config.put(ConsumerConfig.MAX_POLL_RECORDS_CONFIG, 1);

        try (var consumer = new KafkaConsumer<String, String>(config)) {
            consumer.subscribe(List.of(TOPIC));
            long deadline = System.nanoTime() + Duration.ofSeconds(30).toNanos();
            int processed = 0;
            while (processed < count && System.nanoTime() < deadline) {
                for (var record : consumer.poll(Duration.ofMillis(250))) {
                    System.out.printf("%s read %s partition=%d offset=%d%n",
                            group, record.value(), record.partition(), record.offset());
                    consumer.commitSync(Duration.ofSeconds(5));
                    processed++;
                }
            }
            if (processed != count) {
                throw new IllegalStateException("Expected " + count + " records, read " + processed);
            }
        }
    }
}
~~~

From the Maven directory, publish once to the fresh topic. Read twice with the same group, then start an audit group.

~~~bash
mvn -q compile exec:java -Dexec.mainClass=example.messaging.KafkaFlow -Dexec.args=publish
mvn -q exec:java -Dexec.mainClass=example.messaging.KafkaFlow -Dexec.args='read notifications 2'
mvn -q exec:java -Dexec.mainClass=example.messaging.KafkaFlow -Dexec.args='read notifications 1'
mvn -q exec:java -Dexec.mainClass=example.messaging.KafkaFlow -Dexec.args='read audit 3'
~~~

On a fresh topic, the publish can look like this.

~~~text
Published evt-1 TaskAssigned partition=0 offset=0
Published evt-2 TaskAssigned partition=1 offset=0
Published evt-3 TaskCompleted partition=0 offset=1
~~~

The two records with key `task-42` use the same partition. Its assignment has the earlier offset. The notification group reads two records in the first run and the remaining record in the second run. The audit group reads all three because it has its own offsets and starts at the earliest retained data. When records span partitions, their order across partitions can vary. [Kafka consumer configuration](https://kafka.apache.org/43/configuration/consumer-configs/)

From the Kafka directory, inspect the committed position for each partition.

~~~bash
bin/kafka-consumer-groups.sh --bootstrap-server 127.0.0.1:9092 \
  --describe --group notifications
~~~

After all three records have been read, lag is zero on partitions where the group has a committed position. An empty partition can show dashes until the group commits a position there. The records remain available to another group until Kafka removes them under its retention policy.

## 5. Try a failure before a commit

In `KafkaFlow`, insert this block just before `consumer.commitSync(...)`.

~~~java
if (group.equals("retry-demo")) {
    throw new IllegalStateException("simulated failure");
}
~~~

Run the following command twice. Both runs fail after printing a record. Compare the partition and offset in the output. A record with no committed progress remains eligible to be read again. The poll order across partitions can vary.

~~~bash
mvn -q compile exec:java -Dexec.mainClass=example.messaging.KafkaFlow -Dexec.args='read retry-demo 1'
~~~

Remove the simulated failure and recompile with `-Dexec.args='read retry-demo 3'`. The group has no committed offsets from the failed runs, so it can process all three. If the failing code had created a database row or sent an email before crashing, you would need a stable event ID or an idempotency key to prevent a second effect. [Idempotent consumption and outbox](deep.md#9-delivery-guarantees-and-idempotency)

When finished, stop the local brokers you started with Ctrl+C. The RabbitMQ lab queues go away when their connection closes. Kafka keeps the topic and offsets in the temporary lab directory. Start with a fresh directory to repeat the Kafka steps with the same names.
