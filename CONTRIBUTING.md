# Contributing to re:form

Start with a working checkout, make a focused change, and verify the contract it affects. The [author guide](docs/development/README.md) explains how to use the library; [architecture](docs/development/architecture.md) explains where its implementation belongs.

## Set up a checkout

Use Git, JDK 25 to launch Gradle, a JDK 21 toolchain for the 1.21.1 targets, and Python 3.13 or newer for shared workflow tooling. `mise.toml` pins formatting, workflow, security, and changelog tools. The checksum-verified Gradle wrapper and [target configuration](docs/development/platform-targets.md) own the remaining build inputs.

Start from `main` and use a focused branch for a pull request. Install the pinned tools, then run the repository checks:

```sh
mise install
mise run check
```

The first build needs the declared dependency repositories and selected toolchains. Use `--offline` only when they are already available. The checks format-check Markdown and Java, validate workflows and changelog generation, run tests, package artifacts, and compile independent examples. They do not launch Minecraft.

## Choose the implementation boundary

Keep neutral definitions, codecs, editing, and storage in `core/`. Shared Minecraft APIs belong in `minecraft-common/`, game-specific seams in `minecraft-1_21_1/` and `minecraft-26_3/`, and loader entry points in `platform/`. Keep applications and modpacks out of the library's required dependencies.

Build on the original source binding, editor, commands, and lifecycle. Preserve raw invalid input, complete validation, source identity, permissions, history, and saved-versus-effective state. Components must not create another accepted-value store or start effects while measuring or painting. Use [components](docs/development/components.md), [scoped state](docs/development/scoped-state.md), and [owner outcomes](docs/development/owners.md) for those contracts.

Discuss stored-data meaning, public API, target, authority, and licensing changes before depending on them. A public extension needs an independently compiled packaged example and checks for its relevant failures and lifetime. Maintain starters through `examples/starter` and `tools/generate_starters.py`; check documentation excerpts against their actual source. A source-compatible edit is not a stored-schema migration.

For dependency changes, review [runtime admission](docs/development/runtime-admission.md) separately from the exact build pin. Keep packaged loader predicates, early admission, optional fallback, diagnostics, and the real API boundary coherent. A proposed range or successful compilation does not establish native compatibility.

## Verify a change

Format Markdown with `mise run format:markdown` and Java with `./gradlew spotlessApply`. `mise run format` runs both. Review the diff, then choose checks for the changed boundary:

| Change                                       | Checks                                                                                                        |
| -------------------------------------------- | ------------------------------------------------------------------------------------------------------------- |
| Documentation                                | `mise run check:docs`; assess examples, claims, and navigation against source                                 |
| Java, build logic, metadata, or dependencies | `mise run check`; include relevant negative cases and packaged linkage                                        |
| Workflow configuration                       | `mise run check:ci`, `python3 tools/workflows.py validate`, and `python3 tools/workflows.py wrappers --check` |
| Release notes or commit parsing              | `mise run check:changelog`                                                                                    |
| Dependencies or a release candidate          | `mise run check:security` and the [publishing gates](docs/publishing.md)                                      |
| Native input, layout, or lifecycle           | The affected isolated native journey, as well as compilation and model checks                                 |

Record the command, tested revision or artifact, result, and material omissions. For a fix, reproduce the failure when practical, then check the corrected behavior and relevant refusals. Preserve useful failed controls and uncertain or partial outcomes; do not weaken an assertion to obtain a pass.

### Native checks

Use an exact packaged artifact and a disposable, task-owned fixture. Preserve personal worlds and installed instances. Coordinate automated desktop access and stop on human pause. Run compilation and a source-container client sequentially when they share outputs.

The [native](examples/native/README.md) and [platform](examples/platform/README.md) examples explain their prerequisites, commands, and effects. [Verification](docs/development/verification.md) distinguishes compiled examples, callbacks, actual native processes, physical input, and rendered observations. Report only what the selected check exercised.

## Review a library change

Start with the smallest caller that depends on the changed contract. For a setting, follow the [draft](docs/development/editing.md) through [storage](docs/development/storage.md) to the [effective revision](docs/development/publication.md). Check which result the caller receives, what the player sees, and what an operator can safely do if the outcome is uncertain.

Give each reader the part they can act on. A library author needs the result contract and a usable example. A player needs to know whether the change took effect. An operator investigating a failed write needs a way to check the saved state before retrying.

For a release, compare the public example against the candidate API. Follow compatibility changes through the migration advice and generated notes. Keep distinct migration steps while removing repeated summaries of the same breaking change.

## Submit a change

Explain the concrete problem, resulting behavior, checks, and remaining limits. Update the guide that describes the affected contract. For a visual change, include useful screenshots with the target, GUI scale, and layout context. Keep generated runs, reports, dependency binaries, copied sources, credentials, and private data out of Git; the verified wrapper JAR is intentionally tracked.

Write documentation around the reader's task and current behavior. Finish one file's rewrite, source assessment, and revision before extending the same decision elsewhere. Keep API contracts, rationale, migration instructions, and verification attributable; related subject matter alone does not make their evidence redundant. [Interface writing](docs/development/interface-writing.md) covers copy and feedback.

Use relative repository links and image paths. A separately hosted project description uses full public URLs without changing the repository original. Check local links and source-backed examples, and preserve meaningful compatibility and migration boundaries. Formatting and link checks do not establish that an example compiles or an interaction works.

Use Conventional Commits, for example `fix(editor): retain the draft after navigation`. Accepted types are `feat`, `fix`, `perf`, `refactor`, `docs`, `build`, `ci`, `test`, `style`, `chore`, and `revert`. Mark incompatible contracts with `!` or a `BREAKING CHANGE:` footer. The pinned git-cliff configuration validates new commits and generates release notes.

## Prepare a release

Follow [publishing](docs/publishing.md) for release preparation, checked artifact promotion, and recovery. Select an unused version before changing product bytes: coordinates are immutable from their first local Maven emission, including failed checks. Preserve published changelog sections and generate the new entry with git-cliff.

Provider changes also need the [promotion checks](docs/development/provider-promotion.md) for identity conflicts, lost acknowledgements, incomplete visibility, and partial successes. Simulated checks do not establish live permissions or public availability. Ordinary contribution checks create no release, upload, or personal-instance change.

Contributions use Apache-2.0. Preserve copyright and third-party notices; immutable 0.1.0 artifacts retain their original MIT terms. Report vulnerabilities through [private security reporting](SECURITY.md).
