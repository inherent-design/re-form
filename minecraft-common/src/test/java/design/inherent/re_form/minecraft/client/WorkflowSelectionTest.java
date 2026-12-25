package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.presentation.FormSelection;
import design.inherent.re_form.presentation.FormTarget;
import java.util.List;
import java.util.Optional;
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
  void anchorLinksPublishTheDeclaredPlacementWhileKeepingActualChildDestinations() {
    var field = placement("fresh", "freshObjects");
    var destination =
        new WorkspaceNavigation.Key(
            WorkspaceNavigation.Kind.DESTINATION, field.id(), Optional.empty());
    assertEquals(
        destination, ClientEditingWorkflow.destinationKey(field, field.selection().focus()));
    var child = new FormTarget.Field(FieldPath.ROOT.field("freshObjects").field("child"));
    assertEquals(
        WorkspaceNavigation.Key.form(field.id(), child),
        ClientEditingWorkflow.destinationKey(field, Optional.of(child)));
    var section = new FormTarget.Section("group:selection");
    var grouped =
        new ClientWorkflowLayout.Placement(
            field.id(), OWNER, Component.literal("Group"), new FormSelection.Section(section));
    assertEquals(destination, ClientEditingWorkflow.destinationKey(grouped, Optional.of(section)));
    var all =
        new ClientWorkflowLayout.Placement(
            field.id(), OWNER, Component.literal("All"), new FormSelection.All());
    assertEquals(
        destination,
        ClientEditingWorkflow.destinationKey(
            all, Optional.of(new FormTarget.Field(FieldPath.ROOT))));
    var fields =
        new ClientWorkflowLayout.Placement(
            field.id(),
            OWNER,
            Component.literal("Fields"),
            new FormSelection.Fields(List.of(FieldPath.ROOT.field("freshObjects"))));
    var leaf = new FormTarget.Field(FieldPath.ROOT.field("freshObjects"));
    assertEquals(
        WorkspaceNavigation.Key.form(field.id(), leaf),
        ClientEditingWorkflow.destinationKey(fields, Optional.of(leaf)));
  }

  @Test
  void directPagesResolveOriginalAliasesAndKeepSiblingContentAndActionsSeparate() {
    var appearance = placement("appearance", "models");
    var fresh = placement("fresh", "freshObjects");
    var appearancePage =
        new ClientWorkflowLayout.Group(
                List.of(
                    new ClientWorkflowLayout.Category(
                        DocumentId.parse("test:appearance_page"),
                        Component.literal("Appearance"),
                        Component.empty())),
                List.of(appearance),
                List.of())
            .withNavigation(ClientWorkflowLayout.GroupNavigation.PAGE);
    var freshPage =
        new ClientWorkflowLayout.Group(
                Component.literal("Fresh Objects"), List.of(fresh), List.of())
            .withNavigation(ClientWorkflowLayout.GroupNavigation.PAGE);
    var profiles =
        new ClientWorkflowLayout.Group(Component.literal("Profiles"), List.of(), List.of());
    var layout = new ClientWorkflowLayout(List.of(appearancePage, freshPage, profiles), List.of());

    assertEquals(layout.pageKey(0), layout.placementKey(appearance));
    assertEquals(layout.pageKey(1), layout.placementKey(fresh));
    assertEquals(
        layout.pageKey(1),
        ClientEditingWorkflow.destinationKey(layout, fresh, fresh.selection().focus()));
    assertEquals(
        List.of(appearancePage), layout.selectedGroups(layout.pageKey(0), appearancePage.path()));
    assertEquals(List.of(freshPage), layout.selectedGroups(layout.pageKey(1), List.of()));
    assertEquals(List.of(profiles), layout.selectedGroups(layout.pageKey(2), List.of()));

    var child = new FormTarget.Field(FieldPath.ROOT.field("models").field("choice"));
    var key = ClientEditingWorkflow.destinationKey(layout, appearance, Optional.of(child));
    assertEquals(WorkspaceNavigation.Key.form(appearance.id(), child), key);
    assertEquals(List.of(appearancePage), layout.selectedGroups(key, appearancePage.path()));
    assertEquals(
        appearance.id(),
        ClientEditingWorkflow.destinationKey(appearance, Optional.empty()).placement(),
        "Grouped/default placement identities remain unchanged");
  }

  @Test
  void aPageCannotAlsoAggregateDescendantGroups() {
    var category =
        new ClientWorkflowLayout.Category(
            DocumentId.parse("test:page"), Component.literal("Page"), Component.empty());
    var child =
        new ClientWorkflowLayout.Category(
            DocumentId.parse("test:child"), Component.literal("Child"), Component.empty());
    var parent = new ClientWorkflowLayout.Group(List.of(category), List.of(), List.of());
    var nested = new ClientWorkflowLayout.Group(List.of(category, child), List.of(), List.of());
    var grouped = new ClientWorkflowLayout(List.of(parent, nested), List.of());
    assertEquals(
        List.of(parent, nested), grouped.selectedGroups(grouped.pageKey(0), parent.path()));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new ClientWorkflowLayout(
                List.of(parent.withNavigation(ClientWorkflowLayout.GroupNavigation.PAGE), nested),
                List.of()));
  }

  @Test
  void generatedGroupKeysCannotCollideWithDeclaredCategories() {
    var implicit =
        new ClientWorkflowLayout.Group(Component.literal("Appearance"), List.of(), List.of())
            .withNavigation(ClientWorkflowLayout.GroupNavigation.PAGE);
    var collision =
        new ClientWorkflowLayout.Category(
            DocumentId.parse("re_form:workflow_group/0"),
            Component.literal("Fresh Objects"),
            Component.empty());
    var child =
        new ClientWorkflowLayout.Category(
            DocumentId.parse("test:child"), Component.literal("Child"), Component.empty());
    for (var path : List.of(List.of(collision), List.of(collision, child)))
      assertThrows(
          IllegalArgumentException.class,
          () ->
              new ClientWorkflowLayout(
                  List.of(implicit, new ClientWorkflowLayout.Group(path, List.of(), List.of())),
                  List.of()),
          "A generated page and a declared category cannot resolve to one navigation key");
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
