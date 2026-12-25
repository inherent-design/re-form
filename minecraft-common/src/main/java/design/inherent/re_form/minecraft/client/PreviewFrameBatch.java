package design.inherent.re_form.minecraft.client;

import design.inherent.re_form.presentation.graphics.GraphicFrame;
import design.inherent.re_form.presentation.graphics.GraphicFrameQueue;
import design.inherent.re_form.validation.ValidationReport;
import java.util.Map;

/**
 * Exact drawable branch frames at one application-owned phase sequence; time units stay with the
 * caller.
 */
public record PreviewFrameBatch(long phase, Map<String, GraphicFrame> frames) {
  public PreviewFrameBatch {
    if (phase < 0 || frames.isEmpty() || frames.size() > 2)
      throw new IllegalArgumentException("A phase needs one or two bounded branch frames");
    frames = Map.copyOf(frames);
  }

  public record Outcome(
      GraphicFrameQueue.Admission admission, long phase, ValidationReport report) {}
}
