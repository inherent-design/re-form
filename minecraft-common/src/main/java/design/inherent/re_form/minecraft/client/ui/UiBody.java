package design.inherent.re_form.minecraft.client.ui;

import design.inherent.re_form.presentation.ui.UiScope;

/** A no-props component body, built once under its admitted mount identity. */
@FunctionalInterface
public interface UiBody {
  ViewSpec build(UiScope scope);
}
