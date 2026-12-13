package dev.teamuts.shared.domain.model;

import dev.teamuts.shared.utils.BigDecimalUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.EqualsAndHashCode;
import lombok.Getter;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public abstract class AbstractComparableAmount<T extends AbstractComparableAmount<T>> {
  @EqualsAndHashCode.Include(rank = 1)
  protected final BigDecimal value;

  @EqualsAndHashCode.Include(rank = 2)
  protected final int scale;

  protected AbstractComparableAmount(BigDecimal value, int scale) {
    this.value = value.setScale(scale, RoundingMode.UNNECESSARY);
    this.scale = scale;
  }

  public boolean isGreaterThanZero() {
    return BigDecimalUtils.isGreaterThan(
        this.value, BigDecimal.ZERO.setScale(scale, RoundingMode.UNNECESSARY));
  }

  public boolean isZero() {
    return BigDecimalUtils.isEqual(
        this.value, BigDecimal.ZERO.setScale(scale, RoundingMode.UNNECESSARY));
  }

  public boolean isGreaterThanOrEqualToZero() {
    return isGreaterThanZero() || isZero();
  }

  public boolean isEqual(T other) {
    requireCondition(other);
    return BigDecimalUtils.isEqual(this.value, other.value);
  }

  public boolean isNotEqual(T other) {
    requireCondition(other);
    return BigDecimalUtils.isNotEqual(this.value, other.value);
  }

  public boolean isGreaterThan(T other) {
    requireCondition(other);
    return BigDecimalUtils.isGreaterThan(this.value, other.value);
  }

  public boolean isGreaterThanOrEqualTo(T other) {
    requireCondition(other);
    return BigDecimalUtils.isGreaterThanOrEqualTo(this.value, other.value);
  }

  public boolean isLessThan(T other) {
    requireCondition(other);
    return BigDecimalUtils.isLessThan(this.value, other.value);
  }

  public boolean isLessThanOrEqualTo(T other) {
    requireCondition(other);
    return BigDecimalUtils.isLessThanOrEqualTo(this.value, other.value);
  }

  public T plus(T other) {
    requireCondition(other);
    return newInstance(BigDecimalUtils.add(this.value, other.value));
  }

  public T minus(T other) {
    requireCondition(other);
    return newInstance(BigDecimalUtils.subtract(this.value, other.value));
  }

  protected abstract T newInstance(BigDecimal value);

  protected abstract void requireCondition(T other);
}
