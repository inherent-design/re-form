package example.re_form.platform.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import design.inherent.re_form.minecraft.client.ClientEntitySubject;
import design.inherent.re_form.minecraft.client.NativeGraphicAdapter;
import design.inherent.re_form.minecraft.client.NativeGraphicPreparationContext;
import example.re_form.platform.PlatformEntityChecks;
import org.spongepowered.asm.mixin.Mixin;

/** Scopes observations to actual native preparation, including failed entry. */
@Mixin(targets = "design.inherent.re_form.minecraft.client.NativeEntityAdapter", remap = false)
abstract class EntityPrepareMixin {
  @WrapMethod(
      method =
          "prepare(Ldesign/inherent/re_form/minecraft/client/ClientEntitySubject;Ldesign/inherent/re_form/minecraft/client/NativeGraphicPreparationContext;)Ldesign/inherent/re_form/minecraft/client/NativeGraphicAdapter$Prepared;")
  private NativeGraphicAdapter.Prepared prepare(
      ClientEntitySubject input,
      NativeGraphicPreparationContext context,
      Operation<NativeGraphicAdapter.Prepared> original) {
    PlatformEntityChecks.nativePrepare();
    try {
      return original.call(input, context);
    } finally {
      PlatformEntityChecks.nativePrepared();
    }
  }
}
