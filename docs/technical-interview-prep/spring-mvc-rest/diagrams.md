# Spring MVC and REST APIs — Visual Revision

[Updated canonical lessons](../../spring/rest-api/index.md) · [Employee API hands-on lab](../../spring/rest-api/employee-api-lab.md)

[Deep preparation notes](deep.md) · [Compact interview notes](compact.md)

## Follow POST /employees

![DispatcherServlet selects the POST handler. Spring reads JSON into a DTO, validates the fields, and calls the controller and service. Invalid JSON or fields return 400. A duplicate email returns 409. Success returns 201 with a Location header and the new employee's JSON.](../../assets/diagrams/spring-mvc-employee-request.svg)

Broken JSON stops at the converter. A blank name stops at DTO validation. A duplicate email reaches the service because checking it needs the current employee data. In each case, the API gives the caller a response that says what to fix. [Spring MVC validation](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html) · [Deep notes on error handling](deep.md#5-validation-and-exception-handling)

**Recall check.** Trace one valid request, then explain where it would stop if the name were blank. Would the service run in both cases?
