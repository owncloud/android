---
name: pr-structure-review
description: Checks a PR's CI status, CLA signature, commit signing/sign-off, and changelog commit, then drafts a plain-language report and prints it to the console for the user to post manually — never posts to GitHub itself.
---

## Context

This skill only looks at how the PR is put together (its commit list, CI status, CLA, signatures, changelog commit) — it never inspects the actual implementation/content (diff) of the commits.

Every step below is also governed by the repository's `AGENTS.md`/`CLAUDE.md` (repo root) — read both before evaluating the PR. Where a step's checks overlap with rules stated there (commit message format, signing/sign-off requirements, changelog structure, etc.), those files are the source of truth: if they've been updated since this skill was written, follow what they say over the literal wording of a step below, and mention in the report any mismatch you find between the PR and those files.

## Steps

1. Review the CI checks on the PR and check whether anything is failing, and why.
2. Check the PR comments for a CLA (Contributor License Agreement) bot comment stating that the author needs to sign the CLA. If the CLA is not signed, the PR cannot proceed until it is signed — note this as a failed point, but keep evaluating the remaining steps.
3. Verify that every commit in the PR is both signed (GPG or SSH — GitHub shows the commit as "Verified" either way) and includes a `Signed-off-by` line (i.e. it was created with `git commit -S -s -m "..."`), per the signing policy in `AGENTS.md`/`CLAUDE.md`. If any commit is missing a valid signature (GPG or SSH) or the `Signed-off-by` line, the PR cannot proceed. Also check the commit messages against the Conventional Commits types listed in `AGENTS.md`/`CLAUDE.md` (`feat:`, `fix:`, `refactor:`, `test:`, `build:`, `chore:`); if a message uses the wrong type for what the commit actually does, mention it.
4. Check that the PR includes a calens changelog entry commit (a file added under `changelog/unreleased/`).
   - If there is no such commit, the PR cannot proceed; in the report, include a link to `changelog/TEMPLATE.md` (https://github.com/owncloud/android/blob/master/changelog/TEMPLATE.md) as a reference for the format the author needs to add.
   - If the commit exists, verify its content follows the instructions and structure in `changelog/TEMPLATE.md`: the type must be one of `Bugfix`/`Change`/`Enhancement`/`Security`, the title must be at most 80 characters and, if it contains a verb, that verb must be in present tense (a verb is not required), the description must be in present perfect passive tense, and the entry must end with the issue/PR URLs (issue link optional, PR link required). If anything deviates from this structure, mention specifically what needs to be modified.
   - There must be exactly **one** calens commit per PR. If the changelog content needs to change later, the author must rebase and amend that same commit to update its content — never by adding a new commit for the changelog, and never by bundling the changelog change into another, unrelated commit.
   - The changelog file's content must only ever be modified within the calens commit itself.
5. Once all the points above have been evaluated:
   - If **nothing** failed (every step passed), do **not** draft a report at all. Just print a short line to the console saying everything is correct, e.g.: `Everything looks good with this PR — no issues found!`
   - If **at least one** point failed, draft a short report with the following structure:
     - First line: `Some comments about your PR @<author_username>! 🙌` (use the author's GitHub username, prefixed with `@`, so it renders as a mention).
     - Then a numbered list (`1)`, `2)`, `3)`, `4)`, ...) including **only** the steps above that failed or found a problem, in the same order they were checked (CI → CLA → signed commits → calens). Do not include a point for anything that passed — this is a code review report, so it should only surface what's wrong. Each point must be written in plain, easy-to-understand language, avoiding unnecessary technical jargon.
     - Closing line inviting the author to reach out if they have any doubts, e.g.: `Let us know if you have any questions/doubts.` This is the very last line of the report — add nothing after it.
     - The report must contain **only** these parts (greeting, list of problems, closing line) — no extra lines, context, summaries, or commentary of any kind. Keep it focused strictly on what needs to change in the PR.

   This report must **never** be posted to GitHub by you, under any circumstance — this is an absolute prohibition. Do not run `gh pr comment`, `gh api`, or any other command (CLI, API call, MCP tool, etc.) that would publish it to the PR or anywhere on GitHub. Always just print the report to the console so the user can review it, copy it, and post it manually whenever they see fit.
