package example.re_form.platform.mixin;

import example.re_form.platform.PlatformStatusObservations;
import net.minecraft.client.GameNarrator;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameNarrator.class)
abstract class NativeStatusMixin {
  @Inject(method = "saySystemQueued(Lnet/minecraft/network/chat/Component;)V", at = @At("HEAD"))
  private void re_form$status(Component message, CallbackInfo callback) {
    PlatformStatusObservations.requested(message);
  }
}
