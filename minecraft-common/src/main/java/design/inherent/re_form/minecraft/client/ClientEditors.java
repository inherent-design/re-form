package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.definition.Schema;
import design.inherent.re_form.edit.DraftLimits;
import design.inherent.re_form.operation.DocumentActions;
import design.inherent.re_form.operation.OperationScope;
import design.inherent.re_form.owner.DocumentSession;
import design.inherent.re_form.owner.EditorActor;
import design.inherent.re_form.owner.OwnerContext;
import design.inherent.re_form.serialization.JsonLimits;
import java.util.Objects;
import java.util.function.Function;

/** Transfer a borrowed-context editing lifetime only after its entry is fully constructed. */
public final class ClientEditors {
  public static <T, R> R open(
      OwnerContext context,
      OwnerContext.Access access,
      DocumentSession<T> session,
      Schema<T> definition,
      JsonLimits json,
      Function<DocumentActions<T>, R> entry) {
    return open(context, access, session, definition, json, DraftLimits.CONFIGURATION, entry);
  }

  public static <T, R> R open(
      OwnerContext context,
      OwnerContext.Access access,
      DocumentSession<T> session,
      Schema<T> definition,
      JsonLimits json,
      DraftLimits draft,
      Function<DocumentActions<T>, R> entry) {
    EditorActor<T> actor = null;
    DocumentActions<T> actions = null;
    try {
      actor = new EditorActor<>(context, session, definition, json, draft, 64);
      actions =
          new DocumentActions<>(
              context,
              access,
              actor,
              new OperationScope.Limits(32, 64, 128, OperationScope.Limits.STANDARD.input()),
              json.maximumBytes());
      return Objects.requireNonNull(entry.apply(actions));
    } catch (RuntimeException | Error failed) {
      try {
        if (actions != null) actions.close();
        else if (actor != null) actor.close();
        else session.close();
      } catch (RuntimeException | Error cleanup) {
        if (cleanup != failed) failed.addSuppressed(cleanup);
      }
      throw failed;
    }
  }

  private ClientEditors() {}
}
