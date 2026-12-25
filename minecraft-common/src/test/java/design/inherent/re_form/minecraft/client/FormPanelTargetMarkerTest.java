package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.presentation.FormGeometry;
import design.inherent.re_form.presentation.ui.UiDisclosure;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

/** Marker geometry uses the real committed rows, independently of a font or renderer. */
class FormPanelTargetMarkerTest {
  private static Object record(String name, Object... args) throws Exception {
    var type = Class.forName(FormPanel.class.getName() + "$" + name);
    var constructor =
        Arrays.stream(type.getDeclaredConstructors())
            .filter(c -> c.getParameterCount() == args.length)
            .findFirst()
            .orElseThrow();
    constructor.setAccessible(true);
    return constructor.newInstance(args);
  }

  @SuppressWarnings("unchecked")
  private static <T> T field(FormPanel panel, String name) throws Exception {
    var field = FormPanel.class.getDeclaredField(name);
    field.setAccessible(true);
    return (T) field.get(panel);
  }

  private static Object component(Object value, String name) throws Exception {
    var method = value.getClass().getDeclaredMethod(name);
    method.setAccessible(true);
    return method.invoke(value);
  }

  private static void place(FormPanel panel, int x, int y, int height) throws Exception {
    var row = FormPanelTargetMarkerTest.<List<?>>field(panel, "rows").getLast();
    FormPanelTargetMarkerTest.<List<Object>>field(panel, "layout")
        .add(record("Layout", row, x, y, height, 150, 70, 0, 10, false));
  }

  @SuppressWarnings("unchecked")
  private static List<Object> markers(FormPanel panel) throws Exception {
    var method = FormPanel.class.getDeclaredMethod("targetMarkers");
    method.setAccessible(true);
    return (List<Object>) method.invoke(panel);
  }

  @Test
  void markerCoversTheWholeEntryAndItsGapsWithoutMovingContent() throws Exception {
    var panel = new FormPanel(null, 20, 30, 200, 100, false);
    panel.entry(
        "original", () -> panel.anchorRow("label", Component.literal("Label"), Component.empty()));
    place(panel, 8, 10, 10);
    panel.entry(
        "original", () -> panel.anchorRow("help", Component.empty(), Component.literal("Help")));
    place(panel, 8, 24, 30);
    panel.anchorRow("other", Component.literal("Other entry"), Component.empty());
    place(panel, 8, 60, 20);
    assertTrue(markers(panel).isEmpty());
    panel.highlight("original");
    assertEquals(1, markers(panel).size());
    var bounds = (FormGeometry.Placement) component(markers(panel).getFirst(), "bounds");
    assertEquals(new FormGeometry.Placement(4, 10, 2, 44), bounds);
    assertTrue(bounds.x() > 0, "Inset from the containing outline");
    assertNull(panel.getFocused(), "Painting a marker does not change native focus");
    panel.highlight("other");
    assertEquals(
        new FormGeometry.Placement(4, 60, 2, 20), component(markers(panel).getFirst(), "bounds"));
  }

  @Test
  void sectionMarkerCoversItsHeadingRatherThanEveryDescendant() throws Exception {
    var panel = new FormPanel(null, 0, 0, 200, 100, false);
    panel.beginGroup("section", Component.literal("Section"));
    place(panel, 8, 5, 20);
    panel.anchorRow("child", Component.literal("Child"), Component.empty());
    place(panel, 16, 30, 40);
    panel.highlight("section");
    assertEquals(
        new FormGeometry.Placement(4, 5, 2, 20), component(markers(panel).getFirst(), "bounds"));
  }

  @Test
  void updatingFeedbackRetainsItsOriginalEntryIdentity() throws Exception {
    var panel = new FormPanel(null, 0, 0, 200, 100, false);
    panel.entry("field", () -> panel.anchorRow("feedback", Component.empty(), Component.empty()));
    panel.summary("feedback", Component.literal("Invalid value"));
    place(panel, 8, 40, 20);
    panel.highlight("field");
    assertEquals(
        new FormGeometry.Placement(4, 40, 2, 20), component(markers(panel).getFirst(), "bounds"));
  }

  @Test
  void aWithdrawnClipWithholdsItsMarker() throws Exception {
    var panel = new FormPanel(null, 0, 0, 200, 100, false);
    panel.anchorRow("field", Component.literal("Original label"), Component.empty());
    place(panel, 8, 40, 20);
    var layout = FormPanelTargetMarkerTest.<List<Object>>field(panel, "layout").getFirst();
    var clip = record("ClipState", java.util.Optional.empty(), UiDisclosure.OPEN);
    FormPanelTargetMarkerTest.<java.util.Map<Object, Object>>field(panel, "paintClips")
        .put(layout, clip);
    panel.highlight("field");
    assertTrue(markers(panel).isEmpty());
  }

  @Test
  void withdrawnRowsDoNotRetainASelectionMarker() throws Exception {
    var panel = new FormPanel(null, 0, 0, 200, 100, false);
    panel.disclosure(
        "private",
        UiDisclosure.capture(
            () -> {
              throw new design.inherent.re_form.owner.PolicyRefusal("test.withdrawn", "Withdrawn");
            }),
        8);
    panel.anchorRow("private", Component.literal("Private"), Component.empty());
    place(panel, 0, 5, 20);
    panel.highlight("private");
    assertTrue(markers(panel).isEmpty());
  }
}
