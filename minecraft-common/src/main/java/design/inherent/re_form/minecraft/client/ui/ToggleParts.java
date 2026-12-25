package design.inherent.re_form.minecraft.client.ui;

import design.inherent.re_form.presentation.ui.UiBinding;
import java.util.Objects;

/** A controlled native checkbox: state changes only through its declared command. */
public record ToggleParts(UiText label, UiText help, UiBinding<Boolean> binding) {
  public ToggleParts {
    Objects.requireNonNull(label);
    Objects.requireNonNull(help);
    Objects.requireNonNull(binding);
  }
}
