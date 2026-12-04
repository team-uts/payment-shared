package dev.teamuts.shared.domain.model;

import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.*;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public abstract class AbstractMoney<T extends AbstractMoney<T>>
    extends AbstractComparableAmount<T> {
  @EqualsAndHashCode.Include(rank = 3)
  protected final Currency currency;

  protected final boolean allowsNegative;

  protected AbstractMoney(BigDecimal value, Currency currency, boolean allowsNegative) {
    super(value, currency.getScale());
    this.currency = currency;
    this.allowsNegative = allowsNegative;
  }

  public boolean hasSameCurrency(T other) {
    return this.currency.equals(other.currency);
  }

  public boolean hasNotSameCurrency(T other) {
    return !hasSameCurrency(other);
  }

  public T multiplyByPercentage(Percentage percentage) {
    return newInstance(
        value
            .multiply(percentage.getValue())
            .movePointLeft(Percentage.DECIMAL_PLACES)
            .setScale(currency.getScale(), RoundingMode.HALF_UP));
  }

  @Override
  protected void requireCondition(T other) {
    if (!(other instanceof T otherMoney)) {
      throw new IllegalArgumentException("Other must be an instance of AbstractMoney");
    }

    if (!this.currency.equals(otherMoney.currency)) {
      throw new IllegalStateException(
          "Currency must be the same for comparison. This: %s, Other: %s"
              .formatted(this.currency, otherMoney.currency));
    }

    if (this.allowsNegative != otherMoney.allowsNegative) {
      throw new IllegalStateException(
          "Negative allowance must be the same for comparison. This: %s, Other: %s"
              .formatted(this.allowsNegative, otherMoney.allowsNegative));
    }
  }
}
