package design.inherent.re_form.owner;

import design.inherent.re_form.definition.DocumentId;
import java.util.UUID;

/** Opaque complete preparation; only its issuing owner/session can consume it for an effect. */
public interface PreparedEdit<T> {
  DocumentId document();

  UUID context();

  UUID session();
}
