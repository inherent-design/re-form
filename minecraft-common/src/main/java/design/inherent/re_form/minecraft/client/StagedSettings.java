package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.owner.SavedObservation;

/** A source applied by a separate declared owner, without fabricated active values. */
public interface StagedSettings<T> extends EditableSettings<T> {
  SavedObservation<T> saved();
}
