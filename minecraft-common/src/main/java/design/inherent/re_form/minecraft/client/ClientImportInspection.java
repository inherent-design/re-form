package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.operation.DocumentImports;
import java.util.Optional;

/** Cached actual import comparison. Observation never reads a source, stages, or saves. */
public interface ClientImportInspection {
  Optional<DocumentImports.Preview> reviewedInput();
}
