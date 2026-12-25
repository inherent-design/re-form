package example.re_form.platform;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.FieldKey;
import design.inherent.re_form.definition.RecordTypes;
import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.value.ValueType;
import design.inherent.re_form.value.ValueTypes;

/** Ordinary typed consumer data, independent of game/client/loader classes. */
public final class PlatformData {
  public record Values(int distance, String label) {}

  public static Schema<Values> definition(String name) {
    return definition(name, ValueTypes.integer(1, 64));
  }

  public static Schema<Values> definition(String name, ValueType<Integer> distanceType) {
    return Schema.of(
        DocumentId.parse("re_form_platform_example:" + name),
        1,
        RecordTypes.record(Values.class)
            .field("distance", FieldKey.of("distance", distanceType))
            .field("label", FieldKey.of("label", ValueTypes.text(64)))
            .build(),
        () -> new Values(7, "platform"));
  }

  private PlatformData() {}
}
