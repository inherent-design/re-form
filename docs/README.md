# Documentation

Build a settings menu or another screen using the parts your mod needs. These guides describe the implemented APIs; use the source tag matching your artifact and consult [migration](migration.md) when crossing an API or stored-data boundary.

## Start an integration

[Add re:form to an existing mod](publishing.md#consumer-resolution), or generate a complete project from the [author starters](../examples/starter/README.md). Then follow one complete tutorial:

- [Build a settings menu](development/getting-started.md): define preferences, edit and validate a draft, save, and reopen it.
- [Build a standalone screen](development/first-screen.md): compose controls and local state without a settings document or file.

The [walkthroughs](development/walkthroughs.md) extend those examples through layout, state, and recovery. Use the [glossary](development/glossary.md) when a term such as subject, proposal, saved value, or effect needs clarification.

## Extend the first result

Choose ordinary controls in the [component catalog](development/component-catalog.md), then use [subject controls](development/subject-controls.md) or [form composition](development/composition.md) to arrange them. Local subjects and document fields share controls; adding a view does not require another settings owner.

For multiple documents or task pages selecting content from one document, use [client workflows](development/client-workflows.md). For settings formats that change, use [versioned configuration](development/versioned-configuration.md); a library update alone does not migrate stored data. [Pages, dialogs, and popovers](development/popup-hosts.md) covers compact interfaces over the same bindings.

Selectors, resource preparation, and comparisons have their own references: [references](development/references.md), [previews](development/previews.md), and [changing previews](development/changing-previews.md). The [author guide and API index](development/README.md) connects the remaining contracts, including files, native settings, commands, numeric presentation, and time controls.

## Check support and compatibility

[API coverage](development/coverage.md) describes supported capabilities and limits. [Verification](development/verification.md) records actual tested artifacts and combinations; [runtime admission](development/runtime-admission.md) explains which installed updates an integration permits attempting. These are separate from its exact build pin.

The packaged [headless](../examples/headless/README.md), [native](../examples/native/README.md), and [platform](../examples/platform/README.md) examples support deeper integration checks. Their READMEs distinguish compilation from native execution.

## Work on the library

Use [contributor setup and checks](../CONTRIBUTING.md) for a checkout, [architecture](development/architecture.md) for module boundaries, and [publishing](publishing.md) for delivery. [Interface writing](development/interface-writing.md) covers user-facing labels and feedback.

The [design index](design/semantic-ui/README.md) explains architectural choices and invariants. Design rationale, implemented API contracts, migration instructions, and verification results retain their own purposes; the index connects them without replacing their detail.
