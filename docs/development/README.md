# Author guide and API reference

Use these references when extending an integration or checking an API contract. For a first project, start with [settings](getting-started.md) or a [standalone screen](first-screen.md), then follow the [walkthroughs](walkthroughs.md). The [API catalog](api-catalog.md) connects construction, lifetime, effects, and verification for the public surface.

## Define and edit values

- [Core API](api.md): types, codecs, domains, defaults, schemas, and decoding.
- [Editing](editing.md): raw input, complete validation, stable rows, history, and submission.
- [Storage](storage.md) and [client files](client-files.md): file bindings, JSON formats, concurrent changes, and client registration.
- [Versioned configuration](versioned-configuration.md): explicit schema evolution and file recovery.
- [Owners](owners.md) and [publication](publication.md): permissions, contexts, saved and effective revisions, and partial or unknown outcomes.

Use [native settings](native-settings.md), [native keys](native-keys.md), and [server settings](server-settings.md) when the game or loader already owns the source. [Native client bindings](native-bindings.md) covers registration and source access. [World recipes](world-recipes.md) describes explicit creation-context work. [Runtime admission](runtime-admission.md) concerns installed dependencies; [local dependent settings](dependencies.md) concerns control availability within one document.

## Compose a screen

Choose controls in the [component catalog](component-catalog.md) and [subject controls](subject-controls.md). A settings workspace retains its editors and native shell; a [caller-owned mount](components.md#caller-owned-native-screen) borrows an existing screen and its lifetime. Both reuse the original state and commands.

- [Components](components.md): declarations, hosts, feedback, and retirement.
- [Composition](composition.md) and [component layout](component-layout.md): related field parts, measured geometry, responsive groups, themes, and actions.
- [Field components](field-components.md) and [form fields](form-fields.md): generated controls and custom field adapters.
- [Scoped state](scoped-state.md): local state, cached reads, disclosure, commands, gestures, and controlled input.
- [Pages, dialogs, and popovers](popup-hosts.md): compact hosts, anchors, focus, dismissal, and parent lifecycle.

[Presentation](presentation.md) explains generated form behavior. Use [form inspection](form-inspection.md) and [presentation inspection](presentation-inspection.md) for their distinct guarded observations. [Setting facts](setting-facts.md) covers applicability, application requirements, status, and display preferences; [icons](icons.md), [interface writing](interface-writing.md), and [numeric presentation](numbers.md) cover readable presentation.

## Add navigation and tasks

[Client workflows](client-workflows.md) keeps multiple documents and task views in one window. [Workspace navigation](workspace-navigation.md), [task views](workspace-tasks.md), and [custom views](custom-views.md) explain destinations, auxiliary bodies, and retained editors.

[Operations](operations.md), [batches](batches.md), [imports](imports.md), and [conflicts](conflicts.md) describe explicit work and recovery through the same source owners. Additional views and commands do not create another save scope.

## Select resources and show previews

[References](references.md) describes source-backed selection. [Component pickers](component-pickers.md), [recipe links](recipe-links.md), and [search reporting](search-reporting.md) cover its interface and lookup paths.

Start with [preview preparation](previews.md), then use [rendering adapters](preview-rendering.md) and [mounted preview controls](component-previews.md) for graphics integration. [Changing previews](changing-previews.md) adds independent branches, optional sections, grouped frames, and focused descriptions without replacing the original subject or camera.

[Time and curves](time-and-curves.md) and [time lanes](time-lanes.md) cover typed parameters, explicit coordinates, selection, point editing, and transport observations.

## Build and verify

[Contributor setup](../../CONTRIBUTING.md#set-up-a-checkout) owns repository prerequisites and commands. [Native targets](platform-targets.md) owns target selection and pins; [architecture](architecture.md) explains module boundaries. [Publishing](../publishing.md) covers staged artifacts, GitHub releases, and provider delivery.

[Coverage](coverage.md) describes implemented capabilities. [Verification](verification.md) records model tests, packaged-consumer compilation, native execution, reproduction, and public-download evidence separately. A passing build does not establish native input, rendering, or gameplay behavior.

## Native runs

Use the [native](../../examples/native/README.md) and [platform](../../examples/platform/README.md) example procedures for the selected artifact and target. Fixtures belong in disposable, task-owned environments. Run compilation and a source-container launch sequentially when they share outputs, and preserve useful failure and runtime-identity evidence before retiring a fixture.

## Design references

The [design index](../design/semantic-ui/README.md) explains the declaration, state, layout, and interaction model. [Interaction services](../design/interaction-services.md), [presentation](../design/presentation.md), [construction](../design/presentation-api.md), and [integration](../design/integration.md) retain their architectural rationale and invariants. [Migration](../migration.md) keeps version-transition instructions separate from current authoring guidance.
