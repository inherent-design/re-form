package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.owner.ValueObservation;

/** Local preferences whose original owner publishes qualified active values. */
public interface ClientPreferences<T> extends EditableSettings<T> {
  ValueObservation<T> active();
}
