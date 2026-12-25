package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.presentation.FormGeometry;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class ControlSizingTest {
  private static final List<FormGeometry.Size> ORIGINAL =
      List.of(size(100), size(24), size(24), size(48), size(160), size(20));
  private static final List<Integer> MINIMA = List.of(56, 20, 20, 48, 56, 20);

  private static FormGeometry.Size size(int width) {
    return new FormGeometry.Size(width, 20);
  }

  @Test
  void originalNumericGroupFitsOneUsableLineBeforeFlowing() {
    assertEquals(44, FormGeometry.controls(ORIGINAL, 308, 4, Set.of(1)).height());
    var fitted = ControlSizing.fit(ORIGINAL, MINIMA, 308, 4).orElseThrow();
    var flow = FormGeometry.controls(fitted, 308, 4, Set.of(1));
    assertEquals(20, flow.height());
    assertTrue(flow.placements().stream().allMatch(at -> at.y() == 0));
    for (int index = 0; index < fitted.size(); index++) {
      assertTrue(fitted.get(index).width() >= MINIMA.get(index));
      assertTrue(fitted.get(index).width() <= ORIGINAL.get(index).width());
      assertEquals(20, fitted.get(index).height());
    }
    assertEquals(308, flow.placements().getLast().x() + flow.placements().getLast().width());
    assertEquals(100, ORIGINAL.getFirst().width(), "The original offer remains reusable on return");
  }

  @Test
  void wideRowsKeepTheirOriginalSizesAndExplicitFixedControls() {
    assertEquals(ORIGINAL, ControlSizing.fit(ORIGINAL, MINIMA, 600, 4).orElseThrow());
    var fitted = ControlSizing.fit(ORIGINAL, MINIMA, 308, 4).orElseThrow();
    assertEquals(size(20), fitted.getLast(), "Information is not an implicitly shrinkable input");
    var fixed = List.of(size(160), size(160));
    assertTrue(ControlSizing.fit(fixed, List.of(160, 160), 300, 4).isEmpty());
  }

  @Test
  void impossibleSingleLineRetainsOrdinaryFlowAndJoinedSteppers() {
    assertTrue(ControlSizing.fit(ORIGINAL, MINIMA, 230, 4).isEmpty());
    var flow = FormGeometry.controls(ORIGINAL, 230, 4, Set.of(1));
    assertTrue(flow.height() > 20);
    assertEquals(flow.placements().get(1).y(), flow.placements().get(2).y());
    assertTrue(flow.placements().stream().allMatch(at -> at.x() + at.width() <= 230));
  }

  @Test
  void currentCaptionMinimumIsKeptEvenWhenLongerThanThePreferredOffer() {
    var longCaption = List.of(56, 20, 20, 48, 180, 20);
    var readable = ControlSizing.readable(ORIGINAL, longCaption);
    assertEquals(180, readable.get(4).width());
    var fitted = ControlSizing.fit(ORIGINAL, longCaption, 400, 4).orElseThrow();
    assertEquals(180, fitted.get(4).width());
    assertEquals(20, FormGeometry.controls(fitted, 400, 4).height());
    assertTrue(ControlSizing.fit(ORIGINAL, longCaption, 350, 4).isEmpty());
    assertEquals(160, ORIGINAL.get(4).width());
  }

  @Test
  void everyIntegerWidthRetainsOrderAndMinimaOrAdmitsNoSingleLine() {
    for (int width = 1; width <= 600; width++) {
      var fit = ControlSizing.fit(ORIGINAL, MINIMA, width, 4);
      if (width < 240) {
        assertTrue(fit.isEmpty());
        continue;
      }
      var sizes = fit.orElseThrow();
      var flow = FormGeometry.controls(sizes, width, 4, Set.of(1));
      assertEquals(20, flow.height());
      int previous = -1;
      for (int index = 0; index < sizes.size(); index++) {
        var at = flow.placements().get(index);
        assertTrue(at.x() > previous);
        assertTrue(at.width() >= MINIMA.get(index));
        assertTrue((long) at.x() + at.width() <= width);
        previous = at.x();
      }
    }
  }

  @Test
  void malformedOffersRefuseAndExtremeNativeSpacingKeepsTheExistingFallback() {
    assertThrows(
        IllegalArgumentException.class, () -> ControlSizing.fit(ORIGINAL, List.of(56), 300, 4));
    assertThrows(
        IllegalArgumentException.class,
        () -> ControlSizing.fit(ORIGINAL, List.of(0, 20, 20, 48, 56, 20), 300, 4));
    assertThrows(IllegalArgumentException.class, () -> ControlSizing.fit(ORIGINAL, MINIMA, 0, 4));
    assertThrows(
        IllegalArgumentException.class, () -> ControlSizing.fit(ORIGINAL, MINIMA, 300, -1));
    assertTrue(ControlSizing.fit(ORIGINAL, MINIMA, 300, Integer.MAX_VALUE).isEmpty());
  }
}
