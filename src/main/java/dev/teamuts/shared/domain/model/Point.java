package dev.teamuts.shared.domain.model;

import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.utils.BigDecimalUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import lombok.EqualsAndHashCode;

@EqualsAndHashCode(onlyExplicitlyIncluded = true, callSuper = true)
public class Point extends AbstractMoney<Point> {
  /** Always permit negative value */
  protected Point(BigDecimal value, Currency currency) {
    super(value, currency, true);
  }

  public static Point zero(Currency currency) {
    return of(BigDecimal.ZERO, currency);
  }

  public static Point fromMoney(Money money) {
    return new Point(money.getValue(), money.getCurrency());
  }

  /**
   * Main generator<br>
   * half up {@link RoundingMode#HALF_UP} at the scale of the currency.<br>
   * (it depends on the business policy.)<br>
   * It's really important because the scale decides the expense of the business.
   */
  public static Point of(BigDecimal value, Currency currency) {
    return new Point(value.setScale(currency.getScale(), RoundingMode.HALF_UP), currency);
  }

  public boolean isLessThanZero() {
    return BigDecimalUtils.isLessThan(
        this.value, BigDecimal.ZERO.setScale(scale, RoundingMode.UNNECESSARY));
  }

  public boolean isLessThanOrEqualToZero() {
    return BigDecimalUtils.isLessThanOrEqualTo(
        this.value, BigDecimal.ZERO.setScale(scale, RoundingMode.UNNECESSARY));
  }

  @Override
  protected Point newInstance(BigDecimal value) {
    return new Point(value, super.currency);
  }

  @Override
  public String toString() {
    return "Point(value=%s, currency=%s)".formatted(value, currency);
  }
}
