package example.re_form;

import design.inherent.re_form.neoforge.client.NeoForgeClientRegistration;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;

@Mod("re_form_example")
public final class ExampleMod {
  public ExampleMod(IEventBus bus, ModContainer container) {
    if (ExampleSide.isClient())
      ExampleEntry.register(NeoForgeClientRegistration.of(bus, container));
  }
}
