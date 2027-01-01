# Job Radar

A mobile-first web app that collects developer job postings in Toronto, explains how well each one matches a profile, and tracks applications.

> **Status:** early development. Daily collection from Greenhouse, Ashby and Lever works, with deduplication; the other features below are planned.

## Why

Keyword-based job alerts are noisy: they match a title, not the actual requirements. Job Radar reads the whole posting, compares it requirement by requirement, and shows its reasoning.

## Planned features

1. **Daily collection** from public Greenhouse, Ashby and Lever job boards, with deduplication.
2. **Posting analysis** by an LLM: structured data, a requirement-by-requirement match and a one-sentence explanation.
3. **List and tracking**: sort, filter, and change an application's status in one tap.
4. **Manual entry**: paste a posting from anywhere and get the same analysis.
5. **Morning notification** with the new postings and the best match.

## Design choice: the LLM reads, the code decides

The LLM only turns free text into structured data and compares it with the profile. Collection, deduplication, elimination rules (salary, experience, title) and application statuses are plain Java, so they are deterministic and testable.

## Tech stack

- **Back end:** Java 21, Spring Boot, PostgreSQL, Flyway
- **Front end:** React, TypeScript, installable as a PWA
- **AI:** Claude through Spring AI, behind an interface so the provider can be replaced
- **Tooling:** Docker Compose, GitHub Actions
