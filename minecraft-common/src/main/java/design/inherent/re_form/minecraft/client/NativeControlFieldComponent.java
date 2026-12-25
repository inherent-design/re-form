package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.minecraft.client.ui.ViewSpec;
import design.inherent.re_form.presentation.ui.UiScope;

/** Explicit registration metadata for one field frontend, not another control or edit binding. */
record NativeControlFieldComponent(ClientControlAdapter adapter, ClientFieldComponent content)
    implements ClientFieldComponent {
  @Override
  public ViewSpec build(UiScope scope, ClientFieldParts<?> parts) {
    if (!parts.usesNativeControl(adapter))
      throw new IllegalArgumentException(
          "Register an adapted native component as the complete field contribution");
    return content.build(scope, parts);
  }
}
