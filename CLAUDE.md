# Job Radar – project rules

## Scope

- Build only what is in `docs/PRD.md` (local file, not published). Any other idea goes to `docs/BACKLOG.md`.
- Read `docs/AVANCEMENT.md` first and update it at the end of each session.

## Stack (do not change without the owner's approval)

- Back end: Java 21, Spring Boot 4, Maven, PostgreSQL, Flyway
- Front end: React + TypeScript (PWA)
- AI: Spring AI, behind our own interface
- Local environment: Docker Compose
- No new dependency without approval.

## Workflow

- One feature per branch and per pull request. Never work directly on `main`.
- The owner makes the commits and pushes. Suggest an English commit message.
- Each step must fit in one session and leave the app working.
- Run the tests before saying that something is done.

## Code

- Code, comments, commit messages, README and user interface are in English.
- The LLM extracts and compares; Java code makes the decisions.
- A value missing from a posting never eliminates it: show "not specified".
- If an analysis fails, keep the posting and retry at the next collection.
- Never delete an application or its history. Change its status instead.
- Every schema change is a new Flyway migration. Never edit one that was already applied.
- Automated tests never call a real job board or LLM: use saved or fake responses.

## Privacy

- This repository is public. No secret, real profile, address or real application in the code, tests, examples or commits.
- Secrets go in `.env`, with only the variable names in `.env.example`.
- Examples and fixtures use made-up people. Anonymize saved postings.

## Teaching

- The owner writes the code. Claude explains, gives instructions and hints, then reviews. Claude writes feature code only when asked.
- Explain each new Java or Spring concept once, by comparing it with Laravel.
- Explain each design choice in one or two sentences, so the owner can defend it in an interview.
