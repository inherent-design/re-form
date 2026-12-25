package example.re_form.platform.mixin;

import example.re_form.platform.PlatformClipOverlayObservations;
import net.minecraft.client.gui.components.WidgetTooltipHolder;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe the original scheduling branch without changing hover, delay, or tooltip contents. */
@Mixin(WidgetTooltipHolder.class)
abstract class NativeTooltipObservationMixin {
  @Inject(method = "refreshTooltipForNextRenderPass", at = @At("HEAD"))
  private void re_form$refresh(
      boolean hovered, boolean focused, ScreenRectangle rectangle, CallbackInfo callback) {
    example.re_form.platform.PlatformHelpObservations.refresh(this, hovered, focused);
  }

  @Inject(
      method = "refreshTooltipForNextRenderPass",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/screens/Screen;setTooltipForNextRenderPass(Lnet/minecraft/client/gui/components/Tooltip;Lnet/minecraft/client/gui/screens/inventory/tooltip/ClientTooltipPositioner;Z)V"))
  private void re_form$scheduled(
      boolean hovered, boolean focused, ScreenRectangle rectangle, CallbackInfo callback) {
    PlatformClipOverlayObservations.scheduled(this);
  }
}
