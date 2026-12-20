package design.inherent.reform.minecraft.client;

import design.inherent.reform.presentation.FormGeometry;
import design.inherent.reform.presentation.UiLayout;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;

/** Native horizontal text reflow without changing the caret, selection or draft. */
final class ControlSizing {
  // Native views may retain a widget through reflow. Assigned bounds are not its intrinsic offer.
  // Values do not retain keys; abandoned widgets and their measurements can be collected together.
  private static final Map<AbstractWidget, FormGeometry.Size> PREFERRED = new WeakHashMap<>();

  private record Minimum(int width, int captionPadding) {}

  private static final Map<AbstractWidget, Minimum> MINIMUM = new WeakHashMap<>();

  static FormGeometry.Size preferred(AbstractWidget widget) {
    return PREFERRED.computeIfAbsent(
        widget, key -> new FormGeometry.Size(key.getWidth(), key.getHeight()));
  }

  static void offer(AbstractWidget widget, int width, int height) {
    PREFERRED.put(widget, new FormGeometry.Size(width, height));
    MINIMUM.remove(widget);
  }

  static void flexible(
      AbstractWidget widget, int width, int height, int minimum, int captionPadding) {
    if (minimum < 1 || captionPadding < -1)
      throw new IllegalArgumentException("Invalid native control minimum");
    PREFERRED.put(widget, new FormGeometry.Size(Math.max(width, minimum), height));
    MINIMUM.put(widget, new Minimum(minimum, captionPadding));
  }

  static boolean flexible(AbstractWidget widget) {
    return MINIMUM.containsKey(widget);
  }

  static int minimum(AbstractWidget widget, net.minecraft.client.gui.Font font) {
    var declared = MINIMUM.get(widget);
    if (declared == null) return preferred(widget).width();
    return declared.captionPadding() < 0
        ? declared.width()
        : Math.max(
            declared.width(),
            Math.addExact(font.width(widget.getMessage()), declared.captionPadding()));
  }

  /** Fit one complete line without mutating intrinsic offers or reducing any readable minimum. */
  static Optional<List<FormGeometry.Size>> fit(
      List<FormGeometry.Size> preferred, List<Integer> minima, int width, int gap) {
    var readable = readable(preferred, minima);
    if (width < 1 || gap < 0) throw new IllegalArgumentException("Invalid control space");
    long minimum = (long) gap * Math.max(0, minima.size() - 1);
    for (int value : minima) minimum += value;
    if (minimum > width) return Optional.empty();
    if (width > UiLayout.LIMIT
        || gap > 1024
        || readable.stream().anyMatch(size -> size.width() > UiLayout.LIMIT))
      return Optional.empty();
    var offers = new ArrayList<UiLayout.Offer>();
    for (int index = 0; index < readable.size(); index++) {
      int desired = readable.get(index).width();
      offers.add(new UiLayout.Offer(minima.get(index), desired, desired, 0, 1));
    }
    var allocation = UiLayout.row(new UiLayout.Row(gap, gap), offers, width);
    if (allocation.stacked()) return Optional.empty();
    var sizes = new ArrayList<FormGeometry.Size>();
    for (int index = 0; index < preferred.size(); index++)
      sizes.add(
          new FormGeometry.Size(allocation.widths().get(index), preferred.get(index).height()));
    return Optional.of(List.copyOf(sizes));
  }

  static List<FormGeometry.Size> readable(List<FormGeometry.Size> preferred, List<Integer> minima) {
    if (preferred.size() != minima.size())
      throw new IllegalArgumentException("Each control needs its original minimum");
    var sizes = new ArrayList<FormGeometry.Size>();
    for (int index = 0; index < preferred.size(); index++) {
      int minimum = minima.get(index);
      if (minimum < 1) throw new IllegalArgumentException("Invalid control minimum");
      int desired = Math.max(minimum, preferred.get(index).width());
      sizes.add(new FormGeometry.Size(desired, preferred.get(index).height()));
    }
    return List.copyOf(sizes);
  }

