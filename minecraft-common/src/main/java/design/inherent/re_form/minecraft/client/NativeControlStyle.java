package design.inherent.re_form.minecraft.client;

/** Internal native adapter capability; only explicitly bound controls have a theme. */
public interface NativeControlStyle {
  /**
   * Owned per-widget metadata; unlike a global weak-map value, it cannot retain an abandoned key.
   */
  record ControlGeometry(java.util.List<net.minecraft.client.gui.components.AbstractWidget> tree) {
    public ControlGeometry {
      tree = java.util.List.copyOf(tree);
    }
  }

  ClientTheme re_form$theme();

  void re_form$theme(ClientTheme theme);

  boolean re_form$inputArgb();

  void re_form$inputArgb(boolean explicit);

  ControlGeometry re_form$controlGeometry();

  void re_form$controlGeometry(ControlGeometry geometry);

  RuntimeException re_form$controlGeometryFailure();

  void re_form$controlGeometryFailure(RuntimeException failure);

  Object re_form$controlOwner();

  void re_form$controlOwner(Object owner);
}
