package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.minecraft.client.ui.ChoiceListData;
import design.inherent.re_form.owner.OwnerContext;
import design.inherent.re_form.owner.PolicyRefusal;
import design.inherent.re_form.presentation.ui.*;
import design.inherent.re_form.validation.ValidationReport;
import design.inherent.re_form.value.SnapshotContext;
import design.inherent.re_form.value.SnapshotPolicy;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.Test;

class CompletionPublicationTest {
  private static OwnerContext owner() {
    return new OwnerContext(
        Runnable::run, Runnable::run, () -> {}, new OwnerContext.Limits(4, 4, 4));
  }

  private static <T> UiReadKey<T> key(String name, java.util.function.ToLongFunction<T> size) {
    return new UiReadKey<>(
        DocumentId.parse("test:" + name),
        SnapshotPolicy.immutable(),
        SnapshotContext.Limits.CONFIGURATION,
        1024,
        size);
  }

  private static UiRead<String> input(UiScope scope, AtomicBoolean visible, PolicyRefusal denied) {
    var key = CompletionPublicationTest.<String>key("input", text -> 64 + 2L * text.length());
    var disclosure =
        UiDisclosure.capture(
            () -> {
              if (!visible.get()) throw denied;
            });
    return scope.observe(
        key,
        new UiRead<>() {
          public UiObservation<String> snapshot() {
            return new UiObservation.Available<>(key.capture("private ID"), 1);
          }

          public UiDisclosure disclosure() {
            return disclosure;
          }
        });
  }

  private static UiRead<ClientIdCompletion.Prepared> publication(
      UiScope scope, ClientIdCompletion.Prepared value, UiDisclosure disclosure) {
    var key =
        CompletionPublicationTest.<ClientIdCompletion.Prepared>key(
            "publication", ClientIdCompletion.Prepared::weight);
    return scope.observe(
        key,
        new UiRead<>() {
          public UiObservation<ClientIdCompletion.Prepared> snapshot() {
            return new UiObservation.Available<>(key.capture(value), 1);
          }

          public UiDisclosure disclosure() {
            return disclosure;
          }
        });
  }

  @Test
  void neutralCleanupPublishesAfterTheOriginalInputIsHidden() {
    try (var owner = owner();
        var scope = UiScope.borrow(owner, UiLimits.STANDARD)) {
      var visible = new AtomicBoolean(true);
      var denied = new PolicyRefusal("field.input_unavailable", "This field input is unavailable.");
      var input = input(scope, visible, denied);
      var empty = ClientIdCompletion.Prepared.empty();
      var disclosure =
          new AtomicReference<>(
              ClientIdCompletion.publicationDisclosure(
                  empty, input, input, scope.disclosureLimit()));
      var key =
          CompletionPublicationTest.<ClientIdCompletion.Prepared>key(
              "publication", ClientIdCompletion.Prepared::weight);
      var read =
          scope.observe(
              key,
              new UiRead<>() {
                public UiObservation<ClientIdCompletion.Prepared> snapshot() {
                  return new UiObservation.Available<>(key.capture(empty), 1);
                }

                public UiDisclosure disclosure() {
                  return disclosure.get();
                }
              });
      visible.set(false);
      disclosure.set(
          ClientIdCompletion.publicationDisclosure(empty, input, input, scope.disclosureLimit()));
      scope.refreshObservation(read);
      assertDoesNotThrow(() -> ClientIdCompletion.requirePublished(read));
      assertEquals(empty, read.snapshot().value());
      assertInstanceOf(UiObservation.Unavailable.class, input.snapshot());
    }
  }

  @Test
  void privateContentKeepsItsOriginalReadRefusalInsteadOfClaimingBudgetExhaustion() {
    try (var owner = owner();
        var scope = UiScope.borrow(owner, UiLimits.STANDARD)) {
      var visible = new AtomicBoolean(true);
      var denied = new PolicyRefusal("field.input_unavailable", "This field input is unavailable.");
      var input = input(scope, visible, denied);
      visible.set(false);
      var privateContent =
          new ClientIdCompletion.Prepared(
              Optional.empty(),
              new ChoiceListData("", List.of(), OptionalLong.empty()),
              Map.of(),
              Optional.empty(),
              "Private source name",
              "",
              "",
              ValidationReport.VALID);
      var read =
          publication(
              scope,
              privateContent,
              ClientIdCompletion.publicationDisclosure(
                  privateContent, input, input, scope.disclosureLimit()));
      var failure =
          assertThrows(PolicyRefusal.class, () -> ClientIdCompletion.requirePublished(read));
      assertEquals(denied.report(), failure.report());
      assertSame(denied, failure.getCause());
      assertInstanceOf(UiObservation.Unavailable.class, read.snapshot());
    }
  }

  @Test
  void emptyCleanupDoesNotConsultAClosedInputButStillNeedsItsOwnLiveScope() {
    try (var owner = owner();
        var scope = UiScope.borrow(owner, UiLimits.STANDARD)) {
      var child = scope.child();
      var input =
          input(
              child,
              new AtomicBoolean(true),
              new PolicyRefusal("field.input_unavailable", "This field input is unavailable."));
      child.close();
      var empty = ClientIdCompletion.Prepared.empty();
      var disclosure =
          assertDoesNotThrow(
              () ->
                  ClientIdCompletion.publicationDisclosure(
                      empty, input, input, scope.disclosureLimit()));
      var completionScope = scope.child();
      var read = publication(completionScope, empty, disclosure);
      assertDoesNotThrow(() -> ClientIdCompletion.requirePublished(read));
      completionScope.close();
      assertThrows(PolicyRefusal.class, () -> ClientIdCompletion.requirePublished(read));
    }
  }

  @Test
  void anEmptyPublicationStillHonorsTheActualAggregateByteBudget() {
    var limits = new UiLimits(16, 16, 16, 16, 32, 32, 1024);
    try (var owner = owner();
        var scope = UiScope.borrow(owner, limits)) {
      var key = CompletionPublicationTest.<String>key("occupied", text -> 64 + 2L * text.length());
      var occupied =
          scope.observe(key, () -> new UiObservation.Available<>(key.capture("x".repeat(300)), 1));
      assertEquals(664, scope.usage().stateBytes());
      var read = publication(scope, ClientIdCompletion.Prepared.empty(), UiDisclosure.OPEN);
      var failure =
          assertThrows(PolicyRefusal.class, () -> ClientIdCompletion.requirePublished(read));
      assertEquals("ui.budget_exceeded", failure.report().issues().getFirst().code());
      assertEquals("x".repeat(300), occupied.snapshot().value());
      assertTrue(scope.usage().stateBytes() <= limits.maximumStateBytes());
    }
  }
}
