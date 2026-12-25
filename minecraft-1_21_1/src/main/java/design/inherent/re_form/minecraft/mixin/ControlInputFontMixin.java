package design.inherent.re_form.minecraft.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import design.inherent.re_form.minecraft.client.NativeControlStyle;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Only owned input typography changes; all substring/caret decisions remain native. */
@Mixin(EditBox.class)
abstract class ControlInputFontMixin {
  @Unique
  private Style re_form$valueStyle() {
    var theme = ((NativeControlStyle) this).re_form$theme();
    return theme == null ? Style.EMPTY : theme.inputStyle();
  }

  @WrapOperation(
      method = {"onClick", "renderWidget", "scrollTo"},
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;I)Ljava/lang/String;"),
      require = 4)
  private String re_form$head(Font font, String text, int width, Operation<String> original) {
    var style = re_form$valueStyle();
    return style.equals(Style.EMPTY)
        ? original.call(font, text, width)
        : font.getSplitter().plainHeadByWidth(text, width, style);
  }

  @WrapOperation(
      method = "scrollTo",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lnet/minecraft/client/gui/Font;plainSubstrByWidth(Ljava/lang/String;IZ)Ljava/lang/String;"))
  private String re_form$tail(
      Font font, String text, int width, boolean backwards, Operation<String> original) {
    var style = re_form$valueStyle();
    if (style.equals(Style.EMPTY)) return original.call(font, text, width, backwards);
    return backwards
        ? font.getSplitter().plainTailByWidth(text, width, style)
        : font.getSplitter().plainHeadByWidth(text, width, style);
  }

  @WrapOperation(
      method = {"renderWidget", "getScreenX"},
      at =
          @At(
              value = "INVOKE",
              target = "Lnet/minecraft/client/gui/Font;width(Ljava/lang/String;)I"),
      require = 2)
  private int re_form$width(Font font, String text, Operation<Integer> original) {
    var style = re_form$valueStyle();
    return style.equals(Style.EMPTY)
        ? original.call(font, text)
        : font.width(Component.literal(text).withStyle(style));
  }

  @WrapOperation(
      method = "renderWidget",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Ljava/util/function/BiFunction;apply(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
      require = 2)
  private Object re_form$formatted(
      java.util.function.BiFunction<Object, Object, Object> formatter,
      Object text,
      Object offset,
      Operation<Object> original) {
    var result = original.call(formatter, text, offset);
    var theme = ((NativeControlStyle) this).re_form$theme();
    return theme == null
        ? result
        : theme.inputText((net.minecraft.util.FormattedCharSequence) result);
  }
}
