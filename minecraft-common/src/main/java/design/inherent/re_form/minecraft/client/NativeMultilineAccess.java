package design.inherent.re_form.minecraft.client;

import net.minecraft.client.gui.components.MultilineTextField;

/** Internal pinned native-buffer seam; consumers use the adapter's text capability. */
public interface NativeMultilineAccess {
  MultilineTextField re_form$buffer();

  void re_form$buffer(MultilineTextField value);

  void re_form$revealCaret();

  /** Only the built-in factory opts into its pinned native gutter geometry. */
  default void re_form$boundedGeometry() {}

  /** Internal presentation-only notification; retirement replaces it with an inert callback. */
  default void re_form$onResize(Runnable callback) {}

  default void re_form$resized() {}
}
