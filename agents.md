# Agent Rules

## Commit Message Format

Every commit message must contain:

- Task number (e.g. `[T01]`)
- Short summary
- Prompt(s) that were involved
- Agent as coauthor
- Model as coauthor

The commit author follows the git default (whatever the configured git user is).
The agent and model are recorded as coauthors only.

### Example

```text
[T01] Add the gallery image build script

prompts:
 - implement T01 is seperate commits according to rules

Co-authored-by: Junie <junie@jetbrains.com>
Co-authored-by: GLM-5.2 <glm-5.2@z.ai>
```

### Prompts

- Put each prompt that led to the commit on its own bullet under `prompts:`.
- Keep the prompt text as written; do not clean it up or summarize it.
- Do not record prompts that had no effect on the commit.

### Coauthors

- The **agent** is the tool or assistant that produced the commit.
- The **model** is the model actually powering that agent for the commit, for
  example `Co-authored-by: GLM-5.2 <glm-5.2@z.ai>`. Do not copy a model name from
  this example or from another commit.
- Coauthors must be **unique**. Never list the same coauthor twice and never add
  the git author as a coauthor.
- Do not pass `--trailer` flags that duplicate coauthors already present in the
  message body.

## Guidelines

- Commits should be small and focused.
- Multiple commits with the same task number are welcome.
- A task can be modified and checked or unchecked again in `README.md`.
- The commit author follows the git default (whatever the configured git user is);
  do not override it.
- Do not commit build output, IDE files, secrets, or generated binaries. The
  `.gitignore` covers the common cases; update it when adding new tooling.
- The commit-msg hook rejects commits with duplicate coauthors or where the
  author appears as a coauthor. The pre-push hook rejects pushed commits with
  the same issues.
- Once T02 adds the Gradle build, install all git hooks with
  `./gradlew installHooks`. This installs `commit-msg`, `pre-push`, and their
  shared library from `scripts/git-hooks/` into `.git/hooks/`.

## Testing

- Use **Kotest** `FreeSpec` style for all tests.
- **You MUST enable and use Kotlin power asserts.** Add the
  `org.jetbrains.kotlin.plugin.power-assert` plugin (same version as Kotlin) to
  the plugins block. Use `assert(condition)` for boolean assertions — the
  compiler renders intermediate expression values on failure, giving far better
  diagnostics than `shouldBe`. This is mandatory, not optional.
- On Kotlin/JS, where `kotlin.assert` is unavailable, use
  `assertTrue(condition)` and configure power-assert for
  `kotlin.test.assertTrue`.
- Use the **Kotlin Datatable Plugin** (`io.github.nielsfalk.datatable`).
- Always run `./gradlew formatDataTables` after touching data tables.
- Use data tables whenever test cases have similarity or similar assertions
  would follow each other. Feel free to add descriptions to the case or
  container name.
- Once T02 is complete, run `./gradlew build` before pushing and keep the suite
  green.

### Test Structure

Tests must contain empty lines to separate **given** (optional), **when**, and
**then** blocks. These blocks must **not** be named or commented.

```kotlin
"paper player always chooses paper" {
    val player = PaperPlayer()

    val choice = player.choose()

    assert(choice == Paper)
}
```
