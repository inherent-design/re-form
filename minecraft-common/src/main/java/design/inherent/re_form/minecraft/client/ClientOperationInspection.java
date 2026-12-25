package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.operation.OperationSnapshot;
import java.util.Optional;

/** Cached disclosure of an actual retained handle, without operation or write authority. */
public interface ClientOperationInspection {
  Optional<? extends OperationSnapshot<?>> observedOperation();
}
