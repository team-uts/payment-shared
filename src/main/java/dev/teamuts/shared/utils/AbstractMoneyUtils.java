package dev.teamuts.shared.utils;

import dev.teamuts.shared.domain.model.AbstractMoney;

public class AbstractMoneyUtils {
  public static <T extends AbstractMoney<T>> T min(T amount1, T amount2) {
    return amount1.isGreaterThan(amount2) ? amount2 : amount1;
  }

  public static <T extends AbstractMoney<T>> T max(T amount1, T amount2) {
    return amount1.isGreaterThan(amount2) ? amount1 : amount2;
  }
}
