package design.inherent.re_form.minecraft.mixin;

import design.inherent.re_form.minecraft.client.ClientTheme;
import design.inherent.re_form.minecraft.client.NativeClipFocus;
import design.inherent.re_form.minecraft.client.NativeControlStyle;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** No ambient theme: ordinary native/foreign controls keep a null, inert binding. */
@Mixin(AbstractWidget.class)
abstract class ControlStyleMixin implements NativeControlStyle {
  @Unique private ClientTheme re_form$controlTheme;
  @Unique private boolean re_form$inputArgb;
  @Unique private ControlGeometry re_form$geometry;
  @Unique private RuntimeException re_form$geometryFailure;
  @Unique private Object re_form$controlOwner;

  @Inject(method = "nextFocusPath", at = @At("HEAD"), cancellable = true)
  private void re_form$visibleFocus(
      FocusNavigationEvent event, CallbackInfoReturnable<ComponentPath> callback) {
    if (!NativeClipFocus.visible((GuiEventListener) this)) callback.setReturnValue(null);
  }

  @Override
  public final Object re_form$controlOwner() {
    return re_form$controlOwner;
  }

  @Override
  public final void re_form$controlOwner(Object owner) {
    re_form$controlOwner = owner;
  }

  @Override
  public final ControlGeometry re_form$controlGeometry() {
    return re_form$geometry;
  }

  @Override
  public final void re_form$controlGeometry(ControlGeometry geometry) {
    re_form$geometry = geometry;
  }

  @Override
  public final RuntimeException re_form$controlGeometryFailure() {
    return re_form$geometryFailure;
  }

  @Override
  public final void re_form$controlGeometryFailure(RuntimeException failure) {
    re_form$geometryFailure = failure;
  }

  @Override
  public final ClientTheme re_form$theme() {
    return re_form$controlTheme;
  }

  @Override
  public final void re_form$theme(ClientTheme theme) {
    re_form$controlTheme = theme;
  }

  @Override
  public final boolean re_form$inputArgb() {
    return re_form$inputArgb;
  }

  @Override
  public final void re_form$inputArgb(boolean explicit) {
    re_form$inputArgb = explicit;
  }

  @ModifyVariable(method = "setMessage", at = @At("HEAD"), argsOnly = true)
  private Component re_form$styleCaption(Component message) {
    return re_form$controlTheme == null
        ? message
        : re_form$controlTheme.text(ClientTheme.TextRole.VALUE, message);
  }
}
