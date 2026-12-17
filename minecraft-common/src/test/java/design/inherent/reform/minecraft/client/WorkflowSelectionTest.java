package design.inherent.reform.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.reform.definition.DocumentId;
import design.inherent.reform.definition.FieldPath;
import design.inherent.reform.presentation.FormSelection;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class WorkflowSelectionTest {
  private static final DocumentId OWNER = DocumentId.parse("test:owner");

  private static ClientWorkflowLayout.Placement placement(String id, String field) {
    return new ClientWorkflowLayout.Placement(
        DocumentId.parse("test:" + id),
        OWNER,
        Component.literal(id),
        new FormSelection.Subtree(FieldPath.ROOT.field(field)));
  }

  @Test
  void unboxedAliasesCannotReturnAfterAnotherContentBoxAndMountOneInputTwice() {
    var box =
        new ClientWorkflowLayout.Section(
            DocumentId.parse("test:box"),
            Component.literal("Box"),
            Component.empty(),
            Component.empty());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new ClientWorkflowLayout(
                List.of(
                    new ClientWorkflowLayout.Group(
                        Component.literal("Page"),
                        List.of(
                            placement("first", "b"),
                            placement("middle", "a").inSection(box),
                            placement("last", "b")),
                        List.of())),
                List.of()));
  }

  @Test
  void adjacentAliasesRetainTheirDistinctDestinationsForOnePhysicalProjection() {
    var first = placement("first", "b");
    var second = placement("second", "b");
    var layout =
        new ClientWorkflowLayout(
            List.of(
                new ClientWorkflowLayout.Group(
                    Component.literal("Page"), List.of(first, second), List.of())),
            List.of());
    assertEquals(2, layout.groups().getFirst().placements().size());
    assertNotEquals(first.id(), second.id());
    assertEquals(first.selection(), second.selection());
  }
}
