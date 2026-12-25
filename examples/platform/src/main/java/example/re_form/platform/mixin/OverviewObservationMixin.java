package example.re_form.platform.mixin;

import design.inherent.re_form.minecraft.client.FormCanvas;
import example.re_form.platform.PlatformSubjectPreviewChecks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Passive completed common-screen draw boundary, not a GPU/presentation fence. */
@Mixin(
    targets = "design.inherent.re_form.minecraft.client.ClientEditingWorkflow$Overview",
    remap = false)
abstract class OverviewObservationMixin {
  @Inject(method = "render", at = @At("RETURN"))
  private void re_form$observed(
      FormCanvas canvas, int x, int y, float delta, CallbackInfo callback) {
    PlatformSubjectPreviewChecks.observedOverviewRender(this);
  }
}
