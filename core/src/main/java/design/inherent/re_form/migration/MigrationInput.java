package design.inherent.re_form.migration;

import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.edit.Candidate;
import design.inherent.re_form.edit.DraftTree;

/** A completely validated historical value and its authored draft; not source authority. */
public final class MigrationInput<A> {
  private final Candidate<A> candidate;

  private MigrationInput(Candidate<A> candidate) {
    this.candidate = candidate;
  }

  static <A> MigrationInput<A> of(Candidate<A> candidate) {
    return new MigrationInput<>(candidate);
  }

  public Schema<A> schema() {
    return candidate.schema();
  }

  public A value() {
    return candidate.value();
  }

  public DraftTree draft() {
    return candidate.draft();
  }
}
