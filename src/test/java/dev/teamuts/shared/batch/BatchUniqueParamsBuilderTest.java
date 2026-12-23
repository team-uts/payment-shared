package dev.teamuts.shared.batch;

import static org.assertj.core.api.Assertions.assertThat;

import dev.teamuts.shared.utils.AppTimeUtils;
import java.time.LocalDate;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Map;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.batch.core.job.parameters.JobParameter;

class BatchUniqueParamsBuilderTest {
  @Test
  void generatesUniquePrefixedDefaults() {
    var first = BatchUniqueParamsBuilder.toJobParameters("test");
    var second = BatchUniqueParamsBuilder.toJobParameters("test");

    assertThat(first.getIdentifyingParameters()).hasSize(2);
    assertThat(UUID.fromString(first.getString("test::run.id")))
        .isNotEqualTo(UUID.fromString(second.getString("test::run.id")));
    var time = ZonedDateTime.parse(first.getString("test::time"));
    assertThat(time.getOffset()).isEqualTo(AppTimeUtils.GLOBAL_ZONE_OFFSET);
  }

  @Test
  void preservesSupportedTypesAndConvertsOtherValuesToStrings() {
    var date = new Date(1234);
    var day = LocalDate.of(2026, 1, 1);
    var parameters =
        BatchUniqueParamsBuilder.toJobParameters(
            "test",
            Map.of(
                "date",
                date,
                "day",
                day,
                "start",
                day.atStartOfDay(),
                "count",
                3L,
                "rate",
                0.5,
                "enabled",
                true));

    assertThat(parameters.getDate("date")).isEqualTo(date);
    assertThat(parameters.getLocalDate("day")).isEqualTo(day);
    assertThat(parameters.getLocalDateTime("start")).isEqualTo(day.atStartOfDay());
    assertThat(parameters.getLong("count")).isEqualTo(3L);
    assertThat(parameters.getDouble("rate")).isEqualTo(0.5);
    assertThat(parameters.getString("enabled")).isEqualTo("true");
  }

  @Test
  void overridesDefaultsUsingMapKeyAndPreservesIdentifyingFlag() {
    var parameter = new JobParameter<>("original", 42L, Long.class, false);
    var parameters =
        BatchUniqueParamsBuilder.toJobParameters(
            "test", Map.of("test::run.id", parameter, "test::time", "fixed"));

    assertThat(parameters.parameters()).hasSize(2);
    assertThat(parameters.getLong("test::run.id")).isEqualTo(42L);
    assertThat(parameters.getParameter("test::run.id").identifying()).isFalse();
    assertThat(parameters.getString("test::time")).isEqualTo("fixed");
  }
}
