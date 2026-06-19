# Security Policy

## Reporting

Please report suspected security issues privately to the maintainer before publishing details.

## Credential Handling

Tails reads sensitive configuration from environment variables. Do not commit `.env` files, cloud provider credentials, database passwords, WeChat secrets, map keys, AI provider keys, production hosts, or private user data.

If a real secret was ever committed, rotate it immediately in the provider console. For a public repository, also consider rewriting Git history before the first public push.

## Data Handling

Do not publish SQL dumps that contain real names, phone numbers, addresses, avatar URLs, uploaded files, forum content, attendance locations, or production business data. Prefer schema-only SQL plus anonymized seed data.

## Known Hardening Work

- Hash passwords with BCrypt or Argon2 before storage.
- Enforce backend permissions for management APIs.
- Avoid trusting request-body user identifiers in student self-service APIs.
- Add uniqueness constraints and transactions for attendance and leave workflows.
- Add automated secret scanning in CI.
