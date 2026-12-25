package design.inherent.re_form.value;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.presentation.ChoiceDisplay;
import design.inherent.re_form.validation.DecodedValue;
import java.util.Objects;
import java.util.Optional;

/** Presentation metadata over the actual choice codec, diagnostics, and snapshot policy. */
final class ChoiceType<T> implements ValueType<T> {
  private final ValueType<T> element;
  private final ValueShape.Scalar shape;

  ChoiceType(ValueType<T> element, ChoiceDisplay display) {
    this.element = Objects.requireNonNull(element);
    if (!(element.shape() instanceof ValueShape.Scalar scalar))
      throw new IllegalArgumentException("Choice display requires a declared scalar type");
    shape =
        new ValueShape.Scalar(
            scalar.kind(),
            scalar.domain(),
            scalar.maximumLength(),
            scalar.choices(),
            scalar.numericDisplay(),
            Optional.of(Objects.requireNonNull(display)));
  }

  ValueType<T> element() {
    return element;
  }

  @Override
  public java.util.Optional<java.lang.reflect.Type> javaType() {
    return element.javaType();
  }

  @Override
  public Codec<T> codec() {
    return element.codec();
  }

  @Override
  public ValueShape.Scalar shape() {
    return shape;
  }

  @Override
  public SnapshotPolicy<T> snapshotPolicy() {
    return element.snapshotPolicy();
  }

  @Override
  public boolean equivalent(T first, T second) {
    return element.equivalent(first, second);
  }

  @Override
  public <O> DecodedValue<T> decode(DynamicOps<O> ops, O input, FieldPath path) {
    return element.decode(ops, input, path);
  }
}
