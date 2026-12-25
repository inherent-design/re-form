package design.inherent.re_form.presentation.ui;

import design.inherent.re_form.validation.ValidationReport;
import java.util.Objects;

/**
 * A failed presentation callback, retaining the original cause without changing observation data.
 */
public record UiEvaluationFailure(ValidationReport report, Throwable cause) {
  public UiEvaluationFailure {
    Objects.requireNonNull(report);
    Objects.requireNonNull(cause);
    if (report.valid()) throw new IllegalArgumentException("An evaluation failure needs a report");
  }
}
