package design.inherent.re_form.minecraft.mixin;

import net.minecraft.client.gui.components.MultilineTextField;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Read-only native wrapping and directed-selection metadata. */
@Mixin(MultilineTextField.class)
public interface MultilineBufferAccessor {
  @Accessor("width")
  int re_form$width();

  @Accessor("selectCursor")
  int re_form$anchor();
}
