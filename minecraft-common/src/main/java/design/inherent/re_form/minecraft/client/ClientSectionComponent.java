package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.minecraft.client.ui.ViewSpec;
import design.inherent.re_form.presentation.ui.UiScope;

/** One admitted generated section, borrowing its actual native fields and original editor. */
@FunctionalInterface
public interface ClientSectionComponent<T> {
  ViewSpec build(UiScope scope, ClientSectionParts<T> parts);
}
