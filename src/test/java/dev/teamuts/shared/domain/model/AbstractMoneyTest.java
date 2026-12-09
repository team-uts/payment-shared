package dev.teamuts.shared.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class AbstractMoneyTest {
  @Test
  void checksWhetherCurrenciesMatch() {
    TestMoney money = new TestMoney(BigDecimal.TEN, Currency.AUD, false);
    TestMoney sameCurrency = new TestMoney(BigDecimal.ZERO, Currency.AUD, false);
    TestMoney differentCurrency = new TestMoney(BigDecimal.TEN, Currency.USD, false);

    assertThat(money.hasSameCurrency(sameCurrency)).isTrue();
    assertThat(money.hasSameCurrency(differentCurrency)).isFalse();
    assertThat(money.hasNotSameCurrency(sameCurrency)).isFalse();
    assertThat(money.hasNotSameCurrency(differentCurrency)).isTrue();
  }

  @Test
  void comparisonsAndArithmeticRejectDifferentCurrencies() {
    TestMoney money = new TestMoney(BigDecimal.TEN, Currency.AUD, false);
    TestMoney other = new TestMoney(BigDecimal.TEN, Currency.USD, false);

    assertThrows(IllegalStateException.class, () -> money.isEqual(other));
    assertThrows(IllegalStateException.class, () -> money.isNotEqual(other));
    assertThrows(IllegalStateException.class, () -> money.isLessThan(other));
    assertThrows(IllegalStateException.class, () -> money.isLessThanOrEqualTo(other));
    assertThrows(IllegalStateException.class, () -> money.isGreaterThan(other));
    assertThrows(IllegalStateException.class, () -> money.isGreaterThanOrEqualTo(other));
    assertThrows(IllegalStateException.class, () -> money.plus(other));
    assertThrows(IllegalStateException.class, () -> money.minus(other));
  }

  @Test
  void comparisonsAndArithmeticAcceptDifferentNegativeAllowancesForSameCurrency() {
    TestMoney money = new TestMoney(BigDecimal.TEN, Currency.AUD, false);
    TestMoney other = new TestMoney(BigDecimal.TEN, Currency.AUD, true);

    assertThat(money.isEqual(other)).isTrue();
    assertThat(other.isEqual(money)).isTrue();
    assertThat(money.isNotEqual(other)).isFalse();
    assertThat(money.plus(other).getValue()).isEqualByComparingTo("20.00");
    assertThat(money.minus(other).getValue()).isEqualByComparingTo("0.00");
  }

  @Test
  void comparisonsAndArithmeticRejectNullOperands() {
    TestMoney money = new TestMoney(BigDecimal.TEN, Currency.AUD, false);

    assertThrows(IllegalArgumentException.class, () -> money.isEqual(null));
    assertThrows(IllegalArgumentException.class, () -> money.plus(null));
    assertThrows(IllegalArgumentException.class, () -> money.minus(null));
  }

  @Test
  void takesScaleFromCurrencyAndStoresNegativeAllowance() {
    TestMoney money = new TestMoney(BigDecimal.TEN, Currency.KRW, true);

    assertThat(money.getCurrency()).isEqualTo(Currency.KRW);
    assertThat(money.getScale()).isZero();
    assertThat(money.isAllowsNegative()).isTrue();
  }

  @Test
  void equalsAndHashCodeIncludeCurrency() {
    TestMoney money = new TestMoney(new BigDecimal("10.00"), Currency.AUD, false);
    TestMoney equivalent = new TestMoney(new BigDecimal("10.00"), Currency.AUD, true);
    TestMoney differentCurrency = new TestMoney(new BigDecimal("10.00"), Currency.USD, false);

    assertThat(money).isEqualTo(equivalent).hasSameHashCodeAs(equivalent);
    assertThat(money).isNotEqualTo(differentCurrency);
  }

  @Test
  void multipliesByPercentageThroughTheFactoryHook() {
    TestMoney money = new TestMoney(new BigDecimal("-5"), Currency.KRW, true);

    TestMoney result = money.multiplyByPercentage(Percentage.of(new BigDecimal("50")));

    assertThat(result.getValue()).isEqualTo(new BigDecimal("-3"));
    assertThat(result.getCurrency()).isEqualTo(Currency.KRW);
    assertThat(result.isAllowsNegative()).isTrue();
  }

  private static final class TestMoney extends AbstractMoney<TestMoney> {
    private TestMoney(BigDecimal amount, Currency currency, boolean allowsNegative) {
      super(amount, currency, allowsNegative);
    }

    @Override
    protected TestMoney newInstance(BigDecimal amount) {
      return new TestMoney(amount, getCurrency(), isAllowsNegative());
    }
  }
}
