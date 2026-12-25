# re:form

Build re:form as an independently usable Minecraft configuration and interaction library. The display name is **re:form**, the repository and artifact prefix are `re-form`, the mod ID is `re_form`, and Java packages use `design.inherent.re_form`. Prefer `re:form` for display, `re-form` for slugs and filenames, and `re_form` for shared loader and package identifiers. Use `ReForm` in Java type names. Keep historical identifiers in release evidence and migration instructions. Preserve Apache-2.0 and the attribution in NOTICE; immutable 0.1.0 artifacts retain their original MIT license.

## Boundaries and source ownership

Keep `core/` independent of Minecraft, loaders, clients, and optional mods. Shared game APIs belong in `minecraft-common/`, game-specific seams in `minecraft-1_21_1/` and `minecraft-26_3/`, and loader seams in `platform/`. Compile shared game code in every real target classpath. Applications and modpacks must not become required library dependencies.

Use actual loader containers, registration services, native serializers, and callbacks. Prefer typed public extension points over scanning or foreign-class reflection. Before extracting a binding, inspect its original source, save/application behavior, permissions, and lifetime. Preserve stored IDs, paths, formats, defaults, inactive values, opt-outs, and generation guards.

Both authoring paths are supported: schemas and a source owner for settings, or local subjects and components without a document. Reuse the original editor, commands, and writer across related views. A layout group or auxiliary screen is not another document, accepted-value cell, or save scope.

Choose grouped navigation or a direct task page for the actual task; do not require mod/host wrappers when they add no useful distinction. Content selection keeps whole-document validation, history, saving, and application semantics. See [authoring](docs/development/README.md) and [architecture](docs/development/architecture.md).

Settings resolution has no environment-variable providers or ambient JVM-property/launcher overrides. Build, test, launcher, and CI inputs are separate operational concerns. Runtime consumers use immutable published values; editing models must not enter terrain or gameplay hot paths.

## Interface and behavior

Distinguish editing, validating, saving, applying, reloading, and verifying. Preserve confirmed partial effects and unknown outcomes; inspect a possibly completed write before offering a retry. Application-only recovery must not repeat persistence. Keep result identity tied to the submitted revision and actual runtime generation.

Use structured observations for labels, status, and action eligibility. Missing, invalid, unavailable, stale, empty, and deliberately disabled states retain their actual meanings. Preserve machine IDs, diagnostic codes, translation keys and arguments, schemas, and exit semantics when editing prose.

Match controls and validation to the complete accepted domain, including precision, endpoint inclusivity, units, and sentinels. Preserve raw invalid input, inactive values, requested references, and exact small valid numbers. An unavailable catalogue does not establish an invalid ID. Follow [numeric presentation](docs/development/numbers.md), [references](docs/development/references.md), and [owner outcomes](docs/development/owners.md).

Compose through shared field parts, `ViewSpec`, semantic `FormTokens`, and measured regions. Preserve one authored order through navigation, filtering, and reflow; stack related columns in their reading order. Keep wrapping, measurement, drawing, and disclosure gutters on the same content bounds. Do not shrink fonts, parse field names, or introduce a consumer renderer to conceal a layout gap.

Retain drafts, caret, selection, focus, and viewport through reflow and auxiliary views. Keep labels, controls, help, and errors together. Use text alongside icons or color, and retain actionable failures after notifications disappear. [Interface writing](docs/development/interface-writing.md) owns the detailed copy and accessibility rules.

Managed hosts own their screen lifecycle; `ClientUiMount` borrows an explicit native lifetime. Pages, dialogs, and popovers reuse the original bindings and renderer. Follow [popup hosts](docs/development/popup-hosts.md) for input, anchors, focus, dismissal, and parent visibility, and [preview composition](docs/design/preview-composition.md) for independent branches, shared budgets, grouped frames, subject/camera ownership, and native-use retirement.

Keep expensive preparation, compilation, export, and analysis explicit and cancellable outside rendering and ordinary input callbacks. Preserve resource accounting and truthful budget refusals. Do not silently clamp, truncate, approximate, or substitute defaults while claiming equivalent behavior.

## Work and documentation

