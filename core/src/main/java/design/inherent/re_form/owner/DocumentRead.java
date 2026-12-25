package design.inherent.re_form.owner;

import design.inherent.re_form.edit.Candidate;
import design.inherent.re_form.edit.DraftTree;
import design.inherent.re_form.validation.ValidationReport;
import java.util.Optional;

/** Immutable owner-source observation. A revision is a baseline, never write authority. */
public interface DocumentRead<T> {
  String revision();

  Optional<DraftTree> draft();

  Optional<Candidate<T>> candidate();

  ValidationReport report();
}
