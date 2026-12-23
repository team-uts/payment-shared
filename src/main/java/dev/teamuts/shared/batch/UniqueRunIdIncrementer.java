package dev.teamuts.shared.batch;

import lombok.extern.slf4j.Slf4j;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.RunIdIncrementer;

@Slf4j
public class UniqueRunIdIncrementer extends RunIdIncrementer {
  private final String keyPrefix;

  public UniqueRunIdIncrementer(String keyPrefix) {
    this.keyPrefix = keyPrefix;
  }

  @Override
  public JobParameters getNext(JobParameters parameters) {
    log.info("prior parameters >>> {}", parameters);

    return BatchUniqueParamsBuilder.toJobParameters(keyPrefix);
  }
}
