# MockMvc Controller Test

## Why MockMvc?

Calling controller methods directly skips DispatcherServlet, request mapping, conversion, validation, exception resolvers and security filters. MockMvc runs MVC with mock servlet request/response objects, without a network server.

```java
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

@WebMvcTest(EmployeeController.class)
class EmployeeControllerTest {
    @Autowired MockMvc mvc;
    @MockitoBean EmployeeService service;

    @Test
    void createsEmployee() throws Exception {
        when(service.create("Asha")).thenReturn(new EmployeeView(7L, "Asha"));
        mvc.perform(post("/employees")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {"name":"Asha"}
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/employees/7"))
            .andExpect(jsonPath("$.name").value("Asha"));
        verify(service).create("Asha");
    }
}
```

Imports for MVC builders/matchers, JUnit and Mockito omitted in excerpt; full lab includes them. Boot 4 uses spring-boot-starter-webmvc-test and relocated package above. @MockBean was older Boot and is not appropriate on 4.1. MockitoBean registers the service mock in Spring context (not the same as @Mock).

## Test negative HTTP paths

```java
mvc.perform(post("/employees")
        .contentType(MediaType.APPLICATION_JSON)
        .content("{\"name\":\"  \"}"))
    .andExpect(status().isBadRequest());
verifyNoInteractions(service);
```

Add malformed JSON, unknown ID (404), invalid media type, role checks when relevant, headers and error contract. Status alone is insufficient if body is wrong. JsonPath assertions test specific fields, not incidental serialization ordering.

## Choosing configuration

| Test setup | What it exercises |
|---|---|
| standaloneSetup(controller) | Selected MVC components; you configure additional advice/converters/filters |
| @WebMvcTest | MVC slice, configured web infrastructure and selected controller, collaborators overridden |
| @SpringBootTest + @AutoConfigureMockMvc | Full app wiring, still mock servlet transport |
| RANDOM_PORT | Real HTTP server; client sends requests over network |

Slices do not load arbitrary services/repositories; deliberately import relevant security config/advice if not discovered. Never disable filters just to make an authorization test pass; see [security testing](security-testing.md).

## Interview Answer

MockMvc tests HTTP behavior without a port. WebMvcTest loads the MVC slice, MockitoBean replaces service dependencies, and assertions check status, headers, JSON, validation and security behavior.

[MockMvc reference](https://docs.spring.io/spring-framework/reference/testing/mockmvc.html) · [Boot 4.1 MVC tests](https://docs.spring.io/spring-boot/4.1/reference/testing/spring-boot-applications.html)
