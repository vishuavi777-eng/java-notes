# Technical Interview Prep

<span data-hide-page-complete="true"></span>

Use the deep guide for execution flow, compact notes for spoken answers, visual revision for mechanisms, and tutorials for hands-on practice. For the canonical topic-by-topic lessons, use the [learning roadmap](../index.md#main-study-roadmap).

## Java Multithreading

- [Deep Preparation Notes](java-multithreading/deep.md) trace shared state, locks, queues, interruptions, futures, and virtual threads. The [hands-on tutorial](java-multithreading/tutorial.md) shows these behaviors in runnable Java examples.
- [Compact Interview Notes](java-multithreading/compact.md) cover the theory in simple technical English, followed by nine practice questions.
- [Visual Revision](java-multithreading/diagrams.md) shows which submissions get a worker, go to the queue, or get rejected.

## Spring Boot Foundations

- [Deep Preparation Notes](spring-boot-foundations/deep.md) explain the container, bean creation, configuration, and proxies with a worked Java example.
- [Compact Interview Notes](spring-boot-foundations/compact.md) cover the interview theory in simple technical English, followed by seven practice questions.
- [Visual Revision](spring-boot-foundations/diagrams.md) shows how Boot starts and how Spring creates and connects beans.

## Spring MVC and REST APIs

- [Deep Preparation Notes](spring-mvc-rest/deep.md) follow an HTTP request through Spring MVC and include a working Employee API example.
- [Compact Interview Notes](spring-mvc-rest/compact.md) explain request mapping, validation, HTTP methods, and error handling, followed by eight practice questions.
- [Visual Revision](spring-mvc-rest/diagrams.md) shows where a create request can succeed or fail.

## Spring Data JPA and Transactions

- [Deep Preparation Notes](spring-data-jpa/deep.md) cover entity state, transactions, relationships, fetching, and query choices. The [hands-on tutorial](spring-data-jpa/tutorial.md) lets you run the Employee and Department example and check the SQL.
- [Compact Interview Notes](spring-data-jpa/compact.md) explain the interview topics in simple technical English, followed by nine practice questions.
- [Visual Revision](spring-data-jpa/diagrams.md) shows what happens when a flushed update commits or rolls back.

## Spring Security and JWT

- [Deep Preparation Notes](spring-security-jwt/deep.md) explain login, filters, roles, token validation, refresh, and logout. The [hands-on tutorial](spring-security-jwt/tutorial.md) lets you log in and test user and admin requests.
- [Compact Interview Notes](spring-security-jwt/compact.md) explain the theory in simple technical English, followed by eight practice questions.
- [Visual Revision](spring-security-jwt/diagrams.md) shows how login and token checks lead to access, 401, or 403.

## JUnit, Mockito, and Spring Testing

- [Deep Preparation Notes](spring-testing/deep.md) explain how to choose and write each test. The [hands-on tutorial](spring-testing/tutorial.md) tests the same Employee API at four levels.
- [Compact Interview Notes](spring-testing/compact.md) cover JUnit, Mockito, and Spring test scopes in simple technical English, followed by eight practice questions.
- [Visual Revision](spring-testing/diagrams.md) shows which parts of the app run in each test.

## MySQL Interview Preparation

- [Deep Preparation Notes](mysql/deep.md) explain SQL patterns, transactions, and query plans. The [hands-on tutorial](mysql/tutorial.md) lets you run the queries against one Employee dataset.
- [Compact Interview Notes](mysql/compact.md) cover the interview theory in simple technical English, followed by nine practice questions.
- [Visual Revision](mysql/diagrams.md) shows why the placement of a LEFT JOIN filter changes the result.

## Microservices Architecture and Communication

- [Deep Preparation Notes](microservices-architecture/deep.md) cover service boundaries, contracts, failure handling, discovery, gateways, configuration, and observability. The [hands-on tutorial](microservices-architecture/tutorial.md) runs Employee Service and Task Service locally.
- [Compact Interview Notes](microservices-architecture/compact.md) explain the interview theory in simple technical English, followed by nine practice questions.
- [Visual Revision](microservices-architecture/diagrams.md) follows a task assignment through both services and shows when a task is saved.

## Resilience4j

- [Deep Preparation Notes](resilience4j/deep.md) explain how the policies work using the Task Service to Employee Service call.
- [Compact Interview Notes](resilience4j/compact.md) explain the interview topics in plain language and give you eight questions to practice aloud.
- [Visual Revision](resilience4j/diagrams.md) shows circuit breaker states and how retry order affects breaker metrics.

## Redis and Caching

- [Deep Preparation Notes](redis-caching/deep.md) cover Redis data types, cache-aside, Spring caching, invalidation, memory pressure, locks, and shared Redis. The [hands-on tutorial](redis-caching/tutorial.md) runs an Employee API with Spring Boot and Redis.
- [Compact Interview Notes](redis-caching/compact.md) explain the theory in simple technical English and include nine practice questions.
- [Visual Revision](redis-caching/diagrams.md) shows the read, cache hit, cache miss, and update in one diagram.

## RabbitMQ and Kafka

- [Deep Preparation Notes](rabbitmq-kafka/deep.md) explain routing, acknowledgements, partitions, offsets, replication, and safe retries. The [hands-on tutorial](rabbitmq-kafka/tutorial.md) runs the Employee Task example with both brokers.
- [Compact Interview Notes](rabbitmq-kafka/compact.md) explain the theory in simple technical English, followed by ten practice questions.
- [Visual Revision](rabbitmq-kafka/diagrams.md) compares a routed queue delivery with a retained topic read in one diagram.

## Custom AI Agent Development

- [Custom AI agent interview guide](custom-ai-agent-development.md) connects the concepts to Java backend development.
- [Full GenAI module](../genai/index.md) covers LLM internals, RAG, security, tool calling, architecture and the offline lab.

## Docker and CI/CD

- [Complete Docker, Jenkins and CI/CD learning path](../docker-ci-cd/index.md) includes internals, troubleshooting, multi-service pipelines, security and deployment.

- [Deep Preparation Notes](docker-ci-cd/deep.md) explain images, networking, storage, Maven, Jenkins, quality gates, and releases. The [hands-on tutorial](docker-ci-cd/tutorial.md) builds Spring Boot with Redis and runs a Compose smoke test.
- [Compact Interview Notes](docker-ci-cd/compact.md) explain the theory in simple technical English and include nine practice questions.
- [Visual Revision](docker-ci-cd/diagrams.md) follows one commit through verification, image creation, and release in one diagram.
