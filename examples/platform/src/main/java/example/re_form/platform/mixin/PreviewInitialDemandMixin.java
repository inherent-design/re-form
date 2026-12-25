package example.re_form.platform.mixin;

import design.inherent.re_form.minecraft.client.PreviewController;
import example.re_form.platform.PlatformComposedPreviewChecks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Controlled verification fault at an initial request boundary; disabled in ordinary scenes. */
@Mixin(value = PreviewController.class, remap = false)
abstract class PreviewInitialDemandMixin {
  @Inject(method = "request", at = @At("HEAD"), require = 1)
  private void preflight(CallbackInfo callback) {
    PlatformComposedPreviewChecks.initialInputPreflight(this);
  }

  @Inject(method = "request", at = @At("RETURN"), require = 1)
  private void admitted(CallbackInfo callback) {
    PlatformComposedPreviewChecks.initialRequestAdmitted(this);
  }
}
