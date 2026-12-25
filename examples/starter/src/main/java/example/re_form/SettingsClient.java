package example.re_form;

import design.inherent.re_form.minecraft.client.*;
import design.inherent.re_form.minecraft.client.ui.Views;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/** Actual settings entry and active-value consumption through the one declared owner. */
public final class SettingsClient {
  public static void register(ClientRegistration registration) {
    var re_form = ClientReForm.using(registration);
    var preferences = SettingsExample.register(re_form);
    var commands = new ExampleCommands(registration);
    commands.add(
        "examplesettings",
        () ->
            NativeScreens.open(
                Minecraft.getInstance(), preferences.screen(null, SettingsExample.layout(false))));
    commands.add(
        "examplechoices",
        () ->
            NativeScreens.open(
                Minecraft.getInstance(), preferences.screen(null, SettingsExample.layout(true))));
    commands.add(
        "examplevalue",
        () -> {
          var active = preferences.active(); // Explicit feature-opening boundary, not every frame.
          var text =
              active
                  .value()
                  .map(value -> Component.translatable("example.value.ready", value.distance()))
                  .orElseGet(() -> Component.translatable("example.value.unavailable"));
          re_form
              .screens()
              .create(
                  null,
                  Component.translatable("example.value.title"),
                  scope ->
                      Views.text("active", Component.translatable("example.value.title"), text))
              .open();
        });
  }

  private SettingsClient() {}
}
