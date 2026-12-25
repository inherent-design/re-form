package design.inherent.re_form.minecraft.client;

import static org.junit.jupiter.api.Assertions.*;

import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

class ControlledTextReflowTest {
  @Test
  void resizingTheOriginalInputDoesNotDispatchAnEdit() {
    // Empty native text needs no glyph provider or client initialization.
    var input = new NativeControlledTextInput(new Font(ignored -> null, false), Component.empty());
    input.setMaxLength(128);
    var before = input.buffer();
    var edits = new AtomicInteger();
    input.changed = ignored -> edits.incrementAndGet();

    ControlSizing.resize(input, input.getWidth() + 20);
    assertEquals(before, input.buffer());
    assertEquals(0, edits.get(), "Changing measured width must not submit native input");
    ControlSizing.resize(input, input.getWidth());
    assertEquals(0, edits.get());

    input.setCursorPosition(0);
    assertEquals(1, edits.get(), "An ordinary native cursor event still reaches its binding");
    input.setHighlightPos(0);
    assertEquals(2, edits.get(), "An ordinary native selection event still reaches its binding");
  }
}
