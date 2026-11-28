---
description: Implement an issue labeled agent:implement and open a draft pull request
on:
  issues:
    types: [labeled]
  workflow_dispatch:
    inputs:
      issue_number:
        description: "Issue number to implement"
        required: true
        type: string
if: github.event_name == 'workflow_dispatch' || github.event.label.name == 'agent:implement'
permissions:
  contents: read
  issues: read
  pull-requests: read
engine: gemini
model: gemini-3.8-flash
max-turns: 100
concurrency:
  job-discriminator: "${{ github.run_id }}"
tools:
  github:
    toolsets: [issues, pull_requests]
  edit: true
  bash: ["*"]
safe-outputs:
  threat-detection: false
  create-pull-request:
    draft: true
    title-prefix: "[agent] "
    max: 1
  add-comment:
    max: 1
---

# Implement Issue

Implement the requested changes for issue #${{ github.event.issue.number || inputs.issue_number }} and open a draft pull request.

{{#runtime-import .github/workflows/shared/repo-context.md}}

## Instructions

1. Fetch and read the issue details (title, body, and any triage/clarification comments) using GitHub tools.
2. Inspect the codebase under `src/` and any existing config files to ensure full compatibility with existing Java packages, Spring Boot configuration, and tests.
3. Implement the requested changes cleanly and minimally:
   - Follow existing code style, package conventions, and Lombok/Spring patterns.
   - Do not modify unrelated files.
   - Never hardcode secrets or credentials.
4. Verify your changes:
   - If `pom.xml` exists (or was created as part of this task), run `mvn -B test-compile` and `mvn -B test` (or `mvn -B verify` as appropriate) and fix any compiler or test errors.
   - If external `uk.co.gojoko.mosaic.*` artifacts are referenced in `src/` and unavailable from Maven Central, document or handle them strictly according to the issue's acceptance criteria.
5. Open a **draft pull request** with:
   - Title summarizing the change.
   - Description referencing `Closes #<issue_number>`, a summary of files changed, and exact verification commands run + their results.
6. Post a brief comment on the issue linking to the created draft PR (or explaining what blocked completion if verification failed).
