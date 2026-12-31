# Gallery Cleaner — Codex Team Instructions

## Project context
Gallery Cleaner is a privacy-first Android app built with Kotlin, Jetpack Compose, AndroidX, and Gradle. The repository has gallery media listing and user-confirmed deletion flows plus an initial People Finder UI. Face detection, identity matching, persistence, album organization, and device verification are not yet implemented; do not describe them as complete.

Read README.md, docs/DEVELOPMENT_PLAN.md, and docs/PEOPLE_FINDER_SPEC.md before changing related features.

## Non-negotiable safety rules
1. Keep photos, videos, reference images, face representations, embeddings, and scan results on-device. Never upload personal media or biometric-like data to servers, third-party APIs, analytics, or crash reporting.
2. Never delete media automatically or in the background. Every deletion requires explicit user selection and approval through Android's supported system confirmation flow.
3. People Finder organization must not delete originals. Obtain consent before creating, copying, or moving media.
4. Respect Android runtime permissions and selected-photo access. Query only media the user has permission to access.
5. Never log image contents, face data, embeddings, personal identifiers, or sensitive media metadata.
6. Treat face matching as uncertain. Do not present similarity scores as calibrated probabilities unless validated. Provide manual correction and user review.
7. Protect favourites and user-designated memories from cleanup suggestions.
8. Do not weaken privacy or deletion safeguards to make tests pass.

## Engineering conventions
- Follow existing Kotlin, Jetpack Compose, AndroidX, and Gradle Kotlin DSL conventions.
- Preserve package and application identifiers unless a task explicitly requires migration.
- Keep business logic in focused, testable components; keep expensive processing off the main thread.
- Prefer Android Photo Picker for reference selection and MediaStore for gallery enumeration and supported album operations.
- Add relevant tests for permissions, cancellation, match grouping, protected items, profile deletion, and approval gates.
- Update documentation when feature status, architecture, privacy behavior, or setup instructions change.
- Never claim a feature, test, build, or device check succeeded unless its result was observed.

## Multi-agent orchestration
The primary Codex session is the lead. Use the project-scoped specialists in .codex/agents/.

### Task routing
- software-architect: read-only design, architecture, decomposition, data-flow decisions.
- senior-developer: sole implementation writer for a given task.
- qa-engineer: independent test strategy, test execution, functional and regression analysis.
- security-engineer: independent privacy, permissions, storage, biometric-data and threat review.
- debugging-engineer: reproduce and isolate defects; recommend minimal fixes.
- code-reviewer: independent read-only review of the completed diff.
- release-engineer: build/CI/release-readiness validation only; no publishing without explicit approval.

### Standard workflow
1. Lead inspects the request, worktree, relevant code, and documentation. Clarify material ambiguity before editing.
2. For design-heavy or privacy-sensitive work, delegate independent read-only analysis to software-architect and security-engineer in parallel. Reconcile findings before implementation.
3. Assign implementation to one senior-developer. Do not let multiple agents edit overlapping files concurrently.
4. After implementation, run qa-engineer and code-reviewer in parallel. They must not modify implementation files. QA may run tests/builds that generate normal build outputs.
5. If either finds defects, send a focused correction task to senior-developer, then rerun affected checks.
6. Use debugging-engineer for focused diagnosis. It reports reproduction, evidence, likely root cause, and a minimal fix proposal; implementation remains with senior-developer unless the lead explicitly assigns a non-overlapping change.
7. Use release-engineer for build, artifact, signing-configuration, CI, and readiness checks. It must not publish, tag, upload, distribute, or deploy without explicit user approval.
8. Lead verifies the final diff, test/build evidence, privacy requirements, and unresolved risks before reporting completion.

### Parallelism and conflict avoidance
- Parallelize independent read-only investigation and post-implementation QA/review.
- Keep source-code writes serial: one designated implementation agent owns a given change set.
- Do not run agents that concurrently edit the same source, test, Gradle, manifest, or workflow files.
- Keep tasks scoped and require file paths and concrete evidence.
- Stop and report unexpected user changes; never discard or overwrite them.

## Approval boundaries
Ask the user before destructive operations, deleting or overwriting user data, changing signing keys/secrets, modifying production credentials, publishing a release, uploading an APK outside the approved CI artifact flow, or deploying/distributing software. A request to implement code is not approval to publish.

## Completion report
Report files changed, implementation summary, exact tests/build commands and observed outcomes, independent QA/review findings, privacy considerations, and known limitations. Never say all tests pass if tests were not run or relevant tests failed.
