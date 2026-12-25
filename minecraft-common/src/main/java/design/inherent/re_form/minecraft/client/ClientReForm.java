package design.inherent.re_form.minecraft.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.definition.SchemaHistory;
import design.inherent.re_form.edit.Candidate;
import design.inherent.re_form.importing.ImportCatalog;
import design.inherent.re_form.importing.ImportSource;
import design.inherent.re_form.migration.*;
import design.inherent.re_form.minecraft.command.SettingsCommands;
import design.inherent.re_form.owner.*;
import design.inherent.re_form.presentation.FormPresentation;
import design.inherent.re_form.reference.ReferenceActions;
import design.inherent.re_form.reference.ReferenceLimits;
import design.inherent.re_form.storage.TextStore;
import design.inherent.re_form.storage.VersionedSource;
import design.inherent.re_form.value.SnapshotPolicy;
import design.inherent.re_form.value.ValueType;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Ordinary author entry point borrowing one actual registration and its existing owner services.
 */
public final class ClientReForm {
  private final ClientRegistration registration;
  private final ClientSources sources;
  private final ManagedScreens screens;

  private ClientReForm(ClientRegistration registration) {
    this.registration = Objects.requireNonNull(registration);
    sources = new ClientSources(registration);
    screens = new ClientManagedScreens(registration);
  }

  public static ClientReForm using(ClientRegistration registration) {
    return new ClientReForm(registration);
  }

  public ClientSources sources() {
    return sources;
  }

  public ManagedScreens screens() {
    return screens;
  }

  public <T> ClientPreferences<T> preferences(Schema<T> schema) {
    return preferences(sources.newJson(schema));
  }

  public <T> ClientPreferences<T> preferences(TextStore<T> store) {
    return new Preferences<>(ClientFileSettings.clientFile(registration, store));
  }

  public <T> ClientPreferences<T> preferences(TextStore<T> store, ApplicationEffects requirements) {
    return new Preferences<>(ClientFileSettings.clientFile(registration, store, requirements));
  }

  public <T> ClientPreferences<T> preferences(
      TextStore<T> store, ApplicationEffects requirements, LiveApplication<T> application) {
    return new Preferences<>(
        ClientFileSettings.clientFile(registration, store, requirements, application));
  }

  public <T> StartupChoices<T> startupChoices(
      TextStore<T> store, Optional<Candidate<T>> actualSelection) {
    return new Startup<>(ClientFileSettings.startupFile(registration, store, actualSelection));
  }

  public <T> StagedSettings<T> stagedSettings(
      TextStore<T> store,
      FileOwner.Initialization initialization,
      ApplicationEffects requirements) {
    return new Staged<>(
        ClientFileSettings.stagedFile(registration, store, initialization, requirements));
  }

  public <T> WorldDefaults<T> worldDefaults(Schema<T> schema) {
    return worldDefaults(sources.newJson(schema), FileOwner.Initialization.CREATE_DEFAULTS);
  }

  public <T> WorldDefaults<T> worldDefaults(
      TextStore<T> store, FileOwner.Initialization initialization) {
    return new Defaults<>(
        ClientFileSettings.newWorldDefaultsFile(registration, store, initialization));
  }

  public <T> ClientPreferences<T> preferences(SchemaHistory<T> history, MigrationOptions options) {
    return preferences(sources.versionedJson(history), options);
  }

  public <T> ClientPreferences<T> preferences(VersionedSource<T> source, MigrationOptions options) {
    return preferences(source, options, ApplicationEffects.OWNER_PUBLICATION);
  }

  public <T> ClientPreferences<T> preferences(
      VersionedSource<T> source, MigrationOptions options, ApplicationEffects requirements) {
    return new Preferences<>(
        ClientFileSettings.versionedPreferences(
            registration, source, options, requirements, Optional.empty()));
  }

  public <T> ClientPreferences<T> preferences(
      VersionedSource<T> source,
      MigrationOptions options,
      ApplicationEffects requirements,
      LiveApplication<T> application) {
    return new Preferences<>(
        ClientFileSettings.versionedPreferences(
            registration, source, options, requirements, Optional.of(application)));
  }

  public <T> StartupChoices<T> startupChoices(
      VersionedSource<T> source, Optional<Candidate<T>> actualSelection, MigrationOptions options) {
    return new Startup<>(
        ClientFileSettings.versionedStartup(registration, source, actualSelection, options));
  }

  public <T> StagedSettings<T> stagedSettings(
      VersionedSource<T> source,
      FileOwner.Initialization initialization,
      ApplicationEffects requirements,
      MigrationOptions options) {
    return new Staged<>(
        ClientFileSettings.versionedDeferred(
            registration, source, initialization, Optional.of(requirements), options));
  }

