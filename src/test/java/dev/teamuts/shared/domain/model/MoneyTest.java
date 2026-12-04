package dev.teamuts.shared.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

class MoneyTest {
  @ParameterizedTest
  @CsvSource({"AUD, 0.00, 2", "USD, 0.00, 2", "KRW, 0, 0"})
  void zeroUsesCurrencyScale(Currency currency, BigDecimal expectedAmount, int expectedScale) {
    Money money = Money.zero(currency);

    assertThat(money.getValue()).isEqualTo(expectedAmount);
    assertThat(money.getCurrency()).isEqualTo(currency);
    assertThat(money.getScale()).isEqualTo(expectedScale);
    assertThat(money.isAllowsNegative()).isFalse();
  }

  @ParameterizedTest
  @CsvSource({"10, AUD, 10.00", "10.000, USD, 10.00", "10.00, KRW, 10"})
  void ofNormalizesAmountsWithoutRounding(
      BigDecimal amount, Currency currency, BigDecimal expectedAmount) {
    Money money = Money.of(amount, currency);

    assertThat(money.getValue()).isEqualTo(expectedAmount);
    assertThat(money.getCurrency()).isEqualTo(currency);
    assertThat(money.isAllowsNegative()).isFalse();
  }

  @ParameterizedTest
  @CsvSource({
    "10.004, AUD, false, 10.00",
    "10.005, AUD, false, 10.01",
    "10.005, USD, false, 10.01",
    "10.5, KRW, false, 11",
    "-10.005, AUD, true, -10.01",
    "-10.5, KRW, true, -11"
  })
  void ofRoundsHalfUpAtCurrencyScale(
      BigDecimal amount, Currency currency, boolean allowsNegative, BigDecimal expectedAmount) {
    Money money = Money.of(amount, currency, allowsNegative);

    assertThat(money.getValue()).isEqualTo(expectedAmount);
    assertThat(money.getCurrency()).isEqualTo(currency);
    assertThat(money.isAllowsNegative()).isEqualTo(allowsNegative);
  }

  @Test
  void ofRejectsNegativeAmountsEvenWhenTheyWouldRoundToZero() {
    assertThrows(
        IllegalArgumentException.class, () -> Money.of(new BigDecimal("-0.001"), Currency.AUD));
  }

  @Test
  void ofRejectsNegativeAmountsUnlessAllowed() {
    BigDecimal amount = new BigDecimal("-10");

    assertThrows(IllegalArgumentException.class, () -> Money.of(amount, Currency.AUD));
    assertThrows(IllegalArgumentException.class, () -> Money.of(amount, Currency.AUD, false));

    Money money = Money.of(amount, Currency.AUD, true);

    assertThat(money.getValue()).isEqualTo(new BigDecimal("-10.00"));
    assertThat(money.isAllowsNegative()).isTrue();
  }

  @ParameterizedTest
  @ValueSource(booleans = {false, true})
  void arithmeticCreatesMoneyWithTheOriginalCurrencyAndNegativeAllowance(boolean allowsNegative) {
    Money ten = Money.of(BigDecimal.TEN, Currency.AUD, allowsNegative);
    Money five = Money.of(new BigDecimal("5"), Currency.AUD, allowsNegative);

    Money sum = ten.plus(five);
    Money difference = ten.minus(five);

    assertThat(sum.getValue()).isEqualTo(new BigDecimal("15.00"));
    assertThat(sum.getCurrency()).isEqualTo(Currency.AUD);
    assertThat(sum.isAllowsNegative()).isEqualTo(allowsNegative);
    assertThat(difference.getValue()).isEqualTo(new BigDecimal("5.00"));
    assertThat(difference.getCurrency()).isEqualTo(Currency.AUD);
    assertThat(difference.isAllowsNegative()).isEqualTo(allowsNegative);
  }

  @Test
  void subtractionAllowsNegativeResultWhenNegativesAreAllowed() {
    Money five = Money.of(new BigDecimal("5"), Currency.AUD, true);
    Money ten = Money.of(BigDecimal.TEN, Currency.AUD, true);

    assertThat(five.minus(ten)).isEqualTo(Money.of(new BigDecimal("-5.00"), Currency.AUD, true));
  }

  @Test
  void subtractionRejectsNegativeResultWhenNegativesAreDisallowed() {
    Money zero = Money.zero(Currency.AUD);
    Money ten = Money.of(BigDecimal.TEN, Currency.AUD);

    assertThrows(IllegalArgumentException.class, () -> zero.minus(ten));
  }

  @ParameterizedTest
  @CsvSource({
    "235, 11.37, AUD, false, 26.72",
    "8761, 21.34, AUD, false, 1869.60",
    "0.05, 50, USD, false, 0.03",
    "5, 50, KRW, false, 3",
    "-0.05, 50, USD, true, -0.03",
    "10, 0, AUD, false, 0.00",
    "10, 100, AUD, false, 10.00"
  })
  void multipliesByPercentage(
      BigDecimal amount,
      BigDecimal percent,
      Currency currency,
      boolean allowsNegative,
      BigDecimal expectedAmount) {
    Money money = Money.of(amount, currency, allowsNegative);

    Money result = money.multiplyByPercentage(Percentage.of(percent));

    assertThat(result.getValue()).isEqualTo(expectedAmount);
    assertThat(result.getCurrency()).isEqualTo(currency);
    assertThat(result.isAllowsNegative()).isEqualTo(allowsNegative);
  }

  @Test
  void equalsAndHashCodeUseNormalizedAmountAndCurrency() {
    Money money = Money.of(new BigDecimal("100.00"), Currency.AUD);
    Money equivalent = Money.of(new BigDecimal("100"), Currency.AUD, true);
    Money differentAmount = Money.of(new BigDecimal("200.00"), Currency.AUD);
    Money differentCurrency = Money.of(new BigDecimal("100.00"), Currency.USD);

    assertThat(money).isEqualTo(equivalent).hasSameHashCodeAs(equivalent);
    assertThat(equivalent).isEqualTo(money);
    assertThat(money).isNotEqualTo(differentAmount);
    assertThat(money).isNotEqualTo(differentCurrency);
  }

  @ParameterizedTest
  @NullSource
  @ValueSource(strings = "100.00")
  void equalsRejectsNullAndOtherTypes(Object other) {
    Money money = Money.of(new BigDecimal("100.00"), Currency.AUD);

    assertThat(money.equals(other)).isFalse();
  }

  @Test
  void toStringShowsAmountAndCurrency() {
    Money money = Money.of(new BigDecimal("100"), Currency.AUD, true);

    assertThat(money.toString()).isEqualTo("Money(value=100.00, currency=AUD)");
  }
}
