# Security reporting

Report vulnerabilities through [GitHub private vulnerability reporting](https://github.com/inherent-design/re-form/security/advisories/new). Include the artifact checksum, source revision, Minecraft/loader target, reproduction, affected data or authority boundary, and expected behavior. Keep credentials, player data, and exploit details out of public issues.

Use the [target configuration](docs/development/platform-targets.md) and [verification record](docs/development/verification.md) to identify supported inputs and actual checked scope. A fix needs qualification at the affected library and native boundaries.

## Release checks

`mise run check:security` resolves separate dependency inventories for the core and native targets, scans dependencies and source secrets, and reviews dependency ownership. `trivy.yaml` selects the HIGH/CRITICAL threshold; lower-severity findings filtered by that configuration are not claimed reviewed. Build, release, weekly inventory-only, and manual security workflows use the caller's scanner configuration.

The policy blocks unclassified or re:form-owned HIGH/CRITICAL findings, source secrets, scanner and policy errors, and incomplete inventories. The raw dependency scan uses `--exit-code 0` to collect findings before the ownership gate decides the result; this does not waive scanner failures. Local commands stop at a failed step, so later checks are not implied to have run.

The GitHub job retains the raw dependency report and ownership summary, including on failure. Raw secret matches are not uploaded as artifacts. [Publishing](docs/publishing.md) owns release preparation and the affected dependency checks.

## Game and loader dependencies

`security-policy.json` classifies exact provided-runtime package/version pairs. Their findings remain visible as advisories in the scanner JSON and review summary. This is an ownership policy, not a finding that every advisory is unreachable or fixed. re:form does not replace Minecraft's dependencies.

A new package or version cannot inherit a classification through a group prefix or wildcard. Review ownership when changing dependencies, supported targets, or uses of an affected library. Preserve the original finding, package/version, advisory identity, tested runtime, and remaining uncertainty. A source assessment for re:form does not certify other mods in the same JVM.

Follow [runtime admission](docs/development/runtime-admission.md) separately when changing installed compatibility. A successful boot or permitted update attempt does not establish vulnerability remediation. Keep mandatory requirements and failures distinct from safe optional fallback.

### Guava

The Guava advisory concerns allocation while deserializing Java objects. re:form uses explicit text formats and native codecs; its local diagnostic exceptions reject Java deserialization by throwing `NotSerializableException` from `readObject`. Source inspection found no Java object-deserialization entry point. This assessment covers the inspected library paths, not the rest of the host process. See the [Guava advisory](https://github.com/google/guava/security/advisories/GHSA-xxph-c9ww-hj94).

Both reviewed Guava versions remain visible under the provided-runtime policy. `.trivyignore.yaml` contains no suppressed vulnerabilities. The earlier exact Guava exception and published 0.1.0 policy remain historical; they do not describe the current scanner configuration.

### Networking, compression, and archive extraction

Netty compression, TLS, and IP-filter findings have different prerequisites. The [fragmented TLS ClientHello advisory](https://github.com/netty/netty/security/advisories/GHSA-c4c3-7fpv-j4q5) concerns SNI-based TLS routing, while the [LZ4 frame advisory](https://github.com/netty/netty/security/advisories/GHSA-mj4r-2hfc-f8p6) concerns a particular decoder. re:form does not install either handler; that observation does not exclude host or third-party use.

Minecraft's packet compression uses zlib, but region files also support LZ4 block streams. A lack of direct decoder imports in re:form is insufficient to dismiss LZ4 findings. Review imported or saved-world input and the host's implementation separately. [Buffer clearing](https://github.com/yawkat/lz4-java/security/advisories/GHSA-cmp6-m4wj-q63q) and [native-library extraction](https://github.com/yawkat/lz4-java/security/advisories/GHSA-mcr4-qmvw-px4g) concern separate boundaries.

The policy also retains findings for NeoForge's Plexus Utils dependency. Archive-extraction reachability remains unqualified, as recorded in its policy reason. Do not treat a provided-runtime classification as a completed reachability assessment.

Host remediation remains separately selected work. Do not bundle another Netty, Guava, LZ4, or Plexus copy or force a game-wide override. Any host update or mitigation needs compatible inputs and checks at the actual use site; keep its advisory and uncertainties visible until then.

## Automated maintenance

Renovate uses the released shared preset: Monday before 9 a.m. in Los Angeles, at most three open PRs, and no automerge. Local rules retain game-owned pins and formatting groups. Repository configuration does not establish GitHub App access or execution.

Upgrade shared-tooling pins and generated workflows together. Changes to game-owned libraries and toolchains need the checks in [publishing](docs/publishing.md); an exact build pin and an installed compatibility window remain separate decisions.
