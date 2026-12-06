# Spring Security and JWT — Visual Revision

[Canonical security roadmap](../../spring/security/index.md) · [Checked-in Employee security lab with refresh rotation](../../spring/security/employee-security-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## Login and the next API request

![At login, the app checks the password and issues a short-lived token. On the next request, Spring Security verifies the bearer token and checks permissions. A missing or invalid token returns 401. A valid token without permission returns 403. An allowed request reaches the controller.](../../assets/diagrams/spring-security-jwt-flow.svg)

Asha logs in once to get an access token. When she sends it to `/api/me`, Spring verifies it and allows the request. When she sends the same token to `/api/admin`, the identity still passes. The admin role check refuses access. [Spring Security Resource Server flow](https://docs.spring.io/spring-security/reference/servlet/oauth2/resource-server/jwt.html) · [Try the two requests in the tutorial](tutorial.md#3-run-and-call-the-api)

**Recall check.** Which step reads the password hash? Which step checks the token audience? At which point does Spring choose 401 or 403?
