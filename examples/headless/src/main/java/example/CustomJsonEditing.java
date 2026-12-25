package example;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.FieldKey;
import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.definition.RecordType;
import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.edit.DraftEdit;
import design.inherent.re_form.edit.DraftLimits;
import design.inherent.re_form.edit.DraftNode;
import design.inherent.re_form.edit.EditSession;
import design.inherent.re_form.serialization.JsonLimits;
import design.inherent.re_form.value.ValueShape;
import design.inherent.re_form.value.ValueType;
import design.inherent.re_form.value.ValueTypes;
import java.util.UUID;

/** Exact JSON input for a declared custom value through the packaged draft/history API. */
final class CustomJsonEditing {
  record Payload(String label, int count) {}

  static void verify() {
    var label = FieldKey.of("label", ValueTypes.text(32));
    var count = FieldKey.of("count", ValueTypes.integer(0, 8));
    var record =
        RecordType.<Payload>builder(v -> new Payload(v.get(label), v.get(count)))
            .field(label, Payload::label)
            .field(count, Payload::count)
            .build();
    var custom =
        ValueType.of(
            record.codec(), new ValueShape.Custom("example:payload_json"), record.snapshotPolicy());
    var initial = new Payload("original", 1);
    var definition = Schema.of(DocumentId.parse("example:custom_json"), 1, custom, () -> initial);
    try (var session =
        new EditSession<>(
            definition,
            UUID.randomUUID(),
            "original",
            initial,
            new JsonLimits(8192, 32, 1024, 512, 64, 1024),
            DraftLimits.CONFIGURATION)) {
      var group = session.beginGroup(FieldPath.ROOT);
      session.execute(
          new DraftEdit(
              session.snapshot().target(FieldPath.ROOT).typing(), new DraftEdit.SetCustomJson("{")),
          group);
      if (session.snapshot().inspect().candidate().isPresent()
          || !((DraftNode.Opaque) session.snapshot().draft().root()).json().equals("{"))
        throw new AssertionError("Invalid custom input was lost or treated as accepted");
      String raw = "{\r\n\"label\":\"edited\",\"count\":3\r\n}";
      session.execute(
          new DraftEdit(
              session.snapshot().target(FieldPath.ROOT).typing(), new DraftEdit.SetCustomJson(raw)),
          group);
      if (!session
              .snapshot()
              .inspect()
              .candidate()
              .orElseThrow()
              .value()
              .equals(new Payload("edited", 3))
          || !((DraftNode.Opaque) session.snapshot().draft().root()).json().equals(raw))
        throw new AssertionError("The original codec or exact line endings changed");
      if (!session.undo() || session.dirty() || session.undo() || !session.redo())
        throw new AssertionError("One typing group did not retain one original Undo/Redo boundary");
      if (!((DraftNode.Opaque) session.snapshot().draft().root()).json().equals(raw))
        throw new AssertionError("Redo changed the exact custom JSON draft");
    }
  }

  private CustomJsonEditing() {}
}
