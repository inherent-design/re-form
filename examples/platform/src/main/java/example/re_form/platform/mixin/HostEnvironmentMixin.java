package example.re_form.platform.mixin;

import design.inherent.re_form.presentation.UiHostEnvironment;
import example.re_form.platform.PlatformEnvironmentObservations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = UiHostEnvironment.class, remap = false)
abstract class HostEnvironmentMixin {
  @Inject(method = "<init>", at = @At("RETURN"))
  private void re_form$environmentConstructed(CallbackInfo callback) {
    PlatformEnvironmentObservations.constructed();
  }
}
