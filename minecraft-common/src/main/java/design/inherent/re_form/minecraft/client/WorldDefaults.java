package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.owner.SavedObservation;

/** Saved inputs for future worlds; this role never applies to an existing world. */
public interface WorldDefaults<T> extends EditableSettings<T> {
  SavedObservation<T> savedDefaults();
}
