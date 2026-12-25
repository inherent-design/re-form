![re:form header](assets/header-default.png)

# re:form

Build settings menus and other Minecraft screens with reusable controls, validation, history, and explicit saving.

re:form is a library for mod developers. Use a schema and settings owner for a configuration menu, or compose a standalone screen with local state. Both paths use the same controls and layout services. Editable, saved, and running values remain distinct, so saving does not imply that a runtime change was applied.

## Build your first menu

For an existing mod, [add the matching artifact](docs/publishing.md#consumer-resolution), then follow the [settings-menu tutorial](docs/development/getting-started.md). For a new project, the [author starters](examples/starter/README.md) generate a complete mod for your Minecraft and loader target.

The tutorial declares preferences and registers one source owner and form. Open the menu, enter an invalid value, repair it, and Save. Undo/Redo and review share that menu's editor; close and reopen it to check the saved values.

You can also [build a standalone screen](docs/development/first-screen.md) without a settings document or [mount components in an existing screen](docs/development/components.md#caller-owned-native-screen). The [documentation guide](docs/README.md) connects these starting points to custom controls and advanced integrations.

## Install a required library

Check the dependency declared by your mod before choosing a [release](https://github.com/inherent-design/re-form/releases). Match the Minecraft version, loader, and required sides. Install one combined JAR. It includes the core.

- For `reform` through 0.9.1, use the original `reform-<version>-mc<game>-<loader>.jar` and [0.9.1 integration guide](https://github.com/inherent-design/re-form/blob/v0.9.1/docs/publishing.md#consumer-resolution).
- For `re_form` starting with the 0.10 development line, use `re-form-<version>-mc<game>-<loader>.jar`. Mods must migrate together. Renaming a downloaded file cannot change its mod ID.

| Minecraft | Loaders          | Runtime Java |
| --------- | ---------------- | ------------ |
| 1.21.1    | NeoForge, Fabric | 21           |
| 26.3      | NeoForge, Fabric | 25           |

Fabric installations also need matching Fabric API.

The development branch uses mod ID `re_form` and Maven modules `design.inherent:re-form-<loader>-<game>`; the [artifact recipe](docs/publishing.md#consumer-resolution) gives their repository and dependency configuration. Minecraft supplies DFU and Gson.

Pin the artifact used to build and test your integration. Its installed compatibility window is a separate contract: [runtime admission](docs/development/runtime-admission.md) covers supported update attempts, mandatory dependencies, optional adapters, and recovery. An admitted version is not automatically a tested version.

## Extend an integration

Add related settings, shortcuts, and review views through the original editor and commands. [Select fields or complete sections for task pages](docs/development/client-workflows.md#select-content-from-one-document) while keeping one complete draft and save path. Declare layout relationships and let measured space determine wrapping, stacking, and scrolling. Use [interface writing](docs/development/interface-writing.md) for labels, help, and feedback.

- Choose controls, selectors, dialogs, popovers, and previews in the [component catalog](docs/development/component-catalog.md).
- Use [versioned configuration](docs/development/versioned-configuration.md) for explicit schema migration and file recovery.
- Use the [core API](docs/development/api.md) and [headless example](examples/headless/README.md) for definitions, codecs, editing, or storage without a game UI.
- Read [API coverage](docs/development/coverage.md) for parameter/time controls and the limits of each supported host.

General HUD and world-space hosts, visual UI designers, and scene compilers are outside the implemented screen APIs.

## Work on re:form

Follow [contributor setup and checks](CONTRIBUTING.md) to build this repository. [Verification](docs/development/verification.md) records executed checks and their limits; [publishing](docs/publishing.md) covers delivery, and [security](SECURITY.md) explains reporting and dependency policy.

Current source is [Apache-2.0](LICENSE). Immutable 0.1.0 artifacts retain their original MIT license. [NOTICE](NOTICE) preserves copyright and tooling attribution.
