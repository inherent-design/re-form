package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.presentation.ui.UiAvailability;
import design.inherent.re_form.presentation.ui.UiRead;
import java.util.List;

/** Cached, pure user-dismissal admission; never a hidden Save hook or source refresh. */
@FunctionalInterface
public interface PopupDismissGuard {
  PopupDismissGuard ALLOW = reason -> UiAvailability.READY;

  UiAvailability availability(PopupCloseReason reason);

  default List<UiRead<?>> dependencies() {
    return List.of();
  }
}