At a checkpoint, [trace the library change](CONTRIBUTING.md#review-a-library-change) through an affected caller and its user. Check the author-facing example, the player's experience, and any operator recovery instructions that depend on the same result.

Work in the main agent by default and preserve unrelated changes. New linked worktrees belong beside `main/` under `~/production/mc/re-form/<worktree-name>`. Preserve active and evidence-bearing worktrees when pruning; use `git worktree` to manage them.

Use the host task store for personal intents and one current checkpoint. Keep private store IDs, absolute host paths, transient review narration, and competing task plans out of tracked documentation. Maintained contracts and executable specifications belong in the repository; accepted rationale, research, verification, and checkpoints retain their distinct purposes.

Organize explanations by reader task and context. Stay in the player's task until an explicit creator, developer, or operator transition. Lead UI, command, and report text with useful behavior or outcomes; introduce implementation terms only when needed for the next decision.

Avoid competing maintained manuals for the same contract; this assigns no document to a person and does not prohibit useful cross-references. Keep ordinary setup and one complete task before specialized helpers, recovery, or implementation detail. Record a source-backed no-change disposition when material already works.

For a multi-file rewrite, finish one file's rewrite, source and journey assessment, and revision before advancing. Use connected prose and short paragraphs, usually about two sentences and generally one to four. Keep routine feedback brief when natural without imposing a word quota or losing conditions and recovery.

Use natural parallel lists, meaningful comparison tables, and unwrapped Markdown. Setup entries describe additional actions or conditions, not the feature's purpose. Prefer familiar words, sentence case, Oxford commas, and ordinary punctuation. Preserve exact versions for pins, compatibility, migrations, or historical evidence; avoid release narration in evergreen guides.

README owns discovery and the first useful route. Task/API guides explain construction and contracts; architecture explains module boundaries; design explains rationale; verification records executed evidence and limits; publishing explains delivery. Preserve provenance and unresolved failures when consolidating repeated explanations. Do not describe source inspection, compilation, or a reconstructed journey as native or human acceptance.

Use relative repository links and image paths. A separately hosted project description uses full GitHub/asset URLs; keep that adaptation separate from the repository README. Check examples, symbols, options, defaults, and claims against their source owners. Mark fragments and prerequisites, use returned immutable options, and keep proposed APIs outside implemented reference material.

## Qualification and artifacts

Launch Gradle with JDK 25 and retain JDK 21 for the selected toolchains. `gradle/minecraft-targets.json` owns targets, output identities, installable tasks, and remapping; `gradle/libs.versions.toml` owns pins; `gradle.properties` owns the library version. Follow [target maintenance](docs/development/platform-targets.md); do not infer remapping from Java versions or maintain another asset list.

Run `./gradlew check build` after implementation or build changes. Use `./gradlew spotlessApply` for Java formatting, `mise run format:markdown` after Markdown edits, and `mise run format:markdown:check` to verify. `mise run check` combines repository checks. Run meaningful affected negative cases; do not add tests that mirror prose or weaken assertions to obtain a pass.

Qualify native claims through actual entry points, serializers, callbacks, and packaged consumers. Compilation does not establish input, rendering, narration, lifecycle, or runtime effects. Record exact source/artifact identities, commands, outcomes, and omissions. Run root verification and source-container native launches sequentially when they share compiled outputs.

A coordinate is immutable from its first local Maven emission, including failed checks. Select an unused candidate version before changing product bytes. Preserve original runtime/source/POM identities and the actual consumer-loaded archive and class-resource witnesses; a remapped runtime need not match its Maven input.

Keep exact engineering pins separate from installed compatibility. [Runtime admission](docs/development/runtime-admission.md) owns API floors, stable families, qualifiers, exclusions, and justified exact exceptions. A pin update alone must not raise the runtime floor. Required contracts remain mandatory; optional units need coherent admission before hooks or effects, and entered failures must retain their cause and uncertainty.

Inactive optional adapters must not constrain a provider before their whole unit is selected. A required-Mixin error handler is not rollback or permission to catch and continue after an uncertain effect.

Use ignored, task-owned environments for native runs, downloads, and generated artifacts. Preserve personal worlds, installed instances, Git metadata, unrelated work, useful raw negatives, and selected recovery/acceptance inputs. Consult recorded availability before reusing archived evidence. Completion or an ignored path does not authorize deletion.

Coordinate sustained GUI focus through the available desktop-access service immediately before use. Headless work needs no desktop reservation. Use native agent messaging when available; tmux requires literal text, Enter in a separate call, and verified delivery. Never use Tab to queue or send unrelated status messages.

## Workflows, security, and publication

`mod-workflows.json` and its reviewed public tooling pin own shared automation. Regenerate thin wrappers with `python3 tools/workflows.py wrappers` after a selected upgrade, inspect the diff, and check them with `--check`. Keep target/remapping checks, native qualification, and product dependency policy here; do not copy publisher implementations back into the project.

Keep exact reviewed game/loader dependency findings visible as nonblocking advisories under `security-policy.json`. Unclassified or library-owned HIGH/CRITICAL findings, secrets, scanner errors, and incomplete inventories remain blocking. Preserve host behavior; publishing this library does not authorize replacing Minecraft's dependencies.

Commit, push, publication, operational settings, and personal-instance effects need applicable authorization. Use Conventional Commits. Where useful, add `- [tag]: message` bullets with messages under 40 characters, lowercase except proper names or initialisms, and no final period.

Promote the inspected release bytes without rebuilding. Follow [publishing](docs/publishing.md) and [provider promotion](docs/development/provider-promotion.md), using the tagged matrix and `release-providers.json`. Preserve durable `provider-publications` receipts, partial successes, dependency metadata, and uncertain creation/upload outcomes; reconcile before retrying. CurseForge omits Java tags from file readback, so submit them unchanged but exclude them from that comparison. Authenticated verification, moderation, and public visibility are separate observations.
