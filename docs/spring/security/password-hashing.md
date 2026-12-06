# Password Hashing

## Why adaptive hashing?

Passwords have low entropy compared with random cryptographic secrets. A fast hash (SHA-256 alone) lets attackers try billions of guesses offline if the database leaks. Password encoders use salt and deliberately expensive algorithms. Encryption is reversible; a password verifier does not need to recover the original.

| Algorithm | Use |
|---|---|
| BCrypt | Adaptive cost, built-in random salt; widely supported; input length limitations (72 bytes) |
| Argon2id | Memory-hard, preferred in many new password systems if supported/configured |
| PBKDF2 | Iterated KDF, often used where compliance requires it |
| SHA-256 | Fast digest; suitable for high-entropy opaque token lookup, not raw passwords |

Tune cost with realistic load and security requirements. Salt is unique, non-secret and stored with hash; pepper is an optional separately managed secret requiring a rotation plan. Never truncate passwords silently; account for UTF-8 byte length and encoder limits.

## Registration and login

```java
@Bean
PasswordEncoder passwordEncoder() {
    return PasswordEncoderFactories.createDelegatingPasswordEncoder();
}

// registration in service:
String stored = encoder.encode(rawPassword);
// authentication:
boolean correct = encoder.matches(candidatePassword, stored);
```

Spring's delegating encoder stores algorithm identifier such as {bcrypt} followed by the encoded value. BCrypt includes version, cost and salt. Encoding the same password twice normally yields different strings; matches recomputes with the stored parameters. Do not compare two fresh encoded strings. Use upgradeEncoding and a controlled successful-login hash upgrade (e.g. UserDetailsPasswordService), not mass conversion without originals.

## Practical safeguards

- Validate registration input, cap request size and rate limit login; credential stuffing is an online threat.
- Use TLS, avoid logging bodies/passwords, exclude hash from all DTOs. Never return password hash to frontend.
- Generic login errors; monitor credential abuse without leaking account existence. Prefer standard provider's timing mitigations.
- Apply MFA/risk controls as appropriate. Reset tokens should be high-entropy, short-lived, hashed, one use; revoke relevant sessions after reset.

## Interview Answer

I store adaptive salted password hashes, never plaintext or reversible passwords. BCrypt verifies with matches using the salt and cost encoded in the hash. DelegatingPasswordEncoder supports migration of algorithms over time. Rate limiting and TLS protect the online login flow.

[Spring password storage](https://docs.spring.io/spring-security/reference/7.1/features/authentication/password-storage.html) · [OWASP password storage guidance](https://cheatsheetseries.owasp.org/cheatsheets/Password_Storage_Cheat_Sheet.html)
