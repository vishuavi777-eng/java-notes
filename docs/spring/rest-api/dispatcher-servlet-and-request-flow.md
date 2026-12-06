# DispatcherServlet, Request Flow, Filters and Interceptors

## How a servlet request reaches a controller

![MVC request flow](../../assets/diagrams/spring-mvc-request-flow.svg)

1. Embedded servlet container (e.g. Tomcat in the Boot webmvc starter) accepts HTTP and selects servlet mapping/filter chain.
2. Servlet filters run before/after downstream processing; SecurityFilterChain is integrated here when security is configured.
3. DispatcherServlet acts as front controller. It asks HandlerMapping for matching handler and interceptor chain (RequestMappingHandlerMapping for annotated endpoints).
4. HandlerAdapter knows how to invoke that handler. RequestMappingHandlerAdapter uses argument resolvers for path/query/header/body arguments; HttpMessageConverter deserializes body where needed; binding and validation happen before controller invocation.
5. Interceptor preHandle occurs before handler adapter invocation; it can reject processing. Controller invokes business service (possibly through AOP proxy), and service invokes repository.
6. Return value handler selects view rendering or response-body processing. @ResponseBody/ResponseEntity uses message conversion and content negotiation. A REST response does not normally render a template.
7. Exceptions inside MVC are offered to HandlerExceptionResolver chain, e.g. exception handler resolver, response status resolver, default resolver. If unresolved, propagation/container/Boot error handling may apply.
8. Interceptor postHandle (normal handling), rendering if applicable, and afterCompletion (when applicable) occur; filters unwind. Response body may already be committed before postHandle, so it is too late for general response-body modifications there.

Async MVC can release servlet thread and dispatch later; exact callbacks differ. Do not assume request ThreadLocal automatically travels to worker threads.

## Filter vs interceptor vs AOP

| Aspect | Servlet Filter | MVC HandlerInterceptor | Spring AOP |
|---|---|---|---|
| Layer | Servlet container chain | DispatcherServlet handler execution | Managed bean method proxy |
| Applies to | Mapped requests, potentially non-MVC | Mapped MVC handlers | Matching method calls through proxy |
| Use | Request correlation, raw headers, security infrastructure | Handler metadata, MVC timing | Service timing, transactions, caching |
| Can stop? | Do not call chain.doFilter | preHandle returns false | Around advice can skip proceed |
| Error boundary | Before/around MVC | MVC | Business method |

Filter example: use OncePerRequestFilter for request correlation (consider async/error dispatch semantics). Never implement ad-hoc authentication in interceptor; use Spring Security. For body-level response modification use ResponseBodyAdvice where appropriate. Filter wrapping and servlet dispatch types matter for repeated invocation.

```java
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
class RequestTimingFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        long start = System.nanoTime();
        try {
            chain.doFilter(request, response);
        } finally {
            // Illustrative only; real applications use Micrometer observations.
            System.out.println("request nanos: " + (System.nanoTime() - start));
        }
    }
}
```

Use a bounded, validated correlation ID strategy and clear MDC in finally if used. Servlet filters should not log sensitive headers/bodies. Do not measure async request duration with this simple synchronous example without considering dispatch completion.

## Customize MVC without discarding Boot defaults

Use @Configuration implementing WebMvcConfigurer to register converters/interceptors and other supported adjustments. @EnableWebMvc switches to explicit MVC configuration, so avoid it unless you intend to take over. For method conversion issues inspect Content-Type, Accept, parameter names, message converter and mapping.

## Interview answer

DispatcherServlet does not directly call every controller. HandlerMapping selects it, HandlerAdapter resolves arguments and invokes it, and return handlers/converters build the response. Filters wrap servlet processing, interceptors wrap handler execution, and AOP wraps bean methods. Exception resolvers handle MVC errors, not arbitrary exceptions thrown before MVC.

## References

[DispatcherServlet sequence](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-servlet/sequence.html) · [Interceptors](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-servlet/handlermapping-interceptor.html) · [MVC exceptions](https://docs.spring.io/spring-framework/reference/7.0/web/webmvc/mvc-servlet/exceptionhandlers.html) · [Boot servlet MVC](https://docs.spring.io/spring-boot/4.1/reference/web/servlet.html)
