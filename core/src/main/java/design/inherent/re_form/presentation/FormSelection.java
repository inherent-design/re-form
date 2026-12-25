package design.inherent.re_form.presentation;

import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.edit.DraftTypes;
import design.inherent.re_form.value.ValueType;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Presentation membership in one original form; selection grants no source or edit authority. */
public sealed interface FormSelection {
  int MAXIMUM_FIELDS = 128;

  record All() implements FormSelection {}

  record Subtree(FieldPath path) implements FormSelection {
    public Subtree {
      Objects.requireNonNull(path);
    }
  }

  record Section(FormTarget.Section target) implements FormSelection {
    public Section {
      Objects.requireNonNull(target);
    }
  }

  /** Exact field anchors, including their original descendants, displayed in authored order. */
  record Fields(List<FieldPath> paths) implements FormSelection {
    public Fields {
      paths = List.copyOf(paths);
      if (paths.isEmpty()
          || paths.size() > MAXIMUM_FIELDS
          || new HashSet<>(paths).size() != paths.size()
          || paths.contains(FieldPath.ROOT))
        throw new IllegalArgumentException("Select one to 128 distinct non-root fields");
      for (var path : paths)
        for (var other : paths)
          if (!path.equals(other) && path.startsWith(other))
            throw new IllegalArgumentException("Selected field anchors must not overlap");
    }
  }

  default List<FieldPath> roots(FormPresentation presentation) {
    Objects.requireNonNull(presentation);
    return switch (this) {
      case All ignored -> List.of(FieldPath.ROOT);
      case Subtree subtree -> List.of(subtree.path());
      case Fields fields -> fields.paths();
      case Section section -> sectionFields(presentation, section.target());
    };
  }

  static List<FieldPath> sectionFields(FormPresentation presentation, FormTarget.Section target) {
    if (target.id().startsWith("group:"))
      return presentation.layout().groups().stream()
          .filter(group -> target.id().equals("group:" + group.id()))
          .findFirst()
          .orElseThrow(() -> new IllegalArgumentException("Unknown form section"))
          .fields();
    var range =
        presentation.ranges().stream()
            .filter(value -> target.id().equals("range:" + value.id()))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("Unknown form section"));
    return List.of(range.minimum(), range.maximum());
  }

  default void validate(ValueType<?> type, FormPresentation presentation) {
    for (var path : roots(presentation)) DraftTypes.declaredAt(type, path);
  }

  default Optional<FormTarget> focus() {
    return switch (this) {
      case Subtree subtree -> Optional.of(new FormTarget.Field(subtree.path()));
      case Section section -> Optional.of(section.target());
      default -> Optional.empty();
    };
  }

  default boolean contains(FormPresentation presentation, FieldPath path) {
    return roots(presentation).stream().anyMatch(path::startsWith);
  }

  default boolean contains(FormPresentation presentation, FormTarget target) {
    return contains(List.of(this), presentation, target);
  }

  /** Navigation and body use the same normalized selection for one owner/content box. */
  static boolean contains(
      List<FormSelection> selections, FormPresentation presentation, FormTarget target) {
    var roots = normalizedRoots(selections, presentation);
    if (target instanceof FormTarget.Field field)
      return roots.stream().anyMatch(field.path()::startsWith);
    var section = (FormTarget.Section) target;
    var members = sectionFields(presentation, section);
    var bare = bareSubtree(selections, roots);
    if (bare.isPresent()
        && members.stream()
            .anyMatch(
                path -> path.equals(bare.orElseThrow()) || !path.startsWith(bare.orElseThrow())))
      return false;
    return section.id().startsWith("range:")
        ? members.stream().allMatch(path -> roots.stream().anyMatch(path::startsWith))
        : members.stream()
            .anyMatch(
                path ->
                    roots.stream()
                        .anyMatch(root -> root.startsWith(path) || path.startsWith(root)));
  }

  private static Optional<FieldPath> bareSubtree(
      List<FormSelection> selections, List<FieldPath> roots) {
    return roots.size() == 1 && selections.stream().allMatch(Subtree.class::isInstance)
        ? Optional.of(roots.getFirst())
        : Optional.empty();
  }

  private static List<FieldPath> normalizedRoots(
      List<FormSelection> selections, FormPresentation presentation) {
    if (selections.isEmpty() || selections.size() > 512)
      throw new IllegalArgumentException("Select one to 512 bounded placements");
    var roots = new ArrayList<FieldPath>();
    for (var selection : selections)
      for (var root : selection.roots(presentation)) {
        if (roots.stream().anyMatch(root::startsWith)) continue;
        roots.removeIf(before -> before.startsWith(root));
        roots.add(root);
      }
    if (roots.size() > 512)
      throw new IllegalArgumentException("Selected page exceeds 512 distinct field anchors");
    return List.copyOf(roots);
  }

  /**
   * Original nodes and inputs survive projection; incomplete boxes cannot acquire missing fields.
   */
  default List<FormComposition.Part> project(FormModel model, FormPresentation presentation) {
    return project(List.of(this), model, presentation);
  }

  /** One owner/page may have aliases; their original physical inputs are projected only once. */
  static List<FormComposition.Part> project(
      List<FormSelection> selections, FormModel model, FormPresentation presentation) {
    for (var selection : selections)
      selection.validate(model.root().type().orElseThrow(), presentation);
    var roots = normalizedRoots(selections, presentation);
    if (roots.contains(FieldPath.ROOT)) return List.of(new FormComposition.Field(model.root()));
    var bare = bareSubtree(selections, roots);
    if (bare.isPresent()) {
      var pending = new java.util.ArrayDeque<FormModel.Node>();
      pending.push(model.root());
      while (!pending.isEmpty()) {
        var node = pending.pop();
        if (node.path().equals(bare.orElseThrow())) return List.of(new FormComposition.Field(node));
        for (var child : node.children().reversed()) pending.push(child);
      }
      return List.of();
    }
    return projectParts(
        roots, FormComposition.resolve(model.root().children(), presentation), presentation);
  }

  private static List<FormComposition.Part> projectParts(
      List<FieldPath> roots, List<FormComposition.Part> parts, FormPresentation presentation) {
    var selected = new ArrayList<FormComposition.Part>();
    for (var part : parts)
      switch (part) {
        case FormComposition.Field field -> {
          if (roots.stream().anyMatch(field.node().path()::startsWith)) selected.add(field);
          else if (roots.stream().anyMatch(root -> root.startsWith(field.node().path())))
            selected.addAll(
                projectParts(
                    roots,
                    FormComposition.resolve(field.node().children(), presentation),
                    presentation));
        }
        case FormComposition.Box box -> {
          var children = projectParts(roots, box.children(), presentation);
          if (!children.isEmpty()) {
            if (box.id().startsWith("range:")
                && FormComposition.fields(children).size()
                    != FormComposition.fields(box.children()).size()) selected.addAll(children);
            else
              selected.add(
                  new FormComposition.Box(
                      box.id(), box.translationKey(), box.label(), box.help(), children));
          }
        }
        case FormComposition.Row row -> {
          var children = projectParts(roots, new ArrayList<>(row.children()), presentation);
          if (!children.isEmpty()
              && children.stream().allMatch(FormComposition.Field.class::isInstance))
            selected.add(
                new FormComposition.Row(
                    row.id(), children.stream().map(FormComposition.Field.class::cast).toList()));
          else selected.addAll(children);
        }
      }
    return List.copyOf(selected);
  }
}
