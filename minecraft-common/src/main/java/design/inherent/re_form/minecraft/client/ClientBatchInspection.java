package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.operation.DocumentBatch;
import design.inherent.re_form.operation.OperationHandle;
import java.util.Optional;

/** Cached complete review and exact submission; observation never captures, saves, or applies. */
public interface ClientBatchInspection {
  Optional<DocumentBatch.Review> reviewedInput();

  Optional<OperationHandle<DocumentBatch.Result>> submission();

  Optional<DocumentId> selectedDocument();
}
