package example.re_form.platform.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import design.inherent.re_form.minecraft.client.ClientMeshGraphic;
import design.inherent.re_form.minecraft.client.FormCanvas;
import design.inherent.re_form.presentation.graphics.GraphicCamera;
import example.re_form.platform.PlatformTaskChecks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Read-only fixture observation of this prepared lease's actual native submission. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.PreparedGraphic", remap = false)
abstract class GraphicDrawMixin {
  @Inject(method = "draw", at = @At("HEAD"), cancellable = true)
  private void suppressForIndependentPixelControl(CallbackInfoReturnable<Object> result) {
    if (PlatformTaskChecks.suppressDraw(this))
      result.setReturnValue(
          design.inherent.re_form.minecraft.client.ClientMeshGraphic.DrawOutcome.WAITING);
  }

  @WrapMethod(method = "draw")
  private ClientMeshGraphic.DrawOutcome observeFailure(
      FormCanvas canvas,
      int x,
      int y,
      int width,
      int height,
      GraphicCamera camera,
      Operation<ClientMeshGraphic.DrawOutcome> original) {
    Object prior =
        example.re_form.platform.PlatformSubjectPreviewChecks.beginNativeClip(
            this, x, y, width, height);
    try {
      return original.call(canvas, x, y, width, height, camera);
    } catch (RuntimeException | Error failed) {
      example.re_form.platform.PlatformLoadedSpriteChecks.recordFailure(this, failed);
      example.re_form.platform.PlatformLoadedItemChecks.recordFailure(this, failed);
      example.re_form.platform.PlatformLoadedBlockChecks.failure(this, failed);
      example.re_form.platform.PlatformChestChecks.failure(this, failed);
      example.re_form.platform.PlatformEntityChecks.failure(this, failed);
      throw failed;
    } finally {
      example.re_form.platform.PlatformSubjectPreviewChecks.endNativeClip(prior);
    }
  }

  @Inject(method = "draw", at = @At("RETURN"))
  private void observe(
      FormCanvas canvas,
      int x,
      int y,
      int width,
      int height,
      GraphicCamera camera,
      CallbackInfoReturnable<Object> result) {
    example.re_form.platform.PlatformViewportChecks.draw(this, result.getReturnValue(), camera);
    example.re_form.platform.PlatformSubjectPreviewChecks.draw(
        this, result.getReturnValue(), camera, x, y, width, height);
    example.re_form.platform.PlatformNativeItemShutdownChecks.recordDraw(
        this, result.getReturnValue());
    example.re_form.platform.PlatformLoadedBlockChecks.draw(this, result.getReturnValue());
    example.re_form.platform.PlatformChestChecks.draw(this, result.getReturnValue());
    example.re_form.platform.PlatformEntityChecks.draw(this, result.getReturnValue());
    PlatformTaskChecks.recordDraw(this, result.getReturnValue());
    example.re_form.platform.PlatformLoadedSpriteChecks.recordDraw(this, result.getReturnValue());
    example.re_form.platform.PlatformLoadedItemChecks.recordDraw(this, result.getReturnValue());
    example.re_form.platform.PlatformLoadedGraphicChecks.recordDraw(this, result.getReturnValue());
  }
}
