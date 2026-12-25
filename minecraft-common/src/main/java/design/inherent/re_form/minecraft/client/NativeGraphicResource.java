package design.inherent.re_form.minecraft.client;

/**
 * Register before allocating owned handles; release follows actual uses, even on prepare failure.
 */
@FunctionalInterface
public interface NativeGraphicResource {
  void release(NativeGraphicReleaseContext context);
}
