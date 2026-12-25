package design.inherent.re_form.value;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DynamicOps;
import design.inherent.re_form.definition.DocumentId;
import design.inherent.re_form.definition.FieldPath;
import design.inherent.re_form.validation.DecodedValue;

/** Original codec/snapshot semantics, with an explicit separately admitted selector source. */
final class ReferenceType<T> implements ValueType<T> {
  private final ValueShape.Reference<T> shape;

  ReferenceType(ValueType<T> element, DocumentId source) {
    shape = new ValueShape.Reference<>(element, source);
  }

  @Override
  public java.util.Optional<java.lang.reflect.Type> javaType() {
    return shape.element().javaType();
  }

  @Override
  public Codec<T> codec() {
    return shape.element().codec();
  }

  @Override
  public ValueShape.Reference<T> shape() {
    return shape;
  }

  @Override
  public SnapshotPolicy<T> snapshotPolicy() {
    return shape.element().snapshotPolicy();
  }

  @Override
  public <O> DecodedValue<T> decode(DynamicOps<O> ops, O input, FieldPath path) {
    return shape.element().decode(ops, input, path);
  }
}
