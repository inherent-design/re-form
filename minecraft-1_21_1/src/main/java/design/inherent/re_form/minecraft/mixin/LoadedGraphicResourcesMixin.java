package design.inherent.re_form.minecraft.mixin;

import design.inherent.re_form.minecraft.client.LoadedGraphicResources;
import design.inherent.re_form.reference.ReferenceStamp;
import net.minecraft.client.Minecraft;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.ReloadInstance;
import net.minecraft.server.packs.resources.ReloadableResourceManager;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ReloadableResourceManager.class)
abstract class LoadedGraphicResourcesMixin {
  @Shadow @Final private PackType type;
  @Unique private ReferenceStamp re_form$reload;

  @Inject(method = "createReload", at = @At("HEAD"))
  private void re_form$begin(CallbackInfoReturnable<ReloadInstance> callback) {
    if (type == PackType.CLIENT_RESOURCES
        && Minecraft.getInstance() != null
        && Minecraft.getInstance().getResourceManager() == (Object) this)
      re_form$reload = LoadedGraphicResources.begin((ResourceManager) this);
  }

  @Inject(method = "createReload", at = @At("RETURN"))
  private void re_form$complete(CallbackInfoReturnable<ReloadInstance> callback) {
    if (type == PackType.CLIENT_RESOURCES
        && Minecraft.getInstance() != null
        && Minecraft.getInstance().getResourceManager() == (Object) this) {
      var stamp = re_form$reload;
      callback
          .getReturnValue()
          .done()
          .whenComplete((ignored, failed) -> LoadedGraphicResources.complete(stamp, failed));
    }
  }

  @Inject(method = "close", at = @At("HEAD"))
  private void re_form$closed(CallbackInfo callback) {
    if (type == PackType.CLIENT_RESOURCES
        && Minecraft.getInstance() != null
        && Minecraft.getInstance().getResourceManager() == (Object) this)
      LoadedGraphicResources.closed((ResourceManager) this);
  }
}
