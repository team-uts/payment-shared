package dev.teamuts.shared.batch;

import dev.teamuts.shared.utils.AppTimeUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.batch.core.job.parameters.JobParameter;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;

public final class BatchUniqueParamsBuilder {
  public static JobParameters toJobParameters(String defaultKeyPrefix) {
    return toJobParameters(defaultKeyPrefix, Map.of());
  }

  /**
   * Creates identifying string parameters for {@code prefix::run.id} and {@code prefix::time}.
   * Additional entries override defaults and their keys determine the parameter names.
   */
  public static JobParameters toJobParameters(
      String defaultKeyPrefix, Map<String, ?> additionalParamMap) {
    Map<String, Object> parameters = new HashMap<>();

    DefaultParamType.addAllDefaults(parameters, defaultKeyPrefix);
    parameters.putAll(additionalParamMap);

    JobParametersBuilder builder = new JobParametersBuilder();
    parameters.forEach((key, value) -> addParameter(builder, key, value));
    return builder.toJobParameters();
  }

  private static void addParameter(JobParametersBuilder builder, String key, Object value) {
    switch (value) {
      case String text -> builder.addString(key, text);
      case Double number -> builder.addDouble(key, number);
      case Long number -> builder.addLong(key, number);
      case Date date -> builder.addDate(key, date);
      case LocalDate date -> builder.addLocalDate(key, date); // spring batch 5 type
      case LocalDateTime dateTime -> builder.addLocalDateTime(key, dateTime); // spring batch 5 type
      case JobParameter<?> parameter -> addJobParameter(builder, key, parameter);
      default -> builder.addString(key, value.toString());
    }
  }

  private static <T> void addJobParameter(
      JobParametersBuilder builder, String key, JobParameter<T> parameter) {
    builder.addJobParameter(key, parameter.value(), parameter.type(), parameter.identifying());
  }

  @RequiredArgsConstructor
  private enum DefaultParamType {
    RUN_ID("run.id", () -> UUID.randomUUID().toString()),
    TIME("time", () -> AppTimeUtils.getNowTime().toString());

    private final String key;
    private final Supplier<String> valueGenerator;

    private static final String PARAM_FORMAT = "%s::%s";

    static void addAllDefaults(Map<String, Object> parameters, String defaultKeyPrefix) {
      Arrays.stream(DefaultParamType.values())
          .forEach(paramType -> {
            String key = PARAM_FORMAT.formatted(defaultKeyPrefix, paramType.key);
            parameters.put(key, paramType.valueGenerator.get());
          });
    }
  }
}
