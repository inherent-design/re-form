package design.inherent.re_form.minecraft.optional.jei;

import mezz.jei.api.JeiPlugin;
import net.minecraft.resources.Identifier;

/** Version-specific public JEI identity; JEI alone admits this optional client class. */
@JeiPlugin
public final class ReFormJeiPlugin extends ReFormJeiPluginBase {
  @Override
  public Identifier getPluginUid() {
    return Identifier.fromNamespaceAndPath("re_form", "recipe_links");
  }
}
