package dev.teamuts.shared.batch;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import dev.teamuts.shared.domain.constant.ModelSourceType;
import dev.teamuts.shared.domain.model.BaseIdentifiableModel;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class ModelCursorItemReaderTest {
  private static class Model extends BaseIdentifiableModel<Long> {
    Model(long id) {
      super(id, ModelSourceType.DATABASE);
    }
  }

  @Test
  void loadsPagesLazilyAndStopsAfterShortPage() {
    List<Long> cursors = new ArrayList<>();
    var reader =
        new ModelCursorItemReaderBuilder<Model>()
            .limitSize(2)
            .cursorReadHandler((cursor, limit) -> {
              assertThat(limit).isEqualTo(2L);
              cursors.add(cursor);
              return cursor == null
                  ? new BatchCursorItems<>(List.of(new Model(1), new Model(2)), 2L)
                  : new BatchCursorItems<>(List.of(new Model(3)), 3L);
            })
            .build();

    assertThat(cursors).isEmpty();
    assertThat(reader.read().getId()).isEqualTo(1L);
    assertThat(reader.read().getId()).isEqualTo(2L);
    assertThat(cursors).hasSize(1);
    assertThat(reader.read().getId()).isEqualTo(3L);
    assertThat(reader.read()).isNull();
    assertThat(reader.read()).isNull();
    assertThat(cursors).containsExactly(null, 2L);
  }

  @Test
  void stopsAfterEmptyPageFollowingFullPage() {
    var reader =
        new ModelCursorItemReader<>(
            (cursor, limit) ->
                cursor == null
                    ? new BatchCursorItems<>(List.of(new Model(1)), 1L)
                    : new BatchCursorItems<>(List.of(), null),
            1);

    assertThat(reader.read()).isNotNull();
    assertThat(reader.read()).isNull();
    assertThat(reader.read()).isNull();
  }

  @Test
  void rejectsOversizedPage() {
    var reader =
        new ModelCursorItemReader<>(
            (cursor, limit) -> new BatchCursorItems<>(List.of(new Model(1), new Model(2)), 2L), 1);

    assertThatThrownBy(reader::read).isInstanceOf(IllegalStateException.class);
  }
}
