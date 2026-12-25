package design.inherent.re_form.migration;

import design.inherent.re_form.validation.ValidationReport;
import java.util.*;

/**
 * Read-only recovery observation; equal bytes do not prove an earlier native call never entered.
 */
public record MigrationReconciliation<T>(
    MigrationInspection inspection,
    SourceRelation relation,
    Optional<MigrationResumePlan<T>> resumePlan,
    ValidationReport report) {
  public MigrationReconciliation {
    Objects.requireNonNull(inspection);
    Objects.requireNonNull(relation);
    Objects.requireNonNull(resumePlan);
    Objects.requireNonNull(report);
  }
}
