package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.edit.DraftNode;
import design.inherent.re_form.presentation.FormModel;
import design.inherent.re_form.value.ValueType;
import design.inherent.re_form.value.ValueTypes;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

class NativeFieldInputTest {
  private static FormModel.Node field(ValueType<?> type, DraftNode input) {
    return new FormModel.Node(
        FieldPath.ROOT.field("switch"),
        FormModel.Role.FIELD,
        "switch",
        Optional.of(type),
        input,
        List.of());
  }

  @Test
  void inheritedBooleanAndExplicitOverridesUseTheSameNativeFieldDomain() {
    for (boolean fallback : List.of(false, true)) {
      var type = ValueTypes.defaultedField(ValueTypes.bool(), fallback);
      var inherited =
          new DraftNode.Defaulted(false, new DraftNode.Scalar("invalid retained input"));
      assertTrue(SettingsView.nativeBorrowSupported(field(type, inherited)));
      assertEquals(
          Optional.of("default"), SettingsView.defaultedBooleanChoice(type.shape(), inherited));
      for (String choice : List.of("false", "true")) {
        var explicit = new DraftNode.Defaulted(true, new DraftNode.Scalar(choice));
        assertTrue(SettingsView.nativeBorrowSupported(field(type, explicit)));
        assertEquals(
            Optional.of(choice), SettingsView.defaultedBooleanChoice(type.shape(), explicit));
      }
    }
  }

  @Test
  void invalidActiveOverridesAndOtherStructuresStillNeedTheirOriginalRepairControls() {
    var type = ValueTypes.defaultedField(ValueTypes.bool(), true);
    for (DraftNode input :
        List.of(
            new DraftNode.Defaulted(true, new DraftNode.Scalar("invalid")),
            new DraftNode.Defaulted(true, new DraftNode.Missing()),
            new DraftNode.Scalar("true"),
            new DraftNode.ObjectValue(Map.of()))) {
      assertFalse(SettingsView.nativeBorrowSupported(field(type, input)));
    }
    assertFalse(
        SettingsView.nativeBorrowSupported(
            field(
                ValueTypes.defaultedField(ValueTypes.text(16), "default"),
                new DraftNode.Defaulted(false, new DraftNode.Scalar("text")))));
    assertTrue(
        SettingsView.nativeBorrowSupported(
            field(ValueTypes.bool(), new DraftNode.Scalar("false"))));
    assertFalse(
        SettingsView.nativeBorrowSupported(field(ValueTypes.bool(), new DraftNode.Missing())));
  }
}
