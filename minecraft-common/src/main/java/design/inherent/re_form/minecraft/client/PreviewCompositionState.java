package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.presentation.graphics.GraphicSceneData;
import design.inherent.re_form.presentation.graphics.GraphicSourceStamp;
import java.util.List;
import java.util.Optional;

/** Cached metadata only. No scene, draft, writer, frame payload, or native lease is retained. */
public record PreviewCompositionState(
    List<Branch> branches,
    long admittedPhase,
    long installedPhase,
    boolean pendingPhase,
    design.inherent.re_form.validation.ValidationReport frameReport,
    boolean closed) {
  public enum Equality {
    EQUAL,
    DIFFERENT,
    UNKNOWN
  }

  public enum Visibility {
    DRAWABLE,
    NO_CURRENT_RESULT,
    WAITING_PHASE,
    EQUAL_HIDDEN,
    CLOSED
  }

  public PreviewCompositionState {
    branches = List.copyOf(branches);
  }

  public record Branch(
      String key,
      PreviewBranch.Role role,
      String title,
      PreviewController.State preparation,
      Visibility visibility,
      Optional<GraphicSourceStamp> stamp,
      List<GraphicSceneData.Fact> facts) {
    public Branch {
      facts = List.copyOf(facts);
    }
  }
}
