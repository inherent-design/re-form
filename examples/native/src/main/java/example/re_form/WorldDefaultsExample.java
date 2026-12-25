package example.re_form;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.edit.DraftLimits;
import design.inherent.re_form.minecraft.client.ClientFileSettings;
import design.inherent.re_form.neoforge.client.NeoForgeClientRegistration;
import design.inherent.re_form.owner.FileOwner;
import design.inherent.re_form.serialization.JsonLimits;
import design.inherent.re_form.storage.JsonStore;
import design.inherent.re_form.storage.OwnedFile;
import design.inherent.re_form.storage.StorageBinding;
import java.util.Objects;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.loading.FMLPaths;

/** Future-world defaults retain their source; importing into a recipe remains explicit. */
public final class WorldDefaultsExample {
  public static final Schema<CreationExample.Recipe> OPTIONAL =
      Schema.of(
          DocumentId.parse(NativeExample.ID + ":future_defaults"),
          1,
          CreationExample.DEFINITION.type(),
          () -> new CreationExample.Recipe(5));
  public static final Schema<CreationExample.Recipe> EAGER =
      Schema.of(
          DocumentId.parse(NativeExample.ID + ":initial_defaults"),
          1,
          CreationExample.DEFINITION.type(),
          () -> new CreationExample.Recipe(4));
  private static ClientFileSettings<CreationExample.Recipe> optional, eager;

  static void register(IEventBus bus, ModContainer container) {
    optional =
        ClientFileSettings.newWorldDefaultsFile(
            NeoForgeClientRegistration.of(bus, container),
            new JsonStore<>(
                OPTIONAL,
                new OwnedFile(
                    StorageBinding.relative(
                        FMLPaths.CONFIGDIR.get().toAbsolutePath(),
                        NativeExample.ID,
                        "future_defaults.json"),
                    262144),
                JsonStore.Format.EXISTING_BARE,
                new JsonLimits(262144, 64, 16384, 32768, 128, 4096),
                DraftLimits.CONFIGURATION),
            FileOwner.Initialization.DEFER_MISSING);
    eager =
        ClientFileSettings.newWorldDefaultsJson(
            NeoForgeClientRegistration.of(bus, container), EAGER);
    optional.registerCommands("re_formdefaults");
  }

  public static ClientFileSettings<CreationExample.Recipe> optional() {
    return Objects.requireNonNull(optional);
  }

  public static ClientFileSettings<CreationExample.Recipe> eager() {
    return Objects.requireNonNull(eager);
  }

  private WorldDefaultsExample() {}
}
