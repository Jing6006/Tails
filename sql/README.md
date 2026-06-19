# SQL Scripts

This directory is reserved for database schema, migration scripts, and anonymized seed data.

Before publishing SQL files, make sure they do not contain:

- Real names, phone numbers, addresses, or student records.
- Production attendance, leave, learning, or forum data.
- Cloud storage URLs that point to private buckets or personal uploads.
- Database passwords, tokens, API keys, or other credentials.

Recommended public layout:

- `schema.sql`: table structure only.
- `seed-demo.sql`: small anonymized demo data set.
- `migrations/`: incremental upgrade scripts.

Local full database dumps should stay untracked.