  static java.util.Set<AbstractWidget> nativeTree(AbstractWidget root) {
    var seen =
        java.util.Collections.newSetFromMap(
            new java.util.IdentityHashMap<
                net.minecraft.client.gui.components.events.GuiEventListener, Boolean>());
    var widgets =
        java.util.Collections.newSetFromMap(
            new java.util.IdentityHashMap<AbstractWidget, Boolean>());
    var pending =
        new java.util.ArrayDeque<net.minecraft.client.gui.components.events.GuiEventListener>();
    pending.push(root);
    while (!pending.isEmpty()) {
      var entry = pending.pop();
      if (!seen.add(entry) || seen.size() > 64)
        throw new IllegalArgumentException(
            "A custom field control needs a bounded nonshared native tree");
      if (entry instanceof AbstractWidget widget) widgets.add(widget);
      if (entry instanceof net.minecraft.client.gui.components.events.ContainerEventHandler group)
        for (var child : group.children()) pending.push(child);
    }
    return widgets;
  }

  static void custom(AbstractWidget root, java.util.Collection<AbstractWidget> tree) {
    var style = (NativeControlStyle) root;
    style.reform$controlGeometry(
        tree == null ? null : new NativeControlStyle.ControlGeometry(java.util.List.copyOf(tree)));
    style.reform$controlGeometryFailure(null);
  }

  static void own(AbstractWidget widget, Object owner) {
    var style = (NativeControlStyle) widget;
    if (style.reform$controlOwner() != null && style.reform$controlOwner() != owner)
      throw new IllegalArgumentException(
          "A native control belongs to another field or retired binding");
    style.reform$controlOwner(owner);
  }

  static void protect(AbstractWidget widget) {
    if (widget instanceof NativeControlStyle style && style.reform$controlOwner() == null)
      style.reform$controlOwner(new Object());
  }

  /** Called after actual placement and before dispatch; healthy placement allocates no tree. */
  static RuntimeException geometryFailure(AbstractWidget root, boolean checkTree) {
    if (!(root instanceof NativeControlStyle style)) return null;
    var geometry = style.reform$controlGeometry();
    if (geometry == null) return null;
    if (style.reform$controlGeometryFailure() != null) return style.reform$controlGeometryFailure();
    try {
      if (root.getWidth() < 1 || root.getHeight() < 1)
        throw new IllegalArgumentException("The custom control has no usable native bounds");
      if (checkTree) {
        var current = nativeTree(root);
        if (current.size() != geometry.tree().size() || !current.containsAll(geometry.tree()))
          throw new IllegalArgumentException("The custom control changed its admitted native tree");
      }
      for (var child : geometry.tree()) {
        if (child == root) continue;
        if (child.getWidth() < 1
            || child.getHeight() < 1
            || child.getX() < root.getX()
            || child.getY() < root.getY()
            || (long) child.getX() + child.getWidth() > (long) root.getX() + root.getWidth()
            || (long) child.getY() + child.getHeight() > (long) root.getY() + root.getHeight())
          throw new IllegalArgumentException(
              "A custom control's native child must fit its measured root");
      }
      return null;
    } catch (RuntimeException failed) {
      style.reform$controlGeometryFailure(failed);
      root.active = false;
      root.visible = false;
      return failed;
    }
  }

  static void resize(AbstractWidget widget, int width) {
    preferred(widget);
    if (widget.getWidth() == width) return;
    widget.setWidth(width);
    if (widget instanceof NativeMultilineAccess multiline) multiline.reform$resized();
    if (widget instanceof ControlledTextInput controlled) controlled.synchronizeViewport();
    else if (widget instanceof EditBox input) {
      int cursor = input.getCursorPosition();
      int selection = input instanceof FormEditBox form ? form.selection() : cursor;
      input.setCursorPosition(0);
      input.setCursorPosition(cursor);
      input.setHighlightPos(selection);
    }
  }

  private ControlSizing() {}
}
