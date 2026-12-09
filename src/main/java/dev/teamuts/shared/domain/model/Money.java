package dev.teamuts.shared.domain.model;

import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.utils.BigDecimalUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Money extends AbstractMoney<Money> {
  private Money(BigDecimal value, Currency currency, boolean allowsNegative) {
    super(value, currency, allowsNegative);
  }

  public static Money zero(Currency currency) {
    return of(BigDecimal.ZERO, currency);
  }

  public static Money fromPoint(Point point) {
    return of(point.getValue(), point.getCurrency(), point.allowsNegative);
  }

  public static Money of(BigDecimal value, Currency currency) {
    return of(value, currency, false);
  }

  /**
   * Main generator<br>
   * half up {@link RoundingMode#HALF_UP} at the scale of the currency.<br>
   * (it depends on the business policy.)<br>
   * It's really important because the scale decides the expense of the business.
   */
  public static Money of(BigDecimal value, Currency currency, boolean allowsNegative) {
    if (!allowsNegative && BigDecimalUtils.isLessThanZero(value)) {
      throw new IllegalArgumentException("Amount cannot be negative");
    }

    return new Money(
        value.setScale(currency.getScale(), RoundingMode.HALF_UP), currency, allowsNegative);
  }

  @Override
  protected Money newInstance(BigDecimal value) {
    return Money.of(value, currency, allowsNegative);
  }

  @Override
  public String toString() {
    return "Money(value=%s, currency=%s)".formatted(value, currency);
  }
}
