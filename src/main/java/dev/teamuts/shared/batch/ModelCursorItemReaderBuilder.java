package dev.teamuts.shared.batch;

import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import java.util.function.BiFunction;

public final class ModelCursorItemReaderBuilder<T extends BaseIdentifiableModel<?>> {
  private BiFunction<Long, Long, BatchCursorItems<T>> cursorReadHandler;
  private long limitSize = 10_000;

  public ModelCursorItemReaderBuilder<T> cursorReadHandler(
      BiFunction<Long, Long, BatchCursorItems<T>> cursorReadHandler) {
    this.cursorReadHandler = cursorReadHandler;
    return this;
  }

  public ModelCursorItemReaderBuilder<T> limitSize(long limitSize) {
    this.limitSize = limitSize;
    return this;
  }

  public ModelCursorItemReader<T> build() {
    return new ModelCursorItemReader<>(cursorReadHandler, limitSize);
  }
}
