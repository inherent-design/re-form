package example.re_form.platform.mixin;

import design.inherent.re_form.presentation.ui.UiScope;
import example.re_form.platform.PlatformSubjectPreviewChecks;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Passive actual owner observation boundary for the exact component scope. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.MountedUiTree", remap = false)
abstract class HostUpdateObservationMixin {
  @Shadow @Final private UiScope root;

  @Inject(method = "refresh(ZZ)Z", at = @At("RETURN"))
  private void re_form$observed(
      boolean force, boolean observe, CallbackInfoReturnable<Boolean> callback) {
    PlatformSubjectPreviewChecks.observedHostUpdate(root, observe);
  }
}
