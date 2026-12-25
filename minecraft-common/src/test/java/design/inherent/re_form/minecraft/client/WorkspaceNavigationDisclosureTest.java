package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.definition.DocumentId;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class WorkspaceNavigationDisclosureTest {
  private WorkspaceNavigation.Entry entry(
      String id, WorkspaceNavigation.Entry parent, boolean searchOnly, Runnable select) {
    var key =
        new WorkspaceNavigation.Key(
            WorkspaceNavigation.Kind.DESTINATION,
            DocumentId.parse("example:" + id),
            Optional.empty());
    return new WorkspaceNavigation.Entry(
        key,
        Optional.ofNullable(parent).map(WorkspaceNavigation.Entry::key),
        Component.literal(id),
        Component.empty(),
        select,
        searchOnly,
        id);
  }

  private Map<WorkspaceNavigation.Key, WorkspaceNavigation.Entry> entries(
      WorkspaceNavigation.Entry... declared) {
    var entries = new LinkedHashMap<WorkspaceNavigation.Key, WorkspaceNavigation.Entry>();
    for (var entry : declared) entries.put(entry.key(), entry);
    return entries;
  }

  @Test
  void searchOnlyChildrenDoNotTurnAnOrdinaryDestinationIntoAnEmptyExpander() {
    var calls = new int[1];
    var parent = entry("viewer", null, false, () -> calls[0]++);
    var hidden = entry("search_target", parent, true, () -> {});
    var declared = entries(parent, hidden);
    assertFalse(
        WorkspaceNavigation.visibleChildren(declared, Set.of(), false).containsKey(parent.key()));
    assertSame(hidden, declared.get(hidden.key()), "The search target remains addressable");
    parent.select().run();
    assertEquals(1, calls[0], "A leaf still selects its original destination");
  }

  @Test
  void ordinaryDisclosureAndTraversalContainOnlyVisibleChildrenInAuthoredOrder() {
    var parent = entry("host", null, false, null);
    var first = entry("first", parent, false, () -> {});
    var hidden = entry("hidden", parent, true, () -> {});
    var last = entry("last", parent, false, () -> {});
    var visible =
        WorkspaceNavigation.visibleChildren(entries(parent, first, hidden, last), Set.of(), false);
    assertEquals(List.of(first, last), visible.get(parent.key()));
    assertFalse(visible.containsKey(hidden.key()));
  }

  @Test
  void searchDisclosuresUseMatchedChildrenIncludingSearchOnlyTargets() {
    var parent = entry("host", null, false, null);
    var ordinary = entry("ordinary", parent, false, () -> {});
    var hidden = entry("search_target", parent, true, () -> {});
    var declared = entries(parent, ordinary, hidden);
    assertEquals(
        List.of(hidden),
        WorkspaceNavigation.visibleChildren(declared, Set.of(parent.key(), hidden.key()), true)
            .get(parent.key()));
    assertFalse(
        WorkspaceNavigation.visibleChildren(declared, Set.of(parent.key()), true)
            .containsKey(parent.key()),
        "A matching parent alone has no empty disclosure");
  }
}
