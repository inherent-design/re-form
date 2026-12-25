# Promote a release to mod providers

Provider promotion copies inspected GitHub release files to the configured services. It reuses those bytes without building the project or editing project pages. [Publishing](../publishing.md) covers the checked artifacts and GitHub draft that precede this operation.

The `re-form-v2` profile checks the repository, mod ID, and asset prefix together. Use it for renamed builds. The explicit pre-manifest exception retains the original filenames for v0.6.2. Earlier common manifests through 0.9.1 describe a different project identity. Preserve those release receipts and reconcile them separately before considering any retry. Never rename a published asset or widen the legacy exception to force a match.

## Inspect a published release

From the repository root, set `TAG` to the existing published tag you intend to inspect. Replace `<version>` before running these commands:

```sh
TAG='v<version>'
python3 tools/workflows.py providers "$TAG" --mode plan
```

Planning checks the release identity, tagged version, complete target-derived assets, and both checksum manifests. It downloads and verifies binaries, sources, POMs, and the source archive, then writes `build/provider-promotion/<tag>/<attempt>/plan.json` and prints JSON. It creates no provider entry or publication-state record. Conflicting retained files refuse rather than being overwritten.

Choose the provider and targets explicitly when the whole configured set is not intended. `--provider modrinth`, `--provider curseforge`, and `--provider all` select services independently. `--target` takes an exact key from the [target matrix](../../gradle/minecraft-targets.json), such as `neoforge-1_21_1`; omission selects all applicable targets. Repeat selection flags on each CLI invocation; a prior plan does not save a narrower selection for the next command.

## Check destinations and access

[release-providers.json](../../release-providers.json) owns project IDs, environment policy, and dependency identities. The tagged matrix and version catalog select games, loaders, Java, and filenames. Current tooling reads this metadata from the release's source revision without executing historical release code.

Fabric API is required on Fabric. Mod Menu, JEI, and selected EMI integrations are optional relationships. Provider metadata cannot express every loader predicate, so packaged declarations remain authoritative. Missing or rejected relationships stop publication; the uploader does not discard them or widen target tags.

The configured environment permits either side and prefers installation on both. Modrinth records that distinction directly; CurseForge's Client and Server tags express sides without optionality or a networking guarantee.

### Credentials

Planning uses GitHub access but needs no provider credentials. Authenticated preflight, upload, reconciliation, and verification need the relevant service roles:

| Local environment role | Actions credential source                | Purpose                                                                 |
| ---------------------- | ---------------------------------------- | ----------------------------------------------------------------------- |
| `GH_TOKEN`             | Workflow GitHub token                    | Read release/source data and maintain publication receipts              |
| `MODRINTH_TOKEN`       | `MODRINTH_TOKEN`                         | Read and create Modrinth project versions                               |
| `CURSEFORGE_TOKEN`     | `CURSEFORGE_TOKEN`                       | Author uploads and game-version tag discovery                           |
| `CURSEFORGE_API_TOKEN` | Organization secret `CURSEFORGE_API_KEY` | Catalog reads for project, file, dependency, and changelog verification |

`providers.secretNames` in [mod-workflows.json](../../mod-workflows.json) maps the CurseForge catalog role to its Actions secret. The generated wrapper supplies it under `CURSEFORGE_API_TOKEN`; a local CLI invocation also uses that environment role. An author upload token is not a catalog key.

Inject credentials through local secret tooling or scoped Actions secrets. Project IDs are public configuration. Catalog listings may omit private or processing files, so an empty listing cannot settle an earlier uncertain upload.

Use authenticated preflight to check access and resolve declared target/dependency metadata without creating uploads or state records:

```sh
python3 tools/workflows.py providers "$TAG" --mode preflight
```

## Publish the inspected selection

Review the plan's notes, channel, relationships, environment, and selected targets. Under the applicable publication authorization, use the same selection for delivery:

```sh
python3 tools/workflows.py providers "$TAG" --mode publish
```

