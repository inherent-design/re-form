package design.inherent.re_form.presentation.ui;

import design.inherent.re_form.edit.DraftNode;
import design.inherent.re_form.edit.DraftRevision;
import design.inherent.re_form.edit.DraftTarget;
import design.inherent.re_form.edit.DraftTree;
import design.inherent.re_form.validation.ValidationReport;
import java.util.Objects;
import java.util.Optional;

/** Owned current field data, not an independent draft, writer, or portable authorization. */
public record FieldState<V>(
    DraftRevision revision,
    DraftTarget target,
    DraftNode draft,
    Optional<V> value,
    DraftTree.InputState parse,
    ValidationReport validation,
    Optional<FieldFrontend.Input> input,
    boolean active,
    boolean changed,
    UiAvailability editing,
    UiAvailability submission,
    int encodedValueBytes,
    Optional<Throwable> observationFailure) {
  public FieldState {
    Objects.requireNonNull(revision);
    Objects.requireNonNull(target);
    Objects.requireNonNull(draft);
    Objects.requireNonNull(value);
    Objects.requireNonNull(parse);
    Objects.requireNonNull(validation);
    Objects.requireNonNull(input);
    Objects.requireNonNull(editing);
    Objects.requireNonNull(submission);
    Objects.requireNonNull(observationFailure);
    if (encodedValueBytes < 0)
      throw new IllegalArgumentException("Invalid field payload measurement");
  }
}
