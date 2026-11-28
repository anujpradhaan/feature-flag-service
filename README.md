# Feature Flag Service

Spring Boot 4.2.0 feature flag service backed by AWS DynamoDB (with MiniStack + Testcontainers for integration tests).

## Build & Test

Requires Java 21, Maven, and Docker (for MiniStack Testcontainers integration tests):

```bash
# Clean build and run all tests
mvn -B clean test

# Run a single test class
mvn -B clean test -Dtest=FeatureFlagControllerTest
```

## Software Factory Setup (`gh-aw` + Google Gemini)

This repository is configured with **GitHub Agentic Workflows (`gh-aw`)** using the **Google Gemini** engine (`GEMINI_API_KEY`).

### Workflows
- `.github/workflows/ci.yml` — Deterministic CI (`mvn -B test` on JDK 21).
- `.github/workflows/issue-triage.md` — Triages new issues, maps impacted files in `src/`, and labels readiness.
- `.github/workflows/implement-issue.md` — Triggered by the `agent:implement` label (or `workflow_dispatch`); implements the issue and opens a draft PR.
- `.github/workflows/pr-review.md` — Reviews PR diffs for architecture, DynamoDB patterns, and test coverage.

---

## `gh aw` Command Reference

> **Important:** Always commit both the source `.github/workflows/<name>.md` and the compiled `.github/workflows/<name>.lock.yml` together.

### Compile & Validate
```bash
# Compile all agentic workflows in .github/workflows/*.md -> *.lock.yml
gh aw compile

# Compile a single workflow by ID or filename
gh aw compile issue-triage
gh aw compile implement-issue.md

# Approve new secrets/actions flagged by safe update mode during compilation
gh aw compile --approve

# Watch for .md changes and recompile automatically
gh aw compile --watch

# Validate frontmatter/schema without emitting .lock.yml files
gh aw validate

# Lint AW Markdown and generated Actions YAML
gh aw lint

# Check/apply codemods for deprecated fields or upgrade workflows
gh aw fix
gh aw upgrade
```

### Run & Monitor Workflows
```bash
# List workflows and check their status
gh aw list
gh aw status

# Manually trigger a workflow on GitHub Actions
gh aw run issue-triage
gh aw run implement-issue -f issue_number=1

# Enable / disable a workflow
gh aw enable implement-issue
gh aw disable implement-issue

# Download and analyze workflow run logs, or audit a specific run
gh aw logs implement-issue
gh aw audit <run-id-or-url>

# View workflow health metrics and run diagnostics
gh aw health
gh aw doctor
```

### Secrets & Labels Setup
```bash
# Configure Google Gemini API key secret
gh secret set GEMINI_API_KEY
gh aw secrets

# Create factory labels (one-time)
gh label create "agent:implement" --color "0E8A16" --description "Trigger agentic implementation PR"
gh label create "needs-triage" --color "FBCA04" --description "Needs triage"
gh label create "spec-ready" --color "1D76DB" --description "Ready for implementation"
```
