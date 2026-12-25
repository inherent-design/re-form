package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.presentation.graphics.GraphicScenePreparation;
import design.inherent.re_form.presentation.graphics.LoadedGraphicRequest;
import java.util.concurrent.CompletionStage;

/** Explicit loaded-resource inspection. Never receives edited settings or publishes resources. */
public interface ClientLoadedGraphicProvider<S> extends ClientGraphicSource<S> {
  CompletionStage<GraphicScenePreparation> prepare(
      LoadedGraphicRequest<S> request, ClientGraphicWork work);
}
