package dev.teamuts.shared.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.teamuts.shared.domain.constant.Currency;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class PointTest {
  @ParameterizedTest
  @CsvSource({"AUD, -5, -5.00, 2", "KRW, -5.00, -5, 0"})
  void acceptsNegativeValuesAtCurrencyScale(
      Currency currency, String input, String expected, int expectedScale) {
    Point point = new Point(new BigDecimal(input), currency);

    assertThat(point.getValue()).isEqualTo(new BigDecimal(expected));
    assertThat(point.getCurrency()).isEqualTo(currency);
    assertThat(point.getScale()).isEqualTo(expectedScale);
    assertThat(point.isAllowsNegative()).isTrue();
  }

  @ParameterizedTest
  @CsvSource({"-0.01, true", "0.00, false", "0.000, false", "0.01, false"})
  void isLessThanZero(String input, boolean expected) {
    Point point = Point.of(new BigDecimal(input), Currency.AUD);

    assertThat(point.isLessThanZero()).isEqualTo(expected);
  }

  @ParameterizedTest
  @CsvSource({"-0.01, true", "0.00, true", "0.000, true", "0.01, false"})
  void isLessThanOrEqualToZero(String input, boolean expected) {
    Point point = Point.of(new BigDecimal(input), Currency.AUD);

    assertThat(point.isLessThanOrEqualToZero()).isEqualTo(expected);
  }

  @Test
  void rejectsValuesThatRequireRounding() {
    assertThrows(ArithmeticException.class, () -> new Point(new BigDecimal("1.001"), Currency.AUD));
  }

  @Test
  void arithmeticReturnsPointsAndAllowsNegativeResults() {
    Point five = new Point(new BigDecimal("5"), Currency.AUD);
    Point ten = new Point(BigDecimal.TEN, Currency.AUD);

    Point sum = five.plus(ten);
    Point difference = five.minus(ten);

    assertThat(sum.getValue()).isEqualTo(new BigDecimal("15.00"));
    assertThat(difference.getValue()).isEqualTo(new BigDecimal("-5.00"));
    assertThat(sum.getCurrency()).isEqualTo(Currency.AUD);
    assertThat(difference.getCurrency()).isEqualTo(Currency.AUD);
    assertThat(difference.isAllowsNegative()).isTrue();
    assertThat(difference.isLessThan(five)).isTrue();
  }

  @Test
  void rejectsArithmeticAndComparisonsAcrossCurrencies() {
    Point point = new Point(BigDecimal.TEN, Currency.AUD);
    Point other = new Point(BigDecimal.TEN, Currency.USD);

    assertThat(point.hasNotSameCurrency(other)).isTrue();
    assertThrows(IllegalStateException.class, () -> point.plus(other));
    assertThrows(IllegalStateException.class, () -> point.minus(other));
    assertThrows(IllegalStateException.class, () -> point.isEqual(other));
  }

  @ParameterizedTest
  @CsvSource({"USD, -0.05, -0.03", "KRW, 5, 3"})
  void multiplyingByPercentageReturnsRoundedPoints(
      Currency currency, String input, String expected) {
    Point point = new Point(new BigDecimal(input), currency);

    Point result = point.multiplyByPercentage(Percentage.of(new BigDecimal("50")));

    assertThat(result.getValue()).isEqualTo(new BigDecimal(expected));
    assertThat(result.getCurrency()).isEqualTo(currency);
    assertThat(result.isAllowsNegative()).isTrue();
  }

  @Test
  void equalsAndHashCodeUseNormalizedValueAndCurrency() {
    Point point = new Point(BigDecimal.TEN, Currency.AUD);
    Point equivalent = new Point(new BigDecimal("10.00"), Currency.AUD);

    assertThat(point).isEqualTo(equivalent).hasSameHashCodeAs(equivalent);
    assertThat(point).isNotEqualTo(new Point(BigDecimal.ONE, Currency.AUD));
    assertThat(point).isNotEqualTo(new Point(BigDecimal.TEN, Currency.USD));
  }

  @Test
  void toStringShowsValueAndCurrency() {
    Point point = new Point(new BigDecimal("-5"), Currency.AUD);

    assertThat(point.toString()).isEqualTo("Point(value=-5.00, currency=AUD)");
  }
}
