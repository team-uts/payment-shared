package dev.teamuts.shared.utils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.teamuts.shared.domain.constant.Currency;
import dev.teamuts.shared.domain.model.Money;
import dev.teamuts.shared.domain.model.Point;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AbstractMoneyUtilsTest {
  @Test
  void minReturnsSmallerMoneyInEitherOrder() {
    Money smaller = Money.of(new BigDecimal("9.99"), Currency.AUD);
    Money larger = Money.of(BigDecimal.TEN, Currency.AUD);

    assertThat(AbstractMoneyUtils.min(smaller, larger)).isSameAs(smaller);
    assertThat(AbstractMoneyUtils.min(larger, smaller)).isSameAs(smaller);
  }

  @Test
  void maxReturnsLargerMoneyInEitherOrder() {
    Money smaller = Money.of(new BigDecimal("9.99"), Currency.AUD);
    Money larger = Money.of(BigDecimal.TEN, Currency.AUD);

    assertThat(AbstractMoneyUtils.max(smaller, larger)).isSameAs(larger);
    assertThat(AbstractMoneyUtils.max(larger, smaller)).isSameAs(larger);
  }

  @Test
  void minReturnsFirstOperandWhenAmountsAreEqual() {
    Money first = Money.of(BigDecimal.TEN, Currency.AUD);
    Money second = Money.of(BigDecimal.TEN, Currency.AUD);

    assertThat(AbstractMoneyUtils.min(first, second)).isSameAs(first);
  }

  @Test
  void maxReturnsSecondOperandWhenAmountsAreEqual() {
    Money first = Money.of(BigDecimal.TEN, Currency.AUD);
    Money second = Money.of(BigDecimal.TEN, Currency.AUD);

    assertThat(AbstractMoneyUtils.max(first, second)).isSameAs(second);
  }

  @Test
  void minAndMaxRejectDifferentCurrencies() {
    Money aud = Money.of(BigDecimal.TEN, Currency.AUD);
    Money usd = Money.of(BigDecimal.TEN, Currency.USD);

    assertThrows(IllegalStateException.class, () -> AbstractMoneyUtils.min(aud, usd));
    assertThrows(IllegalStateException.class, () -> AbstractMoneyUtils.max(aud, usd));
  }

  @Test
  void minAndMaxPreservePointTypeAndCompareNegativePoints() {
    Point negative = Point.of(new BigDecimal("-1"), Currency.AUD);
    Point zero = Point.zero(Currency.AUD);

    Point minimum = AbstractMoneyUtils.min(zero, negative);
    Point maximum = AbstractMoneyUtils.max(zero, negative);

    assertThat(minimum).isSameAs(negative);
    assertThat(maximum).isSameAs(zero);
  }
}
