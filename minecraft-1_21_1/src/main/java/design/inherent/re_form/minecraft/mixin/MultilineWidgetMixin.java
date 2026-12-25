package design.inherent.re_form.minecraft.mixin;

import design.inherent.re_form.minecraft.client.NativeControlStyle;
import design.inherent.re_form.minecraft.client.NativeMultilineAccess;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Native editing/rendering stay intact; only explicitly owned inputs use these guards. */
@Mixin(MultiLineEditBox.class)
abstract class MultilineWidgetMixin extends AbstractWidget implements NativeMultilineAccess {
  @Shadow @Final @Mutable private MultilineTextField textField;
  @Unique private Runnable re_form$onResize;

  protected MultilineWidgetMixin(int x, int y, int width, int height, Component label) {
    super(x, y, width, height, label);
  }

  public MultilineTextField re_form$buffer() {
    return textField;
  }

  public void re_form$buffer(MultilineTextField value) {
    textField = value;
  }

  @Invoker("scrollToCursor")
  public abstract void re_form$revealCaret();

  public void re_form$onResize(Runnable callback) {
    re_form$onResize = java.util.Objects.requireNonNull(callback);
  }

  public void re_form$resized() {
    if (re_form$onResize != null) re_form$onResize.run();
  }

  private boolean re_form$unavailable() {
    return ((NativeControlStyle) this).re_form$controlOwner() != null && (!active || !visible);
  }

  @Inject(
      method = "renderDecorations",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/components/MultilineTextField;hasCharacterLimit()Z"),
      cancellable = true)
  private void re_form$ownedCounter(CallbackInfo callback) {
    // Native super decorations (including the scrollbar) have already been drawn.
    // The form owns feedback; this counter would draw below its admitted bounds.
    if (((NativeControlStyle) this).re_form$controlOwner() != null) callback.cancel();
  }

  @Inject(
      method = {"keyPressed", "charTyped"},
      at = @At("HEAD"),
      cancellable = true)
  private void re_form$guardKeys(CallbackInfoReturnable<Boolean> callback) {
    if (re_form$unavailable()) callback.setReturnValue(false);
  }

  @Inject(
      method = {"mouseClicked", "mouseDragged"},
      at = @At("HEAD"),
      cancellable = true)
  private void re_form$guardPointer(CallbackInfoReturnable<Boolean> callback) {
    if (re_form$unavailable()) callback.setReturnValue(false);
  }
}
