package design.inherent.re_form.presentation;

import static org.junit.jupiter.api.Assertions.*;

import com.mojang.serialization.JsonOps;
import design.inherent.re_form.definition.FieldKey;
import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.definition.RecordType;
import design.inherent.re_form.edit.DraftLimits;
import design.inherent.re_form.edit.DraftTree;
import design.inherent.re_form.serialization.JsonInput;
import design.inherent.re_form.serialization.JsonLimits;
import design.inherent.re_form.value.ValueTypes;
import java.util.List;
import org.junit.jupiter.api.Test;

class FormCompositionTest {
  private record Values(int a, int b, int c, int d) {}

  private static final FieldPath A = FieldPath.ROOT.field("a"),
      B = FieldPath.ROOT.field("b"),
      C = FieldPath.ROOT.field("c"),
      D = FieldPath.ROOT.field("d");
  private static final FieldKey<Integer> KA = FieldKey.of("a", ValueTypes.integer(0, 100)),
      KB = FieldKey.of("b", ValueTypes.integer(0, 100)),
      KC = FieldKey.of("c", ValueTypes.integer(0, 100)),
      KD = FieldKey.of("d", ValueTypes.integer(0, 100));
  private static final RecordType<Values> TYPE =
      RecordType.<Values>builder(v -> new Values(v.get(KA), v.get(KB), v.get(KC), v.get(KD)))
          .field(KA, Values::a)
          .field(KB, Values::b)
          .field(KC, Values::c)
          .field(KD, Values::d)
          .build();

  private static FormLayout.Group group(String id, List<FieldPath> fields) {
    return new FormLayout.Group(id, "fixture." + id, id, "Purpose", fields);
  }

  private static FormModel model() {
    return new FormModel(
        TYPE, DraftTree.from(TYPE, new Values(1, 2, 3, 4), DraftLimits.CONFIGURATION));
  }

  private static FormCatalog catalog() {
    return new FormCatalog(
        List.of(A, B, C, D).stream()
            .map(
                path ->
                    new FormCatalog.Section(
                        path, "fixture." + FormModel.key(path), path.toString(), "Help"))
            .toList());
  }

  private static List<FieldPath> paths(List<FormComposition.Part> flow) {
    return FormComposition.fields(flow).stream().map(FormModel.Node::path).toList();
  }

