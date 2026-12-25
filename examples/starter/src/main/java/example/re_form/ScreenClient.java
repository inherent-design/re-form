package example.re_form;

import design.inherent.re_form.minecraft.client.ClientReForm;
import design.inherent.re_form.minecraft.client.ClientRegistration;
import net.minecraft.network.chat.Component;

/** Complete screen-only registration: no schema, settings owner, or file. */
public final class ScreenClient {
  public static void register(ClientRegistration registration) {
    register(registration, true);
  }

  static void register(ClientRegistration registration, boolean menu) {
    var re_form = ClientReForm.using(registration);
    var commands = new ExampleCommands(registration);
    if (menu) registration.registerMenu(parent -> ScreenExample.create(re_form, parent).screen());
    commands.add("examplescreen", () -> ScreenExample.create(re_form, null).open());
    commands.add(
        "examplesubject",
        () ->
            re_form
                .screens()
                .create(
                    null,
                    Component.translatable("example.subject.options"),
                    scope -> SubjectControls.build(scope, true).content())
                .open());
  }

  private ScreenClient() {}
}