The **Deliver providers** workflow exposes the same modes. Its manual dispatch defaults to planning; publishing a GitHub release normally selects delivery. A release published with `GITHUB_TOKEN` may not trigger another workflow, so use the authorized user/app-token route or explicit dispatch and check the actual run.

The reusable workflow checks out caller configuration and the pinned shared tooling separately. Its read-only plan job has no provider tokens. Delivery recomputes and checks the complete plan's digest before effects, then applies the selected provider and target filters. The plan job deliberately covers the whole release; filtering delivery does not change its digest. Inputs and release notes enter commands as data, not shell code.

## Reconcile a partial or uncertain result

`provider-publications` stores durable intent and receipts under `publications/<identity>.json`. Updates use the existing content SHA and confirm readback; the branch is not force-updated. Its history survives runner loss and artifact expiry. Keep it when retiring development branches.

Each identity names repository, provider, destination project, release tag, and target. The intent binds the release/source, content hashes, notes, and meaningful metadata. A changed intent under an existing identity refuses.

Before an upload, the publisher records `submitting`. A timeout, malformed acknowledgement, server error, or interrupted runner leaves that attempt uncertain. An accepted response records the provider ID before verification. Matching entries are compared and reused; conflicting entries stop that target.

Reconcile the existing attempt before another upload:

```sh
python3 tools/workflows.py providers "$TAG" --mode reconcile --provider modrinth
python3 tools/workflows.py providers "$TAG" --mode verify --provider curseforge
```

A later `publish` can resume missing targets and reuse confirmed matches while retaining other successes. Uncertain, accepted-but-invisible, rejected, or withdrawn submissions retain their original identity; a missing listing does not authorize a replacement. There is no cross-service rollback or automatic deletion.

Actions serializes this repository's promotion runs without cancelling active uploads. Receipt updates also reject conflicting cooperating terminal operations. These guards do not coordinate unrelated manual publishers or create provider-side idempotency. Retain the original receipt when visibility or credentials prevent reconciliation.

## Read the outcome

Each invocation retains a plan and versioned `provider-result.json`; delivery also retains per-target `details.json`. Stdout is JSON, progress stays on stderr, and diagnostics omit credentials and raw provider error bodies. Actions retains results after failure.

Upload acceptance, moderation, file verification, anonymous visibility, and search discoverability are separate observations. CurseForge can expose incomplete processing tags or hashes; retain the file/project identity and wait for final metadata before comparison. Provisional fields do not establish a final conflict.

Verification compares metadata and downloads the file for SHA-256/SHA-512 checks. Modrinth can report `verified` with `anonymousVisible=false` when authenticated metadata/files pass but anonymous access is unavailable. Anonymous verification reports `public`; neither state certifies search listing. CurseForge verification uses its separate catalog key and a checked download.

A held target returns nonzero. Upload completion may return success with explicit pending states, meaning submissions are accounted for but public availability is unconfirmed. `verify` succeeds only when all selected targets are `verified` or `public`. Pending, rejected, withdrawn, conflicting, and uncertain states retain their distinct results; inspect the original receipt and result files before recovery.

CurseForge accepts Java tags but omits them from file readback. Submit the declared Java IDs and retain them in the request receipt; exclude them only from CurseForge readback comparison and routine mismatch output. Game, loader, environment, dependencies, channel, notes, and bytes remain checked. This exception does not apply to Modrinth or permit changing rejected upload metadata.

## Historical profiles and qualification

The admitted legacy profile preserves the original planner and eight identities for its historical tag. New-format releases require their common manifest; missing metadata cannot silently select the legacy route. [Verification](verification.md#provider-promotion-and-menu-logo-candidate) retains the original pre-entry recovery, source identities, Java-tag observation, and limits. There is no generic unknown-upload reset.

Run `python3 -m unittest tools.tests.test_release -v` for the pinned shared contract/recovery suite and local target/wrapper bindings. Required repository checks include these tests. They simulate faults; live credentials, moderation, and public availability need their own observations. Record workflow runs, provider IDs, metadata/download checks, and remaining limits with the release evidence.
