package dev.teamuts.shared.batch;

import java.util.Properties;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NullMarked;
import org.springframework.batch.core.converter.DefaultJobParametersConverter;
import org.springframework.batch.core.job.parameters.JobParameters;
import org.springframework.batch.core.job.parameters.JobParametersBuilder;
import org.springframework.stereotype.Component;

@NullMarked
@Component
@RequiredArgsConstructor
public class UniqueJobParamsConverter extends DefaultJobParametersConverter {

  private final UniqueRunIdIncrementer uniqueRunIdIncrementer;

  @Override
  public JobParameters getJobParameters(Properties properties) {
    JobParameters parameters = super.getJobParameters(properties);

    return new JobParametersBuilder(parameters)
        .addJobParameters(uniqueRunIdIncrementer.getNext(parameters))
        .toJobParameters();
  }
}
