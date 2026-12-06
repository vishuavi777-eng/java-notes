# Redis and Caching — Hands-on Tutorial

[Canonical lessons](../../redis-caching/index.md) · [Quick revision](../../quick-revision/redis-caching.md) · [Database-backed cache lab](../../redis-caching/employee-cache-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md) · [Cache-aside diagram](diagrams.md)

Build a Spring Boot API that reads an employee's department. An in-memory map acts as the backing store. Redis holds a copy of each department for 30 seconds. The app logs every backing-store read so you can tell a cache hit from a miss.

The extracted **Redis Caching Masterclass** introduces this flow in Parts 1 and 3 and covers invalidation and locking in Parts 4 and 5. [Original conversation](https://chatgpt.com/share/6b105bfc-d034-83e8-a468-25d223344e6d)

## 1. Start local Redis

Use Java 17 or later, Maven, and a local installation of `redis-server` and `redis-cli`. Run this Redis process in its own terminal. It uses port 6380 and does not write data to disk.

~~~bash
redis-server --bind 127.0.0.1 --port 6380 --save "" --appendonly no
~~~

From another terminal, run `redis-cli -p 6380 PING`. Expect `PONG`. If Redis reports an invalid locale on startup, add `--locale-collate C` to the server command.

## 2. Create the application

Create the following three files in a new Maven project.

### `pom.xml`

~~~xml
<project xmlns="http://maven.apache.org/POM/4.0.0">
    <modelVersion>4.0.0</modelVersion>
    <parent>
        <groupId>org.springframework.boot</groupId>
        <artifactId>spring-boot-starter-parent</artifactId>
        <version>4.1.0</version>
        <relativePath/>
    </parent>
    <groupId>example</groupId>
    <artifactId>employee-cache-lab</artifactId>
    <version>1.0.0</version>
    <properties>
        <java.version>17</java.version>
    </properties>
    <dependencies>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-webmvc</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-cache</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-data-redis</artifactId>
        </dependency>
        <dependency>
            <groupId>org.springframework.boot</groupId>
            <artifactId>spring-boot-starter-validation</artifactId>
        </dependency>
    </dependencies>
    <build>
        <plugins>
            <plugin>
                <groupId>org.springframework.boot</groupId>
                <artifactId>spring-boot-maven-plugin</artifactId>
            </plugin>
        </plugins>
    </build>
</project>
~~~

### `src/main/resources/application.properties`

~~~properties
server.address=127.0.0.1
server.port=8083
spring.data.redis.host=127.0.0.1
spring.data.redis.port=6380
spring.data.redis.connect-timeout=1s
spring.data.redis.timeout=1s
lab.cache.ttl-seconds=30
~~~

### `src/main/java/example/cache/EmployeeCacheApplication.java`

~~~java
package example.cache;

import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.RedisSerializationContext.SerializationPair;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@SpringBootApplication
public class EmployeeCacheApplication {
    public static void main(String[] args) {
        SpringApplication.run(EmployeeCacheApplication.class, args);
    }
}

@Configuration(proxyBeanMethods = false)
@EnableCaching
class CacheConfig {
    @Bean
    RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory,
                                   @Value("${lab.cache.ttl-seconds}") long ttlSeconds) {
        var config = RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(ttlSeconds))
                .disableCachingNullValues()
                .computePrefixWith(name -> "employee-lab:v1:" + name + ":")
                .serializeValuesWith(SerializationPair.fromSerializer(StringRedisSerializer.UTF_8));

        return RedisCacheManager.builder(connectionFactory)
                .withCacheConfiguration(EmployeeService.CACHE, config)
                .disableCreateOnMissingCache()
                .build();
    }
}

@Service
class EmployeeService {
    static final String CACHE = "employee-departments";
    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);
    private final Map<Long, String> departments = new ConcurrentHashMap<>(Map.of(1L, "Engineering"));

    @Cacheable(cacheNames = CACHE, key = "#p0")
    public String readDepartment(long id) {
        log.info("source_read employeeId={}", id);
        String department = departments.get(id);
        if (department == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return department;
    }

    @CacheEvict(cacheNames = CACHE, key = "#p0")
    public String updateDepartment(long id, String department) {
        if (departments.replace(id, department) == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Employee not found");
        }
        return department;
    }
}

@RestController
@RequestMapping("/employees/{id}/department")
class EmployeeController {
    private final EmployeeService employees;

    EmployeeController(EmployeeService employees) {
        this.employees = employees;
    }

    @GetMapping
    DepartmentView read(@PathVariable("id") long id) {
        return new DepartmentView(id, employees.readDepartment(id));
    }

