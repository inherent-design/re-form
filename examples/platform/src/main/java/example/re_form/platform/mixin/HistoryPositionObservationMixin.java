package example.re_form.platform.mixin;

import example.re_form.platform.PlatformHistoryObservation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Read-only bookmark values at the original bounded history store. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.WorkspaceNavigation", remap = false)
abstract class HistoryPositionObservationMixin {
  @Inject(method = "remember", at = @At("HEAD"))
  private void re_form$historyRemember(
      @Coerce Object key, @Coerce Object position, CallbackInfo ignored) {
    PlatformHistoryObservation.observe(this, "remember " + key, position);
  }
}
