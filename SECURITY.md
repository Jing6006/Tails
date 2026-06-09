# Security Policy

## Reporting

Please report suspected security issues privately to the project maintainer before publishing details.

## Credential Handling

This project is configured through environment variables. Do not commit `.env` files, cloud provider keys, database passwords, WeChat app secrets, map keys, AI provider keys, or production host credentials.

If a secret was committed, rotate it immediately and rewrite repository history before opening the project publicly.

## Known Hardening Work

- Add backend permission enforcement for management APIs instead of relying on frontend route guards.
- Hash user passwords with BCrypt or Argon2 before storing them.
- Stop trusting request-body `studentId` for student self-service endpoints.
- Add uniqueness constraints and transactions for attendance and leave workflows.
