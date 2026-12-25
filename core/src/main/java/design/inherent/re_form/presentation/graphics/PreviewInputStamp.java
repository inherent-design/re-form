package design.inherent.re_form.presentation.graphics;

import design.inherent.re_form.edit.DraftRevision;
import java.util.Objects;

/** Native input can change without advancing the actor's accepted draft revision. */
public record PreviewInputStamp(DraftRevision draft, long nativeInputEpoch) {
  public PreviewInputStamp {
    Objects.requireNonNull(draft);
    if (nativeInputEpoch < 0) throw new IllegalArgumentException("Negative native input epoch");
  }
}
