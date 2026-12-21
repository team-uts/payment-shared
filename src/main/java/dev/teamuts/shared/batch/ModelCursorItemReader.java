package dev.teamuts.shared.batch;

import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import java.util.Collections;
import java.util.Iterator;
import java.util.Objects;
import java.util.function.BiFunction;
import org.springframework.batch.infrastructure.item.ItemReader;

/**
 * Reads items one at a time using cursor pagination. The handler receives a null cursor for the
 * first query and the page size limit for every query. A short page or a null next cursor marks the
 * final page. Use a new reader per step execution.
 *
 * @author joshua (lhb1025@gmail.com)
 */
public final class ModelCursorItemReader<T extends BaseIdentifiableModel<?>>
    implements ItemReader<T> {
  private final BiFunction<Long, Long, BatchCursorItems<T>> cursorReadHandler;
  private final long limitSize;
  private Long cursorIndex;
  private Iterator<T> currentPage = Collections.emptyIterator();
  private boolean lastPage;

  public ModelCursorItemReader(BiFunction<Long, Long, BatchCursorItems<T>> cursorReadHandler) {
    this(cursorReadHandler, 10);
  }

  public ModelCursorItemReader(
      BiFunction<Long, Long, BatchCursorItems<T>> cursorReadHandler, long limitSize) {
    this.cursorReadHandler = Objects.requireNonNull(cursorReadHandler, "cursorReadHandler");

    if (limitSize <= 0) {
      throw new IllegalArgumentException("limitSize must be positive");
    }

    this.limitSize = limitSize;
  }

  @Override
  public T read() {
    // if the next item exists, just return it
    if (currentPage.hasNext()) {
      return currentPage.next();
    }

    // if the last page has been reached, return null (end batch)
    if (lastPage) {
      return null;
    }

    // otherwise, load the next page through handler
    loadNextPage();

    return currentPage.hasNext() ? currentPage.next() : null;
  }

  private void loadNextPage() {
    BatchCursorItems<T> page = cursorReadHandler.apply(cursorIndex, limitSize);
    int pageSize = page.items().size();
    Long nextCursorIndex = page.nextCursorIndex();

    boolean isLastPage = pageSize < limitSize || nextCursorIndex == null;

    if (pageSize > limitSize) {
      throw new IllegalStateException("Page size exceeds limitSize");
    }

    if (!isLastPage && nextCursorIndex.equals(cursorIndex)) {
      throw new IllegalStateException("Cursor did not advance");
    }

    currentPage = page.items().iterator();
    cursorIndex = nextCursorIndex;
    lastPage = isLastPage;
  }
}
