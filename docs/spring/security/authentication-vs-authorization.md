# Authentication vs Authorization

## Definition

Authentication establishes a trusted identity from evidence (password, certificate, session or verified token). Authorization decides whether that identity can perform this operation on this resource. An anonymous caller may be allowed a public resource; authentication is not required for every request.

| | Authentication | Authorization |
|---|---|---|
| Question | Who or what is calling? | May this caller do this? |
| Input | Credential and identity | Principal, authorities, resource/tenant and policy |
| Spring components | AuthenticationManager, providers | AuthorizationManager, request rules, method interceptors |
| Failure in bearer API | 401, usually Bearer challenge | 403 for valid credentials lacking access |
| Example | Verify Asha's password | Allow Asha to view only her tasks |

## Walk through a request

1. Client supplies a credential; security validates it.
2. Authentication holds principal, credentials (normally erased after login), granted authorities and authentication status.
3. Access policy checks endpoint and actual record; do not read task just because caller knows its ID.
4. Return permitted response, or deny with minimal disclosure. Sometimes a consistent 404 policy prevents resource enumeration.

Session ID and access token are both credentials. Authentication can be a human or a workload identity. MFA adds a second independent factor; an authorization role is not a factor. Authentication proves identity at a time, not that every later action is safe.

## Employee example

An ADMIN can assign tasks. An EMPLOYEE can view assigned tasks; a MANAGER may assign only within their own team. Role alone cannot decide ownership/tenant restrictions. See [role-based access](role-based-access.md).

## Interview Answer

Authentication validates identity. Authorization checks permissions against the requested operation and record. I enforce both on the backend; valid credentials alone never imply access to every employee's data.
