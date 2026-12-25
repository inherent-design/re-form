package design.inherent.re_form.minecraft.mixin;

import design.inherent.re_form.minecraft.client.NativeControlStyle;
import design.inherent.re_form.minecraft.client.NativeMultilineAccess;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.components.MultilineTextField;
import net.minecraft.client.input.MouseButtonEvent;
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
  @Unique private boolean re_form$bounded;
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

  public void re_form$boundedGeometry() {
    re_form$bounded = true;
  }

  public void re_form$onResize(Runnable callback) {
    re_form$onResize = java.util.Objects.requireNonNull(callback);
  }

  public void re_form$resized() {
    if (re_form$onResize != null) re_form$onResize.run();
  }

  private int re_form$gutter() {
    return ((MultiLineEditBox) (Object) this).scrollbarWidth();
  }

  @Override
  public int getWidth() {
    return super.getWidth() + (re_form$bounded ? re_form$gutter() : 0);
  }

  @Override
  public void setWidth(int value) {
    super.setWidth(re_form$bounded ? Math.max(1, value - re_form$gutter()) : value);
  }

  // Overrides the pinned text area's inherited gutter position, only for our factory.
  protected int scrollBarX() {
    return re_form$bounded ? getX() + width : getRight();
  }

  @Override
  public boolean isMouseOver(double x, double y) {
    return active
        && visible
        && x >= getX()
        && y >= getY()
        && x < getRight() + (re_form$bounded ? 0 : re_form$gutter())
        && y < getBottom();
  }

  private boolean re_form$unavailable() {
    return ((NativeControlStyle) this).re_form$controlOwner() != null && (!active || !visible);
  }

  @Inject(
      method = {"keyPressed", "charTyped"},
      at = @At("HEAD"),
      cancellable = true)
  private void re_form$guardKeys(CallbackInfoReturnable<Boolean> callback) {
    if (re_form$unavailable()) callback.setReturnValue(false);
  }

  @Inject(
      method = {"onClick", "onDrag"},
      at = @At("HEAD"),
      cancellable = true)
  private void re_form$guardPointer(CallbackInfo callback) {
    if (re_form$unavailable()) callback.cancel();
  }

  @Inject(method = "onClick", at = @At("HEAD"), cancellable = true)
  private void re_form$scrollbarKeepsCaret(
      MouseButtonEvent event, boolean doubleClick, CallbackInfo callback) {
    // Native updateScrolling has already admitted the thumb before this callback.
    // A scrollbar gesture scrolls; it does not choose another text caret position.
    if (re_form$bounded
        && event.x() >= scrollBarX()
        && event.x() <= scrollBarX() + re_form$gutter()) callback.cancel();
  }
}
