package dev.teamuts.shared.domain.model;

import dev.teamuts.shared.utils.BigDecimalUtils;
import java.math.BigDecimal;
import lombok.*;

@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Percentage extends AbstractComparableAmount<Percentage> {
  public static final int SCALE = 2;
  public static final int DECIMAL_PLACES = 2;
  public static final Percentage ONE_HUNDRED = new Percentage(new BigDecimal("100.00"), SCALE);
  public static final Percentage ZERO = new Percentage(new BigDecimal("0.00"), SCALE);

  protected Percentage(BigDecimal value, int scale) {
    super(value, scale);
  }

  public static Percentage of(@NonNull BigDecimal value) {
    if (BigDecimalUtils.isLessThanZero(value)
        || BigDecimalUtils.isGreaterThan(value, ONE_HUNDRED.value)) {
      throw new IllegalArgumentException(
          "Percentage value must be between 0 and 100, inclusive. Given: " + value);
    }

    if (value.scale() > SCALE) {
      throw new IllegalArgumentException(
          "Percentage value must have at most %d decimal places. Given: %s"
              .formatted(SCALE, value));
    }

    return new Percentage(value, SCALE);
  }

  @Override
  protected Percentage newInstance(BigDecimal value) {
    return of(value);
  }

  @Override
  protected void requireCondition(Percentage other) {
    if (other == null) {
      throw new IllegalArgumentException("Other must be an instance of Percentage");
    }
  }
}
