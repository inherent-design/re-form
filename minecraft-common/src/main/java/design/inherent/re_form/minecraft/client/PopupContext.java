package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.presentation.ui.UiCommand;
import design.inherent.re_form.presentation.ui.UiScope;
import java.util.Objects;

/** One admitted layer scope and its original guarded Close action; no draft or save service. */
public record PopupContext(UiScope scope, UiCommand<Void> closeCommand) {
  public PopupContext {
    Objects.requireNonNull(scope);
    Objects.requireNonNull(closeCommand);
  }
}
