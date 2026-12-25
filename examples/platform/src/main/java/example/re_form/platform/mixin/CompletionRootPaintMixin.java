package example.re_form.platform.mixin;

import design.inherent.re_form.minecraft.client.FormCanvas;
import example.re_form.platform.PlatformCompletionFeedbackObservations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Count the actual original root render/extraction without visiting or measuring its glyphs. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.SettingsView", remap = false)
abstract class CompletionRootPaintMixin {
  @Inject(method = "render", at = @At("RETURN"))
  private void painted(FormCanvas canvas, int x, int y, float delta, CallbackInfo callback) {
    PlatformCompletionFeedbackObservations.completedRootPaint();
  }
}
