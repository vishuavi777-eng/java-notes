# JUnit, Mockito, and Spring Testing — Visual Revision

[Canonical testing roadmap](../../spring/testing/index.md) · [Checked-in Employee testing lab](../../spring/testing/employee-testing-lab.md)

[Deep preparation notes](deep.md) · [Hands-on tutorial](tutorial.md) · [Compact interview notes](compact.md)

## What runs in each test?

![The unit test runs the service with a mock repository. The MVC test uses MockMvc to run the controller with a mock service. The JPA test runs a repository against H2. The full application test sends real HTTP through the controller, service, and repository to H2.](../../assets/diagrams/spring-testing-scopes.svg)

Start with the behavior you want to check. A name-cleaning rule belongs in the service test. HTTP validation belongs in the MVC test. A derived query needs a repository and a database. To prove that a POST stores data that a later GET can read, use the full application test from the lab. [Run the four test classes](tutorial.md#7-run-the-tests-in-order)

**Recall check.** Which test catches a typo in the derived query? Which test catches a missing `@Valid` on the request body?
