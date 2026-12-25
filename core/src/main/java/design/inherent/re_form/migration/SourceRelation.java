package design.inherent.re_form.migration;

/** Exact current source relation to verified recovery bytes, independent of claimed phase. */
public enum SourceRelation {
  ORIGINAL,
  TARGET,
  OTHER,
  MISSING,
  UNAVAILABLE
}
