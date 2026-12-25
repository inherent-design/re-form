package design.inherent.re_form.presentation.graphics;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.edit.Candidate;
import design.inherent.re_form.owner.SourceInfo;
import design.inherent.re_form.reference.ReferenceStamp;
import java.util.Map;

/** Complete, attributable read-only input. Its stamps describe data, never grant authority. */
public sealed interface CapturedGraphicInput<T> permits DraftPreviewInput, AuditionPreviewInput {
  PreviewInputStamp stamp();

  Candidate<T> candidate();

  SourceInfo provenance();

  Map<DocumentId, ReferenceStamp> observedReferences();

  GraphicInputBasis basis();

  DraftPreviewInput<T> base();
}