  public <T> WorldDefaults<T> worldDefaults(SchemaHistory<T> history, MigrationOptions options) {
    return worldDefaults(
        sources.versionedJson(history), FileOwner.Initialization.CREATE_DEFAULTS, options);
  }

  public <T> WorldDefaults<T> worldDefaults(
      VersionedSource<T> source,
      FileOwner.Initialization initialization,
      MigrationOptions options) {
    return new Defaults<>(
        ClientFileSettings.versionedDeferred(
            registration, source, initialization, Optional.empty(), options));
  }

  private abstract static class Editing<T> implements EditableSettings<T> {
    final ClientFileSettings<T> original;
    private final CompletionStage<SettingsStatus<T>> firstAttempt;

    Editing(ClientFileSettings<T> original) {
      this.original = original;
      firstAttempt =
          original
              .initialization()
              .thenApply(this::attemptStatus)
              .toCompletableFuture()
              .minimalCompletionStage();
    }

    public final Schema<T> schema() {
      return original.schema();
    }

    public final SettingsStatus<T> status() {
      return original.settingsStatus();
    }

    public final Optional<MigrationActions<T>> migrations() {
      return original.migrations();
    }

    public final CompletionStage<SettingsStatus<T>> initialization() {
      return firstAttempt;
    }

    public final CompletionStage<SettingsStatus<T>> retryInitialization() {
      return original.retryInitialization().thenApply(this::attemptStatus);
    }

    private SettingsStatus<T> attemptStatus(ClientFileSettings.Status<T> actual) {
      return SettingsStatus.capture(
          actual,
          actual.initializationReceipt().map(value -> value),
          original.canRetryInitialization());
    }

    public final Screen screen(Screen parent, Component title) {
      return original.screen(parent, title);
    }

    public final Screen screen(Screen parent, Component title, ClientFormOptions<T> options) {
      return original.screen(parent, title, options);
    }

    public final ClientForm form(Component title) {
      return original.form(title);
    }

    public final ClientForm form(Component title, ClientFormOptions<T> options) {
      return original.form(title, options);
    }

    public final void registerMenu(FormSpec<T> spec) {
      original.registerMenu(spec);
    }

    public final void registerMenu(Component title) {
      original.registerMenu(title);
    }

    public final void registerMenu(Component title, FormPresentation presentation) {
      original.registerMenu(title, presentation);
    }

    public final void registerCommands(String root) {
      original.registerCommands(root);
    }

    public final void registerCommands(String root, ImportCatalog<T> imports) {
      original.registerCommands(root, imports);
    }

    public final <K, V> ReferenceActions<K, V> references(
        DocumentId source, ValueType<K> keys, SnapshotPolicy<V> values, ReferenceLimits limits) {
      return original.references(source, keys, values, limits);
    }

    public final ImportCatalog<T> importCatalog(List<? extends ImportSource> sources) {
      return original.importCatalog(sources);
    }

    public final ImportSource savedValueSource(DocumentId sourceId, String label) {
      return original.savedValueSource(sourceId, label);
    }

    public final <S> LiteralArgumentBuilder<S> commandBranch(
        String literal,
        ClientRegistration.CommandSource<S> source,
        Consumer<SettingsCommands.Reply> output) {
      return original.commandBranch(literal, source, output);
    }

    public final <S> LiteralArgumentBuilder<S> commandBranch(
        String literal,
        ImportCatalog<T> imports,
        ClientRegistration.CommandSource<S> source,
        Consumer<SettingsCommands.Reply> output) {
      return original.commandBranch(literal, imports, source, output);
    }
  }

  private static final class Preferences<T> extends Editing<T> implements ClientPreferences<T> {
    Preferences(ClientFileSettings<T> original) {
      super(original);
    }

    public ValueObservation<T> active() {
      return ValueObservation.capture(original.status().effective());
    }
  }

  private static final class Startup<T> extends Editing<T> implements StartupChoices<T> {
    Startup(ClientFileSettings<T> original) {
      super(original);
    }

    public ValueObservation<T> selectedAtStartup() {
      return ValueObservation.capture(original.status().effective());
    }
  }

  private static final class Staged<T> extends Editing<T> implements StagedSettings<T> {
    Staged(ClientFileSettings<T> original) {
      super(original);
    }

    public SavedObservation<T> saved() {
      return original.savedObservation();
    }
  }

  private static final class Defaults<T> extends Editing<T> implements WorldDefaults<T> {
    Defaults(ClientFileSettings<T> original) {
      super(original);
    }

    public SavedObservation<T> savedDefaults() {
      return original.savedObservation();
    }
  }
}
