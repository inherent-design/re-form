package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.presentation.graphics.GraphicLimits;
import design.inherent.re_form.reference.ReferenceStamp;
import design.inherent.re_form.value.ValueType;

/** Cached identity, bounded subject, and budgets shared by draft and loaded-resource providers. */
public interface ClientGraphicSource<S> {
  DocumentId id();

  ValueType<S> subjectType();

  GraphicLimits limits();

  /**
   * Current cached resource identity and READ admission. Return the exact stamp without IO,
   * compilation, preparation, or cleanup; throw a nonprivate PolicyRefusal when inspection is not
   * admitted. Hosts also check this during exposure to withhold an old publication immediately.
   */
  ReferenceStamp resourceStamp();
}
