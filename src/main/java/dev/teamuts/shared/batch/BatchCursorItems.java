package dev.teamuts.shared.batch;

import java.util.List;

public record BatchCursorItems<T>(List<T> items, Long nextCursorIndex) {
  public BatchCursorItems {
    items = List.copyOf(items);
  }
}
