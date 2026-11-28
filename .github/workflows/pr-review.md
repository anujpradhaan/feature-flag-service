---
description: Review pull request diffs for architecture, DynamoDB patterns, and test coverage
on:
  pull_request:
    types: [opened, synchronize, ready_for_review]
permissions:
  contents: read
  pull-requests: read
engine: gemini
model: gemini-3.8-flash
max-turns: 20
tools:
  github:
    toolsets: [pull_requests]
safe-outputs:
  threat-detection: false
  add-comment:
    max: 1
---

# Pull Request Review

Review pull request #${{ github.event.pull_request.number }}.

{{#runtime-import .github/workflows/shared/repo-context.md}}

## Instructions

1. Fetch the PR metadata, description, and changed file diffs using GitHub tools.
2. Review the changes against:
   - **Correctness & Edge Cases:** Null handling, exception mapping, Spring configuration, and DynamoDB entity/repository behavior.
   - **Architecture & Scope:** Adherence to `controller -> service -> strategy/rules -> repository` layering and minimal, focused diffs.
   - **Tests & Verification:** Unit/integration test coverage for new or changed behavior.
   - **Security:** No hardcoded credentials, tokens, or unsafe workflow permissions.
3. Post one concise review comment on the PR:
   - **Verdict:** Approve / Request Changes / Needs Minor Tweaks (advisory).
   - **Findings:** Bullet list of concrete, file-referenced issues or confirmations. Avoid nitpicks.