    @PutMapping
    DepartmentView update(@PathVariable("id") long id, @Valid @RequestBody DepartmentUpdate body) {
        return new DepartmentView(id, employees.updateDepartment(id, body.department()));
    }

    record DepartmentView(long id, String department) {}
    record DepartmentUpdate(@NotBlank String department) {}
}
~~~

Spring Boot configures the Redis connection using the application properties. The cache manager configures a single named cache and stores its values as UTF-8 text. Both annotations use `#p0`, which means the first argument, so an update removes the same key that a read fills. The controller calls the service through Spring's proxy. [Spring Boot caching](https://docs.spring.io/spring-boot/reference/io/caching.html) · [Spring Data Redis cache configuration](https://docs.spring.io/spring-data/redis/reference/redis/redis-cache.html)

Start the app in a second terminal.

~~~bash
mvn spring-boot:run
~~~

## 3. Observe a miss, a hit, and expiry

Run these commands in a third terminal. Run the two requests within the 30-second TTL.

~~~bash
endpoint=http://127.0.0.1:8083/employees/1/department
cache_key=employee-lab:v1:employee-departments:1

redis-cli -p 6380 EXISTS "$cache_key"
curl -sS "$endpoint"
redis-cli -p 6380 GET "$cache_key"
redis-cli -p 6380 TTL "$cache_key"
curl -sS "$endpoint"
redis-cli -p 6380 TTL "$cache_key"
~~~

The initial `EXISTS` returns 0 on a fresh Redis instance. Both requests return `{"id":1,"department":"Engineering"}`. After the first request, Redis contains `Engineering` and the app logs `source_read employeeId=1`. The second request adds no backing-store log. The TTL continues counting down on a hit and may show the same number if the commands run within one second.

~~~bash
sleep 31
redis-cli -p 6380 TTL "$cache_key"
curl -sS "$endpoint"
~~~

After the wait, `TTL` returns -2 because the key has expired. The request still returns Engineering. The app logs another backing-store read and fills Redis again.

## 4. Update the department and check invalidation

~~~bash
curl -sS -X PUT "$endpoint" \
  -H 'Content-Type: application/json' \
  -d '{"department":"Platform"}'
redis-cli -p 6380 EXISTS "$cache_key"
curl -sS "$endpoint"
redis-cli -p 6380 GET "$cache_key"
~~~

The update returns Platform. The key is absent immediately after the update. The next GET reads Platform from the backing store, logs that read, and caches the new value. With a real database, arrange for the eviction to happen after a successful commit. The map update is immediate in this lab.

Try a GET for employee 999. It returns 404 and leaves no `employee-lab:v1:employee-departments:999` key. A PUT with `{"department":""}` returns 400 before it calls the service.

## 5. Stop Redis and observe the default failure

Stop the lab Redis process with Ctrl+C and try `curl -i "$endpoint"`. The request returns HTTP 500. The default cache error handler propagates the cache lookup failure, so this request adds no backing-store read log. A cache eviction can also fail after a successful backing-store update. The [deep notes](deep.md#7-when-redis-is-down) explain how to design for both failures. [Spring default cache error handler](https://docs.spring.io/spring-framework/docs/current/javadoc-api/org/springframework/cache/interceptor/SimpleCacheErrorHandler.html)

Restart Redis with the same command and try the GET again. It loads Platform and fills the empty cache. The app process still holds Platform in its map. Restarting the app resets its map to Engineering. Stop both lab processes before repeating the full tutorial.

## 6. Try a lock with a lease

With the lab Redis running, enter these commands within 60 seconds. Use this separate key so the test does not affect the employee's cache entry.

~~~bash
lock_key=employee-lab:lock:1
redis-cli -p 6380 SET "$lock_key" owner-a NX PX 60000
redis-cli -p 6380 SET "$lock_key" owner-b NX PX 60000

release='if redis.call("GET", KEYS[1]) == ARGV[1] then
  return redis.call("DEL", KEYS[1])
else
  return 0
end'

redis-cli -p 6380 EVAL "$release" 1 "$lock_key" owner-b
redis-cli -p 6380 EVAL "$release" 1 "$lock_key" owner-a
~~~

The first `SET` returns `OK`. The second returns nil because the key exists. The release with `owner-b` returns 0. The release with `owner-a` returns 1 and deletes the key. A real acquisition uses a fresh random owner token. The lease sets how long Redis will hold the lock. Work that runs past its lease can overlap with the next owner. [Redis distributed lock pattern](https://redis.io/docs/latest/develop/clients/patterns/distributed-locks/)
