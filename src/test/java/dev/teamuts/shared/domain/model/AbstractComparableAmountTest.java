package dev.teamuts.shared.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class AbstractComparableAmountTest {
  @ParameterizedTest
  @CsvSource({"-0.01, false, false", "0, true, false", "0.01, false, true"})
  void checksWhetherAmountIsZeroOrPositive(BigDecimal amount, boolean zero, boolean positive) {
    TestAmount value = new TestAmount(amount, 2);

    assertThat(value.isZero()).isEqualTo(zero);
    assertThat(value.isGreaterThanZero()).isEqualTo(positive);
  }

  @ParameterizedTest
  @CsvSource({"9.99, -1", "10, 0", "10.01, 1"})
  void comparesAmountsNumerically(BigDecimal amount, int expectedOrder) {
    TestAmount value = new TestAmount(amount, 2);
    TestAmount reference = new TestAmount(new BigDecimal("10.00"), 2);

    assertThat(value.isEqual(reference)).isEqualTo(expectedOrder == 0);
    assertThat(value.isNotEqual(reference)).isEqualTo(expectedOrder != 0);
    assertThat(value.isLessThan(reference)).isEqualTo(expectedOrder < 0);
    assertThat(value.isLessThanOrEqualTo(reference)).isEqualTo(expectedOrder <= 0);
    assertThat(value.isGreaterThan(reference)).isEqualTo(expectedOrder > 0);
    assertThat(value.isGreaterThanOrEqualTo(reference)).isEqualTo(expectedOrder >= 0);
  }

  @Test
  void addsAndSubtractsAmountsThroughTheFactoryHook() {
    TestAmount ten = new TestAmount(new BigDecimal("10.00"), 2);
    TestAmount five = new TestAmount(new BigDecimal("5.00"), 2);

    TestAmount sum = ten.plus(five);
    TestAmount difference = five.minus(ten);

    assertThat(sum.getValue()).isEqualTo(new BigDecimal("15.00"));
    assertThat(sum.getScale()).isEqualTo(2);
    assertThat(difference.getValue()).isEqualTo(new BigDecimal("-5.00"));
    assertThat(difference.getScale()).isEqualTo(2);
  }

  @Test
  void normalizesToTheRequestedScaleWithoutRounding() {
    assertThat(new TestAmount(new BigDecimal("10.000"), 2).getValue())
        .isEqualTo(new BigDecimal("10.00"));
    assertThrows(ArithmeticException.class, () -> new TestAmount(new BigDecimal("10.001"), 2));
  }

  @Test
  void equalsAndHashCodeUseAmountAndScale() {
    TestAmount value = new TestAmount(new BigDecimal("10.00"), 2);
    TestAmount equivalent = new TestAmount(new BigDecimal("10.00"), 2);
    TestAmount differentAmount = new TestAmount(new BigDecimal("11.00"), 2);
    TestAmount differentScale = new TestAmount(new BigDecimal("10.00"), 3);

    assertThat(value).isEqualTo(equivalent).hasSameHashCodeAs(equivalent);
    assertThat(value).isNotEqualTo(differentAmount);
    assertThat(value).isNotEqualTo(differentScale);
  }

  private static final class TestAmount extends AbstractComparableAmount<TestAmount> {
    private TestAmount(BigDecimal amount, int scale) {
      super(amount, scale);
    }

    @Override
    protected TestAmount newInstance(BigDecimal amount) {
      return new TestAmount(amount, getScale());
    }

    @Override
    protected void requireCondition(TestAmount other) {}
  }
}
