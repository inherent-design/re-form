package example.re_form.platform.mixin;

import design.inherent.re_form.presentation.FormTarget;
import example.re_form.platform.PlatformHistoryObservation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Read-only observation of the existing standalone navigation callback. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.SettingsScreen", remap = false)
abstract class HistoryScreenObservationMixin {
  @Inject(
      method =
          "navigate(Ldesign/inherent/re_form/presentation/FormTarget;Ldesign/inherent/re_form/minecraft/client/WorkspaceNavigation$Position;Ldesign/inherent/re_form/minecraft/client/WorkspaceNavigation$Position;)V",
      at = @At("HEAD"))
  private void re_form$historyNavigate(
      FormTarget target, @Coerce Object position, @Coerce Object departure, CallbackInfo ignored) {
    PlatformHistoryObservation.observe(this, "navigate " + target, position);
    PlatformHistoryObservation.observe(this, "departure " + target, departure);
  }

  @Inject(method = "beforeRebuild", at = @At("HEAD"))
  private void re_form$historyRebuildHead(CallbackInfo ignored) {
    PlatformHistoryObservation.observe(this, "beforeRebuild HEAD", "");
  }

  @Inject(method = "beforeRebuild", at = @At("RETURN"))
  private void re_form$historyRebuildReturn(CallbackInfo ignored) {
    PlatformHistoryObservation.observe(this, "beforeRebuild RETURN", "");
  }
}
