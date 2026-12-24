# Native Codex Only

- Use only models, threads, agents, tools, skills, plugins, MCP servers, apps, and connectors exposed directly by the active native Codex runtime.
- Never invoke, route work through, or send data to an external AI model provider, model router, coding-agent runtime, or third-party agent CLI. This includes OpenRouter, OpenCode, Claude/Anthropic CLIs, Gemini CLIs, Aider, Cursor agents, and similar services.
- Never use shell commands, scripts, HTTP requests, plugins, or indirect tooling to call an external AI service.
- Never upload or transmit source code, attachments, prompts, conversation content, credentials, or project data to an external AI/model service.
- If a requested native Codex model, thread type, or capability is unavailable, stop and state that it is unavailable. Do not silently substitute an external provider or runtime.
- Ordinary local development tools and project commands such as Git, package managers, compilers, tests, simulators, and emulators remain allowed when used directly by native Codex.

# TV Interaction

- Do not use Mobile MCP to inspect, control, or otherwise work with the TV. Use the codebase and screenshots supplied by the user instead.
- When capturing TV screenshots via `adb`, never use `adb exec-out screencap -p > file.png` or read an image while a background capture task is still running. Capture on device (`adb shell screencap -p /data/local/tmp/_s.png`), `adb pull` to a `.tmp` file, wait for the command to finish, validate that the file is non-empty with a valid PNG header and `IEND` trailer (e.g., via Python/PIL or `ffmpeg`), and atomically rename to `.png` before calling `read_file`.

# Changelog

- Every change must be written in `CHANGELOG.md` under `## Unreleased` in the same commit as the change. Follow the ASD-STE100 rules defined at the top of `CHANGELOG.md` (`### New`, `### Easier to use`, or `### Fixes`).

# Alder Workflow

Android TV client for Stremio. `SPEC.md` holds the decisions, the build order and the known issues.

- Before starting any build step, read `SPEC.md` "Build order" and "Known issues". Fix the issues due in that step,
  and tell the user about any issue that a change of plan has made urgent before going on.
- When a step finishes, tick it in "Build order", remove fixed issues, and add new ones with where they live,
  which step fixes them, and what they block.
- Before building a feature, look at how others already solved it, then write a lean version of our own:
  stremio-core for Stremio data and rules (formats, sync, Continue Watching), NuvioTV for TV player behaviour
  (error recovery, audio, track choice), Just Player for ExoPlayer on TV (frame rate, passthrough). Licenses are in
  `SPEC.md`; stremio-web is reference only.
- Test on the TV over adb. The TV address is `tv.adb` in `local.properties` (not committed). Playback tests write watch progress to the user's real Stremio
  account: use a title already in Continue Watching, and say what changed.
- Keep it Plume-sized: framework Views, no libraries beyond Media3 without asking (the Inter and Instrument Serif
  font files are approved).
- UI work follows the House Lights design (SPEC.md step 8). For "build the X screen": read `design/DESIGN_SYSTEM.md`
  ("Foundations", "Tokens", "Focus", "Motion", "Performance rules" and X's section) and X's mock in
  `design/house-lights/` (PNG for the look, HTML for values; the doc wins when they differ). If `Screen.kt` does not
  have the tokens yet, build the foundation first: tokens, fonts, and the shared components, by restyling the
  existing `Screen.kt` helpers in place (the table under "Tokens" says which helper becomes what). Screens use only
  these components and tokens: no second set of helpers, no colours or sizes inside a screen. Do the step 8 items for X, then install on the TV, screenshot X, list how it differs
  from the mock, and note in step 8 what is done and what is left.
- Changelog: every change a viewer can notice gets an entry under `## Unreleased` in `CHANGELOG.md`, in its
  advertising style (rules at the top of that file), in the same commit as the change.
- Releases: on a branch `release/<version>` from `main`, rename `## Unreleased` in `CHANGELOG.md` to the version and
  bump `versionName` and `versionCode` in `app/build.gradle.kts`; push it. Then run Actions > Release
  (`.github/workflows/release.yml`) on that branch: it builds with the release key from repo secrets and makes a draft
  release `v<versionName>` with the changelog section as notes and `Alder.apk` and `Alder-v<versionName>.apk` attached
  (a rerun replaces the draft). Test that APK on the TV, then publish the draft (immutable releases: assets can only be
  added while it is a draft), merge the branch into `main`, and add a new empty `## Unreleased`. The in-app updater compares the tag with `versionName`, and the Downloader code
  points at `releases/latest/download/Alder.apk`. Tag names of deleted immutable releases (`v1.0`, `v1.1`) can't be
  reused: add `.0`. Test the release APK on the TV before publishing.

# Session Start

- At session start, confirm the repository root and branch, then read `docs/status/CURRENT.md`. Continue from its "Next task".
- Check `git status --porcelain` and the open pull request for the branch before you edit code.
- Load older plans, audits or session history only when CURRENT.md lacks the fact you need.
- After a milestone, update `docs/status/CURRENT.md`. Replace stale lines. Keep it under 60 lines.
- This file holds permanent rules only. Put progress in `docs/status/CURRENT.md`, decisions in `SPEC.md` and `design/`, history in `CHANGELOG.md`.

# Agent workflow

- Use a maximum of two implementation subagents concurrently.
- Use one issue, one worktree, one branch and one PR.
- Process independent issues in parallel and dependent issues in sequence.
- Verify that an issue still exists before changing code.
- Implement the smallest correct solution.
- Do not refactor unrelated code or overengineer solutions.

# Testing and CI

- Run targeted tests for the affected functionality.
- Run independent CI jobs in parallel.
- Reuse a dedicated emulator where possible.
- Do not repeat tests without relevant code changes.
- Synchronize branches when necessary, not after every merge without reason.
- Never bypass required CI checks.

# Merge and cleanup

- Review all agent changes independently.
- Update CHANGELOG.md in one follow-up PR after the batch to prevent merge conflicts.
- Merge verified PRs without requesting repeated approval.
- Close resolved issues automatically through PR references.
- Keep partially resolved or unconfirmed issues open.
- Remove completed worktrees and branches.

# Communication

- Use short ASD-STE100 updates.
- Report results, failures, blockers and remaining work.
- Do not provide unnecessary progress messages.
