# Role-Based Access

## Roles, authorities, scopes and ownership

Spring GrantedAuthority stores a permission string. Role is a broad grouping; by default hasRole("ADMIN") checks ROLE_ADMIN (do not pass ROLE_ to hasRole). hasAuthority("TASK_ASSIGN") checks that exact string. A default JWT converter uses scope/scp to map to SCOPE_ authorities. A custom roles claim can be mapped explicitly; roles must be signed by a trusted issuer.

| Caller | Policy |
|---|---|
| ADMIN | Create employees, assign tasks |
| MANAGER | Assign within own team |
| EMPLOYEE | Read/update own assigned tasks |
| Anonymous | Only explicit public routes |

```java
http.authorizeHttpRequests(a -> a
    .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
    .requestMatchers(HttpMethod.POST, "/api/tasks").hasRole("ADMIN")
    .requestMatchers("/api/**").authenticated()
    .anyRequest().denyAll());
```

Rules match in order. Use HTTP methods where the same path has different operations; fallback deny. Never trust client role or employee ID to authorize.

## Method security

```java
@Configuration
@EnableMethodSecurity
class MethodSecurityConfig { }

@PreAuthorize("hasAuthority('TASK_ASSIGN')")
public TaskResponse assignTask(AssignTaskRequest request) {
    // execute authorized use case
}
```

Method-security advice intercepts calls on managed beans, analogous to transactions. Self-invocation may bypass advice; secure entry points and internal business checks. @PostAuthorize can inspect returned object but occurs after execution; avoid relying on it to prevent writes. @PreFilter/@PostFilter filter method collections and are not substitutes for bounded DB queries. URL security protects request routes, method security protects service operations, and query-level restrictions enforce actual ownership.

```java
@Transactional(readOnly = true)
public TaskResponse readOwnTask(long id, String authenticatedUserId) {
    Task task = repository.findByIdAndAssignedEmployeeId(id, authenticatedUserId)
        .orElseThrow(TaskNotFoundException::new);
    return TaskResponse.from(task);
}
```

Illustrative authenticated ID must be derived server-side from trusted principal (not a request parameter passed untrusted). Use stable issuer-qualified subject, map it to local employee ID, include tenant where appropriate. Query and update ownership inside same transaction to avoid time-of-check/time-of-use races. For a manager, enforce team membership too.

## Role changes

A signed JWT is a snapshot. Removing ADMIN at the database does not change older tokens. Short lifetimes reduce exposure; urgent changes require revocation/current permission version, or opaque token introspection. New tokens should use current account/role data on refresh. See [revocation](revocation.md).

## Interview Answer

Roles group users, authorities express exact permissions, scopes restrict token capabilities. I check endpoint and method policies plus object ownership/tenant constraints. Authentication is not enough to stop unauthorized record access.

[Request authorization](https://docs.spring.io/spring-security/reference/7.1/servlet/authorization/authorize-http-requests.html) · [Method security](https://docs.spring.io/spring-security/reference/7.1/servlet/authorization/method-security.html)
