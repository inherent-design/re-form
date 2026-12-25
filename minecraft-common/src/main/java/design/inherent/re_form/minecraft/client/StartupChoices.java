package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.owner.ValueObservation;

/** Saved next-start choices, separate from the actual immutable bootstrap selection. */
public interface StartupChoices<T> extends EditableSettings<T> {
  ValueObservation<T> selectedAtStartup();
}