  @Test
  void selectedFieldsKeepCompleteCustomSectionAndExcludeUnselectedSiblings() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(List.of(), List.of(group("selection", List.of(B, C)))));
    var model = model();
    var flow = new FormSelection.Fields(List.of(C, A, B)).project(model, presentation);
    assertEquals(List.of(A, B, C), paths(flow));
    var box = assertInstanceOf(FormComposition.Box.class, flow.get(1));
    assertEquals("group:selection", box.id());
    assertEquals(List.of(B, C), paths(box.children()));
    assertSame(model.root().children().get(1), FormComposition.fields(box.children()).getFirst());
    assertSame(
        model.root().children().get(2).input(),
        FormComposition.fields(box.children()).get(1).input());
  }

  @Test
  void partialSelectionNeverAcquiresMissingCustomSectionMembers() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(List.of(), List.of(group("selection", List.of(B, C)))));
    var partial = new FormSelection.Fields(List.of(B)).project(model(), presentation);
    var box = assertInstanceOf(FormComposition.Box.class, partial.getFirst());
    assertEquals(List.of(B), paths(box.children()));
    assertNotEquals(List.of(B, C), paths(box.children()));
    assertFalse(new FormSelection.Fields(List.of(B)).contains(presentation, C));
    assertTrue(
        new FormSelection.Fields(List.of(B))
            .contains(presentation, new FormTarget.Section("group:selection")));
  }

  @Test
  void subtreeNavigationCannotAdvertiseAnEnclosingBoxMissingFromItsBody() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(List.of(), List.of(group("selection", List.of(B, C)))));
    var subtree = new FormSelection.Subtree(B);
    assertFalse(subtree.contains(presentation, new FormTarget.Section("group:selection")));
    assertEquals(List.of(B), paths(subtree.project(model(), presentation)));
    assertTrue(
        new FormSelection.Subtree(FieldPath.ROOT)
            .contains(presentation, new FormTarget.Section("group:selection")));
  }

  @Test
  void sectionSelectionAliasesAndSubtreePreserveOriginalIdentityAndOrder() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(List.of(), List.of(group("selection", List.of(C, B)))));
    var model = model();
    var section = new FormSelection.Section(new FormTarget.Section("group:selection"));
    assertEquals(List.of(C, B), paths(section.project(model, presentation)));
    assertEquals(
        List.of(C, B),
        paths(
            FormSelection.project(
                List.of(section, new FormSelection.Subtree(B)), model, presentation)));
    assertSame(
        model.root(),
        ((FormComposition.Field) new FormSelection.All().project(model, presentation).getFirst())
            .node());
    assertSame(
        model.root().children().get(1),
        ((FormComposition.Field)
                new FormSelection.Subtree(B).project(model, presentation).getFirst())
            .node());
    assertEquals(List.of(B), paths(new FormSelection.Subtree(B).project(model, presentation)));
    assertEquals(section.target(), section.focus().orElseThrow());
  }

  @Test
  void completeMembersAcrossPlacementsComposeOnceAndPartialRangesUseOrdinaryFields() {
    var presentation =
        new FormPresentation(
                List.of(new FormPresentation.Range("bounds", "fixture.bounds", "Bounds", "", B, C)))
            .withLayout(new FormLayout(List.of(), List.of(group("selection", List.of(B, C)))));
    var full =
        FormSelection.project(
            List.of(
                new FormSelection.Subtree(B),
                new FormSelection.Subtree(C),
                new FormSelection.Subtree(B)),
            model(),
            presentation);
    assertEquals(List.of(B, C), paths(full));
    assertEquals(
        "range:bounds",
        ((FormComposition.Box) ((FormComposition.Box) full.getFirst()).children().getFirst()).id());
    var partial = new FormSelection.Fields(List.of(B));
    assertEquals(List.of(B), paths(partial.project(model(), presentation)));
    assertFalse(partial.contains(presentation, new FormTarget.Section("range:bounds")));
    var group = (FormComposition.Box) partial.project(model(), presentation).getFirst();
    assertInstanceOf(FormComposition.Field.class, group.children().getFirst());
  }

  @Test
  void fieldAnchorsRetainOriginalStructuredPayloadWithoutSelectingOtherRootFields() {
    record Nested(Values preferences, boolean extra) {}
    var preferences = FieldKey.of("preferences", TYPE);
    var extra = FieldKey.of("extra", ValueTypes.bool());
    var type =
        RecordType.<Nested>builder(v -> new Nested(v.get(preferences), v.get(extra)))
            .field(preferences, Nested::preferences)
            .field(extra, Nested::extra)
            .build();
    var model =
        new FormModel(
            type,
            DraftTree.from(
                type, new Nested(new Values(1, 2, 3, 4), true), DraftLimits.CONFIGURATION));
    var path = FieldPath.ROOT.field("preferences");
    var selection = new FormSelection.Fields(List.of(path));
    var projected =
        (FormComposition.Field) selection.project(model, FormPresentation.EMPTY).getFirst();
    assertSame(model.root().children().getFirst(), projected.node());
    assertEquals(4, projected.node().children().size());
    assertTrue(selection.contains(FormPresentation.EMPTY, path.field("b")));
    assertFalse(selection.contains(FormPresentation.EMPTY, FieldPath.ROOT.field("extra")));
    var nestedLeaf = new FormSelection.Fields(List.of(path.field("b")));
    var leaf = (FormComposition.Field) nestedLeaf.project(model, FormPresentation.EMPTY).getFirst();
    assertSame(model.root().children().getFirst().children().get(1), leaf.node());
  }

  @Test
  void aliasMultiplicityCannotChangeSubtreeWrappersAndUnionSectionsRemainAddressable() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(
                List.of(),
                List.of(group("selection", List.of(B, C)), group("single", List.of(A)))));
    var subtree = new FormSelection.Subtree(B);
    var original = model();
    var single = subtree.project(original, presentation);
    var duplicate = FormSelection.project(List.of(subtree, subtree), original, presentation);
    assertEquals(single, duplicate);
    assertInstanceOf(FormComposition.Field.class, duplicate.getFirst());
    var target = new FormTarget.Section("group:selection");
    assertFalse(FormSelection.contains(List.of(subtree, subtree), presentation, target));
    var combined = List.<FormSelection>of(subtree, new FormSelection.Subtree(C));
    assertTrue(FormSelection.contains(combined, presentation, target));
    assertEquals(
        target.id(),
        ((FormComposition.Box) FormSelection.project(combined, model(), presentation).getFirst())
            .id());
    assertFalse(
        new FormSelection.Subtree(A)
            .contains(presentation, new FormTarget.Section("group:single")));
  }

  @Test
  void everyNonemptyFieldSubsetRetainsOriginalAuthoredOrderAndInputIdentity() {
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(
                List.of(),
                List.of(group("style", List.of(A, D)), group("selection", List.of(C, B)))));
    var original = model();
    var authored =
        FormComposition.fields(FormComposition.resolve(original.root().children(), presentation));
    var declarations = List.of(A, B, C, D);
    for (int mask = 1; mask < 16; mask++) {
      var selected = new java.util.ArrayList<FieldPath>();
      for (int i = 0; i < declarations.size(); i++)
        if ((mask & (1 << i)) != 0) selected.add(declarations.get(i));
      java.util.Collections.reverse(selected); // Declaration order must not become display order.
      var projected =
          FormComposition.fields(
              new FormSelection.Fields(selected).project(original, presentation));
      var expected = authored.stream().filter(node -> selected.contains(node.path())).toList();
      assertEquals(expected.size(), projected.size());
      for (int i = 0; i < expected.size(); i++) assertSame(expected.get(i), projected.get(i));
    }
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new FormSelection.Fields(
                java.util.stream.IntStream.range(0, 129)
                    .mapToObj(i -> FieldPath.ROOT.field("field" + i))
                    .toList()));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            FormSelection.project(
                java.util.Collections.nCopies(513, new FormSelection.Subtree(A)),
                original,
                presentation));
  }

  @Test
  void selectionRefusesUnknownMembersDuplicateAnchorsAndUnknownSections() {
    assertThrows(IllegalArgumentException.class, () -> new FormSelection.Fields(List.of()));
    assertThrows(IllegalArgumentException.class, () -> new FormSelection.Fields(List.of(B, B)));
    assertThrows(
        IllegalArgumentException.class, () -> new FormSelection.Fields(List.of(FieldPath.ROOT)));
    assertThrows(
        IllegalArgumentException.class,
        () -> new FormSelection.Fields(List.of(B, B.field("child"))));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new FormSelection.Fields(List.of(FieldPath.ROOT.field("foreign")))
                .project(model(), FormPresentation.EMPTY));
    assertThrows(
        IllegalArgumentException.class,
        () ->
            new FormSelection.Section(new FormTarget.Section("group:absent"))
                .project(model(), FormPresentation.EMPTY));
    assertThrows(
        IllegalArgumentException.class,
        () -> FormSelection.project(List.of(), model(), FormPresentation.EMPTY));
  }

  @Test
  void bodyAndCatalogShareAuthoredGroupRowOrderWithoutChangingCompressedCodec() {
    var value = new Values(1, 2, 3, 4);
    var encoded = TYPE.codec().encodeStart(JsonOps.COMPRESSED, value).getOrThrow();
    var catalog = catalog();
    var presentation =
        new FormPresentation(List.of(), FormDependencies.NONE, catalog)
            .withLayout(
                new FormLayout(
                    List.of(new FormLayout.Row("profiles", List.of(B, C))),
                    List.of(group("styling", List.of(A, D)), group("selection", List.of(B, C)))));
    var model = model();
    var flow = FormComposition.resolve(model.root().children(), presentation);
    assertEquals(List.of(A, D, B, C), paths(flow));
    assertEquals("group:styling", ((FormComposition.Box) flow.getFirst()).id());
    assertInstanceOf(
        FormComposition.Row.class, ((FormComposition.Box) flow.get(1)).children().getFirst());
    assertEquals(
        List.of(FieldPath.ROOT, A, D, B, C),
        catalog.snapshot(model, presentation).entries().stream()
            .map(FormCatalog.Entry::path)
            .toList());
    assertEquals(
        List.of(FieldPath.ROOT, A, B, C, D),
        catalog.snapshot(model).entries().stream().map(FormCatalog.Entry::path).toList());
    assertEquals(encoded, TYPE.codec().encodeStart(JsonOps.COMPRESSED, value).getOrThrow());
    assertEquals("[1,2,3,4]", encoded.toString());
    assertThrows(UnsupportedOperationException.class, () -> flow.clear());
  }

  @Test
  void rangeOrderAndPartialActiveCompositionPreserveOnlyActualNodes() {
    var presentation =
        new FormPresentation(
                List.of(
                    new FormPresentation.Range(
                        "limits", "fixture.limits", "Bounds", "Owner validation", C, B)))
            .withLayout(
                new FormLayout(
                    List.of(),
                    List.of(group("styling", List.of(A, D)), group("selection", List.of(B, C)))));
    var siblings = model().root().children();
    var flow = FormComposition.resolve(siblings, presentation);
    assertEquals(List.of(A, D, C, B), paths(flow));
    var box = (FormComposition.Box) flow.get(1);
    assertEquals("range:limits", ((FormComposition.Box) box.children().getFirst()).id());
    var partial =
        FormComposition.resolve(
            siblings.stream().filter(n -> n.path().equals(B)).toList(), presentation);
    assertEquals(List.of(B), paths(partial));
    assertSame(siblings.get(1), FormComposition.fields(partial).getFirst());
    assertThrows(
        IllegalArgumentException.class,
        () ->
            FormComposition.resolve(
                List.of(siblings.getFirst(), siblings.getFirst()), presentation));
  }

  @Test
  void invalidUnknownDraftInputSurvivesPresentationOrdering() throws Exception {
    var draft =
        DraftTree.fromParsed(
            TYPE,
            JsonInput.read(
                "{\"a\":1,\"b\":\"bad\",\"c\":3,\"d\":4,\"extra\":false}",
                new JsonLimits(8192, 32, 1024, 512, 64, 1024)),
            DraftLimits.CONFIGURATION);
    var model = new FormModel(TYPE, draft);
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(List.of(), List.of(group("style", List.of(D, A)))));
    var actual =
        FormComposition.fields(FormComposition.resolve(model.root().children(), presentation));
    assertEquals(
        List.of(D, A, B, C, FieldPath.ROOT.field("extra")),
        actual.stream().map(FormModel.Node::path).toList());
    assertEquals(FormModel.Role.UNKNOWN, actual.getLast().role());
    assertSame(model.root().children().get(1).input(), actual.get(2).input());
    assertSame(model.root().children().getLast().input(), actual.getLast().input());
  }

  @Test
  void typedSectionTargetsShareBodyOrderAndNeverInventFieldPaths() {
    var value = new Values(1, 2, 3, 4);
    var encoded = TYPE.codec().encodeStart(JsonOps.COMPRESSED, value).getOrThrow();
    var presentation =
        FormPresentation.EMPTY.withLayout(
            new FormLayout(
                List.of(new FormLayout.Row("profiles", List.of(B, C))),
                List.of(group("styling", List.of(A, D)), group("selection", List.of(B, C)))));
    var graph = FormComposition.navigation(model(), presentation, List.of(A, B, C, D), 7);
    var styling = new FormTarget.Section("group:styling");
    var selection = new FormTarget.Section("group:selection");
    assertEquals(
        List.of(
            new FormTarget.Field(FieldPath.ROOT),
            styling,
            new FormTarget.Field(A),
            new FormTarget.Field(D),
            selection,
            new FormTarget.Field(B),
            new FormTarget.Field(C)),
        graph.nodes().stream().map(DestinationGraph.Node::id).toList());
    assertEquals(
        List.of(new FormTarget.Field(B), new FormTarget.Field(C)),
        graph.children(selection).stream().map(DestinationGraph.Node::id).toList());
    assertEquals(
        java.util.Optional.of(styling), graph.node(new FormTarget.Field(A)).orElseThrow().parent());
    assertInstanceOf(
        FormComposition.Box.class, graph.node(styling).orElseThrow().target().orElseThrow());
    assertEquals(encoded, TYPE.codec().encodeStart(JsonOps.COMPRESSED, value).getOrThrow());
    assertThrows(
        IllegalArgumentException.class,
        () -> FormComposition.navigation(model(), presentation, List.of(A, B, C, D), 6));
    assertThrows(IllegalArgumentException.class, () -> new FormTarget.Section("styling"));
    assertNotEquals(styling, new FormTarget.Field(FieldPath.ROOT.field("styling")));
  }

  @Test
  void sparseAndMissingMetadataRetainsItsOwnIdentityUnderActualSectionAncestry() {
    var absent = FieldPath.ROOT.field("absent");
    var presentation =
        new FormPresentation(
                List.of(
                    new FormPresentation.Range(
                        "limits", "fixture.limits", "Bounds", "Owner validation", C, B)))
            .withLayout(new FormLayout(List.of(), List.of(group("selection", List.of(B, C)))));
    var graph = FormComposition.navigation(model(), presentation, List.of(B, absent, B), 5);
    assertEquals(
        List.of(
            new FormTarget.Field(FieldPath.ROOT),
            new FormTarget.Section("group:selection"),
            new FormTarget.Section("range:limits"),
            new FormTarget.Field(B),
            new FormTarget.Field(absent)),
        graph.nodes().stream().map(DestinationGraph.Node::id).toList());
    assertTrue(graph.node(new FormTarget.Field(absent)).orElseThrow().target().isEmpty());
    assertEquals(
        new FormTarget.Field(FieldPath.ROOT),
        graph.ancestry(new FormTarget.Field(absent)).getFirst().id());
    assertEquals(
        new FormTarget.Section("range:limits"),
        graph.node(new FormTarget.Field(B)).orElseThrow().parent().orElseThrow());
    assertTrue(graph.node(new FormTarget.Field(C)).isEmpty());
    assertFalse(
        graph.node(new FormTarget.Section("range:limits")).orElseThrow().target().isEmpty());
  }

  @Test
  void removedStableRowTargetDoesNotBecomeTheSurvivingRowAtItsIndex() {
    var type = ValueTypes.list(ValueTypes.integer(0, 100), 4);
    var draft = DraftTree.from(type, List.of(10, 20), DraftLimits.CONFIGURATION);
    var sequence = (design.inherent.re_form.edit.DraftNode.Sequence) draft.root();
    var first = FieldPath.ROOT.row(sequence.rows().getFirst().id());
    var second = FieldPath.ROOT.row(sequence.rows().getLast().id());
    var before =
        FormComposition.navigation(
            new FormModel(type, draft), FormPresentation.EMPTY, List.of(first, second), 3);
    assertTrue(before.node(new FormTarget.Field(first)).orElseThrow().target().isPresent());
    var removed =
        draft.change(
            FieldPath.ROOT,
            node ->
                ((design.inherent.re_form.edit.DraftNode.Sequence) node)
                    .remove(sequence.rows().getFirst().id()));
    var after =
        FormComposition.navigation(
            new FormModel(type, removed), FormPresentation.EMPTY, List.of(first, second), 3);
    assertTrue(after.node(new FormTarget.Field(first)).orElseThrow().target().isEmpty());
    var surviving =
        (FormComposition.Field)
            after.node(new FormTarget.Field(second)).orElseThrow().target().orElseThrow();
    assertEquals(second, surviving.node().path());
    assertEquals(
        "20", ((design.inherent.re_form.edit.DraftNode.Scalar) surviving.node().input()).raw());
  }
}
