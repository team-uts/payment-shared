package dev.teamuts.shared.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

class PercentageTest {
  @ParameterizedTest
  @CsvSource({"0, 0.00", "12.3, 12.30", "99.99, 99.99", "100, 100.00"})
  void acceptsValuesInRangeAndNormalizesTheirScale(String input, String expected) {
    Percentage percentage = Percentage.of(new BigDecimal(input));

    assertThat(percentage.getValue()).isEqualTo(new BigDecimal(expected));
    assertThat(percentage.getScale()).isEqualTo(Percentage.SCALE);
  }

  @ParameterizedTest
  @ValueSource(strings = {"-0.01", "100.01"})
  void rejectsValuesOutsideTheInclusiveRange(String input) {
    assertThrows(IllegalArgumentException.class, () -> Percentage.of(new BigDecimal(input)));
  }

  @Test
  void rejectsNull() {
    assertThrows(NullPointerException.class, () -> Percentage.of(null));
  }

  @ParameterizedTest
  @ValueSource(strings = {"12.345", "12.340", "0.000", "100.000"})
  void rejectsInputsWithMoreThanTwoDecimalPlaces(String input) {
    assertThrows(IllegalArgumentException.class, () -> Percentage.of(new BigDecimal(input)));
  }

  @Test
  void constantsRepresentInclusiveBoundaries() {
    assertThat(Percentage.ZERO).isEqualTo(Percentage.of(BigDecimal.ZERO));
    assertThat(Percentage.ONE_HUNDRED).isEqualTo(Percentage.of(new BigDecimal("100")));
    assertThat(Percentage.ZERO.isZero()).isTrue();
    assertThat(Percentage.ONE_HUNDRED.isGreaterThanZero()).isTrue();
    assertThat(Percentage.ZERO.isLessThan(Percentage.ONE_HUNDRED)).isTrue();
  }

  @Test
  void arithmeticReturnsPercentagesAndAcceptsBoundaryResults() {
    Percentage twentyFive = Percentage.of(new BigDecimal("25"));
    Percentage seventyFive = Percentage.of(new BigDecimal("75"));

    Percentage sum = twentyFive.plus(seventyFive);
    Percentage difference = twentyFive.minus(twentyFive);

    assertThat(sum).isEqualTo(Percentage.ONE_HUNDRED);
    assertThat(difference).isEqualTo(Percentage.ZERO);
    assertThat(seventyFive.minus(twentyFive).getValue()).isEqualTo(new BigDecimal("50.00"));
  }

  @Test
  void rejectsOutOfRangeArithmeticResultsAndNullOperands() {
    Percentage one = Percentage.of(BigDecimal.ONE);

    assertThrows(IllegalArgumentException.class, () -> Percentage.ONE_HUNDRED.plus(one));
    assertThrows(IllegalArgumentException.class, () -> Percentage.ZERO.minus(one));
    assertThrows(IllegalArgumentException.class, () -> one.plus(null));
    assertThrows(IllegalArgumentException.class, () -> one.minus(null));
    assertThrows(IllegalArgumentException.class, () -> one.isEqual(null));
  }

  @Test
  void equalsAndHashCodeUseTheNormalizedValue() {
    Percentage percentage = Percentage.of(BigDecimal.ONE);
    Percentage equivalent = Percentage.of(new BigDecimal("1.00"));

    assertThat(percentage).isEqualTo(equivalent).hasSameHashCodeAs(equivalent);
    assertThat(percentage).isNotEqualTo(Percentage.ZERO);
    assertThat(percentage.isEqual(equivalent)).isTrue();
  }
}
