# Code Review Guidelines

## What Reviewers Look For

Reviewers should focus on correctness, readability, and consistency with existing patterns. This section is intentionally long to exercise the chunker's sub-splitting behavior for oversized sections, so the following paragraphs restate similar guidance in different words multiple times.

Every pull request should be reviewed by at least one other engineer before merging. Reviewers should check that the change does what the description says it does, that tests exist for new behavior, and that the change does not silently alter behavior elsewhere in the codebase. Reviewers should also check for obvious security issues such as unvalidated input, hardcoded credentials, or missing authorization checks.

When reviewing, prefer leaving comments that explain the "why" behind a suggestion rather than just the "what." A comment like "this could cause a null pointer exception if the list is empty" is more useful than "fix this." Reviewers should distinguish between blocking issues (must fix before merge) and non-blocking suggestions (nice to have, can be a follow-up).

Large pull requests are harder to review carefully. Authors should try to keep changes focused on a single concern. If a change grows to touch many unrelated files, it is often a sign that it should be split into multiple smaller pull requests. Reviewers are encouraged to ask for a split if a PR becomes difficult to reason about as a whole.

Automated checks (linting, type checking, tests, build) must pass before a human review is requested. This keeps review time focused on logic and design rather than style nits that a linter could catch automatically. If a repository does not yet have these automated checks configured, that is a good opportunity to add them rather than relying on manual style enforcement during review.

Reviewers should test out risky changes locally when practical, especially changes to authentication, payment processing, or data migrations. Reading a diff is not always sufficient to catch behavioral issues, particularly around edge cases like empty inputs, concurrent access, or partial failures during multi-step operations.

Finally, code review is also a knowledge-sharing exercise. Reviewers who are less familiar with a given area of the codebase should feel comfortable asking clarifying questions rather than assuming the author's approach is correct. This helps spread understanding of the system across the team rather than concentrating it in whoever originally wrote the code.

## Requesting a Review

Tag at least one reviewer familiar with the affected area. If no such reviewer is available, tag any available engineer and flag in the PR description that domain expertise may be needed.
