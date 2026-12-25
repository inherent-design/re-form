package example.re_form;

import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.value.ValueTypes;

/** Neutral data and validation; this class imports no Minecraft or loader types. */
public final class ExampleSchema {
  public record Preferences(boolean enabled, int distance, String label) {}

  public static final Schema<Preferences> PREFERENCES =
      Schema.record("re_form_example:preferences", Preferences.class)
          .schemaVersion(1)
          .defaults(new Preferences(true, 64, "Example"))
          .field("distance", ValueTypes.integer(1, 512))
          .field("label", ValueTypes.text(128))
          .build();

  private ExampleSchema() {}
}
