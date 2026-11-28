# Feature Flag Service

Spring Boot feature flag service backed by AWS DynamoDB (with MiniStack + Testcontainers for integration tests).

## Software Factory Setup

This repository is configured with **GitHub Agentic Workflows (`gh-aw`)** using the **Google Gemini** engine (`GEMINI_API_KEY`).

### Workflows
- `ci.yml` — Deterministic CI (`mvn -B test` when `pom.xml` is present).
- `issue-triage.md` — Triages new issues, maps impacted files in `src/`, and labels readiness.
- `implement-issue.md` — Triggered by the `agent:implement` label; implements the issue and opens a draft PR.
- `pr-review.md` — Reviews PR diffs for architecture, DynamoDB patterns, and test coverage.

> **Note:** `pom.xml` is intentionally omitted in the initial repository state so it can be tested as the first agentic issue.
