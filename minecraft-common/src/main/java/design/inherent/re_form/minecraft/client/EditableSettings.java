package design.inherent.re_form.minecraft.client;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.importing.ImportCatalog;
import design.inherent.re_form.importing.ImportSource;
import design.inherent.re_form.migration.MigrationActions;
import design.inherent.re_form.minecraft.command.SettingsCommands;
import design.inherent.re_form.presentation.FormPresentation;
import design.inherent.re_form.reference.ReferenceActions;
import design.inherent.re_form.reference.ReferenceLimits;
import design.inherent.re_form.value.SnapshotPolicy;
import design.inherent.re_form.value.ValueType;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletionStage;
import java.util.function.Consumer;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Editing services shared by fixed owner roles; no implicit runtime application capability. */
public interface EditableSettings<T> {
  Schema<T> schema();

  SettingsStatus<T> status();

  Optional<MigrationActions<T>> migrations();

  CompletionStage<SettingsStatus<T>> initialization();

  CompletionStage<SettingsStatus<T>> retryInitialization();

  Screen screen(Screen parent, Component title);

  Screen screen(Screen parent, Component title, ClientFormOptions<T> options);

  ClientForm form(Component title);

  ClientForm form(Component title, ClientFormOptions<T> options);

  default ClientForm form(FormSpec<T> spec) {
    spec.requireSchema(schema());
    return form(spec.title(), spec.options());
  }

  default Screen screen(Screen parent, FormSpec<T> spec) {
    spec.requireSchema(schema());
    return screen(parent, spec.title(), spec.options());
  }

  /** Register this exact schema's complete authored packet without opening an editor. */
  void registerMenu(FormSpec<T> spec);

  void registerMenu(Component title);

  void registerMenu(Component title, FormPresentation presentation);

  void registerCommands(String root);

  void registerCommands(String root, ImportCatalog<T> imports);

  <K, V> ReferenceActions<K, V> references(
      DocumentId source, ValueType<K> keys, SnapshotPolicy<V> values, ReferenceLimits limits);

  ImportCatalog<T> importCatalog(List<? extends ImportSource> sources);

  ImportSource savedValueSource(DocumentId sourceId, String label);

  <S> LiteralArgumentBuilder<S> commandBranch(
      String literal,
      ClientRegistration.CommandSource<S> source,
      Consumer<SettingsCommands.Reply> output);

  <S> LiteralArgumentBuilder<S> commandBranch(
      String literal,
      ImportCatalog<T> imports,
      ClientRegistration.CommandSource<S> source,
      Consumer<SettingsCommands.Reply> output);
}
