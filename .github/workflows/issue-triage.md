---
description: Triage new issues, inspect impacted source files, and label readiness
on:
  issues:
    types: [opened, reopened]
  workflow_dispatch:
permissions:
  contents: read
  issues: read
engine: gemini
model: gemini-3.8-flash
max-turns: 100
tools:
  github:
    toolsets: [issues]
safe-outputs:
  threat-detection: false
  add-comment:
    max: 1
  add-labels:
    allowed: [needs-triage, spec-ready, agent:implement, enhancement, bug, documentation]
    max: 3
---

# Issue Triage

You are triaging issue #${{ github.event.issue.number }} in `feature-flag-service`.

{{#runtime-import .github/workflows/shared/repo-context.md}}

## Instructions

1. Read the issue title and body carefully.
2. Inspect the relevant files under `src/` to understand what exists and what is affected.
3. Post a single concise triage comment on the issue containing:
   - **Summary:** 1-2 sentences restating the goal.
   - **Impacted Files / Packages:** Exact paths under `src/` (or root files like `pom.xml` if missing).
   - **Implementation Outline:** Brief bulleted plan.
   - **Readiness:** Whether the spec has clear acceptance criteria. If anything is ambiguous, list specific questions for the author.
4. Update labels:
   - If acceptance criteria are clear and actionable, add `spec-ready`.
   - If critical details are missing, keep `needs-triage`.
