package example.re_form;

import design.inherent.re_form.fabric.client.FabricClientRegistration;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class FabricExampleClient implements ClientModInitializer {
  public void onInitializeClient() {
    ExampleEntry.register(
        FabricClientRegistration.of(
            FabricLoader.getInstance().getModContainer("re_form_example").orElseThrow()));
  }
}
